package com.shilapi.xcertplay.transport;

import android.bluetooth.BluetoothAdapter;
import android.bluetooth.BluetoothManager;
import android.content.Context;
import android.os.Handler;

/**
 * 无线连接蓝牙关闭静默等待策略：
 * 1. 当连接失败原因为车机蓝牙关闭且当前蓝牙仍处于关闭态时，不再按退避定时器每 16 秒循环重建无线协议栈，
 *    改为由蓝牙开启广播（ACTION_STATE_CHANGED == STATE_ON）与页面回到前台时立即唤醒恢复；
 * 2. 若在判定瞬间蓝牙已重新开启，则直接放行重连调度，避免状态竞态漏连。
 */
public final class BluetoothWaitPolicy {
    private BluetoothWaitPolicy() {
    }

    /** 纯逻辑判定：是否应暂停定时轮询并静默等待蓝牙开启。 */
    public static boolean shouldDeferReconnectUntilBluetoothOn(
            boolean waitsForBluetooth,
            boolean bluetoothCurrentlyOn) {
        return waitsForBluetooth && !bluetoothCurrentlyOn;
    }

    /** 纯逻辑判定：页面回到前台时是否应立即唤醒挂起中的蓝牙等待重连任务。 */
    public static boolean shouldWakePendingBluetoothReconnect(
            boolean reconnectScheduled,
            boolean waitsForBluetooth,
            boolean hasPendingReconnect,
            boolean bluetoothCurrentlyOn) {
        return reconnectScheduled
                && waitsForBluetooth
                && hasPendingReconnect
                && bluetoothCurrentlyOn;
    }

    /** 安全检测当前车机蓝牙适配器是否处于开启态（无权限或异常时保守返回 false，由系统广播兜底）。 */
    @SuppressWarnings("deprecation")
    public static boolean isBluetoothAdapterEnabled(Context context) {
        try {
            BluetoothAdapter adapter = null;
            if (context != null) {
                Object svc = context.getSystemService(Context.BLUETOOTH_SERVICE);
                if (svc instanceof BluetoothManager) {
                    adapter = ((BluetoothManager) svc).getAdapter();
                }
            }
            if (adapter == null) {
                adapter = BluetoothAdapter.getDefaultAdapter();
            }
            return adapter != null && adapter.isEnabled();
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 判定本次重连是否需要挂载延时定时器（蓝牙关闭期间返回 false，停止无意义空转重建）。 */
    public static boolean shouldScheduleTimedReconnect(Context context, boolean waitsForBluetooth) {
        if (!waitsForBluetooth) {
            return true;
        }
        return !shouldDeferReconnectUntilBluetoothOn(true, isBluetoothAdapterEnabled(context));
    }

    /** 页面回到前台时复核蓝牙状态：若蓝牙已重新开启且存在挂起等待重连任务，则立刻投递执行。 */
    public static boolean maybeWakePendingReconnect(
            Context context,
            boolean reconnectScheduled,
            boolean waitsForBluetooth,
            Runnable pendingReconnect,
            Handler mainHandler) {
        if (mainHandler == null || pendingReconnect == null) {
            return false;
        }
        if (!shouldWakePendingBluetoothReconnect(
                reconnectScheduled,
                waitsForBluetooth,
                true,
                isBluetoothAdapterEnabled(context))) {
            return false;
        }
        mainHandler.removeCallbacks(pendingReconnect);
        mainHandler.post(pendingReconnect);
        return true;
    }
}
