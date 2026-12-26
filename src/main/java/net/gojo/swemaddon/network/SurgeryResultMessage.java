package net.gojo.swemaddon.network;

import java.util.function.Supplier;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.handler.illness.SurgeryKitHandler;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.network.NetworkEvent;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class SurgeryResultMessage {
    private final long sessionId;
    private final boolean won;

    public SurgeryResultMessage(long sessionId, boolean won) {
        this.sessionId = sessionId;
        this.won = won;
    }

    public SurgeryResultMessage(FriendlyByteBuf buffer) {
        this.sessionId = buffer.readLong();
        this.won = buffer.readBoolean();
    }

    public static void buffer(SurgeryResultMessage message, FriendlyByteBuf buffer) {
        buffer.writeLong(message.sessionId);
        buffer.writeBoolean(message.won);
    }

    public static void handler(SurgeryResultMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null)
                SurgeryKitHandler.onResultReceived(player, message.sessionId, message.won);
        });
        context.setPacketHandled(true);
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SwemAddonMod.addNetworkMessage(SurgeryResultMessage.class, SurgeryResultMessage::buffer,
                SurgeryResultMessage::new, SurgeryResultMessage::handler);
    }
}
