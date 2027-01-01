package com.freeplay.analytics;

import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.ServiceConnection;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.content.pm.Signature;
import android.content.pm.SigningInfo;
import android.hardware.display.DisplayManager;
import android.location.LocationManager;
import android.os.Binder;
import android.os.Build;
import android.os.Handler;
import android.os.IBinder;
import android.os.Looper;
import android.os.Parcel;
import android.os.Process;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.DisplayMetrics;
import android.view.Display;

import org.json.JSONArray;
import org.json.JSONObject;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

/**
 * 纯非 AOSP 车机与设备画像采集器：
 * 1. 严禁调用任何需要 AOSP 平台签名/系统特权的接口（不调 Build.getSerial()、不读 bluetooth_address、
 *    不调 car_zeekrdiag、不查 PRIV_* 特权权限、不读 SELinux 限制的硬件序列号/MAC 属性）；
 * 2. 只采集普通三方签名合法可读字段（Build、公开车型/版本 SystemProperties、Settings.Global/System、
 *    App 作用域 ANDROID_ID、多屏 DisplayManager、普通运行时权限矩阵）；
 * 3. 对极氪车机部分机型向普通应用开放的只读 Car(car_device/info) 与 ECARX Device 做优雅探测，
 *    遇 SecurityException 或超时立即静默降级，绝不报错、绝不阻塞主线程。
 */
public final class DeviceProfileCollector {
    private static final String PREF_NAME = "fp_analytics_identity";
    private static final String KEY_INSTALL_ID = "install_id";
    private static final String KEY_CACHED_VID = "cached_vehicle_id";
    private static final String KEY_CACHED_VID_SRC = "cached_vehicle_id_source";
    private static final String KEY_CACHED_SLUG = "cached_vehicle_slug";
    private static final String KEY_CACHED_LABEL = "cached_display_label";
    private static final long EMPTY_IPC_RETRY_MS = 60_000L;
    private static final int VEHICLE_PROP_INFO_VIN = 0x11100100;
    private static final int VEHICLE_PROP_INFO_MAKE = 0x11100101;
    private static final int VEHICLE_PROP_INFO_MODEL = 0x11100102;
    private static final int VEHICLE_PROP_INFO_MODEL_TRIM = 0x1110010D;

    /** 仅读取普通应用可读的车型代号、平台、系统版本与部分固件公开的 VIN 属性（无权限时静默返回空串，不触发崩溃）。 */
    private static final String[] SAFE_SYSTEM_PROPS = {
            "persist.zeekr.vin",
            "persist.sys.vin",
            "ro.zeekr.vin",
            "ro.vehicle.vin",
            "ro.ecarx.vin",
            "persist.sys.vehiclecode",
            "persist.sys.platform.name",
            "persist.sys.hmi.version",
            "ro.zeekr.vehicle.type",
            "ro.ecarx.vehicle.type",
            "ro.product.vehicle.type",
            "ro.vehicle.type",
            "ro.vehicle.model",
            "ro.zeekr.project.code",
            "ro.ecarx.project.code",
            "ro.product.project.code",
            "ro.board.platform",
            "ro.soc.manufacturer",
            "ro.soc.model",
            "ro.hardware",
            "ro.zeekr.os.version",
            "ro.zeekr.ota.version",
            "ro.zeekr.display.version",
            "ro.zeekr.version.name",
            "ro.zeekr.version",
            "ro.zeekr.customer.version",
            "ro.zeekr.software.version",
            "ro.zeekr.dhu.version",
            "ro.zeekr.dhu.type",
            "ro.zeekr.mcu.version",
            "ro.zeekr.mpu.version",
            "ro.ecarx.os.version",
            "ro.ecarx.ota.version",
            "ro.ecarx.software.version",
            "ro.build.zeekr.version",
            "ro.build.os.version",
            "ro.build.ota.version",
            "ro.build.software.version",
            "ro.build.customer.version",
            "ro.build.display.id",
            "ro.build.date",
            "ro.build.version.incremental",
            "ro.system.build.version.incremental",
            "ro.vendor.build.version.incremental",
            "ro.odm.build.version.incremental",
            "ro.product.model",
            "ro.product.device",
            "ro.product.name",
            "persist.sys.zeekr.os.version",
            "persist.sys.zeekr.ota.version",
            "persist.zeekr.os.version",
            "persist.zeekr.ota.version"
    };

    /** 仅在极氪/吉利/亿咖通平台设备上条件探测的厂商属性，避免在深蓝等非极氪车机与手机上刷 SELinux Access denied 日志。 */
    private static final String ZEEKR_VENDOR_DHU_TYPE_PROP = "ro.vendor.dhu_type";
    private static final String[] ZEEKR_VENDOR_MARKERS = {
            "zeekr", "ecarx", "geely", "aptiv", "dhu",
            "dc1e", "cs1e", "cx1e", "cc1e", "bx1e", "ef1e", "ex1e", "ex1h", "uxca", "cm2e", "dx1e"
    };

    private static final String[] SAFE_SETTINGS_KEYS = {
            "zeekr_os_version",
            "zeekr_ota_version",
            "zeekr_software_version",
            "os_version",
            "ota_version",
            "software_version",
            "display_version",
            "mcu_version",
            "mpu_version"
    };

    /** 仅查询常见车机系统包版本，用于辅助真车归类（不可见则静默跳过）。 */
    private static final String[] SAFE_CAR_PACKAGES = {
            "com.zeekr.coreservice",
            "com.zeekr.carservice",
            "com.zeekr.vehicle.service",
            "com.zeekr.ota",
            "com.zeekr.dhu.ota",
            "com.zeekr.launcher",
            "com.geely.pma.settings",
            "com.ecarx.xsfcore"
    };

    /** 仅探测极氪车机普通应用可能开放的只读方法，遇 SecurityException 静默忽略。 */
    private static final String[] OPTIONAL_CAR_DEVICE_METHODS = {
            "getVIN",
            "getVin",
            "getIHUID",
            "getIhuId",
            "getVehicleType",
            "getVehicleTypeConfig",
            "getProjectCode",
            "getPlatformName",
            "getYearNumber",
            "getCustomerVersion",
            "getOSVersion",
            "getOsVersion",
            "getOTAVersionName",
            "getOTAVersion",
            "getOtaVersion",
            "getSoftwareVersion",
            "getMcuSoftwareVersion",
            "getMpuSoftwareVersion",
            "getDhuType"
    };

    private static final String[] OPTIONAL_ECARX_METHODS = {
            "getVin",
            "getVIN",
            "getIhuId",
            "getVehicleType",
            "getVehicleTypeConfig",
            "getProjectCode",
            "getOSID",
            "getMpuSoftwareVersion",
            "getMcuSoftwareVersion"
    };

    private static final String[] OPTIONAL_CAR_INFO_METHODS = {
            "getManufacturer",
            "getModel",
            "getModelYearInInteger",
            "getVehicleId"
    };

    private static final String[] ZEEKR_CORE_DEVICE_METHODS = {
            "getVIN",
            "getOpenVIN",
            "getIHUID",
            "getVehicleType",
            "getVehicleTypeConfig",
            "getProjectCode",
            "getOTAVersionName",
            "getOSVersion",
            "getSoftwareVersion",
            "getDhuType"
    };

    private static final String ZEEKR_CORE_DESCRIPTOR = "com.zeekr.sdk.base.internal.IZeekrCoreService";
    private static final String ZEEKR_CB_DESCRIPTOR = "com.zeekr.sdk.base.internal.IServiceCallback";
    private static final int ZEEKR_TX_INIT = 1;
    private static final int ZEEKR_TX_ADD_CB = 2;
    private static final int ZEEKR_TX_REMOVE_CB = 3;
    private static final int ZEEKR_TX_CALL = 4;
    private static final int ZEEKR_CB_ON_CONNECTED = 1;
    private static final int ZEEKR_CB_AVAILABLE_SERVICES = 3;

    private static final Object IPC_LOCK = new Object();
    private static final AtomicBoolean WARMING = new AtomicBoolean(false);
    private static final AtomicBoolean PROBE_IN_FLIGHT = new AtomicBoolean(false);
    private static volatile Map<String, String> cachedProps;
    private static volatile Map<String, String> cachedSettings;
    private static volatile Map<String, String> cachedPackages;
    private static volatile Map<String, String> cachedCarDevice;
    private static volatile Map<String, String> cachedCarInfo;
    private static volatile Map<String, String> cachedEcarx;
    private static volatile Map<String, String> cachedZeekrCore;
    private static volatile String cachedZeekrCoreStatus = "";
    private static volatile boolean cachedZeekrCoreRetryable;
    private static volatile int cachedZeekrCoreAttempts;
    private static volatile boolean ecarxDeviceBlocked;
    private static volatile long cachedIpcAtMs;
    private static volatile boolean cachedIpcUseful;
    private static volatile String cachedAndroidId;
    private static volatile String cachedSignerSha256;
    private static volatile JSONArray cachedDisplays;

    private DeviceProfileCollector() {
    }

    public static String fpGetInstallId(Context context) {
        SharedPreferences sp = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        String id = sp.getString(KEY_INSTALL_ID, "");
        if (id == null || id.trim().isEmpty()) {
            id = UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            sp.edit().putString(KEY_INSTALL_ID, id).apply();
        }
        return id;
    }

    /** 后台预热所有只读采集通道，不阻塞主线程。 */
    public static void fpWarmUpAsync(Context context) {
        final Context app = context.getApplicationContext();
        if (!WARMING.compareAndSet(false, true)) {
            return;
        }
        Thread t = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    fpReadSystemPropsCached();
                    fpReadSettingsCached(app);
                    fpReadPackagesCached(app);
                    fpReadAndroidIdCached(app);
                    fpReadSignerSha256Cached(app);
                    fpReadDisplaysCached(app);
                    fpProbeOptionalCarApisCached(app);
                } catch (Throwable ignored) {
                } finally {
                    WARMING.set(false);
                }
            }
        }, "fp-profile-warmup");
        t.setDaemon(true);
        t.start();
    }

    /** 采集纯非 AOSP 车辆与设备画像，输出结构直接兼容服务端入库与看板分类。 */
    public static JSONObject fpCollectVehicleProfile(Context context) {
        Context app = context.getApplicationContext();
        boolean onMain = Looper.myLooper() == Looper.getMainLooper();

        Map<String, String> props = fpReadSystemPropsCached();
        Map<String, String> settings;
        Map<String, String> pkgs;
        Map<String, String> carDev;
        Map<String, String> carInfo;
        Map<String, String> ecarx;
        Map<String, String> zeekrCore;
        String zeekrCoreStatus;
        String androidId;
        String signerSha256;
        JSONArray displays;

        if (onMain) {
            settings = cachedSettings != null ? cachedSettings : Collections.<String, String>emptyMap();
            pkgs = cachedPackages != null ? cachedPackages : Collections.<String, String>emptyMap();
            carDev = cachedCarDevice != null ? cachedCarDevice : Collections.<String, String>emptyMap();
            carInfo = cachedCarInfo != null ? cachedCarInfo : Collections.<String, String>emptyMap();
            ecarx = cachedEcarx != null ? cachedEcarx : Collections.<String, String>emptyMap();
            zeekrCore = cachedZeekrCore != null ? cachedZeekrCore : Collections.<String, String>emptyMap();
            zeekrCoreStatus = cachedZeekrCoreStatus != null ? cachedZeekrCoreStatus : "";
            androidId = cachedAndroidId != null ? cachedAndroidId : "";
            signerSha256 = cachedSignerSha256 != null ? cachedSignerSha256 : "";
            displays = cachedDisplays != null ? cachedDisplays : new JSONArray();
            if (cachedSettings == null || cachedCarDevice == null) {
                fpWarmUpAsync(app);
            }
        } else {
            settings = fpReadSettingsCached(app);
            pkgs = fpReadPackagesCached(app);
            fpProbeOptionalCarApisCached(app);
            carDev = cachedCarDevice != null ? cachedCarDevice : Collections.<String, String>emptyMap();
            carInfo = cachedCarInfo != null ? cachedCarInfo : Collections.<String, String>emptyMap();
            ecarx = cachedEcarx != null ? cachedEcarx : Collections.<String, String>emptyMap();
            zeekrCore = cachedZeekrCore != null ? cachedZeekrCore : Collections.<String, String>emptyMap();
            zeekrCoreStatus = cachedZeekrCoreStatus != null ? cachedZeekrCoreStatus : "";
            androidId = fpReadAndroidIdCached(app);
            signerSha256 = fpReadSignerSha256Cached(app);
            displays = fpReadDisplaysCached(app);
        }

        // 五通道普通应用只读 VIN 采集（car_device -> zeekr_coreservice -> AAOS CAR_INFO -> ECARX Device -> SystemProperties），严格按 17 位标准 VIN 校验
        String vinFromCarDev = AnalyticsPolicy.fpFirstValidVin(carDev.get("getVIN"), carDev.get("getVin"));
        String vinFromZeekrCore = AnalyticsPolicy.fpFirstValidVin(zeekrCore.get("getVIN"), zeekrCore.get("getOpenVIN"));
        String vinFromCarInfo = AnalyticsPolicy.fpFirstValidVin(carInfo.get("INFO_VIN"));
        String vinFromEcarx = AnalyticsPolicy.fpFirstValidVin(ecarx.get("getVin"), ecarx.get("getVIN"));
        String vinFromProps = AnalyticsPolicy.fpFirstValidVin(
                props.get("persist.zeekr.device.vin"),
                props.get("persist.zeekr.vin"),
                props.get("persist.sys.vin"),
                props.get("persist.vehicle.vin"),
                props.get("ro.zeekr.vin"),
                props.get("ro.vehicle.vin"),
                props.get("ro.ecarx.vin"),
                props.get("vendor.zeekr.vin"));

        String vin;
        String vinResolvedSource;
        if (!vinFromCarDev.isEmpty()) {
            vin = vinFromCarDev;
            vinResolvedSource = "car_device";
        } else if (!vinFromZeekrCore.isEmpty()) {
            vin = vinFromZeekrCore;
            vinResolvedSource = "zeekr_coreservice";
        } else if (!vinFromCarInfo.isEmpty()) {
            vin = vinFromCarInfo;
            vinResolvedSource = "car_property_info";
        } else if (!vinFromEcarx.isEmpty()) {
            vin = vinFromEcarx;
            vinResolvedSource = "ecarx_device";
        } else if (!vinFromProps.isEmpty()) {
            vin = vinFromProps;
            vinResolvedSource = "system_properties";
        } else {
            vin = "";
            vinResolvedSource = "none";
        }

        String ihuId = AnalyticsPolicy.fpFirstUsableToken(5,
                carDev.get("getIHUID"), carDev.get("getIhuId"),
                zeekrCore.get("getIHUID"), ecarx.get("getIhuId"));
        String installId = fpGetInstallId(app);
        String[] resolvedVid = AnalyticsPolicy.fpResolveVehicleId(vin, ihuId, androidId, installId);

        String carInfoModel = fpFilterStubCarInfo(carInfo.get("INFO_MODEL"));
        String vehicleType = AnalyticsPolicy.fpFirstNonEmpty(
                carDev.get("getVehicleType"),
                zeekrCore.get("getVehicleType"),
                ecarx.get("getVehicleType"),
                props.get("persist.zeekr.vehiclecode"),
                props.get("persist.sys.vehiclecode"),
                carInfoModel,
                props.get("ro.zeekr.vehicle.type"),
                props.get("ro.ecarx.vehicle.type"),
                props.get("ro.product.vehicle.type"),
                props.get("ro.vehicle.type"),
                props.get("ro.vehicle.model")
        );
        String projectCode = AnalyticsPolicy.fpFirstNonEmpty(
                carDev.get("getProjectCode"),
                zeekrCore.get("getProjectCode"),
                ecarx.get("getProjectCode"),
                carDev.get("getPlatformName"),
                props.get("persist.zeekr.platform.name"),
                props.get("persist.sys.platform.name"),
                props.get("ro.zeekr.project.code"),
                props.get("ro.ecarx.project.code"),
                props.get("ro.product.project.code")
        );
        String rawSoc = AnalyticsPolicy.fpFirstNonEmpty(
                props.get("ro.soc.model"),
                props.get("ro.board.platform"),
                carDev.get("getPlatformName"),
                Build.BOARD,
                Build.HARDWARE
        );
        String socPlatform = AnalyticsPolicy.fpNormalizeSocPlatform(
                rawSoc, vehicleType, projectCode, Build.BRAND, Build.DEVICE, Build.VERSION.SDK_INT);

        String[] otaResolved = AnalyticsPolicy.fpFirstLabeledVersion(
                "zeekr_core.getOTAVersionName", zeekrCore.get("getOTAVersionName"),
                "car_device.getOTAVersionName", carDev.get("getOTAVersionName"),
                "car_device.getOTAVersion", carDev.get("getOTAVersion"),
                "car_device.getOtaVersion", carDev.get("getOtaVersion"),
                "prop.ro.zeekr.ota.version", props.get("ro.zeekr.ota.version"),
                "prop.ro.build.ota.version", props.get("ro.build.ota.version"),
                "prop.persist.zeekr.ota.version", props.get("persist.zeekr.ota.version"),
                "prop.persist.sys.zeekr.ota.version", props.get("persist.sys.zeekr.ota.version"),
                "prop.ro.ecarx.ota.version", props.get("ro.ecarx.ota.version"),
                "settings.zeekr_ota_version", fpFirstSetting(settings, "zeekr_ota_version"),
                "settings.ota_version", fpFirstSetting(settings, "ota_version")
        );
        String hmiProp = fpFilterNumericOnlyVersion(props.get("persist.sys.hmi.version"));
        String[] osResolved = AnalyticsPolicy.fpFirstLabeledVersion(
                "zeekr_core.getOSVersion", zeekrCore.get("getOSVersion"),
                "zeekr_core.getOTAVersionName", zeekrCore.get("getOTAVersionName"),
                "car_device.getCustomerVersion", carDev.get("getCustomerVersion"),
                "car_device.getOSVersion", carDev.get("getOSVersion"),
                "car_device.getOsVersion", carDev.get("getOsVersion"),
                "prop.ro.zeekr.os.version", props.get("ro.zeekr.os.version"),
                "prop.ro.zeekr.display.version", props.get("ro.zeekr.display.version"),
                "prop.ro.zeekr.version.name", props.get("ro.zeekr.version.name"),
                "prop.ro.zeekr.customer.version", props.get("ro.zeekr.customer.version"),
                "prop.persist.sys.hmi.version", hmiProp,
                "prop.persist.zeekr.os.version", props.get("persist.zeekr.os.version"),
                "prop.ro.ecarx.os.version", props.get("ro.ecarx.os.version"),
                "settings.zeekr_os_version", fpFirstSetting(settings, "zeekr_os_version"),
                "settings.os_version", fpFirstSetting(settings, "os_version"),
                "ota_version", otaResolved[0],
                "ecarx.getOSID", ecarx.get("getOSID"),
                "build.display", Build.DISPLAY
        );
        String[] swResolved = AnalyticsPolicy.fpFirstLabeledVersion(
                "zeekr_core.getSoftwareVersion", zeekrCore.get("getSoftwareVersion"),
                "car_device.getSoftwareVersion", carDev.get("getSoftwareVersion"),
                "ecarx.getMpuSoftwareVersion", ecarx.get("getMpuSoftwareVersion"),
                "prop.ro.zeekr.software.version", props.get("ro.zeekr.software.version"),
                "prop.ro.build.software.version", props.get("ro.build.software.version"),
                "prop.ro.zeekr.dhu.version", props.get("ro.zeekr.dhu.version"),
                "settings.software_version", fpFirstSetting(settings, "software_version"),
                "build.incremental", Build.VERSION.INCREMENTAL
        );

        String displayLabel = AnalyticsPolicy.fpBuildDisplayLabel(
                vehicleType, projectCode, Build.MODEL, socPlatform, vin);
        String vehicleSlug = AnalyticsPolicy.fpBuildVehicleSlug(
                vehicleType, projectCode, Build.MODEL, socPlatform, vin);

        // 持久化已确定的稳定车辆标识，确保崩溃快路径与正常事件归档到同一 vehicle_id
        fpPersistResolvedIdentity(app, resolvedVid[0], resolvedVid[1], vehicleSlug, displayLabel);

        JSONObject out = new JSONObject();
        try {
            out.put("vehicle_id", resolvedVid[0]);
            out.put("vehicle_id_source", resolvedVid[1]);
            out.put("vehicle_slug", vehicleSlug);
            out.put("display_label", displayLabel);
            out.put("install_id", installId);
            out.put("android_id", androidId);
            if (!vin.isEmpty()) {
                out.put("vin", vin);
            }
            if (!ihuId.isEmpty()) {
                out.put("ihu_id", ihuId);
            }
            out.put("vehicle_type", vehicleType);
            out.put("project_code", projectCode);
            out.put("vehicle_config", AnalyticsPolicy.fpFirstNonEmpty(
                    carDev.get("getVehicleTypeConfig"), zeekrCore.get("getVehicleTypeConfig"), ecarx.get("getVehicleTypeConfig")));
            out.put("soc_platform", socPlatform);
            if (!rawSoc.isEmpty() && !rawSoc.equals(socPlatform)) {
                out.put("raw_soc_platform", rawSoc);
            }
            out.put("os_version", osResolved[0]);
            out.put("ota_version", otaResolved[0]);
            out.put("software_version", swResolved[0]);
            out.put("mpu_version", AnalyticsPolicy.fpFirstNonEmpty(
                    carDev.get("getMpuSoftwareVersion"), ecarx.get("getMpuSoftwareVersion"),
                    props.get("ro.zeekr.mpu.version"), fpFirstSetting(settings, "mpu_version")));
            out.put("mcu_version", AnalyticsPolicy.fpFirstNonEmpty(
                    carDev.get("getMcuSoftwareVersion"), ecarx.get("getMcuSoftwareVersion"),
                    props.get("ro.zeekr.mcu.version"), fpFirstSetting(settings, "mcu_version")));
            out.put("dhu_type", AnalyticsPolicy.fpFirstNonEmpty(
                    carDev.get("getDhuType"), zeekrCore.get("getDhuType"),
                    props.get("ro.vendor.dhu_type"), props.get("ro.zeekr.dhu.type")));
            out.put("brand", fpSafe(Build.BRAND));
            out.put("manufacturer", fpSafe(Build.MANUFACTURER));
            out.put("model", fpSafe(Build.MODEL));
            out.put("device", fpSafe(Build.DEVICE));
            out.put("product", fpSafe(Build.PRODUCT));
            out.put("board", fpSafe(Build.BOARD));
            out.put("hardware", fpSafe(Build.HARDWARE));
            out.put("display_id", fpSafe(Build.DISPLAY));
            out.put("fingerprint", fpSafe(Build.FINGERPRINT));
            out.put("android_release", fpSafe(Build.VERSION.RELEASE));
            out.put("sdk_int", Build.VERSION.SDK_INT);
            out.put("build_incremental", fpSafe(Build.VERSION.INCREMENTAL));
            out.put("build_security_patch", fpSafe(Build.VERSION.SECURITY_PATCH));
            out.put("process_uid", Process.myUid());
            out.put("process_pid", Process.myPid());
            out.put("apk_signer_sha256", signerSha256);
            out.put("aosp_privileged_mode", false);

            DisplayMetrics dm = app.getResources().getDisplayMetrics();
            out.put("screen", dm.widthPixels + "x" + dm.heightPixels + "@" + dm.densityDpi + "dpi");
            out.put("displays", displays);

            JSONObject verSources = new JSONObject();
            if (!osResolved[1].isEmpty()) verSources.put("os_version", osResolved[1]);
            if (!otaResolved[1].isEmpty()) verSources.put("ota_version", otaResolved[1]);
            if (!swResolved[1].isEmpty()) verSources.put("software_version", swResolved[1]);
            out.put("version_sources", verSources);

            JSONObject vinTrace = new JSONObject();
            vinTrace.put("resolved_source", vinResolvedSource);
            vinTrace.put("car_device", fpVinChannelStatus(vinFromCarDev, carDev.get("getVIN"), carDev.get("getVin"), !carDev.isEmpty()));
            vinTrace.put("zeekr_coreservice", !vinFromZeekrCore.isEmpty()
                    ? "hit"
                    : ((!zeekrCoreStatus.isEmpty() && !"ok".equals(zeekrCoreStatus))
                    ? zeekrCoreStatus
                    : fpVinChannelStatus("", zeekrCore.get("getVIN"), zeekrCore.get("getOpenVIN"), !zeekrCore.isEmpty())));
            vinTrace.put("car_property_info", fpVinChannelStatus(vinFromCarInfo, carInfo.get("INFO_VIN"), null, !carInfo.isEmpty()));
            vinTrace.put("ecarx_device", fpVinChannelStatus(vinFromEcarx, ecarx.get("getVin"), ecarx.get("getVIN"), !ecarx.isEmpty()));
            vinTrace.put("system_properties", !vinFromProps.isEmpty() ? "hit" : "empty");
            out.put("vin_probe_trace", vinTrace);

            if (!props.isEmpty()) {
                out.put("system_properties", fpMapToJson(props));
            }
            if (!settings.isEmpty()) {
                out.put("system_settings", fpMapToJson(settings));
            }
            if (!pkgs.isEmpty()) {
                out.put("system_packages", fpMapToJson(pkgs));
            }
            if (!carInfo.isEmpty()) {
                out.put("car_info", fpMapToJson(carInfo));
            }
            if (!carDev.isEmpty()) {
                out.put("car_device", fpMapToJson(carDev));
            }
            if (!zeekrCore.isEmpty()) {
                out.put("zeekr_coreservice", fpMapToJson(zeekrCore));
            }
            if (!ecarx.isEmpty()) {
                out.put("ecarx_device", fpMapToJson(ecarx));
            }
        } catch (Throwable ignored) {
        }
        return out;
    }

    /** 仅检测普通三方应用合法声明的运行时权限与系统能力开关，绝不检查任何 AOSP PRIV_* 权限。 */
    public static JSONObject fpCollectStandardPermissions(Context context) {
        Context app = context.getApplicationContext();
        JSONObject out = new JSONObject();
        try {
            out.put("ACCESS_FINE_LOCATION", fpHasPerm(app, "android.permission.ACCESS_FINE_LOCATION"));
            out.put("ACCESS_COARSE_LOCATION", fpHasPerm(app, "android.permission.ACCESS_COARSE_LOCATION"));
            out.put("RECORD_AUDIO", fpHasPerm(app, "android.permission.RECORD_AUDIO"));
            out.put("CAMERA", fpHasPerm(app, "android.permission.CAMERA"));
            int sdk = Build.VERSION.SDK_INT;
            if (sdk >= 31) {
                out.put("BLUETOOTH_CONNECT", fpHasPerm(app, "android.permission.BLUETOOTH_CONNECT"));
            }
            if (sdk >= 33) {
                out.put("NEARBY_WIFI_DEVICES", fpHasPerm(app, "android.permission.NEARBY_WIFI_DEVICES"));
                out.put("POST_NOTIFICATIONS", fpHasPerm(app, "android.permission.POST_NOTIFICATIONS"));
            }
            if (sdk <= 32) {
                out.put("READ_EXTERNAL_STORAGE", fpHasPerm(app, "android.permission.READ_EXTERNAL_STORAGE"));
            }
            if (sdk >= 37) {
                out.put("ACCESS_LOCAL_NETWORK", fpHasPerm(app, "android.permission.ACCESS_LOCAL_NETWORK"));
            }
            out.put("CAR_SPEED", fpHasPerm(app, "android.car.permission.CAR_SPEED"));
            out.put("CAR_POWERTRAIN", fpHasPerm(app, "android.car.permission.CAR_POWERTRAIN"));
            out.put("CAR_ENERGY", fpHasPerm(app, "android.car.permission.CAR_ENERGY"));
            out.put("CAR_MILEAGE", fpHasPerm(app, "android.car.permission.CAR_MILEAGE"));
            out.put("CAR_EXTERIOR_ENVIRONMENT", fpHasPerm(app, "android.car.permission.CAR_EXTERIOR_ENVIRONMENT"));
            out.put("CAR_TIRES", fpHasPerm(app, "android.car.permission.CAR_TIRES"));
            out.put("SYSTEM_ALERT_WINDOW", Settings.canDrawOverlays(app));
            out.put("WRITE_SETTINGS", Settings.System.canWrite(app));
            boolean locEnabled = false;
            try {
                LocationManager lm = (LocationManager) app.getSystemService(Context.LOCATION_SERVICE);
                if (lm != null) {
                    locEnabled = Build.VERSION.SDK_INT >= 28
                            ? lm.isLocationEnabled()
                            : lm.isProviderEnabled(LocationManager.GPS_PROVIDER);
                }
            } catch (Throwable ignored) {
            }
            out.put("SYSTEM_LOCATION_ENABLED", locEnabled);
        } catch (Throwable ignored) {
        }
        return out;
    }

    private static boolean fpHasPerm(Context app, String perm) {
        try {
            return app.checkSelfPermission(perm) == PackageManager.PERMISSION_GRANTED;
        } catch (Throwable ignored) {
            return false;
        }
    }

    /** 供崩溃快路径零 IPC 读取最近一次已确定的稳定车辆标识，未命中时再兜底 install_id。 */
    public static String[] fpReadCachedVehicleIdentity(Context context) {
        Context app = context.getApplicationContext();
        try {
            SharedPreferences sp = app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            String vid = AnalyticsPolicy.fpSafeTrim(sp.getString(KEY_CACHED_VID, ""));
            String src = AnalyticsPolicy.fpSafeTrim(sp.getString(KEY_CACHED_VID_SRC, ""));
            String slug = AnalyticsPolicy.fpSafeTrim(sp.getString(KEY_CACHED_SLUG, ""));
            String label = AnalyticsPolicy.fpSafeTrim(sp.getString(KEY_CACHED_LABEL, ""));
            if (!vid.isEmpty()) {
                return new String[] { vid, src.isEmpty() ? "cached" : src, slug, label };
            }
        } catch (Throwable ignored) {
        }
        String installId = fpGetInstallId(app);
        String[] fallback = AnalyticsPolicy.fpResolveVehicleId("", "", "", installId);
        return new String[] {
                fallback[0],
                fallback[1],
                AnalyticsPolicy.fpSanitizeSlug(Build.MODEL, "unknown_vehicle", 64),
                Build.MODEL == null ? "未知设备" : Build.MODEL
        };
    }

    private static void fpPersistResolvedIdentity(
            Context app, String vehicleId, String source, String slug, String displayLabel) {
        if (vehicleId == null || vehicleId.isEmpty()) {
            return;
        }
        try {
            app.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(KEY_CACHED_VID, vehicleId)
                    .putString(KEY_CACHED_VID_SRC, source == null ? "" : source)
                    .putString(KEY_CACHED_SLUG, slug == null ? "" : slug)
                    .putString(KEY_CACHED_LABEL, displayLabel == null ? "" : displayLabel)
                    .apply();
        } catch (Throwable ignored) {
        }
    }

    private static void fpProbeOptionalCarApisCached(final Context app) {
        long now = SystemClock.elapsedRealtime();
        boolean needsRetry = !cachedIpcUseful || (cachedZeekrCoreRetryable && cachedZeekrCoreAttempts < 3);
        if (cachedCarDevice != null && (!needsRetry || (now - cachedIpcAtMs) < EMPTY_IPC_RETRY_MS)) {
            return;
        }
        synchronized (IPC_LOCK) {
            now = SystemClock.elapsedRealtime();
            needsRetry = !cachedIpcUseful || (cachedZeekrCoreRetryable && cachedZeekrCoreAttempts < 3);
            if (cachedCarDevice != null && (!needsRetry || (now - cachedIpcAtMs) < EMPTY_IPC_RETRY_MS)) {
                return;
            }
            // 单任务在途保护：若前一次车机 Binder 探测仍卡在厂商服务中，绝不反复派生新线程
            if (!PROBE_IN_FLIGHT.compareAndSet(false, true)) {
                if (cachedCarDevice == null) {
                    cachedCarDevice = Collections.emptyMap();
                    cachedCarInfo = Collections.emptyMap();
                    cachedEcarx = Collections.emptyMap();
                    cachedZeekrCore = Collections.emptyMap();
                    cachedZeekrCoreStatus = "in_flight";
                    cachedIpcAtMs = SystemClock.elapsedRealtime();
                }
                return;
            }
            final Map<String, String> carDevOut = new LinkedHashMap<String, String>();
            final Map<String, String> carInfoOut = new LinkedHashMap<String, String>();
            final Map<String, String> ecarxOut = new LinkedHashMap<String, String>();
            final Map<String, String> zeekrCoreOut = new LinkedHashMap<String, String>();
            final String[] zeekrCoreStatusHolder = new String[] { "" };
            final CountDownLatch latch = new CountDownLatch(1);
            Thread probeThread = new Thread(new Runnable() {
                @Override
                public void run() {
                    try {
                        fpProbeCarServiceSilent(app, carDevOut, carInfoOut);
                        zeekrCoreStatusHolder[0] = fpProbeZeekrCoreServiceSilent(app, zeekrCoreOut);
                        fpProbeEcarxSilent(app, ecarxOut);
                        // 探测最终完成后，仅发布不可变快照（即使主等待方已超时，后续请求也可安全读到完整只读快照）
                        Map<String, String> immDev = Collections.unmodifiableMap(new LinkedHashMap<String, String>(carDevOut));
                        Map<String, String> immInfo = Collections.unmodifiableMap(new LinkedHashMap<String, String>(carInfoOut));
                        Map<String, String> immEcarx = Collections.unmodifiableMap(new LinkedHashMap<String, String>(ecarxOut));
                        Map<String, String> immCore = Collections.unmodifiableMap(new LinkedHashMap<String, String>(zeekrCoreOut));
                        cachedCarDevice = immDev;
                        cachedCarInfo = immInfo;
                        cachedEcarx = immEcarx;
                        cachedZeekrCore = immCore;
                        String st = zeekrCoreStatusHolder[0];
                        cachedZeekrCoreStatus = st;
                        cachedZeekrCoreAttempts++;
                        boolean infoUseful = !fpFilterStubCarInfo(immInfo.get("INFO_MODEL")).isEmpty()
                                || !AnalyticsPolicy.fpFirstValidVin(immInfo.get("INFO_VIN")).isEmpty();
                        boolean hasValidVin = !AnalyticsPolicy.fpFirstValidVin(
                                immDev.get("getVIN"),
                                immDev.get("getVin"),
                                immInfo.get("INFO_VIN"),
                                immEcarx.get("getVin"),
                                immEcarx.get("getVIN")).isEmpty();
                        // 仅对暂时性失败（绑定超时/初始化中/空响应）允许最多 3 次退避重试；
                        // 若已通过其他通道拿到真实 VIN 且 zeekr_coreservice 返回 no_device_service，则不再重复绑定重试
                        boolean zeekrTransient = "bind_timeout".equals(st)
                                || ("no_device_service".equals(st) && !hasValidVin)
                                || "init_failed".equals(st) || "empty".equals(st) || "error".equals(st);
                        cachedZeekrCoreRetryable = immCore.isEmpty() && zeekrTransient;
                        cachedIpcUseful = !immDev.isEmpty() || infoUseful || !immEcarx.isEmpty() || !immCore.isEmpty();
                        cachedIpcAtMs = SystemClock.elapsedRealtime();
                    } catch (Throwable ignored) {
                    } finally {
                        PROBE_IN_FLIGHT.set(false);
                        latch.countDown();
                    }
                }
            }, "fp-car-probe");
            probeThread.setDaemon(true);
            probeThread.start();
            boolean finished = false;
            try {
                finished = latch.await(3200L, TimeUnit.MILLISECONDS);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            // 超时时绝不发布仍在后台写入的可变 Map，仅发布独立空快照
            if (!finished && cachedCarDevice == null) {
                cachedCarDevice = Collections.emptyMap();
                cachedCarInfo = Collections.emptyMap();
                cachedEcarx = Collections.emptyMap();
                cachedZeekrCore = Collections.emptyMap();
                cachedZeekrCoreStatus = "timeout";
                cachedIpcUseful = false;
                cachedIpcAtMs = SystemClock.elapsedRealtime();
            }
        }
    }

    private static void fpProbeCarServiceSilent(Context app, Map<String, String> carDevOut, Map<String, String> carInfoOut) {
        Object car = null;
        try {
            Class<?> carCls = Class.forName("android.car.Car");
            car = fpCreateCarWithLifecycle(carCls, app);
            if (car == null) {
                return;
            }
            Method getMgr = carCls.getMethod("getCarManager", String.class);
            // 1. AAOS 标准 CarPropertyManager（普通权限 android.car.permission.CAR_INFO，无需 AOSP 签名）
            try {
                Object propMgr = getMgr.invoke(car, "property");
                if (propMgr != null) {
                    Method getProp = propMgr.getClass().getMethod("getProperty", Class.class, int.class, int.class);
                    fpPutIfNonEmpty(carInfoOut, "INFO_VIN", fpReadCarPropString(propMgr, getProp, VEHICLE_PROP_INFO_VIN));
                    fpPutIfNonEmpty(carInfoOut, "INFO_MAKE", fpReadCarPropString(propMgr, getProp, VEHICLE_PROP_INFO_MAKE));
                    fpPutIfNonEmpty(carInfoOut, "INFO_MODEL", fpReadCarPropString(propMgr, getProp, VEHICLE_PROP_INFO_MODEL));
                    fpPutIfNonEmpty(carInfoOut, "INFO_MODEL_TRIM", fpReadCarPropString(propMgr, getProp, VEHICLE_PROP_INFO_MODEL_TRIM));
                }
            } catch (Throwable ignored) {
            }
            // 2. AAOS 标准 CarInfoManager 兜底
            try {
                Object infoMgr = getMgr.invoke(car, "info");
                if (infoMgr != null) {
                    for (String name : OPTIONAL_CAR_INFO_METHODS) {
                        try {
                            Object v = infoMgr.getClass().getMethod(name).invoke(infoMgr);
                            if (v != null) {
                                fpPutIfNonEmpty(carInfoOut, name, String.valueOf(v));
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
            // 3. 极氪 Car car_device 只读属性（原版普通签名实车可用通道）
            try {
                Object devMgr = getMgr.invoke(car, "car_device");
                if (devMgr != null) {
                    fpInvokeConnectIfPresent(devMgr);
                    for (String name : OPTIONAL_CAR_DEVICE_METHODS) {
                        try {
                            Object v = devMgr.getClass().getMethod(name).invoke(devMgr);
                            if (v != null) {
                                String s = String.valueOf(v).trim();
                                if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) {
                                    carDevOut.put(name, s);
                                }
                            }
                        } catch (Throwable ignored) {
                        }
                    }
                }
            } catch (Throwable ignored) {
            }
        } catch (Throwable ignored) {
        } finally {
            if (car != null) {
                try {
                    car.getClass().getMethod("disconnect").invoke(car);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    /** 优先走 4 参数 Car.createCar(..., CarServiceLifecycleListener) 等待 CarService 就绪，不兼容时回退单参 createCar。 */
    private static Object fpCreateCarWithLifecycle(Class<?> carCls, Context app) {
        try {
            Class<?> listenerCls = Class.forName("android.car.Car$CarServiceLifecycleListener");
            final CountDownLatch readyLatch = new CountDownLatch(1);
            Object listener = Proxy.newProxyInstance(
                    listenerCls.getClassLoader(),
                    new Class<?>[] { listenerCls },
                    new InvocationHandler() {
                        @Override
                        public Object invoke(Object proxy, Method method, Object[] args) {
                            String name = method.getName();
                            if ("onLifecycleChanged".equals(name) && args != null && args.length >= 2) {
                                if (Boolean.TRUE.equals(args[1])) {
                                    readyLatch.countDown();
                                }
                                return null;
                            }
                            if ("toString".equals(name)) return "FpCarLifecycleListener";
                            if ("hashCode".equals(name)) return Integer.valueOf(System.identityHashCode(proxy));
                            if ("equals".equals(name)) return Boolean.valueOf(args != null && args.length == 1 && proxy == args[0]);
                            return null;
                        }
                    });
            Method m4 = carCls.getMethod("createCar", Context.class, Handler.class, long.class, listenerCls);
            Object car = m4.invoke(null, app, null, Long.valueOf(0L), listener);
            if (car != null) {
                boolean ready = false;
                try {
                    ready = readyLatch.await(1500L, TimeUnit.MILLISECONDS);
                } catch (InterruptedException ignored) {
                    Thread.currentThread().interrupt();
                }
                if (ready || fpIsCarConnected(car)) {
                    return car;
                }
                try {
                    car.getClass().getMethod("disconnect").invoke(car);
                } catch (Throwable ignored) {
                }
            }
            // 4 参 API 存在但冷启动超时或返回空，不穿透 1 参阻塞重载
            return null;
        } catch (Throwable t) {
            Throwable cause = (t instanceof InvocationTargetException && t.getCause() != null) ? t.getCause() : t;
            if (!(cause instanceof NoSuchMethodException) && !(cause instanceof ClassNotFoundException)) {
                return null;
            }
        }
        try {
            Object car = carCls.getMethod("createCar", Context.class).invoke(null, app);
            if (car != null) {
                if (fpIsCarConnected(car)) {
                    return car;
                }
                try {
                    car.getClass().getMethod("disconnect").invoke(car);
                } catch (Throwable ignored) {
                }
            }
            return null;
        } catch (Throwable ignored) {
            return null;
        }
    }

    private static boolean fpIsCarConnected(Object car) {
        if (car == null) {
            return false;
        }
        try {
            Object res = car.getClass().getMethod("isConnected").invoke(car);
            return Boolean.TRUE.equals(res);
        } catch (Throwable ignored) {
            return true;
        }
    }

    /**
     * 第五通道：一次性只读探测极氪 CoreService (com.zeekr.coreservice.CoreService) 公开 device 模块。
     * 直接走标准 Android Binder Parcel 协议（零三方 SDK 依赖），严格限 1.5s 超时并在 finally 立即注销回调与解绑，
     * 绝不滞留 ServiceConnection 或触发特权权限异常。
     */
    private static String fpProbeZeekrCoreServiceSilent(Context app, Map<String, String> out) {
        final AtomicReference<IBinder> remoteRef = new AtomicReference<IBinder>(null);
        final CountDownLatch bindLatch = new CountDownLatch(1);
        final CountDownLatch availLatch = new CountDownLatch(1);
        final CountDownLatch deviceReadyLatch = new CountDownLatch(1);
        final AtomicBoolean hasDeviceSvc = new AtomicBoolean(false);

        final Binder callbackStub = new Binder() {
            @Override
            protected boolean onTransact(int code, Parcel data, Parcel reply, int flags) {
                try {
                    if (code == INTERFACE_TRANSACTION) {
                        if (reply != null) {
                            reply.writeString(ZEEKR_CB_DESCRIPTOR);
                        }
                        return true;
                    }
                    if (code == ZEEKR_CB_ON_CONNECTED) {
                        data.enforceInterface(ZEEKR_CB_DESCRIPTOR);
                        String svc = data.readString();
                        if ("device".equals(svc)) {
                            deviceReadyLatch.countDown();
                        }
                        return true;
                    }
                    if (code == ZEEKR_CB_AVAILABLE_SERVICES) {
                        data.enforceInterface(ZEEKR_CB_DESCRIPTOR);
                        ArrayList<String> list = data.createStringArrayList();
                        if (list != null && list.contains("device")) {
                            hasDeviceSvc.set(true);
                        }
                        availLatch.countDown();
                        return true;
                    }
                } catch (Throwable ignored) {
                }
                return true;
            }
        };

        ServiceConnection conn = new ServiceConnection() {
            @Override
            public void onServiceConnected(ComponentName name, IBinder service) {
                remoteRef.set(service);
                bindLatch.countDown();
            }

            @Override
            public void onServiceDisconnected(ComponentName name) {
                remoteRef.set(null);
            }
        };

        boolean bound = false;
        boolean cbRegistered = false;
        try {
            Intent intent = new Intent().setComponent(
                    new ComponentName("com.zeekr.coreservice", "com.zeekr.coreservice.CoreService"));
            bound = app.bindService(intent, conn, Context.BIND_AUTO_CREATE);
            if (!bound) {
                return "absent";
            }
            if (!bindLatch.await(700L, TimeUnit.MILLISECONDS)) {
                return "bind_timeout";
            }
            IBinder remote = remoteRef.get();
            if (remote == null) {
                return "null_binder";
            }
            // 注册回调获取可用服务列表
            if (!fpZeekrCoreTransactBinder(remote, ZEEKR_TX_ADD_CB, callbackStub)) {
                return "callback_denied";
            }
            cbRegistered = true;
            availLatch.await(600L, TimeUnit.MILLISECONDS);
            if (!hasDeviceSvc.get()) {
                return "no_device_service";
            }
            // 初始化只读 device 模块
            if (!fpZeekrCoreInitDevice(remote)) {
                return "init_failed";
            }
            deviceReadyLatch.await(350L, TimeUnit.MILLISECONDS);

            for (String method : ZEEKR_CORE_DEVICE_METHODS) {
                String val = fpZeekrCoreCallDeviceString(remote, method);
                if (val == null && ("getVIN".equals(method) || "getOpenVIN".equals(method))) {
                    // 子服务首次初始化中偶发 301/316，短暂等待后补读一次
                    try {
                        Thread.sleep(150L);
                    } catch (InterruptedException ignored) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                    val = fpZeekrCoreCallDeviceString(remote, method);
                }
                if (val != null && !val.isEmpty() && !"null".equalsIgnoreCase(val)) {
                    out.put(method, val);
                }
            }
            return out.isEmpty() ? "empty" : "ok";
        } catch (SecurityException se) {
            return "denied";
        } catch (Throwable t) {
            return "error";
        } finally {
            IBinder remote = remoteRef.get();
            if (cbRegistered && remote != null) {
                fpZeekrCoreTransactBinder(remote, ZEEKR_TX_REMOVE_CB, callbackStub);
            }
            if (bound) {
                try {
                    app.unbindService(conn);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static boolean fpZeekrCoreTransactBinder(IBinder remote, int txCode, IBinder cb) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(ZEEKR_CORE_DESCRIPTOR);
            data.writeStrongBinder(cb);
            if (!remote.transact(txCode, data, reply, 0)) {
                return false;
            }
            reply.readException();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static boolean fpZeekrCoreInitDevice(IBinder remote) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(ZEEKR_CORE_DESCRIPTOR);
            data.writeStringArray(new String[] { "device" });
            if (!remote.transact(ZEEKR_TX_INIT, data, reply, 0)) {
                return false;
            }
            reply.readException();
            return true;
        } catch (Throwable ignored) {
            return false;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static String fpZeekrCoreCallDeviceString(IBinder remote, String method) {
        Parcel data = Parcel.obtain();
        Parcel reply = Parcel.obtain();
        try {
            data.writeInterfaceToken(ZEEKR_CORE_DESCRIPTOR);
            data.writeInt(1); // ZeekrPlatformMessage non-null
            data.writeString("device");
            data.writeString("device");
            data.writeString(method);
            data.writeByteArray(null);
            data.writeByteArray(null);
            if (!remote.transact(ZEEKR_TX_CALL, data, reply, 0)) {
                return null;
            }
            reply.readException();
            if (reply.readInt() == 0) {
                return null;
            }
            int code = reply.readInt();
            reply.readString(); // mMsg
            reply.createByteArray(); // mAttachInfo
            String retCls = reply.readString(); // writeParcelableCreator(ServiceRetMessage)
            if (retCls == null || retCls.isEmpty()) {
                return null;
            }
            int svcCode = reply.readInt();
            reply.readString(); // ServiceRetMessage.mMsg
            byte[] payload = reply.createByteArray();
            if ((code != 0 && code != 200) || (svcCode != 0 && svcCode != 200)) {
                return null;
            }
            return AnalyticsPolicy.fpDecodeProtoField1String(payload);
        } catch (Throwable ignored) {
            return null;
        } finally {
            reply.recycle();
            data.recycle();
        }
    }

    private static String fpVinChannelStatus(String validVin, String raw1, String raw2, boolean channelReachable) {
        if (validVin != null && !validVin.isEmpty()) {
            return "hit";
        }
        String r1 = raw1 == null ? "" : raw1.trim();
        String r2 = raw2 == null ? "" : raw2.trim();
        if (!r1.isEmpty() || !r2.isEmpty()) {
            return "invalid_format";
        }
        return channelReachable ? "empty" : "unavailable";
    }

    private static String fpFilterStubCarInfo(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if ("Speedy Model".equalsIgnoreCase(s) || "Toy Vehicle".equalsIgnoreCase(s)) {
            return "";
        }
        return s;
    }

    private static String fpFilterNumericOnlyVersion(String raw) {
        if (raw == null) {
            return "";
        }
        String s = raw.trim();
        if (s.isEmpty()) {
            return "";
        }
        boolean allDigits = true;
        for (int i = 0; i < s.length(); i++) {
            if (!Character.isDigit(s.charAt(i))) {
                allDigits = false;
                break;
            }
        }
        // 排除 persist.sys.hmi.version="50" 这类纯短数字内部版本号，避免覆盖真实 OS/OTA 版本
        return (allDigits && s.length() <= 4) ? "" : s;
    }

    private static void fpProbeEcarxSilent(Context app, Map<String, String> ecarxOut) {
        if (ecarxDeviceBlocked) {
            return;
        }
        Object dev = null;
        try {
            Class<?> devCls = Class.forName("com.ecarx.xui.adaptapi.device.Device");
            dev = devCls.getMethod("create", Context.class).invoke(null, app);
            if (dev == null) {
                return;
            }
            fpInvokeConnectIfPresent(dev);
            // 兼容异步建立 Binder 的极氪固件，短暂等待后再只读取值
            try {
                Thread.sleep(150L);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
            for (String name : OPTIONAL_ECARX_METHODS) {
                try {
                    Object v = dev.getClass().getMethod(name).invoke(dev);
                    if (v != null) {
                        String s = String.valueOf(v).trim();
                        if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) {
                            ecarxOut.put(name, s);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (ClassNotFoundException e) {
            ecarxDeviceBlocked = true;
        } catch (NoSuchMethodException e) {
            ecarxDeviceBlocked = true;
        } catch (SecurityException e) {
            ecarxDeviceBlocked = true;
        } catch (Throwable ignored) {
        } finally {
            if (dev != null) {
                try {
                    dev.getClass().getMethod("disconnect").invoke(dev);
                } catch (Throwable ignored) {
                }
            }
        }
    }

    private static String fpReadCarPropString(Object propMgr, Method getProp, int propId) {
        try {
            Object valObj = getProp.invoke(propMgr, String.class, propId, 0);
            if (valObj != null) {
                Object raw = valObj.getClass().getMethod("getValue").invoke(valObj);
                if (raw instanceof String) {
                    String s = ((String) raw).trim();
                    if (!s.isEmpty() && !"null".equalsIgnoreCase(s)) {
                        return s;
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        return "";
    }

    private static void fpInvokeConnectIfPresent(Object target) {
        try {
            Method m = target.getClass().getMethod("connect");
            if (m.getParameterTypes().length == 0) {
                m.invoke(target);
            }
        } catch (Throwable ignored) {
        }
    }

    /** 判断当前设备是否疑似极氪/吉利/亿咖通系车机，仅在此类设备上读取 ro.vendor.dhu_type。 */
    public static boolean fpShouldProbeZeekrVendorDhuProp(
            String brand,
            String manufacturer,
            String model,
            String device,
            String product,
            String fingerprint,
            Map<String, String> collectedProps) {
        StringBuilder combined = new StringBuilder();
        if (brand != null) combined.append(brand).append(' ');
        if (manufacturer != null) combined.append(manufacturer).append(' ');
        if (model != null) combined.append(model).append(' ');
        if (device != null) combined.append(device).append(' ');
        if (product != null) combined.append(product).append(' ');
        if (fingerprint != null) combined.append(fingerprint);
        String lower = combined.toString().toLowerCase(Locale.US);
        for (String marker : ZEEKR_VENDOR_MARKERS) {
            if (lower.contains(marker)) {
                return true;
            }
        }
        if (collectedProps != null && !collectedProps.isEmpty()) {
            for (Map.Entry<String, String> e : collectedProps.entrySet()) {
                String k = e.getKey();
                String v = e.getValue();
                if (k == null || v == null || v.trim().isEmpty()) {
                    continue;
                }
                if ("persist.sys.vehiclecode".equals(k)
                        || "persist.sys.platform.name".equals(k)
                        || k.startsWith("ro.zeekr.")
                        || k.startsWith("ro.ecarx.")
                        || k.startsWith("persist.zeekr.")
                        || k.startsWith("persist.sys.zeekr.")) {
                    return true;
                }
            }
        }
        return false;
    }

    private static Map<String, String> fpReadSystemPropsCached() {
        if (cachedProps != null) {
            return cachedProps;
        }
        Map<String, String> map = new LinkedHashMap<String, String>();
        try {
            Class<?> spCls = Class.forName("android.os.SystemProperties");
            Method get = spCls.getMethod("get", String.class, String.class);
            for (String key : SAFE_SYSTEM_PROPS) {
                try {
                    Object val = get.invoke(null, key, "");
                    if (val instanceof String) {
                        String s = ((String) val).trim();
                        if (!s.isEmpty()) {
                            map.put(key, s);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
            if (fpShouldProbeZeekrVendorDhuProp(
                    Build.BRAND, Build.MANUFACTURER, Build.MODEL, Build.DEVICE, Build.PRODUCT, Build.FINGERPRINT, map)) {
                try {
                    Object val = get.invoke(null, ZEEKR_VENDOR_DHU_TYPE_PROP, "");
                    if (val instanceof String) {
                        String s = ((String) val).trim();
                        if (!s.isEmpty()) {
                            map.put(ZEEKR_VENDOR_DHU_TYPE_PROP, s);
                        }
                    }
                } catch (Throwable ignored) {
                }
            }
        } catch (Throwable ignored) {
        }
        cachedProps = map;
        return map;
    }

    private static Map<String, String> fpReadSettingsCached(Context app) {
        if (cachedSettings != null) {
            return cachedSettings;
        }
        Map<String, String> map = new LinkedHashMap<String, String>();
        for (String key : SAFE_SETTINGS_KEYS) {
            try {
                String gv = Settings.Global.getString(app.getContentResolver(), key);
                if (gv != null && !gv.trim().isEmpty()) {
                    map.put("global." + key, gv.trim());
                }
            } catch (Throwable ignored) {
            }
            try {
                String sv = Settings.System.getString(app.getContentResolver(), key);
                if (sv != null && !sv.trim().isEmpty()) {
                    map.put("system." + key, sv.trim());
                }
            } catch (Throwable ignored) {
            }
        }
        cachedSettings = map;
        return map;
    }

    private static Map<String, String> fpReadPackagesCached(Context app) {
        if (cachedPackages != null) {
            return cachedPackages;
        }
        Map<String, String> map = new LinkedHashMap<String, String>();
        try {
            PackageManager pm = app.getPackageManager();
            if (pm != null) {
                for (String pkg : SAFE_CAR_PACKAGES) {
                    try {
                        PackageInfo pi = pm.getPackageInfo(pkg, 0);
                        if (pi != null) {
                            String vn = fpSafe(pi.versionName).trim();
                            long vc = Build.VERSION.SDK_INT >= 28 ? pi.getLongVersionCode() : pi.versionCode;
                            if (!vn.isEmpty() || vc > 0L) {
                                map.put(pkg, vn + " (code " + vc + ")");
                            }
                        }
                    } catch (Throwable ignored) {
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        cachedPackages = map;
        return map;
    }

    private static String fpReadAndroidIdCached(Context app) {
        if (cachedAndroidId != null) {
            return cachedAndroidId;
        }
        String val = "";
        try {
            String raw = Settings.Secure.getString(app.getContentResolver(), Settings.Secure.ANDROID_ID);
            if (raw != null) {
                val = raw.trim();
            }
        } catch (Throwable ignored) {
        }
        cachedAndroidId = val;
        return val;
    }

    @SuppressWarnings("deprecation")
    private static String fpReadSignerSha256Cached(Context app) {
        if (cachedSignerSha256 != null) {
            return cachedSignerSha256;
        }
        String hex = "";
        try {
            PackageManager pm = app.getPackageManager();
            Signature sig = null;
            if (Build.VERSION.SDK_INT >= 28) {
                PackageInfo pi = pm.getPackageInfo(app.getPackageName(), PackageManager.GET_SIGNING_CERTIFICATES);
                if (pi.signingInfo != null) {
                    SigningInfo si = pi.signingInfo;
                    Signature[] arr = si.hasMultipleSigners()
                            ? si.getApkContentsSigners()
                            : si.getSigningCertificateHistory();
                    if (arr != null && arr.length > 0) {
                        sig = arr[0];
                    }
                }
            } else {
                PackageInfo pi = pm.getPackageInfo(app.getPackageName(), PackageManager.GET_SIGNATURES);
                if (pi.signatures != null && pi.signatures.length > 0) {
                    sig = pi.signatures[0];
                }
            }
            if (sig != null) {
                byte[] digest = MessageDigest.getInstance("SHA-256").digest(sig.toByteArray());
                StringBuilder sb = new StringBuilder(digest.length * 2);
                for (byte b : digest) {
                    sb.append(String.format(Locale.US, "%02x", b & 0xFF));
                }
                hex = sb.toString();
            }
        } catch (Throwable ignored) {
        }
        cachedSignerSha256 = hex;
        return hex;
    }

    @SuppressWarnings("deprecation")
    private static JSONArray fpReadDisplaysCached(Context app) {
        if (cachedDisplays != null) {
            return cachedDisplays;
        }
        JSONArray arr = new JSONArray();
        try {
            DisplayManager dm = (DisplayManager) app.getSystemService(Context.DISPLAY_SERVICE);
            if (dm != null) {
                Display[] displays = dm.getDisplays();
                if (displays != null) {
                    for (Display d : displays) {
                        DisplayMetrics m = new DisplayMetrics();
                        try {
                            d.getRealMetrics(m);
                        } catch (Throwable ignored) {
                        }
                        arr.put("#" + d.getDisplayId() + " " + fpSafe(d.getName())
                                + " (" + m.widthPixels + "x" + m.heightPixels + "@" + m.densityDpi + ")");
                    }
                }
            }
        } catch (Throwable ignored) {
        }
        cachedDisplays = arr;
        return arr;
    }

    private static String fpFirstSetting(Map<String, String> settings, String key) {
        String g = settings.get("global." + key);
        return (g != null && !g.isEmpty()) ? g : settings.get("system." + key);
    }

    private static void fpPutIfNonEmpty(Map<String, String> map, String key, String value) {
        if (value != null && !value.trim().isEmpty()) {
            map.put(key, value.trim());
        }
    }

    private static JSONObject fpMapToJson(Map<String, String> map) {
        JSONObject obj = new JSONObject();
        for (Map.Entry<String, String> e : map.entrySet()) {
            try {
                obj.put(e.getKey(), e.getValue());
            } catch (Throwable ignored) {
            }
        }
        return obj;
    }

    private static String fpSafe(String s) {
        return s == null ? "" : s;
    }
}
