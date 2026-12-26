package net.gojo.swemaddon.handler.protection;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.SWEMAddonConfig;

@Mod.EventBusSubscriber
public class HorseProtectionHandler {

    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        Entity entity = event.getEntity();
        if (entity == null)
            return;

        if (!HorseHelper.isSupportedHorse(entity))
            return;

        if (SWEMAddonConfig.SPEC.isLoaded() && !SWEMAddonConfig.ENABLE_HORSE_INVULNERABILITY.get())
            return;

        DamageSource source = event.getSource();

        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY))
            return;

        if (source.is(DamageTypeTags.BYPASSES_RESISTANCE))
            return;

        event.setCanceled(true);
    }
}
