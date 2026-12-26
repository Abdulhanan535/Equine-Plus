package net.gojo.swemaddon.mixin;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.HorseInventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.inventory.AbstractContainerMenu;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.network.HorseGuiMessage;
import net.gojo.swemaddon.util.HorseHelper;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class HorseInventoryScreenMixin extends Screen {

    @Shadow protected int leftPos;
    @Shadow protected int topPos;
    @Shadow protected int imageWidth;

    private HorseInventoryScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void swemaddon$addEquineButton(CallbackInfo ci) {

        if (swemaddon$tryAddSwemButton())
            return;

        if (!((Object) this instanceof HorseInventoryScreen screen))
            return;

        AbstractHorse horse = ((HorseInventoryScreenAccessor) screen).swemaddon$getHorse();
        if (horse == null || !HorseHelper.isSupportedHorse(horse))
            return;

        swemaddon$addTopOrSideButton(horse.getId(), 50);
    }

    private boolean swemaddon$tryAddSwemButton() {

        if (!this.getClass().getName().equals(
                "com.alaharranhonor.swem.forge.client.gui.screens.SWEMHorseInventoryScreen"))
            return false;

        try {
            AbstractContainerMenu menu = ((AbstractContainerScreen<?>) (Object) this).getMenu();
            Object value = readHorseField(menu);
            if (value instanceof Entity horse && horse.isAlive()
                    && HorseHelper.isSupportedHorse(horse)) {
                swemaddon$addSideButton(horse.getId(), 46);
            }
            return true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException ignored) {

            return true;
        }
    }

    private void swemaddon$addTopOrSideButton(int horseId, int width) {
        int y = this.topPos - 17;
        if (y >= 2) {
            int x = this.leftPos + this.imageWidth - width;
            swemaddon$addButton(horseId, x, y, width);
            return;
        }
        swemaddon$addSideButton(horseId, width);
    }

    private void swemaddon$addSideButton(int horseId, int width) {
        int y = this.topPos + 4;
        int x = this.leftPos + this.imageWidth + 4;

        if (x + width > this.width - 4) {
            int left = this.leftPos - width - 4;
            if (left >= 4) {
                x = left;
            } else {

                x = Math.max(4, this.width - width - 4);
                y = Math.max(4, this.topPos + 4);
            }
        }

        swemaddon$addButton(horseId, x, y, width);
    }

    private void swemaddon$addButton(int horseId, int x, int y, int width) {
        this.addRenderableWidget(Button.builder(Component.literal("Equine+"), b -> {
            SwemAddonMod.PACKET_HANDLER.sendToServer(new HorseGuiMessage(0, horseId));

            if (this.minecraft != null)
                this.minecraft.setScreen(null);
        }).bounds(x, y, width, 18).build());
    }

    private static Object readHorseField(AbstractContainerMenu menu) throws ReflectiveOperationException {
        for (Class<?> type = menu.getClass(); type != null; type = type.getSuperclass()) {
            try {
                var field = type.getDeclaredField("horse");
                field.setAccessible(true);
                return field.get(menu);
            } catch (NoSuchFieldException ignored) {

            }
        }
        return null;
    }
}
