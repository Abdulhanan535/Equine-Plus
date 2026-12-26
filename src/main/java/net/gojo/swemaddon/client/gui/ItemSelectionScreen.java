package net.gojo.swemaddon.client.gui;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import net.gojo.swemaddon.illness.ShoeType;
import net.gojo.swemaddon.network.ItemTypeSelectMessage;
import net.gojo.swemaddon.SwemAddonMod;

import java.util.ArrayList;
import java.util.List;

public class ItemSelectionScreen extends Screen {

    private final String category;
    private final List<String> options = new ArrayList<>();

    public ItemSelectionScreen(String category) {
        super(Component.literal("Select " + ("shoe".equals(category) ? "Horseshoe Type" : "Vaccine Type")));
        this.category = category;
        if ("shoe".equals(category)) {
            for (ShoeType type : ShoeType.values()) {
                if (type != ShoeType.NONE)
                    options.add(type.getId());
            }
        } else {
            options.add("Tetanus");
            options.add("West Nile");
            options.add("Botulism");
            options.add("Influenza");
            options.add("Strangles");
            options.add("EHV");
        }
    }

    @Override
    protected void init() {
        super.init();
        int boxW = 160;
        int btnH = 20;
        int spacing = 24;
        int totalH = 30 + options.size() * spacing + 28;
        int startX = (this.width - boxW) / 2;
        int startY = (this.height - totalH) / 2 + 25;

        for (int i = 0; i < options.size(); i++) {
            String opt = options.get(i);
            int y = startY + i * spacing;
            this.addRenderableWidget(Button.builder(Component.literal(pretty(opt)), b -> confirm(opt))
                    .bounds(startX, y, boxW, btnH).build());
        }

        int cancelY = startY + options.size() * spacing + 6;
        this.addRenderableWidget(Button.builder(Component.literal("Cancel"), b -> this.onClose())
                .bounds(startX, cancelY, boxW, btnH).build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(guiGraphics);
        int totalH = 30 + options.size() * 24 + 28;
        int startY = (this.height - totalH) / 2;
        guiGraphics.drawCenteredString(this.font, this.title, this.width / 2, startY + 8, 0xFFFFFF);
        super.render(guiGraphics, mouseX, mouseY, partialTicks);
    }

    private void confirm(String value) {
        ItemStack held = this.minecraft.player.getMainHandItem();
        if (!held.isEmpty()) {
            SwemAddonMod.PACKET_HANDLER.sendToServer(new ItemTypeSelectMessage(category, value));
        }
        this.onClose();
    }

    private String pretty(String id) {
        if ("shoe".equals(category)) {
            ShoeType type = ShoeType.fromId(id);
            return type.getDisplayName();
        }
        return id + " Vaccine";
    }
}
