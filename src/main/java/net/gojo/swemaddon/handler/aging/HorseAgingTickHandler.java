package net.gojo.swemaddon.handler.aging;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.util.TimeHelper;

@Mod.EventBusSubscriber
public class HorseAgingTickHandler {
    @SubscribeEvent
    public static void onEntityTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null)
            return;
        if (!SWEMAddonConfig.SPEC.isLoaded())
            return;
        if (entity.level().isClientSide())
            return;

        if (!net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(entity))
            return;
        if (!SWEMAddonConfig.ENABLE_AGING.get())
            return;

        var data = entity.getPersistentData();
        boolean irlMode = TimeHelper.isIrlMode();

        long timer;
        if (irlMode) {

            long birthStamp = data.getLong("swemaddon_birthStamp");
            if (birthStamp <= 0) {

                birthStamp = System.currentTimeMillis();
                data.putLong("swemaddon_birthStamp", birthStamp);

                long existingTicks = data.getLong("ageTimer");
                if (existingTicks > 0) {

                    long msOffset = (existingTicks * 86400000L) / 24000L;
                    birthStamp = System.currentTimeMillis() - msOffset;
                    data.putLong("swemaddon_birthStamp", birthStamp);
                }
            }
            timer = System.currentTimeMillis() - birthStamp;
        } else {

            timer = data.getLong("ageTimer");
            timer++;
            data.putLong("ageTimer", timer);
        }

        long yearlingLimit = TimeHelper.daysToUnit(SWEMAddonConfig.YEARLING_TIME.get());
        long adolescentLimit = TimeHelper.daysToUnit(SWEMAddonConfig.ADOLESCENT_TIME.get());
        long adultLimit = TimeHelper.daysToUnit(SWEMAddonConfig.ADULT_TIME.get());
        long seniorLimit = TimeHelper.daysToUnit(SWEMAddonConfig.SENIOR_TIME.get());

        if (data.getBoolean("swem_addon_immortal") || data.getBoolean("swem_addon_temp_immortal")) {

            long adultStart = yearlingLimit + adolescentLimit;
            if (timer > adultStart) {
                if (irlMode) {

                    data.putLong("swemaddon_birthStamp", System.currentTimeMillis() - adultStart);
                    timer = adultStart;
                } else {
                    data.putLong("ageTimer", adultStart);
                    timer = adultStart;
                }
            }
        }

        String oldAge = data.getString("age");

        if (timer < yearlingLimit) {
            data.putString("age", "Yearling");
        } else if (timer < yearlingLimit + adolescentLimit) {
            data.putString("age", "Adolescent");
        } else if (timer < yearlingLimit + adolescentLimit + adultLimit) {
            data.putString("age", "Adult");
        } else {
            data.putString("age", "Senior");

            if (SWEMAddonConfig.ENABLE_DEATH.get()) {
                if (timer > yearlingLimit + adolescentLimit + adultLimit + seniorLimit) {

                    if (!irlMode && timer % 100 == 0) {
                        SwemAddonMod.LOGGER.info("Aging Debug: ID=" + entity.getId() +
                                " Timer=" + timer +
                                " Immortal=" + data.getBoolean("swem_addon_immortal") +
                                " WillKill=" + !data.getBoolean("swem_addon_immortal"));
                    }

                    if (!data.getBoolean("swem_addon_immortal") && !data.getBoolean("swem_addon_temp_immortal")) {

                        net.gojo.swemaddon.handler.aging.MemoryHorseshoeHandler.dropMemoryHorseshoe(entity);
                        if (entity instanceof net.minecraft.world.entity.LivingEntity livingEntity) {
                            livingEntity.setHealth(0);
                            livingEntity.kill();
                        } else {
                            entity.discard();
                        }
                    }
                }
            }
        }

        boolean dayPassed = !irlMode && timer > 0 && timer % 24000 == 0;
        if (!data.getString("age").equals(oldAge) || dayPassed) {
            net.gojo.swemaddon.procedures.SyncProcedure.executeLight(entity);
        }
    }
}
