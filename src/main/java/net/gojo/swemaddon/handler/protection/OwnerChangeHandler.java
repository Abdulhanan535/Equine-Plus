package net.gojo.swemaddon.handler.protection;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;

import net.gojo.swemaddon.util.HorseHelper;

import java.util.UUID;

@Mod.EventBusSubscriber
public class OwnerChangeHandler {

    private static final int CHECK_INTERVAL = 200;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;

        if ((entity.tickCount + entity.getId()) % CHECK_INTERVAL != 0)
            return;

        if (!HorseHelper.isSupportedHorse(entity))
            return;

        if (!entity.getPersistentData().getBoolean("swem_addon_temp_immortal"))
            return;

        String tokenOwner = entity.getPersistentData().getString("swemaddon_tempImmortalOwner");

        String currentOwner = HorseHelper.getOwnerUUIDString(entity);
        if (currentOwner.isEmpty())
            return;
        if (!tokenOwner.isEmpty() && currentOwner.equals(tokenOwner))
            return;

        entity.getPersistentData().putBoolean("swem_addon_temp_immortal", false);
        entity.getPersistentData().remove("swemaddon_tempImmortalOwner");

        net.gojo.swemaddon.SwemAddonMod.LOGGER.info(
                "Temporary Immortality Token removed from " + entity.getDisplayName().getString()
                        + " due to owner change.");

        if (entity.level() instanceof ServerLevel serverLevel) {
            try {
                ServerPlayer newOwnerPlayer = serverLevel.getServer().getPlayerList()
                        .getPlayer(UUID.fromString(currentOwner));
                if (newOwnerPlayer != null) {
                    newOwnerPlayer.sendSystemMessage(
                            Component.literal("§e" + entity.getDisplayName().getString()
                                    + "'s Temporary Immortality Token has been removed due to ownership transfer."));
                }
            } catch (IllegalArgumentException ignored) {
            }
        }

        net.gojo.swemaddon.procedures.SyncProcedure.execute(entity);
    }
}
