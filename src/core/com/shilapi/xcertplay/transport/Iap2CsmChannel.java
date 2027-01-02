package com.shilapi.xcertplay.transport;

@kotlin.Metadata(d1 = {"\u0000d\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u0003\n\u0002\b\u0004\n\u0002\u0010\t\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0007\n\u0002\u0010\u0001\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0007\u0018\u0000 /2\u00060\u0001j\u0002`\u0002:\u0001/B\u0011\b\u0002\u0012\u0006\u0010\u0003\u001a\u00020\u0004¢\u0006\u0004\b\u0005\u0010\u0006J\u000e\u0010\u0018\u001a\u00020\u00132\u0006\u0010\u0019\u001a\u00020\u001aJ\u0018\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u000f2\b\b\u0002\u0010\u0019\u001a\u00020\u001aJ\u0010\u0010\u001e\u001a\u0004\u0018\u00010\u000f2\u0006\u0010\u0019\u001a\u00020\u001aJ\b\u0010\u001f\u001a\u00020\u001cH\u0016J\u0010\u0010 \u001a\u00020\u001c2\u0006\u0010\u001d\u001a\u00020\u000fH\u0002J\n\u0010!\u001a\u0004\u0018\u00010\u000fH\u0002J\b\u0010\"\u001a\u00020\u001cH\u0002J\u0010\u0010#\u001a\u00020$2\u0006\u0010%\u001a\u00020\u0015H\u0002J\u0014\u0010&\u001a\u00020$2\n\u0010'\u001a\u00060(j\u0002`)H\u0002J\u0010\u0010*\u001a\u00020\u00152\u0006\u0010%\u001a\u00020\u0015H\u0002J\u0010\u0010+\u001a\u00020\u001a2\u0006\u0010\u0019\u001a\u00020\u001aH\u0002J\u0010\u0010,\u001a\u00020\u001a2\u0006\u0010-\u001a\u00020\u001aH\u0002J\u0010\u0010.\u001a\u00020\u001c2\u0006\u0010\u0019\u001a\u00020\u001aH\u0002R\u000e\u0010\u0003\u001a\u00020\u0004X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\u0011X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u0012\u001a\u00020\u0013X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0014\u001a\u0004\u0018\u00010\u0015X\u0082\u000e¢\u0006\u0002\n\u0000R\u0011\u0010\u0016\u001a\u00020\u00138F¢\u0006\u0006\u001a\u0004\b\u0016\u0010\u0017¨\u00060"}, d2 = {"Lcom/shilapi/xcertplay/transport/Iap2CsmChannel;", "Ljava/lang/AutoCloseable;", "Lkotlin/AutoCloseable;", "link", "Lcom/shilapi/xcertplay/transport/Iap2LinkChannel;", "<init>", "(Lcom/shilapi/xcertplay/transport/Iap2LinkChannel;)V", "stateLock", "Ljava/lang/Object;", "sendLock", "receiveLock", "framer", "Lcom/shilapi/xcertplay/iap2/wire/Iap2CsmFramer;", "receivedFrames", "Ljava/util/ArrayDeque;", "Lcom/shilapi/xcertplay/iap2/wire/Iap2Frame;", "receivedBytes", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "closed", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "terminalFailure", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "isClosed", "()Z", "awaitReady", "timeoutMillis", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "send", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "frame", "recv", "close", "enqueue", "takeReceived", "checkOpen", "failClosed", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "failure", "fatal", com.shilapi.xcertplay.MapEmbedService.KEY_ERROR, "Ljava/lang/Error;", "Lkotlin/Error;", "terminalize", "deadlineAfter", "remainingMillis", "deadlineNanos", "requireTimeout", "Companion", "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
public final class Iap2CsmChannel implements java.lang.AutoCloseable {

    public static final com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion INSTANCE = new com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion(null);
    private static final long DEFAULT_SEND_TIMEOUT_MILLIS = 5000;
    private static final int MAX_PENDING_FRAMES = 256;
    private static final int MAX_PENDING_FRAME_BYTES = 4194304;
    private static final long MAX_TIMEOUT_MILLIS = 300000;
    private static final long NANOS_PER_MILLISECOND = 1000000;
    private boolean closed;
    private final com.shilapi.xcertplay.iap2.wire.Iap2CsmFramer framer;
    private final com.shilapi.xcertplay.transport.Iap2LinkChannel link;
    private final java.lang.Object receiveLock;
    private int receivedBytes;
    private final java.util.ArrayDeque<com.shilapi.xcertplay.iap2.wire.Iap2Frame> receivedFrames;
    private final java.lang.Object sendLock;
    private final java.lang.Object stateLock;
    private java.lang.Throwable terminalFailure;

    public /* synthetic */ Iap2CsmChannel(com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel, kotlin.jvm.internal.DefaultConstructorMarker defaultConstructorMarker) {
        this(iap2LinkChannel);
    }

    private Iap2CsmChannel(com.shilapi.xcertplay.transport.Iap2LinkChannel iap2LinkChannel) {
        this.link = iap2LinkChannel;
        this.stateLock = new java.lang.Object();
        this.sendLock = new java.lang.Object();
        this.receiveLock = new java.lang.Object();
        this.framer = new com.shilapi.xcertplay.iap2.wire.Iap2CsmFramer();
        this.receivedFrames = new java.util.ArrayDeque<>();
    }

    public final boolean isClosed() {
        boolean z;
        synchronized (this.stateLock) {
            z = this.closed || this.terminalFailure != null;
        }
        return z;
    }

    public final boolean awaitReady(long timeoutMillis) throws java.lang.Throwable {
        fpRequireDeadline(timeoutMillis);
        try {
            checkOpen();
            try {
                boolean zAwaitReady = this.link.awaitReady(timeoutMillis);
                if (zAwaitReady && this.link.fpOpPeerMaxControlPayloadBytes() == null) {
                    throw new java.io.IOException("iAP2 link became writable without a peer control payload limit");
                }
                return zAwaitReady;
            } catch (java.lang.Throwable th) {
                if (th instanceof java.lang.Error) {
                    fpOpFatal((java.lang.Error) th);
                    throw new kotlin.KotlinNothingValueException();
                }
                fpOpFailClosed(th);
                throw new kotlin.KotlinNothingValueException();
            }
        } catch (java.lang.Error e) {
            fpOpFatal(e);
            throw new kotlin.KotlinNothingValueException();
        }
    }

    public static /* synthetic */ void send$default(com.shilapi.xcertplay.transport.Iap2CsmChannel iap2CsmChannel, com.shilapi.xcertplay.iap2.wire.Iap2Frame iap2Frame, long j, int i, java.lang.Object obj) {
        if ((i & 2) != 0) {
            j = 5000;
        }
        iap2CsmChannel.send(iap2Frame, j);
    }

    public final void send(com.shilapi.xcertplay.iap2.wire.Iap2Frame frame, long timeoutMillis) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(frame, "frame");
        fpRequireDeadline(timeoutMillis);
        synchronized (this.sendLock) {
            try {
                try {
                    checkOpen();
                    java.lang.Integer numFpOpPeerMaxControlPayloadBytes = this.link.fpOpPeerMaxControlPayloadBytes();
                    if (numFpOpPeerMaxControlPayloadBytes == null) {
                        throw new java.lang.IllegalStateException("CSM send requires a successful iAP2 awaitReady");
                    }
                    java.util.List<byte[]> listFpOpSplitForLink = com.shilapi.xcertplay.iap2.wire.Iap2CsmFramer.INSTANCE.fpOpSplitForLink(frame, numFpOpPeerMaxControlPayloadBytes.intValue());
                    long jFpOpDeadlineAfter = fpOpDeadlineAfter(timeoutMillis);
                    java.util.Iterator<byte[]> it = listFpOpSplitForLink.iterator();
                    while (it.hasNext()) {
                        try {
                            if (!this.link.sendControlAwaitCapacity$shared(it.next(), fpRemainingMs(jFpOpDeadlineAfter))) {
                                fpOpFailClosed(new java.io.IOException("iAP2 could not queue the complete CSM frame before its timeout"));
                                throw new kotlin.KotlinNothingValueException();
                            }
                        } catch (java.lang.Throwable th) {
                            if (th instanceof java.lang.Error) {
                                fpOpFatal((java.lang.Error) th);
                                throw new kotlin.KotlinNothingValueException();
                            }
                            fpOpFailClosed(th);
                            throw new kotlin.KotlinNothingValueException();
                        }
                    }
                    kotlin.Unit unit = kotlin.Unit.INSTANCE;
                } catch (java.lang.Error e) {
                    fpOpFatal(e);
                    throw new kotlin.KotlinNothingValueException();
                }
            } catch (java.lang.Throwable th2) {
                throw th2;
            }
        }
    }

    public final com.shilapi.xcertplay.iap2.wire.Iap2Frame recv(long timeoutMillis) {
        fpRequireDeadline(timeoutMillis);
        synchronized (this.receiveLock) {
            com.shilapi.xcertplay.iap2.wire.Iap2Frame iap2FrameFpOpTakeReceived = fpOpTakeReceived();
            if (iap2FrameFpOpTakeReceived != null) {
                return iap2FrameFpOpTakeReceived;
            }
            long jFpOpDeadlineAfter = fpOpDeadlineAfter(timeoutMillis);
            do {
                try {
                    checkOpen();
                    try {
                        byte[] bArrFpOpRecvControl = this.link.fpOpRecvControl(fpRemainingMs(jFpOpDeadlineAfter));
                        if (bArrFpOpRecvControl == null) {
                            return null;
                        }
                        try {
                            java.util.Iterator<com.shilapi.xcertplay.iap2.wire.Iap2Frame> it = this.framer.offer(bArrFpOpRecvControl).iterator();
                            while (it.hasNext()) {
                                enqueue(it.next());
                            }
                            com.shilapi.xcertplay.iap2.wire.Iap2Frame iap2FrameFpOpTakeReceived2 = fpOpTakeReceived();
                            if (iap2FrameFpOpTakeReceived2 != null) {
                                return iap2FrameFpOpTakeReceived2;
                            }
                        } catch (java.lang.Throwable th) {
                            if (th instanceof java.lang.Error) {
                                fpOpFatal(th);
                                throw new kotlin.KotlinNothingValueException();
                            }
                            fpOpFailClosed(new java.io.IOException("Invalid CSM control payload", th));
                            throw new kotlin.KotlinNothingValueException();
                        }
                    } catch (java.lang.Throwable th2) {
                        if (th2 instanceof java.lang.Error) {
                            fpOpFatal((java.lang.Error) th2);
                            throw new kotlin.KotlinNothingValueException();
                        }
                        fpOpFailClosed(th2);
                        throw new kotlin.KotlinNothingValueException();
                    }
                } catch (java.lang.Error e) {
                    fpOpFatal(e);
                    throw new kotlin.KotlinNothingValueException();
                }
            } while (fpRemainingMs(jFpOpDeadlineAfter) != 0);
            return null;
        }
    }

    @Override // java.lang.AutoCloseable
    public void close() throws java.lang.Throwable {
        boolean z;
        synchronized (this.stateLock) {
            if (this.closed) {
                z = false;
            } else {
                z = true;
                this.closed = true;
            }
        }
        if (z) {
            try {
                this.link.close();
            } catch (java.lang.Throwable th) {
                if (th instanceof java.lang.Error) {
                    fpOpTerminalize(th);
                    throw th;
                }
                throw fpOpTerminalize(th);
            }
        }
    }

    private final void enqueue(com.shilapi.xcertplay.iap2.wire.Iap2Frame frame) throws java.lang.Throwable {
        int length = frame.fpEncodedSlice().length;
        if (this.receivedFrames.size() >= 256 || length > 4194304 - this.receivedBytes) {
            fpOpFailClosed(new java.io.IOException("CSM received-frame queue limit exceeded"));
            throw new kotlin.KotlinNothingValueException();
        }
        this.receivedFrames.add(frame);
        this.receivedBytes += length;
    }

    private final com.shilapi.xcertplay.iap2.wire.Iap2Frame fpOpTakeReceived() {
        com.shilapi.xcertplay.iap2.wire.Iap2Frame iap2FramePollFirst = this.receivedFrames.pollFirst();
        if (iap2FramePollFirst == null) {
            return null;
        }
        this.receivedBytes -= iap2FramePollFirst.fpEncodedSlice().length;
        return iap2FramePollFirst;
    }

    private final void checkOpen() {
        synchronized (this.stateLock) {
            java.lang.Throwable th = this.terminalFailure;
            if (th != null) {
                throw th;
            }
            if (this.closed) {
                throw new java.io.IOException("CSM channel is closed");
            }
            kotlin.Unit unit = kotlin.Unit.INSTANCE;
        }
    }

    private final java.lang.Void fpOpFailClosed(java.lang.Throwable th) throws java.lang.Throwable {
        java.lang.Throwable thFpOpTerminalize = fpOpTerminalize(th);
        try {
            close();
            throw thFpOpTerminalize;
        } catch (java.lang.Throwable th2) {
            if (th2 instanceof java.lang.Error) {
                throw th2;
            }
            if (th2 != thFpOpTerminalize) {
                kotlin.ExceptionsKt.addSuppressed(thFpOpTerminalize, th2);
                throw thFpOpTerminalize;
            }
            throw thFpOpTerminalize;
        }
    }

    private final java.lang.Void fpOpFatal(java.lang.Error error) {
        fpOpTerminalize(error);
        try {
            close();
            throw error;
        } catch (java.lang.Throwable unused) {
            throw error;
        }
    }

    private final java.lang.Throwable fpOpTerminalize(java.lang.Throwable th) {
        synchronized (this.stateLock) {
            java.lang.Throwable th2 = this.terminalFailure;
            if (th2 == null) {
                this.terminalFailure = th;
                return th;
            }
            if (th2 != th) {
                kotlin.ExceptionsKt.addSuppressed(th2, th);
            }
            return th2;
        }
    }

    private final long fpOpDeadlineAfter(long j) {
        return java.lang.System.nanoTime() + (j * 1000000);
    }

    private final long fpRemainingMs(long j) {
        long jNanoTime = j - java.lang.System.nanoTime();
        if (jNanoTime <= 0) {
            return 0L;
        }
        return java.lang.Math.min(300000L, (jNanoTime + 999999) / 1000000);
    }

    private final void fpRequireDeadline(long j) {
        if (0 > j || j >= 300001) {
            throw new java.lang.IllegalArgumentException("timeoutMillis must be in 0..300000".toString());
        }
    }

    @kotlin.Metadata(d1 = {"\u00008\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0086\u0003\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J$\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0014\b\u0002\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00120\u0010J$\u0010\u0013\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0014\b\u0002\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00120\u0010J$\u0010\u0014\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0014\b\u0002\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0011\u0012\u0004\u0012\u00020\u00120\u0010R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0015"}, d2 = {"Lcom/shilapi/xcertplay/transport/Iap2CsmChannel$Companion;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "<init>", "()V", "MAX_PENDING_FRAMES", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "MAX_PENDING_FRAME_BYTES", "NANOS_PER_MILLISECOND", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "MAX_TIMEOUT_MILLIS", "DEFAULT_SEND_TIMEOUT_MILLIS", "open", "Lcom/shilapi/xcertplay/transport/Iap2CsmChannel;", "underlying", "Lcom/shilapi/xcertplay/transport/BlockingDuplexByteStream;", "onArtwork", "Lkotlin/Function1;", "Lcom/shilapi/xcertplay/transport/Iap2ArtworkTransfer;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "openWireless", "openTunnel", "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
    public static final class Companion {
        public /* synthetic */ Companion(kotlin.jvm.internal.DefaultConstructorMarker defaultConstructorMarker) {
            this();
        }

        private Companion() {
        }

        public static /* synthetic */ com.shilapi.xcertplay.transport.Iap2CsmChannel open$default(com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion companion, com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1 function1, int i, java.lang.Object obj) {
            if ((i & 2) != 0) {
                function1 = new kotlin.jvm.functions.Function1() { // from class: com.shilapi.xcertplay.transport.Iap2CsmChannel$Companion$$ExternalSyntheticLambda0
                    public final java.lang.Object invoke(java.lang.Object obj2) {
                        return com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion.open$lambda$0((com.shilapi.xcertplay.transport.Iap2ArtworkTransfer) obj2);
                    }
                };
            }
            return companion.open(blockingDuplexByteStream, function1);
        }

        public static final kotlin.Unit open$lambda$0(com.shilapi.xcertplay.transport.Iap2ArtworkTransfer iap2ArtworkTransfer) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(iap2ArtworkTransfer, com.shilapi.xcertplay.AppLocale.ITALIAN);
            return kotlin.Unit.INSTANCE;
        }

        public final com.shilapi.xcertplay.transport.Iap2CsmChannel open(com.shilapi.xcertplay.transport.BlockingDuplexByteStream underlying, kotlin.jvm.functions.Function1<? super com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> onArtwork) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(underlying, "underlying");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(onArtwork, "onArtwork");
            return new com.shilapi.xcertplay.transport.Iap2CsmChannel(com.shilapi.xcertplay.transport.Iap2LinkChannel.INSTANCE.open(underlying, onArtwork), null);
        }

        public static /* synthetic */ com.shilapi.xcertplay.transport.Iap2CsmChannel openWireless$default(com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion companion, com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1 function1, int i, java.lang.Object obj) {
            if ((i & 2) != 0) {
                function1 = new kotlin.jvm.functions.Function1() { // from class: com.shilapi.xcertplay.transport.Iap2CsmChannel$Companion$$ExternalSyntheticLambda2
                    public final java.lang.Object invoke(java.lang.Object obj2) {
                        return com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion.openWireless$lambda$1((com.shilapi.xcertplay.transport.Iap2ArtworkTransfer) obj2);
                    }
                };
            }
            return companion.fpEnterRadio(blockingDuplexByteStream, function1);
        }

        public static final kotlin.Unit openWireless$lambda$1(com.shilapi.xcertplay.transport.Iap2ArtworkTransfer iap2ArtworkTransfer) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(iap2ArtworkTransfer, com.shilapi.xcertplay.AppLocale.ITALIAN);
            return kotlin.Unit.INSTANCE;
        }

        public final com.shilapi.xcertplay.transport.Iap2CsmChannel fpEnterRadio(com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1<? super com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> function1) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(blockingDuplexByteStream, "underlying");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(function1, "onArtwork");
            return new com.shilapi.xcertplay.transport.Iap2CsmChannel(com.shilapi.xcertplay.transport.Iap2LinkChannel.INSTANCE.fpEnterRadio(blockingDuplexByteStream, function1), null);
        }

        public static /* synthetic */ com.shilapi.xcertplay.transport.Iap2CsmChannel openTunnel$default(com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion companion, com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1 function1, int i, java.lang.Object obj) {
            if ((i & 2) != 0) {
                function1 = new kotlin.jvm.functions.Function1() { // from class: com.shilapi.xcertplay.transport.Iap2CsmChannel$Companion$$ExternalSyntheticLambda1
                    public final java.lang.Object invoke(java.lang.Object obj2) {
                        return com.shilapi.xcertplay.transport.Iap2CsmChannel.Companion.openTunnel$lambda$2((com.shilapi.xcertplay.transport.Iap2ArtworkTransfer) obj2);
                    }
                };
            }
            return companion.fpEnterTunnel(blockingDuplexByteStream, function1);
        }

        public static final kotlin.Unit openTunnel$lambda$2(com.shilapi.xcertplay.transport.Iap2ArtworkTransfer iap2ArtworkTransfer) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(iap2ArtworkTransfer, com.shilapi.xcertplay.AppLocale.ITALIAN);
            return kotlin.Unit.INSTANCE;
        }

        public final com.shilapi.xcertplay.transport.Iap2CsmChannel fpEnterTunnel(com.shilapi.xcertplay.transport.BlockingDuplexByteStream blockingDuplexByteStream, kotlin.jvm.functions.Function1<? super com.shilapi.xcertplay.transport.Iap2ArtworkTransfer, kotlin.Unit> function1) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(blockingDuplexByteStream, "underlying");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(function1, "onArtwork");
            return new com.shilapi.xcertplay.transport.Iap2CsmChannel(com.shilapi.xcertplay.transport.Iap2LinkChannel.INSTANCE.fpEnterTunnel(blockingDuplexByteStream, function1), null);
        }
    }
}
