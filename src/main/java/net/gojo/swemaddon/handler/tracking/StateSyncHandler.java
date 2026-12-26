package net.gojo.swemaddon.handler.tracking;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.procedures.SyncProcedure;
import net.gojo.swemaddon.util.HorseHelper;

@Mod.EventBusSubscriber
public class StateSyncHandler {

    private static final int SYNC_INTERVAL_TICKS = 100;

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;
        if (!SWEMAddonConfig.SPEC.isLoaded())
            return;
        if (event.getServer().getTickCount() % SYNC_INTERVAL_TICKS != 0)
            return;

        for (ServerLevel level : event.getServer().getAllLevels()) {
            if (level.players().isEmpty())
                continue;
            for (Entity horse : level.getEntities().getAll()) {
                if (HorseHelper.isSupportedHorse(horse) && level.hasChunkAt(horse.blockPosition())) {
                    SyncProcedure.execute(horse);
                }
            }
        }
    }
}
