package net.gojo.swemaddon.handler.illness;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.illness.*;
import net.gojo.swemaddon.util.GroomingPoints;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.TimeHelper;
import net.gojo.swemaddon.handler.grooming.FlySprayHandler;

import java.util.List;
import java.util.Random;

@Mod.EventBusSubscriber
public class IllnessTickHandler {

    private static final Random RANDOM = new Random();
    private static final int CHECK_INTERVAL = 200;

    private static final long NEGLECT_THRESHOLD_TICKS = 7L * 24000L;

    private static final IllnessType[] COMMON_ILLNESSES = {
            IllnessType.ABSCESS, IllnessType.GASTRIC_ULCERS, IllnessType.SMALL_CUT
    };

    private static final IllnessType[] UNCOMMON_ILLNESSES = {
            IllnessType.COLIC, IllnessType.HOOF_BRUISE, IllnessType.KISSING_SPINE, IllnessType.MOUTH_ULCERS
    };

    private static final IllnessType[] RARE_ILLNESSES = {
            IllnessType.BROKEN_BONE, IllnessType.CATARACTS, IllnessType.FRACTURED_BONE,
            IllnessType.LAMINITIS, IllnessType.NAVICULAR, IllnessType.EPM, IllnessType.LYME_DISEASE
    };

    private static final IllnessType[] PREVENTABLE_ILLNESSES = {
            IllnessType.WORMS, IllnessType.TETANUS, IllnessType.WEST_NILE,
            IllnessType.BOTULISM, IllnessType.INFLUENZA, IllnessType.STRANGLES,
            IllnessType.EHV
    };

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;

        if ((entity.tickCount + entity.getId()) % CHECK_INTERVAL != 0)
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded())
            return;
        if (!SWEMAddonConfig.ENABLE_ILLNESS.get())
            return;

        if (!HorseHelper.isSupportedHorse(entity))
            return;

        if (entity.getPersistentData().getBoolean("swem_addon_eternal_wellness"))
            return;

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(entity);
        boolean changed = false;

        long gameTime = entity.level().getGameTime();

        changed |= processSelfHealing(illnesses, gameTime);

        if (SWEMAddonConfig.RESET_TREATMENT_ON_MISSED_DAY.get()) {
            changed |= processMissedTreatments(illnesses);
        }

        changed |= processRandomIllness(entity, illnesses);

        changed |= processCauseBasedIllness(entity, illnesses);

        changed |= processArthritis(entity, illnesses);

        processContagion(entity, illnesses);

        if (changed) {
            IllnessHelper.setIllnesses(entity, illnesses);
            net.gojo.swemaddon.procedures.SyncProcedure.executeLight(entity);
        }
    }

    private static boolean processSelfHealing(List<IllnessInstance> illnesses, long currentGameTick) {
        return illnesses.removeIf(i -> i.shouldSelfHeal(currentGameTick));
    }

    private static boolean processMissedTreatments(List<IllnessInstance> illnesses) {
        boolean changed = false;
        for (IllnessInstance illness : illnesses) {
            if (illness.shouldResetTreatment()) {
                illness.resetTreatment();
                changed = true;
            }
        }
        return changed;
    }

    private static boolean processRandomIllness(Entity entity, List<IllnessInstance> illnesses) {

        double chancePerDay = SWEMAddonConfig.RANDOM_ILLNESS_CHANCE_PER_DAY.get();
        double checksPerDay = TimeHelper.isIrlMode() ? 8640.0 : 120.0;
        double chancePerCheck = chancePerDay / (checksPerDay * 100.0);

        if (RANDOM.nextDouble() >= chancePerCheck)
            return false;

        int roll = RANDOM.nextInt(100);
        IllnessType[] pool;
        if (roll < 60) {
            pool = COMMON_ILLNESSES;
        } else if (roll < 90) {
            pool = UNCOMMON_ILLNESSES;
        } else {
            pool = RARE_ILLNESSES;
        }

        IllnessType type = pool[RANDOM.nextInt(pool.length)];

        if (type == IllnessType.LAMINITIS && isIcePackedRecently(entity))
            return false;

        if (type == IllnessType.LYME_DISEASE
                && FlySprayHandler.isProtected(entity)
                && RANDOM.nextDouble() < 0.90) {
            return false;
        }

        if (IllnessHelper.isProtectedAgainst(entity, type))
            return false;

        for (IllnessInstance existing : illnesses) {
            if (existing.getType() == type)
                return false;
        }

        illnesses.add(new IllnessInstance(type, entity.level().getGameTime()));
        return true;
    }

    private static boolean processCauseBasedIllness(Entity entity, List<IllnessInstance> illnesses) {
        var data = entity.getPersistentData();
        boolean changed = false;
        long gameTime = entity.level().getGameTime();

        if (GroomingPoints.isEnabled()) {
            int zeroDays = GroomingPoints.evaluateDay(entity);
            if (zeroDays >= 7) {
                IllnessType first = RANDOM.nextBoolean() ? IllnessType.MANGE : IllnessType.RAIN_ROT;
                IllnessType second = first == IllnessType.MANGE
                        ? IllnessType.RAIN_ROT
                        : IllnessType.MANGE;

                if (!hasType(illnesses, first)) {
                    illnesses.add(new IllnessInstance(first, gameTime));
                    changed = true;
                }

                if (RANDOM.nextBoolean() && !hasType(illnesses, second)) {
                    illnesses.add(new IllnessInstance(second, gameTime));
                    changed = true;
                }
                GroomingPoints.resetZeroDays(entity);
            }
        }

        long hoofTimer = data.getLong("swemaddon_hoofTimer");
        boolean isHoofNeglected;
        if (TimeHelper.isIrlMode()) {
            long elapsed = (hoofTimer > 0) ? (System.currentTimeMillis() - hoofTimer) : 0;
            isHoofNeglected = elapsed >= TimeHelper.daysToUnit(7);
        } else {
            isHoofNeglected = hoofTimer >= NEGLECT_THRESHOLD_TICKS;
        }

        if (GroomingPoints.isEnabled() && isHoofNeglected) {
            if (RANDOM.nextDouble() < 0.003) {
                IllnessType type = RANDOM.nextBoolean() ? IllnessType.THRUSH : IllnessType.WHITE_LINE_DISEASE;
                if (!hasType(illnesses, type)) {
                    illnesses.add(new IllnessInstance(type, gameTime));
                    changed = true;
                }
            }
        }

        if (RANDOM.nextDouble() < 0.001) {
            IllnessType type = PREVENTABLE_ILLNESSES[RANDOM.nextInt(PREVENTABLE_ILLNESSES.length)];

            if ((type == IllnessType.LYME_DISEASE || type == IllnessType.WORMS)
                    && FlySprayHandler.isProtected(entity)) {

                if (RANDOM.nextDouble() < 0.90)
                    return changed;
            }

            if (!IllnessHelper.isProtectedAgainst(entity, type) && !hasType(illnesses, type)) {
                illnesses.add(new IllnessInstance(type, gameTime));
                changed = true;
            }
        }

        return changed;
    }

    private static boolean processArthritis(Entity entity, List<IllnessInstance> illnesses) {
        if (hasType(illnesses, IllnessType.ARTHRITIS))
            return false;

        if (isIcePackedRecently(entity))
            return false;

        String age = entity.getPersistentData().getString("age");
        double chance;
        switch (age) {
            case "Yearling":
                chance = 0.000001;
                break;
            case "Adolescent":
                chance = 0.000003;
                break;
            case "Adult":
                chance = 0.000007;
                break;
            case "Senior":
                chance = 0.0005;
                break;
            default:
                chance = 0.000001;
                break;
        }

        if (RANDOM.nextDouble() < chance) {
            illnesses.add(new IllnessInstance(IllnessType.ARTHRITIS, entity.level().getGameTime()));
            return true;
        }
        return false;
    }

    private static void processContagion(Entity entity, List<IllnessInstance> illnesses) {
        Level level = entity.level();

        for (IllnessInstance illness : illnesses) {
            if (!illness.getType().isContagious())
                continue;

            if (illness.isSymptomsHidden())
                continue;

            int radius = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.CONTAGION_RADIUS.get() : 10;
            AABB searchBox = entity.getBoundingBox().inflate(radius);

            List<Entity> nearby = level.getEntities(entity, searchBox, e -> {
                if (e == entity)
                    return false;
                return HorseHelper.isSupportedHorse(e);
            });

            for (Entity target : nearby) {

                if (IllnessHelper.isProtectedAgainst(target, illness.getType()))
                    continue;

                if (IllnessHelper.hasIllness(target, illness.getType()))
                    continue;

                if (target.getPersistentData().getBoolean("swem_addon_eternal_wellness"))
                    continue;

                if (RANDOM.nextDouble() < 0.01) {
                    IllnessHelper.addIllness(target, illness.getType());
                    net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
                }
            }
        }
    }

    private static boolean isIcePackedRecently(Entity entity) {
        long stamp = entity.getPersistentData().getLong("swemaddon_lastIcePack");
        if (stamp <= 0)
            return false;
        return (System.currentTimeMillis() - stamp) < 7L * 24L * 60L * 60L * 1000L;
    }

    private static boolean hasType(List<IllnessInstance> illnesses, IllnessType type) {
        for (IllnessInstance i : illnesses) {
            if (i.getType() == type)
                return true;
        }
        return false;
    }
}
