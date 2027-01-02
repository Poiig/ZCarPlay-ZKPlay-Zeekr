package com.shilapi.xcertplay;

@kotlin.Metadata(d1 = {"\u0000P\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0004\bÀ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\tJ\b\u0010\u0012\u001a\u00020\u0010H\u0002J\u0016\u0010\u0013\u001a\u00020\u00142\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u0015\u001a\u00020\u0016J\u0016\u0010\u0017\u001a\u00020\u00182\u0006\u0010\u0019\u001a\u00020\u00182\u0006\u0010\u001a\u001a\u00020\u0018J\u0018\u0010\u001b\u001a\u00020\u001c2\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u001d\u001a\u00020\u0005H\u0002J\u0018\u0010\u001e\u001a\u00020\u001c2\u0006\u0010\b\u001a\u00020\t2\u0006\u0010\u001f\u001a\u00020\u0005H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\b\u001a\u0004\u0018\u00010\tX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\u0005X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/shilapi/xcertplay/NavigationWidgetUpdater;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "<init>", "()V", "MIN_INTERVAL_MILLIS", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "worker", "Landroid/os/Handler;", "context", "Landroid/content/Context;", "lastRender", "pending", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "render", "Ljava/lang/Runnable;", "attach", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "appContext", "schedule", "views", "Landroid/widget/RemoteViews;", "glance", "Lcom/shilapi/xcertplay/glance/CarPlayGlance$Snapshot;", "arrow", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "type", "drivingSide", "distance", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "meters", "duration", "seconds", "common"}, k = 1, mv = {2, 2, 0}, xi = 48)
public final class NavigationWidgetUpdater {
    public static final com.shilapi.xcertplay.NavigationWidgetUpdater INSTANCE = new com.shilapi.xcertplay.NavigationWidgetUpdater();
    private static final long MIN_INTERVAL_MILLIS = 1000;
    private static volatile android.content.Context context;
    private static long lastRender;
    private static boolean pending;
    private static final java.lang.Runnable render;
    private static final android.os.Handler worker;

    private NavigationWidgetUpdater() {
    }

    static {
        android.os.HandlerThread handlerThread = new android.os.HandlerThread("diplay-widget");
        handlerThread.start();
        worker = new android.os.Handler(handlerThread.getLooper());
        render = new java.lang.Runnable() { // from class: com.shilapi.xcertplay.NavigationWidgetUpdater$$ExternalSyntheticLambda0
            @Override // java.lang.Runnable
            public final void run() {
                com.shilapi.xcertplay.NavigationWidgetUpdater.render$lambda$3();
            }
        };
    }

    public static final void render$lambda$3() {
        java.lang.Object obj;
        pending = false;
        lastRender = android.os.SystemClock.elapsedRealtime();
        android.content.Context context2 = context;
        if (context2 == null) {
            return;
        }
        android.appwidget.AppWidgetManager appWidgetManager = com.shilapi.xcertplay.AppWidgetAvailabilityGuard.getAvailableManager(context2);
        if (appWidgetManager == null) {
            return;
        }
        try {
            kotlin.Result.Companion companion = kotlin.Result.Companion;
            obj = kotlin.Result.constructor-impl(appWidgetManager.getAppWidgetIds(new android.content.ComponentName(context2, (java.lang.Class<?>) com.shilapi.xcertplay.NavigationWidget.class)));
        } catch (java.lang.Throwable th) {
            kotlin.Result.Companion companion2 = kotlin.Result.Companion;
            obj = kotlin.Result.constructor-impl(kotlin.ResultKt.createFailure(th));
        }
        if (kotlin.Result.isFailure-impl(obj)) {
            obj = null;
        }
        int[] iArr = (int[]) obj;
        if (iArr == null || iArr.length == 0) {
            return;
        }
        com.shilapi.xcertplay.glance.CarPlayGlance.Snapshot snapshot = com.shilapi.xcertplay.glance.CarPlayGlance.INSTANCE.snapshot();
        com.shilapi.xcertplay.NavigationWidgetUpdater navigationWidgetUpdater = INSTANCE;
        try {
            kotlin.Result.Companion companion3 = kotlin.Result.Companion;
            appWidgetManager.updateAppWidget(iArr, navigationWidgetUpdater.views(context2, snapshot));
            kotlin.Result.constructor-impl(kotlin.Unit.INSTANCE);
        } catch (java.lang.Throwable th2) {
            kotlin.Result.Companion companion4 = kotlin.Result.Companion;
            kotlin.Result.constructor-impl(kotlin.ResultKt.createFailure(th2));
        }
        if (!snapshot.fpFetchConnected() || snapshot.getManeuverType() == null) {
            return;
        }
        INSTANCE.schedule();
    }

    public final void attach(android.content.Context appContext) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(appContext, "appContext");
        if (context != null) {
            return;
        }
        context = appContext.getApplicationContext();
        com.shilapi.xcertplay.glance.CarPlayGlance.INSTANCE.setListener(new kotlin.jvm.functions.Function1() { // from class: com.shilapi.xcertplay.NavigationWidgetUpdater$$ExternalSyntheticLambda1
            public final java.lang.Object invoke(java.lang.Object obj) {
                return com.shilapi.xcertplay.NavigationWidgetUpdater.attach$lambda$4((com.shilapi.xcertplay.glance.CarPlayGlance.Snapshot) obj);
            }
        });
        worker.post(new com.shilapi.xcertplay.NavigationWidgetUpdater$$ExternalSyntheticLambda2(this));
    }

    public static final kotlin.Unit attach$lambda$4(com.shilapi.xcertplay.glance.CarPlayGlance.Snapshot snapshot) {
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(snapshot, com.shilapi.xcertplay.AppLocale.ITALIAN);
        worker.post(new com.shilapi.xcertplay.NavigationWidgetUpdater$$ExternalSyntheticLambda2(INSTANCE));
        return kotlin.Unit.INSTANCE;
    }

    public final void schedule() {
        if (pending) {
            return;
        }
        pending = true;
        worker.postDelayed(render, kotlin.ranges.RangesKt.coerceAtLeast((lastRender + 1000) - android.os.SystemClock.elapsedRealtime(), 0L));
    }

    public final android.widget.RemoteViews views(android.content.Context context2, com.shilapi.xcertplay.glance.CarPlayGlance.Snapshot glance) {
        java.lang.String str;
        java.lang.String strDistance;
        java.lang.String strDuration;
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(context2, "context");
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(glance, "glance");
        android.widget.RemoteViews remoteViews = new android.widget.RemoteViews(context2.getPackageName(), com.shilapi.xcertplay.host.R.layout.widget_navigation);
        remoteViews.setOnClickPendingIntent(com.shilapi.xcertplay.host.R.id.widget_root, android.app.PendingIntent.getActivity(context2, 0, new android.content.Intent(context2, glance.fpFetchConnected() ? com.shilapi.xcertplay.CarPlayScreen.INSTANCE.target(context2) : com.shilapi.xcertplay.DiPlayActivity.class).addFlags(268435456), 201326592));
        java.lang.Integer maneuverType = glance.getManeuverType();
        java.lang.String str2 = null;
        if (!glance.fpFetchConnected()) {
            remoteViews.setImageViewResource(com.shilapi.xcertplay.host.R.id.widget_arrow, com.shilapi.xcertplay.host.R.drawable.ic_dp_navigation);
            remoteViews.setTextViewText(com.shilapi.xcertplay.host.R.id.widget_distance, com.freeplay.analytics.AnalyticsConfig.APP_DISPLAY_NAME);
            remoteViews.setTextViewText(com.shilapi.xcertplay.host.R.id.widget_road, context2.getString(com.shilapi.xcertplay.host.R.string.widget_not_connected));
            remoteViews.setViewVisibility(com.shilapi.xcertplay.host.R.id.widget_eta, 8);
        } else if (maneuverType == null) {
            remoteViews.setImageViewResource(com.shilapi.xcertplay.host.R.id.widget_arrow, com.shilapi.xcertplay.host.R.drawable.ic_dp_navigation);
            remoteViews.setTextViewText(com.shilapi.xcertplay.host.R.id.widget_distance, "CarPlay");
            remoteViews.setTextViewText(com.shilapi.xcertplay.host.R.id.widget_road, context2.getString(com.shilapi.xcertplay.host.R.string.widget_no_route));
            remoteViews.setViewVisibility(com.shilapi.xcertplay.host.R.id.widget_eta, 8);
        } else {
            remoteViews.setImageViewResource(com.shilapi.xcertplay.host.R.id.widget_arrow, fpOpArrow(maneuverType.intValue(), glance.fpFetchDrivingSide()));
            remoteViews.setTextViewText(com.shilapi.xcertplay.host.R.id.widget_distance, distance(context2, glance.getDistanceMeters()));
            remoteViews.setTextViewText(com.shilapi.xcertplay.host.R.id.widget_road, glance.getRoad());
            java.lang.Long lFpFetchArrivalEpochSeconds = glance.fpFetchArrivalEpochSeconds();
            if (lFpFetchArrivalEpochSeconds != null) {
                str = android.text.format.DateFormat.getTimeFormat(context2).format(new java.util.Date(lFpFetchArrivalEpochSeconds.longValue() * ((long) 1000)));
            } else {
                str = null;
            }
            java.lang.Long remainingMeters = glance.getRemainingMeters();
            if (remainingMeters != null) {
                strDistance = INSTANCE.distance(context2, remainingMeters.longValue());
            } else {
                strDistance = null;
            }
            java.lang.Long remainingSeconds = glance.getRemainingSeconds();
            if (remainingSeconds != null) {
                strDuration = INSTANCE.duration(context2, remainingSeconds.longValue());
            } else {
                strDuration = null;
            }
            java.lang.String strJoinToString$default = kotlin.collections.CollectionsKt.joinToString$default(kotlin.collections.CollectionsKt.listOfNotNull(new java.lang.String[]{str, strDistance, strDuration}), " · ", (java.lang.CharSequence) null, (java.lang.CharSequence) null, 0, (java.lang.CharSequence) null, (kotlin.jvm.functions.Function1) null, 62, (java.lang.Object) null);
            remoteViews.setTextViewText(com.shilapi.xcertplay.host.R.id.widget_eta, strJoinToString$default);
            remoteViews.setViewVisibility(com.shilapi.xcertplay.host.R.id.widget_eta, strJoinToString$default.length() == 0 ? 8 : 0);
        }
        java.lang.String strFpFetchSong = glance.fpFetchSong();
        if (strFpFetchSong == null || !glance.fpFetchConnected()) {
            strFpFetchSong = null;
        }
        int i = com.shilapi.xcertplay.host.R.id.widget_song;
        if (strFpFetchSong != null) {
            str2 = (glance.getPlaying() ? "♪ " : "❚❚ ") + strFpFetchSong;
        }
        if (str2 == null) {
            str2 = com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO;
        }
        remoteViews.setTextViewText(i, str2);
        remoteViews.setViewVisibility(com.shilapi.xcertplay.host.R.id.widget_song, strFpFetchSong == null ? 8 : 0);
        return remoteViews;
    }

    public final int fpOpArrow(int i, int i2) {
        if (i == 1 || i == 20) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_left;
        }
        if (i == 2 || i == 21) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_right;
        }
        if (i == 47) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_sharp_left;
        }
        if (i == 48) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_sharp_right;
        }
        if (i == 13 || i == 22 || i == 49 || i == 52) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_slight_left;
        }
        if (i == 14 || i == 23 || i == 50 || i == 53) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_slight_right;
        }
        if (i == 4 || i == 18 || i == 19 || i == 26) {
            return i2 == 1 ? com.shilapi.xcertplay.host.R.drawable.ic_maneuver_u_turn_right : com.shilapi.xcertplay.host.R.drawable.ic_maneuver_u_turn_left;
        }
        if (i == 6 || i == 7 || (28 <= i && i < 47)) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_roundabout;
        }
        if (i == 10 || i == 12 || i == 24 || i == 25 || i == 27) {
            return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_destination;
        }
        return com.shilapi.xcertplay.host.R.drawable.ic_maneuver_straight;
    }

    private final java.lang.String distance(android.content.Context context2, long meters) {
        if (meters < 1000) {
            long j = 10;
            java.lang.String string = context2.getString(com.shilapi.xcertplay.host.R.string.widget_distance_meters, java.lang.Integer.valueOf((int) (((meters + ((long) 5)) / j) * j)));
            kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            return string;
        }
        if (meters < 10000) {
            java.lang.String string2 = context2.getString(com.shilapi.xcertplay.host.R.string.widget_distance_km_decimal, java.lang.Double.valueOf(meters / 1000.0d));
            kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
            return string2;
        }
        java.lang.String string3 = context2.getString(com.shilapi.xcertplay.host.R.string.widget_distance_km, java.lang.Integer.valueOf((int) ((meters + ((long) com.shilapi.xcertplay.settings.ZCarPlayDashboard.HERO_ART_MIN_WIDTH_DP)) / ((long) 1000))));
        kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(string3, "getString(...)");
        return string3;
    }

    private final java.lang.String duration(android.content.Context context2, long seconds) {
        int i = (int) ((seconds + ((long) 30)) / ((long) 60));
        if (i < 60) {
            java.lang.String string = context2.getString(com.shilapi.xcertplay.host.R.string.widget_minutes, java.lang.Integer.valueOf(i));
            kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(string, "getString(...)");
            return string;
        }
        java.lang.String string2 = context2.getString(com.shilapi.xcertplay.host.R.string.widget_hours_minutes, java.lang.Integer.valueOf(i / 60), java.lang.Integer.valueOf(i % 60));
        kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(string2, "getString(...)");
        return string2;
    }
}
