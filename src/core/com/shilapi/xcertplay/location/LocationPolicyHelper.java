package com.shilapi.xcertplay.location;

import android.location.Location;
import java.util.List;

/**
 * 车机定位上报策略辅助类：
 * 1. 严格限制非 GPS（network/fused）定位的精度上限（50m），杜绝无精度兜底导致车机粗定位覆盖 iPhone 原生定位（解决天气/地图显示位置偏移）。
 * 2. 将 UTC-8 HAL 时钟偏差修正限定在 8 小时 ±5 分钟窗口内，防止 7~9+ 小时前的历史缓存位置被误判为最新定位。
 * 3. 校验经纬度有限性与合法范围，限制停车锚定仅使用真实 GPS 定位并在无 GPS 时重置，并拒绝 0m 伪高精度与虚高 NMEA 锁星伪造。
 */
public final class LocationPolicyHelper {
    public static final long GPS_FRESH_MILLIS = 3000L;
    public static final long FALLBACK_FRESH_MILLIS = 5000L;
    public static final float FALLBACK_MAX_ACCURACY_METERS = 50.0f;
    public static final float COARSE_ACCURACY_METERS = 50.0f;
    public static final float GPS_MAX_ACCURACY_METERS = 200.0f;
    public static final double UNKNOWN_NMEA_HDOP = 5.0d;
    public static final int UNKNOWN_NMEA_SATELLITES = 4;
    public static final int MAX_NMEA_SATELLITES = 12;

    public static final long ZONE_SKEW_MILLIS = 28_800_000L;
    public static final long ZONE_SKEW_MIN_DELTA_MILLIS = 28_500_000L;
    public static final long ZONE_SKEW_MAX_DELTA_MILLIS = 29_100_000L;

    private LocationPolicyHelper() {
    }

    /**
     * 仅在时间差严格落在 8 小时 ±5 分钟窗口内时进行 UTC-8 时区偏差修正，
     * 避免将普通历史缓存位置（如 7 小时前或隔夜前）错误拉回到当前时间。
     */
    public static long correctedTimeMillis(long fixMillis, long nowMillis) {
        if (fixMillis <= 0L || nowMillis <= fixMillis) {
            return fixMillis;
        }
        long delta = nowMillis - fixMillis;
        if (delta >= ZONE_SKEW_MIN_DELTA_MILLIS && delta <= ZONE_SKEW_MAX_DELTA_MILLIS) {
            return fixMillis + ZONE_SKEW_MILLIS;
        }
        return fixMillis;
    }

    /**
     * 校验经纬度是否为有限数值、在合法地理范围内，且非 (0, 0) 空岛坐标。
     */
    public static boolean isPlausible(double latitude, double longitude) {
        if (!Double.isFinite(latitude) || !Double.isFinite(longitude)) {
            return false;
        }
        if (Math.abs(latitude) > 90.0d || Math.abs(longitude) > 180.0d) {
            return false;
        }
        return !(latitude == 0.0d && longitude == 0.0d);
    }

    public static boolean isGpsProvider(String provider) {
        return "gps".equals(provider);
    }

    public static boolean isValidGpsAccuracy(Float accuracyMeters) {
        if (accuracyMeters == null) {
            return true;
        }
        float v = accuracyMeters.floatValue();
        // 拒绝 0m（部分车机 HAL 未锁星/陈旧定位会返回 0.0f）与超过 200m 的粗精度
        return Float.isFinite(v) && v > 0.0f && v <= GPS_MAX_ACCURACY_METERS;
    }

    /**
     * 计算 NMEA GPGGA 的 HDOP 水平精度因子：
     * 缺少有效精度（null / 非有限 / <= 0）时返回保守值 5.0，不再伪造 1.0 高精度锁星。
     */
    public static double computeNmeaHdop(Double accuracyMeters) {
        if (accuracyMeters == null) {
            return UNKNOWN_NMEA_HDOP;
        }
        double val = accuracyMeters.doubleValue();
        if (!Double.isFinite(val) || val <= 0.0d) {
            return UNKNOWN_NMEA_HDOP;
        }
        return Math.min(50.0d, Math.max(0.5d, val / 5.0d));
    }

    /**
     * 计算 NMEA GPGGA 的卫星数量：
     * 非 GPS 来源或缺少有效卫星数（null / <= 0）时返回保守基线 4，不再伪造 8 颗强锁星。
     */
    public static int computeNmeaSatellites(Integer satellitesUsed) {
        if (satellitesUsed == null) {
            return UNKNOWN_NMEA_SATELLITES;
        }
        int val = satellitesUsed.intValue();
        if (val <= 0) {
            return UNKNOWN_NMEA_SATELLITES;
        }
        return Math.min(val, MAX_NMEA_SATELLITES);
    }

    public static boolean isValidNonGpsAccuracy(Float accuracyMeters, float maxMeters) {
        if (accuracyMeters == null) {
            return false;
        }
        float v = accuracyMeters.floatValue();
        return Float.isFinite(v) && v > 0.0f && v <= maxMeters;
    }

    /**
     * 启动时读取系统 getLastKnownLocation 缓存的准入过滤（Android Location 便捷入口）：
     * 丢弃过期缓存以及缺少精度或精度超过 50m 的非 GPS 缓存定位。
     */
    public static boolean shouldSeedLastKnownLocation(
            String provider,
            Location location,
            long ageMillis,
            long maxAgeMillis) {
        if (location == null) {
            return false;
        }
        return shouldSeedLastKnown(provider, ageMillis, maxAgeMillis, location.hasAccuracy(), location.getAccuracy());
    }

    /**
     * 启动时读取系统 getLastKnownLocation 缓存的准入过滤：
     * 丢弃过期缓存以及缺少精度或精度超过 50m 的非 GPS 缓存定位。
     */
    public static boolean shouldSeedLastKnown(
            String provider,
            long ageMillis,
            long maxAgeMillis,
            boolean hasAccuracy,
            float accuracyMeters) {
        if (provider == null || ageMillis < 0L || maxAgeMillis < 0L || ageMillis > maxAgeMillis) {
            return false;
        }
        Float acc = hasAccuracy ? Float.valueOf(accuracyMeters) : null;
        if (isGpsProvider(provider)) {
            return isValidGpsAccuracy(acc);
        }
        return isValidNonGpsAccuracy(acc, COARSE_ACCURACY_METERS);
    }

    /**
     * 仅允许真实 GPS 定位建立停车锚定，避免粗略网络定位被锁死为停车坐标。
     */
    public static boolean shouldUseParkedHold(String provider) {
        return isGpsProvider(provider);
    }

    /**
     * 直接对 Kotlin LocationSourcePolicy.Candidate 列表执行选源策略，供 LocationSourcePolicy.choose 委托调用。
     */
    public static LocationSourcePolicy.Candidate chooseCandidate(
            List<LocationSourcePolicy.Candidate> candidates,
            long maxAgeMillis,
            LocationSourceMode mode) {
        if (candidates == null || candidates.isEmpty() || mode == null || maxAgeMillis < 0L) {
            return null;
        }
        int n = candidates.size();
        String[] providers = new String[n];
        long[] ages = new long[n];
        Float[] accuracies = new Float[n];
        for (int i = 0; i < n; i++) {
            LocationSourcePolicy.Candidate c = candidates.get(i);
            if (c != null) {
                providers[i] = c.getProvider();
                ages[i] = c.fpFetchAgeMs();
                accuracies[i] = c.fpFetchAccuracyMeters();
            } else {
                providers[i] = null;
                ages[i] = -1L;
                accuracies[i] = null;
            }
        }
        int idx = chooseIndex(providers, ages, accuracies, maxAgeMillis, mode.name());
        return idx >= 0 ? candidates.get(idx) : null;
    }

    /**
     * 从候选定位数组中选出最优下标，若所有候选均过期或精度不达标则返回 -1（由 iPhone 使用自身原生定位）。
     */
    public static int chooseIndex(
            String[] providers,
            long[] agesMillis,
            Float[] accuraciesMeters,
            long maxAgeMillis,
            String modeName) {
        if (providers == null || agesMillis == null || accuraciesMeters == null || maxAgeMillis < 0L || modeName == null) {
            return -1;
        }
        int n = Math.min(providers.length, Math.min(agesMillis.length, accuraciesMeters.length));
        if (n <= 0) {
            return -1;
        }

        if ("SATELLITE_ONLY".equals(modeName)) {
            int bestIdx = -1;
            long bestAge = Long.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                long age = agesMillis[i];
                if (age < 0L || age > maxAgeMillis) {
                    continue;
                }
                if (isGpsProvider(providers[i]) && isValidGpsAccuracy(accuraciesMeters[i])) {
                    if (bestIdx < 0 || age < bestAge) {
                        bestIdx = i;
                        bestAge = age;
                    }
                }
            }
            return bestIdx;
        }

        if ("NEWEST".equals(modeName)) {
            int bestIdx = -1;
            long bestAge = Long.MAX_VALUE;
            for (int i = 0; i < n; i++) {
                long age = agesMillis[i];
                if (age < 0L || age > maxAgeMillis) {
                    continue;
                }
                boolean gps = isGpsProvider(providers[i]);
                boolean ok = gps
                        ? isValidGpsAccuracy(accuraciesMeters[i])
                        : isValidNonGpsAccuracy(accuraciesMeters[i], COARSE_ACCURACY_METERS);
                if (ok && (bestIdx < 0 || age < bestAge)) {
                    bestIdx = i;
                    bestAge = age;
                }
            }
            return bestIdx;
        }

        // 默认 SATELLITE_FIRST：
        // 1) 优先 3 秒内的有效 GPS 定位
        int bestFreshGpsIdx = -1;
        long bestFreshGpsAge = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            long age = agesMillis[i];
            if (age < 0L || age > maxAgeMillis || age > GPS_FRESH_MILLIS) {
                continue;
            }
            if (isGpsProvider(providers[i]) && isValidGpsAccuracy(accuraciesMeters[i])) {
                if (bestFreshGpsIdx < 0 || age < bestFreshGpsAge) {
                    bestFreshGpsIdx = i;
                    bestFreshGpsAge = age;
                }
            }
        }
        if (bestFreshGpsIdx >= 0) {
            return bestFreshGpsIdx;
        }

        // 2) 其次 5 秒内高精度定位（<= 50m）
        int bestAccurateIdx = -1;
        long bestAccurateAge = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            long age = agesMillis[i];
            if (age < 0L || age > maxAgeMillis || age > FALLBACK_FRESH_MILLIS) {
                continue;
            }
            Float acc = accuraciesMeters[i];
            boolean accOk = acc != null
                    && Float.isFinite(acc.floatValue())
                    && acc.floatValue() > 0.0f
                    && acc.floatValue() <= FALLBACK_MAX_ACCURACY_METERS;
            if (accOk && (bestAccurateIdx < 0 || age < bestAccurateAge)) {
                bestAccurateIdx = i;
                bestAccurateAge = age;
            }
        }
        if (bestAccurateIdx >= 0) {
            return bestAccurateIdx;
        }

        // 3) 再次窗口内的有效 GPS 定位（卫星优先于非 GPS 网络定位）
        int bestGpsIdx = -1;
        long bestGpsAge = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            long age = agesMillis[i];
            if (age < 0L || age > maxAgeMillis) {
                continue;
            }
            if (isGpsProvider(providers[i]) && isValidGpsAccuracy(accuraciesMeters[i])) {
                if (bestGpsIdx < 0 || age < bestGpsAge) {
                    bestGpsIdx = i;
                    bestGpsAge = age;
                }
            }
        }
        if (bestGpsIdx >= 0) {
            return bestGpsIdx;
        }

        // 4) 最后仅接受 50m 以内的非 GPS 定位，绝不无上限兜底粗定位
        int bestNonGpsIdx = -1;
        long bestNonGpsAge = Long.MAX_VALUE;
        for (int i = 0; i < n; i++) {
            long age = agesMillis[i];
            if (age < 0L || age > maxAgeMillis) {
                continue;
            }
            if (!isGpsProvider(providers[i]) && isValidNonGpsAccuracy(accuraciesMeters[i], COARSE_ACCURACY_METERS)) {
                if (bestNonGpsIdx < 0 || age < bestNonGpsAge) {
                    bestNonGpsIdx = i;
                    bestNonGpsAge = age;
                }
            }
        }
        return bestNonGpsIdx;
    }
}
