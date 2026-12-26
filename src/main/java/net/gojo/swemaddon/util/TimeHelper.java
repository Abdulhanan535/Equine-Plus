package net.gojo.swemaddon.util;

import net.gojo.swemaddon.SWEMAddonConfig;

public final class TimeHelper {

    private static final long TICKS_PER_DAY = 24000L;
    private static final long MS_PER_DAY = 24L * 60L * 60L * 1000L;

    private TimeHelper() {}

    public static boolean isIrlMode() {
        try {
            if (SWEMAddonConfig.SPEC.isLoaded()) {
                return SWEMAddonConfig.ENABLE_PASSAGE_OF_TIME.get();
            }
        } catch (Exception e) {

        }
        return false;
    }

    public static long daysToUnit(int days) {
        if (isIrlMode()) {
            return (long) days * MS_PER_DAY;
        }
        return (long) days * TICKS_PER_DAY;
    }

    public static long now() {
        if (isIrlMode()) {
            return System.currentTimeMillis();
        }

        return 0;
    }

    public static boolean hasElapsed(long storedValue, int durationDays) {
        if (isIrlMode()) {
            if (storedValue <= 0) return false;
            return (System.currentTimeMillis() - storedValue) >= daysToUnit(durationDays);
        }

        return storedValue >= daysToUnit(durationDays);
    }

    public static long currentDay(net.minecraft.world.entity.Entity entity) {
        if (isIrlMode()) {
            return System.currentTimeMillis() / MS_PER_DAY;
        }
        if (entity != null && entity.level() != null) {
            return entity.level().getGameTime() / TICKS_PER_DAY;
        }
        return 0L;
    }

    public static long hoursToMs(int hours) {
        return (long) hours * 60L * 60L * 1000L;
    }

    public static long stamp() {
        return isIrlMode() ? System.currentTimeMillis() : 0;
    }
}
