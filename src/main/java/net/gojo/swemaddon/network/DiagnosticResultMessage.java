package net.gojo.swemaddon.network;

import java.util.function.Supplier;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.handler.illness.StethoscopeHandler;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class DiagnosticResultMessage {
    private final long sessionId;
    private final boolean won;

    public DiagnosticResultMessage(long sessionId, boolean won) {
        this.sessionId = sessionId;
        this.won = won;
    }

    public DiagnosticResultMessage(FriendlyByteBuf buffer) {
        this.sessionId = buffer.readLong();
        this.won = buffer.readBoolean();
    }

    public static void buffer(DiagnosticResultMessage message, FriendlyByteBuf buffer) {
        buffer.writeLong(message.sessionId);
        buffer.writeBoolean(message.won);
    }

    public static void handler(DiagnosticResultMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null)
                StethoscopeHandler.onResultReceived(player, message.sessionId, message.won);
        });
        context.setPacketHandled(true);
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SwemAddonMod.addNetworkMessage(DiagnosticResultMessage.class, DiagnosticResultMessage::buffer,
                DiagnosticResultMessage::new, DiagnosticResultMessage::handler);
    }
}
