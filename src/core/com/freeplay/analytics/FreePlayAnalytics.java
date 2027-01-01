package com.freeplay.analytics;

import android.app.Activity;
import android.app.ActivityManager;
import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.os.Bundle;
import android.os.Debug;
import android.os.Handler;
import android.os.Looper;
import android.os.Process;
import android.os.SystemClock;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.text.SimpleDateFormat;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * FreePlay 埋点与诊断日志总控入口（标准用户态兼容）：
 * 1. 冷启动初始化：后台预热标准用户态设备/车型画像、注册全局崩溃捕获、网络恢复补传、延迟 4 秒上报 startup_baseline；
 * 2. CarPlay 会话全生命周期埋点：通过宿主公共 SDK ProtocolHook 无感监听 device_info / active / video_ready / ended / transport_error，
 *    自动记录连接耗时、首帧耗时、投屏时长与传输异常（严格不上传用户设备人名）；
 * 3. 诊断日志自动随行上报：自动采集已加载扩展清单、宿主 logs/diplay.log 脱敏尾部、上次崩溃记录 logs/last-crash.txt、
 *    Android 11+ 自有进程历史退出原因，在退后台/会话结束/异常时打包上报至 FreePlay 日志服务器。
 */
public final class FreePlayAnalytics {
    private static final String PREF_STATE = "fp_analytics_state";
    private static final String KEY_LAUNCH_COUNT = "launch_count";
    private static final String KEY_LAST_CRASH_MTIME = "last_crash_mtime";
    private static final String HOOK_EXT_ID = "freeplay.analytics.observer";
    private static final int MAX_LOG_TAIL_LINES = 140;
    private static final int MAX_LOGCAT_LINES = 60;
    private static final int MAX_SESSION_BREADCRUMBS = 24;
    private static final long STARTUP_BASELINE_DELAY_MS = 4_000L;
    private static final long TEARDOWN_RACE_WINDOW_MS = 3_000L;
    private static final long WIRED_TEARDOWN_RACE_WINDOW_MS = 8_000L;
    private static final long STAGE_BREADCRUMB_MIN_INTERVAL_MS = 800L;

    private static final AtomicBoolean INITIALIZED = new AtomicBoolean(false);
    private static final AtomicBoolean BASELINE_QUEUED = new AtomicBoolean(false);
    private static final AtomicInteger LIVE_ACTIVITIES = new AtomicInteger(0);
    private static final AtomicInteger SESSION_CONNECTED_COUNT = new AtomicInteger(0);
    private static final AtomicInteger SESSION_ERROR_COUNT = new AtomicInteger(0);
    private static final Object SESSION_STATS_LOCK = new Object();
    private static final ArrayDeque<String> SESSION_BREADCRUMBS = new ArrayDeque<String>(MAX_SESSION_BREADCRUMBS + 2);

    private static volatile Context appContext;
    private static volatile long processStartElapsedMs;
    private static volatile long currentSessionStartMs;
    private static volatile long currentSessionActiveMs;
    private static volatile boolean currentSessionSawBackground;
    private static volatile boolean currentSessionFirstFrameReported;
    private static volatile long lastForegroundResumeElapsedMs;
    private static volatile long lastNormalEndElapsedMs;
    private static volatile long lastTransportErrorClosedSessionElapsedMs;
    private static volatile long totalConnectedDurationSec;
    private static volatile String lastPeerModel = "";
    private static volatile String lastSessionState = "idle";
    private static volatile String lastConnectionStage = "";
    private static volatile long lastConnectionStageBreadcrumbMs;
    private static volatile String lastTransportError = "";
    private static volatile long lastUsageFlushMs;

    private FreePlayAnalytics() {
    }

    private static final class FeedbackPayloadBuilder implements TelemetryQueueClient.FeedbackPayloadSupplier {
        private final Context app;
        private final JSONObject sanitizedFeedback;
        private final boolean includeDiagnostics;

        FeedbackPayloadBuilder(Context app, JSONObject sanitizedFeedback, boolean includeDiagnostics) {
            this.app = app;
            this.sanitizedFeedback = sanitizedFeedback;
            this.includeDiagnostics = includeDiagnostics;
        }

        @Override
        public JSONObject fpBuildFeedbackPayload() {
            return fpAssembleFeedbackPayload(app, sanitizedFeedback, includeDiagnostics);
        }
    }

    private static final class FeedbackErrorDeliver implements Runnable {
        private final TelemetryQueueClient.FeedbackSubmitCallback callback;
        private final int statusCode;
        private final String message;

        FeedbackErrorDeliver(TelemetryQueueClient.FeedbackSubmitCallback callback, int statusCode, String message) {
            this.callback = callback;
            this.statusCode = statusCode;
            this.message = message;
        }

        @Override
        public void run() {
            if (callback != null) {
                try {
                    callback.fpOnFeedbackResult(statusCode, message);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** 提交应用内意见反馈（走 FreePlay 专属域名与四级优选加速链路，不阻塞主线程）。 */
    public static void fpSubmitFeedbackAsync(
            Context context,
            List<String> tags,
            String content,
            String contact,
            boolean includeDiagnostics,
            TelemetryQueueClient.FeedbackSubmitCallback callback) {
        if (context == null || !AnalyticsConfig.fpIsEnabled()) {
            fpPostFeedbackError(callback, -2, "当前版本未启用反馈通道");
            return;
        }
        JSONObject sanitized = AnalyticsPolicy.fpSanitizeFeedback(
                tags, content, contact, includeDiagnostics, AnalyticsConfig.API_KEY);
        if (sanitized == null) {
            fpPostFeedbackError(callback, -2, "请至少选择一个问题分类或填写反馈说明");
            return;
        }
        Context app = context.getApplicationContext();
        fpBootstrap(app);
        TelemetryQueueClient.fpInstance().fpSubmitFeedbackAsync(
                new FeedbackPayloadBuilder(app, sanitized, includeDiagnostics),
                callback);
    }

    private static void fpPostFeedbackError(
            TelemetryQueueClient.FeedbackSubmitCallback callback,
            int statusCode,
            String message) {
        if (callback == null) {
            return;
        }
        try {
            new Handler(Looper.getMainLooper()).post(new FeedbackErrorDeliver(callback, statusCode, message));
        } catch (Throwable ignored) {
        }
    }

    private static JSONObject fpAssembleFeedbackPayload(
            Context app,
            JSONObject sanitizedFeedback,
            boolean includeDiagnostics) {
        String reason = AnalyticsPolicy.fpBuildFeedbackReason(sanitizedFeedback);
        JSONObject root;
        if (includeDiagnostics) {
            root = fpAssemblePayload(app, "feedback", reason, false, "", false);
        } else {
            root = fpBuildMinimalFeedbackPayload(app, reason);
        }
        try {
            root.put("feedback", sanitizedFeedback);
        } catch (Throwable ignored) {
        }
        return root;
    }

    /** 用户取消勾选“附带诊断日志”时，仅发送最小必要元信息与匿名标识，不附带 VIN、权限与日志。 */
    private static JSONObject fpBuildMinimalFeedbackPayload(Context app, String reason) {
        JSONObject root = new JSONObject();
        try {
            root.put("app_id", AnalyticsConfig.APP_ID);
            root.put("app_name", AnalyticsConfig.APP_DISPLAY_NAME);
            root.put("package_name", app.getPackageName());
            String verName = "1.0";
            long verCode = 0L;
            try {
                PackageInfo pi = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
                if (pi != null) {
                    if (pi.versionName != null) {
                        verName = pi.versionName;
                    }
                    verCode = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
                }
            } catch (Throwable ignored) {
            }
            root.put("version_name", verName);
            root.put("version_code", verCode);
            root.put("event_type", "feedback");
            root.put("reason", AnalyticsPolicy.fpScrubSensitive(
                    AnalyticsPolicy.fpTrimUtf8Bytes(reason == null ? "用户意见反馈" : reason, 240),
                    AnalyticsConfig.API_KEY));
            root.put("has_error", false);
            root.put("client_time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));

            String installId = DeviceProfileCollector.fpGetInstallId(app);
            String[] anonId = AnalyticsPolicy.fpResolveVehicleId("", "", "", installId);
            JSONObject vehicle = new JSONObject();
            vehicle.put("vehicle_id", anonId[0]);
            vehicle.put("vehicle_id_source", anonId[1]);
            vehicle.put("vehicle_slug", AnalyticsPolicy.fpSanitizeSlug(Build.MODEL, "unknown_vehicle", 64));
            vehicle.put("display_label", Build.MODEL == null ? "未知设备" : Build.MODEL);
            vehicle.put("install_id", installId);
            vehicle.put("model", Build.MODEL == null ? "" : Build.MODEL);
            vehicle.put("android_release", Build.VERSION.RELEASE == null ? "" : Build.VERSION.RELEASE);
            vehicle.put("sdk_int", Build.VERSION.SDK_INT);
            vehicle.put("aosp_privileged_mode", false);
            root.put("vehicle", vehicle);
        } catch (Throwable ignored) {
        }
        return root;
    }

    /** 记录内置扩展热开关切换事件，便于定位扩展卸载/热重载耗时与异常。 */
    public static void fpReportExtensionToggle(
            Context context,
            String extId,
            boolean targetEnabled,
            boolean hotOk,
            long elapsedMs) {
        if (context == null || !AnalyticsConfig.fpIsEnabled()) {
            return;
        }
        try {
            Context app = context.getApplicationContext();
            fpBootstrap(app);
            String safeId = extId == null ? "unknown" : extId.trim();
            String action = targetEnabled ? "启用" : "禁用";
            String reason = "扩展开关: " + safeId + " -> " + action
                    + " (hot=" + hotOk + ", " + Math.max(0L, elapsedMs) + "ms)";
            fpRecordBreadcrumb("ext=" + safeId + "->" + (targetEnabled ? "on" : "off")
                    + " hot=" + hotOk + " " + Math.max(0L, elapsedMs) + "ms");
            String throttleKey = "ext_toggle:" + safeId + ":" + targetEnabled;
            TelemetryQueueClient.fpInstance().fpEnqueueAsync(
                    "extension_toggle",
                    reason,
                    !hotOk,
                    hotOk ? "" : ("热切换未立即生效: " + safeId + " -> " + action),
                    throttleKey,
                    3_000L);
        } catch (Throwable ignored) {
        }
    }

    /** 由主界面冷启动阶段调用，幂等防重入，不阻塞主线程。 */
    public static void fpBootstrap(Context context) {
        if (context == null || !AnalyticsConfig.fpIsEnabled()) {
            return;
        }
        final Context app = context.getApplicationContext();
        appContext = app;
        if (!INITIALIZED.compareAndSet(false, true)) {
            TelemetryQueueClient.fpInstance().fpFlushAsync(false);
            return;
        }
        processStartElapsedMs = SystemClock.elapsedRealtime();

        try {
            SharedPreferences sp = app.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
            int launches = sp.getInt(KEY_LAUNCH_COUNT, 0) + 1;
            sp.edit().putInt(KEY_LAUNCH_COUNT, launches).apply();
        } catch (Throwable ignored) {
        }

        DeviceProfileCollector.fpWarmUpAsync(app);
        TelemetryQueueClient.fpInstance().fpInit(app, new TelemetryQueueClient.SnapshotFactory() {
            @Override
            public JSONObject fpBuildPayload(
                    String eventType,
                    String reason,
                    boolean hasError,
                    String errorDetail,
                    boolean crashFastPath) {
                return fpAssemblePayload(app, eventType, reason, hasError, errorDetail, crashFastPath);
            }
        });

        fpRegisterSessionProtocolHook();
        fpRegisterLifecycleCallbacks(app);

        // 等待内置 10 个扩展挂载完毕后再上报冷启动基线与历史崩溃（落盘确认后再推进崩溃文件游标）
        new Handler(Looper.getMainLooper()).postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!BASELINE_QUEUED.compareAndSet(false, true)) {
                    return;
                }
                final long[] crashMtimeHolder = new long[1];
                String prevCrash = fpPeekUnreportedCrashFile(app, crashMtimeHolder);
                boolean hasPrevCrash = !prevCrash.isEmpty();
                Runnable commitCursor = hasPrevCrash && crashMtimeHolder[0] > 0L
                        ? new Runnable() {
                            @Override
                            public void run() {
                                fpCommitCrashReportedMtime(app, crashMtimeHolder[0]);
                            }
                        }
                        : null;
                TelemetryQueueClient.fpInstance().fpEnqueueAsync(
                        "startup_baseline",
                        hasPrevCrash ? "冷启动基线（含上次崩溃记录）" : "应用冷启动基线",
                        hasPrevCrash,
                        prevCrash,
                        null,
                        0L,
                        commitCursor);
            }
        }, STARTUP_BASELINE_DELAY_MS);
    }

    /** 通过反射向宿主公共 SDK PluginRegistry 注册 ProtocolHook，零侵入接收 CarPlay 会话生命周期事件。 */
    private static void fpRegisterSessionProtocolHook() {
        try {
            Class<?> registryCls = Class.forName("com.zcplay.plugin.sdk.PluginRegistry");
            Class<?> hookIface = Class.forName("com.zcplay.plugin.sdk.ProtocolHook");
            Field instField = registryCls.getField("INSTANCE");
            Object registry = instField.get(null);
            if (registry == null) {
                return;
            }
            Object proxy = Proxy.newProxyInstance(
                    hookIface.getClassLoader(),
                    new Class<?>[] { hookIface },
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxyObj, Method method, Object[] args) {
                            String name = method.getName();
                            if ("getExtensionId".equals(name)) {
                                return HOOK_EXT_ID;
                            }
                            if ("onSessionEvent".equals(name) && args != null && args.length == 1 && args[0] != null) {
                                fpHandleSessionEvent(args[0]);
                                return null;
                            }
                            if ("patchAirPlayInfoPlist".equals(name)) {
                                return null;
                            }
                            if ("toString".equals(name)) {
                                return "FreePlayAnalyticsProtocolHook";
                            }
                            if ("hashCode".equals(name)) {
                                return Integer.valueOf(System.identityHashCode(proxyObj));
                            }
                            if ("equals".equals(name)) {
                                return Boolean.valueOf(args != null && args.length == 1 && proxyObj == args[0]);
                            }
                            return null;
                        }
                    });
            Method registerMethod = registryCls.getMethod("registerProtocolHook", hookIface);
            registerMethod.invoke(registry, proxy);
        } catch (Throwable ignored) {
        }
    }

    private static void fpHandleSessionEvent(Object eventObj) {
        try {
            String state = fpInvokeStringGetter(eventObj, "getState");
            String detail = fpInvokeStringGetter(eventObj, "getDetail");
            // 严禁读取或上传 event.getDeviceName()（包含用户 iPhone 个人昵称）
            if (state.isEmpty()) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            lastSessionState = state;
            if ("device_info".equals(state)) {
                if (!detail.isEmpty()) {
                    lastPeerModel = AnalyticsPolicy.fpTrimUtf8Bytes(detail, 64);
                }
                synchronized (SESSION_STATS_LOCK) {
                    if (currentSessionStartMs == 0L) {
                        currentSessionStartMs = now;
                    }
                }
                fpRecordBreadcrumb("device_info" + (lastPeerModel.isEmpty() ? "" : (" model=" + lastPeerModel)));
            } else if ("active".equals(state)) {
                boolean activeInBg = LIVE_ACTIVITIES.get() <= 0;
                synchronized (SESSION_STATS_LOCK) {
                    if (currentSessionActiveMs > 0L) {
                        totalConnectedDurationSec += Math.max(0L, (now - currentSessionActiveMs) / 1000L);
                    }
                    currentSessionActiveMs = now;
                    currentSessionSawBackground = activeInBg;
                    currentSessionFirstFrameReported = false;
                    lastNormalEndElapsedMs = 0L;
                    lastTransportErrorClosedSessionElapsedMs = 0L;
                    if (currentSessionStartMs == 0L) {
                        currentSessionStartMs = now;
                    }
                }
                int count = SESSION_CONNECTED_COUNT.incrementAndGet();
                fpRecordBreadcrumb("active #" + count
                        + (activeInBg ? " bg" : "")
                        + (lastPeerModel.isEmpty() ? "" : (" " + lastPeerModel)));
            } else if ("video_ready".equals(state)) {
                long activeMs;
                boolean sawBackground;
                long fgResumeMs;
                boolean shouldReport;
                synchronized (SESSION_STATS_LOCK) {
                    activeMs = currentSessionActiveMs;
                    sawBackground = currentSessionSawBackground;
                    fgResumeMs = lastForegroundResumeElapsedMs;
                    shouldReport = activeMs > 0L && !currentSessionFirstFrameReported;
                    if (shouldReport) {
                        currentSessionFirstFrameReported = true;
                    }
                }
                if (!shouldReport) {
                    fpRecordBreadcrumb("video_ready(resume)");
                    return;
                }
                fpRecordBreadcrumb(fpFormatFirstFrameBreadcrumb(lastPeerModel, activeMs, now, sawBackground, fgResumeMs));
                String reason = fpFormatFirstFrameReason(lastPeerModel, activeMs, now, sawBackground, fgResumeMs);
                TelemetryQueueClient.fpInstance().fpEnqueueAsync(
                        "carplay_connected",
                        reason,
                        false,
                        "",
                        "carplay_connected",
                        60_000L);
            } else if ("ended".equals(state)) {
                long durSec = 0L;
                boolean wasActive;
                boolean hadFirstFrame;
                boolean skipDuplicateAfterError = false;
                synchronized (SESSION_STATS_LOCK) {
                    wasActive = currentSessionActiveMs > 0L;
                    hadFirstFrame = currentSessionFirstFrameReported;
                    if (!wasActive
                            && lastTransportErrorClosedSessionElapsedMs > 0L
                            && now >= lastTransportErrorClosedSessionElapsedMs
                            && (now - lastTransportErrorClosedSessionElapsedMs) <= TEARDOWN_RACE_WINDOW_MS) {
                        lastTransportErrorClosedSessionElapsedMs = 0L;
                        skipDuplicateAfterError = true;
                    } else if (wasActive) {
                        durSec = Math.max(0L, (now - currentSessionActiveMs) / 1000L);
                        totalConnectedDurationSec += durSec;
                        lastNormalEndElapsedMs = now;
                    }
                    currentSessionActiveMs = 0L;
                    currentSessionStartMs = 0L;
                    currentSessionSawBackground = false;
                    currentSessionFirstFrameReported = false;
                }
                if (skipDuplicateAfterError) {
                    return;
                }
                String endedPeerModel = lastPeerModel;
                lastPeerModel = "";
                fpRecordBreadcrumb("ended dur=" + durSec + "s frame=" + hadFirstFrame
                        + (endedPeerModel.isEmpty() ? "" : (" " + endedPeerModel)));
                if (!wasActive || durSec <= 0L) {
                    return;
                }
                String reason = "CarPlay 会话结束（持续 " + durSec + "s"
                        + (endedPeerModel.isEmpty() ? "" : (", " + endedPeerModel)) + "）";
                TelemetryQueueClient.fpInstance().fpEnqueueAsync(
                        "carplay_session_end",
                        reason,
                        false,
                        "",
                        "carplay_session_end",
                        30_000L);
            } else if ("transport_error".equals(state)) {
                String safeErr = AnalyticsPolicy.fpScrubSensitive(
                        AnalyticsPolicy.fpTrimUtf8Bytes(detail, 512), AnalyticsConfig.API_KEY);
                boolean wasActive;
                boolean hadFirstFrame;
                long durSec = 0L;
                String suppressedTag = null;
                synchronized (SESSION_STATS_LOCK) {
                    wasActive = currentSessionActiveMs > 0L;
                    hadFirstFrame = currentSessionFirstFrameReported;
                    if (wasActive) {
                        durSec = Math.max(0L, (now - currentSessionActiveMs) / 1000L);
                        totalConnectedDurationSec += durSec;
                        lastTransportErrorClosedSessionElapsedMs = now;
                    } else {
                        suppressedTag = fpClassifyNonActiveTransportError(safeErr, now, lastNormalEndElapsedMs);
                    }
                    currentSessionActiveMs = 0L;
                    currentSessionStartMs = 0L;
                    currentSessionSawBackground = false;
                    currentSessionFirstFrameReported = false;
                }
                if (suppressedTag != null) {
                    lastSessionState = "idle_socket_closed".equals(suppressedTag) ? "idle" : "ended";
                    fpRecordBreadcrumb(suppressedTag);
                    return;
                }
                SESSION_ERROR_COUNT.incrementAndGet();
                lastTransportError = safeErr;
                String errPeerModel = lastPeerModel;
                lastPeerModel = "";
                String errSummary = safeErr.isEmpty() ? "unknown" : AnalyticsPolicy.fpTrimUtf8Bytes(safeErr, 140);
                if (wasActive) {
                    fpRecordBreadcrumb("transport_error: " + errSummary + " dur=" + durSec + "s frame=" + hadFirstFrame
                            + (errPeerModel.isEmpty() ? "" : (" " + errPeerModel)));
                } else {
                    fpRecordBreadcrumb("transport_error: " + errSummary);
                }
                TelemetryQueueClient.fpInstance().fpEnqueueAsync(
                        "carplay_error",
                        "CarPlay 传输异常: " + (safeErr.isEmpty() ? "unknown" : AnalyticsPolicy.fpTrimUtf8Bytes(safeErr, 120)),
                        true,
                        safeErr,
                        "carplay_error:" + AnalyticsPolicy.fpTrimUtf8Bytes(safeErr, 48),
                        AnalyticsPolicy.ERROR_THROTTLE_WINDOW_MS);
            } else {
                String safeDetail = detail.isEmpty() ? "" : (" " + AnalyticsPolicy.fpScrubSensitive(
                        AnalyticsPolicy.fpTrimUtf8Bytes(detail, 120), AnalyticsConfig.API_KEY));
                fpRecordBreadcrumb("state=" + state + safeDetail);
            }
        } catch (Throwable ignored) {
        }
    }

    /** 判断错误摘要是否为底层断连导致的 Socket closed 尾随异常。 */
    public static boolean fpIsSocketClosedError(String msg) {
        return msg != null && "socket closed".equalsIgnoreCase(msg.trim());
    }

    /** 判断错误摘要是否为有线 USB NCM 拔线/关闭导致的预期断连异常。 */
    public static boolean fpIsWiredDisconnectError(String msg) {
        if (msg == null) {
            return false;
        }
        String lower = msg.trim().toLowerCase(Locale.US);
        return lower.startsWith("android could not queue the ncm read request")
                || lower.startsWith("android could not initialize the ncm read request")
                || lower.startsWith("android returned no ncm read request")
                || lower.startsWith("ncm bridge is closed")
                || lower.startsWith("ncm read failed");
    }

    /**
     * 对无活跃 CarPlay 会话时的 transport_error 做分类去重：
     * - 正常结束 3 秒窗口内的 Socket closed -> "teardown_socket_closed"
     * - 正常结束 8 秒窗口内的有线 NCM 断连 -> "teardown_usb_disconnect"（兼容部分 USB 控制器拔线后延迟上报断连）
     * - 无活跃会话的空闲监听 Socket closed -> "idle_socket_closed"
     * - 其他真实异常返回 null，正常记录 carplay_error。
     */
    public static String fpClassifyNonActiveTransportError(
            String safeErr,
            long nowElapsedMs,
            long lastNormalEndMs) {
        boolean inSocketTeardownWindow = lastNormalEndMs > 0L
                && nowElapsedMs >= lastNormalEndMs
                && (nowElapsedMs - lastNormalEndMs) <= TEARDOWN_RACE_WINDOW_MS;
        boolean inWiredTeardownWindow = lastNormalEndMs > 0L
                && nowElapsedMs >= lastNormalEndMs
                && (nowElapsedMs - lastNormalEndMs) <= WIRED_TEARDOWN_RACE_WINDOW_MS;
        if (inSocketTeardownWindow && fpIsSocketClosedError(safeErr)) {
            return "teardown_socket_closed";
        }
        if (inWiredTeardownWindow && fpIsWiredDisconnectError(safeErr)) {
            return "teardown_usb_disconnect";
        }
        if (fpIsSocketClosedError(safeErr)) {
            return "idle_socket_closed";
        }
        return null;
    }

    /** 构造首帧就绪事件的 reason，区分前台正常建连与后台建连后切回前台，避免后台等待时长污染首帧耗时指标。 */
    public static String fpFormatFirstFrameReason(
            String peerModel,
            long activeMs,
            long readyMs,
            boolean sawBackground,
            long fgResumeMs) {
        String peer = (peerModel == null || peerModel.trim().isEmpty()) ? "" : (" (" + peerModel.trim() + ")");
        long totalMs = Math.max(0L, readyMs - activeMs);
        if (!sawBackground) {
            return "CarPlay 首帧就绪" + peer + " 耗时=" + totalMs + "ms";
        }
        if (fgResumeMs >= activeMs && fgResumeMs <= readyMs) {
            long fgMs = Math.max(0L, readyMs - fgResumeMs);
            long bgWaitSec = Math.max(0L, (fgResumeMs - activeMs) / 1000L);
            return "CarPlay 后台建连首帧就绪" + peer + " 前台出帧=" + fgMs + "ms（后台等待=" + bgWaitSec + "s）";
        }
        return "CarPlay 后台建连首帧就绪" + peer + " 总耗时=" + totalMs + "ms";
    }

    /** 构造首帧就绪事件的面包屑摘要。 */
    public static String fpFormatFirstFrameBreadcrumb(
            String peerModel,
            long activeMs,
            long readyMs,
            boolean sawBackground,
            long fgResumeMs) {
        String peer = (peerModel == null || peerModel.trim().isEmpty()) ? "" : (" " + peerModel.trim());
        long totalMs = Math.max(0L, readyMs - activeMs);
        if (!sawBackground) {
            return "video_ready firstFrame=" + totalMs + "ms" + peer;
        }
        if (fgResumeMs >= activeMs && fgResumeMs <= readyMs) {
            long fgMs = Math.max(0L, readyMs - fgResumeMs);
            long bgWaitSec = Math.max(0L, (fgResumeMs - activeMs) / 1000L);
            return "video_ready(bg) fgFirstFrame=" + fgMs + "ms bgWait=" + bgWaitSec + "s" + peer;
        }
        return "video_ready(bg) total=" + totalMs + "ms" + peer;
    }

    /**
     * 对 CarPlayHostActivity.describe 产出的无键名热点/Wi-Fi 阶段模板执行裸 SSID 脱敏：
     * - Existing Wi-Fi ready: <SSID> · <band> · channel <ch> · <ip>（含各语言本地化模板）
     * - Hotspot ready: <backend>, <SSID>, <band>, channel <ch>（含中/日/阿/欧多语言分隔符）
     * 在 UTF-8 长度裁剪前执行，避免超长 SSID 顶掉尾部频段或绕过匹配。
     */
    static String fpScrubConnectionStageTemplates(String text) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        int colonIdx = -1;
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == ':' || c == '：') {
                colonIdx = i;
                break;
            }
        }
        if (colonIdx <= 0 || colonIdx + 1 >= text.length()) {
            return text;
        }
        String prefix = text.substring(0, colonIdx + 1);
        String prefixLower = prefix.toLowerCase(Locale.US);
        String body = text.substring(colonIdx + 1);
        String leadingSpace = (!body.isEmpty() && body.charAt(0) == ' ') ? " " : "";
        String bodyTrim = body.trim();
        if (bodyTrim.isEmpty()) {
            return text;
        }

        boolean isReadyPrefix = prefixLower.contains("ready")
                || prefix.contains("就绪") || prefix.contains("就緒")
                || prefix.contains("接続済み") || prefix.contains("準備完了")
                || prefixLower.contains("bereit") || prefix.contains("준비됨")
                || prefixLower.contains("pronto") || prefixLower.contains("hazır")
                || prefixLower.contains("lista") || prefixLower.contains("listo")
                || prefixLower.contains("готова") || prefixLower.contains("готовий")
                || prefix.contains("جاهزة");

        // 1. Existing Wi-Fi ready 模板：<prefix>: <SSID> · <band> · <channel> · <addr>
        if (prefixLower.contains("wi-fi") || prefixLower.contains("wifi") || prefixLower.contains("wlan")) {
            List<Integer> dotPositions = new ArrayList<Integer>();
            int pos = 0;
            while (true) {
                int idx = bodyTrim.indexOf(" · ", pos);
                if (idx < 0) {
                    break;
                }
                dotPositions.add(Integer.valueOf(idx));
                pos = idx + 3;
            }
            if (dotPositions.size() >= 3) {
                int tailStart = dotPositions.get(dotPositions.size() - 3).intValue();
                return prefix + leadingSpace + "<REDACTED_SSID>" + bodyTrim.substring(tailStart);
            }
            if (!dotPositions.isEmpty()) {
                int firstDot = dotPositions.get(0).intValue();
                return prefix + leadingSpace + "<REDACTED_SSID>" + bodyTrim.substring(firstDot);
            }
            return isReadyPrefix ? (prefix + leadingSpace + "<REDACTED_SSID>") : text;
        }

        // 2. Hotspot ready 模板：<prefix>: <backend>, <SSID>, <band>, <channel>（兼容 , / 、 / ， / ،）
        boolean isHotspotPrefix = prefixLower.contains("hotspot")
                || prefix.contains("热点") || prefix.contains("熱點")
                || prefix.contains("ホットスポット") || prefix.contains("핫스팟")
                || prefixLower.contains("точка доступа") || prefixLower.contains("точка доступу")
                || prefixLower.contains("erişim noktası") || prefixLower.contains("punto de acceso")
                || prefix.contains("نقطة الاتصال");
        if (isHotspotPrefix) {
            List<Integer> seps = new ArrayList<Integer>();
            for (int i = 0; i < bodyTrim.length(); i++) {
                char c = bodyTrim.charAt(i);
                if (c == ',' || c == '、' || c == '，' || c == '،') {
                    seps.add(Integer.valueOf(i));
                }
            }
            if (seps.size() >= 3) {
                int firstSep = seps.get(0).intValue();
                // 优先定位 <band>（2.4/5/6 GHz）前的分隔符，避免 SSID 含逗号或尾部追加句子含逗号时偏移
                int ssidEndSep = -1;
                for (int i = 1; i < seps.size(); i++) {
                    int sIdx = seps.get(i).intValue();
                    String after = bodyTrim.substring(sIdx + 1).trim().toLowerCase(Locale.US);
                    if (after.startsWith("2.4 ghz") || after.startsWith("2.4ghz")
                            || after.startsWith("5 ghz") || after.startsWith("5ghz")
                            || after.startsWith("6 ghz") || after.startsWith("6ghz")) {
                        ssidEndSep = sIdx;
                        break;
                    }
                }
                if (ssidEndSep < 0) {
                    ssidEndSep = seps.get(seps.size() - 2).intValue();
                }
                String sepPad = (firstSep + 1 < bodyTrim.length() && bodyTrim.charAt(firstSep + 1) == ' ') ? " " : "";
                return prefix + leadingSpace
                        + bodyTrim.substring(0, firstSep + 1)
                        + sepPad + "<REDACTED_SSID>"
                        + bodyTrim.substring(ssidEndSep);
            }
            if (seps.size() >= 1 && isReadyPrefix) {
                int firstSep = seps.get(0).intValue();
                String sepPad = (firstSep + 1 < bodyTrim.length() && bodyTrim.charAt(firstSep + 1) == ' ') ? " " : "";
                String tail = seps.size() == 2 ? bodyTrim.substring(seps.get(1).intValue()) : "";
                return prefix + leadingSpace
                        + bodyTrim.substring(0, firstSep + 1)
                        + sepPad + "<REDACTED_SSID>"
                        + tail;
            }
            return isReadyPrefix ? (prefix + leadingSpace + "<REDACTED_SSID>") : text;
        }
        return text;
    }

    /** 归一化并脱敏连接阶段文案：优先取英文标准阶段（canonicalStage），回退展示文案，先剥离模板裸 SSID 再做通用脱敏与 120 字节裁剪。 */
    public static String fpNormalizeConnectionStage(String displayStage, String canonicalStage, String apiKey) {
        String raw = (canonicalStage != null && !canonicalStage.trim().isEmpty())
                ? canonicalStage
                : displayStage;
        if (raw == null) {
            return "";
        }
        String singleLine = raw.replace('\r', ' ').replace('\n', ' ').replace('\t', ' ').trim();
        if (singleLine.isEmpty()) {
            return "";
        }
        StringBuilder sb = new StringBuilder(singleLine.length());
        boolean prevSpace = false;
        for (int i = 0; i < singleLine.length(); i++) {
            char c = singleLine.charAt(i);
            if (c == ' ') {
                if (!prevSpace) {
                    sb.append(c);
                    prevSpace = true;
                }
            } else {
                sb.append(c);
                prevSpace = false;
            }
        }
        String templateScrubbed = fpScrubConnectionStageTemplates(sb.toString());
        String scrubbed = AnalyticsPolicy.fpScrubSensitive(templateScrubbed, apiKey == null ? "" : apiKey);
        return AnalyticsPolicy.fpTrimUtf8Bytes(scrubbed.trim(), 120);
    }

    private static boolean fpIsCriticalConnectionStage(String normalized) {
        if (normalized == null || normalized.isEmpty()) {
            return false;
        }
        String lower = normalized.toLowerCase(Locale.US);
        return lower.contains("fail") || lower.contains("error") || lower.contains("timeout")
                || lower.contains("denied") || lower.contains("permission") || lower.contains("not ready")
                || lower.contains("exhausted") || lower.contains("could not") || lower.contains("unavailable")
                || normalized.contains("失败") || normalized.contains("超时") || normalized.contains("权限");
    }

    /** 记录 CarPlay 主界面连接阶段变化（连续去重 + 节流，便于排查 0 连接会话卡在哪一步）。 */
    public static void fpRecordConnectionStage(String displayStage, String canonicalStage) {
        try {
            String normalized = fpNormalizeConnectionStage(displayStage, canonicalStage, AnalyticsConfig.API_KEY);
            if (normalized.isEmpty()) {
                return;
            }
            long now = SystemClock.elapsedRealtime();
            boolean shouldBreadcrumb = false;
            synchronized (SESSION_STATS_LOCK) {
                if (normalized.equals(lastConnectionStage)) {
                    return;
                }
                lastConnectionStage = normalized;
                if (lastConnectionStageBreadcrumbMs == 0L
                        || fpIsCriticalConnectionStage(normalized)
                        || now < lastConnectionStageBreadcrumbMs
                        || (now - lastConnectionStageBreadcrumbMs) >= STAGE_BREADCRUMB_MIN_INTERVAL_MS) {
                    lastConnectionStageBreadcrumbMs = now;
                    shouldBreadcrumb = true;
                }
            }
            if (shouldBreadcrumb) {
                fpRecordBreadcrumb("stage=" + normalized);
            }
        } catch (Throwable ignored) {
        }
    }

    /** 单参数重载，供仅有一个阶段文案的场景调用。 */
    public static void fpRecordConnectionStage(String stage) {
        fpRecordConnectionStage(stage, stage);
    }

    private static void fpRegisterLifecycleCallbacks(Context app) {
        if (!(app instanceof Application)) {
            return;
        }
        ((Application) app).registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(Activity activity, Bundle savedInstanceState) {
            }

            @Override
            public void onActivityStarted(Activity activity) {
                int prev = LIVE_ACTIVITIES.getAndIncrement();
                if (prev <= 0) {
                    lastForegroundResumeElapsedMs = SystemClock.elapsedRealtime();
                }
            }

            @Override
            public void onActivityResumed(Activity activity) {
            }

            @Override
            public void onActivityPaused(Activity activity) {
            }

            @Override
            public void onActivityStopped(Activity activity) {
                int remaining = LIVE_ACTIVITIES.decrementAndGet();
                if (remaining <= 0) {
                    LIVE_ACTIVITIES.set(0);
                    synchronized (SESSION_STATS_LOCK) {
                        if (currentSessionActiveMs > 0L && !currentSessionFirstFrameReported) {
                            currentSessionSawBackground = true;
                        }
                    }
                    fpMaybeReportBackgroundSummary();
                }
            }

            @Override
            public void onActivitySaveInstanceState(Activity activity, Bundle outState) {
            }

            @Override
            public void onActivityDestroyed(Activity activity) {
            }
        });
    }

    private static void fpMaybeReportBackgroundSummary() {
        long now = SystemClock.elapsedRealtime();
        // 至少运行超过 45 秒且距离上次退后台汇总超过 10 分钟才报一次轻量使用汇总
        if ((now - processStartElapsedMs) < 45_000L) {
            return;
        }
        if (lastUsageFlushMs > 0L && (now - lastUsageFlushMs) < 600_000L) {
            TelemetryQueueClient.fpInstance().fpFlushAsync(false);
            return;
        }
        lastUsageFlushMs = now;
        long uptimeSec = Math.max(0L, (now - processStartElapsedMs) / 1000L);
        String reason = "进程退后台汇总（运行 " + uptimeSec + "s，连接 " + SESSION_CONNECTED_COUNT.get() + " 次）";
        TelemetryQueueClient.fpInstance().fpEnqueueAsync(
                "usage_summary",
                reason,
                false,
                "",
                "usage_summary",
                600_000L);
    }

    private static JSONObject fpAssemblePayload(
            Context app,
            String eventType,
            String reason,
            boolean hasError,
            String errorDetail,
            boolean crashFastPath) {
        JSONObject root = new JSONObject();
        try {
            root.put("app_id", AnalyticsConfig.APP_ID);
            root.put("app_name", AnalyticsConfig.APP_DISPLAY_NAME);
            root.put("package_name", app.getPackageName());
            String verName = "1.0";
            long verCode = 0L;
            try {
                PackageInfo pi = app.getPackageManager().getPackageInfo(app.getPackageName(), 0);
                if (pi != null) {
                    if (pi.versionName != null) {
                        verName = pi.versionName;
                    }
                    verCode = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
                }
            } catch (Throwable ignored) {
            }
            root.put("version_name", verName);
            root.put("version_code", verCode);
            root.put("event_type", eventType == null ? "manual" : eventType);
            root.put("reason", AnalyticsPolicy.fpScrubSensitive(
                    AnalyticsPolicy.fpTrimUtf8Bytes(reason == null ? "" : reason, 240), AnalyticsConfig.API_KEY));
            root.put("has_error", hasError);
            root.put("client_time", new SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(new Date()));

            // 车辆/设备画像（崩溃快路径仅用轻量 Build + install_id，避免阻塞崩溃退出）
            JSONObject vehicle = crashFastPath
                    ? fpBuildFastCrashVehicle(app)
                    : DeviceProfileCollector.fpCollectVehicleProfile(app);
            root.put("vehicle", vehicle);

            if (!crashFastPath) {
                root.put("permissions", DeviceProfileCollector.fpCollectStandardPermissions(app));
                root.put("status", fpCollectRuntimeStatus(app));
                root.put("logs", fpCollectRecentDiagnosticLogs(app));
            } else {
                JSONObject st = new JSONObject();
                st.put("aosp_privileged_mode", false);
                st.put("session_state", lastSessionState);
                st.put("uptime_sec", Math.max(0L, (SystemClock.elapsedRealtime() - processStartElapsedMs) / 1000L));
                root.put("status", st);
            }

            if (errorDetail != null && !errorDetail.trim().isEmpty()) {
                root.put("error_detail", AnalyticsPolicy.fpScrubSensitive(
                        AnalyticsPolicy.fpTrimUtf8Bytes(errorDetail.trim(), 16 * 1024), AnalyticsConfig.API_KEY));
            }
        } catch (Throwable ignored) {
        }
        return root;
    }

    private static JSONObject fpBuildFastCrashVehicle(Context app) {
        JSONObject out = new JSONObject();
        try {
            String installId = DeviceProfileCollector.fpGetInstallId(app);
            String[] cached = DeviceProfileCollector.fpReadCachedVehicleIdentity(app);
            out.put("vehicle_id", cached[0]);
            out.put("vehicle_id_source", cached[1]);
            out.put("vehicle_slug", cached[2].isEmpty()
                    ? AnalyticsPolicy.fpSanitizeSlug(Build.MODEL, "unknown_vehicle", 64) : cached[2]);
            out.put("display_label", cached[3].isEmpty()
                    ? (Build.MODEL == null ? "未知设备" : Build.MODEL) : cached[3]);
            out.put("install_id", installId);
            out.put("brand", Build.BRAND == null ? "" : Build.BRAND);
            out.put("manufacturer", Build.MANUFACTURER == null ? "" : Build.MANUFACTURER);
            out.put("model", Build.MODEL == null ? "" : Build.MODEL);
            out.put("device", Build.DEVICE == null ? "" : Build.DEVICE);
            out.put("android_release", Build.VERSION.RELEASE == null ? "" : Build.VERSION.RELEASE);
            out.put("sdk_int", Build.VERSION.SDK_INT);
            out.put("aosp_privileged_mode", false);
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static JSONObject fpCollectRuntimeStatus(Context app) {
        JSONObject st = new JSONObject();
        try {
            SharedPreferences sp = app.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
            st.put("aosp_privileged_mode", false);
            st.put("launch_count", sp.getInt(KEY_LAUNCH_COUNT, 1));
            st.put("uptime_sec", Math.max(0L, (SystemClock.elapsedRealtime() - processStartElapsedMs) / 1000L));
            st.put("session_state", lastSessionState);
            st.put("session_connected_count", SESSION_CONNECTED_COUNT.get());
            st.put("session_error_count", SESSION_ERROR_COUNT.get());
            long totalSecSnapshot;
            synchronized (SESSION_STATS_LOCK) {
                long activeStartMs = currentSessionActiveMs;
                long liveSec = activeStartMs > 0L
                        ? Math.max(0L, (SystemClock.elapsedRealtime() - activeStartMs) / 1000L)
                        : 0L;
                totalSecSnapshot = totalConnectedDurationSec + liveSec;
            }
            st.put("session_connected_duration_sec", totalSecSnapshot);
            if (!lastConnectionStage.isEmpty()) {
                st.put("last_connection_stage", lastConnectionStage);
            }
            if (!lastPeerModel.isEmpty()) {
                st.put("peer_device_model", lastPeerModel);
            }
            if (!lastTransportError.isEmpty()) {
                st.put("last_transport_error", lastTransportError);
            }

            // 已加载内置扩展清单（通过公共 SDK PluginRegistry.loadedPlugins 获取）
            JSONArray loadedExts = fpReadLoadedExtensions();
            st.put("loaded_extension_count", loadedExts.length());
            st.put("loaded_extensions", loadedExts);

            // 用户主动禁用的内置扩展清单
            JSONArray disabledExts = fpReadDisabledExtensions(app);
            st.put("disabled_extension_count", disabledExts.length());
            if (disabledExts.length() > 0) {
                st.put("disabled_extensions", disabledExts);
            }

            // 车况/轮速 4 通道实时状态（zeekr_binder / ecarx_adaptapi / zeekr_car_sensor / aaos_property）
            String telemetryStatus = fpReadTelemetryChannelStatus();
            if (!telemetryStatus.isEmpty()) {
                st.put("telemetry_channel_status", telemetryStatus);
            }

            // 壳层扩展加载/恢复失败诊断（CoreBootLoader.lastExtensionRestoreErrors）
            String restoreErrors = fpReadExtensionRestoreErrors();
            if (!restoreErrors.isEmpty()) {
                st.put("extension_restore_errors", restoreErrors);
            }

            // 内存占用与网络/优选路由状态，便于排查车机 OOM 与弱网问题
            Runtime rt = Runtime.getRuntime();
            long usedMb = Math.max(0L, (rt.totalMemory() - rt.freeMemory()) / (1024L * 1024L));
            long maxMb = Math.max(1L, rt.maxMemory() / (1024L * 1024L));
            st.put("heap_used_mb", usedMb);
            st.put("heap_max_mb", maxMb);
            try {
                Debug.MemoryInfo mi = new Debug.MemoryInfo();
                Debug.getMemoryInfo(mi);
                int pssKb = mi.getTotalPss();
                if (pssKb > 0) {
                    st.put("memory_pss_mb", Math.round(pssKb / 1024.0f));
                }
            } catch (Throwable ignored) {
            }
            st.put("network_type", fpReadNetworkType(app));
            String lastRoute = TelemetryQueueClient.fpGetLastSuccessRoute();
            if (!lastRoute.isEmpty()) {
                st.put("last_edge_route", lastRoute);
            }
            st.put("queued_event_count", TelemetryQueueClient.fpInstance().fpGetQueuedCount());

            // Android 11+ 自有进程历史退出原因（纯普通应用标准 API）
            String exitSummary = fpReadProcessExitReasons(app);
            if (!exitSummary.isEmpty()) {
                st.put("recent_process_exits", exitSummary);
            }
        } catch (Throwable ignored) {
        }
        return st;
    }

    private static JSONArray fpReadDisabledExtensions(Context app) {
        JSONArray arr = new JSONArray();
        try {
            SharedPreferences sp = app.getSharedPreferences("fp_extension_toggles", Context.MODE_PRIVATE);
            Map<String, ?> all = sp != null ? sp.getAll() : null;
            if (all != null) {
                for (Map.Entry<String, ?> entry : all.entrySet()) {
                    String k = entry.getKey();
                    if (k != null && k.startsWith("disabled_") && Boolean.TRUE.equals(entry.getValue())) {
                        String extId = k.substring("disabled_".length()).trim();
                        if (!extId.isEmpty()) {
                            arr.put(extId);
                        }
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return arr;
    }

    private static String fpReadTelemetryChannelStatus() {
        try {
            Class<?> registryCls = Class.forName("com.zcplay.plugin.sdk.PluginRegistry");
            Object registry = registryCls.getField("INSTANCE").get(null);
            if (registry == null) {
                return "";
            }
            Object ctrl = registryCls.getMethod("vehicleTelemetry").invoke(registry);
            if (ctrl == null) {
                return "";
            }
            Object status = ctrl.getClass().getMethod("status").invoke(ctrl);
            if (status == null) {
                return "";
            }
            return AnalyticsPolicy.fpTrimUtf8Bytes(String.valueOf(status).trim(), 320);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String fpReadExtensionRestoreErrors() {
        try {
            Class<?> cblCls = Class.forName("com.zcplay.shell.runtime.CoreBootLoader");
            Object cbl = cblCls.getField("INSTANCE").get(null);
            if (cbl == null) {
                return "";
            }
            Object raw = null;
            try {
                raw = cblCls.getMethod("extensionRestoreErrors").invoke(cbl);
            } catch (Throwable ignored) {
                try {
                    Field f = cblCls.getDeclaredField("lastExtensionRestoreErrors");
                    f.setAccessible(true);
                    raw = f.get(cbl);
                } catch (Throwable ignored2) {
                }
            }
            if (raw == null) {
                return "";
            }
            String s = String.valueOf(raw).trim();
            if (s.isEmpty() || "[]".equals(s) || "{}".equals(s)) {
                return "";
            }
            return AnalyticsPolicy.fpScrubSensitive(
                    AnalyticsPolicy.fpTrimUtf8Bytes(s, 600), AnalyticsConfig.API_KEY);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String fpReadNetworkType(Context app) {
        try {
            ConnectivityManager cm = (ConnectivityManager) app.getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) {
                return "unknown";
            }
            Network net = cm.getActiveNetwork();
            if (net == null) {
                return "none";
            }
            NetworkCapabilities caps = cm.getNetworkCapabilities(net);
            if (caps == null) {
                return "unknown";
            }
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return "wifi";
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) return "cellular";
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET)) return "ethernet";
            if (caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)) return "vpn";
            return "other";
        } catch (Throwable ignored) {
            return "unknown";
        }
    }

    private static JSONArray fpReadLoadedExtensions() {
        JSONArray arr = new JSONArray();
        try {
            Class<?> registryCls = Class.forName("com.zcplay.plugin.sdk.PluginRegistry");
            Object registry = registryCls.getField("INSTANCE").get(null);
            if (registry == null) {
                return arr;
            }
            Object listObj = registryCls.getMethod("loadedPlugins").invoke(registry);
            if (listObj instanceof List) {
                for (Object item : (List<?>) listObj) {
                    if (item == null) {
                        continue;
                    }
                    String id = fpInvokeStringGetter(item, "getExtensionId");
                    String ver = fpInvokeStringGetter(item, "getVersion");
                    if (!id.isEmpty()) {
                        arr.put(ver.isEmpty() ? id : (id + "@" + ver));
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return arr;
    }

    private static String fpReadProcessExitReasons(Context app) {
        if (Build.VERSION.SDK_INT < 30) {
            return "";
        }
        try {
            ActivityManager am = (ActivityManager) app.getSystemService(Context.ACTIVITY_SERVICE);
            if (am == null) {
                return "";
            }
            Method m = am.getClass().getMethod("getHistoricalProcessExitReasons", String.class, int.class, int.class);
            Object res = m.invoke(am, app.getPackageName(), 0, 3);
            if (!(res instanceof List)) {
                return "";
            }
            List<?> list = (List<?>) res;
            if (list.isEmpty()) {
                return "";
            }
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < list.size() && i < 3; i++) {
                Object info = list.get(i);
                if (info == null) continue;
                if (sb.length() > 0) sb.append(" | ");
                Object reasonCode = info.getClass().getMethod("getReason").invoke(info);
                Object status = info.getClass().getMethod("getStatus").invoke(info);
                Object desc = info.getClass().getMethod("getDescription").invoke(info);
                sb.append("reason=").append(reasonCode).append(" status=").append(status);
                if (desc != null && !String.valueOf(desc).trim().isEmpty()) {
                    sb.append(" desc=").append(AnalyticsPolicy.fpTrimUtf8Bytes(String.valueOf(desc).trim(), 80));
                }
            }
            return sb.toString();
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static String fpPeekUnreportedCrashFile(Context app, long[] outMtime) {
        try {
            File f = new File(app.getFilesDir(), "logs/last-crash.txt");
            if (!f.isFile() || f.length() <= 0L) {
                return "";
            }
            long mtime = f.lastModified();
            SharedPreferences sp = app.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE);
            long lastReported = sp.getLong(KEY_LAST_CRASH_MTIME, 0L);
            if (mtime <= lastReported) {
                return "";
            }
            String content = fpReadSmallTextFile(f, 12 * 1024);
            if (outMtime != null && outMtime.length > 0) {
                outMtime[0] = mtime;
            }
            return AnalyticsPolicy.fpScrubSensitive(content, AnalyticsConfig.API_KEY);
        } catch (Throwable ignored) {
            return "";
        }
    }

    private static void fpCommitCrashReportedMtime(Context app, long mtime) {
        if (mtime <= 0L) {
            return;
        }
        try {
            app.getSharedPreferences(PREF_STATE, Context.MODE_PRIVATE)
                    .edit()
                    .putLong(KEY_LAST_CRASH_MTIME, mtime)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static void fpRecordBreadcrumb(String entry) {
        if (entry == null || entry.trim().isEmpty()) {
            return;
        }
        try {
            String ts = new SimpleDateFormat("HH:mm:ss", Locale.US).format(new Date());
            String safe = AnalyticsPolicy.fpTrimUtf8Bytes(
                    AnalyticsPolicy.fpScrubSensitive(entry.trim(), AnalyticsConfig.API_KEY), 220);
            String line = "[session " + ts + "] " + safe;
            synchronized (SESSION_BREADCRUMBS) {
                if (SESSION_BREADCRUMBS.size() >= MAX_SESSION_BREADCRUMBS) {
                    SESSION_BREADCRUMBS.pollFirst();
                }
                SESSION_BREADCRUMBS.offerLast(line);
            }
        } catch (Throwable ignored) {
        }
    }

    private static JSONArray fpCollectRecentDiagnosticLogs(Context app) {
        JSONArray arr = new JSONArray();
        try {
            File logFile = new File(app.getFilesDir(), "logs/diplay.log");
            if (logFile.isFile() && logFile.length() > 0L) {
                ArrayDeque<String> tail = new ArrayDeque<String>(MAX_LOG_TAIL_LINES + 4);
                BufferedReader br = new BufferedReader(
                        new InputStreamReader(new FileInputStream(logFile), StandardCharsets.UTF_8));
                try {
                    String line;
                    while ((line = br.readLine()) != null) {
                        String trimmed = line.trim();
                        if (trimmed.isEmpty()) {
                            continue;
                        }
                        if (tail.size() >= MAX_LOG_TAIL_LINES) {
                            tail.pollFirst();
                        }
                        tail.offerLast(AnalyticsPolicy.fpTrimUtf8Bytes(
                                AnalyticsPolicy.fpScrubSensitive(trimmed, AnalyticsConfig.API_KEY), 400));
                    }
                } finally {
                    br.close();
                }
                for (String s : tail) {
                    arr.put(s);
                }
            }
        } catch (Throwable ignored) {
        }
        // 补充采集自有进程近期关键 logcat（含扩展加载、音频/DSP、车况通道、崩溃/异常栈），解决 diplay.log 为空时的排障盲区
        fpAppendOwnProcessLogcat(arr);
        // 会话时间线面包屑追加在尾部，避免 400KB 超限从头部裁剪时优先丢失关键时间线
        try {
            synchronized (SESSION_BREADCRUMBS) {
                for (String crumb : SESSION_BREADCRUMBS) {
                    arr.put(crumb);
                }
            }
        } catch (Throwable ignored) {
        }
        return arr;
    }

    private static void fpAppendOwnProcessLogcat(JSONArray out) {
        java.lang.Process proc = null;
        try {
            int pid = Process.myPid();
            ProcessBuilder pb = new ProcessBuilder(
                    "logcat", "-d", "-t", "500", "-v", "time", "--pid=" + pid);
            pb.redirectErrorStream(true);
            proc = pb.start();
            final java.lang.Process pRef = proc;
            final ArrayDeque<String> matched = new ArrayDeque<String>(MAX_LOGCAT_LINES + 4);
            final int[] bqTimedOutCount = new int[1];
            Thread reader = new Thread(new Runnable() {
                @Override
                public void run() {
                    BufferedReader br = null;
                    try {
                        br = new BufferedReader(
                                new InputStreamReader(pRef.getInputStream(), StandardCharsets.UTF_8));
                        String line;
                        while ((line = br.readLine()) != null) {
                            synchronized (matched) {
                                fpAcceptLogcatLine(line, matched, MAX_LOGCAT_LINES, bqTimedOutCount, AnalyticsConfig.API_KEY);
                            }
                        }
                    } catch (Throwable ignored) {
                    } finally {
                        if (br != null) {
                            try {
                                br.close();
                            } catch (Throwable ignored) {
                            }
                        }
                    }
                }
            }, "fp-logcat-tail");
            reader.setDaemon(true);
            reader.start();
            reader.join(1200L);
            if (Build.VERSION.SDK_INT >= 26) {
                proc.waitFor(300L, TimeUnit.MILLISECONDS);
            }
            synchronized (matched) {
                fpFinalizeLogcatBurstSummary(matched, MAX_LOGCAT_LINES, bqTimedOutCount[0]);
                for (String s : matched) {
                    out.put(s);
                }
            }
        } catch (Throwable ignored) {
        } finally {
            if (proc != null) {
                try {
                    proc.destroy();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** 识别车机 SurfaceView 高频刷屏的 BufferQueueProducer dequeueBuffer,TIMED_OUT 日志（不影响 abandoned 等致命行）。 */
    static boolean fpIsBufferQueueTimedOutLine(String line) {
        return line != null
                && line.contains("BufferQueueProducer")
                && line.contains("dequeueBuffer")
                && line.contains("TIMED_OUT");
    }

    static boolean fpAcceptLogcatLine(
            String rawLine,
            ArrayDeque<String> matched,
            int maxLines,
            int[] bqTimedOutCount,
            String apiKey) {
        if (rawLine == null) {
            return false;
        }
        String trimmed = rawLine.trim();
        if (trimmed.isEmpty() || trimmed.startsWith("--------- beginning of")) {
            return false;
        }
        if (!fpIsRelevantLogcatLine(trimmed)) {
            return false;
        }
        // 单次抓取内仅保留第 1 条 dequeueBuffer TIMED_OUT 原文，折叠后续重复刷屏行以保护诊断配额
        if (fpIsBufferQueueTimedOutLine(trimmed)) {
            int count = ++bqTimedOutCount[0];
            if (count > 1) {
                return false;
            }
        }
        if (matched.size() >= maxLines) {
            matched.pollFirst();
        }
        matched.offerLast("[logcat] " + AnalyticsPolicy.fpTrimUtf8Bytes(
                AnalyticsPolicy.fpScrubSensitive(trimmed, apiKey == null ? "" : apiKey), 380));
        return true;
    }

    static void fpFinalizeLogcatBurstSummary(ArrayDeque<String> matched, int maxLines, int bqTimedOutCount) {
        if (bqTimedOutCount <= 1 || maxLines <= 0) {
            return;
        }
        if (matched.size() >= maxLines) {
            matched.pollFirst();
        }
        matched.offerLast("[logcat] [collapsed] BufferQueueProducer dequeueBuffer,TIMED_OUT 重复省略 x"
                + (bqTimedOutCount - 1));
    }

    /** 纯离线测试入口：对批量 logcat 行执行过滤、突发折叠与脱敏。 */
    public static List<String> fpFilterLogcatLines(List<String> rawLines, int maxLines, String apiKey) {
        ArrayDeque<String> matched = new ArrayDeque<String>(Math.max(4, maxLines + 2));
        int[] bqTimedOutCount = new int[1];
        if (rawLines != null && maxLines > 0) {
            for (String line : rawLines) {
                fpAcceptLogcatLine(line, matched, maxLines, bqTimedOutCount, apiKey);
            }
            fpFinalizeLogcatBurstSummary(matched, maxLines, bqTimedOutCount[0]);
        }
        return new ArrayList<String>(matched);
    }

    static boolean fpIsRelevantLogcatLine(String line) {
        if (line == null || line.isEmpty()) {
            return false;
        }
        // Codec2Client / Adreno-GSL_RPC 仅过滤常规信息行，保留明确错误/崩溃/超时线索
        String lower = line.toLowerCase(Locale.US);
        boolean isCriticalCodecOrGpu = lower.contains("fatal") || lower.contains("crash")
                || lower.contains("died") || lower.contains("abort")
                || lower.contains("timed_out") || lower.contains("error")
                || lower.contains("fail") || line.contains(" F/");
        // 先过滤高频车机 UI / HAL 噪音（避免被 DiPlayActivity / SameTaskCarPlayHostActivity 关键字短路绕过）
        if ((line.contains("Choreographer") && line.contains("Frame time is"))
                || line.contains("detachBuffer: ")
                || ((line.contains("Codec2Client") || line.contains("Adreno-GSL_RPC")) && !isCriticalCodecOrGpu)
                || (line.contains("ViewRootImpl") && (line.contains("playSoundEffect")
                        || line.contains("processKeyEvent")
                        || line.contains("use blastSync")))
                || (line.contains("SurfaceControl") && (line.contains("setPosition ")
                        || line.contains("transaction mNativeObject")))
                || (line.contains("OpenGLRenderer") && line.contains("Surface doesn't have any previously queued frames"))
                || (line.contains("PhoneWindow") && line.contains("Activity name :"))
                || (line.contains("AudioManager") && (line.contains("requestAudio response from ext policy granted request")
                        || line.contains("notifyResult=1")
                        || line.contains("requestAudioFocus wait time:")))
                || (line.contains("ColorUtils") && line.contains("expected specified color aspects"))
                || (line.contains("CCodec") && (line.contains("block-align2:0")
                        || line.contains("requested max input size")))
                || line.contains("requestLayout() improperly called")
                || line.contains("SLF4J:")
                || line.contains("lwIP assert: sizeof(struct ip6_reass_helper)")
                || line.contains("persist.vendor.buffers.more.apps")
                || line.contains("vendor_display_buffer_prop")) {
            return false;
        }
        if (line.contains("FreePlay") || line.contains("ZCarPlay") || line.contains("xcertplay")
                || line.contains("CarDsp") || line.contains("Telemetry") || line.contains("Megaphone")
                || line.contains("BlindSpot") || line.contains("SpatialDolby") || line.contains("AirPlay")
                || line.contains("CarPlay") || line.contains("DiPlay") || line.contains("AndroidRuntime")
                || line.contains("System.err") || line.contains("FATAL") || line.contains("Exception")
                || line.contains("TIMED_OUT")) {
            return true;
        }
        // 同时保留自有进程的 E/W 级别日志（time 格式形如 "12-28 14:06:49.514 E/Tag( 123): ..."）
        return line.contains(" E/") || line.contains(" W/") || line.contains(" F/");
    }

    private static String fpReadSmallTextFile(File file, int maxBytes) {
        BufferedReader br = null;
        try {
            br = new BufferedReader(new InputStreamReader(new FileInputStream(file), StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) {
                if (sb.length() > maxBytes) {
                    break;
                }
                sb.append(line).append('\n');
            }
            return sb.toString().trim();
        } catch (Throwable ignored) {
            return "";
        } finally {
            if (br != null) {
                try {
                    br.close();
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String fpInvokeStringGetter(Object obj, String methodName) {
        try {
            Object v = obj.getClass().getMethod(methodName).invoke(obj);
            return v == null ? "" : String.valueOf(v).trim();
        } catch (Throwable ignored) {
            return "";
        }
    }
}
