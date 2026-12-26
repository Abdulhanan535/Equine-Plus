package net.gojo.swemaddon.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.network.DiagnosticResultMessage;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class DiagnosisMinigameScreen extends Screen {
    private static final ResourceLocation TX_PANEL = new ResourceLocation("swem_addon", "textures/screens/diagnosis_panel.png");
    private static final ResourceLocation TX_TRACK = new ResourceLocation("swem_addon", "textures/screens/diagnosis_track.png");
    private static final ResourceLocation TX_ZONE_STETH = new ResourceLocation("swem_addon", "textures/screens/diagnosis_zone.png");
    private static final ResourceLocation TX_ZONE_XRAY = new ResourceLocation("swem_addon", "textures/screens/diagnosis_zone_cyan.png");
    private static final ResourceLocation TX_MARKER = new ResourceLocation("swem_addon", "textures/screens/diagnosis_marker.png");
    private static final ResourceLocation TX_PROGRESS = new ResourceLocation("swem_addon", "textures/screens/diagnosis_progress.png");

    private static final String[][] TITLES = new String[][] {
            { "AUSCULTATION", "Stethoscope", "click when the marker is in the red zone" },
            { "RADIOGRAPH", "X-Ray Machine", "click when the marker is in the cyan zone" }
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
    private boolean finished;
    private final long sessionId;
    private final int mode;
    private int feedbackTicks;
    private boolean feedbackHit;
    private int targetZone;
    private int targetDir;

    private static final int TRACK_X_OFFSET = -126;
    private static final int TRACK_W = 252;
    private static final int TRACK_H = 30;
    private static final int MARKER_W = 30;
    private static final int ZONE_W = 64;
    private static final double MARKER_SPEED = 6.4;
    private static final double HIT_GAIN = 16.0;
    private static final double MISS_LOSS = 9.0;

    public DiagnosisMinigameScreen(long sessionId, int mode) {
        super(Component.literal("Diagnosis"));
        this.sessionId = sessionId;
        this.mode = mode;
        this.markerX = 111.0;
        this.markerDir = 1.0;
        this.targetZone = 94;
        this.targetDir = 1;
    }

    private void finish(boolean won) {
        if (finished)
            return;
        finished = true;
        SwemAddonMod.PACKET_HANDLER.sendToServer(new DiagnosticResultMessage(sessionId, won));
        onClose();
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            boolean overlapping = markerX + MARKER_W > targetZone && markerX < targetZone + ZONE_W;
            progress = clamp(progress + (overlapping ? HIT_GAIN : -MISS_LOSS), 0.0, 100.0);
            feedbackTicks = 7;
            feedbackHit = overlapping;
            if (progress >= 100.0) {
                finish(true);
            } else if (progress <= 0.0) {
                finish(false);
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

        targetZone += targetDir;
        if (targetZone <= 8) {
            targetZone = 8;
            targetDir = 1;
        } else if (targetZone >= 180) {
            targetZone = 180;
            targetDir = -1;
        }
    }

    private boolean overlapping() {
        return markerX + MARKER_W > targetZone && markerX < targetZone + ZONE_W;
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
        int top = height / 2 - 60;
        int px = cx - 160;
        int py = top;
        int trackX = cx + TRACK_X_OFFSET;
        int trackTop = top + 66;
        int slotTop = top + 54;

        blit(g, TX_PANEL, px, py, 320, 150, 1.0F, 1.0F, 1.0F, 1.0F);

        String[] titles = TITLES[mode];
        g.drawString(font, titles[0], px + 18, py + 10, COLOR_EYEBROW);
        int rightX = px + 320 - 18;
        g.drawString(font, titles[1], rightX - font.width(titles[1]), py + 22, COLOR_TEXT);
        g.drawCenteredString(font, titles[2], cx, py + 44, COLOR_EYEBROW);

        blit(g, TX_PROGRESS, trackX, slotTop, TRACK_W, 6, 1.0F, 1.0F, 1.0F, 1.0F);
        int progW = (int) (progress * 244.0 / 100.0);
        if (progW > 0) {
            g.fill(trackX + 4, slotTop + 1, trackX + 4 + progW, slotTop + 5, COLOR_PROGRESS);
            g.fill(trackX + 4, slotTop + 1, trackX + 4 + progW, slotTop + 2, COLOR_PROGRESS_HI);
            g.fill(trackX + 4, slotTop + 4, trackX + 4 + progW, slotTop + 5, COLOR_PROGRESS_LO);
        }

        blit(g, TX_TRACK, trackX, trackTop, TRACK_W, TRACK_H, 1.0F, 1.0F, 1.0F, 1.0F);

        ResourceLocation zoneTex = mode == 1 ? TX_ZONE_XRAY : TX_ZONE_STETH;
        boolean onTarget = overlapping();
        if (onTarget) {
            int pulse = playTick % 8 < 4 ? 10 : 0;
            int zx = trackX + targetZone;
            g.fill(zx - 8, trackTop - 4, zx + ZONE_W + 8, trackTop + TRACK_H + 4, 0x14C83C3C | pulse << 24);
            g.fill(zx - 14, trackTop - 8, zx + ZONE_W + 14, trackTop + TRACK_H + 8, 0xCC83C3C | pulse << 24);
            blit(g, zoneTex, zx, trackTop, ZONE_W, TRACK_H, 1.0F, 1.0F, 1.0F, 1.0F);
        } else {
            blit(g, zoneTex, trackX + targetZone, trackTop, ZONE_W, TRACK_H, 1.0F, 1.0F, 1.0F, 0.9F);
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
