package com.shilapi.xcertplay.transport;

import android.hardware.usb.UsbDeviceConnection;
import android.hardware.usb.UsbEndpoint;
import android.hardware.usb.UsbRequest;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/**
 * 有线 USB NCM 读取请求单次重建辅助类：
 * 当已有 UsbRequest 入队失败时，先安全关闭旧请求并尝试重建且初始化一次新 UsbRequest，
 * 以便恢复偶发内核请求句柄失效；若设备已真实拔出或初始化失败则安全清理并返回 null。
 */
public final class NcmReadRetryHelper {
    public static final long RECREATE_SETTLE_DELAY_MS = 15L;

    private NcmReadRetryHelper() {
    }

    /**
     * 关闭旧 UsbRequest，在失败恢复路径上短暂等待 15ms 让底层 USB 端点完成瞬态复位，
     * 再创建并初始化一次新 UsbRequest；任一步骤失败或线程被中断时返回 null 且确保新句柄不泄漏。
     */
    public static UsbRequest recreateUsbReadRequest(
            final UsbDeviceConnection connection,
            final UsbEndpoint inEndpoint,
            final UsbRequest oldRequest) {
        return recreateRequest(
                oldRequest,
                new Consumer<UsbRequest>() {
                    @Override
                    public void accept(UsbRequest req) {
                        req.close();
                    }
                },
                (connection != null && inEndpoint != null)
                        ? new Runnable() {
                            @Override
                            public void run() {
                                try {
                                    Thread.sleep(RECREATE_SETTLE_DELAY_MS);
                                } catch (InterruptedException ie) {
                                    Thread.currentThread().interrupt();
                                }
                            }
                        }
                        : null,
                (connection != null && inEndpoint != null)
                        ? new Supplier<UsbRequest>() {
                            @Override
                            public UsbRequest get() {
                                return new UsbRequest();
                            }
                        }
                        : null,
                new Predicate<UsbRequest>() {
                    @Override
                    public boolean test(UsbRequest req) {
                        return req.initialize(connection, inEndpoint);
                    }
                });
    }

    /**
     * 通用纯 JVM 可测重建骨架（无等待钩子，向后兼容）。
     */
    public static <T> T recreateRequest(
            T oldRequest,
            Consumer<T> closer,
            Supplier<T> factory,
            Predicate<T> initializer) {
        return recreateRequest(oldRequest, closer, null, factory, initializer);
    }

    /**
     * 通用纯 JVM 可测重建骨架：保证旧句柄必定尝试关闭、等待期间若线程被中断则中止重建、
     * 新句柄初始化失败或抛异常时必定关闭并返回 null。
     */
    public static <T> T recreateRequest(
            T oldRequest,
            Consumer<T> closer,
            Runnable settlePause,
            Supplier<T> factory,
            Predicate<T> initializer) {
        if (oldRequest != null && closer != null) {
            try {
                closer.accept(oldRequest);
            } catch (Throwable ignored) {
            }
        }
        if (factory == null || initializer == null) {
            return null;
        }
        if (settlePause != null) {
            try {
                settlePause.run();
            } catch (Throwable ignored) {
            }
            if (Thread.currentThread().isInterrupted()) {
                return null;
            }
        }
        T fresh = null;
        try {
            fresh = factory.get();
            if (fresh == null) {
                return null;
            }
            if (initializer.test(fresh)) {
                return fresh;
            }
        } catch (Throwable ignored) {
        }
        if (fresh != null && closer != null) {
            try {
                closer.accept(fresh);
            } catch (Throwable ignored) {
            }
        }
        return null;
    }
}
