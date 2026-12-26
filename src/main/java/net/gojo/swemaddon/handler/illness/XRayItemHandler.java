package net.gojo.swemaddon.handler.illness;

import net.gojo.swemaddon.init.SwemAddonItems;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber
public class XRayItemHandler {

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (event.getLevel().isClientSide())
            return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || !held.is(SwemAddonItems.XRAY.get()))
            return;

        event.setCanceled(true);
        player.displayClientMessage(Component.literal("§6══ X-Ray Film ══"), false);
        if (!held.hasTag() || !held.getTag().contains("swemaddon_xray_horse")) {
            player.displayClientMessage(Component.literal(
                    "§7A blank film. Run the X-Ray Machine on a supported horse to produce a scan."), false);
            return;
        }

        String horse = held.getTag().getString("swemaddon_xray_horse");
        String result = held.getTag().getString("swemaddon_xray_result");
        player.displayClientMessage(Component.literal("§7Horse: §f" + horse), false);
        if ("No abnormalities detected".equals(result)) {
            player.displayClientMessage(Component.literal("§7Diagnosis: §a" + result), false);
        } else {
            player.displayClientMessage(Component.literal("§7Diagnosis: §c" + result), false);
        }
    }
}
