package net.gojo.swemaddon.util;

import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.procedures.SyncProcedure;

public final class GroomingPoints {

    public static final int MAX_PER_DAY = 11;

    public static final String TAG_POINTS = "swemaddon_groomPoints";
    public static final String TAG_POINTS_DAY = "swemaddon_groomPointsDay";
    public static final String TAG_ZERO_DAYS = "swemaddon_groomZeroDays";
    public static final String TAG_LAST_EVAL_DAY = "swemaddon_groomLastEvalDay";

    private GroomingPoints() {
    }

    public static boolean isEnabled() {
        return !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_GROOMING_TICK.get();
    }

    public static int getPoints(Entity horse) {
        if (!isEnabled() || horse == null)
            return MAX_PER_DAY;
        var data = horse.getPersistentData();
        long today = TimeHelper.currentDay(horse);
        if (data.getLong(TAG_POINTS_DAY) != today)
            return 0;
        return clamp(data.getInt(TAG_POINTS));
    }

    public static int add(Entity horse, int amount) {
        if (!isEnabled() || horse == null || amount <= 0)
            return 0;

        var data = horse.getPersistentData();
        long today = TimeHelper.currentDay(horse);
        int current = getPoints(horse);
        int updated = clamp(current + amount);
        data.putLong(TAG_POINTS_DAY, today);
        data.putInt(TAG_POINTS, updated);
        data.putInt(TAG_ZERO_DAYS, 0);

        data.putLong(TAG_LAST_EVAL_DAY, today);

        if (updated != current) {
            SyncProcedure.executeLight(horse);
        }
        return updated - current;
    }

    public static void setPoints(Entity horse, int points) {
        if (horse == null)
            return;
        var data = horse.getPersistentData();
        data.putLong(TAG_POINTS_DAY, TimeHelper.currentDay(horse));
        data.putInt(TAG_POINTS, clamp(points));
        data.putLong(TAG_LAST_EVAL_DAY, TimeHelper.currentDay(horse));
        if (points > 0)
            data.putInt(TAG_ZERO_DAYS, 0);
        SyncProcedure.executeLight(horse);
    }

    public static int getZeroDays(Entity horse) {
        if (horse == null || !isEnabled())
            return 0;
        return horse.getPersistentData().getInt(TAG_ZERO_DAYS);
    }

    public static void resetZeroDays(Entity horse) {
        if (horse != null)
            horse.getPersistentData().putInt(TAG_ZERO_DAYS, 0);
    }

    public static int evaluateDay(Entity horse) {
        if (horse == null || !isEnabled())
            return 0;

        var data = horse.getPersistentData();
        long today = TimeHelper.currentDay(horse);
        long lastEval = data.getLong(TAG_LAST_EVAL_DAY);

        if (lastEval <= 0) {

            data.putLong(TAG_LAST_EVAL_DAY, today);
            return data.getInt(TAG_ZERO_DAYS);
        }
        if (today <= lastEval)
            return data.getInt(TAG_ZERO_DAYS);

        long pointsDay = data.getLong(TAG_POINTS_DAY);
        int points = data.getInt(TAG_POINTS);
        int zero = data.getInt(TAG_ZERO_DAYS);

        for (long day = lastEval; day < today; day++) {
            int dayPoints = day == pointsDay ? points : 0;
            if (dayPoints > 0) {
                zero = 0;
            } else {
                zero++;
            }
        }

        data.putLong(TAG_LAST_EVAL_DAY, today);
        data.putInt(TAG_ZERO_DAYS, zero);
        return zero;
    }

    private static int clamp(int points) {
        if (points < 0)
            return 0;
        return Math.min(points, MAX_PER_DAY);
    }
}
