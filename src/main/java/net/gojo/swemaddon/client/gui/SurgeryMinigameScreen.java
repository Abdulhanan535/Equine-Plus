package net.gojo.swemaddon.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.network.SurgeryResultMessage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class SurgeryMinigameScreen extends Screen {
    private static final ResourceLocation TX_PANEL = new ResourceLocation("swem_addon", "textures/screens/diagnosis_panel.png");
    private static final ResourceLocation TX_TRACK = new ResourceLocation("swem_addon", "textures/screens/diagnosis_track.png");
    private static final ResourceLocation TX_ZONE = new ResourceLocation("swem_addon", "textures/screens/diagnosis_zone.png");
    private static final ResourceLocation TX_MARKER = new ResourceLocation("swem_addon", "textures/screens/diagnosis_marker.png");
    private static final ResourceLocation TX_PROGRESS = new ResourceLocation("swem_addon", "textures/screens/diagnosis_progress.png");

    private static final String[] ROUNDS = new String[] { "DISINFECT", "INCISION", "ALIGN", "CLOSE" };
    private static final int[] ZONE_POS = new int[] { 16, 128, 80, 40 };
    private static final String[] PROCEDURES = new String[] {
            "Repairing: Fractured Bone",
            "Repairing: Broken Bone",
            "Removing: Cataracts",
            "Treating: Kissing Spine"
    };

    private static final int COLOR_TEXT = -1056052;
    private static final int COLOR_EYEBROW = -4675185;
    private static final int COLOR_PROGRESS = -4684227;
    private static final int COLOR_PROGRESS_HI = -2513062;
    private static final int COLOR_PROGRESS_LO = -9744862;

    private int playTick;
    private double markerX;
    private double markerDir;
    private double progress;
    private int round;
    private boolean finished;
    private final long sessionId;
    private final int typeIndex;
    private int feedbackTicks;
    private boolean feedbackHit;

    private static final int TRACK_X_OFFSET = -126;
    private static final int TRACK_W = 252;
    private static final int TRACK_H = 30;
    private static final int MARKER_W = 30;
    private static final int ZONE_W = 64;
    private static final double MARKER_SPEED = 6.4;
    private static final double HIT_GAIN = 22.0;
    private static final double MISS_LOSS = 4.0;
    private static final double MIN_PROGRESS = 5.0;

    public SurgeryMinigameScreen(long sessionId, int typeIndex) {
        super(Component.literal("Surgery"));
        this.sessionId = sessionId;
        this.typeIndex = Math.max(0, Math.min(PROCEDURES.length - 1, typeIndex));
        this.markerX = 111.0;
        this.markerDir = 1.0;
        this.progress = 0.0;
        this.round = 0;
    }

    private void finish(boolean won) {
        if (finished)
            return;
        finished = true;
        SwemAddonMod.PACKET_HANDLER.sendToServer(new SurgeryResultMessage(sessionId, won));
        onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            boolean overlapping = markerX + MARKER_W > zoneLeft() && markerX < zoneLeft() + ZONE_W;
            progress = clamp(progress + (overlapping ? HIT_GAIN : -MISS_LOSS), MIN_PROGRESS, 100.0);
            feedbackTicks = 7;
            feedbackHit = overlapping;
            if (progress >= 100.0) {
                if (round >= ROUNDS.length - 1) {
                    finish(true);
                } else {
                    round++;
                    progress = MIN_PROGRESS;
                }
            }
            return true;
        }
        return false;
    }

    @Override
    public void tick() {
        if (finished)
            return;
        playTick++;
        if (feedbackTicks > 0)
            feedbackTicks--;

        markerX += markerDir * MARKER_SPEED;
        if (markerX <= 0.0) {
            markerX = 0.0;
            markerDir = 1.0;
        } else if (markerX >= 222.0) {
            markerX = 222.0;
            markerDir = -1.0;
        }
    }

    private int zoneLeft() {
        int pos = ZONE_POS[Math.min(round, ZONE_POS.length - 1)];
        return Math.max(0, Math.min(188, pos));
    }

    private boolean overlapping() {
        return markerX + MARKER_W > zoneLeft() && markerX < zoneLeft() + ZONE_W;
    }

    private void blit(GuiGraphics g, ResourceLocation tex, int x, int y, int w, int h, float r, float gr, float b, float a) {
        RenderSystem.setShaderColor(r, gr, b, a);
        g.blit(tex, x, y, 0.0F, 0.0F, w, h, w, h);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        renderBackground(g);
        int cx = width / 2;
        int top = height / 2 - 75;
        int px = cx - 160;
        int py = top;
        int trackX = cx + TRACK_X_OFFSET;
        int trackTop = top + 88;
        int slotTop = top + 76;

        blit(g, TX_PANEL, px, py, 320, 170, 1.0F, 1.0F, 1.0F, 1.0F);

        g.drawString(font, "PROCEDURE", px + 18, py + 10, COLOR_EYEBROW);
        int rightX = px + 320 - 18;
        g.drawString(font, PROCEDURES[typeIndex], rightX - font.width(PROCEDURES[typeIndex]), py + 22, COLOR_TEXT);
        g.drawCenteredString(font, "STEP " + (round + 1) + "/" + ROUNDS.length + " — " + ROUNDS[round]
                + "    (click when the marker is in the red zone)", cx, py + 46, COLOR_EYEBROW);

        blit(g, TX_PROGRESS, trackX, slotTop, TRACK_W, 6, 1.0F, 1.0F, 1.0F, 1.0F);
        int progW = (int) (progress * 244.0 / 100.0);
        if (progW > 0) {
            g.fill(trackX + 4, slotTop + 1, trackX + 4 + progW, slotTop + 5, COLOR_PROGRESS);
            g.fill(trackX + 4, slotTop + 1, trackX + 4 + progW, slotTop + 2, COLOR_PROGRESS_HI);
            g.fill(trackX + 4, slotTop + 4, trackX + 4 + progW, slotTop + 5, COLOR_PROGRESS_LO);
        }

        blit(g, TX_TRACK, trackX, trackTop, TRACK_W, TRACK_H, 1.0F, 1.0F, 1.0F, 1.0F);

        int zx = trackX + zoneLeft();
        if (overlapping()) {
            int pulse = playTick % 8 < 4 ? 10 : 0;
            g.fill(zx - 8, trackTop - 4, zx + ZONE_W + 8, trackTop + TRACK_H + 4, 0x14C83C3C | pulse << 24);
            g.fill(zx - 14, trackTop - 8, zx + ZONE_W + 14, trackTop + TRACK_H + 8, 0xCC83C3C | pulse << 24);
            blit(g, TX_ZONE, zx, trackTop, ZONE_W, TRACK_H, 1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            blit(g, TX_ZONE, zx, trackTop, ZONE_W, TRACK_H, 1.0F, 1.0F, 1.0F, 0.9F);
        }

        if (feedbackTicks > 0) {
            if (feedbackHit) {
                blit(g, TX_MARKER, trackX + (int) markerX, trackTop, MARKER_W, TRACK_H, 1.3F, 1.25F, 1.1F, 1.0F);
            } else {
                blit(g, TX_MARKER, trackX + (int) markerX, trackTop, MARKER_W, TRACK_H, 1.5F, 0.55F, 0.4F, 1.0F);
            }
        } else {
            blit(g, TX_MARKER, trackX + (int) markerX, trackTop, MARKER_W, TRACK_H, 1.0F, 1.0F, 1.0F, 1.0F);
        }

        g.drawCenteredString(font, (int) progress + "%", cx, trackTop + TRACK_H + 10, COLOR_EYEBROW);
        super.render(g, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            finish(false);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }
}
