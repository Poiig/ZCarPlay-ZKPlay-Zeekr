package com.shilapi.xcertplay;

import android.appwidget.AppWidgetManager;
import android.content.Context;
import android.content.pm.PackageManager;

/**
 * 桌面微件系统服务可用性守护：
 * 部分精简车机 ROM 未发布系统 appwidget 服务，重复调用 AppWidgetManager.getInstance() 会每秒触发
 * SystemServiceRegistry 警告刷屏；首次探测不可用后缓存短路返回 null，避免无意义系统服务查找与日志污染。
 */
public final class AppWidgetAvailabilityGuard {
    static final int STATE_UNKNOWN = 0;
    static final int STATE_AVAILABLE = 1;
    static final int STATE_UNAVAILABLE = -1;

    private static volatile int serviceState = STATE_UNKNOWN;

    private AppWidgetAvailabilityGuard() {
    }

    /** 纯逻辑状态迁移（供纯 JVM 单测校验）。 */
    public static int resolveNextState(int currentState, boolean hasFeature, boolean managerNonNull) {
        if (currentState == STATE_UNAVAILABLE) {
            return STATE_UNAVAILABLE;
        }
        if (!hasFeature || !managerNonNull) {
            return STATE_UNAVAILABLE;
        }
        return STATE_AVAILABLE;
    }

    /** 重置缓存状态（仅测试使用）。 */
    static void resetForTests() {
        serviceState = STATE_UNKNOWN;
    }

    /** 获取可用的 AppWidgetManager；若车机未提供 appwidget 服务则短路返回 null。 */
    public static AppWidgetManager getAvailableManager(Context context) {
        if (context == null || serviceState == STATE_UNAVAILABLE) {
            return null;
        }
        try {
            if (serviceState == STATE_UNKNOWN) {
                PackageManager pm = context.getPackageManager();
                if (pm != null && !pm.hasSystemFeature(PackageManager.FEATURE_APP_WIDGETS)) {
                    serviceState = STATE_UNAVAILABLE;
                    return null;
                }
            }
            AppWidgetManager manager = AppWidgetManager.getInstance(context);
            serviceState = resolveNextState(serviceState, true, manager != null);
            return manager;
        } catch (Throwable ignored) {
            serviceState = STATE_UNAVAILABLE;
            return null;
        }
    }
}
