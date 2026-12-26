package net.gojo.swemaddon.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.data.VetKeyManager;

import java.util.Set;

public final class VetPermissionHelper {

    private static final Set<String> VET_ITEMS = Set.of(
            "vaccine",
            "syringe",
            "dewormer",
            "xray",
            "xray_machine",
            "stethoscope",
            "surgery_kit",
            "medical_kit",
            "pincers",
            "hoof_knife",
            "nippers",
            "rasp",
            "hammer",
            "horse_shoe");

    private VetPermissionHelper() {
    }

    public static boolean isVetItem(String itemId) {
        return itemId != null && VET_ITEMS.contains(itemId);
    }

    public static boolean isVetItem(ItemStack stack) {
        if (stack == null || stack.isEmpty())
            return false;
        var key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && isVetItem(key.getPath());
    }

    public static boolean canUseVetItems(Player player) {
        if (player == null)
            return false;
        if (!SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ALLOW_VET_ITEMS_WITHOUT_KEY.get())
            return true;
        if (player.hasPermissions(2))
            return true;
        if (player instanceof ServerPlayer serverPlayer && serverPlayer.level() instanceof ServerLevel level) {
            return VetKeyManager.get(level).hasVetKey(serverPlayer.getStringUUID());
        }

        return player.level().isClientSide();
    }
}
