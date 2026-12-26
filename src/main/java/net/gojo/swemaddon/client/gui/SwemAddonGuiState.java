package net.gojo.swemaddon.client.gui;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class SwemAddonGuiState {
    public static int currentTab = 0;

    public static final int TAB_COUNT = 3;
    public static final int TAB_W = 50;
    public static final int TAB_H = 16;
    public static final int PANEL_W = 200;

    public static int tabX(int leftPos, int imageWidth, int i) {
        int panelX = leftPos + (imageWidth - PANEL_W) / 2;
        int stripWidth = TAB_COUNT * (TAB_W - 1) + 1;
        return panelX + (PANEL_W - stripWidth) / 2 + i * (TAB_W - 1);
    }

    public static int tabY(int topPos) {
        return topPos;
    }

    public static int hitTabIndex(int leftPos, int topPos, int imageWidth, double mouseX, double mouseY) {
        int ty = tabY(topPos);
        for (int i = 0; i < TAB_COUNT; i++) {
            int tx = tabX(leftPos, imageWidth, i);
            if (mouseX >= tx && mouseX <= tx + TAB_W && mouseY >= ty && mouseY <= ty + TAB_H) {
                return i;
            }
        }
        return -1;
    }
}
