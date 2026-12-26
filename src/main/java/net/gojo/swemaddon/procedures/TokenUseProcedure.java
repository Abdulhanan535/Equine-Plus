package net.gojo.swemaddon.procedures;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.network.chat.Component;

import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.illness.IllnessHelper;

@Mod.EventBusSubscriber
public class TokenUseProcedure {
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide())
            return;

        Entity target = event.getTarget();
        Player player = event.getEntity();
        ItemStack itemStack = event.getItemStack();

        if (!net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(target))
            return;

        if (itemStack.getItem() == SwemAddonItems.IMMORTALITY_TOKEN.get()) {
            if (!target.getPersistentData().getBoolean("swem_addon_immortal")) {
                target.getPersistentData().putBoolean("swem_addon_immortal", true);
                if (!player.isCreative())
                    itemStack.shrink(1);
                player.displayClientMessage(Component.literal("Immortality Token Applied!"), true);

                SyncProcedure.execute(target);
            }
        } else if (itemStack.getItem() == SwemAddonItems.ETERNAL_WELLNESS_TOKEN.get()) {
            if (!target.getPersistentData().getBoolean("swem_addon_eternal_wellness")) {
                target.getPersistentData().putBoolean("swem_addon_eternal_wellness", true);

                IllnessHelper.clearIllnesses(target);

                target.getPersistentData().putString("illness", "N/A");
                target.getPersistentData().putString("symptoms", "Healthy");

                if (!player.isCreative())
                    itemStack.shrink(1);
                player.displayClientMessage(Component.literal("Eternal Wellness Token Applied!"), true);

                SyncProcedure.execute(target);
            }
        } else if (itemStack.getItem() == SwemAddonItems.TEMPORARY_IMMORTALITY_TOKEN.get()) {
            if (!target.getPersistentData().getBoolean("swem_addon_temp_immortal")) {
                target.getPersistentData().putBoolean("swem_addon_temp_immortal", true);

                target.getPersistentData().putString("swemaddon_tempImmortalOwner",
                        net.gojo.swemaddon.util.HorseHelper.getOwnerUUIDString(target));
                if (!player.isCreative())
                    itemStack.shrink(1);
                player.displayClientMessage(Component.literal("Temporary Immortality Token Applied!"), true);
                SyncProcedure.execute(target);
            }
        } else if (itemStack.getItem() == SwemAddonItems.INSTANT_HEALTH_TOKEN.get()) {

            IllnessHelper.clearIllnesses(target);

            target.getPersistentData().putString("illness", "N/A");
            target.getPersistentData().putString("symptoms", "Healthy");

            if (!player.isCreative())
                itemStack.shrink(1);
            player.displayClientMessage(Component.literal("Instant Health Token Applied!"), true);

            SyncProcedure.execute(target);
        }
    }
}
