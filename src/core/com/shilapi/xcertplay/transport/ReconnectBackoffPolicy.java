package com.shilapi.xcertplay.transport;

import android.content.Context;
import android.os.SystemClock;
import java.util.Locale;

/**
 * 重连退避与前台自动恢复策略（有线与无线共用）：
 * 1. 有线连接遇到 iPhone 锁屏（password protected）时，使用温和阶梯退避（4s -> 6s -> 8s -> 10s），
 *    避免每 0.5s~1s 反复重建 USB 会话触发底层设备受限错误；
 * 2. 有线连接遇到 USB 权限被拒绝/未授予时，使用防弹窗风暴退避（6s -> 12s -> 20s -> 30s），
 *    避免车机连续不断弹出系统 USB 授权框；用户手动重连或重新插拔线缆仍会立即清零重连；
 * 3. 无线启动重试耗尽（startupRetryStopped）后，当用户再次切回前台且满足就绪条件与冷却窗口时，
 *    自动恢复一轮无线连接尝试，避免页面永久停在停止重试态。
 */
public final class ReconnectBackoffPolicy {
    public static final long FOREGROUND_RECOVERY_COOLDOWN_MS = 15_000L;

    private static final long[] PASSWORD_PROTECTED_DELAYS_MS = {4_000L, 6_000L, 8_000L, 10_000L};
    private static final long[] USB_PERMISSION_DENIED_DELAYS_MS = {6_000L, 12_000L, 20_000L, 30_000L};

    private static final Object LOCK = new Object();
    private static long lastForegroundRecoveryElapsedMs = -1L;
    private static boolean lastStartupStopRetryable = false;

    private ReconnectBackoffPolicy() {
    }

    /** 判断错误文案是否表示 iPhone 当前处于锁屏状态，需等待用户解锁。 */
    public static boolean isPasswordProtectedMessage(String message) {
        if (message == null) {
            return false;
        }
        String lower = message.trim().toLowerCase(Locale.ROOT);
        if (lower.isEmpty()) {
            return false;
        }
        return lower.contains("password protected")
                || lower.contains("unlock your iphone")
                || lower.contains("unlock the iphone")
                || lower.contains("已锁定")
                || lower.contains("解锁 iphone");
    }

    /** 判断错误文案是否表示 USB 授权被拒绝或尚未授予，需放缓自动重连以防弹窗风暴。 */
    public static boolean isUsbPermissionDeniedMessage(String message) {
        if (message == null) {
            return false;
        }
        String lower = message.trim().toLowerCase(Locale.ROOT);
        if (lower.isEmpty()) {
            return false;
        }
        return lower.contains("usb permission was denied")
                || lower.contains("usb permission was not granted")
                || lower.contains("usb permission has not been granted");
    }

    /**
     * 按失败类型调整自动重连延时：
     * - iPhone 锁屏：最低退避阶梯 4s / 6s / 8s / 10s；
     * - USB 权限拒绝：最低退避阶梯 6s / 12s / 20s / 30s；
     * - 其他场景：保持原延时不变。
     */
    public static long adjustReconnectDelayMs(
            String reason,
            String englishReason,
            long defaultDelayMs,
            int reconnectAttempts) {
        int index = Math.max(0, reconnectAttempts);
        if (isUsbPermissionDeniedMessage(reason) || isUsbPermissionDeniedMessage(englishReason)) {
            long floor = USB_PERMISSION_DENIED_DELAYS_MS[Math.min(index, USB_PERMISSION_DENIED_DELAYS_MS.length - 1)];
            return Math.max(defaultDelayMs, floor);
        }
        if (isPasswordProtectedMessage(reason) || isPasswordProtectedMessage(englishReason)) {
            long floor = PASSWORD_PROTECTED_DELAYS_MS[Math.min(index, PASSWORD_PROTECTED_DELAYS_MS.length - 1)];
            return Math.max(defaultDelayMs, floor);
        }
        return defaultDelayMs;
    }

    /**
     * 记录最近一次进入 startupRetryStopped 状态的原因是否属于可重试故障耗尽。
     * 即使本轮之前曾发生过可重试超时（retryCount > 0），若最终由不可重试故障（如 HOTSPOT_CONFIGURATION）
     * 触发停止，此处也会覆写为 false，防止切回前台后误触发自动重试。
     */
    public static void recordStartupStop(boolean retryable) {
        synchronized (LOCK) {
            lastStartupStopRetryable = retryable;
        }
    }

    /**
     * 纯 JVM 可测判定：无线启动重试耗尽后返回前台时，是否应自动恢复一轮连接尝试。
     * 仅对最近一次停止确属可重试耗尽（lastStartupStopRetryable && retryCount > 0）生效，并受 15 秒冷却保护。
     */
    public static boolean shouldAutoRecoverExhaustedWirelessStartup(
            boolean eligible,
            int retryCount,
            boolean bluetoothCurrentlyOn,
            long nowElapsedMs) {
        if (!eligible || retryCount <= 0 || !bluetoothCurrentlyOn) {
            return false;
        }
        synchronized (LOCK) {
            if (!lastStartupStopRetryable) {
                return false;
            }
            if (lastForegroundRecoveryElapsedMs >= 0L
                    && nowElapsedMs >= lastForegroundRecoveryElapsedMs
                    && (nowElapsedMs - lastForegroundRecoveryElapsedMs) < FOREGROUND_RECOVERY_COOLDOWN_MS) {
                return false;
            }
            lastForegroundRecoveryElapsedMs = nowElapsedMs;
            lastStartupStopRetryable = false;
            return true;
        }
    }

    /** Android 运行时入口：结合蓝牙开关状态与单调时钟判定是否执行前台自动恢复。 */
    public static boolean shouldAutoRecoverExhaustedWirelessStartup(
            Context context,
            boolean eligible,
            int retryCount) {
        if (!eligible || retryCount <= 0) {
            return false;
        }
        if (!BluetoothWaitPolicy.isBluetoothAdapterEnabled(context)) {
            return false;
        }
        return shouldAutoRecoverExhaustedWirelessStartup(
                true,
                retryCount,
                true,
                SystemClock.elapsedRealtime());
    }

    static void resetForTests() {
        synchronized (LOCK) {
            lastForegroundRecoveryElapsedMs = -1L;
            lastStartupStopRetryable = false;
        }
    }
}
