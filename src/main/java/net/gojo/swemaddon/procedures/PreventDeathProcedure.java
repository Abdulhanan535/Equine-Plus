package net.gojo.swemaddon.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.util.HorseHelper;

@Mod.EventBusSubscriber
public class PreventDeathProcedure {
    @SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.HIGHEST)
    public static void onEntityDeath(LivingDeathEvent event) {
        if (event != null && event.getEntity() != null) {
            Entity entity = event.getEntity();

            if (!HorseHelper.isSupportedHorse(entity))
                return;

            boolean isImmortal = entity.getPersistentData().getBoolean("swem_addon_immortal");
            boolean isTempImmortal = entity.getPersistentData().getBoolean("swem_addon_temp_immortal");

            if (isImmortal || isTempImmortal) {
                if (event.isCancelable()) {
                    event.setCanceled(true);

                    event.getEntity().setHealth(event.getEntity().getMaxHealth());
                    String tokenType = isImmortal ? "Immortality Token" : "Temporary Immortality Token";
                    net.gojo.swemaddon.SwemAddonMod.LOGGER
                            .info(tokenType + " prevented death for " + entity.getDisplayName().getString());
                }
            }
        }
    }
}
