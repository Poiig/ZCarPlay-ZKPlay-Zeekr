package com.zcplay.ext.blindspot;

import android.R;
import android.app.Activity;
import android.app.Application;
import android.app.Notification;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.Presentation;
import android.app.Service;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.ApplicationInfo;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.hardware.display.DisplayManager;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Display;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.Toast;
import com.zcplay.plugin.sdk.PluginRegistry;
import com.zcplay.plugin.sdk.PluginRuntimeHost;
import com.zcplay.plugin.sdk.StreamingMirrorController;
import com.zcplay.shell.api.ServiceDelegate;
import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import kotlin.Metadata;
import kotlin.NoWhenBranchMatchedException;
import kotlin.Pair;
import kotlin.Result;
import kotlin.ResultKt;
import kotlin.TuplesKt;
import kotlin.Unit;
import kotlin.collections.CollectionsKt;
import kotlin.jvm.functions.Function0;
import kotlin.jvm.functions.Function1;
import kotlin.jvm.internal.DefaultConstructorMarker;
import kotlin.jvm.internal.Intrinsics;
import kotlin.jvm.internal.Ref;
import kotlin.ranges.RangesKt;
import kotlin.text.CharsKt;
import kotlin.text.StringsKt;

@Metadata(d1 = {"\u0000í\u0001\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\t\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010!\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\b\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\f\n\u0002\u0018\u0002\n\u0002\b\u0007\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b0*\u0001P\bÀ\u0002\u0018\u00002\u00020\u0001:\b²\u0001³\u0001´\u0001µ\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010R\u001a\u00020S2\u0006\u0010T\u001a\u00020\u0016J\u0006\u0010U\u001a\u00020SJ\u0010\u0010V\u001a\u00020'2\u0006\u0010W\u001a\u00020\u0013H\u0002J\u000e\u0010X\u001a\u00020S2\u0006\u0010W\u001a\u00020\u0013J\u000e\u0010Y\u001a\u00020S2\u0006\u0010T\u001a\u00020\u001eJ\u001f\u0010Z\u001a\u00020S2\u0006\u0010T\u001a\u00020\u001e2\n\b\u0002\u0010[\u001a\u0004\u0018\u00010'¢\u0006\u0002\u0010\\J\u000e\u0010]\u001a\u00020S2\u0006\u0010T\u001a\u00020\u001eJ\u000e\u0010^\u001a\u00020_2\u0006\u0010`\u001a\u00020HJ\u0006\u0010a\u001a\u00020'J\u0010\u0010b\u001a\u00020S2\b\b\u0002\u0010c\u001a\u00020'J\b\u0010d\u001a\u00020SH\u0002J\u0006\u0010e\u001a\u00020SJ\u0018\u0010f\u001a\u00020'2\u0010\b\u0002\u0010g\u001a\n\u0012\u0004\u0012\u00020S\u0018\u00010hJ\u0006\u0010i\u001a\u00020SJ\u0016\u0010j\u001a\u00020S2\u0006\u0010k\u001a\u00020l2\u0006\u0010m\u001a\u00020\u001cJ\u0018\u0010n\u001a\u00020S2\u0006\u0010k\u001a\u00020l2\b\b\u0002\u0010o\u001a\u00020'J\u001a\u0010p\u001a\u00020S2\u0006\u0010q\u001a\u00020-2\b\b\u0002\u0010r\u001a\u00020'H\u0002J\u0010\u0010s\u001a\u00020S2\u0006\u0010t\u001a\u00020!H\u0002JF\u0010u\u001a\u00020S2\u0006\u0010v\u001a\u00020l2\u0006\u0010T\u001a\u00020\u00162\u0006\u0010w\u001a\u00020\u00052\u0006\u0010x\u001a\u00020y2\b\b\u0002\u0010z\u001a\u00020'2\b\b\u0002\u0010{\u001a\u00020'2\b\b\u0002\u0010|\u001a\u00020\bH\u0002J\u0012\u0010}\u001a\u00020S2\b\b\u0002\u0010[\u001a\u00020'H\u0002JV\u0010~\u001a\u00020'2\u0006\u0010m\u001a\u00020\u001c2\u0006\u0010w\u001a\u00020\u00052\u0006\u0010x\u001a\u00020y2\b\u0010\u007f\u001a\u0004\u0018\u00010\u00132\b\b\u0002\u0010z\u001a\u00020'2\b\b\u0002\u0010{\u001a\u00020'2\b\b\u0002\u0010|\u001a\u00020\b2\f\b\u0002\u0010\u0080\u0001\u001a\u0005\u0018\u00010\u0081\u0001H\u0002J\u001a\u0010\u0082\u0001\u001a\t\u0012\u0004\u0012\u00020\u00130\u0083\u00012\b\u0010\u007f\u001a\u0004\u0018\u00010\u0013H\u0002J\u000b\u0010\u0084\u0001\u001a\u0004\u0018\u00010\u0013H\u0002J \u0010\u0085\u0001\u001a\u0011\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020y\u0018\u00010\u0086\u00012\u0006\u0010k\u001a\u00020lH\u0002J\t\u0010\u0087\u0001\u001a\u00020'H\u0002J\u0014\u0010\u0088\u0001\u001a\u00020S2\t\b\u0002\u0010\u0089\u0001\u001a\u00020'H\u0002J\u001a\u0010\u008a\u0001\u001a\u00020S2\u0006\u0010t\u001a\u00020!2\u0007\u0010\u008b\u0001\u001a\u00020\u0005H\u0002J\u0014\u0010\u008c\u0001\u001a\u00020S2\t\b\u0002\u0010\u0089\u0001\u001a\u00020'H\u0002J\u001c\u0010\u008d\u0001\u001a\u00020'2\u0011\b\u0002\u0010\u008e\u0001\u001a\n\u0012\u0004\u0012\u00020S\u0018\u00010hH\u0002J\u001b\u0010\u008f\u0001\u001a\u00020'2\u0007\u0010\u0090\u0001\u001a\u00020\u00012\u0007\u0010\u008e\u0001\u001a\u00020CH\u0002J\u001b\u0010\u0091\u0001\u001a\u00020'2\u0007\u0010\u0090\u0001\u001a\u00020\u00012\u0007\u0010\u0092\u0001\u001a\u00020CH\u0002J\t\u0010\u0093\u0001\u001a\u00020SH\u0002J\u0014\u0010\u0094\u0001\u001a\u00020S2\t\b\u0002\u0010\u0095\u0001\u001a\u00020'H\u0002J\t\u0010\u0097\u0001\u001a\u00020SH\u0002J\u0011\u0010\u0098\u0001\u001a\u00020S2\u0006\u0010v\u001a\u00020lH\u0002J\t\u0010\u0099\u0001\u001a\u00020SH\u0002J\u0018\u0010\u009a\u0001\u001a\t\u0012\u0004\u0012\u00020\u001c0\u0083\u00012\u0006\u0010v\u001a\u00020lH\u0002J\t\u0010\u009b\u0001\u001a\u00020'H\u0002J\u0011\u0010\u009c\u0001\u001a\u00020'2\u0006\u0010v\u001a\u00020lH\u0002J\u001a\u0010\u009d\u0001\u001a\u00020S2\u0006\u0010T\u001a\u00020\u00162\u0007\u0010\u008b\u0001\u001a\u00020\u0005H\u0002J\u0012\u0010£\u0001\u001a\u00020S2\u0007\u0010¤\u0001\u001a\u00020\bH\u0002J\t\u0010¥\u0001\u001a\u00020SH\u0002J\u001a\u0010¦\u0001\u001a\u00020S2\u0006\u0010T\u001a\u00020\u00162\u0007\u0010\u008b\u0001\u001a\u00020\u0005H\u0002J\u0014\u0010§\u0001\u001a\u00020S2\t\b\u0002\u0010\u008b\u0001\u001a\u00020\u0005H\u0002J\t\u0010¨\u0001\u001a\u00020SH\u0002J\t\u0010©\u0001\u001a\u00020SH\u0002J\t\u0010ª\u0001\u001a\u00020SH\u0002J\t\u0010«\u0001\u001a\u00020SH\u0002J\u0018\u0010¬\u0001\u001a\u0004\u0018\u00010\u00132\u000b\b\u0002\u0010\u00ad\u0001\u001a\u0004\u0018\u00010\u0013H\u0002J\u0016\u0010®\u0001\u001a\u0004\u0018\u00010\u00132\t\u0010\u00ad\u0001\u001a\u0004\u0018\u00010\u0013H\u0002J\u0011\u0010¯\u0001\u001a\u00020'2\u0006\u0010k\u001a\u00020lH\u0002J\u0012\u0010°\u0001\u001a\u00020S2\u0007\u0010±\u0001\u001a\u00020\u0005H\u0002R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0086T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\n\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\f\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u000e\u001a\u00020\u000fX\u0082\u0004¢\u0006\u0002\n\u0000R\u001a\u0010\u0010\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00130\u00120\u0011X\u0082\u0004¢\u0006\u0002\n\u0000R\u0016\u0010\u0014\u001a\n\u0012\u0004\u0012\u00020\u0013\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0015\u001a\u0004\u0018\u00010\u0016X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0017\u001a\u0004\u0018\u00010\u0018X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010\u0019\u001a\u0004\u0018\u00010\u001aX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010\u001d\u001a\n\u0012\u0004\u0012\u00020\u001e\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R*\u0010\u001f\u001a\u001e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020!0 j\u000e\u0012\u0004\u0012\u00020\u001c\u0012\u0004\u0012\u00020!`\"X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010#\u001a\u0004\u0018\u00010!X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010$\u001a\u00020\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010%\u001a\n\u0012\u0004\u0012\u00020\u0013\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010&\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010(\u001a\u0004\u0018\u00010)X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010*\u001a\u0004\u0018\u00010+X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010,\u001a\u00020-X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010.\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00100\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00101\u001a\u00020/X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00102\u001a\u000203X\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u00104\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u00105\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u00106\u001a\n\u0012\u0004\u0012\u000207\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R(\u00109\u001a\u0004\u0018\u0001072\b\u00108\u001a\u0004\u0018\u0001078B@BX\u0082\u000e¢\u0006\f\u001a\u0004\b:\u0010;\"\u0004\b<\u0010=R\u000e\u0010>\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010?\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010@\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010A\u001a\u00020\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010B\u001a\u0004\u0018\u00010CX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010D\u001a\u0004\u0018\u00010CX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010E\u001a\u0004\u0018\u00010CX\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010F\u001a\u0004\u0018\u00010CX\u0082\u000e¢\u0006\u0002\n\u0000R\u0016\u0010G\u001a\n\u0012\u0004\u0012\u00020H\u0018\u00010\u0012X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010I\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010J\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010K\u001a\u0004\u0018\u00010\u0001X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010L\u001a\u0004\u0018\u00010MX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010N\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010O\u001a\u00020PX\u0082\u0004¢\u0006\u0004\n\u0002\u0010QR\u000f\u0010\u0096\u0001\u001a\u00020CX\u0082\u0004¢\u0006\u0002\n\u0000R\u000f\u0010\u009e\u0001\u001a\u00020\bX\u0082\u000e¢\u0006\u0002\n\u0000R\u000f\u0010\u009f\u0001\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000f\u0010 \u0001\u001a\u00020'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000f\u0010¡\u0001\u001a\u00020\u001cX\u0082\u000e¢\u0006\u0002\n\u0000R\u000f\u0010¢\u0001\u001a\u00020CX\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006¶\u0001"}, d2 = {"Lcom/zcplay/ext/blindspot/BlindSpotController;", "", "<init>", "()V", "TAG", "", "ACTION_KEEP_ALIVE", "CONFIG_REFRESH_DEBOUNCE_MS", "", "MIRROR_YIELD_SETTLE_MS", "MIRROR_HANDOFF_OPEN_FALLBACK_MS", "MIRROR_FIRST_FRAME_TIMEOUT_MS", "LEGACY_MIRROR_COVER_DISMISS_MS", "MIRROR_RESTORE_DELAY_MS", "mainHandler", "Landroid/os/Handler;", "liveHostActivities", "", "Ljava/lang/ref/WeakReference;", "Landroid/app/Activity;", "resumedHostActivityRef", "runtimeHost", "Lcom/zcplay/plugin/sdk/PluginRuntimeHost;", "appCallbacksRegistered", "Landroid/app/Application;", "signalMonitor", "Lcom/zcplay/ext/blindspot/BlindSpotSignalMonitor;", "monitorGeneration", "", "mainDisplayHostRef", "Lcom/zcplay/ext/blindspot/BlindSpotController$MainDisplayOverlayHost;", "followers", "Ljava/util/LinkedHashMap;", "Lcom/zcplay/ext/blindspot/BlindSpotController$BlindSpotPresentation;", "Lkotlin/collections/LinkedHashMap;", "activePresentation", "activePresentationDisplayId", "activePresentationOwnerRef", "activePresentationOverlayBacked", "", "displayListener", "Landroid/hardware/display/DisplayManager$DisplayListener;", "registeredDisplayManager", "Landroid/hardware/display/DisplayManager;", "latestState", "Lcom/zcplay/ext/blindspot/BlindSpotLiveState;", "lastAppliedSide", "Lcom/zcplay/ext/blindspot/BlindSpotSide;", "lastAppliedPip", "abortedSide", "turnRetry", "Lcom/zcplay/ext/blindspot/BlindSpotTurnRetry;", "retryOnCameraReady", "calibrationActive", "hudEditorRef", "Lcom/zcplay/ext/blindspot/BlindSpotHudCalibrationDialog;", "value", "hudEditor", "getHudEditor", "()Lcom/zcplay/ext/blindspot/BlindSpotHudCalibrationDialog;", "setHudEditor", "(Lcom/zcplay/ext/blindspot/BlindSpotHudCalibrationDialog;)V", "yieldedStreamingMirror", "mirrorWindowKeptAlive", "exitingToMirrorInProgress", "handoffGen", "pendingConfigRefreshRunnable", "Ljava/lang/Runnable;", "pendingOpenAfterYieldRunnable", "pendingMirrorRestoreRunnable", "pendingExitDismissRunnable", "activeKeepAliveServiceRef", "Landroid/app/Service;", "keepAliveDelegateAlive", "keepAliveHasCameraType", "hostServiceCompanionObj", "hostServiceIsRunningMethod", "Ljava/lang/reflect/Method;", "hostServiceLookupDone", "lifecycleCallbacks", "com/zcplay/ext/blindspot/BlindSpotController$lifecycleCallbacks$1", "Lcom/zcplay/ext/blindspot/BlindSpotController$lifecycleCallbacks$1;", "attach", "", "host", "detach", "isSecondaryMirrorActivity", "activity", "rememberHostActivity", "registerMainDisplayHost", "onMainWindowHidden", "transientFailure", "(Lcom/zcplay/ext/blindspot/BlindSpotController$MainDisplayOverlayHost;Ljava/lang/Boolean;)V", "unregisterMainDisplayHost", "createServiceDelegate", "Lcom/zcplay/shell/api/ServiceDelegate;", "service", "isSignalChannelConnected", "refreshConfig", "immediate", "refreshConfigImmediate", "syncActiveTargetNow", "suspendForCalibration", "onCameraReady", "Lkotlin/Function0;", "resumeAfterCalibration", "openHudCalibration", "context", "Landroid/content/Context;", "displayId", "openCalibrationDialog", "initialRight", "applyLiveStateOnMain", "state", "forceFullSync", "beginSeamlessExitBackToStreamingMirror", "pres", "showOnTargetDisplay", "app", "cameraId", "spec", "Lcom/zcplay/ext/blindspot/BlindSpotRenderSpec;", "deferCameraOpen", "mirrorHandoffInFlight", "triggerAtMs", "releaseUnroutableTurn", "showPresentationOnDisplay", "preferredActivity", "source", "Lcom/zcplay/ext/blindspot/BlindSpotDewarpGlEngine;", "collectCandidateHostActivities", "", "queryMirrorHostActivity", "resolveCurrentCameraAndSpec", "Lkotlin/Pair;", "isAnyOutputActive", "stopAllActiveOutputs", "suppressDimRelease", "handlePresentationBlankAbort", "reason", "dismissPresentationOnly", "yieldStreamingMirrorLegacyIfRunning", "onReleased", "trySuspendMirrorKeepWindow", "sm", "tryResumeMirrorKeepWindow", "onFirstFrameReady", "scheduleMirrorRestoreIfNeeded", "restoreYieldedStreamingMirrorNowIfNeeded", "force", "targetRefresh", "scheduleTargetRefresh", "registerDisplayWatcher", "unregisterDisplayWatcher", "currentTargets", "isPluginHostServiceRunningForBlindSpot", "isKeepAliveCameraFgsReady", "syncKeepAliveServicePolicy", "nextRequestMs", "pendingStart", "checkingService", "serviceRetries", "checkService", "scheduleServiceCheck", "delay", "cancelServiceCheck", "ensureKeepAliveServiceIfNeeded", "stopKeepAliveServiceIfNeeded", "cancelPendingTasks", "cancelPendingOpenAfterYield", "cancelPendingMirrorRestore", "cancelPendingExitDismiss", "pickLiveHostActivity", "excluding", "findLiveActivityViaActivityThread", "hasOverlayPermission", "log", "msg", "MainDisplayOverlayHost", "BlindSpotPresentation", "BlindSpotClusterDimHelper", "BlindSpotServiceDelegate", BlindSpotExtensionPlugin.MODULE_ID}, k = 1, mv = {2, 2, 0}, xi = 48)
public final class BlindSpotController {
    public static final String ACTION_KEEP_ALIVE = "com.zcplay.ext.blindspot.KEEP_ALIVE";
    private static final long CONFIG_REFRESH_DEBOUNCE_MS = 220;
    private static final long LEGACY_MIRROR_COVER_DISMISS_MS = 280;
    private static final long MIRROR_FIRST_FRAME_TIMEOUT_MS = 1000;
    private static final long MIRROR_HANDOFF_OPEN_FALLBACK_MS = 450;
    private static final long MIRROR_RESTORE_DELAY_MS = 60;
    private static final long MIRROR_YIELD_SETTLE_MS = 80;
    private static final String TAG = "ZCarPlay-BlindSpot";
    private static volatile WeakReference<Service> activeKeepAliveServiceRef;
    private static BlindSpotPresentation activePresentation;
    private static boolean activePresentationOverlayBacked;
    private static WeakReference<Activity> activePresentationOwnerRef;
    private static Application appCallbacksRegistered;
    private static boolean calibrationActive;
    private static boolean checkingService;
    private static DisplayManager.DisplayListener displayListener;
    private static boolean exitingToMirrorInProgress;
    private static int handoffGen;
    private static volatile Object hostServiceCompanionObj;
    private static volatile Method hostServiceIsRunningMethod;
    private static volatile boolean hostServiceLookupDone;
    private static WeakReference<BlindSpotHudCalibrationDialog> hudEditorRef;
    private static volatile boolean keepAliveDelegateAlive;
    private static volatile boolean keepAliveHasCameraType;
    private static boolean lastAppliedPip;
    private static WeakReference<MainDisplayOverlayHost> mainDisplayHostRef;
    private static boolean mirrorWindowKeptAlive;
    private static int monitorGeneration;
    private static long nextRequestMs;
    private static Runnable pendingConfigRefreshRunnable;
    private static Runnable pendingExitDismissRunnable;
    private static Runnable pendingMirrorRestoreRunnable;
    private static Runnable pendingOpenAfterYieldRunnable;
    private static boolean pendingStart;
    private static DisplayManager registeredDisplayManager;
    private static WeakReference<Activity> resumedHostActivityRef;
    private static boolean retryOnCameraReady;
    private static volatile PluginRuntimeHost runtimeHost;
    private static int serviceRetries;
    private static BlindSpotSignalMonitor signalMonitor;
    private static boolean yieldedStreamingMirror;
    public static final BlindSpotController INSTANCE = new BlindSpotController();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());
    private static final List<WeakReference<Activity>> liveHostActivities = new ArrayList();
    private static final LinkedHashMap<Integer, BlindSpotPresentation> followers = new LinkedHashMap<>();
    private static int activePresentationDisplayId = -1;
    private static BlindSpotLiveState latestState = new BlindSpotLiveState(null, 0.0f, false, false, false, 0, 0, 0, null, 511, null);
    private static BlindSpotSide lastAppliedSide = BlindSpotSide.NONE;
    private static BlindSpotSide abortedSide = BlindSpotSide.NONE;
    private static final BlindSpotTurnRetry turnRetry = new BlindSpotTurnRetry();
    private static final BlindSpotController$lifecycleCallbacks$1 lifecycleCallbacks = new BlindSpotController$lifecycleCallbacks$1();
    private static final Runnable targetRefresh = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda9
        @Override // java.lang.Runnable
        public final void run() {
            BlindSpotController.targetRefresh$lambda$74();
        }
    };
    private static final Runnable checkService = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda10
        @Override // java.lang.Runnable
        public final void run() {
            BlindSpotController.checkService$lambda$84();
        }
    };

    @Metadata(k = 3, mv = {2, 2, 0}, xi = 48)
    public static final /* synthetic */ class WhenMappings {
        public static final /* synthetic */ int[] $EnumSwitchMapping$0;

        static {
            int[] iArr = new int[BlindSpotSide.values().length];
            try {
                iArr[BlindSpotSide.RIGHT.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                iArr[BlindSpotSide.LEFT.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                iArr[BlindSpotSide.NONE.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            $EnumSwitchMapping$0 = iArr;
        }
    }

    public static final void restoreYieldedStreamingMirrorNowIfNeeded$lambda$72() {
    }

    private BlindSpotController() {
    }

    @Metadata(d1 = {"\u0000*\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\b`\u0018\u00002\u00020\u0001J\b\u0010\u0002\u001a\u00020\u0003H&J\b\u0010\u0004\u001a\u00020\u0003H&J$\u0010\u0005\u001a\u00020\u00032\u0006\u0010\u0006\u001a\u00020\u00072\u0006\u0010\b\u001a\u00020\t2\n\b\u0002\u0010\n\u001a\u0004\u0018\u00010\u000bH&J\b\u0010\f\u001a\u00020\rH&¨\u0006\u000eÀ\u0006\u0003"}, d2 = {"Lcom/zcplay/ext/blindspot/BlindSpotController$MainDisplayOverlayHost;", "", "isReadyForBlindSpot", "", "isFloatingWindowShowing", "showOrUpdateBlindSpot", "cameraId", "", "spec", "Lcom/zcplay/ext/blindspot/BlindSpotRenderSpec;", "source", "Lcom/zcplay/ext/blindspot/BlindSpotDewarpGlEngine;", "collapseBlindSpotFloatingWindow", "", BlindSpotExtensionPlugin.MODULE_ID}, k = 1, mv = {2, 2, 0}, xi = 48)
    public interface MainDisplayOverlayHost {
        void collapseBlindSpotFloatingWindow();

        boolean isFloatingWindowShowing();

        boolean isReadyForBlindSpot();

        boolean showOrUpdateBlindSpot(String cameraId, BlindSpotRenderSpec spec, BlindSpotDewarpGlEngine source);

        @Metadata(k = 3, mv = {2, 2, 0}, xi = 48)
        public static final class DefaultImpls {
        }

        static /* synthetic */ boolean showOrUpdateBlindSpot$default(MainDisplayOverlayHost mainDisplayOverlayHost, String str, BlindSpotRenderSpec blindSpotRenderSpec, BlindSpotDewarpGlEngine blindSpotDewarpGlEngine, int i, Object obj) {
            if (obj != null) {
                throw new UnsupportedOperationException("Super calls with default arguments not supported in this target, function: showOrUpdateBlindSpot");
            }
            if ((i & 4) != 0) {
                blindSpotDewarpGlEngine = null;
            }
            return mainDisplayOverlayHost.showOrUpdateBlindSpot(str, blindSpotRenderSpec, blindSpotDewarpGlEngine);
        }
    }

    public final BlindSpotHudCalibrationDialog fpFetchHudEditor() {
        WeakReference<BlindSpotHudCalibrationDialog> weakReference = hudEditorRef;
        if (weakReference != null) {
            return weakReference.get();
        }
        return null;
    }

    private final void fpAssignHudEditor(BlindSpotHudCalibrationDialog blindSpotHudCalibrationDialog) {
        hudEditorRef = blindSpotHudCalibrationDialog != null ? new WeakReference<>(blindSpotHudCalibrationDialog) : null;
    }

    public final void attach(PluginRuntimeHost host) {
        Application application;
        Intrinsics.checkNotNullParameter(host, "host");
        runtimeHost = host;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            Context applicationContext = host.getApplicationContext();
            Application application2 = applicationContext instanceof Application ? (Application) applicationContext : null;
            if (application2 != null && (application = appCallbacksRegistered) != application2) {
                if (application != null) {
                    application.unregisterActivityLifecycleCallbacks(lifecycleCallbacks);
                }
                application2.registerActivityLifecycleCallbacks(lifecycleCallbacks);
                appCallbacksRegistered = application2;
            }
            registerDisplayWatcher(host.getApplicationContext());
            Result.constructor-impl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            Result.constructor-impl(ResultKt.createFailure(th));
        }
        mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda26
            @Override // java.lang.Runnable
            public final void run() throws NoWhenBranchMatchedException {
                BlindSpotController.attach$lambda$2();
            }
        });
    }

    public static final void attach$lambda$2() throws NoWhenBranchMatchedException {
        INSTANCE.fpSyncSpecImmediate();
    }

    public final void detach() {
        Application application = appCallbacksRegistered;
        Unit unit = null;
        appCallbacksRegistered = null;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            if (application != null) {
                application.unregisterActivityLifecycleCallbacks(lifecycleCallbacks);
                unit = Unit.INSTANCE;
            }
            Result.constructor-impl(unit);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            Result.constructor-impl(ResultKt.createFailure(th));
        }
        mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda8
            @Override // java.lang.Runnable
            public final void run() {
                BlindSpotController.detach$lambda$5();
            }
        });
    }

    public static final void detach$lambda$5() {
        BlindSpotController blindSpotController = INSTANCE;
        BlindSpotHudCalibrationDialog blindSpotHudCalibrationDialogFpFetchHudEditor = blindSpotController.fpFetchHudEditor();
        if (blindSpotHudCalibrationDialogFpFetchHudEditor != null) {
            blindSpotController.fpAssignHudEditor(null);
            calibrationActive = false;
            blindSpotHudCalibrationDialogFpFetchHudEditor.fpShutEditor();
        }
        handoffGen++;
        exitingToMirrorInProgress = false;
        blindSpotController.fpAbortQueuedTasks();
        blindSpotController.unregisterDisplayWatcher();
        BlindSpotSignalMonitor blindSpotSignalMonitor = signalMonitor;
        if (blindSpotSignalMonitor != null) {
            blindSpotSignalMonitor.stop();
        }
        signalMonitor = null;
        blindSpotController.fpHaltEveryLiveOutputs(yieldedStreamingMirror || mirrorWindowKeptAlive);
        blindSpotController.fpHaltKeepAliveSvcIfNeeded("detach");
        blindSpotController.fpRecoverYieldedStreamingFlipNowIfNeeded(true);
        latestState = new BlindSpotLiveState(null, 0.0f, false, false, false, 0L, 0L, 0L, null, 511, null);
        mainDisplayHostRef = null;
        resumedHostActivityRef = null;
        liveHostActivities.clear();
        lastAppliedSide = BlindSpotSide.NONE;
        lastAppliedPip = false;
        abortedSide = BlindSpotSide.NONE;
        runtimeHost = null;
    }

    public final boolean fpVerifySubFlipActivity(Activity activity) {
        String simpleName = activity.getClass().getSimpleName();
        Intrinsics.checkNotNullExpressionValue(simpleName, "getSimpleName(...)");
        return StringsKt.contains(simpleName, "StreamingMirror", true);
    }

    public final void fpMemoPeerActivity(final Activity activity) {
        Intrinsics.checkNotNullParameter(activity, "activity");
        if (activity.isFinishing() || activity.isDestroyed() || fpVerifySubFlipActivity(activity)) {
            return;
        }
        List<WeakReference<Activity>> list = liveHostActivities;
        CollectionsKt.removeAll(list, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda0
            public final Object invoke(Object obj) {
                return Boolean.valueOf(BlindSpotController.rememberHostActivity$lambda$6(activity, (WeakReference) obj));
            }
        });
        list.add(new WeakReference<>(activity));
    }

    public static final boolean rememberHostActivity$lambda$6(Activity activity, WeakReference weakReference) {
        Intrinsics.checkNotNullParameter(weakReference, "it");
        Activity activity2 = (Activity) weakReference.get();
        return activity2 == null || activity2 == activity || activity2.isFinishing() || activity2.isDestroyed();
    }

    public final void fpEnrollMainPanelPeer(MainDisplayOverlayHost mainDisplayOverlayHost) {
        Intrinsics.checkNotNullParameter(mainDisplayOverlayHost, "host");
        mainDisplayHostRef = new WeakReference<>(mainDisplayOverlayHost);
    }

    public static /* synthetic */ void onMainWindowHidden$default(BlindSpotController blindSpotController, MainDisplayOverlayHost mainDisplayOverlayHost, Boolean bool, int i, Object obj) {
        if ((i & 2) != 0) {
            bool = null;
        }
        blindSpotController.fpOnMainViewportHidden(mainDisplayOverlayHost, bool);
    }

    public final void fpOnMainViewportHidden(MainDisplayOverlayHost mainDisplayOverlayHost, Boolean bool) {
        Intrinsics.checkNotNullParameter(mainDisplayOverlayHost, "host");
        WeakReference<MainDisplayOverlayHost> weakReference = mainDisplayHostRef;
        if ((weakReference != null ? weakReference.get() : null) == mainDisplayOverlayHost && !calibrationActive && activePresentation == null && abortedSide == BlindSpotSide.NONE && latestState.fpFetchLiveSide() != BlindSpotSide.NONE) {
            if (bool != null || yieldedStreamingMirror || mirrorWindowKeptAlive) {
                fpDropUnroutableTurn(Intrinsics.areEqual(bool, true));
            }
        }
    }

    public final void fpWithdrawMainPanelPeer(MainDisplayOverlayHost mainDisplayOverlayHost) {
        Intrinsics.checkNotNullParameter(mainDisplayOverlayHost, "host");
        WeakReference<MainDisplayOverlayHost> weakReference = mainDisplayHostRef;
        if ((weakReference != null ? weakReference.get() : null) == mainDisplayOverlayHost) {
            mainDisplayHostRef = null;
        }
    }

    public final ServiceDelegate createServiceDelegate(Service service) {
        Intrinsics.checkNotNullParameter(service, "service");
        return new BlindSpotServiceDelegate(service);
    }

    public final boolean fpVerifySignalChConnected() {
        BlindSpotSignalMonitor blindSpotSignalMonitor = signalMonitor;
        return blindSpotSignalMonitor != null && blindSpotSignalMonitor.fpVerifyObserverPrimed();
    }

    public static /* synthetic */ void refreshConfig$default(BlindSpotController blindSpotController, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        blindSpotController.fpSyncSpec(z);
    }

    public final void fpSyncSpec(boolean z) {
        Runnable runnable = pendingConfigRefreshRunnable;
        if (runnable != null) {
            mainHandler.removeCallbacks(runnable);
        }
        pendingConfigRefreshRunnable = null;
        if (z) {
            mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda20
                @Override // java.lang.Runnable
                public final void run() throws NoWhenBranchMatchedException {
                    BlindSpotController.refreshConfig$lambda$7();
                }
            });
            return;
        }
        Runnable runnable2 = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda21
            @Override // java.lang.Runnable
            public final void run() throws NoWhenBranchMatchedException {
                BlindSpotController.refreshConfig$lambda$8();
            }
        };
        pendingConfigRefreshRunnable = runnable2;
        mainHandler.postDelayed(runnable2, CONFIG_REFRESH_DEBOUNCE_MS);
    }

    public static final void refreshConfig$lambda$7() throws NoWhenBranchMatchedException {
        INSTANCE.fpSyncSpecImmediate();
    }

    public static final void refreshConfig$lambda$8() throws NoWhenBranchMatchedException {
        BlindSpotController blindSpotController = INSTANCE;
        pendingConfigRefreshRunnable = null;
        blindSpotController.fpSyncSpecImmediate();
    }

    public final void fpSyncSpecImmediate() throws NoWhenBranchMatchedException {
        PluginRuntimeHost pluginRuntimeHost = runtimeHost;
        if (pluginRuntimeHost == null) {
            return;
        }
        Context applicationContext = pluginRuntimeHost.getApplicationContext();
        boolean zLoadEnabled = BlindSpotPrefs.INSTANCE.loadEnabled(applicationContext);
        String strFpPullLhLensUid = BlindSpotPrefs.INSTANCE.fpPullLhLensUid(applicationContext);
        String strFpPullRhLensUid = BlindSpotPrefs.INSTANCE.fpPullRhLensUid(applicationContext);
        boolean zHasCameraPermission = BlindSpotDeviceScanner.INSTANCE.hasCameraPermission(applicationContext);
        if (!zLoadEnabled || calibrationActive || !zHasCameraPermission || (StringsKt.isBlank(strFpPullLhLensUid) && StringsKt.isBlank(strFpPullRhLensUid))) {
            BlindSpotSignalMonitor blindSpotSignalMonitor = signalMonitor;
            if (blindSpotSignalMonitor != null) {
                blindSpotSignalMonitor.stop();
            }
            signalMonitor = null;
            latestState = new BlindSpotLiveState(null, 0.0f, false, false, false, 0L, 0L, 0L, null, 511, null);
            if (calibrationActive) {
                return;
            }
            handoffGen++;
            exitingToMirrorInProgress = false;
            fpAbortQueuedTasks();
            fpHaltEveryLiveOutputs(mirrorWindowKeptAlive);
            fpHaltKeepAliveSvcIfNeeded("monitor-off");
            scheduleMirrorRestoreIfNeeded();
            return;
        }
        fpReconcileKeepAliveSvcPolicy(pluginRuntimeHost, "config-refresh");
        BlindSpotCameraController.INSTANCE.fpPreWarmLensProfiles(applicationContext, CollectionsKt.listOf(new String[]{strFpPullLhLensUid, strFpPullRhLensUid}));
        BlindSpotStateConfig blindSpotStateConfig = new BlindSpotStateConfig(BlindSpotPrefs.INSTANCE.fpPullHoldMs(applicationContext), BlindSpotPrefs.INSTANCE.fpPullHazardShield(applicationContext), BlindSpotPrefs.INSTANCE.fpPullLowVelPip(applicationContext), BlindSpotPrefs.INSTANCE.fpPullPipMaxVelKmh(applicationContext), !StringsKt.isBlank(strFpPullLhLensUid), !StringsKt.isBlank(strFpPullRhLensUid));
        BlindSpotSignalMonitor blindSpotSignalMonitor2 = signalMonitor;
        if (blindSpotSignalMonitor2 != null) {
            blindSpotSignalMonitor2.updateConfig(blindSpotStateConfig);
        } else {
            final int i = monitorGeneration + 1;
            monitorGeneration = i;
            BlindSpotSignalMonitor blindSpotSignalMonitor3 = new BlindSpotSignalMonitor(applicationContext, pluginRuntimeHost, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda3
                public final Object invoke(Object obj) {
                    return BlindSpotController.refreshConfigImmediate$lambda$9(i, (BlindSpotLiveState) obj);
                }
            });
            signalMonitor = blindSpotSignalMonitor3;
            blindSpotSignalMonitor3.start(blindSpotStateConfig);
        }
        if (latestState.fpFetchLiveSide() != BlindSpotSide.NONE) {
            fpCommitLivePhaseOnMain(latestState, true);
        }
    }

    public static final Unit refreshConfigImmediate$lambda$9(int i, BlindSpotLiveState blindSpotLiveState) throws NoWhenBranchMatchedException {
        Intrinsics.checkNotNullParameter(blindSpotLiveState, "state");
        if (i != monitorGeneration || signalMonitor == null || calibrationActive) {
            return Unit.INSTANCE;
        }
        BlindSpotSide blindSpotSideFpFetchLiveSide = latestState.fpFetchLiveSide();
        if (blindSpotSideFpFetchLiveSide != blindSpotLiveState.fpFetchLiveSide()) {
            turnRetry.reset();
        }
        BlindSpotController blindSpotController = INSTANCE;
        latestState = blindSpotLiveState;
        if (blindSpotSideFpFetchLiveSide != blindSpotLiveState.fpFetchLiveSide()) {
            long jElapsedRealtime = blindSpotLiveState.fpFetchTurnSignalAtMs() > 0 ? SystemClock.elapsedRealtime() - blindSpotLiveState.fpFetchTurnSignalAtMs() : 0L;
            blindSpotController.log("Turn signal state: " + blindSpotSideFpFetchLiveSide + " -> " + blindSpotLiveState.fpFetchLiveSide() + " (speed=" + blindSpotLiveState.fpFetchVelKmh() + " src=" + blindSpotLiveState.fpFetchVelOrigin() + " pip=" + blindSpotLiveState.fpFetchLowVelPipLive() + ") signalAgeMs=" + jElapsedRealtime);
        }
        applyLiveStateOnMain$default(blindSpotController, blindSpotLiveState, false, 2, null);
        return Unit.INSTANCE;
    }

    public final void fpReconcileLiveDestNow() {
        mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda1
            @Override // java.lang.Runnable
            public final void run() throws NoWhenBranchMatchedException {
                BlindSpotController.syncActiveTargetNow$lambda$11();
            }
        });
    }

    public static final void syncActiveTargetNow$lambda$11() throws NoWhenBranchMatchedException {
        PluginRuntimeHost pluginRuntimeHost = runtimeHost;
        if (pluginRuntimeHost != null) {
            INSTANCE.fpReconcileKeepAliveSvcPolicy(pluginRuntimeHost, "display-changed");
        }
        if (calibrationActive || latestState.fpFetchLiveSide() == BlindSpotSide.NONE) {
            return;
        }
        INSTANCE.fpCommitLivePhaseOnMain(latestState, true);
    }

    public static /* synthetic */ boolean suspendForCalibration$default(BlindSpotController blindSpotController, Function0 function0, int i, Object obj) {
        if ((i & 1) != 0) {
            function0 = null;
        }
        return blindSpotController.fpOpSuspendForCalibration(function0);
    }

    public final boolean fpOpSuspendForCalibration(final Function0<Unit> function0) {
        boolean zFpYieldStreamingFlipLegacyIfRunning;
        calibrationActive = true;
        handoffGen++;
        exitingToMirrorInProgress = false;
        fpAbortQueuedTasks();
        BlindSpotSignalMonitor blindSpotSignalMonitor = signalMonitor;
        if (blindSpotSignalMonitor != null) {
            blindSpotSignalMonitor.stop();
        }
        signalMonitor = null;
        latestState = new BlindSpotLiveState(null, 0.0f, false, false, false, 0L, 0L, 0L, null, 511, null);
        boolean zFpVerifyAnyOutLive = fpVerifyAnyOutLive();
        boolean z = yieldedStreamingMirror || mirrorWindowKeptAlive;
        fpHaltEveryLiveOutputs(z);
        final Ref.BooleanRef booleanRef = new Ref.BooleanRef();
        if (z) {
            if (function0 != null) {
                mainHandler.postDelayed(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda31
                    @Override // java.lang.Runnable
                    public final void run() {
                        BlindSpotController.suspendForCalibration$notifyReadyOnce(booleanRef, function0);
                    }
                }, zFpVerifyAnyOutLive ? 80L : 0L);
            }
            zFpYieldStreamingFlipLegacyIfRunning = true;
        } else {
            zFpYieldStreamingFlipLegacyIfRunning = fpYieldStreamingFlipLegacyIfRunning(new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda32
                public final Object invoke() {
                    return BlindSpotController.suspendForCalibration$lambda$13(booleanRef, function0);
                }
            });
        }
        if (!zFpYieldStreamingFlipLegacyIfRunning && function0 != null) {
            if (zFpVerifyAnyOutLive) {
                mainHandler.postDelayed(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda33
                    @Override // java.lang.Runnable
                    public final void run() {
                        BlindSpotController.suspendForCalibration$notifyReadyOnce(booleanRef, function0);
                    }
                }, MIRROR_YIELD_SETTLE_MS);
            } else {
                suspendForCalibration$notifyReadyOnce(booleanRef, function0);
            }
        }
        return zFpVerifyAnyOutLive || zFpYieldStreamingFlipLegacyIfRunning;
    }

    public static final void suspendForCalibration$notifyReadyOnce(Ref.BooleanRef booleanRef, Function0<Unit> function0) {
        if (booleanRef.element) {
            return;
        }
        booleanRef.element = true;
        if (function0 != null) {
            function0.invoke();
        }
    }

    public static final Unit suspendForCalibration$lambda$13(Ref.BooleanRef booleanRef, Function0 function0) {
        suspendForCalibration$notifyReadyOnce(booleanRef, function0);
        return Unit.INSTANCE;
    }

    public final void fpContinueAfterCalibration() {
        calibrationActive = false;
        fpSyncSpec(true);
        scheduleMirrorRestoreIfNeeded();
    }

    public final void fpEnterHudCalibration(Context context, int i) throws Exception {
        Intrinsics.checkNotNullParameter(context, "context");
        if (calibrationActive || fpFetchHudEditor() != null) {
            return;
        }
        Activity activityPickLiveHostActivity$default = context instanceof Activity ? (Activity) context : null;
        if (activityPickLiveHostActivity$default == null) {
            activityPickLiveHostActivity$default = pickLiveHostActivity$default(this, null, 1, null);
            if (activityPickLiveHostActivity$default == null) {
                return;
            }
        } else {
            if (activityPickLiveHostActivity$default.isFinishing() || activityPickLiveHostActivity$default.isDestroyed()) {
                activityPickLiveHostActivity$default = null;
            }
            if (activityPickLiveHostActivity$default == null) {
                activityPickLiveHostActivity$default = pickLiveHostActivity$default(this, null, 1, null);
                if (activityPickLiveHostActivity$default == null) {
                    return;
                }
            }
        }
        Activity activity = activityPickLiveHostActivity$default;
        Activity activity2 = activity;
        Display displayDisplayById = BlindSpotDeviceScanner.INSTANCE.displayById(activity2, i);
        Display.Mode mode = displayDisplayById != null ? displayDisplayById.getMode() : null;
        if (displayDisplayById != null && mode != null && displayDisplayById.isValid()) {
            int physicalWidth = mode.getPhysicalWidth();
            int physicalHeight = mode.getPhysicalHeight();
            String name = displayDisplayById.getName();
            if (name == null) {
                name = "";
            }
            if (BlindSpotHudProjectionLayoutKt.fpUsesSideZoneHudProjection(i, physicalWidth, physicalHeight, name, BlindSpotPrefs.INSTANCE.fpPullPanelNote(activity2, i))) {
                fpMemoPeerActivity(activity);
                final BlindSpotHudCalibrationDialog blindSpotHudCalibrationDialog = new BlindSpotHudCalibrationDialog(activity, displayDisplayById, new BlindSpotHudPlane(mode.getPhysicalWidth(), mode.getPhysicalHeight()), runtimeHost, Build.VERSION.SDK_INT >= 26 && hasOverlayPermission(activity2), new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda24
                    public final Object invoke(Object obj) {
                        return BlindSpotController.openHudCalibration$lambda$16((BlindSpotHudCalibrationDialog) obj);
                    }
                });
                fpAssignHudEditor(blindSpotHudCalibrationDialog);
                try {
                    blindSpotHudCalibrationDialog.show();
                    fpOpSuspendForCalibration(new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda25
                        public final Object invoke() {
                            return BlindSpotController.openHudCalibration$lambda$18(blindSpotHudCalibrationDialog);
                        }
                    });
                    return;
                } catch (Exception e) {
                    blindSpotHudCalibrationDialog.fpShutEditor();
                    throw e;
                }
            }
        }
        Toast.makeText(activity2, BlindSpotLanguageKt.fpSideZoneChinese(activity2) ? "HUD 已断开" : "HUD disconnected", 0).show();
    }

    public static final Unit openHudCalibration$lambda$16(BlindSpotHudCalibrationDialog blindSpotHudCalibrationDialog) {
        Intrinsics.checkNotNullParameter(blindSpotHudCalibrationDialog, "closed");
        BlindSpotController blindSpotController = INSTANCE;
        if (blindSpotController.fpFetchHudEditor() == blindSpotHudCalibrationDialog) {
            blindSpotController.fpAssignHudEditor(null);
            blindSpotController.fpContinueAfterCalibration();
        }
        return Unit.INSTANCE;
    }

    public static final Unit openHudCalibration$lambda$18(final BlindSpotHudCalibrationDialog blindSpotHudCalibrationDialog) {
        mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda11
            @Override // java.lang.Runnable
            public final void run() {
                BlindSpotController.openHudCalibration$lambda$18$lambda$17(blindSpotHudCalibrationDialog);
            }
        });
        return Unit.INSTANCE;
    }

    public static final void openHudCalibration$lambda$18$lambda$17(BlindSpotHudCalibrationDialog blindSpotHudCalibrationDialog) {
        if (INSTANCE.fpFetchHudEditor() == blindSpotHudCalibrationDialog) {
            blindSpotHudCalibrationDialog.fpLaunchProjection();
        }
    }

    public static /* synthetic */ void openCalibrationDialog$default(BlindSpotController blindSpotController, Context context, boolean z, int i, Object obj) {
        if ((i & 2) != 0) {
            z = true;
        }
        blindSpotController.fpEnterCalibrationModal(context, z);
    }

    public final void fpEnterCalibrationModal(Context context, boolean z) {
        Intrinsics.checkNotNullParameter(context, "context");
        if (calibrationActive || fpFetchHudEditor() != null) {
            return;
        }
        Activity activityPickLiveHostActivity$default = context instanceof Activity ? (Activity) context : null;
        if (activityPickLiveHostActivity$default == null) {
            activityPickLiveHostActivity$default = pickLiveHostActivity$default(this, null, 1, null);
            if (activityPickLiveHostActivity$default == null) {
                return;
            }
        } else {
            if (activityPickLiveHostActivity$default.isFinishing() || activityPickLiveHostActivity$default.isDestroyed()) {
                activityPickLiveHostActivity$default = null;
            }
            if (activityPickLiveHostActivity$default == null) {
                activityPickLiveHostActivity$default = pickLiveHostActivity$default(this, null, 1, null);
                if (activityPickLiveHostActivity$default == null) {
                    return;
                }
            }
        }
        fpMemoPeerActivity(activityPickLiveHostActivity$default);
        BlindSpotCalibrationDialog.INSTANCE.show(activityPickLiveHostActivity$default, runtimeHost, z);
    }

    static /* synthetic */ void applyLiveStateOnMain$default(BlindSpotController blindSpotController, BlindSpotLiveState blindSpotLiveState, boolean z, int i, Object obj) throws NoWhenBranchMatchedException {
        if ((i & 2) != 0) {
            z = false;
        }
        blindSpotController.fpCommitLivePhaseOnMain(blindSpotLiveState, z);
    }

    public final void fpCommitLivePhaseOnMain(BlindSpotLiveState blindSpotLiveState, boolean z) throws NoWhenBranchMatchedException {
        final PluginRuntimeHost pluginRuntimeHost;
        Object obj;
        Object obj2;
        Object obj3;
        BlindSpotPresentation blindSpotPresentation;
        Pair<String, BlindSpotRenderSpec> pairFpLocateActiveLensAndSpec;
        MainDisplayOverlayHost mainDisplayOverlayHost;
        WeakReference<MainDisplayOverlayHost> weakReference;
        MainDisplayOverlayHost mainDisplayOverlayHost2;
        if (calibrationActive || (pluginRuntimeHost = runtimeHost) == null) {
            return;
        }
        final Context applicationContext = pluginRuntimeHost.getApplicationContext();
        boolean z2 = abortedSide != BlindSpotSide.NONE && blindSpotLiveState.fpFetchLiveSide() == abortedSide && turnRetry.consume(SystemClock.elapsedRealtime(), blindSpotLiveState.fpFetchFinalLampOnMs());
        if (blindSpotLiveState.fpFetchLiveSide() != abortedSide || z || z2) {
            abortedSide = BlindSpotSide.NONE;
            retryOnCameraReady = false;
        }
        if (abortedSide != BlindSpotSide.NONE) {
            return;
        }
        if (blindSpotLiveState.fpFetchLiveSide() == BlindSpotSide.NONE || !BlindSpotPrefs.INSTANCE.loadEnabled(applicationContext)) {
            lastAppliedSide = BlindSpotSide.NONE;
            lastAppliedPip = false;
            fpAbortQueuedEnterAfterYield();
            if (exitingToMirrorInProgress) {
                return;
            }
            BlindSpotPresentation blindSpotPresentation2 = activePresentation;
            if (yieldedStreamingMirror && blindSpotPresentation2 != null && blindSpotPresentation2.isShowing()) {
                fpBeginSeamlessExitBackToStreamingFlip(blindSpotPresentation2);
                return;
            } else {
                fpHaltEveryLiveOutputs(mirrorWindowKeptAlive);
                scheduleMirrorRestoreIfNeeded();
                return;
            }
        }
        boolean z3 = z || z2 || blindSpotLiveState.fpFetchLiveSide() != lastAppliedSide || blindSpotLiveState.fpFetchLowVelPipLive() != lastAppliedPip;
        if (pendingOpenAfterYieldRunnable != null) {
            if (z3 && (blindSpotPresentation = activePresentation) != null && blindSpotPresentation.isShowing() && (pairFpLocateActiveLensAndSpec = fpLocateActiveLensAndSpec(applicationContext)) != null) {
                String str = (String) pairFpLocateActiveLensAndSpec.component1();
                BlindSpotRenderSpec blindSpotRenderSpec = (BlindSpotRenderSpec) pairFpLocateActiveLensAndSpec.component2();
                blindSpotPresentation.fpLaunchOrPatch(str, blindSpotRenderSpec);
                Collection<BlindSpotPresentation> collectionValues = followers.values();
                Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
                Iterator<T> it = collectionValues.iterator();
                while (it.hasNext()) {
                    ((BlindSpotPresentation) it.next()).fpLaunchOrPatch(str, blindSpotRenderSpec);
                }
                WeakReference<MainDisplayOverlayHost> weakReference2 = mainDisplayHostRef;
                if (weakReference2 != null && (mainDisplayOverlayHost = weakReference2.get()) != null && mainDisplayOverlayHost.isFloatingWindowShowing() && (weakReference = mainDisplayHostRef) != null && (mainDisplayOverlayHost2 = weakReference.get()) != null) {
                    mainDisplayOverlayHost2.showOrUpdateBlindSpot(str, blindSpotRenderSpec, blindSpotPresentation.getRenderer());
                }
            }
            lastAppliedSide = blindSpotLiveState.fpFetchLiveSide();
            lastAppliedPip = blindSpotLiveState.fpFetchLowVelPipLive();
            return;
        }
        if (!z3 && !exitingToMirrorInProgress) {
            BlindSpotPresentation blindSpotPresentation3 = activePresentation;
            if (blindSpotPresentation3 != null && blindSpotPresentation3.isShowing()) {
                blindSpotPresentation3.fpPatchHudVelOnly(blindSpotLiveState.fpFetchVelKmh(), blindSpotLiveState.fpFetchVelKnown());
                Collection<BlindSpotPresentation> collectionValues2 = followers.values();
                Intrinsics.checkNotNullExpressionValue(collectionValues2, "<get-values>(...)");
                Iterator<T> it2 = collectionValues2.iterator();
                while (it2.hasNext()) {
                    ((BlindSpotPresentation) it2.next()).fpPatchHudVelOnly(blindSpotLiveState.fpFetchVelKmh(), blindSpotLiveState.fpFetchVelKnown());
                }
                return;
            }
            if (fpVerifyAnyOutLive()) {
                return;
            }
        }
        Integer num = (Integer) CollectionsKt.firstOrNull(fpActiveTargets(applicationContext));
        if (num == null) {
            releaseUnroutableTurn$default(this, false, 1, null);
            return;
        }
        Pair<String, BlindSpotRenderSpec> pairFpLocateActiveLensAndSpec2 = fpLocateActiveLensAndSpec(applicationContext);
        if (pairFpLocateActiveLensAndSpec2 == null) {
            releaseUnroutableTurn$default(this, false, 1, null);
            return;
        }
        final String str2 = (String) pairFpLocateActiveLensAndSpec2.component1();
        BlindSpotRenderSpec blindSpotRenderSpec2 = (BlindSpotRenderSpec) pairFpLocateActiveLensAndSpec2.component2();
        Long lValueOf = Long.valueOf(blindSpotLiveState.fpFetchTurnSignalAtMs());
        if (lValueOf.longValue() <= 0 || blindSpotLiveState.fpFetchLiveSide() == lastAppliedSide) {
            lValueOf = null;
        }
        final long jLongValue = lValueOf != null ? lValueOf.longValue() : SystemClock.elapsedRealtime();
        lastAppliedSide = blindSpotLiveState.fpFetchLiveSide();
        lastAppliedPip = blindSpotLiveState.fpFetchLowVelPipLive();
        final int i = handoffGen + 1;
        handoffGen = i;
        boolean z4 = exitingToMirrorInProgress;
        exitingToMirrorInProgress = false;
        fpAbortQueuedExitDismiss();
        fpAbortQueuedFlipRecover();
        fpAbortQueuedEnterAfterYield();
        if ((!fpVerifyAnyOutLive() || z4) && !yieldedStreamingMirror) {
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotController blindSpotController = this;
                obj = Result.constructor-impl(PluginRegistry.INSTANCE.streamingMirror());
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            if (Result.isFailure-impl(obj)) {
                obj = null;
            }
            StreamingMirrorController streamingMirrorController = (StreamingMirrorController) obj;
            if (streamingMirrorController != null) {
                try {
                    Result.Companion companion3 = Result.Companion;
                    BlindSpotController blindSpotController2 = this;
                    obj2 = Result.constructor-impl(Boolean.valueOf(streamingMirrorController.isRunning()));
                } catch (Throwable th2) {
                    Result.Companion companion4 = Result.Companion;
                    obj2 = Result.constructor-impl(ResultKt.createFailure(th2));
                }
                if (Result.isFailure-impl(obj2)) {
                    obj2 = false;
                }
                if (((Boolean) obj2).booleanValue()) {
                    try {
                        Result.Companion companion5 = Result.Companion;
                        BlindSpotController blindSpotController3 = this;
                        Object objInvoke = streamingMirrorController.getClass().getMethod("currentMirrorCameraId", null).invoke(streamingMirrorController, null);
                        obj3 = Result.constructor-impl(objInvoke instanceof String ? (String) objInvoke : null);
                    } catch (Throwable th3) {
                        Result.Companion companion6 = Result.Companion;
                        obj3 = Result.constructor-impl(ResultKt.createFailure(th3));
                    }
                    String str3 = (String) (Result.isFailure-impl(obj3) ? null : obj3);
                    if (str3 == null) {
                        str3 = "";
                    }
                    String str4 = str3;
                    boolean z5 = num.intValue() != 0 && BlindSpotCameraController.INSTANCE.fpOpCanOverlapHandoff(str2, str4);
                    final Ref.BooleanRef booleanRef = new Ref.BooleanRef();
                    if (fpAttemptSuspendFlipKeepViewport(streamingMirrorController, new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda4
                        @Override // java.lang.Runnable
                        public final void run() {
                            BlindSpotController.applyLiveStateOnMain$lambda$28(booleanRef, i, str2, jLongValue, applicationContext, pluginRuntimeHost);
                        }
                    })) {
                        yieldedStreamingMirror = true;
                        mirrorWindowKeptAlive = true;
                        log("Seamless handoff enter: cam=" + str2 + " mirror=" + str4 + " parallelOpen=" + z5);
                        Runnable runnable = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda5
                            @Override // java.lang.Runnable
                            public final void run() throws NoWhenBranchMatchedException {
                                BlindSpotController.applyLiveStateOnMain$onMirrorCameraReleased(booleanRef, i, str2, jLongValue, applicationContext, pluginRuntimeHost, true);
                            }
                        };
                        pendingOpenAfterYieldRunnable = runnable;
                        mainHandler.postDelayed(runnable, MIRROR_HANDOFF_OPEN_FALLBACK_MS);
                        if (num.intValue() != 0) {
                            fpPresentOnDestPanel(applicationContext, pluginRuntimeHost, str2, blindSpotRenderSpec2, !z5, true, jLongValue);
                            return;
                        }
                        return;
                    }
                    yieldedStreamingMirror = true;
                    mirrorWindowKeptAlive = false;
                    try {
                        Result.Companion companion7 = Result.Companion;
                        BlindSpotController blindSpotController4 = this;
                        streamingMirrorController.stop(false);
                        Result.constructor-impl(Unit.INSTANCE);
                    } catch (Throwable th4) {
                        Result.Companion companion8 = Result.Companion;
                        Result.constructor-impl(ResultKt.createFailure(th4));
                    }
                    log("Yielded active streaming mirror (legacy stop) for blind-spot camera");
                    final long j = jLongValue;
                    Runnable runnable2 = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda6
                        @Override // java.lang.Runnable
                        public final void run() throws NoWhenBranchMatchedException {
                            BlindSpotController.applyLiveStateOnMain$onMirrorCameraReleased$default(booleanRef, i, str2, j, applicationContext, pluginRuntimeHost, false, 64, null);
                        }
                    };
                    pendingOpenAfterYieldRunnable = runnable2;
                    mainHandler.postDelayed(runnable2, MIRROR_YIELD_SETTLE_MS);
                    return;
                }
            }
        }
        showOnTargetDisplay$default(this, applicationContext, pluginRuntimeHost, str2, blindSpotRenderSpec2, false, false, jLongValue, 48, null);
    }

    public static /* synthetic */ void applyLiveStateOnMain$onMirrorCameraReleased$default(Ref.BooleanRef booleanRef, int i, String str, long j, Context context, PluginRuntimeHost pluginRuntimeHost, boolean z, int i2, Object obj) throws NoWhenBranchMatchedException {
        applyLiveStateOnMain$onMirrorCameraReleased(booleanRef, i, str, j, context, pluginRuntimeHost, (i2 & 64) != 0 ? false : z);
    }

    public static final void applyLiveStateOnMain$onMirrorCameraReleased(Ref.BooleanRef booleanRef, int i, String str, long j, Context context, PluginRuntimeHost pluginRuntimeHost, boolean z) throws NoWhenBranchMatchedException {
        if (booleanRef.element || i != handoffGen) {
            return;
        }
        booleanRef.element = true;
        BlindSpotController blindSpotController = INSTANCE;
        blindSpotController.fpAbortQueuedEnterAfterYield();
        blindSpotController.log("Mirror release cam=" + str + " elapsedMs=" + (SystemClock.elapsedRealtime() - j) + " fallback=" + z);
        if (calibrationActive || latestState.fpFetchLiveSide() == BlindSpotSide.NONE) {
            return;
        }
        Pair<String, BlindSpotRenderSpec> pairFpLocateActiveLensAndSpec = blindSpotController.fpLocateActiveLensAndSpec(context);
        if (pairFpLocateActiveLensAndSpec == null) {
            releaseUnroutableTurn$default(blindSpotController, false, 1, null);
            return;
        }
        showOnTargetDisplay$default(blindSpotController, context, pluginRuntimeHost, (String) pairFpLocateActiveLensAndSpec.getFirst(), (BlindSpotRenderSpec) pairFpLocateActiveLensAndSpec.getSecond(), false, false, j, 48, null);
        BlindSpotPresentation blindSpotPresentation = activePresentation;
        if (blindSpotPresentation != null) {
            blindSpotPresentation.fpSignalFlipLensReleased();
        }
    }

    public static final void applyLiveStateOnMain$lambda$28(final Ref.BooleanRef booleanRef, final int i, final String str, final long j, final Context context, final PluginRuntimeHost pluginRuntimeHost) {
        mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda7
            @Override // java.lang.Runnable
            public final void run() throws NoWhenBranchMatchedException {
                BlindSpotController.applyLiveStateOnMain$onMirrorCameraReleased$default(booleanRef, i, str, j, context, pluginRuntimeHost, false, 64, null);
            }
        });
    }

    private final void fpBeginSeamlessExitBackToStreamingFlip(BlindSpotPresentation blindSpotPresentation) {
        MainDisplayOverlayHost mainDisplayOverlayHost;
        final int i = handoffGen + 1;
        handoffGen = i;
        exitingToMirrorInProgress = true;
        fpAbortQueuedExitDismiss();
        fpAbortQueuedFlipRecover();
        WeakReference<MainDisplayOverlayHost> weakReference = mainDisplayHostRef;
        if (weakReference != null && (mainDisplayOverlayHost = weakReference.get()) != null) {
            mainDisplayOverlayHost.collapseBlindSpotFloatingWindow();
        }
        final Ref.BooleanRef booleanRef = new Ref.BooleanRef();
        Runnable runnable = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda27
            @Override // java.lang.Runnable
            public final void run() {
                BlindSpotController.beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased(booleanRef, i);
            }
        };
        pendingExitDismissRunnable = runnable;
        mainHandler.postDelayed(runnable, MIRROR_HANDOFF_OPEN_FALLBACK_MS);
        blindSpotPresentation.pauseCameraForHandoff(new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda28
            public final Object invoke() {
                return BlindSpotController.beginSeamlessExitBackToStreamingMirror$lambda$38(booleanRef, i);
            }
        });
    }

    public static final void beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased(Ref.BooleanRef booleanRef, final int i) {
        Object obj;
        if (booleanRef.element) {
            return;
        }
        booleanRef.element = true;
        if (i == handoffGen && !calibrationActive && latestState.fpFetchLiveSide() == BlindSpotSide.NONE) {
            INSTANCE.fpAbortQueuedExitDismiss();
            boolean z = mirrorWindowKeptAlive;
            yieldedStreamingMirror = false;
            mirrorWindowKeptAlive = false;
            final Ref.BooleanRef booleanRef2 = new Ref.BooleanRef();
            try {
                Result.Companion companion = Result.Companion;
                obj = Result.constructor-impl(PluginRegistry.INSTANCE.streamingMirror());
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            if (Result.isFailure-impl(obj)) {
                obj = null;
            }
            StreamingMirrorController streamingMirrorController = (StreamingMirrorController) obj;
            if (z && streamingMirrorController != null) {
                Runnable runnable = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda14
                    @Override // java.lang.Runnable
                    public final void run() {
                        BlindSpotController.beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$lambda$33(booleanRef2, i);
                    }
                };
                BlindSpotController blindSpotController = INSTANCE;
                pendingExitDismissRunnable = runnable;
                mainHandler.postDelayed(runnable, MIRROR_FIRST_FRAME_TIMEOUT_MS);
                final Ref.BooleanRef booleanRef3 = new Ref.BooleanRef();
                if (blindSpotController.fpAttemptContinueFlipKeepViewport(streamingMirrorController, new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda15
                    @Override // java.lang.Runnable
                    public final void run() {
                        BlindSpotController.beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$lambda$34(booleanRef3, booleanRef2, i);
                    }
                })) {
                    booleanRef3.element = true;
                    return;
                }
                blindSpotController.fpAbortQueuedExitDismiss();
            }
            Activity activityPickLiveHostActivity$default = pickLiveHostActivity$default(INSTANCE, null, 1, null);
            if (streamingMirrorController != null && activityPickLiveHostActivity$default != null) {
                try {
                    Result.Companion companion3 = Result.Companion;
                    streamingMirrorController.ensureStartedIfEnabled(activityPickLiveHostActivity$default, 0L);
                    Result.constructor-impl(Unit.INSTANCE);
                } catch (Throwable th2) {
                    Result.Companion companion4 = Result.Companion;
                    Result.constructor-impl(ResultKt.createFailure(th2));
                }
                INSTANCE.log("Handoff exit fallback: started mirror immediately while keeping blind-spot backdrop");
                Runnable runnable2 = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda16
                    @Override // java.lang.Runnable
                    public final void run() {
                        BlindSpotController.beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$finishDismiss(booleanRef2, i, true);
                    }
                };
                pendingExitDismissRunnable = runnable2;
                mainHandler.postDelayed(runnable2, LEGACY_MIRROR_COVER_DISMISS_MS);
                return;
            }
            beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$finishDismiss(booleanRef2, i, false);
        }
    }

    public static final void beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$finishDismiss(Ref.BooleanRef booleanRef, int i, boolean z) {
        if (booleanRef.element || i != handoffGen) {
            return;
        }
        booleanRef.element = true;
        BlindSpotController blindSpotController = INSTANCE;
        exitingToMirrorInProgress = false;
        blindSpotController.fpAbortQueuedExitDismiss();
        blindSpotController.fpOpDismissPresentationOnly(z);
    }

    public static final void beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$lambda$33(Ref.BooleanRef booleanRef, int i) {
        INSTANCE.log("Seamless handoff exit: first-frame safety timeout reached; dismissing blind-spot overlay");
        beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$finishDismiss(booleanRef, i, true);
    }

    public static final void beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$lambda$34(Ref.BooleanRef booleanRef, Ref.BooleanRef booleanRef2, int i) {
        if (booleanRef.element && !booleanRef2.element && i == handoffGen) {
            INSTANCE.log("Seamless handoff exit: mirror live first frame ready; dismissing blind-spot overlay");
            beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased$finishDismiss(booleanRef2, i, true);
        }
    }

    public static final Unit beginSeamlessExitBackToStreamingMirror$lambda$38(Ref.BooleanRef booleanRef, int i) {
        beginSeamlessExitBackToStreamingMirror$onBlindSpotCameraReleased(booleanRef, i);
        return Unit.INSTANCE;
    }

    static /* synthetic */ void showOnTargetDisplay$default(BlindSpotController blindSpotController, Context context, PluginRuntimeHost pluginRuntimeHost, String str, BlindSpotRenderSpec blindSpotRenderSpec, boolean z, boolean z2, long j, int i, Object obj) {
        if ((i & 16) != 0) {
            z = false;
        }
        if ((i & 32) != 0) {
            z2 = false;
        }
        if ((i & 64) != 0) {
            j = SystemClock.elapsedRealtime();
        }
        blindSpotController.fpPresentOnDestPanel(context, pluginRuntimeHost, str, blindSpotRenderSpec, z, z2, j);
    }

    private final void fpPresentOnDestPanel(Context context, PluginRuntimeHost pluginRuntimeHost, String str, BlindSpotRenderSpec blindSpotRenderSpec, boolean z, boolean z2, long j) {
        Object next;
        int iIntValue;
        BlindSpotController blindSpotController;
        List<Integer> listFpActiveTargets = fpActiveTargets(context);
        ArrayList arrayList = new ArrayList();
        for (Object obj : listFpActiveTargets) {
            if (((Number) obj).intValue() > 0) {
                arrayList.add(obj);
            }
        }
        ArrayList arrayList2 = arrayList;
        WeakReference<MainDisplayOverlayHost> weakReference = mainDisplayHostRef;
        Activity activity = null;
        MainDisplayOverlayHost mainDisplayOverlayHost = weakReference != null ? weakReference.get() : null;
        if (arrayList2.isEmpty()) {
            fpOpDismissPresentationOnly(mirrorWindowKeptAlive);
            if (listFpActiveTargets.contains(0) && mainDisplayOverlayHost != null && MainDisplayOverlayHost.showOrUpdateBlindSpot$default(mainDisplayOverlayHost, str, blindSpotRenderSpec, null, 4, null)) {
                return;
            }
            releaseUnroutableTurn$default(this, false, 1, null);
            return;
        }
        fpGuardKeepAliveSvcIfNeeded(pluginRuntimeHost, "turn-trigger");
        if (activePresentation == null && mainDisplayOverlayHost != null) {
            mainDisplayOverlayHost.collapseBlindSpotFloatingWindow();
        }
        Iterator it = arrayList2.iterator();
        do {
            if (!it.hasNext()) {
                next = null;
                break;
            } else {
                next = it.next();
                iIntValue = ((Number) next).intValue();
                blindSpotController = INSTANCE;
            }
        } while (!showPresentationOnDisplay$default(blindSpotController, iIntValue, str, blindSpotRenderSpec, pickLiveHostActivity$default(blindSpotController, null, 1, null), z, z2, j, null, 128, null));
        Integer num = (Integer) next;
        BlindSpotPresentation blindSpotPresentation = activePresentation;
        BlindSpotDewarpGlEngine renderer = blindSpotPresentation != null ? blindSpotPresentation.getRenderer() : null;
        if (num == null || renderer == null) {
            MainDisplayOverlayHost mainDisplayOverlayHost2 = mainDisplayOverlayHost;
            if (!listFpActiveTargets.contains(0) || z || mainDisplayOverlayHost2 == null || !MainDisplayOverlayHost.showOrUpdateBlindSpot$default(mainDisplayOverlayHost2, str, blindSpotRenderSpec, null, 4, null)) {
                releaseUnroutableTurn$default(this, false, 1, null);
                return;
            }
            return;
        }
        Set<Integer> setKeySet = followers.keySet();
        Intrinsics.checkNotNullExpressionValue(setKeySet, "<get-keys>(...)");
        List list = CollectionsKt.toList(setKeySet);
        ArrayList arrayList3 = new ArrayList();
        for (Object obj2 : list) {
            if (!arrayList2.contains((Integer) obj2)) {
                arrayList3.add(obj2);
            }
        }
        Iterator it2 = arrayList3.iterator();
        while (it2.hasNext()) {
            BlindSpotPresentation blindSpotPresentationRemove = followers.remove((Integer) it2.next());
            if (blindSpotPresentationRemove != null) {
                blindSpotPresentationRemove.fpOpDismissWithOptions(mirrorWindowKeptAlive);
            }
        }
        Iterator it3 = arrayList2.iterator();
        while (it3.hasNext()) {
            int iIntValue2 = ((Number) it3.next()).intValue();
            if (num == null || iIntValue2 != num.intValue()) {
                WeakReference<Activity> weakReference2 = activePresentationOwnerRef;
                BlindSpotDewarpGlEngine blindSpotDewarpGlEngine = renderer;
                showPresentationOnDisplay$default(this, iIntValue2, str, blindSpotRenderSpec, weakReference2 != null ? weakReference2.get() : activity, false, false, j, blindSpotDewarpGlEngine, 48, null);
                renderer = blindSpotDewarpGlEngine;
                mainDisplayOverlayHost = mainDisplayOverlayHost;
                activity = null;
            }
        }
        BlindSpotDewarpGlEngine blindSpotDewarpGlEngine2 = renderer;
        MainDisplayOverlayHost mainDisplayOverlayHost3 = mainDisplayOverlayHost;
        if (listFpActiveTargets.contains(0)) {
            if (mainDisplayOverlayHost3 != null) {
                mainDisplayOverlayHost3.showOrUpdateBlindSpot(str, blindSpotRenderSpec, blindSpotDewarpGlEngine2);
            }
        } else if (mainDisplayOverlayHost3 != null) {
            mainDisplayOverlayHost3.collapseBlindSpotFloatingWindow();
        }
    }

    static /* synthetic */ void releaseUnroutableTurn$default(BlindSpotController blindSpotController, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        blindSpotController.fpDropUnroutableTurn(z);
    }

    private final void fpDropUnroutableTurn(boolean z) {
        turnRetry.fpOpAborted(SystemClock.elapsedRealtime(), z);
        handoffGen++;
        fpAbortQueuedEnterAfterYield();
        fpAbortQueuedExitDismiss();
        exitingToMirrorInProgress = false;
        abortedSide = latestState.fpFetchLiveSide();
        BlindSpotPresentation blindSpotPresentation = activePresentation;
        if (blindSpotPresentation != null && yieldedStreamingMirror) {
            final int i = handoffGen;
            final Runnable runnable = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda22
                @Override // java.lang.Runnable
                public final void run() {
                    BlindSpotController.releaseUnroutableTurn$lambda$43(i);
                }
            };
            pendingMirrorRestoreRunnable = runnable;
            mainHandler.postDelayed(runnable, MIRROR_HANDOFF_OPEN_FALLBACK_MS);
            blindSpotPresentation.pauseCameraForHandoff(new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda23
                public final Object invoke() {
                    return BlindSpotController.releaseUnroutableTurn$lambda$44(runnable);
                }
            });
            fpHaltEveryLiveOutputs(mirrorWindowKeptAlive);
            return;
        }
        fpHaltEveryLiveOutputs(mirrorWindowKeptAlive);
        fpRecoverYieldedStreamingFlipNowIfNeeded(true);
    }

    public static final void releaseUnroutableTurn$lambda$43(int i) {
        if (i != handoffGen || calibrationActive) {
            return;
        }
        BlindSpotController blindSpotController = INSTANCE;
        blindSpotController.fpAbortQueuedFlipRecover();
        blindSpotController.fpRecoverYieldedStreamingFlipNowIfNeeded(true);
    }

    public static final Unit releaseUnroutableTurn$lambda$44(Runnable runnable) {
        runnable.run();
        return Unit.INSTANCE;
    }

    static /* synthetic */ boolean showPresentationOnDisplay$default(BlindSpotController blindSpotController, int i, String str, BlindSpotRenderSpec blindSpotRenderSpec, Activity activity, boolean z, boolean z2, long j, BlindSpotDewarpGlEngine blindSpotDewarpGlEngine, int i2, Object obj) {
        if ((i2 & 16) != 0) {
            z = false;
        }
        if ((i2 & 32) != 0) {
            z2 = false;
        }
        if ((i2 & 64) != 0) {
            j = SystemClock.elapsedRealtime();
        }
        if ((i2 & 128) != 0) {
            blindSpotDewarpGlEngine = null;
        }
        return blindSpotController.fpPresentPresentationOnPanel(i, str, blindSpotRenderSpec, activity, z, z2, j, blindSpotDewarpGlEngine);
    }

    private final boolean fpPresentPresentationOnPanel(int i, String str, BlindSpotRenderSpec blindSpotRenderSpec, Activity activity, boolean z, boolean z2, long j, BlindSpotDewarpGlEngine blindSpotDewarpGlEngine) {
        BlindSpotPresentation blindSpotPresentation;
        boolean z3;
        Object obj;
        int i2;
        PluginRuntimeHost pluginRuntimeHost = runtimeHost;
        if (pluginRuntimeHost == null) {
            return false;
        }
        Context applicationContext = pluginRuntimeHost.getApplicationContext();
        Display displayDisplayById = BlindSpotDeviceScanner.INSTANCE.displayById(applicationContext, i);
        if (displayDisplayById == null) {
            log("BlindSpotPresentation aborted: display #" + i + " not found");
            return false;
        }
        if (blindSpotDewarpGlEngine != null) {
            blindSpotPresentation = followers.get(Integer.valueOf(i));
        } else {
            blindSpotPresentation = activePresentation;
            if (blindSpotPresentation == null || activePresentationDisplayId != i) {
                blindSpotPresentation = null;
            }
        }
        if (blindSpotPresentation != null && blindSpotPresentation.isShowing()) {
            if (z2) {
                blindSpotPresentation.fpStageFlipHandoff(z);
            }
            blindSpotPresentation.fpLaunchOrPatch(str, blindSpotRenderSpec);
            return true;
        }
        if (blindSpotDewarpGlEngine == null) {
            fpOpDismissPresentationOnly(mirrorWindowKeptAlive);
        } else {
            BlindSpotPresentation blindSpotPresentationRemove = followers.remove(Integer.valueOf(i));
            if (blindSpotPresentationRemove != null) {
                blindSpotPresentationRemove.fpOpDismissWithOptions(mirrorWindowKeptAlive);
            }
        }
        boolean z4 = Build.VERSION.SDK_INT >= 26 && hasOverlayPermission(applicationContext);
        List<Activity> listFpCollectCandidatePeerActivities = fpCollectCandidatePeerActivities(activity);
        if (z4) {
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotController blindSpotController = this;
                Context contextCreateDisplayContext = applicationContext.createDisplayContext(displayDisplayById);
                Intrinsics.checkNotNullExpressionValue(contextCreateDisplayContext, "createDisplayContext(...)");
                z3 = z4;
                try {
                    obj = Result.constructor-impl(Boolean.valueOf(showPresentationOnDisplay$attempt(applicationContext, displayDisplayById, pluginRuntimeHost, str, blindSpotRenderSpec, z, z2, j, blindSpotDewarpGlEngine, i, contextCreateDisplayContext, null, true, "overlay")));
                } catch (Throwable th) {
                    th = th;
                    Result.Companion companion2 = Result.Companion;
                    obj = Result.constructor-impl(ResultKt.createFailure(th));
                }
            } catch (Throwable th2) {
                th = th2;
                z3 = z4;
            }
            if (Result.isFailure-impl(obj)) {
                obj = false;
            }
            if (((Boolean) obj).booleanValue()) {
                return true;
            }
        } else {
            z3 = z4;
        }
        for (Activity activity2 : listFpCollectCandidatePeerActivities) {
            if (showPresentationOnDisplay$attempt(applicationContext, displayDisplayById, pluginRuntimeHost, str, blindSpotRenderSpec, z, z2, j, blindSpotDewarpGlEngine, i, activity2, activity2, false, "activity:" + activity2.getClass().getSimpleName())) {
                return true;
            }
        }
        if (displayDisplayById.isValid()) {
            i2 = i;
            if (showPresentationOnDisplay$attempt(applicationContext, displayDisplayById, pluginRuntimeHost, str, blindSpotRenderSpec, z, z2, j, blindSpotDewarpGlEngine, i2, applicationContext, null, false, "application-presentation")) {
                return true;
            }
        } else {
            i2 = i;
        }
        log("BlindSpotPresentation unavailable on #" + i2 + ": overlay=" + z3 + " candidates=" + listFpCollectCandidatePeerActivities.size());
        return false;
    }

    private static final boolean showPresentationOnDisplay$attempt(Context context, Display display, PluginRuntimeHost pluginRuntimeHost, String str, BlindSpotRenderSpec blindSpotRenderSpec, boolean z, boolean z2, long j, BlindSpotDewarpGlEngine blindSpotDewarpGlEngine, final int i, Context context2, Activity activity, boolean z3, String str2) {
        final BlindSpotDewarpGlEngine blindSpotDewarpGlEngine2;
        String str3;
        String str4;
        Object obj;
        String str5;
        String str6;
        Object obj2;
        Activity activity2;
        String simpleName;
        Class<?> cls;
        try {
            Result.Companion companion = Result.Companion;
            blindSpotDewarpGlEngine2 = blindSpotDewarpGlEngine;
            str3 = " via ";
            str4 = "BlindSpotPresentation shown on #";
            try {
                obj = Result.constructor-impl(new BlindSpotPresentation(context2, context, display, pluginRuntimeHost, z3, str, blindSpotRenderSpec, z, z2, j, null, null, blindSpotDewarpGlEngine2, 3072, null));
            } catch (Throwable th) {
                th = th;
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
        } catch (Throwable th2) {
            th = th2;
            blindSpotDewarpGlEngine2 = blindSpotDewarpGlEngine;
            str3 = " via ";
            str4 = "BlindSpotPresentation shown on #";
        }
        WeakReference<Activity> weakReference = null;
        if (Result.isFailure-impl(obj)) {
            obj = null;
        }
        final BlindSpotPresentation blindSpotPresentation = (BlindSpotPresentation) obj;
        if (blindSpotPresentation == null) {
            return false;
        }
        blindSpotPresentation.fpAssignOnBlankViewportAbort(new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda17
            public final Object invoke(Object obj3) {
                return BlindSpotController.showPresentationOnDisplay$attempt$lambda$48(blindSpotDewarpGlEngine2, blindSpotPresentation, i, (String) obj3);
            }
        });
        blindSpotPresentation.setOnDismissListener(new DialogInterface.OnDismissListener() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda18
            @Override // android.content.DialogInterface.OnDismissListener
            public final void onDismiss(DialogInterface dialogInterface) {
                BlindSpotController.showPresentationOnDisplay$attempt$lambda$49(blindSpotPresentation, i, dialogInterface);
            }
        });
        BlindSpotController blindSpotController = INSTANCE;
        try {
            Result.Companion companion3 = Result.Companion;
            blindSpotPresentation.show();
            if (blindSpotDewarpGlEngine2 != null) {
                followers.put(Integer.valueOf(i), blindSpotPresentation);
                activity2 = activity;
            } else {
                activePresentation = blindSpotPresentation;
                activePresentationDisplayId = i;
                activity2 = activity;
                if (!z3 && activity2 != null) {
                    weakReference = new WeakReference<>(activity2);
                }
                activePresentationOwnerRef = weakReference;
                activePresentationOverlayBacked = z3;
            }
            BlindSpotSide blindSpotSideFpFetchLiveSide = blindSpotRenderSpec.fpFetchLiveSide();
            if (activity2 == null || (cls = activity2.getClass()) == null || (simpleName = cls.getSimpleName()) == null) {
                simpleName = "overlay";
            }
            long jElapsedRealtime = SystemClock.elapsedRealtime() - j;
            boolean zFpVerifyKeepAliveLensFgsPrimed = blindSpotController.fpVerifyKeepAliveLensFgsPrimed(context);
            StringBuilder sb = new StringBuilder(str4);
            sb.append(i);
            str6 = str3;
            try {
                sb.append(str6);
                str5 = str2;
                try {
                    sb.append(str5);
                    sb.append(" (cam=");
                    sb.append(str);
                    sb.append(" side=");
                    sb.append(blindSpotSideFpFetchLiveSide);
                    sb.append(" owner=");
                    sb.append(simpleName);
                    sb.append(") windowMs=");
                    sb.append(jElapsedRealtime);
                    sb.append(" cameraFgs=");
                    sb.append(zFpVerifyKeepAliveLensFgsPrimed);
                    blindSpotController.log(sb.toString());
                    obj2 = Result.constructor-impl(true);
                } catch (Throwable th3) {
                    th = th3;
                    Result.Companion companion4 = Result.Companion;
                    obj2 = Result.constructor-impl(ResultKt.createFailure(th));
                }
            } catch (Throwable th4) {
                th = th4;
                str5 = str2;
            }
        } catch (Throwable th5) {
            th = th5;
            str5 = str2;
            str6 = str3;
        }
        Object obj3 = obj2;
        Throwable th6 = Result.exceptionOrNull-impl(obj3);
        if (th6 != null) {
            try {
                Result.Companion companion5 = Result.Companion;
                blindSpotPresentation.dismiss();
                Result.constructor-impl(Unit.INSTANCE);
            } catch (Throwable th7) {
                Result.Companion companion6 = Result.Companion;
                Result.constructor-impl(ResultKt.createFailure(th7));
            }
            INSTANCE.log("BlindSpotPresentation failed on #" + i + str6 + str5 + ": " + th6.getClass().getSimpleName() + ": " + th6.getMessage());
        }
        if (Result.isFailure-impl(obj3)) {
            obj3 = false;
        }
        return ((Boolean) obj3).booleanValue();
    }

    public static final Unit showPresentationOnDisplay$attempt$lambda$48(BlindSpotDewarpGlEngine blindSpotDewarpGlEngine, BlindSpotPresentation blindSpotPresentation, int i, String str) {
        Intrinsics.checkNotNullParameter(str, "reason");
        if (blindSpotDewarpGlEngine == null) {
            INSTANCE.fpProcessPresentationBlankAbort(blindSpotPresentation, str);
        } else {
            LinkedHashMap<Integer, BlindSpotPresentation> linkedHashMap = followers;
            if (linkedHashMap.get(Integer.valueOf(i)) == blindSpotPresentation) {
                linkedHashMap.remove(Integer.valueOf(i));
                blindSpotPresentation.fpOpDismissWithOptions(mirrorWindowKeptAlive);
                INSTANCE.log("Shared output unavailable on #" + i + ": " + str);
            }
        }
        return Unit.INSTANCE;
    }

    public static final void showPresentationOnDisplay$attempt$lambda$49(BlindSpotPresentation blindSpotPresentation, int i, DialogInterface dialogInterface) {
        if (activePresentation == blindSpotPresentation) {
            BlindSpotController blindSpotController = INSTANCE;
            blindSpotController.fpOpDismissPresentationOnly(mirrorWindowKeptAlive);
            blindSpotController.fpQueueDestSync();
        } else {
            LinkedHashMap<Integer, BlindSpotPresentation> linkedHashMap = followers;
            if (linkedHashMap.get(Integer.valueOf(i)) == blindSpotPresentation) {
                linkedHashMap.remove(Integer.valueOf(i));
                INSTANCE.fpQueueDestSync();
            }
        }
    }

    private final List<Activity> fpCollectCandidatePeerActivities(Activity activity) {
        ArrayList arrayList = new ArrayList(4);
        collectCandidateHostActivities$addIfAlive(arrayList, fpProbeFlipPeerActivity());
        WeakReference<Activity> weakReference = resumedHostActivityRef;
        Activity activity2 = null;
        collectCandidateHostActivities$addIfAlive(arrayList, weakReference != null ? weakReference.get() : null);
        collectCandidateHostActivities$addIfAlive(arrayList, activity);
        List<WeakReference<Activity>> list = liveHostActivities;
        CollectionsKt.removeAll(list, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda12
            public final Object invoke(Object obj) {
                return Boolean.valueOf(BlindSpotController.collectCandidateHostActivities$lambda$56((WeakReference) obj));
            }
        });
        Iterator it = CollectionsKt.asReversedMutable(list).iterator();
        while (it.hasNext()) {
            collectCandidateHostActivities$addIfAlive(arrayList, (Activity) ((WeakReference) it.next()).get());
        }
        if (arrayList.isEmpty()) {
            Activity activityFpLookupLiveActivityViaActivityWorker = fpLookupLiveActivityViaActivityWorker(null);
            if (activityFpLookupLiveActivityViaActivityWorker != null) {
                INSTANCE.fpMemoPeerActivity(activityFpLookupLiveActivityViaActivityWorker);
                activity2 = activityFpLookupLiveActivityViaActivityWorker;
            }
            collectCandidateHostActivities$addIfAlive(arrayList, activity2);
        }
        return arrayList;
    }

    private static final void collectCandidateHostActivities$addIfAlive(ArrayList<Activity> arrayList, Activity activity) {
        if (activity == null || activity.isFinishing() || activity.isDestroyed() || INSTANCE.fpVerifySubFlipActivity(activity)) {
            return;
        }
        ArrayList<Activity> arrayList2 = arrayList;
        if (!(arrayList2 instanceof Collection) || !arrayList2.isEmpty()) {
            Iterator<T> it = arrayList2.iterator();
            while (it.hasNext()) {
                if (((Activity) it.next()) == activity) {
                    return;
                }
            }
        }
        arrayList.add(activity);
    }

    public static final boolean collectCandidateHostActivities$lambda$56(WeakReference weakReference) {
        Intrinsics.checkNotNullParameter(weakReference, "it");
        Activity activity = (Activity) weakReference.get();
        return activity == null || activity.isFinishing() || activity.isDestroyed();
    }

    private final Activity fpProbeFlipPeerActivity() {
        Object obj;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            StreamingMirrorController streamingMirrorControllerStreamingMirror = PluginRegistry.INSTANCE.streamingMirror();
            if (streamingMirrorControllerStreamingMirror == null) {
                return null;
            }
            Object objInvoke = streamingMirrorControllerStreamingMirror.getClass().getMethod("currentPresentationHostActivity", null).invoke(streamingMirrorControllerStreamingMirror, null);
            Activity activity = objInvoke instanceof Activity ? (Activity) objInvoke : null;
            if (activity == null || activity.isFinishing() || activity.isDestroyed()) {
                activity = null;
            }
            obj = Result.constructor-impl(activity);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            obj = Result.constructor-impl(ResultKt.createFailure(th));
        }
        return (Activity) (Result.isFailure-impl(obj) ? null : obj);
    }

    private final Pair<String, BlindSpotRenderSpec> fpLocateActiveLensAndSpec(Context context) throws NoWhenBranchMatchedException {
        BlindSpotLiveState blindSpotLiveState = latestState;
        int i = WhenMappings.$EnumSwitchMapping$0[blindSpotLiveState.fpFetchLiveSide().ordinal()];
        boolean z = true;
        if (i != 1) {
            if (i != 2) {
                if (i == 3) {
                    return null;
                }
                throw new NoWhenBranchMatchedException();
            }
            z = false;
        }
        String strFpPullLensUid = BlindSpotPrefs.INSTANCE.fpPullLensUid(context, z);
        if (StringsKt.isBlank(strFpPullLensUid)) {
            return null;
        }
        return TuplesKt.to(strFpPullLensUid, new BlindSpotRenderSpec(blindSpotLiveState.fpFetchLiveSide(), BlindSpotPrefs.INSTANCE.fpPullFisheyeDewarp(context), blindSpotLiveState.fpFetchLowVelPipLive(), BlindSpotPrefs.INSTANCE.fpPullPresentLensLabels(context), BlindSpotPrefs.INSTANCE.fpPullDashFit169(context), blindSpotLiveState.fpFetchVelKmh(), blindSpotLiveState.fpFetchVelKnown(), BlindSpotPrefs.INSTANCE.fpPullSideCalibration(context, z), false, false, null, 1536, null));
    }

    private final boolean fpVerifyAnyOutLive() {
        WeakReference<MainDisplayOverlayHost> weakReference;
        MainDisplayOverlayHost mainDisplayOverlayHost;
        BlindSpotPresentation blindSpotPresentation = activePresentation;
        return (blindSpotPresentation != null && blindSpotPresentation.isShowing()) || !((weakReference = mainDisplayHostRef) == null || (mainDisplayOverlayHost = weakReference.get()) == null || !mainDisplayOverlayHost.isFloatingWindowShowing());
    }

    static /* synthetic */ void stopAllActiveOutputs$default(BlindSpotController blindSpotController, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        blindSpotController.fpHaltEveryLiveOutputs(z);
    }

    private final void fpHaltEveryLiveOutputs(boolean z) {
        MainDisplayOverlayHost mainDisplayOverlayHost;
        fpOpDismissPresentationOnly(z);
        WeakReference<MainDisplayOverlayHost> weakReference = mainDisplayHostRef;
        if (weakReference == null || (mainDisplayOverlayHost = weakReference.get()) == null) {
            return;
        }
        mainDisplayOverlayHost.collapseBlindSpotFloatingWindow();
    }

    private final void fpProcessPresentationBlankAbort(BlindSpotPresentation blindSpotPresentation, String str) {
        boolean z;
        if (activePresentation != blindSpotPresentation) {
            return;
        }
        if (Intrinsics.areEqual(str, "camera-unavailable")) {
            z = false;
        } else {
            Context context = blindSpotPresentation.getContext();
            Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
            if (fpVerifyKeepAliveLensFgsPrimed(context)) {
                z = false;
            } else {
                z = true;
            }
        }
        retryOnCameraReady = z;
        log("Aborting blank BlindSpotPresentation (" + str + "); restoring previous display state");
        fpDropUnroutableTurn(Intrinsics.areEqual(str, "first-frame-timeout"));
    }

    static /* synthetic */ void dismissPresentationOnly$default(BlindSpotController blindSpotController, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        blindSpotController.fpOpDismissPresentationOnly(z);
    }

    public final void fpOpDismissPresentationOnly(boolean z) {
        WeakReference<MainDisplayOverlayHost> weakReference;
        MainDisplayOverlayHost mainDisplayOverlayHost;
        BlindSpotPresentation blindSpotPresentation = activePresentation;
        if (blindSpotPresentation != null && (weakReference = mainDisplayHostRef) != null && (mainDisplayOverlayHost = weakReference.get()) != null) {
            mainDisplayOverlayHost.collapseBlindSpotFloatingWindow();
        }
        LinkedHashMap<Integer, BlindSpotPresentation> linkedHashMap = followers;
        Collection<BlindSpotPresentation> collectionValues = linkedHashMap.values();
        Intrinsics.checkNotNullExpressionValue(collectionValues, "<get-values>(...)");
        List<BlindSpotPresentation> list = CollectionsKt.toList(collectionValues);
        linkedHashMap.clear();
        for (BlindSpotPresentation blindSpotPresentation2 : list) {
            try {
                Result.Companion companion = Result.Companion;
                blindSpotPresentation2.fpOpDismissWithOptions(z);
                Result.constructor-impl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                Result.constructor-impl(ResultKt.createFailure(th));
            }
        }
        activePresentation = null;
        activePresentationDisplayId = -1;
        activePresentationOwnerRef = null;
        activePresentationOverlayBacked = false;
        if (blindSpotPresentation != null) {
            try {
                Result.Companion companion3 = Result.Companion;
                BlindSpotController blindSpotController = this;
                blindSpotPresentation.fpOpDismissWithOptions(z);
                Result.constructor-impl(Unit.INSTANCE);
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.Companion;
                Result.constructor-impl(ResultKt.createFailure(th2));
            }
        }
    }

    static /* synthetic */ boolean yieldStreamingMirrorLegacyIfRunning$default(BlindSpotController blindSpotController, Function0 function0, int i, Object obj) {
        if ((i & 1) != 0) {
            function0 = null;
        }
        return blindSpotController.fpYieldStreamingFlipLegacyIfRunning(function0);
    }

    private final boolean fpYieldStreamingFlipLegacyIfRunning(final Function0<Unit> function0) {
        Object obj;
        Object obj2;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            obj = Result.constructor-impl(PluginRegistry.INSTANCE.streamingMirror());
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            obj = Result.constructor-impl(ResultKt.createFailure(th));
        }
        if (Result.isFailure-impl(obj)) {
            obj = null;
        }
        StreamingMirrorController streamingMirrorController = (StreamingMirrorController) obj;
        if (streamingMirrorController == null) {
            return false;
        }
        try {
            Result.Companion companion3 = Result.Companion;
            BlindSpotController blindSpotController2 = this;
            obj2 = Result.constructor-impl(Boolean.valueOf(streamingMirrorController.isRunning()));
        } catch (Throwable th2) {
            Result.Companion companion4 = Result.Companion;
            obj2 = Result.constructor-impl(ResultKt.createFailure(th2));
        }
        if (Result.isFailure-impl(obj2)) {
            obj2 = false;
        }
        if (!((Boolean) obj2).booleanValue()) {
            return false;
        }
        final Ref.BooleanRef booleanRef = new Ref.BooleanRef();
        final Runnable runnable = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda29
            @Override // java.lang.Runnable
            public final void run() {
                BlindSpotController.yieldStreamingMirrorLegacyIfRunning$lambda$65(booleanRef, function0);
            }
        };
        if (fpAttemptSuspendFlipKeepViewport(streamingMirrorController, new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda30
            @Override // java.lang.Runnable
            public final void run() {
                BlindSpotController.yieldStreamingMirrorLegacyIfRunning$lambda$66(runnable, booleanRef, function0);
            }
        })) {
            yieldedStreamingMirror = true;
            mirrorWindowKeptAlive = true;
            log("Suspended mirror camera (kept backdrop window) for calibration");
            if (function0 != null) {
                mainHandler.postDelayed(runnable, MIRROR_HANDOFF_OPEN_FALLBACK_MS);
            }
            return true;
        }
        yieldedStreamingMirror = true;
        mirrorWindowKeptAlive = false;
        try {
            Result.Companion companion5 = Result.Companion;
            BlindSpotController blindSpotController3 = this;
            streamingMirrorController.stop(false);
            Result.constructor-impl(Unit.INSTANCE);
        } catch (Throwable th3) {
            Result.Companion companion6 = Result.Companion;
            Result.constructor-impl(ResultKt.createFailure(th3));
        }
        log("Yielded active streaming mirror for calibration");
        if (function0 != null) {
            mainHandler.postDelayed(runnable, MIRROR_YIELD_SETTLE_MS);
        }
        return true;
    }

    public static final void yieldStreamingMirrorLegacyIfRunning$lambda$65(Ref.BooleanRef booleanRef, Function0 function0) {
        if (booleanRef.element) {
            return;
        }
        booleanRef.element = true;
        if (function0 != null) {
            function0.invoke();
        }
    }

    public static final void yieldStreamingMirrorLegacyIfRunning$lambda$66(Runnable runnable, Ref.BooleanRef booleanRef, Function0 function0) {
        mainHandler.removeCallbacks(runnable);
        if (booleanRef.element) {
            return;
        }
        booleanRef.element = true;
        if (function0 != null) {
            function0.invoke();
        }
    }

    private final boolean fpAttemptSuspendFlipKeepViewport(Object obj, Runnable runnable) {
        Object obj2;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            Object objInvoke = obj.getClass().getMethod("suspendCameraKeepWindowForHandoff", Runnable.class).invoke(obj, runnable);
            obj2 = Result.constructor-impl(Boolean.valueOf(Intrinsics.areEqual(objInvoke instanceof Boolean ? (Boolean) objInvoke : null, true)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            obj2 = Result.constructor-impl(ResultKt.createFailure(th));
        }
        if (Result.isFailure-impl(obj2)) {
            obj2 = false;
        }
        return ((Boolean) obj2).booleanValue();
    }

    private final boolean fpAttemptContinueFlipKeepViewport(Object obj, Runnable runnable) {
        Object obj2;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            Object objInvoke = obj.getClass().getMethod("resumeCameraAfterHandoff", Runnable.class).invoke(obj, runnable);
            obj2 = Result.constructor-impl(Boolean.valueOf(Intrinsics.areEqual(objInvoke instanceof Boolean ? (Boolean) objInvoke : null, true)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            obj2 = Result.constructor-impl(ResultKt.createFailure(th));
        }
        if (Result.isFailure-impl(obj2)) {
            obj2 = false;
        }
        return ((Boolean) obj2).booleanValue();
    }

    private final void scheduleMirrorRestoreIfNeeded() {
        if ((yieldedStreamingMirror || mirrorWindowKeptAlive) && !calibrationActive && latestState.fpFetchLiveSide() == BlindSpotSide.NONE) {
            fpAbortQueuedFlipRecover();
            if (mirrorWindowKeptAlive) {
                restoreYieldedStreamingMirrorNowIfNeeded$default(this, false, 1, null);
                return;
            }
            Runnable runnable = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda2
                @Override // java.lang.Runnable
                public final void run() {
                    BlindSpotController.scheduleMirrorRestoreIfNeeded$lambda$70();
                }
            };
            pendingMirrorRestoreRunnable = runnable;
            mainHandler.postDelayed(runnable, MIRROR_RESTORE_DELAY_MS);
        }
    }

    public static final void scheduleMirrorRestoreIfNeeded$lambda$70() {
        BlindSpotController blindSpotController = INSTANCE;
        pendingMirrorRestoreRunnable = null;
        restoreYieldedStreamingMirrorNowIfNeeded$default(blindSpotController, false, 1, null);
    }

    static /* synthetic */ void restoreYieldedStreamingMirrorNowIfNeeded$default(BlindSpotController blindSpotController, boolean z, int i, Object obj) {
        if ((i & 1) != 0) {
            z = false;
        }
        blindSpotController.fpRecoverYieldedStreamingFlipNowIfNeeded(z);
    }

    private final void fpRecoverYieldedStreamingFlipNowIfNeeded(boolean z) {
        Object obj;
        if (yieldedStreamingMirror || mirrorWindowKeptAlive) {
            if (z || (!calibrationActive && latestState.fpFetchLiveSide() == BlindSpotSide.NONE)) {
                boolean z2 = mirrorWindowKeptAlive;
                yieldedStreamingMirror = false;
                mirrorWindowKeptAlive = false;
                try {
                    Result.Companion companion = Result.Companion;
                    BlindSpotController blindSpotController = this;
                    obj = Result.constructor-impl(PluginRegistry.INSTANCE.streamingMirror());
                } catch (Throwable th) {
                    Result.Companion companion2 = Result.Companion;
                    obj = Result.constructor-impl(ResultKt.createFailure(th));
                }
                if (Result.isFailure-impl(obj)) {
                    obj = null;
                }
                StreamingMirrorController streamingMirrorController = (StreamingMirrorController) obj;
                if (streamingMirrorController == null) {
                    return;
                }
                if (z2 && fpAttemptContinueFlipKeepViewport(streamingMirrorController, new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda13
                    @Override // java.lang.Runnable
                    public final void run() {
                        BlindSpotController.restoreYieldedStreamingMirrorNowIfNeeded$lambda$72();
                    }
                })) {
                    log("Restored streaming mirror seamlessly on kept Presentation");
                    return;
                }
                Activity activityPickLiveHostActivity$default = pickLiveHostActivity$default(this, null, 1, null);
                if (activityPickLiveHostActivity$default == null) {
                    return;
                }
                try {
                    Result.Companion companion3 = Result.Companion;
                    BlindSpotController blindSpotController2 = this;
                    streamingMirrorController.ensureStartedIfEnabled(activityPickLiveHostActivity$default, 0L);
                    log("Restored streaming mirror after blind-spot ended");
                    Result.constructor-impl(Unit.INSTANCE);
                } catch (Throwable th2) {
                    Result.Companion companion4 = Result.Companion;
                    Result.constructor-impl(ResultKt.createFailure(th2));
                }
            }
        }
    }

    public static final void targetRefresh$lambda$74() {
        if (calibrationActive || runtimeHost == null) {
            return;
        }
        INSTANCE.fpReconcileLiveDestNow();
    }

    public final void fpQueueDestSync() {
        Handler handler = mainHandler;
        Runnable runnable = targetRefresh;
        handler.removeCallbacks(runnable);
        handler.postDelayed(runnable, 160L);
    }

    private final void registerDisplayWatcher(final Context app) {
        if (displayListener != null) {
            return;
        }
        Object systemService = app.getSystemService("display");
        DisplayManager displayManager = systemService instanceof DisplayManager ? (DisplayManager) systemService : null;
        if (displayManager == null) {
            return;
        }
        DisplayManager.DisplayListener displayListener2 = new DisplayManager.DisplayListener() { // from class: com.zcplay.ext.blindspot.BlindSpotController$registerDisplayWatcher$listener$1
            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayAdded(int displayId) {
                BlindSpotDeviceScanner.INSTANCE.invalidateCache();
                BlindSpotController.INSTANCE.fpQueueDestSync();
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayRemoved(int displayId) {
                BlindSpotDeviceScanner.INSTANCE.invalidateCache();
                BlindSpotHudCalibrationDialog blindSpotHudCalibrationDialogFpFetchHudEditor = BlindSpotController.INSTANCE.fpFetchHudEditor();
                if (blindSpotHudCalibrationDialogFpFetchHudEditor != null) {
                    if (blindSpotHudCalibrationDialogFpFetchHudEditor.getTarget().getDisplayId() != displayId) {
                        blindSpotHudCalibrationDialogFpFetchHudEditor = null;
                    }
                    if (blindSpotHudCalibrationDialogFpFetchHudEditor != null) {
                        blindSpotHudCalibrationDialogFpFetchHudEditor.fpShutEditor();
                    }
                }
                if (displayId == BlindSpotController.activePresentationDisplayId) {
                    BlindSpotController.INSTANCE.fpOpDismissPresentationOnly(BlindSpotController.mirrorWindowKeptAlive);
                } else {
                    BlindSpotController.BlindSpotPresentation blindSpotPresentation = (BlindSpotController.BlindSpotPresentation) BlindSpotController.followers.remove(Integer.valueOf(displayId));
                    if (blindSpotPresentation != null) {
                        blindSpotPresentation.fpOpDismissWithOptions(BlindSpotController.mirrorWindowKeptAlive);
                    }
                }
                BlindSpotController.INSTANCE.fpQueueDestSync();
            }

            @Override // android.hardware.display.DisplayManager.DisplayListener
            public void onDisplayChanged(int displayId) {
                BlindSpotDeviceScanner.INSTANCE.invalidateCache();
                if (displayId <= 0 || BlindSpotController.latestState.fpFetchLiveSide() == BlindSpotSide.NONE || displayId == BlindSpotController.activePresentationDisplayId || BlindSpotController.followers.containsKey(Integer.valueOf(displayId)) || !BlindSpotPrefs.INSTANCE.fpPanelIds(app, CollectionsKt.emptyList()).contains(Integer.valueOf(displayId))) {
                    return;
                }
                BlindSpotController.INSTANCE.fpQueueDestSync();
            }
        };
        displayListener = displayListener2;
        registeredDisplayManager = displayManager;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            displayManager.registerDisplayListener(displayListener2, mainHandler);
            Result.constructor-impl(Unit.INSTANCE);
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            Result.constructor-impl(ResultKt.createFailure(th));
        }
    }

    private final void unregisterDisplayWatcher() {
        DisplayManager.DisplayListener displayListener2 = displayListener;
        if (displayListener2 == null) {
            return;
        }
        DisplayManager displayManager = registeredDisplayManager;
        displayListener = null;
        registeredDisplayManager = null;
        if (displayManager != null) {
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotController blindSpotController = this;
                displayManager.unregisterDisplayListener(displayListener2);
                Result.constructor-impl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                Result.constructor-impl(ResultKt.createFailure(th));
            }
        }
    }

    private final List<Integer> fpActiveTargets(Context context) {
        MainDisplayOverlayHost mainDisplayOverlayHost;
        boolean z = false;
        List listListSecondaryDisplays$default = BlindSpotDeviceScanner.listSecondaryDisplays$default(BlindSpotDeviceScanner.INSTANCE, context, false, 2, null);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listListSecondaryDisplays$default, 10));
        Iterator it = listListSecondaryDisplays$default.iterator();
        while (it.hasNext()) {
            arrayList.add(Integer.valueOf(((BlindSpotDisplayOption) it.next()).getDisplayId()));
        }
        ArrayList arrayList2 = arrayList;
        Set<Integer> setFpPanelIds = BlindSpotPrefs.INSTANCE.fpPanelIds(context, arrayList2);
        WeakReference<MainDisplayOverlayHost> weakReference = mainDisplayHostRef;
        if (weakReference != null && (mainDisplayOverlayHost = weakReference.get()) != null && mainDisplayOverlayHost.isReadyForBlindSpot()) {
            z = true;
        }
        return BlindSpotControllerKt.fpSideZoneTargets(setFpPanelIds, arrayList2, z, activePresentationDisplayId);
    }

    private final boolean fpVerifyModPeerSvcRunningForSideZone() {
        Object obj;
        if (!hostServiceLookupDone) {
            synchronized (this) {
                if (!hostServiceLookupDone) {
                    try {
                        Result.Companion companion = Result.Companion;
                        Object obj2 = Class.forName("com.zcplay.shell.runtime.PluginHostService").getField("Companion").get(null);
                        if (obj2 != null) {
                            hostServiceCompanionObj = obj2;
                            hostServiceIsRunningMethod = obj2.getClass().getMethod("isRunningFor", String.class);
                        }
                        Result.constructor-impl(Unit.INSTANCE);
                    } catch (Throwable th) {
                        Result.Companion companion2 = Result.Companion;
                        Result.constructor-impl(ResultKt.createFailure(th));
                    }
                    hostServiceLookupDone = true;
                }
                Unit unit = Unit.INSTANCE;
            }
        }
        Object obj3 = hostServiceCompanionObj;
        Method method = hostServiceIsRunningMethod;
        if (obj3 != null && method != null) {
            try {
                Result.Companion companion3 = Result.Companion;
                BlindSpotController blindSpotController = this;
                Object objInvoke = method.invoke(obj3, BlindSpotExtensionPlugin.EXTENSION_ID);
                obj = Result.constructor-impl(Boolean.valueOf(Intrinsics.areEqual(objInvoke instanceof Boolean ? (Boolean) objInvoke : null, true)));
            } catch (Throwable th2) {
                Result.Companion companion4 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th2));
            }
            Boolean boolValueOf = Boolean.valueOf(keepAliveDelegateAlive);
            if (Result.isFailure-impl(obj)) {
                obj = boolValueOf;
            }
            return ((Boolean) obj).booleanValue();
        }
        return keepAliveDelegateAlive;
    }

    public final boolean fpVerifyKeepAliveLensFgsPrimed(Context context) {
        WeakReference<Service> weakReference;
        Service service;
        Object obj;
        if (!keepAliveDelegateAlive || !fpVerifyModPeerSvcRunningForSideZone() || !BlindSpotDeviceScanner.INSTANCE.hasCameraPermission(context)) {
            return false;
        }
        if (Build.VERSION.SDK_INT < 29) {
            return true;
        }
        if (keepAliveHasCameraType && (weakReference = activeKeepAliveServiceRef) != null && (service = weakReference.get()) != null) {
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotController blindSpotController = this;
                obj = Result.constructor-impl(Integer.valueOf(service.getForegroundServiceType()));
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            if (Result.isFailure-impl(obj)) {
                obj = 0;
            }
            if ((((Number) obj).intValue() & 64) != 0) {
                return true;
            }
        }
        return false;
    }

    public final void fpReconcileKeepAliveSvcPolicy(PluginRuntimeHost pluginRuntimeHost, String str) {
        Context applicationContext = pluginRuntimeHost.getApplicationContext();
        Object obj = null;
        List listListSecondaryDisplays$default = BlindSpotDeviceScanner.listSecondaryDisplays$default(BlindSpotDeviceScanner.INSTANCE, applicationContext, false, 2, null);
        ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listListSecondaryDisplays$default, 10));
        Iterator it = listListSecondaryDisplays$default.iterator();
        while (it.hasNext()) {
            arrayList.add(Integer.valueOf(((BlindSpotDisplayOption) it.next()).getDisplayId()));
        }
        boolean zLoadEnabled = BlindSpotPrefs.INSTANCE.loadEnabled(applicationContext);
        boolean zHasCameraPermission = BlindSpotDeviceScanner.INSTANCE.hasCameraPermission(applicationContext);
        String strFpPullLhLensUid = BlindSpotPrefs.INSTANCE.fpPullLhLensUid(applicationContext);
        String strFpPullRhLensUid = BlindSpotPrefs.INSTANCE.fpPullRhLensUid(applicationContext);
        for (Object obj2 : BlindSpotPrefs.INSTANCE.fpPanelIds(applicationContext, arrayList)) {
            if (((Number) obj2).intValue() > 0) {
                obj = obj2;
                break;
            }
        }
        Integer num = (Integer) obj;
        if (BlindSpotControllerKt.fpShouldHoldSideZoneLensKeepAlive(zLoadEnabled, zHasCameraPermission, strFpPullLhLensUid, strFpPullRhLensUid, num != null ? num.intValue() : 0)) {
            if (Intrinsics.areEqual(str, "activity-resumed") && !fpVerifyKeepAliveLensFgsPrimed(applicationContext)) {
                nextRequestMs = 0L;
            }
            fpGuardKeepAliveSvcIfNeeded(pluginRuntimeHost, str);
            return;
        }
        if (calibrationActive) {
            return;
        }
        fpHaltKeepAliveSvcIfNeeded(str);
    }

    public static final void checkService$lambda$84() {
        BlindSpotController blindSpotController = INSTANCE;
        checkingService = false;
        PluginRuntimeHost pluginRuntimeHost = runtimeHost;
        if (pluginRuntimeHost == null || calibrationActive || signalMonitor == null) {
            return;
        }
        if (blindSpotController.fpVerifyKeepAliveLensFgsPrimed(pluginRuntimeHost.getApplicationContext())) {
            serviceRetries = 0;
            blindSpotController.fpQueueSvcAudit(15000L);
            return;
        }
        int i = serviceRetries;
        if (i < 2) {
            serviceRetries = i + 1;
            blindSpotController.fpReconcileKeepAliveSvcPolicy(pluginRuntimeHost, "service-check");
        }
    }

    public final void fpQueueSvcAudit(long j) {
        if (checkingService) {
            return;
        }
        checkingService = true;
        mainHandler.postDelayed(checkService, j);
    }

    public final void fpAbortSvcAudit() {
        mainHandler.removeCallbacks(checkService);
        checkingService = false;
        serviceRetries = 0;
    }

    private final void fpGuardKeepAliveSvcIfNeeded(PluginRuntimeHost pluginRuntimeHost, String str) {
        Object obj;
        if (calibrationActive) {
            return;
        }
        if (fpVerifyKeepAliveLensFgsPrimed(pluginRuntimeHost.getApplicationContext())) {
            fpQueueSvcAudit(15000L);
            return;
        }
        long jElapsedRealtime = SystemClock.elapsedRealtime();
        long j = nextRequestMs;
        if (jElapsedRealtime < j) {
            fpQueueSvcAudit((j - jElapsedRealtime) + 100);
            return;
        }
        nextRequestMs = jElapsedRealtime + BlindSpotStateMachine.HAZARD_HOLD_LOCK_MS;
        if (!Intrinsics.areEqual(str, "service-check")) {
            fpAbortSvcAudit();
        }
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            obj = Result.constructor-impl(Boolean.valueOf(PluginRuntimeHost.startPluginForegroundService$default(pluginRuntimeHost, BlindSpotExtensionPlugin.EXTENSION_ID, ACTION_KEEP_ALIVE, (Bundle) null, 4, (Object) null)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            obj = Result.constructor-impl(ResultKt.createFailure(th));
        }
        Throwable th2 = Result.exceptionOrNull-impl(obj);
        if (th2 != null) {
            INSTANCE.log("Keep-alive FGS request threw (" + str + "): " + th2.getClass().getSimpleName() + ": " + th2.getMessage());
        }
        if (Result.isFailure-impl(obj)) {
            obj = false;
        }
        boolean zBooleanValue = ((Boolean) obj).booleanValue();
        pendingStart = zBooleanValue;
        if (zBooleanValue) {
            fpQueueSvcAudit(1500L);
            log("Keep-alive FGS requested (" + str + ")");
            return;
        }
        log("Keep-alive FGS start rejected (" + str + "); will retry when app returns to foreground");
    }

    static /* synthetic */ void stopKeepAliveServiceIfNeeded$default(BlindSpotController blindSpotController, String str, int i, Object obj) {
        if ((i & 1) != 0) {
            str = "disabled";
        }
        blindSpotController.fpHaltKeepAliveSvcIfNeeded(str);
    }

    public final void fpHaltKeepAliveSvcIfNeeded(String str) {
        Object obj;
        fpAbortSvcAudit();
        nextRequestMs = 0L;
        boolean z = pendingStart || keepAliveDelegateAlive || fpVerifyModPeerSvcRunningForSideZone();
        pendingStart = false;
        keepAliveDelegateAlive = false;
        keepAliveHasCameraType = false;
        activeKeepAliveServiceRef = null;
        if (z) {
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotController blindSpotController = this;
                PluginRuntimeHost pluginRuntimeHost = runtimeHost;
                obj = Result.constructor-impl(pluginRuntimeHost != null ? Boolean.valueOf(pluginRuntimeHost.stopPluginService(BlindSpotExtensionPlugin.EXTENSION_ID)) : null);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            if (Result.isFailure-impl(obj)) {
                obj = false;
            }
            log("Keep-alive FGS stop requested (" + str + ", sent=" + ((Boolean) obj) + ")");
        }
    }

    private final void fpAbortQueuedTasks() {
        Handler handler = mainHandler;
        handler.removeCallbacks(targetRefresh);
        fpAbortSvcAudit();
        Runnable runnable = pendingConfigRefreshRunnable;
        if (runnable != null) {
            handler.removeCallbacks(runnable);
        }
        pendingConfigRefreshRunnable = null;
        fpAbortQueuedEnterAfterYield();
        fpAbortQueuedFlipRecover();
        fpAbortQueuedExitDismiss();
    }

    private final void fpAbortQueuedEnterAfterYield() {
        Runnable runnable = pendingOpenAfterYieldRunnable;
        if (runnable != null) {
            mainHandler.removeCallbacks(runnable);
        }
        pendingOpenAfterYieldRunnable = null;
    }

    private final void fpAbortQueuedFlipRecover() {
        Runnable runnable = pendingMirrorRestoreRunnable;
        if (runnable != null) {
            mainHandler.removeCallbacks(runnable);
        }
        pendingMirrorRestoreRunnable = null;
    }

    private final void fpAbortQueuedExitDismiss() {
        Runnable runnable = pendingExitDismissRunnable;
        if (runnable != null) {
            mainHandler.removeCallbacks(runnable);
        }
        pendingExitDismissRunnable = null;
    }

    static /* synthetic */ Activity pickLiveHostActivity$default(BlindSpotController blindSpotController, Activity activity, int i, Object obj) {
        if ((i & 1) != 0) {
            activity = null;
        }
        return blindSpotController.pickLiveHostActivity(activity);
    }

    private final Activity pickLiveHostActivity(Activity excluding) {
        Object next;
        List<WeakReference<Activity>> list = liveHostActivities;
        CollectionsKt.removeAll(list, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$$ExternalSyntheticLambda19
            public final Object invoke(Object obj) {
                return Boolean.valueOf(BlindSpotController.pickLiveHostActivity$lambda$92((WeakReference) obj));
            }
        });
        List listAsReversedMutable = CollectionsKt.asReversedMutable(list);
        ArrayList arrayList = new ArrayList();
        Iterator it = listAsReversedMutable.iterator();
        while (it.hasNext()) {
            Activity activity = (Activity) ((WeakReference) it.next()).get();
            if (activity != null) {
                arrayList.add(activity);
            }
        }
        Iterator it2 = arrayList.iterator();
        while (true) {
            if (!it2.hasNext()) {
                next = null;
                break;
            }
            next = it2.next();
            Activity activity2 = (Activity) next;
            if (activity2 != excluding && !activity2.isFinishing() && !activity2.isDestroyed()) {
                break;
            }
        }
        Activity activity3 = (Activity) next;
        if (activity3 != null) {
            return activity3;
        }
        Activity activityFpLookupLiveActivityViaActivityWorker = fpLookupLiveActivityViaActivityWorker(excluding);
        if (activityFpLookupLiveActivityViaActivityWorker == null) {
            return null;
        }
        INSTANCE.fpMemoPeerActivity(activityFpLookupLiveActivityViaActivityWorker);
        return activityFpLookupLiveActivityViaActivityWorker;
    }

    public static final boolean pickLiveHostActivity$lambda$92(WeakReference weakReference) {
        Intrinsics.checkNotNullParameter(weakReference, "it");
        Activity activity = (Activity) weakReference.get();
        return activity == null || activity.isFinishing() || activity.isDestroyed();
    }

    private final Activity fpLookupLiveActivityViaActivityWorker(Activity activity) {
        Object obj;
        Object obj2;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            Class<?> cls = Class.forName("android.app.ActivityThread");
            Object objInvoke = cls.getMethod("currentActivityThread", null).invoke(null, null);
            if (objInvoke == null) {
                return null;
            }
            Field declaredField = cls.getDeclaredField("mActivities");
            declaredField.setAccessible(true);
            Object obj3 = declaredField.get(objInvoke);
            Map map = obj3 instanceof Map ? (Map) obj3 : null;
            if (map == null) {
                return null;
            }
            Activity activity2 = null;
            for (Object obj4 : map.values()) {
                if (obj4 != null) {
                    Field declaredField2 = obj4.getClass().getDeclaredField("activity");
                    declaredField2.setAccessible(true);
                    Object obj5 = declaredField2.get(obj4);
                    Activity activity3 = obj5 instanceof Activity ? (Activity) obj5 : null;
                    if (activity3 != null && activity3 != activity && !activity3.isFinishing() && !activity3.isDestroyed()) {
                        try {
                            Result.Companion companion2 = Result.Companion;
                            Field declaredField3 = obj4.getClass().getDeclaredField("paused");
                            declaredField3.setAccessible(true);
                            obj2 = Result.constructor-impl(declaredField3);
                        } catch (Throwable th) {
                            Result.Companion companion3 = Result.Companion;
                            obj2 = Result.constructor-impl(ResultKt.createFailure(th));
                        }
                        if (Result.isFailure-impl(obj2)) {
                            obj2 = null;
                        }
                        Field field = (Field) obj2;
                        Object obj6 = field != null ? field.get(obj4) : null;
                        Boolean bool = obj6 instanceof Boolean ? (Boolean) obj6 : null;
                        if (!(bool != null ? bool.booleanValue() : true)) {
                            return activity3;
                        }
                        if (activity2 == null) {
                            activity2 = activity3;
                        }
                    }
                }
            }
            obj = Result.constructor-impl(activity2);
            return (Activity) (Result.isFailure-impl(obj) ? null : obj);
        } catch (Throwable th2) {
            Result.Companion companion4 = Result.Companion;
            obj = Result.constructor-impl(ResultKt.createFailure(th2));
        }
    }

    private final boolean hasOverlayPermission(Context context) {
        Object obj;
        try {
            Result.Companion companion = Result.Companion;
            BlindSpotController blindSpotController = this;
            Context applicationContext = context.getApplicationContext();
            if (applicationContext != null) {
                context = applicationContext;
            }
            obj = Result.constructor-impl(Boolean.valueOf(Settings.canDrawOverlays(context)));
        } catch (Throwable th) {
            Result.Companion companion2 = Result.Companion;
            obj = Result.constructor-impl(ResultKt.createFailure(th));
        }
        if (Result.isFailure-impl(obj)) {
            obj = false;
        }
        return ((Boolean) obj).booleanValue();
    }

    public final void log(String msg) {
        BlindSpotDiagLog.INSTANCE.i(runtimeHost, TAG, msg);
    }

    @Metadata(d1 = {"\u0000\u0094\u0001\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u000b\n\u0002\u0018\u0002\n\u0002\b\u0006\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0010\u0007\n\u0002\b\u0007\b\u0000\u0018\u00002\u00020\u0001B\u0091\u0001\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003\u0012\u0006\u0010\u0005\u001a\u00020\u0006\u0012\b\u0010\u0007\u001a\u0004\u0018\u00010\b\u0012\u0006\u0010\t\u001a\u00020\n\u0012\u0006\u0010\u000b\u001a\u00020\f\u0012\u0006\u0010\r\u001a\u00020\u000e\u0012\b\b\u0002\u0010\u000f\u001a\u00020\n\u0012\b\b\u0002\u0010\u0010\u001a\u00020\n\u0012\b\b\u0002\u0010\u0011\u001a\u00020\u0012\u0012\n\b\u0002\u0010\u0013\u001a\u0004\u0018\u00010\u0014\u0012\u0018\b\u0002\u0010\u0015\u001a\u0012\u0012\u0006\u0012\u0004\u0018\u00010\f\u0012\u0004\u0012\u00020\u0017\u0018\u00010\u0016\u0012\n\b\u0002\u0010\u0018\u001a\u0004\u0018\u00010\u0019¢\u0006\u0004\b\u001a\u0010\u001bJ\u0010\u0010*\u001a\u00020\u000e2\u0006\u0010+\u001a\u00020\u000eH\u0002J\u0012\u00101\u001a\u00020\u00172\b\u00102\u001a\u0004\u0018\u000103H\u0014J\b\u00104\u001a\u00020\u0017H\u0014J\b\u00105\u001a\u00020\u0017H\u0014J\u0016\u00106\u001a\u00020\u00172\u0006\u00107\u001a\u00020\f2\u0006\u0010+\u001a\u00020\u000eJ\u000e\u00108\u001a\u00020\u00172\u0006\u00109\u001a\u00020:J\u000e\u0010;\u001a\u00020\u00172\u0006\u0010<\u001a\u00020\u0014J\"\u0010=\u001a\u00020\u00172\u0006\u0010>\u001a\u00020?2\u0012\u0010@\u001a\u000e\u0012\u0004\u0012\u00020\n\u0012\u0004\u0012\u00020\u00170\u0016J\u000e\u0010A\u001a\u00020\u00172\u0006\u0010B\u001a\u00020\nJ\u0014\u0010C\u001a\u00020\u00172\f\u0010D\u001a\b\u0012\u0004\u0012\u00020\u00170EJ\u000e\u0010F\u001a\u00020\u00172\u0006\u0010G\u001a\u00020\nJ\u0006\u0010H\u001a\u00020\u0017J\u0016\u0010I\u001a\u00020\u00172\u0006\u0010J\u001a\u00020K2\u0006\u0010L\u001a\u00020\nJ\u0014\u0010M\u001a\u00020\u00172\f\u0010N\u001a\b\u0012\u0004\u0012\u00020\u00170EJ\u000e\u0010O\u001a\u00020\u00172\u0006\u0010P\u001a\u00020\nJ\b\u0010Q\u001a\u00020\u0017H\u0016R\u000e\u0010\u0004\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0007\u001a\u0004\u0018\u00010\bX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\t\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000b\u001a\u00020\fX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u000f\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0010\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R\u000e\u0010\u0011\u001a\u00020\u0012X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0013\u001a\u0004\u0018\u00010\u0014X\u0082\u0004¢\u0006\u0002\n\u0000R\u001e\u0010\u0015\u001a\u0012\u0012\u0006\u0012\u0004\u0018\u00010\f\u0012\u0004\u0012\u00020\u0017\u0018\u00010\u0016X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u0018\u001a\u0004\u0018\u00010\u0019X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010\u001c\u001a\u0004\u0018\u00010\u001dX\u0082\u000e¢\u0006\u0002\n\u0000R\u0013\u0010\u001e\u001a\u0004\u0018\u00010\u00198F¢\u0006\u0006\u001a\u0004\b\u001f\u0010 R\u000e\u0010!\u001a\u00020\fX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010\"\u001a\u00020#X\u0082\u0004¢\u0006\u0002\n\u0000R\u0010\u0010$\u001a\u0004\u0018\u00010%X\u0082\u000e¢\u0006\u0002\n\u0000R\u0010\u0010&\u001a\u0004\u0018\u00010'X\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010(\u001a\u00020\nX\u0082\u000e¢\u0006\u0002\n\u0000R\u000e\u0010)\u001a\u00020\nX\u0082\u0004¢\u0006\u0002\n\u0000R(\u0010,\u001a\u0010\u0012\u0004\u0012\u00020\f\u0012\u0004\u0012\u00020\u0017\u0018\u00010\u0016X\u0086\u000e¢\u0006\u000e\n\u0000\u001a\u0004\b-\u0010.\"\u0004\b/\u00100¨\u0006R"}, d2 = {"Lcom/zcplay/ext/blindspot/BlindSpotController$BlindSpotPresentation;", "Landroid/app/Presentation;", "context", "Landroid/content/Context;", "appContext", "display", "Landroid/view/Display;", "host", "Lcom/zcplay/plugin/sdk/PluginRuntimeHost;", "overlayWindow", "", "initialCameraId", "", "initialSpec", "Lcom/zcplay/ext/blindspot/BlindSpotRenderSpec;", "initialDeferCameraOpen", "initialMirrorHandoffInFlight", "triggerAtMs", "", "draftFrame", "Lcom/zcplay/ext/blindspot/BlindSpotViewportRect;", "previewStatus", "Lkotlin/Function1;", "", "sharedSource", "Lcom/zcplay/ext/blindspot/BlindSpotDewarpGlEngine;", "<init>", "(Landroid/content/Context;Landroid/content/Context;Landroid/view/Display;Lcom/zcplay/plugin/sdk/PluginRuntimeHost;ZLjava/lang/String;Lcom/zcplay/ext/blindspot/BlindSpotRenderSpec;ZZJLcom/zcplay/ext/blindspot/BlindSpotViewportRect;Lkotlin/jvm/functions/Function1;Lcom/zcplay/ext/blindspot/BlindSpotDewarpGlEngine;)V", "stageView", "Lcom/zcplay/ext/blindspot/BlindSpotStageView;", "renderer", "getRenderer", "()Lcom/zcplay/ext/blindspot/BlindSpotDewarpGlEngine;", "lens", "sharedDeadline", "Ljava/lang/Runnable;", "hudLayout", "Lcom/zcplay/ext/blindspot/BlindSpotHudProjectionLayout;", "cameraController", "Lcom/zcplay/ext/blindspot/BlindSpotCameraController;", "claimedDimProjection", "hudProjection", "forDisplay", "spec", "onBlankWindowAbort", "getOnBlankWindowAbort", "()Lkotlin/jvm/functions/Function1;", "setOnBlankWindowAbort", "(Lkotlin/jvm/functions/Function1;)V", "onCreate", "savedInstanceState", "Landroid/os/Bundle;", "onStart", "onStop", "startOrUpdate", "cameraId", "previewTone", "tone", "Lcom/zcplay/ext/blindspot/HudTone;", "previewBounds", "rect", "previewImage", "target", "Landroid/graphics/Bitmap;", "ready", "previewPlaceholder", "visible", "stopPreview", "released", "Lkotlin/Function0;", "prepareMirrorHandoff", "defer", "notifyMirrorCameraReleased", "updateHudSpeedOnly", "speedKmh", "", "speedKnown", "pauseCameraForHandoff", "onReleased", "dismissWithOptions", "suppressDimRelease", "dismiss", BlindSpotExtensionPlugin.MODULE_ID}, k = 1, mv = {2, 2, 0}, xi = 48)
    public static final class BlindSpotPresentation extends Presentation {
        private final Context appContext;
        private BlindSpotCameraController cameraController;
        private boolean claimedDimProjection;
        private final BlindSpotViewportRect draftFrame;
        private final PluginRuntimeHost host;
        private BlindSpotHudProjectionLayout hudLayout;
        private final boolean hudProjection;
        private final String initialCameraId;
        private final boolean initialDeferCameraOpen;
        private final boolean initialMirrorHandoffInFlight;
        private final BlindSpotRenderSpec initialSpec;
        private String lens;
        private Function1<? super String, Unit> onBlankWindowAbort;
        private final boolean overlayWindow;
        private final Function1<String, Unit> previewStatus;
        private final Runnable sharedDeadline;
        private final BlindSpotDewarpGlEngine sharedSource;
        private BlindSpotStageView stageView;
        private final long triggerAtMs;

        public /* synthetic */ BlindSpotPresentation(Context context, Context context2, Display display, PluginRuntimeHost pluginRuntimeHost, boolean z, String str, BlindSpotRenderSpec blindSpotRenderSpec, boolean z2, boolean z3, long j, BlindSpotViewportRect blindSpotViewportRect, Function1 function1, BlindSpotDewarpGlEngine blindSpotDewarpGlEngine, int i, DefaultConstructorMarker defaultConstructorMarker) {
            this(context, context2, display, pluginRuntimeHost, z, str, blindSpotRenderSpec, (i & 128) != 0 ? false : z2, (i & 256) != 0 ? false : z3, (i & 512) != 0 ? SystemClock.elapsedRealtime() : j, (i & 1024) != 0 ? null : blindSpotViewportRect, (i & 2048) != 0 ? null : function1, (i & 4096) != 0 ? null : blindSpotDewarpGlEngine);
        }

        public BlindSpotPresentation(Context context, Context context2, Display display, PluginRuntimeHost pluginRuntimeHost, boolean z, String str, BlindSpotRenderSpec blindSpotRenderSpec, boolean z2, boolean z3, long j, BlindSpotViewportRect blindSpotViewportRect, Function1<? super String, Unit> function1, BlindSpotDewarpGlEngine blindSpotDewarpGlEngine) {
            Object obj;
            super(context, display);
            Intrinsics.checkNotNullParameter(context, "context");
            Intrinsics.checkNotNullParameter(context2, "appContext");
            Intrinsics.checkNotNullParameter(display, "display");
            Intrinsics.checkNotNullParameter(str, "initialCameraId");
            Intrinsics.checkNotNullParameter(blindSpotRenderSpec, "initialSpec");
            this.appContext = context2;
            this.host = pluginRuntimeHost;
            this.overlayWindow = z;
            this.initialCameraId = str;
            this.initialSpec = blindSpotRenderSpec;
            this.initialDeferCameraOpen = z2;
            this.initialMirrorHandoffInFlight = z3;
            this.triggerAtMs = j;
            this.draftFrame = blindSpotViewportRect;
            this.previewStatus = function1;
            this.sharedSource = blindSpotDewarpGlEngine;
            this.lens = str;
            this.sharedDeadline = new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda3
                @Override // java.lang.Runnable
                public final void run() {
                    BlindSpotController.BlindSpotPresentation.sharedDeadline$lambda$0(this.f$0);
                }
            };
            try {
                Result.Companion companion = Result.Companion;
                obj = Result.constructor-impl(display.getMode());
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            Display.Mode mode = (Display.Mode) (Result.isFailure-impl(obj) ? null : obj);
            DisplayMetrics displayMetrics = getContext().getResources().getDisplayMetrics();
            int displayId = display.getDisplayId();
            int physicalWidth = mode != null ? mode.getPhysicalWidth() : displayMetrics.widthPixels;
            int physicalHeight = mode != null ? mode.getPhysicalHeight() : displayMetrics.heightPixels;
            String name = display.getName();
            this.hudProjection = BlindSpotHudProjectionLayoutKt.fpUsesSideZoneHudProjection(displayId, physicalWidth, physicalHeight, name == null ? "" : name, BlindSpotPrefs.INSTANCE.fpPullPanelNote(this.appContext, display.getDisplayId()));
        }

        public final BlindSpotDewarpGlEngine getRenderer() {
            BlindSpotStageView blindSpotStageView = this.stageView;
            if (blindSpotStageView != null) {
                return blindSpotStageView.getRenderer();
            }
            return null;
        }

        public static final void sharedDeadline$lambda$0(BlindSpotPresentation blindSpotPresentation) {
            Function1<? super String, Unit> function1;
            if (!blindSpotPresentation.isShowing() || blindSpotPresentation.sharedSource == null || (function1 = blindSpotPresentation.onBlankWindowAbort) == null) {
                return;
            }
            function1.invoke("shared-frame-timeout");
        }

        private final BlindSpotRenderSpec fpForPanel(BlindSpotRenderSpec blindSpotRenderSpec) {
            if (this.hudProjection) {
                return BlindSpotRenderSpec.copy$default(blindSpotRenderSpec, null, false, false, false, false, 0.0f, false, null, false, true, this.draftFrame != null ? blindSpotRenderSpec.fpFetchHudTone() : BlindSpotPrefs.INSTANCE.hudTone(this.appContext), 495, null);
            }
            return blindSpotRenderSpec;
        }

        public final void fpAssignOnBlankViewportAbort(Function1<? super String, Unit> function1) {
            this.onBlankWindowAbort = function1;
        }

        public final Function1<String, Unit> fpFetchOnBlankViewportAbort() {
            return this.onBlankWindowAbort;
        }

        @Override // android.app.Dialog
        protected void onCreate(Bundle savedInstanceState) {
            BlindSpotHudProjectionLayout frameLayout;
            super.onCreate(savedInstanceState);
            Window window = getWindow();
            if (window != null) {
                window.setFormat(-3);
                window.setBackgroundDrawable(new ColorDrawable(0));
                if (this.hudProjection) {
                    window.clearFlags(2);
                    window.addFlags(16);
                }
                if (this.overlayWindow && Build.VERSION.SDK_INT >= 26) {
                    window.setType(2038);
                }
                window.addFlags(136);
            }
            Context context = getContext();
            Intrinsics.checkNotNullExpressionValue(context, "getContext(...)");
            final BlindSpotStageView blindSpotStageView = new BlindSpotStageView(context, this.host, true, this.hudProjection, this.sharedSource);
            this.stageView = blindSpotStageView;
            if (this.hudProjection) {
                Display.Mode mode = getDisplay().getMode();
                BlindSpotHudPlane blindSpotHudPlane = new BlindSpotHudPlane(mode.getPhysicalWidth(), mode.getPhysicalHeight());
                Context context2 = getContext();
                Intrinsics.checkNotNullExpressionValue(context2, "getContext(...)");
                BlindSpotHudProjectionLayout blindSpotHudProjectionLayout = new BlindSpotHudProjectionLayout(context2, blindSpotStageView, blindSpotHudPlane, this.draftFrame, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda4
                    public final Object invoke(Object obj) {
                        return BlindSpotController.BlindSpotPresentation.onCreate$lambda$4(this.f$0, (BlindSpotViewportRect) obj);
                    }
                });
                this.hudLayout = blindSpotHudProjectionLayout;
                blindSpotHudProjectionLayout.fpPatchPlacement(this.initialSpec.fpFetchLiveSide(), BlindSpotPrefs.INSTANCE.fpPullHudFollowTurn(this.appContext));
                frameLayout = blindSpotHudProjectionLayout;
            } else {
                frameLayout = new FrameLayout(getContext());
                frameLayout.addView(blindSpotStageView, new FrameLayout.LayoutParams(-1, -1));
            }
            frameLayout.setBackgroundColor(0);
            setContentView(frameLayout);
            if (this.sharedSource != null) {
                blindSpotStageView.getRenderer().fpAssignOnSharedFailure(new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda5
                    public final Object invoke() {
                        return BlindSpotController.BlindSpotPresentation.onCreate$lambda$7(this.f$0);
                    }
                });
                blindSpotStageView.getRenderer().fpAssignOnSharedSlice(new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda6
                    public final Object invoke() {
                        return BlindSpotController.BlindSpotPresentation.onCreate$lambda$8(this.f$0, blindSpotStageView);
                    }
                });
                BlindSpotController.mainHandler.postDelayed(this.sharedDeadline, 3000L);
                blindSpotStageView.fpPatchSideZonePaintSpec(fpForPanel(this.initialSpec));
                return;
            }
            Context context3 = this.appContext;
            String str = this.initialCameraId;
            BlindSpotRenderSpec blindSpotRenderSpecFpForPanel = fpForPanel(this.initialSpec);
            PluginRuntimeHost pluginRuntimeHost = this.host;
            BlindSpotViewportRect blindSpotViewportRect = this.draftFrame;
            BlindSpotCameraController blindSpotCameraController = new BlindSpotCameraController(context3, blindSpotStageView, str, blindSpotRenderSpecFpForPanel, pluginRuntimeHost, blindSpotViewportRect == null ? 0L : 160L, this.initialDeferCameraOpen, this.initialMirrorHandoffInFlight, this.triggerAtMs, null, this.previewStatus, blindSpotViewportRect != null, new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda7
                public final Object invoke() {
                    return BlindSpotController.BlindSpotPresentation.onCreate$lambda$9(this.f$0);
                }
            }, new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda8
                public final Object invoke() {
                    return BlindSpotController.BlindSpotPresentation.onCreate$lambda$10(this.f$0);
                }
            }, new Function0() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda9
                public final Object invoke() {
                    return BlindSpotController.BlindSpotPresentation.onCreate$lambda$11(this.f$0);
                }
            }, 512, null);
            this.cameraController = blindSpotCameraController;
            blindSpotCameraController.attach();
        }

        public static final Unit onCreate$lambda$4(BlindSpotPresentation blindSpotPresentation, BlindSpotViewportRect blindSpotViewportRect) {
            Intrinsics.checkNotNullParameter(blindSpotViewportRect, "rect");
            if (blindSpotPresentation.draftFrame == null) {
                BlindSpotController blindSpotController = BlindSpotController.INSTANCE;
                Display display = blindSpotPresentation.getDisplay();
                Integer numValueOf = display != null ? Integer.valueOf(display.getDisplayId()) : null;
                blindSpotController.log("HUD projection #" + numValueOf + " " + blindSpotViewportRect.getWidth() + "x" + blindSpotViewportRect.getHeight() + " at " + blindSpotViewportRect.getLeft() + "," + blindSpotViewportRect.getTop());
            }
            return Unit.INSTANCE;
        }

        public static final Unit onCreate$lambda$7(BlindSpotPresentation blindSpotPresentation) {
            Function1<? super String, Unit> function1 = blindSpotPresentation.onBlankWindowAbort;
            if (function1 != null) {
                function1.invoke("egl-output");
            }
            return Unit.INSTANCE;
        }

        public static final Unit onCreate$lambda$8(BlindSpotPresentation blindSpotPresentation, BlindSpotStageView blindSpotStageView) {
            BlindSpotController.mainHandler.removeCallbacks(blindSpotPresentation.sharedDeadline);
            blindSpotStageView.revealCameraFrame();
            return Unit.INSTANCE;
        }

        public static final Unit onCreate$lambda$10(BlindSpotPresentation blindSpotPresentation) {
            Function1<? super String, Unit> function1 = blindSpotPresentation.onBlankWindowAbort;
            if (function1 != null) {
                function1.invoke("first-frame-timeout");
            }
            return Unit.INSTANCE;
        }

        public static final Unit onCreate$lambda$11(BlindSpotPresentation blindSpotPresentation) {
            Function1<? super String, Unit> function1 = blindSpotPresentation.onBlankWindowAbort;
            if (function1 != null) {
                function1.invoke("camera-unavailable");
            }
            return Unit.INSTANCE;
        }

        public static final Unit onCreate$lambda$9(BlindSpotPresentation blindSpotPresentation) {
            Function1<? super String, Unit> function1 = blindSpotPresentation.onBlankWindowAbort;
            if (function1 != null) {
                function1.invoke("camera-bg-denied");
            }
            return Unit.INSTANCE;
        }

        @Override // android.app.Presentation, android.app.Dialog
        protected void onStart() {
            super.onStart();
            Display display = getDisplay();
            if (display != null && BlindSpotClusterDimHelper.INSTANCE.shouldToggleDimSwitch(display) && BlindSpotClusterDimHelper.INSTANCE.setProjectScreenSwitch(true, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda10
                public final Object invoke(Object obj) {
                    return BlindSpotController.BlindSpotPresentation.onStart$lambda$12((String) obj);
                }
            })) {
                this.claimedDimProjection = true;
            }
        }

        public static final Unit onStart$lambda$12(String str) {
            Intrinsics.checkNotNullParameter(str, "msg");
            BlindSpotController.INSTANCE.log(str);
            return Unit.INSTANCE;
        }

        @Override // android.app.Presentation, android.app.Dialog
        protected void onStop() {
            if (this.claimedDimProjection) {
                this.claimedDimProjection = false;
                BlindSpotClusterDimHelper.INSTANCE.setProjectScreenSwitch(false, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda1
                    public final Object invoke(Object obj) {
                        return BlindSpotController.BlindSpotPresentation.onStop$lambda$13((String) obj);
                    }
                });
            }
            super.onStop();
        }

        public static final Unit onStop$lambda$13(String str) {
            Intrinsics.checkNotNullParameter(str, "msg");
            BlindSpotController.INSTANCE.log(str);
            return Unit.INSTANCE;
        }

        public final void fpLaunchOrPatch(String str, BlindSpotRenderSpec blindSpotRenderSpec) {
            Intrinsics.checkNotNullParameter(str, "cameraId");
            Intrinsics.checkNotNullParameter(blindSpotRenderSpec, "spec");
            if (this.sharedSource != null) {
                if (!Intrinsics.areEqual(this.lens, str)) {
                    BlindSpotStageView blindSpotStageView = this.stageView;
                    if (blindSpotStageView != null) {
                        blindSpotStageView.beginCameraSwitch();
                    }
                    BlindSpotController.mainHandler.removeCallbacks(this.sharedDeadline);
                    BlindSpotController.mainHandler.postDelayed(this.sharedDeadline, 3000L);
                }
                this.lens = str;
                BlindSpotStageView blindSpotStageView2 = this.stageView;
                if (blindSpotStageView2 != null) {
                    blindSpotStageView2.fpPatchSideZonePaintSpec(fpForPanel(blindSpotRenderSpec));
                }
            } else {
                BlindSpotCameraController blindSpotCameraController = this.cameraController;
                if (blindSpotCameraController != null) {
                    blindSpotCameraController.fpPatchSpecAndLens(str, fpForPanel(blindSpotRenderSpec), BlindSpotController.latestState.fpFetchTurnSignalAtMs());
                }
            }
            BlindSpotHudProjectionLayout blindSpotHudProjectionLayout = this.hudLayout;
            if (blindSpotHudProjectionLayout != null) {
                blindSpotHudProjectionLayout.fpPatchPlacement(blindSpotRenderSpec.fpFetchLiveSide(), BlindSpotPrefs.INSTANCE.fpPullHudFollowTurn(this.appContext));
            }
        }

        public final void fpOpPreviewTone(HudTone hudTone) {
            BlindSpotStageView blindSpotStageView;
            Intrinsics.checkNotNullParameter(hudTone, "tone");
            if (this.draftFrame == null || !this.hudProjection || (blindSpotStageView = this.stageView) == null) {
                return;
            }
            blindSpotStageView.fpOpPreviewTone(hudTone);
        }

        public final void fpOpPreviewBounds(BlindSpotViewportRect blindSpotViewportRect) {
            Intrinsics.checkNotNullParameter(blindSpotViewportRect, "rect");
            BlindSpotHudProjectionLayout blindSpotHudProjectionLayout = this.hudLayout;
            if (blindSpotHudProjectionLayout != null) {
                blindSpotHudProjectionLayout.fpPreviewSlice(blindSpotViewportRect);
            }
        }

        public final void previewImage(Bitmap target, Function1<? super Boolean, Unit> ready) {
            Intrinsics.checkNotNullParameter(target, "target");
            Intrinsics.checkNotNullParameter(ready, "ready");
            BlindSpotStageView blindSpotStageView = this.stageView;
            if (blindSpotStageView != null) {
                blindSpotStageView.fpDupHudPreview(target, BlindSpotController.mainHandler, ready);
            } else {
                ready.invoke(false);
            }
        }

        public final void fpOpPreviewPlaceholder(boolean z) {
            GradientDrawable gradientDrawable;
            BlindSpotStageView blindSpotStageView = this.stageView;
            if (blindSpotStageView != null) {
                if (z) {
                    GradientDrawable gradientDrawable2 = new GradientDrawable();
                    gradientDrawable2.setColor(-16777216);
                    gradientDrawable2.setStroke(2, -15477);
                    gradientDrawable2.setCornerRadius(12.0f);
                    gradientDrawable = gradientDrawable2;
                } else {
                    gradientDrawable = null;
                }
                blindSpotStageView.setForeground(gradientDrawable);
            }
        }

        public final void stopPreview(final Function0<Unit> released) {
            Intrinsics.checkNotNullParameter(released, "released");
            BlindSpotCameraController blindSpotCameraController = this.cameraController;
            this.cameraController = null;
            if (blindSpotCameraController == null) {
                BlindSpotController.mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda0
                    @Override // java.lang.Runnable
                    public final void run() {
                        released.invoke();
                    }
                });
            } else {
                blindSpotCameraController.release(released);
            }
            dismiss();
        }

        public final void fpStageFlipHandoff(boolean z) {
            BlindSpotCameraController blindSpotCameraController = this.cameraController;
            if (blindSpotCameraController != null) {
                blindSpotCameraController.fpStageFlipHandoff(z);
            }
        }

        public final void fpSignalFlipLensReleased() {
            BlindSpotCameraController blindSpotCameraController = this.cameraController;
            if (blindSpotCameraController != null) {
                blindSpotCameraController.fpSignalFlipLensReleased();
            }
        }

        public final void fpPatchHudVelOnly(float f, boolean z) {
            BlindSpotStageView blindSpotStageView = this.stageView;
            if (blindSpotStageView != null) {
                blindSpotStageView.fpPatchHudVelOnly(f, z);
            }
        }

        public final void pauseCameraForHandoff(final Function0<Unit> onReleased) {
            Intrinsics.checkNotNullParameter(onReleased, "onReleased");
            BlindSpotCameraController blindSpotCameraController = this.cameraController;
            if (blindSpotCameraController == null) {
                BlindSpotController.mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda2
                    @Override // java.lang.Runnable
                    public final void run() {
                        onReleased.invoke();
                    }
                });
            } else {
                blindSpotCameraController.pauseCameraForHandoff(onReleased);
            }
        }

        public final void fpOpDismissWithOptions(boolean z) {
            if (z) {
                this.claimedDimProjection = false;
            }
            dismiss();
        }

        @Override // android.app.Dialog, android.content.DialogInterface
        public void dismiss() {
            BlindSpotController.mainHandler.removeCallbacks(this.sharedDeadline);
            BlindSpotCameraController blindSpotCameraController = this.cameraController;
            if (blindSpotCameraController != null) {
                BlindSpotCameraController.release$default(blindSpotCameraController, null, 1, null);
            }
            this.cameraController = null;
            if (this.claimedDimProjection) {
                this.claimedDimProjection = false;
                BlindSpotClusterDimHelper.INSTANCE.setProjectScreenSwitch(false, new Function1() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotPresentation$$ExternalSyntheticLambda11
                    public final Object invoke(Object obj) {
                        return BlindSpotController.BlindSpotPresentation.dismiss$lambda$17((String) obj);
                    }
                });
            }
            super.dismiss();
        }

        public static final Unit dismiss$lambda$17(String str) {
            Intrinsics.checkNotNullParameter(str, "msg");
            BlindSpotController.INSTANCE.log(str);
            return Unit.INSTANCE;
        }
    }

    @Metadata(d1 = {"\u00002\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0002\b\u0002\n\u0002\u0010\b\n\u0000\n\u0002\u0010\u000b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\u0010\u0002\n\u0000\bÂ\u0002\u0018\u00002\u00020\u0001B\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\t\u001a\u00020\n2\u0006\u0010\u000b\u001a\u00020\fJ\"\u0010\r\u001a\u00020\n2\u0006\u0010\u000e\u001a\u00020\n2\u0012\u0010\u000f\u001a\u000e\u0012\u0004\u0012\u00020\u0005\u0012\u0004\u0012\u00020\u00110\u0010R\u000e\u0010\u0004\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0006\u001a\u00020\u0005X\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0007\u001a\u00020\bX\u0082T¢\u0006\u0002\n\u0000¨\u0006\u0012"}, d2 = {"Lcom/zcplay/ext/blindspot/BlindSpotController$BlindSpotClusterDimHelper;", "", "<init>", "()V", "SERVICE_NAME", "", "DESCRIPTOR", "TXN_NOTIFY_PROJECT_SCREEN_SWITCH", "", "shouldToggleDimSwitch", "", "display", "Landroid/view/Display;", "setProjectScreenSwitch", "on", "onLog", "Lkotlin/Function1;", "", BlindSpotExtensionPlugin.MODULE_ID}, k = 1, mv = {2, 2, 0}, xi = 48)
    private static final class BlindSpotClusterDimHelper {
        private static final String DESCRIPTOR = "ecarx.dimprotocol.custom.service.IDimNaviService";
        public static final BlindSpotClusterDimHelper INSTANCE = new BlindSpotClusterDimHelper();
        private static final String SERVICE_NAME = "DimNaviService";
        private static final int TXN_NOTIFY_PROJECT_SCREEN_SWITCH = 9;

        private BlindSpotClusterDimHelper() {
        }

        public final boolean shouldToggleDimSwitch(Display display) {
            Object obj;
            Intrinsics.checkNotNullParameter(display, "display");
            if (!StringsKt.equals(Build.DEVICE, "msmnile_gvmq", true) || !StringsKt.equals(Build.PRODUCT, "geely_fx11", true) || !StringsKt.equals(Build.MODEL, "CS11_A4", true)) {
                return false;
            }
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotClusterDimHelper blindSpotClusterDimHelper = this;
                obj = Result.constructor-impl(display.getMode());
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            if (Result.isFailure-impl(obj)) {
                obj = null;
            }
            Display.Mode mode = (Display.Mode) obj;
            if (mode == null) {
                return false;
            }
            return display.getDisplayId() != 0 && (display.getFlags() & 8) != 0 && mode.getPhysicalWidth() == 1920 && mode.getPhysicalHeight() == 720;
        }

        public final boolean setProjectScreenSwitch(boolean on, Function1<? super String, Unit> onLog) {
            Object obj;
            Intrinsics.checkNotNullParameter(onLog, "onLog");
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotClusterDimHelper blindSpotClusterDimHelper = this;
                Object objInvoke = Class.forName("android.os.ServiceManager").getMethod("getService", String.class).invoke(null, SERVICE_NAME);
                obj = Result.constructor-impl(objInvoke instanceof IBinder ? (IBinder) objInvoke : null);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            IBinder iBinder = (IBinder) (Result.isFailure-impl(obj) ? null : obj);
            if (iBinder == null) {
                return false;
            }
            Parcel parcelObtain = Parcel.obtain();
            Intrinsics.checkNotNullExpressionValue(parcelObtain, "obtain(...)");
            Parcel parcelObtain2 = Parcel.obtain();
            Intrinsics.checkNotNullExpressionValue(parcelObtain2, "obtain(...)");
            try {
                parcelObtain.writeInterfaceToken(DESCRIPTOR);
                parcelObtain.writeInt(on ? 1 : 0);
                iBinder.transact(TXN_NOTIFY_PROJECT_SCREEN_SWITCH, parcelObtain, parcelObtain2, 0);
                parcelObtain2.readException();
                onLog.invoke("DIM cluster switch(" + on + ") ok");
                parcelObtain2.recycle();
                parcelObtain.recycle();
                return true;
            } catch (Throwable th2) {
                try {
                    onLog.invoke("DIM cluster switch(" + on + ") failed: " + th2.getMessage());
                    return false;
                } finally {
                    parcelObtain2.recycle();
                    parcelObtain.recycle();
                }
            }
        }
    }

    @Metadata(d1 = {"\u0000(\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\b\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0010\u0002\n\u0002\b\u0003\b\u0002\u0018\u0000 \u000f2\u00020\u0001:\u0001\u000fB\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005J\"\u0010\u0006\u001a\u00020\u00072\b\u0010\b\u001a\u0004\u0018\u00010\t2\u0006\u0010\n\u001a\u00020\u00072\u0006\u0010\u000b\u001a\u00020\u0007H\u0016J\b\u0010\f\u001a\u00020\rH\u0016J\b\u0010\u000e\u001a\u00020\rH\u0002R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004¢\u0006\u0002\n\u0000¨\u0006\u0010"}, d2 = {"Lcom/zcplay/ext/blindspot/BlindSpotController$BlindSpotServiceDelegate;", "Lcom/zcplay/shell/api/ServiceDelegate;", "service", "Landroid/app/Service;", "<init>", "(Landroid/app/Service;)V", "onStartCommand", "", "intent", "Landroid/content/Intent;", "flags", "startId", "onDestroy", "", "promoteForeground", "Companion", BlindSpotExtensionPlugin.MODULE_ID}, k = 1, mv = {2, 2, 0}, xi = 48)
    static final class BlindSpotServiceDelegate implements ServiceDelegate {
        private static final String CHANNEL_ID = "zcplay_blind_spot_fg";
        private static final int NOTIF_ID = 1514881619;
        private final Service service;

        public BlindSpotServiceDelegate(Service service) {
            Intrinsics.checkNotNullParameter(service, "service");
            this.service = service;
        }

        public IBinder onBind(Intent intent) {
            return super.onBind(intent);
        }

        public void onCreate() {
            super.onCreate();
        }

        public void onTaskRemoved(Intent intent) {
            super.onTaskRemoved(intent);
        }

        public boolean onUnbind(Intent intent) {
            return super.onUnbind(intent);
        }

        public int onStartCommand(Intent intent, int flags, int startId) {
            BlindSpotController blindSpotController = BlindSpotController.INSTANCE;
            BlindSpotController.pendingStart = false;
            promoteForeground();
            BlindSpotController.mainHandler.post(new Runnable() { // from class: com.zcplay.ext.blindspot.BlindSpotController$BlindSpotServiceDelegate$$ExternalSyntheticLambda0
                @Override // java.lang.Runnable
                public final void run() throws NoWhenBranchMatchedException {
                    BlindSpotController.BlindSpotServiceDelegate.onStartCommand$lambda$2(this.f$0);
                }
            });
            return 2;
        }

        public static final void onStartCommand$lambda$2(BlindSpotServiceDelegate blindSpotServiceDelegate) throws NoWhenBranchMatchedException {
            WeakReference weakReference = BlindSpotController.activeKeepAliveServiceRef;
            if ((weakReference != null ? (Service) weakReference.get() : null) != blindSpotServiceDelegate.service || BlindSpotController.calibrationActive) {
                return;
            }
            if (BlindSpotController.signalMonitor != null && BlindSpotController.runtimeHost != null && BlindSpotPrefs.INSTANCE.loadEnabled(blindSpotServiceDelegate.service)) {
                BlindSpotPrefs blindSpotPrefs = BlindSpotPrefs.INSTANCE;
                Service service = blindSpotServiceDelegate.service;
                List listListSecondaryDisplays$default = BlindSpotDeviceScanner.listSecondaryDisplays$default(BlindSpotDeviceScanner.INSTANCE, blindSpotServiceDelegate.service, false, 2, null);
                ArrayList arrayList = new ArrayList(CollectionsKt.collectionSizeOrDefault(listListSecondaryDisplays$default, 10));
                Iterator it = listListSecondaryDisplays$default.iterator();
                while (it.hasNext()) {
                    arrayList.add(Integer.valueOf(((BlindSpotDisplayOption) it.next()).getDisplayId()));
                }
                Set<Integer> setFpPanelIds = blindSpotPrefs.fpPanelIds(service, arrayList);
                if (!(setFpPanelIds instanceof Collection) || !setFpPanelIds.isEmpty()) {
                    Iterator<T> it2 = setFpPanelIds.iterator();
                    while (it2.hasNext()) {
                        if (((Number) it2.next()).intValue() > 0) {
                            if (BlindSpotController.retryOnCameraReady && BlindSpotController.INSTANCE.fpVerifyKeepAliveLensFgsPrimed(blindSpotServiceDelegate.service)) {
                                BlindSpotController blindSpotController = BlindSpotController.INSTANCE;
                                BlindSpotController.retryOnCameraReady = false;
                                if (BlindSpotController.abortedSide == BlindSpotSide.NONE || BlindSpotController.latestState.fpFetchLiveSide() != BlindSpotController.abortedSide) {
                                    return;
                                }
                                BlindSpotController.INSTANCE.fpCommitLivePhaseOnMain(BlindSpotController.latestState, true);
                                return;
                            }
                            return;
                        }
                    }
                }
            }
            BlindSpotController.INSTANCE.fpHaltKeepAliveSvcIfNeeded("late-start");
        }

        public void onDestroy() {
            WeakReference weakReference = BlindSpotController.activeKeepAliveServiceRef;
            if ((weakReference != null ? (Service) weakReference.get() : null) != this.service) {
                return;
            }
            BlindSpotController blindSpotController = BlindSpotController.INSTANCE;
            BlindSpotController.activeKeepAliveServiceRef = null;
            BlindSpotController blindSpotController2 = BlindSpotController.INSTANCE;
            BlindSpotController.keepAliveDelegateAlive = false;
            BlindSpotController blindSpotController3 = BlindSpotController.INSTANCE;
            BlindSpotController.keepAliveHasCameraType = false;
            BlindSpotController.INSTANCE.log("Keep-alive FGS delegate destroyed");
            if (BlindSpotController.calibrationActive || BlindSpotController.runtimeHost == null || BlindSpotController.signalMonitor == null) {
                return;
            }
            BlindSpotController.INSTANCE.fpAbortSvcAudit();
            BlindSpotController.INSTANCE.fpQueueSvcAudit(550L);
        }

        private final void promoteForeground() {
            Object obj;
            int iIntValue;
            NotificationManager notificationManager;
            try {
                Result.Companion companion = Result.Companion;
                BlindSpotServiceDelegate blindSpotServiceDelegate = this;
                boolean zFpSideZoneChinese = BlindSpotLanguageKt.fpSideZoneChinese(this.service);
                boolean z = true;
                if (Build.VERSION.SDK_INT >= 26 && (notificationManager = (NotificationManager) this.service.getSystemService(NotificationManager.class)) != null && notificationManager.getNotificationChannel(CHANNEL_ID) == null) {
                    NotificationChannel notificationChannel = new NotificationChannel(CHANNEL_ID, zFpSideZoneChinese ? "转向灯自动补盲" : "Turn-Signal Blind-Spot", 1);
                    notificationChannel.setShowBadge(false);
                    notificationChannel.setSound(null, null);
                    notificationManager.createNotificationChannel(notificationChannel);
                }
                ApplicationInfo applicationInfo = this.service.getApplicationInfo();
                if (applicationInfo != null) {
                    Integer numValueOf = Integer.valueOf(applicationInfo.icon);
                    Integer num = numValueOf.intValue() != 0 ? numValueOf : null;
                    if (num != null) {
                        iIntValue = num.intValue();
                    } else {
                        iIntValue = R.drawable.ic_menu_camera;
                    }
                } else {
                    iIntValue = R.drawable.ic_menu_camera;
                }
                Notification notificationBuild = (Build.VERSION.SDK_INT >= 26 ? new Notification.Builder(this.service, CHANNEL_ID) : new Notification.Builder(this.service)).setContentTitle(zFpSideZoneChinese ? "转向灯自动补盲待机中" : "Blind-spot assist ready").setSmallIcon(iIntValue).setOngoing(true).build();
                Intrinsics.checkNotNullExpressionValue(notificationBuild, "build(...)");
                if (Build.VERSION.SDK_INT >= 29) {
                    boolean zHasCameraPermission = BlindSpotDeviceScanner.INSTANCE.hasCameraPermission(this.service);
                    int foregroundServiceType = this.service.getForegroundServiceType();
                    int iCoerceAtLeast = (RangesKt.coerceAtLeast(foregroundServiceType, 0) & 219) | 1;
                    int iCoerceAtLeast2 = (RangesKt.coerceAtLeast(foregroundServiceType, 0) & 219) | 64;
                    if (zHasCameraPermission) {
                        try {
                            this.service.startForeground(NOTIF_ID, notificationBuild, iCoerceAtLeast2);
                            iCoerceAtLeast = iCoerceAtLeast2;
                        } catch (RuntimeException e) {
                            BlindSpotController.INSTANCE.log("Keep-alive FGS CAMERA type denied: " + e.getClass().getSimpleName() + ": " + e.getMessage());
                            this.service.startForeground(NOTIF_ID, notificationBuild, iCoerceAtLeast);
                        }
                    } else {
                        this.service.startForeground(NOTIF_ID, notificationBuild, iCoerceAtLeast);
                    }
                    BlindSpotController blindSpotController = BlindSpotController.INSTANCE;
                    BlindSpotController.activeKeepAliveServiceRef = new WeakReference(this.service);
                    BlindSpotController blindSpotController2 = BlindSpotController.INSTANCE;
                    BlindSpotController.keepAliveDelegateAlive = true;
                    BlindSpotController blindSpotController3 = BlindSpotController.INSTANCE;
                    if ((iCoerceAtLeast & 64) == 0) {
                        z = false;
                    }
                    BlindSpotController.keepAliveHasCameraType = z;
                    BlindSpotController blindSpotController4 = BlindSpotController.INSTANCE;
                    String string = Integer.toString(iCoerceAtLeast, CharsKt.checkRadix(16));
                    Intrinsics.checkNotNullExpressionValue(string, "toString(...)");
                    blindSpotController4.log("Keep-alive FGS promoted (types=0x" + string + ", cameraType=" + BlindSpotController.keepAliveHasCameraType + ")");
                } else {
                    this.service.startForeground(NOTIF_ID, notificationBuild);
                    BlindSpotController blindSpotController5 = BlindSpotController.INSTANCE;
                    BlindSpotController.activeKeepAliveServiceRef = new WeakReference(this.service);
                    BlindSpotController blindSpotController6 = BlindSpotController.INSTANCE;
                    BlindSpotController.keepAliveDelegateAlive = true;
                    BlindSpotController blindSpotController7 = BlindSpotController.INSTANCE;
                    BlindSpotController.keepAliveHasCameraType = true;
                    BlindSpotController.INSTANCE.log("Keep-alive FGS promoted (legacy pre-Q)");
                }
                obj = Result.constructor-impl(Unit.INSTANCE);
            } catch (Throwable th) {
                Result.Companion companion2 = Result.Companion;
                obj = Result.constructor-impl(ResultKt.createFailure(th));
            }
            Throwable th2 = Result.exceptionOrNull-impl(obj);
            if (th2 != null) {
                BlindSpotController blindSpotController8 = BlindSpotController.INSTANCE;
                BlindSpotController.keepAliveDelegateAlive = false;
                BlindSpotController blindSpotController9 = BlindSpotController.INSTANCE;
                BlindSpotController.keepAliveHasCameraType = false;
                BlindSpotController.INSTANCE.log("Keep-alive FGS promoteForeground failed: " + th2.getClass().getSimpleName() + ": " + th2.getMessage());
            }
        }
    }
}
