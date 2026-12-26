package net.gojo.swemaddon.client.gui;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.item.ItemStack;

import net.gojo.swemaddon.init.SwemAddonItems;

@OnlyIn(Dist.CLIENT)
@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ItemSelectionHandler {

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        if (!event.getLevel().isClientSide())
            return;
        ItemStack held = event.getItemStack();
        if (held.isEmpty())
            return;
        if (!held.is(SwemAddonItems.HORSE_SHOE.get()) && !held.is(SwemAddonItems.SYRINGE.get()) && !held.is(SwemAddonItems.VACCINE.get()))
            return;

        if (held.is(SwemAddonItems.HORSE_SHOE.get())
                && !held.getOrCreateTag().getString("swemaddon_shoe_type").isEmpty())
            return;
        if ((held.is(SwemAddonItems.SYRINGE.get()) || held.is(SwemAddonItems.VACCINE.get()))
                && !held.getOrCreateTag().getString("swemaddon_vaccine_for").isEmpty())
            return;

        String category = held.is(SwemAddonItems.HORSE_SHOE.get()) ? "shoe" : "vaccine";
        net.minecraft.client.Minecraft.getInstance().setScreen(new ItemSelectionScreen(category));
        event.setCanceled(true);
    }
}
