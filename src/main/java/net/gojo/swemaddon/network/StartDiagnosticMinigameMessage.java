package net.gojo.swemaddon.network;

import java.util.function.Supplier;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.client.ClientOnlyActions;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class StartDiagnosticMinigameMessage {
    private final long sessionId;
    private final byte mode;

    public StartDiagnosticMinigameMessage(long sessionId, int mode) {
        this.sessionId = sessionId;
        this.mode = (byte) mode;
    }

    public StartDiagnosticMinigameMessage(FriendlyByteBuf buffer) {
        this.sessionId = buffer.readLong();
        this.mode = buffer.readByte();
    }

    public static void buffer(StartDiagnosticMinigameMessage message, FriendlyByteBuf buffer) {
        buffer.writeLong(message.sessionId);
        buffer.writeByte(message.mode);
    }

    public static void handler(StartDiagnosticMinigameMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientOnlyActions.openDiagnosisMinigame(message.sessionId, message.mode)));
        context.setPacketHandled(true);
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SwemAddonMod.addNetworkMessage(StartDiagnosticMinigameMessage.class, StartDiagnosticMinigameMessage::buffer,
                StartDiagnosticMinigameMessage::new, StartDiagnosticMinigameMessage::handler);
    }
}
