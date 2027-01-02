package com.shilapi.xcertplay.transport;

@kotlin.Metadata(d1 = {"\u0000~\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0010\u0003\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\n\n\u0002\u0018\u0002\n\u0002\b\u000e\n\u0002\u0018\u0002\n\u0002\b\u0006\u0018\u0000 F2\u00060\u0001j\u0002`\u0002:\u0002EFB5\b\u0002\u0012\u0006\u0010\u0003\u001a\u00020\u0004\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\u0006\u0010\u0007\u001a\u00020\b\u0012\u0012\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\n¢\u0006\u0004\b\r\u0010\u000eJ\u000e\u0010%\u001a\u00020\b2\u0006\u0010&\u001a\u00020'J\r\u0010\u001c\u001a\u0004\u0018\u00010\u0015¢\u0006\u0002\u0010(J\u000e\u0010)\u001a\u00020\b2\u0006\u0010*\u001a\u00020\u0017J\u001d\u0010+\u001a\u00020\b2\u0006\u0010*\u001a\u00020\u00172\u0006\u0010&\u001a\u00020'H\u0000¢\u0006\u0002\b,J\u0010\u0010-\u001a\u0004\u0018\u00010\u00172\u0006\u0010&\u001a\u00020'J\b\u0010.\u001a\u00020\fH\u0016J\b\u0010/\u001a\u00020\fH\u0002J\u0010\u00100\u001a\u00020\f2\u0006\u00101\u001a\u000202H\u0002J\u0010\u00103\u001a\u00020\f2\u0006\u00101\u001a\u000202H\u0002J\u0010\u00104\u001a\u00020\b2\u0006\u00101\u001a\u000202H\u0002J\u0012\u00105\u001a\u00020\f2\b\u00106\u001a\u0004\u0018\u00010!H\u0002J\u0012\u00107\u001a\u00020\f2\b\u00106\u001a\u0004\u0018\u00010!H\u0002J\u0012\u00108\u001a\u00020\f2\b\u00106\u001a\u0004\u0018\u00010!H\u0002J\b\u00109\u001a\u00020\fH\u0002J\b\u0010:\u001a\u00020\bH\u0002J\n\u0010;\u001a\u0004\u0018\u00010!H\u0002J\u0010\u0010<\u001a\u00020\b2\u0006\u0010*\u001a\u00020\u0015H\u0002J\u0018\u0010=\u001a\u00020\b2\u0006\u0010>\u001a\u00020\u00152\u0006\u0010*\u001a\u00020\u0017H\u0002J\u001e\u0010?\u001a\u00020\b2\u0006\u0010&\u001a\u00020'2\f\u0010@\u001a\b\u0012\u0004\u0012\u00020\b0AH\u0002J\u001e\u0010B\u001a\u0004\u0018\u00010!2\b\u0010C\u001a\u0004\u0018\u00010!2\b\u0010D\u001a\u0004\u0018\u00010!H\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\t\u001a\u000e\u0012\u0004\u0012\u00020\u000b\u0012\u0004\u0012\u00020\f0\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0010X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0011\u001a\b\u0012\u0004\u0012\u00020\u00130\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0014\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0014\u0010\u0016\u001a\b\u0012\u0004\u0012\u00020\u00170\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0018\u001a\u00020\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u001aX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0012\u0010\u001c\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0004\n\u0002\u0010\u001dR\u000e\u0010\u001e\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001f\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010 \u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010#\u001a\u00020$X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006G"}, d2 = {"Lcom/shilapi/xcertplay/transport/Iap2LinkChannel;", "Ljava/lang/AutoCloseable;", "Lkotlin/AutoCloseable;", "underlying", "Lcom/shilapi/xcertplay/transport/BlockingDuplexByteStream;", "linkConfig", "Lcom/shilapi/xcertplay/transport/Iap2LinkConfig;", "initiateNegotiation", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "onArtwork", "Lkotlin/Function1;", "Lcom/shilapi/xcertplay/transport/Iap2ArtworkTransfer;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "<init>", "(Lcom/shilapi/xcertplay/transport/BlockingDuplexByteStream;Lcom/shilapi/xcertplay/transport/Iap2LinkConfig;ZLkotlin/jvm/functions/Function1;)V", "lock", "Ljava/lang/Object;", "commands", "Ljava/util/ArrayDeque;", "Lcom/shilapi/xcertplay/transport/Iap2LinkChannel$Command;", "commandBytes", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "controls", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "controlBytes", "fileTransfers", "Lcom/shilapi/xcertplay/transport/Iap2FileTransferReceiver;", "ready", "peerMaxControlPayloadBytes", "Ljava/lang/Integer;", "closing", "terminated", "terminalFailure", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "streamCloseStarted", "worker", "Ljava/lang/Thread;", "awaitReady", "timeoutMillis", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "()Ljava/lang/Integer;", "sendControl", "bytes", "sendControlAwaitCapacity", "sendControlAwaitCapacity$shared", "recvControl", "close", "runPump", "drainCommands", "engine", "Lcom/shilapi/xcertplay/transport/Iap2LinkEngine;", "flush", "drainEvents", "finish", "failure", "finishLocked", "terminalLocked", "throwTerminalFailureLocked", "isClosing", "closeUnderlyingOnce", "hasCommandCapacityLocked", "enqueueCommandLocked", "sessionId", "waitFor", "readyPredicate", "Lkotlin/Function0;", "combineFailures", "first", "second", "Command", "Companion", "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
public final class Iap2LinkChannel implements java.lang.AutoCloseable {
    private static final long CLOSE_JOIN_MILLIS = 1000;
    private static final int MAX_PENDING_COMMANDS = 256;
    private static final int MAX_PENDING_COMMAND_BYTES = 4194304;
    private static final int MAX_PENDING_CONTROLS = 256;
    private static final int MAX_PENDING_CONTROL_BYTES = 4194304;
    private static final long MAX_WAIT_MILLIS = 9223372036854L;
    private static final long MINIMUM_RECEIVE_POLL_MILLIS = 1;
    private static final long NANOS_PER_MILLISECOND = 1000000;
    private static final int RECEIVE_CHUNK_BYTES = 8192;
    private static final long RECEIVE_POLL_MILLIS = 100;
    private boolean closing;
    private int commandBytes;
    private final java.util.ArrayDeque<com.shilapi.xcertplay.transport.Iap2LinkChannel.Command> commands;
    private int controlBytes;
    private final java.util.ArrayDeque<byte[]> controls;
    private final com.shilapi.xcertplay.transport.Iap2FileTransferReceiver fileTransfers;
    private final boolean initiateNegotiation;
    private final com.shilapi.xcertplay.transport.Iap2LinkConfig linkConfig;
    private final java.lang.Object lock;
    private final kotlin.jvm.functions.Function1<com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> onArtwork;
    private java.lang.Integer peerMaxControlPayloadBytes;
    private boolean ready;
    private boolean streamCloseStarted;
    private java.lang.Throwable terminalFailure;
    private boolean terminated;
    private final com.shilapi.xcertplay.transport.BlockingDuplexByteStream underlying;
    private final java.lang.Thread worker;

    public static final com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion INSTANCE = new com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion(null);
    private static final com.shilapi.xcertplay.transport.Iap2LinkConfig WIRED_LINK_CONFIG = new com.shilapi.xcertplay.transport.Iap2LinkConfig(4, 0, 0, true, 2, 0, 0, 0, 0, 486, null);
    private static final com.shilapi.xcertplay.transport.Iap2LinkConfig WIRELESS_LINK_CONFIG = new com.shilapi.xcertplay.transport.Iap2LinkConfig(4, 0, 0, false, 2, 0, 0, 0, 0, 494, null);

    public /* synthetic */ Iap2LinkChannel(com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, com.shilapi.xcertplay.transport.Iap2LinkConfig iap2LinkConfig, boolean z, kotlin.jvm.functions.Function1 function1, kotlin.jvm.internal.DefaultConstructorMarker defaultConstructorMarker) {
        this(blockingDuplexByteStream, iap2LinkConfig, z, function1);
    }

    private Iap2LinkChannel(com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, com.shilapi.xcertplay.transport.Iap2LinkConfig iap2LinkConfig, boolean z, kotlin.jvm.functions.Function1<? super com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> function1) {
        this.underlying = blockingDuplexByteStream;
        this.linkConfig = iap2LinkConfig;
        this.initiateNegotiation = z;
        this.onArtwork = function1;
        this.lock = new java.lang.Object();
        this.commands = new java.util.ArrayDeque<>();
        this.controls = new java.util.ArrayDeque<>();
        this.fileTransfers = new com.shilapi.xcertplay.transport.Iap2FileTransferReceiver(0, 1, null);
        java.lang.Thread thread = new java.lang.Thread(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.transport.Iap2LinkChannel$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                this.f$0.fpOpRunPump();
            }
        }, "xcertplay-iap2-link");
        thread.setDaemon(true);
        this.worker = thread;
    }

    @kotlin.Metadata(d1 = {"\u0000&\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u0012\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\b\u0082\b\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0005¢\u0006\u0004\b\u0006\u0010\u0007J\t\u0010\f\u001a\u00020\u0003HÆ\u0003J\t\u0010\r\u001a\u00020\u0005HÆ\u0003J\u001d\u0010\u000e\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0005HÆ\u0001J\u0013\u0010\u000f\u001a\u00020\u00102\b\u0010\u0011\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0012\u001a\u00020\u0003HÖ\u0001J\t\u0010\u0013\u001a\u00020\u0014HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\b\u0010\tR\u0011\u0010\u0004\u001a\u00020\u0005¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000b¨\u0006\u0015"}, d2 = {"Lcom/shilapi/xcertplay/transport/Iap2LinkChannel$Command;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "sessionId", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "payload", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "<init>", "(I[B)V", "getSessionId", "()I", "getPayload", "()[B", "component1", "component2", "copy", "equals", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "other", "hashCode", "toString", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
    private static final /* data */ class Command {
        private final byte[] payload;
        private final int sessionId;

        public static /* synthetic */ com.shilapi.xcertplay.transport.Iap2LinkChannel.Command copy$default(com.shilapi.xcertplay.transport.Iap2LinkChannel.Command command, int i, byte[] bArr, int i2, java.lang.Object obj) {
            if ((i2 & 1) != 0) {
                i = command.sessionId;
            }
            if ((i2 & 2) != 0) {
                bArr = command.payload;
            }
            return command.copy(i, bArr);
        }

        public final int getSessionId() {
            return this.sessionId;
        }

        public final byte[] getPayload() {
            return this.payload;
        }

        public final com.shilapi.xcertplay.transport.Iap2LinkChannel.Command copy(int sessionId, byte[] payload) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(payload, "payload");
            return new com.shilapi.xcertplay.transport.Iap2LinkChannel.Command(sessionId, payload);
        }

        public boolean equals(java.lang.Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof com.shilapi.xcertplay.transport.Iap2LinkChannel.Command)) {
                return false;
            }
            com.shilapi.xcertplay.transport.Iap2LinkChannel.Command command = (com.shilapi.xcertplay.transport.Iap2LinkChannel.Command) other;
            return this.sessionId == command.sessionId && kotlin.jvm.internal.Intrinsics.areEqual(this.payload, command.payload);
        }

        public int hashCode() {
            return (java.lang.Integer.hashCode(this.sessionId) * 31) + java.util.Arrays.hashCode(this.payload);
        }

        public java.lang.String toString() {
            return "Command(sessionId=" + this.sessionId + ", payload=" + java.util.Arrays.toString(this.payload) + ")";
        }

        public Command(int i, byte[] bArr) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(bArr, "payload");
            this.sessionId = i;
            this.payload = bArr;
        }

        public final byte[] getPayload() {
            return this.payload;
        }

        public final int getSessionId() {
            return this.sessionId;
        }
    }

    public final boolean awaitReady(long timeoutMillis) {
        boolean z;
        if (timeoutMillis < 0) {
            throw new java.lang.IllegalArgumentException("timeoutMillis must not be negative".toString());
        }
        synchronized (this.lock) {
            waitFor(timeoutMillis, new kotlin.jvm.functions.Function0() { // from class: com.shilapi.xcertplay.transport.Iap2LinkChannel$$ExternalSyntheticLambda2
                public final java.lang.Object invoke() {
                    return java.lang.Boolean.valueOf(com.shilapi.xcertplay.transport.Iap2LinkChannel.awaitReady$lambda$3$lambda$2(this.f$0));
                }
            });
            fpOpThrowTerminalFailureLocked();
            z = this.ready && !this.terminated;
        }
        return z;
    }

    public static final boolean awaitReady$lambda$3$lambda$2(com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel) {
        return (iap2LinkChannel.ready && !iap2LinkChannel.terminated) || iap2LinkChannel.terminated;
    }

    public final java.lang.Integer fpOpPeerMaxControlPayloadBytes() {
        java.lang.Integer num;
        synchronized (this.lock) {
            num = this.peerMaxControlPayloadBytes;
        }
        return num;
    }

    public final boolean sendControl(byte[] bytes) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(bytes, "bytes");
        if (bytes.length > 65525) {
            throw new java.lang.IllegalArgumentException("iAP2 control payload exceeds 65525 bytes".toString());
        }
        byte[] bArrCopyOf = java.util.Arrays.copyOf(bytes, bytes.length);
        kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(bArrCopyOf, "copyOf(...)");
        synchronized (this.lock) {
            if (!this.terminated && !this.closing) {
                return fpOpEnqueueCommandLocked(10, bArrCopyOf);
            }
            return false;
        }
    }

    public final boolean sendControlAwaitCapacity$shared(byte[] bytes, long timeoutMillis) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(bytes, "bytes");
        if (bytes.length > 65525) {
            throw new java.lang.IllegalArgumentException("iAP2 control payload exceeds 65525 bytes".toString());
        }
        if (timeoutMillis < 0) {
            throw new java.lang.IllegalArgumentException("timeoutMillis must not be negative".toString());
        }
        final byte[] bArrCopyOf = java.util.Arrays.copyOf(bytes, bytes.length);
        kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(bArrCopyOf, "copyOf(...)");
        synchronized (this.lock) {
            waitFor(timeoutMillis, new kotlin.jvm.functions.Function0() { // from class: com.shilapi.xcertplay.transport.Iap2LinkChannel$$ExternalSyntheticLambda3
                public final java.lang.Object invoke() {
                    return java.lang.Boolean.valueOf(com.shilapi.xcertplay.transport.Iap2LinkChannel.sendControlAwaitCapacity$lambda$10$lambda$9(this.f$0, bArrCopyOf));
                }
            });
            fpOpThrowTerminalFailureLocked();
            if (!this.terminated && !this.closing) {
                return fpOpEnqueueCommandLocked(10, bArrCopyOf);
            }
            return false;
        }
    }

    public static final boolean sendControlAwaitCapacity$lambda$10$lambda$9(com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel, byte[] bArr) {
        return iap2LinkChannel.terminated || iap2LinkChannel.closing || iap2LinkChannel.fpHoldsCommandCapacityLocked(bArr.length);
    }

    public final byte[] fpOpRecvControl(long j) {
        if (j < 0) {
            throw new java.lang.IllegalArgumentException("timeoutMillis must not be negative".toString());
        }
        synchronized (this.lock) {
            waitFor(j, new kotlin.jvm.functions.Function0() { // from class: com.shilapi.xcertplay.transport.Iap2LinkChannel$$ExternalSyntheticLambda0
                public final java.lang.Object invoke() {
                    return java.lang.Boolean.valueOf(com.shilapi.xcertplay.transport.Iap2LinkChannel.recvControl$lambda$13$lambda$12(this.f$0));
                }
            });
            fpOpThrowTerminalFailureLocked();
            if (this.controls.isEmpty()) {
                return null;
            }
            byte[] bArrRemoveFirst = this.controls.removeFirst();
            this.controlBytes -= bArrRemoveFirst.length;
            return bArrRemoveFirst;
        }
    }

    public static final boolean recvControl$lambda$13$lambda$12(com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel) {
        return !iap2LinkChannel.controls.isEmpty() || iap2LinkChannel.terminated;
    }

    @Override // java.lang.AutoCloseable
    public void close() throws java.lang.Throwable {
        java.lang.Throwable thFpOpCombineFailures;
        synchronized (this.lock) {
            if (!this.closing) {
                this.closing = true;
                fpOpTerminalLocked(null);
            }
            kotlin.Unit unit = kotlin.Unit.INSTANCE;
        }
        java.lang.Throwable thFpShutUnderlyingOnce = fpShutUnderlyingOnce();
        if (thFpShutUnderlyingOnce != null) {
            synchronized (this.lock) {
                this.terminalFailure = fpOpCombineFailures(this.terminalFailure, thFpShutUnderlyingOnce);
                this.lock.notifyAll();
                kotlin.Unit unit2 = kotlin.Unit.INSTANCE;
            }
        }
        try {
            this.worker.join(1000L);
        } catch (java.lang.InterruptedException e) {
            java.lang.Thread.currentThread().interrupt();
            thFpShutUnderlyingOnce = fpOpCombineFailures(thFpShutUnderlyingOnce, e);
        }
        if (this.worker.isAlive()) {
            thFpShutUnderlyingOnce = fpOpCombineFailures(thFpShutUnderlyingOnce, new java.io.IOException("iAP2 link worker did not stop after close"));
        }
        synchronized (this.lock) {
            thFpOpCombineFailures = fpOpCombineFailures(thFpShutUnderlyingOnce, this.terminalFailure);
            kotlin.Unit unit3 = kotlin.Unit.INSTANCE;
        }
        if (thFpOpCombineFailures != null) {
            throw thFpOpCombineFailures;
        }
    }

    public final void fpOpRunPump() {
        com.shilapi.xcertplay.transport.Iap2LinkEngine iap2LinkEngine = new com.shilapi.xcertplay.transport.Iap2LinkEngine(this.linkConfig);
        try {
            iap2LinkEngine.start(this.initiateNegotiation, INSTANCE.nowMillis());
            while (!isClosing()) {
                fpOpDrainCommands(iap2LinkEngine);
                com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion companion = INSTANCE;
                iap2LinkEngine.fpAdvanceClk(companion.nowMillis());
                flush(iap2LinkEngine);
                if (fpOpDrainEvents(iap2LinkEngine) && !isClosing()) {
                    java.lang.Long lFpUpcomingDeadlineMs = iap2LinkEngine.fpUpcomingDeadlineMs();
                    byte[] bArrRecv = this.underlying.recv(8192, kotlin.ranges.RangesKt.coerceAtLeast(java.lang.Math.min(100L, lFpUpcomingDeadlineMs != null ? kotlin.ranges.RangesKt.coerceAtLeast(lFpUpcomingDeadlineMs.longValue() - companion.nowMillis(), 0L) : 100L), MINIMUM_RECEIVE_POLL_MILLIS));
                    if (isClosing()) {
                        return;
                    }
                    if (bArrRecv != null) {
                        if (bArrRecv.length == 0) {
                            iap2LinkEngine.fpOpFeedEof();
                        } else {
                            iap2LinkEngine.feed(bArrRecv, companion.nowMillis());
                        }
                    }
                }
                return;
            }
            finish(null);
        } catch (java.lang.Throwable th) {
            if (th instanceof java.lang.Error) {
                finish(th);
                throw th;
            }
            if (isClosing()) {
                finish(null);
            } else {
                finish(th);
            }
        }
    }

    private final void fpOpDrainCommands(com.shilapi.xcertplay.transport.Iap2LinkEngine iap2LinkEngine) {
        com.shilapi.xcertplay.transport.Iap2LinkChannel.Command command;
        while (iap2LinkEngine.getWritable()) {
            synchronized (this.lock) {
                if (this.commands.isEmpty()) {
                    command = null;
                } else {
                    com.shilapi.xcertplay.transport.Iap2LinkChannel.Command commandRemoveFirst = this.commands.removeFirst();
                    this.commandBytes -= commandRemoveFirst.getPayload().length;
                    this.lock.notifyAll();
                    command = commandRemoveFirst;
                }
            }
            if (command == null) {
                return;
            }
            iap2LinkEngine.fpTransmitSess(command.getSessionId(), command.getPayload(), INSTANCE.nowMillis());
            if (isClosing()) {
                return;
            }
        }
    }

    private final void flush(com.shilapi.xcertplay.transport.Iap2LinkEngine engine) {
        byte[] bArrFpTakeOut = engine.fpTakeOut();
        if (bArrFpTakeOut.length == 0) {
            return;
        }
        this.underlying.send(bArrFpTakeOut);
    }

    private final boolean fpOpDrainEvents(com.shilapi.xcertplay.transport.Iap2LinkEngine iap2LinkEngine) throws kotlin.NoWhenBranchMatchedException {
        while (true) {
            com.shilapi.xcertplay.transport.Iap2LinkEngine.Event eventFpSampleEvt = iap2LinkEngine.fpSampleEvt();
            boolean z = true;
            if (eventFpSampleEvt == null) {
                return true;
            }
            if (eventFpSampleEvt instanceof com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Writable) {
                synchronized (this.lock) {
                    if (((com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Writable) eventFpSampleEvt).getValue()) {
                        this.peerMaxControlPayloadBytes = java.lang.Integer.valueOf(iap2LinkEngine.getPeerSynchronization().fpFetchMaxLength() - 10);
                    }
                    if (!((com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Writable) eventFpSampleEvt).getValue() || this.terminated) {
                        z = false;
                    }
                    this.ready = z;
                    this.lock.notifyAll();
                    kotlin.Unit unit = kotlin.Unit.INSTANCE;
                }
            } else if (eventFpSampleEvt instanceof com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Control) {
                synchronized (this.lock) {
                    if (this.controls.size() < 256 && ((com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Control) eventFpSampleEvt).getBytes().length <= 4194304 - this.controlBytes) {
                        this.controls.add(((com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Control) eventFpSampleEvt).getBytes());
                        this.controlBytes += ((com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Control) eventFpSampleEvt).getBytes().length;
                        this.lock.notifyAll();
                        z = false;
                    }
                }
                if (z) {
                    finish(new java.io.IOException("iAP2 received-control queue limit exceeded"));
                    return false;
                }
            } else if (eventFpSampleEvt instanceof com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Session) {
                com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Session session = (com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Session) eventFpSampleEvt;
                if (session.getSessionId() == 12) {
                    com.shilapi.xcertplay.transport.Iap2FileTransferReceiver.Outcome outcomeAccept = this.fileTransfers.accept(session.getBytes());
                    java.util.Iterator<T> it = outcomeAccept.fpFetchReplies().iterator();
                    while (it.hasNext()) {
                        iap2LinkEngine.fpTransmitSess(12, (byte[]) it.next(), INSTANCE.nowMillis());
                    }
                    com.shilapi.xcertplay.transport.Iap2ArtworkTransfer completed = outcomeAccept.getCompleted();
                    if (completed != null) {
                        try {
                            this.onArtwork.invoke(completed);
                        } catch (java.lang.Exception unused) {
                        }
                    }
                }
            } else {
                if (!(eventFpSampleEvt instanceof com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Dead)) {
                    throw new kotlin.NoWhenBranchMatchedException();
                }
                java.lang.String reason = ((com.shilapi.xcertplay.transport.Iap2LinkEngine.Event.Dead) eventFpSampleEvt).getReason();
                if (reason == null) {
                    reason = "iAP2 link ended";
                }
                finish(new java.io.IOException(reason));
                return false;
            }
        }
    }

    private final void finish(java.lang.Throwable failure) {
        synchronized (this.lock) {
            fpOpFinishLocked(failure);
            kotlin.Unit unit = kotlin.Unit.INSTANCE;
        }
        java.lang.Throwable thFpShutUnderlyingOnce = fpShutUnderlyingOnce();
        if (thFpShutUnderlyingOnce != null) {
            synchronized (this.lock) {
                this.terminalFailure = fpOpCombineFailures(this.terminalFailure, thFpShutUnderlyingOnce);
                this.lock.notifyAll();
                kotlin.Unit unit2 = kotlin.Unit.INSTANCE;
            }
        }
    }

    private final void fpOpFinishLocked(java.lang.Throwable th) {
        if (!this.terminated) {
            fpOpTerminalLocked(th);
        } else if (th != null) {
            this.terminalFailure = fpOpCombineFailures(this.terminalFailure, th);
            this.lock.notifyAll();
        }
    }

    private final void fpOpTerminalLocked(java.lang.Throwable th) {
        this.terminated = true;
        this.ready = false;
        this.commands.clear();
        this.commandBytes = 0;
        this.controls.clear();
        this.controlBytes = 0;
        this.fileTransfers.clear();
        this.terminalFailure = fpOpCombineFailures(this.terminalFailure, th);
        this.lock.notifyAll();
    }

    private final void fpOpThrowTerminalFailureLocked() throws java.lang.Throwable {
        java.lang.Throwable th = this.terminalFailure;
        if (th != null) {
            throw th;
        }
    }

    private final boolean isClosing() {
        boolean z;
        synchronized (this.lock) {
            z = this.closing || this.terminated;
        }
        return z;
    }

    private final java.lang.Throwable fpShutUnderlyingOnce() {
        synchronized (this.lock) {
            if (this.streamCloseStarted) {
                return null;
            }
            this.streamCloseStarted = true;
            kotlin.Unit unit = kotlin.Unit.INSTANCE;
            try {
                this.underlying.close();
                return null;
            } catch (java.lang.Throwable th) {
                return th;
            }
        }
    }

    private final boolean fpHoldsCommandCapacityLocked(int i) {
        return this.commands.size() < 256 && i <= 4194304 - this.commandBytes;
    }

    private final boolean fpOpEnqueueCommandLocked(int i, byte[] bArr) {
        if (!fpHoldsCommandCapacityLocked(bArr.length)) {
            return false;
        }
        this.commands.add(new com.shilapi.xcertplay.transport.Iap2LinkChannel.Command(i, bArr));
        this.commandBytes += bArr.length;
        this.lock.notifyAll();
        return true;
    }

    private final boolean waitFor(long timeoutMillis, kotlin.jvm.functions.Function0<java.lang.Boolean> readyPredicate) {
        if (((java.lang.Boolean) readyPredicate.invoke()).booleanValue()) {
            return true;
        }
        if (timeoutMillis == 0) {
            return false;
        }
        long jCoerceAtMost = kotlin.ranges.RangesKt.coerceAtMost(timeoutMillis, MAX_WAIT_MILLIS) * 1000000;
        long jNanoTime = java.lang.System.nanoTime();
        while (!((java.lang.Boolean) readyPredicate.invoke()).booleanValue()) {
            long jNanoTime2 = java.lang.System.nanoTime() - jNanoTime;
            if (jNanoTime2 >= jCoerceAtMost) {
                return false;
            }
            long j = jCoerceAtMost - jNanoTime2;
            try {
                this.lock.wait(j / 1000000, (int) (j % 1000000));
            } catch (java.lang.InterruptedException unused) {
                java.lang.Thread.currentThread().interrupt();
                return false;
            }
        }
        return true;
    }

    private final java.lang.Throwable fpOpCombineFailures(java.lang.Throwable th, java.lang.Throwable th2) {
        if (th == null) {
            return th2;
        }
        if (th2 != null && th2 != th) {
            kotlin.ExceptionsKt.addSuppressed(th, th2);
        }
        return th;
    }

    @kotlin.Metadata(d1 = {"\u0000>\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0010\t\n\u0002\b\t\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0004\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J$\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0014\b\u0002\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0019\u0012\u0004\u0012\u00020\u001a0\u0018J$\u0010\u001b\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0014\b\u0002\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0019\u0012\u0004\u0012\u00020\u001a0\u0018J$\u0010\u001c\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u00162\u0014\b\u0002\u0010\u0017\u001a\u000e\u0012\u0004\u0012\u00020\u0019\u0012\u0004\u0012\u00020\u001a0\u0018J\b\u0010\u001d\u001a\u00020\u0007H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\b\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\u0007X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0011X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u001e"}, d2 = {"Lcom/shilapi/xcertplay/transport/Iap2LinkChannel$Companion;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "<init>", "()V", "RECEIVE_CHUNK_BYTES", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "RECEIVE_POLL_MILLIS", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "MINIMUM_RECEIVE_POLL_MILLIS", "CLOSE_JOIN_MILLIS", "NANOS_PER_MILLISECOND", "MAX_WAIT_MILLIS", "MAX_PENDING_COMMANDS", "MAX_PENDING_COMMAND_BYTES", "MAX_PENDING_CONTROLS", "MAX_PENDING_CONTROL_BYTES", "WIRED_LINK_CONFIG", "Lcom/shilapi/xcertplay/transport/Iap2LinkConfig;", "WIRELESS_LINK_CONFIG", "open", "Lcom/shilapi/xcertplay/transport/Iap2LinkChannel;", "underlying", "Lcom/shilapi/xcertplay/transport/BlockingDuplexByteStream;", "onArtwork", "Lkotlin/Function1;", "Lcom/shilapi/xcertplay/transport/Iap2ArtworkTransfer;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "openWireless", "openTunnel", "nowMillis", "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(kotlin.jvm.internal.DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public static /* synthetic */ com.shilapi.xcertplay.transport.Iap2LinkChannel open$default(com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion companion, com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1 function1, int i, java.lang.Object obj) {
            if ((i & 2) != 0) {
                function1 = new kotlin.jvm.functions.Function1() { // from class: com.shilapi.xcertplay.transport.Iap2LinkChannel$Companion$$ExternalSyntheticLambda2
                    public final java.lang.Object invoke(java.lang.Object obj2) {
                        return com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion.open$lambda$0((com.shilapi.xcertplay.transport.Iap2ArtworkTransfer) obj2);
                    }
                };
            }
            return companion.open(blockingDuplexByteStream, function1);
        }

        public static final kotlin.Unit open$lambda$0(com.shilapi.xcertplay.transport.Iap2ArtworkTransfer iap2ArtworkTransfer) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(iap2ArtworkTransfer, com.shilapi.xcertplay.AppLocale.ITALIAN);
            return kotlin.Unit.INSTANCE;
        }

        public final com.shilapi.xcertplay.transport.Iap2LinkChannel open(com.shilapi.xcertplay.transport.BlockingDuplexByteStream underlying, kotlin.jvm.functions.Function1<? super com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> onArtwork) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(underlying, "underlying");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(onArtwork, "onArtwork");
            com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel = new com.shilapi.xcertplay.transport.Iap2LinkChannel(underlying, com.shilapi.xcertplay.transport.Iap2LinkChannel.WIRED_LINK_CONFIG, true, onArtwork, null);
            iap2LinkChannel.worker.start();
            return iap2LinkChannel;
        }

        public static /* synthetic */ com.shilapi.xcertplay.transport.Iap2LinkChannel openWireless$default(com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion companion, com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1 function1, int i, java.lang.Object obj) {
            if ((i & 2) != 0) {
                function1 = new kotlin.jvm.functions.Function1() { // from class: com.shilapi.xcertplay.transport.Iap2LinkChannel$Companion$$ExternalSyntheticLambda0
                    public final java.lang.Object invoke(java.lang.Object obj2) {
                        return com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion.openWireless$lambda$2((com.shilapi.xcertplay.transport.Iap2ArtworkTransfer) obj2);
                    }
                };
            }
            return companion.fpEnterRadio(blockingDuplexByteStream, function1);
        }

        public static final kotlin.Unit openWireless$lambda$2(com.shilapi.xcertplay.transport.Iap2ArtworkTransfer iap2ArtworkTransfer) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(iap2ArtworkTransfer, com.shilapi.xcertplay.AppLocale.ITALIAN);
            return kotlin.Unit.INSTANCE;
        }

        public final com.shilapi.xcertplay.transport.Iap2LinkChannel fpEnterRadio(com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1<? super com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> function1) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(blockingDuplexByteStream, "underlying");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(function1, "onArtwork");
            com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel = new com.shilapi.xcertplay.transport.Iap2LinkChannel(blockingDuplexByteStream, com.shilapi.xcertplay.transport.Iap2LinkChannel.WIRELESS_LINK_CONFIG, false, function1, null);
            iap2LinkChannel.worker.start();
            return iap2LinkChannel;
        }

        public static /* synthetic */ com.shilapi.xcertplay.transport.Iap2LinkChannel openTunnel$default(com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion companion, com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1 function1, int i, java.lang.Object obj) {
            if ((i & 2) != 0) {
                function1 = new kotlin.jvm.functions.Function1() { // from class: com.shilapi.xcertplay.transport.Iap2LinkChannel$Companion$$ExternalSyntheticLambda1
                    public final java.lang.Object invoke(java.lang.Object obj2) {
                        return com.shilapi.xcertplay.transport.Iap2LinkChannel.Companion.openTunnel$lambda$4((com.shilapi.xcertplay.transport.Iap2ArtworkTransfer) obj2);
                    }
                };
            }
            return companion.fpEnterTunnel(blockingDuplexByteStream, function1);
        }

        public static final kotlin.Unit openTunnel$lambda$4(com.shilapi.xcertplay.transport.Iap2ArtworkTransfer iap2ArtworkTransfer) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(iap2ArtworkTransfer, com.shilapi.xcertplay.AppLocale.ITALIAN);
            return kotlin.Unit.INSTANCE;
        }

        public final com.shilapi.xcertplay.transport.Iap2LinkChannel fpEnterTunnel(com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1<? super com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> function1) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(blockingDuplexByteStream, "underlying");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(function1, "onArtwork");
            com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel = new com.shilapi.xcertplay.transport.Iap2LinkChannel(blockingDuplexByteStream, com.shilapi.xcertplay.transport.Iap2LinkChannel.WIRED_LINK_CONFIG, true, function1, null);
            iap2LinkChannel.worker.start();
            return iap2LinkChannel;
        }

        public final long nowMillis() {
            return java.lang.System.nanoTime() / 1000000;
        }
    }
}
