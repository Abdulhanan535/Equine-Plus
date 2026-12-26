package net.gojo.swemaddon.handler.tracking;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerPlayer;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.procedures.SyncProcedure;

@Mod.EventBusSubscriber
public class EntityTrackingHandler {
    @SubscribeEvent
    public static void onStartTracking(PlayerEvent.StartTracking event) {
        Entity target = event.getTarget();
        if (target == null)
            return;

        if (!net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(target))
            return;

        if (!target.getPersistentData().getBoolean("initialized"))
            return;

        if (event.getEntity() instanceof ServerPlayer serverPlayer) {

            int horseId = target.getPersistentData().getInt("swem_addon_id");
            if (horseId > 0) {
                net.gojo.swemaddon.command.SWEMCommand.HORSE_ID_INDEX.put(horseId, target.getUUID());
            }
            SyncProcedure.execute(target);
        }
    }
}
