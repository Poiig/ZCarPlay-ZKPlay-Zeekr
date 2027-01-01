package com.shilapi.xcertplay.transport;

@kotlin.Metadata(d1 = {"\u0000J\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0002\b\u0003\n\u0002\u0010\u000e\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0006\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0002\b\u0002\n\u0002\u0010\u0011\n\u0002\b\u0005\n\u0002\u0010\b\n\u0002\b\u0004\bÆ\u0002\u0018\u00002\u00020\u0001:\u0002\u001e\u001fB\t\b\u0002¢\u0006\u0004\b\u0002\u0010\u0003J\u000e\u0010\u0004\u001a\u00020\u00052\u0006\u0010\u0006\u001a\u00020\u0007J\u0018\u0010\b\u001a\u00020\t2\u0006\u0010\n\u001a\u00020\u000b2\u0006\u0010\f\u001a\u00020\rH\u0002J\u0010\u0010\u000e\u001a\u00020\u00052\u0006\u0010\u000f\u001a\u00020\u0005H\u0002J\u0010\u0010\u0010\u001a\u00020\u00112\u0006\u0010\u0012\u001a\u00020\u0013H\u0002J)\u0010\u0014\u001a\u00020\u00052\u0006\u0010\u0014\u001a\u00020\u00052\u0012\u0010\u0015\u001a\n\u0012\u0006\b\u0001\u0012\u00020\u00010\u0016\"\u00020\u0001H\u0002¢\u0006\u0002\u0010\u0017R\u000e\u0010\u0018\u001a\u00020\u000bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u0019\u001a\u00020\u000bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u001a\u001a\u00020\u000bX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u001b\u001a\u00020\u001cX\u0082T¢\u0006\u0002\n\u0000R\u000e\u0010\u001d\u001a\u00020\u001cX\u0082T¢\u0006\u0002\n\u0000¨\u0006 "}, d2 = {"Lcom/shilapi/xcertplay/transport/NmeaLocationEncoder;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "<init>", "()V", "encode", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "fix", "Lcom/shilapi/xcertplay/transport/CarPlayLocationFix;", "degreesToNmea", "Lcom/shilapi/xcertplay/transport/NmeaLocationEncoder$NmeaCoordinate;", "value", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "latitude", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "checksum", "body", "ofEpochMilli", "Lcom/shilapi/xcertplay/transport/NmeaLocationEncoder$Timestamp;", "millis", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "format", "arguments", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "(Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/String;", "KNOTS_PER_METER_PER_SECOND", "MINUTES_PER_DEGREE", "MINUTE_ROUNDING_TOLERANCE", "MAX_GGA_SATELLITES", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "UNKNOWN_SATELLITES", "NmeaCoordinate", "Timestamp", "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
public final class NmeaLocationEncoder {
    public static final com.shilapi.xcertplay.transport.NmeaLocationEncoder INSTANCE = new com.shilapi.xcertplay.transport.NmeaLocationEncoder();
    private static final double KNOTS_PER_METER_PER_SECOND = 1.94384449d;
    private static final int MAX_GGA_SATELLITES = 12;
    private static final double MINUTES_PER_DEGREE = 60.0d;
    private static final double MINUTE_ROUNDING_TOLERANCE = 5.0E-5d;
    private static final int UNKNOWN_SATELLITES = 8;

    private NmeaLocationEncoder() {
    }

    public final java.lang.String encode(com.shilapi.xcertplay.transport.CarPlayLocationFix fix) {
        com.shilapi.xcertplay.transport.NmeaLocationEncoder.Timestamp timestampOfEpochMilli;
        double dMin;
        java.lang.String str;
        int iCoerceAtMost;
        java.lang.String str2;
        java.lang.String str3;
        kotlin.jvm.internal.Intrinsics.checkNotNullParameter(fix, "fix");
        java.lang.Long timestampMillis = fix.getTimestampMillis();
        if (timestampMillis == null) {
            timestampOfEpochMilli = ofEpochMilli(java.lang.System.currentTimeMillis());
        } else {
            if (timestampMillis.longValue() <= 0) {
                timestampMillis = null;
            }
            if (timestampMillis == null || (timestampOfEpochMilli = ofEpochMilli(timestampMillis.longValue())) == null) {
                timestampOfEpochMilli = ofEpochMilli(java.lang.System.currentTimeMillis());
            }
        }
        java.lang.String str4 = format("%02d%02d%02d.%02d", java.lang.Integer.valueOf(timestampOfEpochMilli.getHour()), java.lang.Integer.valueOf(timestampOfEpochMilli.getMinute()), java.lang.Integer.valueOf(timestampOfEpochMilli.getSecond()), java.lang.Integer.valueOf(timestampOfEpochMilli.getCentisecond()));
        java.lang.String str5 = format("%02d%02d%02d", java.lang.Integer.valueOf(timestampOfEpochMilli.getDay()), java.lang.Integer.valueOf(timestampOfEpochMilli.getMonth()), java.lang.Integer.valueOf(timestampOfEpochMilli.getYear() % 100));
        com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate nmeaCoordinateFpOpDegreesToNmea = fpOpDegreesToNmea(fix.fpFetchLatitudeDegrees(), true);
        com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate nmeaCoordinateFpOpDegreesToNmea2 = fpOpDegreesToNmea(fix.fpFetchLongitudeDegrees(), false);
        dMin = com.shilapi.xcertplay.location.LocationPolicyHelper.computeNmeaHdop(fix.fpFetchAccuracyMeters());
        java.lang.Double dFpFetchAltitudeMeters = fix.fpFetchAltitudeMeters();
        if (dFpFetchAltitudeMeters == null) {
            str = "0.0";
        } else {
            if (java.lang.Math.abs(dFpFetchAltitudeMeters.doubleValue()) > Double.MAX_VALUE) {
                dFpFetchAltitudeMeters = null;
            }
            if (dFpFetchAltitudeMeters != null) {
                str = INSTANCE.format("%.1f", java.lang.Double.valueOf(dFpFetchAltitudeMeters.doubleValue()));
                if (str == null) {
                    str = "0.0";
                }
            } else {
                str = "0.0";
            }
        }
        iCoerceAtMost = com.shilapi.xcertplay.location.LocationPolicyHelper.computeNmeaSatellites(fix.fpFetchSatellitesUsed());
        java.lang.String str6 = "GPGGA," + str4 + "," + nmeaCoordinateFpOpDegreesToNmea.getValue() + "," + nmeaCoordinateFpOpDegreesToNmea.fpFetchHemisphere() + "," + nmeaCoordinateFpOpDegreesToNmea2.getValue() + "," + nmeaCoordinateFpOpDegreesToNmea2.fpFetchHemisphere() + ",1," + format("%02d", java.lang.Integer.valueOf(iCoerceAtMost)) + "," + format("%.1f", java.lang.Double.valueOf(dMin)) + "," + str + ",M,0.0,M,,";
        java.lang.Double dFpFetchVelMetersPerSecond = fix.fpFetchVelMetersPerSecond();
        if (dFpFetchVelMetersPerSecond != null) {
            double dDoubleValue2 = dFpFetchVelMetersPerSecond.doubleValue();
            if (java.lang.Math.abs(dDoubleValue2) > Double.MAX_VALUE || dDoubleValue2 < 0.0d) {
                dFpFetchVelMetersPerSecond = null;
            }
            if (dFpFetchVelMetersPerSecond != null) {
                str2 = INSTANCE.format("%.2f", java.lang.Double.valueOf(dFpFetchVelMetersPerSecond.doubleValue() * KNOTS_PER_METER_PER_SECOND));
                if (str2 == null) {
                    str2 = "0.00";
                }
            } else {
                str2 = "0.00";
            }
        } else {
            str2 = "0.00";
        }
        java.lang.Double dFpFetchBearingDegrees = fix.fpFetchBearingDegrees();
        if (dFpFetchBearingDegrees == null) {
            str3 = null;
        } else {
            if (java.lang.Math.abs(dFpFetchBearingDegrees.doubleValue()) > Double.MAX_VALUE) {
                dFpFetchBearingDegrees = null;
            }
            if (dFpFetchBearingDegrees != null) {
                str3 = INSTANCE.format("%.2f", java.lang.Double.valueOf(dFpFetchBearingDegrees.doubleValue()));
            } else {
                str3 = null;
            }
        }
        if (str3 == null) {
            str3 = com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO;
        }
        java.lang.String str7 = "GPRMC," + str4 + ",A," + nmeaCoordinateFpOpDegreesToNmea.getValue() + "," + nmeaCoordinateFpOpDegreesToNmea.fpFetchHemisphere() + "," + nmeaCoordinateFpOpDegreesToNmea2.getValue() + "," + nmeaCoordinateFpOpDegreesToNmea2.fpFetchHemisphere() + "," + str2 + "," + str3 + "," + str5 + ",,";
        return "$" + str6 + "*" + checksum(str6) + "\r\n$" + str7 + "*" + checksum(str7) + "\r\n";
    }

    private final com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate fpOpDegreesToNmea(double d, boolean z) {
        java.lang.String str;
        double dAbs = java.lang.Math.abs(d);
        int i = (int) dAbs;
        double d2 = (dAbs - ((double) i)) * MINUTES_PER_DEGREE;
        if (d2 >= 59.99995d) {
            i++;
            d2 = 0.0d;
        }
        java.lang.Object[] objArr = {java.lang.Integer.valueOf(i)};
        java.lang.String str2 = z ? format("%02d", objArr) : format("%03d", objArr);
        if (z) {
            str = d >= 0.0d ? "N" : "S";
        } else {
            str = d >= 0.0d ? "E" : "W";
        }
        return new com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate(str2 + format("%07.4f", java.lang.Double.valueOf(d2)), str);
    }

    private final java.lang.String checksum(java.lang.String body) {
        int length = body.length();
        int iCharAt = 0;
        for (int i = 0; i < length; i++) {
            iCharAt ^= body.charAt(i);
        }
        return format("%02X", java.lang.Integer.valueOf(iCharAt));
    }

    private final com.shilapi.xcertplay.transport.NmeaLocationEncoder.Timestamp ofEpochMilli(long millis) {
        return new com.shilapi.xcertplay.transport.NmeaLocationEncoder.Timestamp(millis);
    }

    private final java.lang.String format(java.lang.String format, java.lang.Object... arguments) {
        kotlin.jvm.internal.StringCompanionObject stringCompanionObject = kotlin.jvm.internal.StringCompanionObject.INSTANCE;
        java.util.Locale locale = java.util.Locale.US;
        java.lang.Object[] objArrCopyOf = java.util.Arrays.copyOf(arguments, arguments.length);
        java.lang.String str = java.lang.String.format(locale, format, java.util.Arrays.copyOf(objArrCopyOf, objArrCopyOf.length));
        kotlin.jvm.internal.Intrinsics.checkNotNullExpressionValue(str, "format(...)");
        return str;
    }

    @kotlin.Metadata(d1 = {"\u0000\"\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\u000e\n\u0002\b\n\n\u0002\u0010\u000b\n\u0002\b\u0002\n\u0002\u0010\b\n\u0002\b\u0002\b\u0082\b\u0018\u00002\u00020\u0001B\u0017\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u0012\u0006\u0010\u0004\u001a\u00020\u0003¢\u0006\u0004\b\u0005\u0010\u0006J\t\u0010\n\u001a\u00020\u0003HÆ\u0003J\t\u0010\u000b\u001a\u00020\u0003HÆ\u0003J\u001d\u0010\f\u001a\u00020\u00002\b\b\u0002\u0010\u0002\u001a\u00020\u00032\b\b\u0002\u0010\u0004\u001a\u00020\u0003HÆ\u0001J\u0013\u0010\r\u001a\u00020\u000e2\b\u0010\u000f\u001a\u0004\u0018\u00010\u0001HÖ\u0003J\t\u0010\u0010\u001a\u00020\u0011HÖ\u0001J\t\u0010\u0012\u001a\u00020\u0003HÖ\u0001R\u0011\u0010\u0002\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\u0007\u0010\bR\u0011\u0010\u0004\u001a\u00020\u0003¢\u0006\b\n\u0000\u001a\u0004\b\t\u0010\b¨\u0006\u0013"}, d2 = {"Lcom/shilapi/xcertplay/transport/NmeaLocationEncoder$NmeaCoordinate;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "value", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "hemisphere", "<init>", "(Ljava/lang/String;Ljava/lang/String;)V", "getValue", "()Ljava/lang/String;", "getHemisphere", "component1", "component2", "copy", "equals", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "other", "hashCode", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "toString", "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
    private static final /* data */ class NmeaCoordinate {
        private final java.lang.String hemisphere;
        private final java.lang.String value;

        public static /* synthetic */ com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate copy$default(com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate nmeaCoordinate, java.lang.String str, java.lang.String str2, int i, java.lang.Object obj) {
            if ((i & 1) != 0) {
                str = nmeaCoordinate.value;
            }
            if ((i & 2) != 0) {
                str2 = nmeaCoordinate.hemisphere;
            }
            return nmeaCoordinate.copy(str, str2);
        }

        public final java.lang.String getValue() {
            return this.value;
        }

        public final java.lang.String getHemisphere() {
            return this.hemisphere;
        }

        public final com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate copy(java.lang.String value, java.lang.String hemisphere) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(value, "value");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(hemisphere, "hemisphere");
            return new com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate(value, hemisphere);
        }

        public boolean equals(java.lang.Object other) {
            if (this == other) {
                return true;
            }
            if (!(other instanceof com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate)) {
                return false;
            }
            com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate nmeaCoordinate = (com.shilapi.xcertplay.transport.NmeaLocationEncoder.NmeaCoordinate) other;
            return kotlin.jvm.internal.Intrinsics.areEqual(this.value, nmeaCoordinate.value) && kotlin.jvm.internal.Intrinsics.areEqual(this.hemisphere, nmeaCoordinate.hemisphere);
        }

        public int hashCode() {
            return (this.value.hashCode() * 31) + this.hemisphere.hashCode();
        }

        public java.lang.String toString() {
            return "NmeaCoordinate(value=" + this.value + ", hemisphere=" + this.hemisphere + ")";
        }

        public NmeaCoordinate(java.lang.String str, java.lang.String str2) {
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(str, "value");
            kotlin.jvm.internal.Intrinsics.checkNotNullParameter(str2, "hemisphere");
            this.value = str;
            this.hemisphere = str2;
        }

        public final java.lang.String fpFetchHemisphere() {
            return this.hemisphere;
        }

        public final java.lang.String getValue() {
            return this.value;
        }
    }

    @kotlin.Metadata(d1 = {"\u0000 \n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u000f\b\u0002\u0018\u00002\u00020\u0001B\u000f\u0012\u0006\u0010\u0002\u001a\u00020\u0003¢\u0006\u0004\b\u0004\u0010\u0005R\u000e\u0010\u0006\u001a\u00020\u0007X\u0082\u0004¢\u0006\u0002\n\u0000R\u0011\u0010\b\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\n\u0010\u000bR\u0011\u0010\f\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\r\u0010\u000bR\u0011\u0010\u000e\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u000f\u0010\u000bR\u0011\u0010\u0010\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0011\u0010\u000bR\u0011\u0010\u0012\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0013\u0010\u000bR\u0011\u0010\u0014\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0015\u0010\u000bR\u0011\u0010\u0016\u001a\u00020\t¢\u0006\b\n\u0000\u001a\u0004\b\u0017\u0010\u000b¨\u0006\u0018"}, d2 = {"Lcom/shilapi/xcertplay/transport/NmeaLocationEncoder$Timestamp;", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "millis", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "<init>", "(J)V", "fields", "Ljava/util/GregorianCalendar;", "hour", com.shilapi.xcertplay.media.HotUpdateExtensions.ID_AUTO, "getHour", "()I", "minute", "getMinute", "second", "getSecond", "centisecond", "getCentisecond", "day", "getDay", "month", "getMonth", "year", "getYear", "shared"}, k = 1, mv = {2, 2, 0}, xi = 48)
    private static final class Timestamp {
        private final int centisecond;
        private final int day;
        private final java.util.GregorianCalendar fields;
        private final int hour;
        private final int minute;
        private final int month;
        private final int second;
        private final int year;

        public Timestamp(long j) {
            java.util.GregorianCalendar gregorianCalendar = new java.util.GregorianCalendar(java.util.TimeZone.getTimeZone("UTC"), java.util.Locale.US);
            gregorianCalendar.setGregorianChange(new java.util.Date(Long.MIN_VALUE));
            gregorianCalendar.setTimeInMillis(j);
            this.fields = gregorianCalendar;
            this.hour = gregorianCalendar.get(11);
            this.minute = gregorianCalendar.get(12);
            this.second = gregorianCalendar.get(13);
            this.centisecond = gregorianCalendar.get(14) / 10;
            this.day = gregorianCalendar.get(5);
            this.month = gregorianCalendar.get(2) + 1;
            this.year = gregorianCalendar.get(1);
        }

        public final int getHour() {
            return this.hour;
        }

        public final int getMinute() {
            return this.minute;
        }

        public final int getSecond() {
            return this.second;
        }

        public final int getCentisecond() {
            return this.centisecond;
        }

        public final int getDay() {
            return this.day;
        }

        public final int getMonth() {
            return this.month;
        }

        public final int getYear() {
            return this.year;
        }
    }
}
