package net.gojo.swemaddon.client;

import net.gojo.swemaddon.client.gui.DiagnosisMinigameScreen;
import net.gojo.swemaddon.client.gui.SurgeryMinigameScreen;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public final class ClientOnlyActions {

    private ClientOnlyActions() {
    }

    public static void openSurgeryMinigame(long sessionId, int typeIndex) {
        Minecraft.getInstance().setScreen(new SurgeryMinigameScreen(sessionId, typeIndex));
    }

    public static void openDiagnosisMinigame(long sessionId, int mode) {
        Minecraft.getInstance().setScreen(new DiagnosisMinigameScreen(sessionId, mode));
    }
}
