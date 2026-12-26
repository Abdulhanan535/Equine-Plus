package net.gojo.swemaddon.handler.breeding;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;

import net.gojo.swemaddon.SWEMAddonConfig;

@Mod.EventBusSubscriber
public class HeatCycleHandler {

    private static final String TAG_HEAT_TIMER = "swemaddon_heatTimer";
    private static final String TAG_IS_IN_HEAT = "swemaddon_isInHeat";

    private static final long HEAT_CYCLE_LENGTH = 192000L;

    private static final long HEAT_DURATION = 48000L;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded())
            return;

        if (!net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(entity))
            return;

        var data = entity.getPersistentData();

        if (!net.gojo.swemaddon.util.HorseHelper.isFemaleHorse(entity))
            return;

        long timer = data.getLong(TAG_HEAT_TIMER);
        timer++;
        data.putLong(TAG_HEAT_TIMER, timer);

        long cyclePosition = timer % HEAT_CYCLE_LENGTH;
        boolean shouldBeInHeat = cyclePosition < HEAT_DURATION;

        if (shouldBeInHeat && !data.getBoolean(TAG_IS_IN_HEAT)) {
            data.putBoolean(TAG_IS_IN_HEAT, true);
        } else if (!shouldBeInHeat && data.getBoolean(TAG_IS_IN_HEAT)) {
            data.putBoolean(TAG_IS_IN_HEAT, false);
        }

    }
}
