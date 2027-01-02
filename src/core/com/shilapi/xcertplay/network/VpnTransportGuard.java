package com.shilapi.xcertplay.network;

import java.net.ServerSocket;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.WeakHashMap;

/**
 * 传输守护辅助类（无线与有线共用）：
 * 1. 隔离副地址监听（additionalServers）异常，避免 IPv6 等辅助监听波动误杀主监听与在线 CarPlay 会话。
 * 2. 追踪每个 CarPlayVpnService 关联的外部活跃会话，消除 P2P 断开时 onSessionEnded 与 Socket closed 重复竞态上报。
 * 3. 识别无线空闲态监听套接字关闭（Socket closed）与有线 USB 拔线/重建期间的 NCM 断连异常，避免误报传输故障。
 */
public final class VpnTransportGuard {
    private static final Object LOCK = new Object();
    private static final WeakHashMap<Object, IdentityHashMap<Object, Boolean>> EXTERNAL_SESSIONS = new WeakHashMap<>();

    private VpnTransportGuard() {
    }

    public static boolean isSocketClosedMessage(String message) {
        if (message == null) {
            return false;
        }
        return "socket closed".equalsIgnoreCase(message.trim());
    }

    /**
     * 判断是否为无活跃 CarPlay 会话时的无线监听空闲关闭（如 P2P/热点重建导致监听套接字被内核回收）。
     * 该场景应静默重启监听，不应抛出传输异常事件或覆盖连接状态提示。
     */
    public static boolean isIdleSocketClosed(String message, boolean hasActiveSession) {
        return !hasActiveSession && isSocketClosedMessage(message);
    }

    /**
     * 严格判断异常文案是否属于有线 USB NCM 通道断连（不含通用无线 Socket closed）。
     */
    public static boolean isStrictlyWiredNcmDisconnectMessage(String message) {
        if (message == null) {
            return false;
        }
        String trimmed = message.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        String lower = trimmed.toLowerCase(Locale.ROOT);
        return lower.startsWith("android could not queue the ncm read request")
                || lower.startsWith("android could not initialize the ncm read request")
                || lower.startsWith("android returned no ncm read request")
                || lower.startsWith("ncm bridge is closed")
                || lower.startsWith("ncm read failed");
    }

    /**
     * 判断异常文案是否属于有线 USB NCM 拔线或底层会话释放时的预期断连异常。
     */
    public static boolean isWiredNcmDisconnectMessage(String message) {
        if (message == null) {
            return false;
        }
        String trimmed = message.trim();
        if (trimmed.isEmpty()) {
            return false;
        }
        if (isSocketClosedMessage(trimmed)) {
            return true;
        }
        return isStrictlyWiredNcmDisconnectMessage(trimmed);
    }

    /**
     * 判断是否为空闲/预连接态（无活跃 CarPlay 会话）的预期传输断连：
     * - 无线空闲态监听套接字关闭（Socket closed）；
     * - 有线 USB 预连接/重枚举复位期的 NCM 断连（Android could not queue/initialize/returned no NCM read request、
     *   NCM bridge is closed、NCM read failed）。
     * 该场景应静默重连，不应误报 carplay_error；有活跃会话时的异常仍交由既有活跃态链路处理，不在此处静默吞掉。
     */
    public static boolean isIdleTransportDisconnect(String message, boolean hasActiveSession) {
        return !hasActiveSession && isWiredNcmDisconnectMessage(message);
    }

    /**
     * 线程安全检查会话集合当前是否存在活跃会话（供 WiredLwipAirPlayServer 释放前判断）。
     */
    public static boolean hasAnySession(Object lock, Collection<?> sessions) {
        if (sessions == null) {
            return false;
        }
        if (lock != null) {
            synchronized (lock) {
                return !sessions.isEmpty();
            }
        }
        return !sessions.isEmpty();
    }

    /**
     * 有线 USB NCM 在存在活跃会话时拔线或底层通道关闭，fpDropLocked() 会触发活跃会话的 onSessionEnded
     * 完成清理与重连，此时无需再并发抛出重复的 NCM 断连传输异常。
     */
    public static boolean shouldSuppressWiredTransportErrorOnTeardown(String message, boolean hadActiveSessions) {
        return hadActiveSessions && isWiredNcmDisconnectMessage(message);
    }

    public static void onSessionAdded(Object service, Object session, boolean notifiesListener) {
        if (service == null || session == null || !notifiesListener) {
            return;
        }
        synchronized (LOCK) {
            IdentityHashMap<Object, Boolean> set = EXTERNAL_SESSIONS.get(service);
            if (set == null) {
                set = new IdentityHashMap<>();
                EXTERNAL_SESSIONS.put(service, set);
            }
            set.put(session, Boolean.TRUE);
        }
    }

    public static void onSessionRemoved(Object service, Object session) {
        if (service == null || session == null) {
            return;
        }
        synchronized (LOCK) {
            IdentityHashMap<Object, Boolean> set = EXTERNAL_SESSIONS.get(service);
            if (set != null) {
                set.remove(session);
                if (set.isEmpty()) {
                    EXTERNAL_SESSIONS.remove(service);
                }
            }
        }
    }

    public static boolean hasExternalSessions(Object service) {
        if (service == null) {
            return false;
        }
        synchronized (LOCK) {
            IdentityHashMap<Object, Boolean> set = EXTERNAL_SESSIONS.get(service);
            return set != null && !set.isEmpty();
        }
    }

    public static void clearSessions(Object service) {
        if (service == null) {
            return;
        }
        synchronized (LOCK) {
            EXTERNAL_SESSIONS.remove(service);
        }
    }

    /**
     * 当主监听发生 Socket closed（典型为 P2P 网卡下线内核销毁套接字）且本次释放已同步关闭活跃外部会话时，
     * 活跃会话自身的 onSessionEnded 已负责状态清理与自动重连，无需再并发抛出重复的 Socket closed 传输异常。
     */
    public static boolean shouldSuppressTransportErrorOnTeardown(String message, boolean hadExternalSessions) {
        return hadExternalSessions && isSocketClosedMessage(message);
    }

    /**
     * 主界面侧兜底去重：若会话已结束且已排程重连（或菜单打开时已标记待恢复），
     * 忽略紧随其后到达的尾随 Socket closed 或有线 NCM 断连异常，避免重复弹窗/误报与覆盖界面状态。
     */
    public static boolean shouldSuppressDuplicateHostError(
            String message,
            boolean hasActiveSession,
            boolean reconnectScheduled,
            boolean menuOpen,
            boolean recoveryPendingAfterMenu) {
        if (!(isSocketClosedMessage(message) || isWiredNcmDisconnectMessage(message)) || hasActiveSession) {
            return false;
        }
        return reconnectScheduled || (menuOpen && recoveryPendingAfterMenu);
    }

    /**
     * 从 additionalServers 列表按引用移除已失效的副监听套接字并安全关闭。
     */
    public static List<ServerSocket> removeAndCloseSecondary(
            List<? extends ServerSocket> additionalServers,
            ServerSocket failed) {
        if (failed != null) {
            try {
                failed.close();
            } catch (Throwable ignored) {
            }
        }
        if (additionalServers == null || additionalServers.isEmpty()) {
            return Collections.emptyList();
        }
        ArrayList<ServerSocket> kept = new ArrayList<>(additionalServers.size());
        for (ServerSocket s : additionalServers) {
            if (s != null && s != failed) {
                kept.add(s);
            }
        }
        return kept;
    }

    static void resetForTests() {
        synchronized (LOCK) {
            EXTERNAL_SESSIONS.clear();
        }
    }
}
