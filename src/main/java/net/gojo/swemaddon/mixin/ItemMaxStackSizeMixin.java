package net.gojo.swemaddon.mixin;

import net.minecraft.world.item.Item;
import net.minecraftforge.registries.ForgeRegistries;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Item.class)
public abstract class ItemMaxStackSizeMixin {

    @Inject(method = "getMaxStackSize", at = @At("HEAD"), cancellable = true)
    private void swemaddon$flySprayStackSize(CallbackInfoReturnable<Integer> cir) {
        Item item = (Item) (Object) this;
        var key = ForgeRegistries.ITEMS.getKey(item);
        if (key != null && "swem".equals(key.getNamespace()) && "spray_fly".equals(key.getPath())) {
            cir.setReturnValue(64);
        }
    }
}
