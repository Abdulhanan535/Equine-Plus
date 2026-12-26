package net.gojo.swemaddon.handler.protection;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.VetPermissionHelper;

@Mod.EventBusSubscriber
public class VetItemPermissionHandler {

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide())
            return;

        Entity target = event.getTarget();
        if (!HorseHelper.isSupportedHorse(target))
            return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!VetPermissionHelper.isVetItem(held))
            held = player.getOffhandItem();
        if (!VetPermissionHelper.isVetItem(held))
            return;

        if (VetPermissionHelper.canUseVetItems(player))
            return;

        event.setCanceled(true);
        player.displayClientMessage(Component.literal(
                "§cYou need a vet key (or OP permission) to use veterinary items on this server."), true);
    }
}
