package net.gojo.swemaddon.handler;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.util.HorseHelper;

@Mod.EventBusSubscriber
public class ClipboardHandler {

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() == null || event.isCanceled())
            return;
        if (event.getEntity().level().isClientSide())
            return;

        Entity target = event.getTarget();
        if (!HorseHelper.isSupportedHorse(target))
            return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (!held.is(SwemAddonItems.CLIPBOARD.get())) {
            held = player.getOffhandItem();
            if (!held.is(SwemAddonItems.CLIPBOARD.get()))
                return;
        }

        event.setCanceled(true);
        Level level = target.level();
        level.playSound(null, target.blockPosition(), SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);

        for (String line : net.gojo.swemaddon.util.HorseInfoUtil.buildInfo(target).split("\n")) {
            player.displayClientMessage(Component.literal(line), false);
        }
    }
}
