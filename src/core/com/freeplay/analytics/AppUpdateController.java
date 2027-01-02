package com.freeplay.analytics;

import android.app.Activity;
import android.app.Dialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import com.freeplay.theme.AuroraDialogBuilder;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.ref.WeakReference;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicBoolean;

import javax.net.ssl.HttpsURLConnection;

/**
 * FreePlay 专属站点版本更新提示控制器（仅提示并引导前往官网下载，不执行应用内 APK 下载或拉起系统安装器）：
 * - 走专属域名 RELEASE_URL + 四级动态优选路由（EdgeRouteManager）+ X-Api-Key 鉴权；
 * - 冷启动 6 小时静默检查，发现新版本时弹出全自制分辨率自适应极光更新弹框；
 * - 支持在「关于」页手动一键检查更新，提供“打开官网下载”与“复制官网地址”引导，适配车机通过 ADB / 车机安装工具覆盖安装。
 */
public final class AppUpdateController {
    private static final String PREF_UPDATE = "fp_app_update";
    private static final String KEY_LAST_CHECK_MS = "last_check_ms";
    private static final String KEY_IGNORED_CODE = "ignored_version_code";
    private static final long AUTO_CHECK_INTERVAL_MS = 6L * 3600L * 1000L;
    private static final long STARTUP_DELAY_MS = 6_000L;

    private static final ExecutorService UPDATE_EXECUTOR = Executors.newSingleThreadExecutor(new UpdateThreadFactory());
    private static final AtomicBoolean CHECK_RUNNING = new AtomicBoolean(false);
    private static WeakReference<Dialog> activeUpdateDialogRef = new WeakReference<Dialog>(null);
    private static volatile String cachedCertSha256Prefix;

    private AppUpdateController() {
    }

    /** 冷启动后延迟静默检查专属站点新版本（6 小时内不重复打扰，不阻塞主线程）。 */
    public static void fpCheckOnStartup(Activity activity) {
        if (activity == null || !AnalyticsConfig.fpIsUpdateEnabled()) {
            return;
        }
        final WeakReference<Activity> actRef = new WeakReference<Activity>(activity);
        final Context app = activity.getApplicationContext();
        try {
            long lastMs = app.getSharedPreferences(PREF_UPDATE, Context.MODE_PRIVATE).getLong(KEY_LAST_CHECK_MS, 0L);
            if (lastMs > 0L && (System.currentTimeMillis() - lastMs) < AUTO_CHECK_INTERVAL_MS) {
                return;
            }
        } catch (Throwable ignored) {
        }
        new Handler(Looper.getMainLooper()).postDelayed(new StartupCheckRunnable(actRef), STARTUP_DELAY_MS);
    }

    /** 手动触发更新检查（忽略 6 小时冷却与“忽略此版本”标记，给予清晰中文反馈）。 */
    public static void fpCheckManually(Activity activity, boolean dark) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        if (!AnalyticsConfig.fpIsUpdateEnabled()) {
            Toast.makeText(activity.getApplicationContext(), "当前构建未配置专属更新地址", Toast.LENGTH_SHORT).show();
            return;
        }
        if (!CHECK_RUNNING.compareAndSet(false, true)) {
            Toast.makeText(activity.getApplicationContext(), "正在检查更新，请稍候...", Toast.LENGTH_SHORT).show();
            return;
        }
        Toast.makeText(activity.getApplicationContext(), "正在从专属站点检查新版本...", Toast.LENGTH_SHORT).show();
        UPDATE_EXECUTOR.execute(new CheckReleaseTask(new WeakReference<Activity>(activity), activity.getApplicationContext(), true, dark));
    }

    static void fpRunAutoCheck(WeakReference<Activity> actRef) {
        Activity act = actRef.get();
        if (act == null || act.isFinishing() || act.isDestroyed() || !AnalyticsConfig.fpIsUpdateEnabled()) {
            return;
        }
        if (!CHECK_RUNNING.compareAndSet(false, true)) {
            return;
        }
        boolean dark = fpIsNightConfig(act);
        UPDATE_EXECUTOR.execute(new CheckReleaseTask(actRef, act.getApplicationContext(), false, dark));
    }

    static void fpDoCheckRelease(WeakReference<Activity> actRef, Context app, boolean manual, boolean dark) {
        try {
            long curCode = fpGetCurrentVersionCode(app);
            String curVerName = fpGetCurrentVersionName(app);
            String certSha256Prefix = fpGetCurrentCertSha256Prefix(app);
            String releaseUrlStr = AnalyticsConfig.RELEASE_URL;
            URL url = new URL(releaseUrlStr);
            String expectedHost = url.getHost();
            String siteUrl = "https://" + expectedHost + "/";

            String respText = fpFetchReleaseJson(app, url, curCode, curVerName, certSha256Prefix);
            if (respText == null || respText.isEmpty()) {
                if (manual) {
                    fpPostToast(app, "检查更新失败，请检查车机网络连接");
                }
                return;
            }
            app.getSharedPreferences(PREF_UPDATE, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_LAST_CHECK_MS, System.currentTimeMillis())
                    .apply();

            JSONObject manifest = AnalyticsPolicy.fpParseReleaseManifest(respText, curCode, expectedHost);
            if (manifest == null) {
                if (manual) {
                    fpPostToast(app, "更新清单校验未通过，请稍后重试");
                }
                return;
            }

            boolean hasUpdate = manifest.optBoolean("has_update", false);
            long remoteCode = manifest.optLong("version_code", 0L);
            boolean force = manifest.optBoolean("force", false);
            if (!hasUpdate) {
                if (manual) {
                    fpPostToast(app, "当前已是最新版本（v" + curVerName + "）");
                }
                return;
            }

            if (!manual && !force) {
                long ignoredCode = app.getSharedPreferences(PREF_UPDATE, Context.MODE_PRIVATE)
                        .getLong(KEY_IGNORED_CODE, 0L);
                if (ignoredCode == remoteCode) {
                    return;
                }
            }

            new Handler(Looper.getMainLooper()).post(new ShowUpdateDialogRunnable(actRef, manifest, curVerName, siteUrl, dark));
        } catch (Throwable ignored) {
            if (manual) {
                fpPostToast(app, "检查更新出现异常，请稍后重试");
            }
        } finally {
            CHECK_RUNNING.set(false);
        }
    }

    private static String fpFetchReleaseJson(
            Context app, URL url, long curCode, String curVerName, String certSha256Prefix) {
        List<String> routes = EdgeRouteManager.fpBuildStagedRoutes(app);
        String ua = AnalyticsPolicy.fpBuildReleaseUserAgent(curVerName, curCode);
        String safeVerHeader = AnalyticsPolicy.fpSanitizeHeaderValue(curVerName, 32);
        String safeCertHeader = AnalyticsPolicy.fpSanitizeHeaderValue(certSha256Prefix, 64);
        for (int i = 0; i < routes.size(); i++) {
            String pinnedIp = routes.get(i);
            HttpsURLConnection conn = null;
            try {
                conn = EdgeRouteManager.fpOpenPinnedConnection(url, pinnedIp);
                conn.setRequestMethod("GET");
                conn.setConnectTimeout(8_000);
                conn.setReadTimeout(12_000);
                conn.setUseCaches(false);
                conn.setInstanceFollowRedirects(false);
                conn.setRequestProperty("User-Agent", ua);
                conn.setRequestProperty("Accept", "application/json");
                conn.setRequestProperty(AnalyticsConfig.API_KEY_HEADER, AnalyticsConfig.API_KEY);
                if (curCode > 0L) {
                    conn.setRequestProperty("X-App-Version-Code", String.valueOf(curCode));
                }
                if (!safeVerHeader.isEmpty()) {
                    conn.setRequestProperty("X-App-Version-Name", safeVerHeader);
                }
                if (!safeCertHeader.isEmpty()) {
                    conn.setRequestProperty("X-App-Cert-Sha256", safeCertHeader);
                }
                int code = conn.getResponseCode();
                if (code == 200) {
                    String body = fpReadTextQuiet(conn.getInputStream(), 64 * 1024);
                    if (body != null && !body.isEmpty()) {
                        try {
                            JSONObject raw = new JSONObject(body);
                            if (raw.optInt("code", -1) == 0) {
                                EdgeRouteManager.fpMarkRouteSuccess(app, pinnedIp);
                                EdgeRouteManager.fpSaveServerNodes(app, raw);
                                return body;
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                } else {
                    // 非 200 响应主动关闭错误流，防止底层连接/解压流未显式关闭触发资源回收警告
                    fpCloseQuietly(conn.getErrorStream());
                    if (code >= 400 && code < 500 && code != 429) {
                        return "";
                    }
                }
                EdgeRouteManager.fpMarkRouteFailure(app, pinnedIp);
            } catch (Throwable ignored) {
                EdgeRouteManager.fpMarkRouteFailure(app, pinnedIp);
            } finally {
                if (conn != null) {
                    try {
                        conn.disconnect();
                    } catch (Throwable ignored) {
                    }
                }
            }
        }
        return "";
    }

    static void fpShowUpdateDialog(Activity activity, JSONObject manifest, String curVerName, String siteUrl, boolean dark) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        Dialog existing = activeUpdateDialogRef.get();
        if (existing != null && existing.isShowing()) {
            return;
        }
        try {
            final String newVerName = manifest.optString("version_name", "");
            final long newVerCode = manifest.optLong("version_code", 0L);
            final String changelog = manifest.optString("changelog", "包含性能优化与车型适配修复。");
            final long sizeBytes = manifest.optLong("size_bytes", 0L);
            final boolean force = manifest.optBoolean("force", false);
            final boolean uninstallRequired = manifest.optBoolean("uninstall_required", false);
            final String installHint = AnalyticsPolicy.fpSafeTrim(manifest.optString("install_hint", ""));

            int panelBg = dark ? 0xFF0C111B : 0xFFF8FAFC;
            int panelBorder = dark ? 0x4A38E8C6 : 0x330D9488;
            int surfaceBg = dark ? 0xFF141C29 : Color.WHITE;
            int surfaceBorder = dark ? 0x268CEAD8 : 0xFFCBD5E1;
            int textPrimary = dark ? 0xFFF1F6FA : 0xFF0F172A;
            int textMuted = dark ? 0xFF8FA0B5 : 0xFF475569;
            int accent = dark ? 0xFF38E8C6 : 0xFF0D9488;
            int onAccent = dark ? 0xFF061A18 : Color.WHITE;

            LinearLayout card = new LinearLayout(activity);
            card.setOrientation(LinearLayout.VERTICAL);
            card.setBackground(fpBox(activity, panelBg, panelBorder, 18));
            card.setPadding(fpDp(activity, 22), fpDp(activity, 20), fpDp(activity, 22), fpDp(activity, 18));

            // 标题 + 版本徽章
            LinearLayout titleRow = new LinearLayout(activity);
            titleRow.setOrientation(LinearLayout.HORIZONTAL);
            titleRow.setGravity(Gravity.CENTER_VERTICAL);
            TextView titleView = new TextView(activity);
            titleView.setText("发现新版本");
            titleView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 20f);
            titleView.setTypeface(Typeface.DEFAULT_BOLD);
            titleView.setTextColor(textPrimary);
            titleRow.addView(titleView);

            TextView verBadge = new TextView(activity);
            verBadge.setText("v" + curVerName + "  →  v" + newVerName);
            verBadge.setTextSize(TypedValue.COMPLEX_UNIT_SP, 12.5f);
            verBadge.setTypeface(Typeface.DEFAULT_BOLD);
            verBadge.setTextColor(accent);
            verBadge.setPadding(fpDp(activity, 10), fpDp(activity, 4), fpDp(activity, 10), fpDp(activity, 4));
            verBadge.setBackground(fpBox(activity, dark ? 0x2238E8C6 : 0x1A0D9488, dark ? 0x4A38E8C6 : 0x420D9488, 9));
            LinearLayout.LayoutParams vbLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            vbLp.leftMargin = fpDp(activity, 12);
            titleRow.addView(verBadge, vbLp);
            card.addView(titleRow);

            // 官网地址与安装方式引导条（不支持应用内直接安装，统一引导前往官网下载；跨签名时支持服务端切换为卸载重装提醒）
            TextView siteBox = new TextView(activity);
            String sizePart = sizeBytes > 0L
                    ? String.format(Locale.US, "（约 %.1f MB）", sizeBytes / (1024.0 * 1024.0))
                    : "";
            String guideText;
            if (!installHint.isEmpty()) {
                guideText = installHint + sizePart + "：\n" + siteUrl;
            } else if (uninstallRequired) {
                guideText = "检测到正式签名变更，请先卸载旧版，再前往官网下载并安装最新安装包" + sizePart + "：\n" + siteUrl;
            } else {
                guideText = "请前往官网下载最新安装包" + sizePart + "，并通过 ADB / 车机安装工具覆盖安装：\n" + siteUrl;
            }
            siteBox.setText(guideText);
            siteBox.setTextSize(TypedValue.COMPLEX_UNIT_SP, 13.5f);
            int boxTextColor = uninstallRequired
                    ? (dark ? 0xFFFCD34D : 0xFFB45309)
                    : accent;
            int boxFillColor = uninstallRequired
                    ? (dark ? 0x26F59E0B : 0x1AF59E0B)
                    : (dark ? 0x1A38E8C6 : 0x140D9488);
            int boxBorderColor = uninstallRequired
                    ? (dark ? 0x80F59E0B : 0x66D97706)
                    : (dark ? 0x4538E8C6 : 0x3A0D9488);
            siteBox.setTextColor(boxTextColor);
            siteBox.setLineSpacing(fpDp(activity, 3), 1.0f);
            siteBox.setPadding(fpDp(activity, 14), fpDp(activity, 10), fpDp(activity, 14), fpDp(activity, 10));
            siteBox.setBackground(fpBox(activity, boxFillColor, boxBorderColor, 12));
            LinearLayout.LayoutParams siteLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            siteLp.topMargin = fpDp(activity, 10);
            siteLp.bottomMargin = fpDp(activity, 12);
            card.addView(siteBox, siteLp);

            // 更新说明区（可滚动）
            ScrollView logScroll = new ScrollView(activity);
            logScroll.setBackground(fpBox(activity, surfaceBg, surfaceBorder, 12));
            logScroll.setPadding(fpDp(activity, 14), fpDp(activity, 12), fpDp(activity, 14), fpDp(activity, 12));
            TextView logView = new TextView(activity);
            logView.setText(changelog.isEmpty() ? "包含车机适配优化与问题修复。" : changelog);
            logView.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14.5f);
            logView.setTextColor(textPrimary);
            logView.setLineSpacing(fpDp(activity, 4), 1.0f);
            logScroll.addView(logView, new ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            LinearLayout.LayoutParams logLp = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.0f);
            logLp.bottomMargin = fpDp(activity, 14);
            card.addView(logScroll, logLp);

            // 底部按钮行：忽略此版本 / 稍后提醒 / 复制官网地址 / 前往官网下载
            LinearLayout btnRow = new LinearLayout(activity);
            btnRow.setOrientation(LinearLayout.HORIZONTAL);
            btnRow.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);

            TextView ignoreBtn = null;
            if (!force) {
                ignoreBtn = fpMakeBtn(activity, "忽略此版本", false, dark, surfaceBg, surfaceBorder, textMuted, onAccent);
                LinearLayout.LayoutParams igLp = new LinearLayout.LayoutParams(0, fpDp(activity, 46), 0.9f);
                igLp.rightMargin = fpDp(activity, 8);
                btnRow.addView(ignoreBtn, igLp);
            }

            TextView laterBtn = fpMakeBtn(activity, "稍后提醒", false, dark, surfaceBg, surfaceBorder, textPrimary, onAccent);
            LinearLayout.LayoutParams laterLp = new LinearLayout.LayoutParams(0, fpDp(activity, 46), 0.85f);
            laterLp.rightMargin = fpDp(activity, 8);
            btnRow.addView(laterBtn, laterLp);

            TextView copyBtn = fpMakeBtn(activity, "复制官网地址", false, dark, surfaceBg, surfaceBorder, accent, onAccent);
            LinearLayout.LayoutParams copyLp = new LinearLayout.LayoutParams(0, fpDp(activity, 46), 1.05f);
            copyLp.rightMargin = fpDp(activity, 8);
            btnRow.addView(copyBtn, copyLp);

            TextView openBtn = fpMakeBtn(activity, "前往官网下载", true, dark, surfaceBg, surfaceBorder, textPrimary, onAccent);
            LinearLayout.LayoutParams openLp = new LinearLayout.LayoutParams(0, fpDp(activity, 46), 1.2f);
            btnRow.addView(openBtn, openLp);
            card.addView(btnRow);

            Dialog dialog;
            try {
                dialog = AuroraDialogBuilder.fpCreateModalDialog(activity, card, dark, 680, 0.84f);
            } catch (Throwable ignored) {
                dialog = new Dialog(activity);
                dialog.requestWindowFeature(android.view.Window.FEATURE_NO_TITLE);
                dialog.setContentView(card);
            }
            dialog.setCancelable(!force);
            dialog.setCanceledOnTouchOutside(!force);
            activeUpdateDialogRef = new WeakReference<Dialog>(dialog);

            if (ignoreBtn != null) {
                ignoreBtn.setOnClickListener(new IgnoreClickListener(activity.getApplicationContext(), newVerCode, dialog));
            }
            laterBtn.setOnClickListener(new DismissDialogClickListener(dialog));
            copyBtn.setOnClickListener(new CopySiteClickListener(activity.getApplicationContext(), siteUrl));
            openBtn.setOnClickListener(new OpenSiteClickListener(activity, siteUrl, dialog));

            dialog.show();
        } catch (Throwable ignored) {
        }
    }

    static void fpCopySiteUrl(Context app, String siteUrl) {
        try {
            ClipboardManager cm = (ClipboardManager) app.getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("ZCarPlay Official Site", siteUrl));
            }
            Toast.makeText(app, "已复制官网地址：" + siteUrl, Toast.LENGTH_LONG).show();
        } catch (Throwable ignored) {
        }
    }

    private static long fpGetCurrentVersionCode(Context app) {
        try {
            PackageInfo pi = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
            if (pi != null) {
                return Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
            }
        } catch (Throwable ignored) {
        }
        return 0L;
    }

    private static String fpGetCurrentVersionName(Context app) {
        try {
            PackageInfo pi = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
            if (pi != null && pi.versionName != null) {
                return pi.versionName;
            }
        } catch (Throwable ignored) {
        }
        return "1.0";
    }

    /** 读取当前 APK 签名证书 SHA-256 前 16 位（小写 hex），用于服务端精确区分新旧签名代际。 */
    @SuppressWarnings("deprecation")
    private static String fpGetCurrentCertSha256Prefix(Context app) {
        String cached = cachedCertSha256Prefix;
        if (cached != null) {
            return cached;
        }
        if (app == null) {
            return "";
        }
        try {
            PackageManager pm = app.getPackageManager();
            String pkg = app.getPackageName();
            if (pm == null || pkg == null) {
                return "";
            }
            Signature[] signers = null;
            if (Build.VERSION.SDK_INT >= 28) {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNING_CERTIFICATES);
                SigningInfo si = pi != null ? pi.signingInfo : null;
                if (si != null) {
                    signers = si.getApkContentsSigners();
                    if (signers == null || signers.length == 0) {
                        signers = si.getSigningCertificateHistory();
                    }
                }
            } else {
                PackageInfo pi = pm.getPackageInfo(pkg, PackageManager.GET_SIGNATURES);
                if (pi != null) {
                    signers = pi.signatures;
                }
            }
            if (signers != null && signers.length > 0 && signers[0] != null) {
                String prefix = AnalyticsPolicy.fpSha256HexPrefix(signers[0].toByteArray(), 16);
                if (prefix.length() == 16) {
                    cachedCertSha256Prefix = prefix;
                    return prefix;
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static boolean fpIsNightConfig(Context ctx) {
        if (ctx == null) {
            return true;
        }
        try {
            Object val = ctx.getClass().getMethod("getCurrentAppNight").invoke(ctx);
            if (val instanceof Boolean) {
                return ((Boolean) val).booleanValue();
            }
        } catch (Throwable ignored) {
        }
        try {
            Class<?> rtCls = Class.forName("com.shilapi.xcertplay.AppAppearanceRuntime");
            Object inst = rtCls.getField("INSTANCE").get(null);
            if (inst != null) {
                Object val = rtCls.getMethod("fpPeerDark").invoke(inst);
                if (val instanceof Boolean) {
                    return ((Boolean) val).booleanValue();
                }
            }
        } catch (Throwable ignored) {
        }
        try {
            int mode = ctx.getResources().getConfiguration().uiMode
                    & android.content.res.Configuration.UI_MODE_NIGHT_MASK;
            return mode == android.content.res.Configuration.UI_MODE_NIGHT_YES;
        } catch (Throwable ignored) {
            return true;
        }
    }

    private static void fpCloseQuietly(InputStream is) {
        if (is == null) return;
        try { is.close(); } catch (Throwable ignored) {}
    }

    private static String fpReadTextQuiet(InputStream is, int maxBytes) {
        if (is == null) return "";
        try {
            ByteArrayOutputStream bos = new ByteArrayOutputStream();
            byte[] buf = new byte[2048];
            int n;
            int total = 0;
            while ((n = is.read(buf)) > 0 && total < maxBytes) {
                bos.write(buf, 0, n);
                total += n;
            }
            return new String(bos.toByteArray(), StandardCharsets.UTF_8);
        } catch (Throwable ignored) {
            return "";
        } finally {
            try { is.close(); } catch (Throwable ignored) {}
        }
    }

    private static void fpPostToast(Context app, String msg) {
        new Handler(Looper.getMainLooper()).post(new ToastRunnable(app, msg));
    }

    private static TextView fpMakeBtn(
            Context ctx, String label, boolean primary, boolean dark,
            int surfaceBg, int surfaceBorder, int textColor, int onAccent) {
        TextView tv = new TextView(ctx);
        tv.setText(label);
        tv.setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f);
        tv.setTypeface(Typeface.DEFAULT_BOLD);
        tv.setGravity(Gravity.CENTER);
        tv.setSingleLine(true);
        tv.setClickable(true);
        tv.setFocusable(true);
        if (primary) {
            tv.setTextColor(onAccent);
            int[] cols = dark
                    ? new int[] { 0xFF5FF5D8, 0xFF32E2C3, 0xFF18BDA8 }
                    : new int[] { 0xFF14B8A6, 0xFF0D9488, 0xFF0F766E };
            GradientDrawable bg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, cols);
            bg.setCornerRadius(fpDp(ctx, 12));
            bg.setStroke(Math.max(1, fpDp(ctx, 1)), dark ? 0x66B8FFF0 : 0x330F766E);
            tv.setBackground(bg);
        } else {
            tv.setTextColor(textColor);
            tv.setBackground(fpBox(ctx, surfaceBg, surfaceBorder, 12));
        }
        return tv;
    }

    private static GradientDrawable fpBox(Context ctx, int fill, int stroke, int radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(fpDp(ctx, radiusDp));
        d.setStroke(Math.max(1, fpDp(ctx, 1)), stroke);
        return d;
    }

    private static int fpDp(Context ctx, int dp) {
        return Math.round(dp * ctx.getResources().getDisplayMetrics().density);
    }

    private static final class UpdateThreadFactory implements ThreadFactory {
        @Override
        public Thread newThread(Runnable r) {
            Thread t = new Thread(r, "fp-app-update");
            t.setDaemon(true);
            return t;
        }
    }

    private static final class StartupCheckRunnable implements Runnable {
        private final WeakReference<Activity> actRef;
        StartupCheckRunnable(WeakReference<Activity> actRef) { this.actRef = actRef; }
        @Override public void run() { fpRunAutoCheck(actRef); }
    }

    private static final class CheckReleaseTask implements Runnable {
        private final WeakReference<Activity> actRef;
        private final Context app;
        private final boolean manual;
        private final boolean dark;
        CheckReleaseTask(WeakReference<Activity> actRef, Context app, boolean manual, boolean dark) {
            this.actRef = actRef; this.app = app; this.manual = manual; this.dark = dark;
        }
        @Override public void run() { fpDoCheckRelease(actRef, app, manual, dark); }
    }

    private static final class ShowUpdateDialogRunnable implements Runnable {
        private final WeakReference<Activity> actRef;
        private final JSONObject manifest;
        private final String curVerName;
        private final String siteUrl;
        private final boolean dark;
        ShowUpdateDialogRunnable(WeakReference<Activity> actRef, JSONObject manifest, String curVerName, String siteUrl, boolean dark) {
            this.actRef = actRef; this.manifest = manifest; this.curVerName = curVerName; this.siteUrl = siteUrl; this.dark = dark;
        }
        @Override public void run() {
            Activity act = actRef.get();
            if (act != null && !act.isFinishing() && !act.isDestroyed()) {
                fpShowUpdateDialog(act, manifest, curVerName, siteUrl, dark);
            }
        }
    }

    private static final class ToastRunnable implements Runnable {
        private final Context app;
        private final String msg;
        ToastRunnable(Context app, String msg) { this.app = app; this.msg = msg; }
        @Override public void run() {
            try { Toast.makeText(app, msg, Toast.LENGTH_LONG).show(); } catch (Throwable ignored) {}
        }
    }

    private static final class IgnoreClickListener implements View.OnClickListener {
        private final Context app;
        private final long remoteCode;
        private final WeakReference<Dialog> dialogRef;
        IgnoreClickListener(Context app, long remoteCode, Dialog dialog) {
            this.app = app; this.remoteCode = remoteCode; this.dialogRef = new WeakReference<Dialog>(dialog);
        }
        @Override public void onClick(View v) {
            try {
                app.getSharedPreferences(PREF_UPDATE, Context.MODE_PRIVATE).edit().putLong(KEY_IGNORED_CODE, remoteCode).apply();
            } catch (Throwable ignored) {}
            Dialog d = dialogRef.get();
            if (d != null && d.isShowing()) d.dismiss();
        }
    }

    private static final class DismissDialogClickListener implements View.OnClickListener {
        private final WeakReference<Dialog> dialogRef;
        DismissDialogClickListener(Dialog dialog) { this.dialogRef = new WeakReference<Dialog>(dialog); }
        @Override public void onClick(View v) {
            Dialog d = dialogRef.get();
            if (d != null && d.isShowing()) d.dismiss();
        }
    }

    private static final class CopySiteClickListener implements View.OnClickListener {
        private final Context app;
        private final String siteUrl;
        CopySiteClickListener(Context app, String siteUrl) { this.app = app; this.siteUrl = siteUrl; }
        @Override public void onClick(View v) { fpCopySiteUrl(app, siteUrl); }
    }

    private static final class OpenSiteClickListener implements View.OnClickListener {
        private final WeakReference<Activity> actRef;
        private final String siteUrl;
        private final WeakReference<Dialog> dialogRef;
        OpenSiteClickListener(Activity act, String siteUrl, Dialog dialog) {
            this.actRef = new WeakReference<Activity>(act);
            this.siteUrl = siteUrl;
            this.dialogRef = new WeakReference<Dialog>(dialog);
        }
        @Override public void onClick(View v) {
            Activity act = actRef.get();
            if (act == null || act.isFinishing() || act.isDestroyed()) return;
            try {
                Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(siteUrl));
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                act.startActivity(intent);
                Dialog d = dialogRef.get();
                if (d != null && d.isShowing()) d.dismiss();
            } catch (Throwable ignored) {
                // 车机未安装默认浏览器时自动复制官网地址并给出提示
                fpCopySiteUrl(act.getApplicationContext(), siteUrl);
            }
        }
    }
}
