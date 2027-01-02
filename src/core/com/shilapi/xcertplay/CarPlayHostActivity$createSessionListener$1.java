package com.shilapi.xcertplay;

@kotlin.Metadata(d1 = {"\u0000A\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0012\n\u0000\n\u0002\u0010\b\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0004*\u0001\u0000\b\n\u0018\u00002\u00020\u0001J \u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000bH\u0016J\u0018\u0010\f\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\r\u001a\u00020\u000eH\u0016J\u0010\u0010\u000f\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u0010\u0010\u0010\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u0010\u0010\u0011\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007H\u0016J\u0010\u0010\u0012\u001a\u00020\u00052\u0006\u0010\u0013\u001a\u00020\u0014H\u0016J\u0010\u0010\u0019\u001a\u00020\u00052\u0006\u0010\u0013\u001a\u00020\u0014H\u0016R\u0010\u0010\u0002\u001a\u0004\u0018\u00010\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0014\u0010\u0015\u001a\u00020\u00168VX\u0096\u0004¢\u0006\u0006\u001a\u0004\b\u0017\u0010\u0018¨\u0006\u001a"}, d2 = {"com/shilapi/xcertplay/CarPlayHostActivity$createSessionListener$1", "Lcom/shilapi/xcertplay/airplay/AirPlaySessionListener;", "diagnosticLog", "Lcom/shilapi/xcertplay/SessionLogFile;", "onCornerMask", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "session", "Lcom/shilapi/xcertplay/airplay/AirPlaySession;", "png", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "displayWidth", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "onDeviceInfo", "info", "Lcom/shilapi/xcertplay/airplay/AirPlayDeviceInfo;", "onSessionActive", "onVideoFrameRendered", "onSessionEnded", "onTransportError", "message", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "wantsTrace", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "getWantsTrace", "()Z", "onDebugLog", "common"}, k = 1, mv = {2, 2, 0}, xi = 48)
public final class CarPlayHostActivity$createSessionListener$1 implements com.shilapi.xcertplay.airplay.AirPlaySessionListener {
    final /* synthetic */ int $controllerGeneration;
    private final com.shilapi.xcertplay.SessionLogFile diagnosticLog;
    final /* synthetic */ com.shilapi.xcertplay.CarPlayHostActivity this$0;

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public boolean getWantsTrace() {
        return false;
    }

    CarPlayHostActivity$createSessionListener$1(com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, int i) {
        this.this$0 = carPlayHostActivity;
        this.$controllerGeneration = i;
        this.diagnosticLog = carPlayHostActivity.sessionLog;
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onCommand(com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession, java.lang.String str, java.util.Map<java.lang.String, ? extends java.lang.Object> map) {
        super.onCommand(airPlaySession, str, map);
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onHostUiRequested(com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession) {
        super.onHostUiRequested(airPlaySession);
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onRemoteControlMessage(com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession, long j, java.util.Map<java.lang.String, ? extends java.lang.Object> map) {
        super.onRemoteControlMessage(airPlaySession, j, map);
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onTcpAccepted(com.shilapi.xcertplay.airplay.AirPlayTcpAccepted airPlayTcpAccepted) {
        super.onTcpAccepted(airPlayTcpAccepted);
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onVideoPlaybackUiRequested(com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession) {
        super.onVideoPlaybackUiRequested(airPlaySession);
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onCornerMask(final com.shilapi.xcertplay.airplay.AirPlaySession session, final byte[] png, final int displayWidth) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(session, "session");
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(png, "png");
        final com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity = this.this$0;
        final int i = this.$controllerGeneration;
        carPlayHostActivity.runOnUiThread(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() {
                com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1.onCornerMask$lambda$0(i, carPlayHostActivity, session, png, displayWidth);
            }
        });
    }

    public static final void onCornerMask$lambda$0(int i, com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession, byte[] bArr, int i2) {
        if (i == carPlayHostActivity.restartGeneration && !carPlayHostActivity.shuttingDown.get() && carPlayHostActivity.blackCornerRadiusDp == -1) {
            com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession2 = carPlayHostActivity.activeAirPlaySession;
            if (airPlaySession2 == null || airPlaySession2 == airPlaySession) {
                carPlayHostActivity.pendingIphoneCornerMask = kotlin.TuplesKt.to(airPlaySession, kotlin.TuplesKt.to(bArr, java.lang.Integer.valueOf(i2)));
                if (airPlaySession2 == airPlaySession) {
                    carPlayHostActivity.fpDeployHandsetCornerMask(airPlaySession, bArr, i2);
                }
            }
        }
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onDeviceInfo(com.shilapi.xcertplay.airplay.AirPlaySession session, com.shilapi.xcertplay.airplay.AirPlayDeviceInfo info) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(session, "session");
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(info, "info");
        java.lang.String string = kotlin.text.StringsKt.trim(info.getName()).toString();
        if (string.length() <= 0) {
            string = null;
        }
        if (string != null) {
            com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.fpAssignConnectedNodeTag(string);
            com.zcplay.plugin.sdk.PluginRegistry.INSTANCE.dispatchSessionEvent(new com.zcplay.plugin.sdk.SessionLifecycleEvent("device_info", string, info.getModel()));
        }
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onSessionActive(final com.shilapi.xcertplay.airplay.AirPlaySession session) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(session, "session");
        final com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity = this.this$0;
        final int i = this.$controllerGeneration;
        carPlayHostActivity.runOnUiThread(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() throws kotlin.NoWhenBranchMatchedException {
                com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1.onSessionActive$lambda$4(i, carPlayHostActivity, session);
            }
        });
    }

    public static final void onSessionActive$lambda$4(int i, com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession) throws kotlin.NoWhenBranchMatchedException {
        com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity2;
        android.view.Surface surface;
        com.shilapi.xcertplay.media.AndroidMediaSink androidMediaSink;
        if (i != carPlayHostActivity.restartGeneration) {
            return;
        }
        carPlayHostActivity.activeAirPlaySession = airPlaySession;
        carPlayHostActivity.fpRecoverFgAfterBusGrantIfNeeded();
        if (!airPlaySession.fpFetchHoldsRenderedMainSlice() && (surface = carPlayHostActivity.clusterSurface) != null && (androidMediaSink = carPlayHostActivity.sink) != null) {
            androidMediaSink.fpPurgeSurface(111, surface);
        }
        kotlin.Pair pair = carPlayHostActivity.pendingIphoneCornerMask;
        if ((pair != null ? (com.shilapi.xcertplay.airplay.AirPlaySession) pair.getFirst() : null) == airPlaySession) {
            carPlayHostActivity.fpDeployHandsetCornerMask(airPlaySession, (byte[]) ((kotlin.Pair) pair.getSecond()).getFirst(), ((java.lang.Number) ((kotlin.Pair) pair.getSecond()).getSecond()).intValue());
        } else {
            carPlayHostActivity.fpPurgeHandsetCornerMask();
        }
        com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.setActive(true);
        if (carPlayHostActivity.hostAppearanceResumed) {
            carPlayHostActivity.fpFetchPatchTile().resume();
        }
        com.zcplay.plugin.sdk.PluginRegistry pluginRegistry = com.zcplay.plugin.sdk.PluginRegistry.INSTANCE;
        java.lang.String strFpFetchConnectedNodeTag = com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.fpFetchConnectedNodeTag();
        if (strFpFetchConnectedNodeTag == null) {
            strFpFetchConnectedNodeTag = com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO;
        }
        pluginRegistry.dispatchSessionEvent(new com.zcplay.plugin.sdk.SessionLifecycleEvent("active", strFpFetchConnectedNodeTag, (java.lang.String) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null));
        android.content.Context context = (android.content.Context) carPlayHostActivity;
        com.shilapi.xcertplay.LastConnectionProblem.INSTANCE.clear(context);
        carPlayHostActivity.fpPresentConnHelp(null);
        carPlayHostActivity.callPopupSessionReady = true;
        carPlayHostActivity.reconnectAttempts = 0;
        com.shilapi.xcertplay.ThemeModeDiagnostics.Source source = com.shilapi.xcertplay.ThemeModeDiagnostics.Source.SESSION_ACTIVE;
        android.content.res.Configuration configuration = carPlayHostActivity.getResources().getConfiguration();
        kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(configuration, "getConfiguration(...)");
        carPlayHostActivity.fpTracePalettePhase(source, configuration);
        carPlayHostActivity.fpReconcileAirStreamDarkProfile(com.shilapi.xcertplay.ThemeModeDiagnostics.Source.SESSION_ACTIVE);
        carPlayHostActivity.fpReconcileSessWidgetArea(airPlaySession, "session-active");
        carPlayHostActivity.fpGuardDashPresentation();
        carPlayHostActivity.fpCommitDashTurnLayer();
        if (com.shilapi.xcertplay.AirPlayPersistence.INSTANCE.fpPullDashSmallViewportProfile(context) != 2 || carPlayHostActivity.requestedSmallWindowForStream == null || kotlin.jvm.internal.Intrinsics.areEqual(carPlayHostActivity.requestedSmallWindowForStream, java.lang.Boolean.valueOf(carPlayHostActivity.fpSmallViewportLive()))) {
            carPlayHostActivity2 = carPlayHostActivity;
        } else {
            com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity3 = carPlayHostActivity;
            com.shilapi.xcertplay.CarPlayHostActivity.reconnectAfterLoss$default(carPlayHostActivity3, "Cluster small-window navi ".concat(carPlayHostActivity.fpSmallViewportLive() ? "on" : "off"), null, null, null, 14, null);
            carPlayHostActivity2 = carPlayHostActivity3;
        }
        if (carPlayHostActivity2.menuOpen) {
            return;
        }
        carPlayHostActivity2.appendLog("AirPlay session active");
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onVideoFrameRendered(final com.shilapi.xcertplay.airplay.AirPlaySession session) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(session, "session");
        final com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity = this.this$0;
        final int i = this.$controllerGeneration;
        carPlayHostActivity.runOnUiThread(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1$$ExternalSyntheticLambda4
            @Override // java.lang.Runnable
            public final void run() {
                com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1.onVideoFrameRendered$lambda$6(i, carPlayHostActivity, session);
            }
        });
    }

    public static final void onVideoFrameRendered$lambda$6(final int i, final com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, final com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession) {
        if (i == carPlayHostActivity.restartGeneration && carPlayHostActivity.activeAirPlaySession == airPlaySession && !carPlayHostActivity.shuttingDown.get()) {
            boolean zFpInitialSlice = carPlayHostActivity.startupRetryBudget.fpInitialSlice(airPlaySession, android.os.SystemClock.elapsedRealtime());
            if (zFpInitialSlice) {
                carPlayHostActivity.appendLog("Main video first frame rendered; cluster output may start");
                com.zcplay.plugin.sdk.PluginRegistry pluginRegistry = com.zcplay.plugin.sdk.PluginRegistry.INSTANCE;
                java.lang.String strFpFetchConnectedNodeTag = com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.fpFetchConnectedNodeTag();
                if (strFpFetchConnectedNodeTag == null) {
                    strFpFetchConnectedNodeTag = com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO;
                }
                pluginRegistry.dispatchSessionEvent(new com.zcplay.plugin.sdk.SessionLifecycleEvent("video_ready", strFpFetchConnectedNodeTag, (java.lang.String) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null));
                carPlayHostActivity.fpReconcileSessWidgetArea(airPlaySession, "first-frame");
                android.content.Context context = (android.content.Context) carPlayHostActivity;
                if (com.shilapi.xcertplay.SidePanelSettings.INSTANCE.enabled(context) && com.shilapi.xcertplay.SidePanelSettings.INSTANCE.fpOpRequestedVisible(context) && !carPlayHostActivity.sidePanelShown && !carPlayHostActivity.fpVerifyMultiViewportLive()) {
                    carPlayHostActivity.fpPresentSidePanel(true, false);
                }
            }
            carPlayHostActivity.fpGuardDashPresentation();
            if (zFpInitialSlice) {
                carPlayHostActivity.mainHandler.postDelayed(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1$$ExternalSyntheticLambda6
                    @Override // java.lang.Runnable
                    public final void run() {
                        com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1.onVideoFrameRendered$lambda$6$lambda$5(i, carPlayHostActivity, airPlaySession);
                    }
                }, 60000L);
            }
        }
    }

    public static final void onVideoFrameRendered$lambda$6$lambda$5(int i, com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession) {
        if (i == carPlayHostActivity.restartGeneration && carPlayHostActivity.activeAirPlaySession == airPlaySession && !carPlayHostActivity.shuttingDown.get() && com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.isOwner(carPlayHostActivity) && carPlayHostActivity.startupRetryBudget.fpRewindIfStable(airPlaySession, android.os.SystemClock.elapsedRealtime())) {
            carPlayHostActivity.appendLog("wireless startup retry budget reset after stable video session");
        }
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onSessionEnded(final com.shilapi.xcertplay.airplay.AirPlaySession session) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(session, "session");
        final com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity = this.this$0;
        final int i = this.$controllerGeneration;
        carPlayHostActivity.runOnUiThread(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1$$ExternalSyntheticLambda5
            @Override // java.lang.Runnable
            public final void run() {
                com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1.onSessionEnded$lambda$8(carPlayHostActivity, session, i);
            }
        });
    }

    public static final void onSessionEnded$lambda$8(com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession, int i) {
        com.shilapi.xcertplay.media.AndroidMediaSink androidMediaSink;
        com.shilapi.xcertplay.airplay.AirPlaySession airPlaySession2 = carPlayHostActivity.activeAirPlaySession;
        if (airPlaySession2 == null || airPlaySession2 == airPlaySession) {
            if (i != carPlayHostActivity.restartGeneration || carPlayHostActivity.startupRetryStopped) {
                return;
            }
            carPlayHostActivity.startupRetryBudget.disconnected();
            carPlayHostActivity.fpFetchPatchTile().stop();
            carPlayHostActivity.activeAirPlaySession = null;
            android.view.Surface surface = carPlayHostActivity.clusterSurface;
            if (surface != null && (androidMediaSink = carPlayHostActivity.sink) != null) {
                androidMediaSink.fpPurgeSurface(111, surface);
            }
            carPlayHostActivity.fpPurgeHandsetCornerMask();
            java.lang.String strFpFetchConnectedNodeTag = com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.fpFetchConnectedNodeTag();
            if (strFpFetchConnectedNodeTag == null) {
                strFpFetchConnectedNodeTag = com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO;
            }
            com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.setActive(false);
            com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.fpAssignConnectedNodeTag(null);
            com.zcplay.plugin.sdk.PluginRegistry.INSTANCE.dispatchSessionEvent(new com.zcplay.plugin.sdk.SessionLifecycleEvent("ended", strFpFetchConnectedNodeTag, (java.lang.String) null, 4, (kotlin.jvm.internal.DefaultConstructorMarker) null));
            carPlayHostActivity.callPopupSessionReady = false;
            carPlayHostActivity.instrumentNavigation.stop();
            if (!carPlayHostActivity.menuOpen) {
                carPlayHostActivity.activeScreenStreamTypes.clear();
                com.shilapi.xcertplay.ClusterActivityOutput.INSTANCE.fpAssignStreamLive(false);
                carPlayHostActivity.fpAssignConnStage(com.shilapi.xcertplay.host.R.string.carplay_session_ended_reconnecting);
                carPlayHostActivity.appendLog("AirPlay session ended; reconnecting from scratch");
                com.shilapi.xcertplay.CarPlayHostActivity.reconnectAfterLoss$default(carPlayHostActivity, "AirPlay session ended", null, null, null, 14, null);
                return;
            }
            if (com.shilapi.xcertplay.ClusterNavigation.INSTANCE.enabled((android.content.Context) carPlayHostActivity)) {
                carPlayHostActivity.activeScreenStreamTypes.remove(111);
            }
            carPlayHostActivity.recoveryPendingAfterMenu = true;
            return;
        }
        carPlayHostActivity.appendLog("Non-active AirPlay connection ended; keeping the live session");
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onTransportError(final java.lang.String message) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(message, "message");
        final com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity = this.this$0;
        final int i = this.$controllerGeneration;
        carPlayHostActivity.runOnUiThread(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1$$ExternalSyntheticLambda3
            @Override // java.lang.Runnable
            public final void run() {
                com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1.onTransportError$lambda$9(i, carPlayHostActivity, message);
            }
        });
    }

    public static final void onTransportError$lambda$9(int i, com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, java.lang.String str) {
        if (i != carPlayHostActivity.restartGeneration || carPlayHostActivity.startupRetryStopped) {
            return;
        }
        boolean hasActiveSession = carPlayHostActivity.activeAirPlaySession != null;
        if (com.shilapi.xcertplay.network.VpnTransportGuard.shouldSuppressDuplicateHostError(str, hasActiveSession, carPlayHostActivity.reconnectScheduled, carPlayHostActivity.menuOpen, carPlayHostActivity.recoveryPendingAfterMenu)) {
            carPlayHostActivity.appendLog("Ignoring trailing transport disconnect during active reconnect");
            return;
        }
        boolean idleSocketClosed = com.shilapi.xcertplay.network.VpnTransportGuard.isIdleTransportDisconnect(str, hasActiveSession);
        if (!idleSocketClosed) {
            com.zcplay.plugin.sdk.PluginRegistry pluginRegistry = com.zcplay.plugin.sdk.PluginRegistry.INSTANCE;
            java.lang.String strFpFetchConnectedNodeTag = com.shilapi.xcertplay.CarPlayBackgroundSession.INSTANCE.fpFetchConnectedNodeTag();
            if (strFpFetchConnectedNodeTag == null) {
                strFpFetchConnectedNodeTag = com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO;
            }
            pluginRegistry.dispatchSessionEvent(new com.zcplay.plugin.sdk.SessionLifecycleEvent("transport_error", strFpFetchConnectedNodeTag, str));
        }
        carPlayHostActivity.callPopupSessionReady = false;
        carPlayHostActivity.startupRetryBudget.disconnected();
        carPlayHostActivity.instrumentNavigation.stop();
        if (!carPlayHostActivity.menuOpen) {
            carPlayHostActivity.activeScreenStreamTypes.clear();
            com.shilapi.xcertplay.ClusterActivityOutput.INSTANCE.fpAssignStreamLive(false);
            if (idleSocketClosed) {
                carPlayHostActivity.appendLog("Idle AirPlay listener closed; restarting listener");
                com.shilapi.xcertplay.CarPlayHostActivity.reconnectAfterLoss$default(carPlayHostActivity, "AirPlay listener closed", null, null, null, 14, null);
                return;
            }
            carPlayHostActivity.fpAssignConnStage(com.shilapi.xcertplay.host.R.string.transport_error_reconnecting);
            carPlayHostActivity.appendLog("CarPlay transport error: " + str + "; reconnecting from scratch");
            java.lang.StringBuilder sb = new java.lang.StringBuilder("CarPlay transport error: ");
            sb.append(str);
            com.shilapi.xcertplay.CarPlayHostActivity.reconnectAfterLoss$default(carPlayHostActivity, sb.toString(), null, null, null, 14, null);
            return;
        }
        if (com.shilapi.xcertplay.ClusterNavigation.INSTANCE.enabled((android.content.Context) carPlayHostActivity)) {
            carPlayHostActivity.activeScreenStreamTypes.remove(111);
        }
        carPlayHostActivity.recoveryPendingAfterMenu = true;
    }

    @Override // com.shilapi.xcertplay.airplay.AirPlaySessionListener
    public void onDebugLog(final java.lang.String message) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(message, "message");
        if (com.shilapi.xcertplay.DiagnosticReportingState.INSTANCE.isEnabled() && com.shilapi.xcertplay.DiagnosticRedactor.INSTANCE.redact(message) != null) {
            if (kotlin.text.StringsKt.startsWith$default(message, "CONNECTION_DIAGNOSTIC ", false, 2, (java.lang.Object) null) || kotlin.text.StringsKt.startsWith$default(message, "Media probe ", false, 2, (java.lang.Object) null) || kotlin.text.StringsKt.startsWith$default(message, "airplay TEARDOWN ", false, 2, (java.lang.Object) null) || kotlin.text.StringsKt.startsWith$default(message, "airplay control closing ", false, 2, (java.lang.Object) null)) {
                com.shilapi.xcertplay.AsyncDiagnosticLog.append$default(com.shilapi.xcertplay.AsyncDiagnosticLog.INSTANCE, this.diagnosticLog, message, 0L, 4, null);
                return;
            }
            final com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity = this.this$0;
            final int i = this.$controllerGeneration;
            carPlayHostActivity.runOnUiThread(new java.lang.Runnable() { // from class: com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    com.shilapi.xcertplay.CarPlayHostActivity$createSessionListener$1.onDebugLog$lambda$10(i, carPlayHostActivity, message);
                }
            });
        }
    }

    public static final void onDebugLog$lambda$10(int i, com.shilapi.xcertplay.CarPlayHostActivity carPlayHostActivity, java.lang.String str) {
        if (i != carPlayHostActivity.restartGeneration) {
            return;
        }
        com.shilapi.xcertplay.DisplayDiagnosticSnapshot.INSTANCE.record((android.content.Context) carPlayHostActivity, carPlayHostActivity.displayDiagnosticAttempt, str);
        if (carPlayHostActivity.menuOpen) {
            return;
        }
        if (kotlin.text.StringsKt.startsWith$default(str, com.shilapi.xcertplay.CarPlayHostActivity.PROTOCOL_TRACE_PREFIX, false, 2, (java.lang.Object) null)) {
            carPlayHostActivity.fpAppendBlobTrace(str);
        } else {
            carPlayHostActivity.appendLog(str);
        }
    }
}
