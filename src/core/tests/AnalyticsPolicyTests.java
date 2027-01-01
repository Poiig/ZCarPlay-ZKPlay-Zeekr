import com.freeplay.analytics.AnalyticsConfig;
import com.freeplay.analytics.AnalyticsPolicy;
import org.json.JSONArray;
import org.json.JSONObject;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * FreePlay 埋点与诊断上报策略 JVM 单元测试（纯离线执行，无 Android 运行时依赖）。
 */
public final class AnalyticsPolicyTests {
    private static int passed = 0;

    private static void check(boolean cond, String msg) {
        if (!cond) {
            throw new AssertionError("断言失败：" + msg);
        }
        passed++;
    }

    private static void checkEq(Object expected, Object actual, String msg) {
        if (expected == null ? actual != null : !expected.equals(actual)) {
            throw new AssertionError("断言失败：" + msg + " | expected=" + expected + ", actual=" + actual);
        }
        passed++;
    }

    public static void main(String[] args) throws Exception {
        // 1. 源码占位配置安全校验（绝不含硬编码密钥）
        check(!AnalyticsConfig.fpIsEnabled(), "源码占位配置默认必须关闭，不得包含真实密钥");
        checkEq("freeplay", AnalyticsConfig.APP_ID, "app_id 应为 freeplay");
        checkEq("X-Api-Key", AnalyticsConfig.API_KEY_HEADER, "默认鉴权头应为 X-Api-Key");

        // 2. HTTPS 域名校验（拒绝明文 HTTP、IPv4/IPv6、localhost）
        check(AnalyticsPolicy.fpIsValidHttpsDomain("https://telemetry.example.com/v1/telemetry"), "合法 HTTPS 域名应放行");
        check(!AnalyticsPolicy.fpIsValidHttpsDomain("http://telemetry.example.com/v1/telemetry"), "明文 HTTP 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidHttpsDomain("https://198.51.100.10/v1/telemetry"), "直连 IPv4 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidHttpsDomain("https://[::1]/v1/telemetry"), "IPv6 地址必须拒绝");
        check(!AnalyticsPolicy.fpIsValidHttpsDomain("https://localhost/v1/telemetry"), "localhost 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidHttpsDomain(""), "空地址必须拒绝");

        // 3. 非 AOSP 稳定 vehicle_id 优先级与降级校验
        String[] byVin = AnalyticsPolicy.fpResolveVehicleId("L6T79Z12345678901", "IHU999", "a1b2c3d4e5f60708", "inst01");
        check(byVin[0].startsWith("CAR-") && byVin[0].length() == 16, "VIN 生成 vehicle_id 格式正确");
        checkEq("vin", byVin[1], "有 VIN 时来源应为 vin");

        String[] byAid = AnalyticsPolicy.fpResolveVehicleId("unknown", "", "a1b2c3d4e5f60708", "inst01");
        check(byAid[0].startsWith("CAR-") && byAid[0].length() == 16, "ANDROID_ID 降级 vehicle_id 格式正确");
        checkEq("android_id", byAid[1], "无 VIN/IHU 时平滑降级为 android_id");

        String[] byInst = AnalyticsPolicy.fpResolveVehicleId("", "", "9774d56d682e549c", "inst_abcd1234");
        check(byInst[0].startsWith("CAR-") && byInst[0].length() == 16, "占位 ANDROID_ID 降级为 install_id");
        checkEq("install_id", byInst[1], "占位 ANDROID_ID 来源应降级为 install_id");

        // 4. 极氪车型与芯片平台归一化
        checkEq("极氪001", AnalyticsPolicy.fpMapZeekrModel("DC1E-A2-BASE", "DHU7A", ""), "DC1E 映射极氪001");
        checkEq("极氪7X", AnalyticsPolicy.fpMapZeekrModel("CX1E", "", ""), "CX1E 映射极氪7X");
        checkEq("SA8295P", AnalyticsPolicy.fpNormalizeSocPlatform("msmnile_gvmq", "DC1E-A2-BASE", "DHU7A", "aptiv", "zeekr_dhu", 32), "8295 虚拟化 msmnile 正确归一化");
        checkEq("极氪001 (DC1E-A2-BASE) [SA8295P]",
                AnalyticsPolicy.fpBuildDisplayLabel("DC1E-A2-BASE", "DHU7A", "Zeekr DHU", "SA8295P", ""),
                "车型展示名格式正确");

        // 5. 队列优先级、退避、过期与节流
        checkEq(3, AnalyticsPolicy.fpEventPriority("crash"), "崩溃优先级最高为 3");
        checkEq(2, AnalyticsPolicy.fpEventPriority("carplay_error"), "报错优先级为 2");
        checkEq(1, AnalyticsPolicy.fpEventPriority("startup_baseline"), "基线优先级为 1");
        checkEq(15_000L, AnalyticsPolicy.fpComputeBackoffMs(1), "第 1 次失败退避 15s");
        checkEq(900_000L, AnalyticsPolicy.fpComputeBackoffMs(9), "退避封顶 15m");
        check(AnalyticsPolicy.fpIsRecordExpired(1000L, 10, 2000L), "达到最大重试次数应判定过期");
        check(!AnalyticsPolicy.fpIsRecordExpired(1000L, 1, 2000L), "未超重试与 TTL 不应过期");

        Map<String, Long> hist = new HashMap<String, Long>();
        check(!AnalyticsPolicy.fpShouldThrottle("err:1", 10_000L, 60_000L, hist), "首次事件不应被节流");
        check(AnalyticsPolicy.fpShouldThrottle("err:1", 20_000L, 60_000L, hist), "窗口内重复事件应节流");
        check(!AnalyticsPolicy.fpShouldThrottle("err:1", 80_000L, 60_000L, hist), "超过窗口后应放行");

        // 6. 敏感信息脱敏与 UTF-8 安全裁剪
        String scrubbed = AnalyticsPolicy.fpScrubSensitive(
                "key=secret_token_123456 phone=13800138000 mail=test@example.com "
                        + "Authorization: Bearer demo_jwt_9988 password=myPass123 \"token\":\"tok_abc\" Cookie: sid=xyz123",
                "secret_token_123456");
        check(!scrubbed.contains("secret_token_123456"), "密钥必须被脱敏");
        check(!scrubbed.contains("13800138000"), "手机号必须被脱敏");
        check(!scrubbed.contains("test@example.com"), "邮箱必须被脱敏");
        check(!scrubbed.contains("demo_jwt_9988"), "Bearer 令牌必须被脱敏");
        check(!scrubbed.contains("myPass123"), "password 字段必须被脱敏");
        check(!scrubbed.contains("tok_abc"), "JSON token 字段必须被脱敏");
        check(!scrubbed.contains("xyz123"), "Cookie 字段必须被脱敏");
        String scrubbedExt = AnalyticsPolicy.fpScrubSensitive(
                "mac=AA:BB:CC:DD:EE:FF ip=192.168.43.10 v6=fe80::1a2b%wlan0 ula=fd00::1234 vin=L6T79Z2C4RN000123 "
                        + "psk='secret wifi' passphrase=\"test phrase\" x-api-key=abc_9988 auth_code=778899 "
                        + "phoneName=Alice-iPhone deviceName=\"Bob iPhone\" {\"deviceName\":\"Test Phone\"} "
                        + "keep=1.0.8 ts=23:30:28.307 cpp=Foo::bar",
                "secret_token_123456");
        check(!scrubbedExt.contains("AA:BB:CC:DD:EE:FF"), "MAC 地址必须被脱敏");
        check(!scrubbedExt.contains("192.168.43.10"), "IPv4 地址必须被脱敏");
        check(!scrubbedExt.contains("fe80::1a2b%wlan0"), "IPv6 链路本地地址必须被脱敏");
        check(!scrubbedExt.contains("fd00::1234"), "IPv6 ULA 压缩地址必须被脱敏");
        check(!scrubbedExt.contains("L6T79Z2C4RN000123"), "VIN 必须被脱敏");
        check(!scrubbedExt.contains("secret wifi"), "单引号 psk 必须完整脱敏");
        check(!scrubbedExt.contains("test phrase") && scrubbedExt.contains("passphrase=<REDACTED_SECRET>"), "双引号含空格 passphrase 必须完整脱敏");
        check(!scrubbedExt.contains("abc_9988"), "x-api-key 必须被脱敏");
        check(!scrubbedExt.contains("778899"), "auth_code 必须被脱敏");
        check(!scrubbedExt.contains("Alice-iPhone"), "phoneName 必须被脱敏");
        check(!scrubbedExt.contains("Bob iPhone"), "带引号含空格 deviceName 必须被脱敏");
        check(!scrubbedExt.contains("Test Phone"), "JSON 格式 deviceName 必须被脱敏");
        check(scrubbedExt.contains("1.0.8"), "版本号不得被 IPv4 正则误伤");
        check(scrubbedExt.contains("23:30:28.307"), "时间戳不得被 IPv6 正则误伤");
        check(scrubbedExt.contains("Foo::bar"), "C++ 符号不得被 IPv6 正则误伤");
        String longTok = "a".repeat(320);
        String longScrub = AnalyticsPolicy.fpScrubSensitive(
                "\"access_token\":\"" + longTok + "\" psk='" + "b".repeat(257) + "' raw_psk=wifiPlain99",
                "secret_token_123456");
        check(!longScrub.contains("a".repeat(16)) && !longScrub.contains("b".repeat(16)), "超过 256 字符的带引号令牌必须完整脱敏");
        check(longScrub.contains("\"access_token\":<REDACTED_SECRET>"), "长令牌脱敏占位应保留键名");
        check(AnalyticsPolicy.fpScrubSensitive("psk=wifiPlain99", "").equals("psk=<REDACTED_SECRET>"), "无引号 psk 仍应脱敏");
        checkEq("中文", AnalyticsPolicy.fpTrimUtf8Bytes("中文测试", 7), "UTF-8 字节裁剪不得劈断中文字符");

        // 7. JSON 级安全体积裁剪
        JSONObject big = new JSONObject();
        big.put("app_id", "freeplay");
        JSONArray logs = new JSONArray();
        for (int i = 0; i < 600; i++) {
            logs.put("line-" + i + "-aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa");
        }
        big.put("logs", logs);
        byte[] fitted = AnalyticsPolicy.fpFitJsonPayloadBytes(big, 8 * 1024);
        check(fitted.length <= 8 * 1024, "裁剪后 JSON 字节数不得超上限");
        JSONObject reparsed = new JSONObject(new String(fitted, StandardCharsets.UTF_8));
        checkEq("freeplay", reparsed.getString("app_id"), "裁剪后 JSON 必须保持完整可解析");

        // 8. 优选 IPv4 合法性校验（拒绝私网/环回/畸形地址）
        check(AnalyticsPolicy.fpIsValidIpv4("162.159.137.42"), "公网 Cloudflare IPv4 应放行");
        check(AnalyticsPolicy.fpIsValidIpv4("104.18.21.69"), "公网 IPv4 应放行");
        check(!AnalyticsPolicy.fpIsValidIpv4("127.0.0.1"), "环回地址必须拒绝");
        check(!AnalyticsPolicy.fpIsValidIpv4("192.168.1.1"), "局域网 192.168 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidIpv4("10.0.0.1"), "局域网 10.x 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidIpv4("172.16.0.1"), "局域网 172.16 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidIpv4("999.1.1.1"), "越界 IPv4 必须拒绝");

        // 9. 服务端 HTTP 响应契约校验（不吞 HTTP 200 业务拒绝或坏 JSON）
        checkEq(0, AnalyticsPolicy.fpClassifyHttpResult(200, "{\"code\":0,\"id\":\"abc\",\"nodes\":[\"162.159.137.42\"]}"), "HTTP 200 且 code=0 应判成功");
        checkEq(0, AnalyticsPolicy.fpClassifyHttpResult(200, "{\"ok\":true}"), "HTTP 200 且 ok=true 兼容判成功");
        checkEq(-2, AnalyticsPolicy.fpClassifyHttpResult(200, "{\"code\":400,\"error\":\"invalid_app_id\"}"), "HTTP 200 携带 4xx 业务码应判不可重试拒绝");
        checkEq(-1, AnalyticsPolicy.fpClassifyHttpResult(200, "{\"code\":502,\"error\":\"upstream\"}"), "HTTP 200 携带 5xx 业务码应判可重试");
        checkEq(-1, AnalyticsPolicy.fpClassifyHttpResult(200, "not-json"), "HTTP 200 非 JSON 响应不得静默判成功");
        checkEq(-1, AnalyticsPolicy.fpClassifyHttpResult(200, ""), "HTTP 200 空响应不得静默判成功");
        checkEq(-1, AnalyticsPolicy.fpClassifyHttpResult(429, "{}"), "HTTP 429 应判退避重试");
        checkEq(-1, AnalyticsPolicy.fpClassifyHttpResult(503, "{}"), "HTTP 503 应判退避重试");
        checkEq(-2, AnalyticsPolicy.fpClassifyHttpResult(404, ""), "HTTP 404 应判丢弃防死循环");

        // 10. 17 位标准 VIN 校验与四通道优先级选取
        check(AnalyticsPolicy.fpIsValidVin("L6T79Z12345678901"), "标准 17 位极氪 VIN 应通过");
        check(AnalyticsPolicy.fpIsValidVin("l6t79j98765432109"), "小写合法 17 位 VIN 应通过");
        check(!AnalyticsPolicy.fpIsValidVin("L6T79I12345678901"), "含非法字母 I 的 VIN 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidVin("L6T79O12345678901"), "含非法字母 O 的 VIN 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidVin("00000000000000000"), "全零占位 VIN 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidVin("AAAAAAAAAAAAAAAAA"), "单字符重复占位 VIN 必须拒绝");
        check(!AnalyticsPolicy.fpIsValidVin("SHORT123"), "长度不足 17 位必须拒绝");
        checkEq("L6T79Z12345678901",
                AnalyticsPolicy.fpFirstValidVin("unknown", "00000000000000000", "l6t79z12345678901", "L6T79J99999999999"),
                "应跳过无效占位并取首个合法 17 位 VIN 且转大写");

        // 11. 应用内意见反馈契约校验（对齐服务端 carlog_sanitize_feedback）
        checkEq(3, AnalyticsPolicy.fpEventPriority("feedback"), "用户反馈事件应拥有最高优先级 3");
        check(AnalyticsPolicy.fpSanitizeFeedback(Collections.<String>emptyList(), "   \r\n ", "", true, "secret_key_123456") == null,
                "空标签且空内容必须拒绝");
        JSONObject fbTagsOnly = AnalyticsPolicy.fpSanitizeFeedback(
                Arrays.asList("CarPlay连接", "CarPlay连接", "音频/杜比/环绕", "   ", "t4", "t5", "t6", "t7", "t8", "t9", "t10"),
                "",
                "wx_tester_01@example.com",
                false,
                "secret_key_123456");
        check(fbTagsOnly != null, "仅选标签应通过校验");
        checkEq(8, fbTagsOnly.getJSONArray("tags").length(), "标签应自动去重并限制最多 8 项");
        checkEq("CarPlay连接", fbTagsOnly.getJSONArray("tags").getString(0), "首个标签保留原顺序");
        checkEq("wx_tester_01@example.com", fbTagsOnly.getString("contact"), "用户主动填写的联系方式不应被误脱敏");
        checkEq(false, fbTagsOnly.getBoolean("include_diagnostics"), "取消附带诊断日志开关应如实保留");

        StringBuilder longContent = new StringBuilder();
        for (int i = 0; i < 1050; i++) {
            longContent.append('极');
        }
        JSONObject fbLong = AnalyticsPolicy.fpSanitizeFeedback(
                Collections.<String>emptyList(),
                "前缀\u0000key=secret_key_123456\r\n" + longContent.toString(),
                "13800138000",
                true,
                "secret_key_123456");
        check(fbLong != null, "仅填内容应通过校验");
        String cleanedFbContent = fbLong.getString("content");
        check(cleanedFbContent.length() == 1000, "反馈正文应安全截断至 1000 字符");
        check(!cleanedFbContent.contains("secret_key_123456"), "反馈正文中的内置密钥必须脱敏");
        check(cleanedFbContent.contains("\n") && !cleanedFbContent.contains("\r"), "正文换行应归一化为 LF");
        checkEq("13800138000", fbLong.getString("contact"), "联系方式中的手机号不应被误脱敏");
        String fbReason = AnalyticsPolicy.fpBuildFeedbackReason(fbTagsOnly);
        check(fbReason.contains("CarPlay连接") && fbReason.contains("用户反馈"), "反馈 reason 摘要应包含分类标签");

        // 12. 车机多分辨率自制弹框自适应尺寸校验（极氪 8295 2.5K / 8155 1080p / 分屏 / 竖屏）
        int[] b8295 = AnalyticsPolicy.fpComputeAdaptiveDialogBoundsPx(2560, 1600, 2.0f, 840, 0.86f);
        check(b8295[0] >= 1080 && b8295[0] <= 1680, "8295 2.5K 横屏弹框宽度应控制在舒适阅读区间");
        check(b8295[1] <= (int) (1600 * 0.85f), "8295 横屏弹框最大高度不得超 85% 屏幕高度");

        int[] b8155 = AnalyticsPolicy.fpComputeAdaptiveDialogBoundsPx(1920, 1080, 1.5f, 640, 0.86f);
        check(b8155[0] >= 690 && b8155[0] <= 1320, "8155 1080p 横屏弹框宽度合理");
        check(b8155[1] <= (int) (1080 * 0.87f), "8155 横屏弹框最大高度合理");

        int[] bSplit = AnalyticsPolicy.fpComputeAdaptiveDialogBoundsPx(960, 1080, 1.5f, 640, 0.86f);
        check(bSplit[0] >= 700 && bSplit[0] <= 910, "车机分屏模式弹框宽度应充分自适应");

        int[] bPortrait = AnalyticsPolicy.fpComputeAdaptiveDialogBoundsPx(1080, 2400, 3.0f, 640, 0.88f);
        check(bPortrait[0] >= 900 && bPortrait[0] <= 1020, "竖屏窄窗口弹框应占 ~92% 屏宽");

        // 13. 专属站点版本更新清单强校验（防跨站 APK 劫持与坏哈希）
        String validRel = "{\"code\":0,\"version_code\":1320,\"version_name\":\"0.5.4\",\"title\":\"ZCarPlay v0.5.4\","
                + "\"changelog\":\"修复问题\",\"apk_url\":\"https://release.example.com/v1/release/download/app.apk\","
                + "\"sha256\":\"0123456789abcdef0123456789abcdef0123456789abcdef0123456789abcdef\","
                + "\"size_bytes\":15000000,\"force\":false}";
        JSONObject relOk = AnalyticsPolicy.fpParseReleaseManifest(validRel, 1318L, "release.example.com");
        check(relOk != null && relOk.getBoolean("has_update"), "高版本同源清单应识别有更新");
        JSONObject relSame = AnalyticsPolicy.fpParseReleaseManifest(validRel, 1320L, "release.example.com");
        check(relSame != null && !relSame.getBoolean("has_update"), "同版本清单应判无更新");
        check(AnalyticsPolicy.fpParseReleaseManifest(validRel, 1318L, "other.example.com") == null,
                "跨域名 APK 下载地址必须拒绝");
        check(AnalyticsPolicy.fpParseReleaseManifest(
                validRel.replace("https://release.example.com/", "https://release.example.com:8443/"),
                1318L, "release.example.com") == null,
                "非 443 端口同主机地址必须拒绝");
        check(AnalyticsPolicy.fpParseReleaseManifest(
                validRel.replace("https://release.example.com/", "https://user@release.example.com/"),
                1318L, "release.example.com") == null,
                "含 userinfo 的伪造地址必须拒绝");
        check(AnalyticsPolicy.fpParseReleaseManifest(validRel.replace("0123456789abcdef", "zzzzzzzzzzzzzzzz"), 1318L, "release.example.com") == null,
                "非法 SHA-256 必须拒绝");

        // 14. CoreService protobuf field 1 字符串解码与扩展开关事件优先级校验
        byte[] vinBytes = "L6T79ZCE0XX000001   ".getBytes(StandardCharsets.UTF_8);
        byte[] protoVin = new byte[2 + vinBytes.length];
        protoVin[0] = 0x0A; // field 1, wire type 2
        protoVin[1] = (byte) vinBytes.length;
        System.arraycopy(vinBytes, 0, protoVin, 2, vinBytes.length);
        checkEq("L6T79ZCE0XX000001", AnalyticsPolicy.fpDecodeProtoField1String(protoVin), "protobuf field 1 应正确解码并去尾空格");
        checkEq("", AnalyticsPolicy.fpDecodeProtoField1String(new byte[0]), "0 字节 proto3 空串应返回空字符串");
        check(AnalyticsPolicy.fpDecodeProtoField1String(null) == null, "null 载荷返回 null");
        check(AnalyticsPolicy.fpDecodeProtoField1String(new byte[] { 0x0A, 0x20, 0x41 }) == null, "截断 protobuf 必须拒绝");
        checkEq(1, AnalyticsPolicy.fpEventPriority("extension_toggle"), "扩展开关事件优先级为 1");

        // 15. DeviceProfileCollector 禁止读取已知在极氪 8295 触发 SELinux avc denied 的私有属性
        java.lang.reflect.Field propsField = Class.forName("com.freeplay.analytics.DeviceProfileCollector")
                .getDeclaredField("SAFE_SYSTEM_PROPS");
        propsField.setAccessible(true);
        java.util.List<String> safeProps = java.util.Arrays.asList((String[]) propsField.get(null));
        check(!safeProps.contains("persist.zeekr.device.vin"), "不得包含 persist_device_prop 受限属性 persist.zeekr.device.vin");
        check(!safeProps.contains("persist.zeekr.device.year"), "不得包含 persist_device_prop 受限属性 persist.zeekr.device.year");
        check(!safeProps.contains("persist.vehicle.vin"), "不得包含 persist_vehicle_prop 受限属性 persist.vehicle.vin");
        check(!safeProps.contains("persist.zeekr.vehiclecode"), "不得包含 persist_vehicle_prop 受限属性 persist.zeekr.vehiclecode");
        check(!safeProps.contains("persist.zeekr.platform.name"), "不得包含 persist_platform_prop 受限属性 persist.zeekr.platform.name");
        check(!safeProps.contains("vendor.zeekr.vin"), "不得包含 vendor 受限属性 vendor.zeekr.vin");
        check(safeProps.contains("persist.sys.vehiclecode") && safeProps.contains("persist.sys.platform.name"),
                "必须保留极氪 8295 公开可读的车型与平台属性");

        // 16. FreePlayAnalytics 日志降噪过滤校验（彻底过滤 UI 按键/音效/HAL 噪音，保留 xcertplay 核心诊断日志）
        java.lang.reflect.Method logFilter = Class.forName("com.freeplay.analytics.FreePlayAnalytics")
                .getDeclaredMethod("fpIsRelevantLogcatLine", String.class);
        logFilter.setAccessible(true);
        check(!((Boolean) logFilter.invoke(null, "12-30 23:33:11.193 I/ViewRootImpl[DiPlayActivity]( 9248): processKeyEvent()  event= KeyEvent { action=ACTION_DOWN, keyCode=KEYCODE_DEL }")),
                "必须过滤反馈弹窗打字/删除按键噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 23:18:51.867 I/ViewRootImpl[DiPlayActivity](20031): playSoundEffect, effectId = 0")),
                "必须过滤 ViewRootImpl 点击音效噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 23:18:51.929 D/ViewRootImpl[DiPlayActivity](20031): use blastSync packageName = com.freeplay.app")),
                "必须过滤 ViewRootImpl blastSync 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 22:54:01.473 I/SurfaceControl(20031): setPosition sc=Surface(name=SurfaceView[com.freeplay.app/com.shilapi.xcertplay.SameTaskCarPlayHostActivity])")),
                "必须过滤 SurfaceControl setPosition 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 21:34:29.918 D/SurfaceControl( 6913): transaction mNativeObject: 0xb40000 call setRelativeLayer sc: Surface(SameTaskCarPlayHostActivity)")),
                "必须过滤 SurfaceControl transaction 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 21:34:29.176 W/OpenGLRenderer( 6913): Surface doesn't have any previously queued frames, nothing to readback from")),
                "必须过滤 OpenGLRenderer 无帧回读噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 23:18:44.162 D/PhoneWindow(20031): Activity name : com.shilapi.xcertplay.DiPlayActivity")),
                "必须过滤 PhoneWindow Activity name 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 22:59:37.606 E/AudioManager(20031): requestAudio response from ext policy granted request")),
                "必须过滤 AudioManager 常规焦点授权噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 22:59:37.606 E/AudioManager(20031): notifyResult=1")),
                "必须过滤 AudioManager notifyResult=1 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 22:59:37.604 E/AudioManager(20031): requestAudioFocus wait time:250")),
                "必须过滤 AudioManager wait time 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 22:40:10.611 W/ColorUtils(20031): expected specified color aspects (0:0:255:255)")),
                "必须过滤 ColorUtils 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 22:40:10.616 E/CCodec  (20031): block-align2:0")),
                "必须过滤 CCodec block-align2 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 22:39:15.372 W/View    (20031): requestLayout() improperly called by com.shilapi.xcertplay.DiPlayButton during layout")),
                "必须过滤 View requestLayout 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 21:17:57.578 W/System.err( 6913): SLF4J: Defaulting to no-operation (NOP) logger implementation")),
                "必须过滤 SLF4J NOP 噪音");
        check(!((Boolean) logFilter.invoke(null, "12-30 23:06:55.333 E/BufferQueueProducer(20031): detachBuffer: BufferQueue has no connected producer")),
                "必须过滤 detachBuffer 噪音");
        check((Boolean) logFilter.invoke(null, "12-30 23:00:01.100 I/xcertplay-usb(20031): ncm bulk-out became ready"),
                "必须保留 xcertplay 核心诊断日志");
        check((Boolean) logFilter.invoke(null, "12-30 22:53:00.890 I/ZCarPlay-Mirror( 6913): Mirror camera #2 streaming 1280x720"),
                "必须保留 ZCarPlay 扩展运行日志");
        check((Boolean) logFilter.invoke(null, "12-30 23:00:02.001 E/AndroidRuntime(20031): FATAL EXCEPTION: main"),
                "必须保留致命崩溃日志");
        check((Boolean) logFilter.invoke(null, "12-30 22:59:37.606 E/AudioManager(20031): requestAudio response from ext policy denied request"),
                "必须保留 AudioManager 非成功授权的拒绝日志");

        // 17. xcertplay 原始日志过滤与裸 name= 设备昵称脱敏联合回归校验
        String btTargetLine = "12-30 23:00:01.111 I/xcertplay-usb(20031): wireless selected Bluetooth target name=张三的 iPhone \"Pro\" address=AA:BB:CC:DD:EE:FF localBt=11:22:33:44:55:66";
        check((Boolean) logFilter.invoke(null, btTargetLine), "xcertplay 蓝牙连接日志应保留");
        String scrubbedBtTarget = AnalyticsPolicy.fpScrubSensitive(btTargetLine, "secret_key_123456");
        check(!scrubbedBtTarget.contains("张三") && !scrubbedBtTarget.contains("Pro"), "蓝牙目标日志中的个人设备昵称必须完整脱敏");
        check(scrubbedBtTarget.contains("name=<REDACTED_NAME>") && scrubbedBtTarget.contains("address=<REDACTED_MAC>"),
                "蓝牙目标日志脱敏后应保留结构化占位");

        String airplayInfoLine = "12-30 23:00:01.222 I/xcertplay-usb(20031): AirPlay device info name=Demo Phone 17 Pro deviceId=AA:BB:CC:DD:EE:FF wifiMac=11:22:33:44:55:66 model=iPhone18,4";
        check((Boolean) logFilter.invoke(null, airplayInfoLine), "xcertplay AirPlay 设备信息日志应保留");
        String scrubbedAirplayInfo = AnalyticsPolicy.fpScrubSensitive(airplayInfoLine, "secret_key_123456");
        check(!scrubbedAirplayInfo.contains("Demo Phone"), "AirPlay 设备信息日志中的个人设备昵称必须完整脱敏");
        check(scrubbedAirplayInfo.contains("name=<REDACTED_NAME>") && scrubbedAirplayInfo.contains("model=iPhone18,4"),
                "AirPlay 设备信息日志脱敏后应保留机型标识");

        String truncatedBtLine = "12-30 23:00:01.333 I/xcertplay-usb(20031): wireless selected Bluetooth target name=未截断的中文昵称";
        String scrubbedTruncated = AnalyticsPolicy.fpScrubSensitive(truncatedBtLine, "secret_key_123456");
        check(!scrubbedTruncated.contains("未截断的中文昵称") && scrubbedTruncated.contains("name=<REDACTED_NAME>"),
                "缺少后续键的蓝牙目标昵称兜底脱敏必须生效");

        // 18. v1.0.15 回归：ssid= 脱敏、超 64 字符设备名、JSON 转义引号含空格密钥、昵称内含 model=、Codec2Client/Adreno 错误保留
        String ssidAutoFill = "I/DiPlay-Hotspot: hotspot auto-fill received via LAN (QR): ssid=张三的 iPhone security=WPA2";
        String scrubbedSsid1 = AnalyticsPolicy.fpScrubSensitive(ssidAutoFill, "");
        check(!scrubbedSsid1.contains("张三") && !scrubbedSsid1.contains("iPhone")
                && scrubbedSsid1.contains("ssid=<REDACTED_SSID>") && scrubbedSsid1.contains("security=WPA2"),
                "热点自动填充 ssid= 含空格必须完整脱敏且保留后续字段");
        String ssidStep = "STEP wifi/ap-ready: backend=local ssid=My Car WiFi band=5GHz channel=36 bssid=AA:BB:CC:DD:EE:FF";
        String scrubbedSsid2 = AnalyticsPolicy.fpScrubSensitive(ssidStep, "");
        check(!scrubbedSsid2.contains("My Car WiFi") && scrubbedSsid2.contains("ssid=<REDACTED_SSID>")
                && scrubbedSsid2.contains("band=5GHz") && scrubbedSsid2.contains("bssid=<REDACTED_MAC>"),
                "热点就绪日志 ssid= 含空格必须脱敏且保留 band/channel");
        String escapedJson = "{\\\"password\\\":\\\"my secret pwd\\\",\\\"ssid\\\":\\\"Home 5G\\\"}";
        String scrubbedEscaped = AnalyticsPolicy.fpScrubSensitive(escapedJson, "");
        check(!scrubbedEscaped.contains("my secret") && !scrubbedEscaped.contains("pwd")
                && !scrubbedEscaped.contains("Home 5G")
                && scrubbedEscaped.contains("\\\"password\\\":<REDACTED_SECRET>")
                && scrubbedEscaped.contains("\\\"ssid\\\":<REDACTED_SSID>"),
                "JSON 转义引号含空格密钥与 ssid 必须完整脱敏");
        String longName = "N".repeat(80);
        String scrubbedLongName = AnalyticsPolicy.fpScrubSensitive("{\"deviceName\":\"" + longName + "\"}", "");
        check(!scrubbedLongName.contains("N".repeat(16)) && scrubbedLongName.contains("\"deviceName\":<REDACTED_NAME>"),
                "超过 64 字符的引号设备名必须完整脱敏");
        String nameWithModel = "AirPlay device info name=张三 model=Fake deviceId=AA:BB:CC:DD:EE:FF wifiMac=11:22:33:44:55:66 model=iPhone18,4";
        String scrubbedNameModel = AnalyticsPolicy.fpScrubSensitive(nameWithModel, "");
        check(!scrubbedNameModel.contains("张三") && !scrubbedNameModel.contains("Fake")
                && scrubbedNameModel.contains("name=<REDACTED_NAME>") && scrubbedNameModel.contains("model=iPhone18,4"),
                "昵称内部包含 model= 时仍须完整脱敏且保留真实机型");
        check(!((Boolean) logFilter.invoke(null, "12-30 23:01:00.001 D/Codec2Client(20031): query -- param skipped")),
                "Codec2Client 常规调试日志应继续过滤");
        check((Boolean) logFilter.invoke(null, "12-30 23:01:00.002 E/Codec2Client(20031): queue failed: -12"),
                "Codec2Client 含 fail 的错误日志必须保留");
        check((Boolean) logFilter.invoke(null, "12-30 23:01:00.003 E/Adreno-GSL_RPC(20031): rpc died unexpectedly"),
                "Adreno-GSL_RPC 含 died 的崩溃线索必须保留");
        check(!((Boolean) logFilter.invoke(null, "12-30 23:01:00.004 W/Adreno-GSL_RPC(20031): cache warmup")),
                "Adreno-GSL_RPC 常规非故障日志应继续过滤");

        // 19. v1.0.18 回归：更新接口 UA/Header 清洗、APK 签名证书 SHA-256 前缀与跨签名卸载提示字段兼容
        checkEq("ZCarPlay/1.0.18 (vc=10018)",
                AnalyticsPolicy.fpBuildReleaseUserAgent("1.0.18", 10018L),
                "标准版本更新 UA 应命中 ZCarPlay/ 前缀并携带 versionCode");
        checkEq("ZCarPlay/1.0.18_beta (vc=10018)",
                AnalyticsPolicy.fpBuildReleaseUserAgent("1.0.18 beta\r\nX-Inject:1", 10018L),
                "UA 清洗应截断非法换行注入并规范空格");
        check(!AnalyticsPolicy.fpBuildReleaseUserAgent("1.0\r\nEvil: 1", 10018L).contains("\r")
                && !AnalyticsPolicy.fpBuildReleaseUserAgent("1.0\r\nEvil: 1", 10018L).contains("\n"),
                "UA 绝不能包含 CR/LF");
        checkEq("ZCarPlay/1.0", AnalyticsPolicy.fpBuildReleaseUserAgent("   ", 0L), "空版本号应安全回退 ZCarPlay/1.0");
        checkEq("2cf24dba5fb0a30e",
                AnalyticsPolicy.fpSha256HexPrefix("hello".getBytes(StandardCharsets.UTF_8), 16),
                "SHA-256 前 16 位十六进制计算应准确");
        checkEq("", AnalyticsPolicy.fpSha256HexPrefix(null, 16), "空字节数组应安全返回空串");
        checkEq("", AnalyticsPolicy.fpSha256HexPrefix(new byte[0], 16), "零长度字节数组应安全返回空串");
        checkEq("abc123", AnalyticsPolicy.fpSanitizeHeaderValue("  abc\r\n123\u0000  ", 32), "请求头值清洗应剥离换行与 NUL");
        check(!relOk.getBoolean("uninstall_required") && "".equals(relOk.getString("install_hint")),
                "老清单缺省 uninstall_required/install_hint 时应安全默认 false 与空串");
        String relUninstall = validRel.replace("\"force\":false}",
                "\"force\":false,\"uninstall_required\":true,\"install_hint\":\"请先卸载旧版再前往官网安装\"}");
        JSONObject parsedUninstall = AnalyticsPolicy.fpParseReleaseManifest(relUninstall, 1318L, "release.example.com");
        check(parsedUninstall != null && parsedUninstall.getBoolean("uninstall_required")
                        && "请先卸载旧版再前往官网安装".equals(parsedUninstall.getString("install_hint")),
                "新清单应正确解析 uninstall_required 与 install_hint");

        // 20. v1.0.21 回归：空闲监听 Socket closed / 有线 USB NCM 断连尾随去重 + lwIP 1Hz 信息行降噪
        Class<?> analyticsCls = Class.forName("com.freeplay.analytics.FreePlayAnalytics");
        java.lang.reflect.Method isWiredErr = analyticsCls.getDeclaredMethod("fpIsWiredDisconnectError", String.class);
        java.lang.reflect.Method classifyNonActive = analyticsCls.getDeclaredMethod(
                "fpClassifyNonActiveTransportError", String.class, long.class, long.class);
        check((Boolean) isWiredErr.invoke(null,
                "Android could not queue the NCM read request (api=32 endpoint=0x88 firstBytes=32768 fallbackBytes=2048)"),
                "应识别有线 NCM 读取入队失败文案");
        check((Boolean) isWiredErr.invoke(null, "NCM bridge is closed"), "应识别 NCM bridge is closed");
        check(!((Boolean) isWiredErr.invoke(null, "AirPlay TLS handshake failed")), "非有线 NCM 异常不得误识别");
        checkEq("idle_socket_closed", classifyNonActive.invoke(null, "Socket closed", 20_000L, 0L),
                "无活跃会话且无正常结束记录时的 Socket closed 应归类为空闲监听关闭");
        checkEq("teardown_socket_closed", classifyNonActive.invoke(null, "Socket closed", 12_000L, 10_000L),
                "正常结束 3 秒窗口内的 Socket closed 应归类为 teardown_socket_closed");
        checkEq("teardown_usb_disconnect",
                classifyNonActive.invoke(null, "Android could not queue the NCM read request (api=32)", 12_000L, 10_000L),
                "正常结束 3 秒窗口内的有线 NCM 断连应归类为 teardown_usb_disconnect");
        check(classifyNonActive.invoke(null, "Android could not queue the NCM read request (api=32)", 20_000L, 10_000L) == null,
                "超出结束窗口的有线 NCM 异常不得被静默忽略");
        check(classifyNonActive.invoke(null, "AirPlay RTSP timeout", 11_000L, 10_000L) == null,
                "真实协议异常不得被忽略");
        check(!((Boolean) logFilter.invoke(null,
                "01-01 18:49:49.001 I/xcertplay-lwip(20031): lwIP assert: sizeof(struct ip6_reass_helper) <= PBUF_POOL_BUFSIZE")),
                "应过滤高频 lwIP ip6_reass_helper 常规信息行");
        check((Boolean) logFilter.invoke(null,
                "01-01 18:49:51.001 E/xcertplay-usb(20031): Android could not queue the NCM read request"),
                "不得误滤真实 USB 传输异常日志");

        // 21. v1.0.22 回归：有线拔线 8 秒窗口、后台建连首帧指标区分、连接阶段归一化、BufferQueue 刷屏折叠与非极氪属性门禁
        checkEq("teardown_usb_disconnect",
                classifyNonActive.invoke(null, "Android could not queue the NCM read request (api=32)", 17_999L, 10_000L),
                "正常结束 8 秒窗口内的延迟有线 NCM 断连应归类为 teardown_usb_disconnect");
        checkEq("teardown_usb_disconnect",
                classifyNonActive.invoke(null, "NCM bridge is closed", 18_000L, 10_000L),
                "正常结束恰好 8 秒边界的有线 NCM 断连应归类为 teardown_usb_disconnect");
        check(classifyNonActive.invoke(null, "NCM bridge is closed", 18_001L, 10_000L) == null,
                "超过 8 秒窗口的有线 NCM 断连必须照常上报");
        checkEq("idle_socket_closed",
                classifyNonActive.invoke(null, "Socket closed", 13_001L, 10_000L),
                "超过 3 秒窗口的 Socket closed 仍维持空闲归类而非 teardown");
        check(classifyNonActive.invoke(null, "Android could not queue the NCM read request (api=32)", 5_000L, 0L) == null,
                "冷插拔无历史正常结束时有线 NCM 异常不得抑制");

        java.lang.reflect.Method fmtFfReason = analyticsCls.getDeclaredMethod(
                "fpFormatFirstFrameReason", String.class, long.class, long.class, boolean.class, long.class);
        java.lang.reflect.Method fmtFfCrumb = analyticsCls.getDeclaredMethod(
                "fpFormatFirstFrameBreadcrumb", String.class, long.class, long.class, boolean.class, long.class);
        checkEq("CarPlay 首帧就绪 (iPhone17,1) 耗时=820ms",
                fmtFfReason.invoke(null, "iPhone17,1", 10_000L, 10_820L, false, 0L),
                "前台正常建连的首帧 reason 格式应保持兼容");
        checkEq("video_ready firstFrame=820ms iPhone17,1",
                fmtFfCrumb.invoke(null, "iPhone17,1", 10_000L, 10_820L, false, 0L),
                "前台正常建连的首帧面包屑格式应保持兼容");
        checkEq("CarPlay 后台建连首帧就绪 (iPhone17,1) 前台出帧=474ms（后台等待=253s）",
                fmtFfReason.invoke(null, "iPhone17,1", 1_000L, 254_474L, true, 254_000L),
                "后台建连切回前台后应拆分前台出帧耗时与后台等待时长");
        checkEq("video_ready(bg) fgFirstFrame=474ms bgWait=253s iPhone17,1",
                fmtFfCrumb.invoke(null, "iPhone17,1", 1_000L, 254_474L, true, 254_000L),
                "后台建连切回前台的面包屑应清晰区分 fgFirstFrame 与 bgWait");
        checkEq("CarPlay 后台建连首帧就绪 总耗时=253474ms",
                fmtFfReason.invoke(null, "", 1_000L, 254_474L, true, 500L),
                "未观测到后台切前台时间点时应安全标注为后台建连总耗时");

        java.lang.reflect.Method normStage = analyticsCls.getDeclaredMethod(
                "fpNormalizeConnectionStage", String.class, String.class, String.class);
        checkEq("Waiting for iPhone",
                normStage.invoke(null, "等待连接 iPhone", "  Waiting\nfor\tiPhone  ", "secret_key_123456"),
                "连接阶段归一化应优先取英文标准阶段并折叠换行与多空白");
        checkEq("等待无线热点就绪",
                normStage.invoke(null, "等待无线热点就绪", "   ", "secret_key_123456"),
                "英文标准阶段为空时应回退展示阶段");
        String stageScrubbed = (String) normStage.invoke(
                null, "", "Connecting mac=AA:BB:CC:DD:EE:FF ip=192.168.1.10 key=secret_key_123456", "secret_key_123456");
        check(!stageScrubbed.contains("AA:BB:CC:DD:EE:FF")
                        && !stageScrubbed.contains("192.168.1.10")
                        && !stageScrubbed.contains("secret_key_123456"),
                "连接阶段文案必须经过敏感信息脱敏");
        checkEq("", normStage.invoke(null, "  ", null, ""), "空阶段文案应返回空串");

        // 真实 CarPlayStatus.HotspotReady 阶段模板（existing_wifi_ready / status_hotspot_ready）裸 SSID 脱敏回归
        String existingWifiEn = (String) normStage.invoke(
                null,
                "现有 Wi-Fi 就绪：张三的 iPhone · 5 GHz · 信道 149 · 192.168.43.1",
                "Existing Wi-Fi ready: 张三的 iPhone · 5 GHz · channel 149 · 192.168.43.1",
                "secret_key_123456");
        checkEq("Existing Wi-Fi ready: <REDACTED_SSID> · 5 GHz · channel 149 · <REDACTED_IP>",
                existingWifiEn,
                "英文 existing_wifi_ready 模板必须脱敏裸 SSID 与 IP，并保留频段/信道诊断信息");
        String existingWifiZh = (String) normStage.invoke(
                null,
                "现有 Wi-Fi 就绪：张三的 iPhone · 5 GHz · 信道 149 · 192.168.43.1",
                "",
                "secret_key_123456");
        check(!existingWifiZh.contains("张三") && !existingWifiZh.contains("iPhone")
                        && existingWifiZh.contains("<REDACTED_SSID>") && existingWifiZh.contains("<REDACTED_IP>"),
                "中文回退 existing_wifi_ready 模板必须脱敏裸 SSID 与 IP");
        String hotspotReadyEn = (String) normStage.invoke(
                null,
                "热点就绪：车机热点、极氪001-张三、5 GHz，信道 149",
                "Hotspot ready: Car hotspot, 极氪001-张三, 5 GHz, channel 149",
                "secret_key_123456");
        checkEq("Hotspot ready: Car hotspot, <REDACTED_SSID>, 5 GHz, channel 149",
                hotspotReadyEn,
                "英文 status_hotspot_ready 模板必须脱敏第 2 段裸 SSID 并保留后端/频段/信道");
        String hotspotReadyCommaSsid = (String) normStage.invoke(
                null,
                "",
                "Hotspot ready: Local hotspot, Alice, Bob iPhone, 5 GHz, channel 36",
                "");
        checkEq("Hotspot ready: Local hotspot, <REDACTED_SSID>, 5 GHz, channel 36",
                hotspotReadyCommaSsid,
                "SSID 内部包含逗号时仍须完整脱敏");
        String hotspotReadyZh = (String) normStage.invoke(
                null,
                "热点就绪：车机热点、极氪001-张三、5 GHz，信道 149",
                "",
                "");
        check(!hotspotReadyZh.contains("张三") && !hotspotReadyZh.contains("极氪001")
                        && hotspotReadyZh.contains("<REDACTED_SSID>") && hotspotReadyZh.contains("5 GHz"),
                "中文回退 status_hotspot_ready 模板必须脱敏裸 SSID");
        String hotspotReadyLongSsid = (String) normStage.invoke(
                null,
                "",
                "Hotspot ready: Local hotspot, 张三的超长个人热点名称".repeat(1) + "X".repeat(120) + ", 5 GHz, channel 149",
                "");
        check(!hotspotReadyLongSsid.contains("张三") && !hotspotReadyLongSsid.contains("XXXX")
                        && hotspotReadyLongSsid.contains("<REDACTED_SSID>"),
                "超长裸 SSID 必须在 120 字节裁剪前完成脱敏");

        // BufferQueueProducer dequeueBuffer,TIMED_OUT 突发折叠 & 深蓝属性噪音过滤
        check(!((Boolean) logFilter.invoke(null,
                "01-01 20:10:00.001 W/libc (1234): Access denied finding property \"persist.vendor.buffers.more.apps\"")),
                "应过滤非极氪平台 persist.vendor.buffers.more.apps 属性拒绝噪音");
        check(!((Boolean) logFilter.invoke(null,
                "01-01 20:10:00.002 W/libc (1234): selinux vendor_display_buffer_prop denied")),
                "应过滤 vendor_display_buffer_prop 噪音");
        java.util.List<String> burstLines = new java.util.ArrayList<String>();
        burstLines.add("01-01 19:50:29.100 I/xcertplay-usb(27348): session started");
        for (int i = 0; i < 50; i++) {
            burstLines.add("01-01 19:50:29." + String.format("%03d", 200 + i)
                    + " E/BufferQueueProducer(27348): [SurfaceView[com.freeplay.app/com.shilapi.xcertplay.SameTaskCarPlayHostActivity]#10] dequeueBuffer,TIMED_OUT buf=0xb400, state=DEQUEUED");
        }
        burstLines.add("01-01 19:50:30.000 E/BufferQueueProducer(27348): [SurfaceTexture-0] queueBuffer: BufferQueue has been abandoned");
        burstLines.add("01-01 19:50:30.100 I/xcertplay-usb(27348): session active");
        java.lang.reflect.Method filterBatch = analyticsCls.getDeclaredMethod(
                "fpFilterLogcatLines", java.util.List.class, int.class, String.class);
        @SuppressWarnings("unchecked")
        java.util.List<String> filteredBurst = (java.util.List<String>) filterBatch.invoke(null, burstLines, 60, "secret_key_123456");
        checkEq(5, filteredBurst.size(), "50 条重复 dequeueBuffer TIMED_OUT 应折叠为首条+1 条汇总，释放诊断配额");
        check(filteredBurst.get(1).contains("dequeueBuffer,TIMED_OUT"), "应保留第 1 条 dequeueBuffer TIMED_OUT 原文线索");
        check(filteredBurst.get(2).contains("BufferQueue has been abandoned"), "不得误折叠致命 BufferQueue has been abandoned 行");
        check(filteredBurst.get(4).contains("x49"), "折叠汇总应准确统计省略条数 x49");

        // DeviceProfileCollector ro.vendor.dhu_type 条件门禁校验
        check(!safeProps.contains("ro.vendor.dhu_type"), "ro.vendor.dhu_type 不得无条件放在通用 SAFE_SYSTEM_PROPS 中");
        java.lang.reflect.Method shouldProbeDhu = Class.forName("com.freeplay.analytics.DeviceProfileCollector")
                .getDeclaredMethod("fpShouldProbeZeekrVendorDhuProp",
                        String.class, String.class, String.class, String.class, String.class, String.class, Map.class);
        check((Boolean) shouldProbeDhu.invoke(null, "aptiv", "Qualcomm", "Zeekr DHU for arm64", "zeekr_dhu", "zeekr_dhu", "", Collections.emptyMap()),
                "极氪 001/007 (aptiv/zeekr_dhu) 必须继续探测 ro.vendor.dhu_type");
        check((Boolean) shouldProbeDhu.invoke(null, "qti", "Qualcomm QTI", "msmnile_gvmq for arm64", "zeekr_dhu_sa8295", "zeekr_dhu_sa8295", "", Collections.emptyMap()),
                "极氪 7X/007GT/9X (zeekr_dhu_sa8295) 必须继续探测 ro.vendor.dhu_type");
        Map<String, String> zeekrPropMap = new HashMap<String, String>();
        zeekrPropMap.put("persist.sys.vehiclecode", "DC1E-A2-BASE");
        check((Boolean) shouldProbeDhu.invoke(null, "unknown", "unknown", "unknown", "unknown", "unknown", "", zeekrPropMap),
                "已读到极氪车型属性时必须继续探测 ro.vendor.dhu_type");
        check(!((Boolean) shouldProbeDhu.invoke(null, "Deepal", "Megatronix", "S07", "andes", "andes", "", Collections.emptyMap())),
                "深蓝 S07 非极氪车机不得探测 ro.vendor.dhu_type");
        check(!((Boolean) shouldProbeDhu.invoke(null, "Xiaomi", "Xiaomi", "25113PN0EC", "pudding", "pudding", "", Collections.emptyMap())),
                "小米/红米手机不得探测 ro.vendor.dhu_type");
        check(!((Boolean) shouldProbeDhu.invoke(null, "GRI", "GRI", "PAD", "PAD", "PAD", "", Collections.emptyMap())),
                "非极氪平板不得探测 ro.vendor.dhu_type");

        System.out.println("全部埋点策略 JVM 单元测试通过：共 " + passed + " 项断言");
    }
}
