package net.gojo.swemaddon.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import net.gojo.swemaddon.SWEMAddonConfig;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemDurabilityBarMixin {

    private static final int MAX_BAR_WIDTH = 13;
    private static final int FLY_SPRAY_MAX_USES = 8;

    @Inject(method = "isBarVisible(Lnet/minecraft/world/item/ItemStack;)Z",
            at = @At("HEAD"), cancellable = true)
    private void swemaddon$isBarVisible(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        if (!isTracked(stack))
            return;
        Integer uses = getNbtUses(stack);
        if (uses == null)
            return;
        int maxUses = getMaxUses(stack);
        cir.setReturnValue(uses > 0 && uses < maxUses);
    }

    @Inject(method = "getBarWidth(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At("HEAD"), cancellable = true)
    private void swemaddon$getBarWidth(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!isTracked(stack))
            return;
        Integer uses = getNbtUses(stack);
        if (uses == null)
            return;
        int maxUses = getMaxUses(stack);
        if (uses >= maxUses) {
            cir.setReturnValue(0);
            return;
        }
        cir.setReturnValue((int) Math.round(MAX_BAR_WIDTH - (uses * MAX_BAR_WIDTH / (float) maxUses)));
    }

    @Inject(method = "getBarColor(Lnet/minecraft/world/item/ItemStack;)I",
            at = @At("HEAD"), cancellable = true)
    private void swemaddon$getBarColor(ItemStack stack, CallbackInfoReturnable<Integer> cir) {
        if (!isTracked(stack))
            return;
        if (getNbtUses(stack) == null)
            return;
        cir.setReturnValue(0xFF52C41A);
    }

    private static boolean isTracked(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key == null)
            return false;
        if ("swem".equals(key.getNamespace())) {
            return key.getPath().contains("brush") || key.getPath().contains("spray_fly");
        }
        if (!"swem_addon".equals(key.getNamespace()))
            return false;
        String path = key.getPath();
        if (path.equals("syringe") || path.equals("horse_shoe") || path.equals("clipboard"))
            return false;
        return !path.endsWith("_token");
    }

    private static Integer getNbtUses(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        if (tag == null || !tag.contains("swemaddon_custom_uses"))
            return null;
        return tag.getInt("swemaddon_custom_uses");
    }

    private static int getMaxUses(ItemStack stack) {
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (key != null && "swem".equals(key.getNamespace()) && key.getPath().contains("spray_fly")) {
            return FLY_SPRAY_MAX_USES;
        }
        if (key != null && "swem".equals(key.getNamespace()) && key.getPath().contains("brush")) {
            return SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.BRUSH_MAX_USES.get() : 7;
        }
        if (key != null && "swem_addon".equals(key.getNamespace())) {
            String path = key.getPath();
            if ("sweat_scraper".equals(path)) {
                return SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.SWEAT_SCRAPER_MAX_USES.get() : 100;
            }
            if ("mane_tail_brush".equals(path)) {
                return SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.MANE_TAIL_BRUSH_MAX_USES.get() : 100;
            }
        }
        return SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.VET_ITEM_USES.get() : 7;
    }
}
