package com.zcplay.ext.blindspot;

import android.hardware.camera2.CameraCaptureSession;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * 转向补盲线程与相机退出生命周期防护类：
 * 1. 共享摄像头线程安全排空退出：热卸载后保留 450ms（覆盖 CLOSE_TIMEOUT_MS=350ms）排空窗口，
 *    排空期间同线程调用 getCamHandler() 复用当前排空线程，杜绝卸载后反向重建孤儿线程与死线程异常；
 * 2. 主线程同步卸载兜底：已在主线程时直接同步执行卸载清理，消除快速热开关竞态；
 * 3. 关闭 CameraCaptureSession 前先调用 stopRepeating() 停止重复请求，避免 HAL 继续向即将释放的队列推帧；
 * 4. 补盲退出时将释放任务插队至相机线程队首并有界等待（默认 120ms），确保相机在 SurfaceTexture 释放前完成停流，
 *    消除退出时的 BufferQueue has been abandoned 报错并避免阻塞 UI 线程。
 */
public final class BlindSpotThreadGuard {
    private static final long DRAIN_QUIT_DELAY_MS = 450L;
    public static final long RELEASE_AWAIT_TIMEOUT_MS = 120L;

    private static final Object THREAD_LOCK = new Object();
    private static HandlerThread activeCamThread;
    private static Handler activeCamHandler;
    private static final ConcurrentHashMap<Thread, Handler> drainingHandlers = new ConcurrentHashMap<>();

    private BlindSpotThreadGuard() {}

    public static HandlerThread getOrCreateCamThread() {
        synchronized (THREAD_LOCK) {
            if (activeCamThread != null && activeCamThread.isAlive() && activeCamThread.getLooper() != null) {
                return activeCamThread;
            }
            HandlerThread thread = new HandlerThread("zcarplay-blindspot-cam", -1);
            thread.start();
            activeCamThread = thread;
            activeCamHandler = null;
            return thread;
        }
    }

    public static Handler getOrCreateCamHandler() {
        Handler draining = drainingHandlers.get(Thread.currentThread());
        if (draining != null) {
            return draining;
        }
        synchronized (THREAD_LOCK) {
            Handler drainingLocked = drainingHandlers.get(Thread.currentThread());
            if (drainingLocked != null) {
                return drainingLocked;
            }
            HandlerThread thread = getOrCreateCamThread();
            if (activeCamHandler == null) {
                activeCamHandler = new Handler(thread.getLooper());
            }
            return activeCamHandler;
        }
    }

    public static void releaseSharedCamThread() {
        final HandlerThread oldThread;
        final Handler oldHandler;
        synchronized (THREAD_LOCK) {
            oldThread = activeCamThread;
            oldHandler = activeCamHandler;
            activeCamThread = null;
            activeCamHandler = null;
            if (oldThread != null && oldHandler != null && oldThread.isAlive()) {
                drainingHandlers.put(oldThread, oldHandler);
            }
        }
        if (oldThread == null) {
            return;
        }
        if (oldHandler != null && oldThread.isAlive()) {
            Runnable quitTask = new Runnable() {
                @Override
                public void run() {
                    drainingHandlers.remove(oldThread);
                    try {
                        oldThread.quitSafely();
                    } catch (Throwable ignored) {
                    }
                }
            };
            boolean posted = false;
            try {
                posted = oldHandler.postDelayed(quitTask, DRAIN_QUIT_DELAY_MS);
            } catch (Throwable ignored) {
            }
            if (!posted) {
                drainingHandlers.remove(oldThread);
                try {
                    oldThread.quitSafely();
                } catch (Throwable ignored) {
                }
            }
        } else {
            drainingHandlers.remove(oldThread);
            try {
                oldThread.quitSafely();
            } catch (Throwable ignored) {
            }
        }
    }

    public static void runOnMainSyncOrPost(Handler mainHandler, Runnable action) {
        if (action == null) {
            return;
        }
        try {
            if (Looper.myLooper() == Looper.getMainLooper()) {
                action.run();
                return;
            }
        } catch (Throwable ignored) {
        }
        if (mainHandler != null) {
            mainHandler.post(action);
        } else {
            action.run();
        }
    }

    public static void stopAndCloseCaptureSession(CameraCaptureSession session) {
        if (session == null) {
            return;
        }
        try {
            session.stopRepeating();
        } catch (Throwable ignored) {
        }
        try {
            session.abortCaptures();
        } catch (Throwable ignored) {
        }
        try {
            session.close();
        } catch (Throwable ignored) {
        }
    }

    public static void postReleaseAndAwaitBrief(Handler camHandler, Runnable releaseTask) {
        postReleaseAndAwaitBrief(camHandler, releaseTask, RELEASE_AWAIT_TIMEOUT_MS);
    }

    public static boolean postReleaseAndAwaitBrief(final Handler camHandler, final Runnable releaseTask, long maxWaitMs) {
        if (releaseTask == null) {
            return true;
        }
        if (camHandler == null) {
            releaseTask.run();
            return true;
        }
        boolean onSameThread = false;
        try {
            Looper looper = camHandler.getLooper();
            onSameThread = (looper != null && looper.getThread() == Thread.currentThread());
        } catch (Throwable ignored) {
        }
        if (onSameThread) {
            try {
                releaseTask.run();
            } catch (Throwable ignored) {
            }
            return true;
        }
        return runAndAwaitOnDispatcher(
                new java.util.function.Function<Runnable, Boolean>() {
                    @Override
                    public Boolean apply(Runnable wrapped) {
                        boolean posted = false;
                        try {
                            posted = camHandler.postAtFrontOfQueue(wrapped);
                        } catch (Throwable ignored) {
                        }
                        if (!posted) {
                            try {
                                posted = camHandler.post(wrapped);
                            } catch (Throwable ignored) {
                            }
                        }
                        return Boolean.valueOf(posted);
                    }
                },
                releaseTask,
                maxWaitMs);
    }

    /**
     * 纯 JVM 同步等待辅助（供回归单元测试验证队列调度与超时边界）。
     */
    public static boolean runAndAwaitOnDispatcher(
            java.util.function.Function<Runnable, Boolean> dispatcher,
            final Runnable task,
            long maxWaitMs) {
        if (task == null) {
            return true;
        }
        if (dispatcher == null) {
            task.run();
            return true;
        }
        final CountDownLatch latch = new CountDownLatch(1);
        Runnable wrapped = new Runnable() {
            @Override
            public void run() {
                try {
                    task.run();
                } finally {
                    latch.countDown();
                }
            }
        };
        Boolean accepted = dispatcher.apply(wrapped);
        if (accepted == null || !accepted.booleanValue()) {
            return false;
        }
        if (maxWaitMs <= 0L) {
            return false;
        }
        try {
            return latch.await(maxWaitMs, TimeUnit.MILLISECONDS);
        } catch (InterruptedException ie) {
            Thread.currentThread().interrupt();
            return false;
        }
    }
}
