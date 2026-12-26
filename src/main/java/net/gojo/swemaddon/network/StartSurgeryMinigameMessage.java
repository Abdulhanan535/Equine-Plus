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
public class StartSurgeryMinigameMessage {
    private final long sessionId;
    private final int typeIndex;

    public StartSurgeryMinigameMessage(long sessionId, int typeIndex) {
        this.sessionId = sessionId;
        this.typeIndex = typeIndex;
    }

    public StartSurgeryMinigameMessage(FriendlyByteBuf buffer) {
        this.sessionId = buffer.readLong();
        this.typeIndex = buffer.readInt();
    }

    public static void buffer(StartSurgeryMinigameMessage message, FriendlyByteBuf buffer) {
        buffer.writeLong(message.sessionId);
        buffer.writeInt(message.typeIndex);
    }

    public static void handler(StartSurgeryMinigameMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientOnlyActions.openSurgeryMinigame(message.sessionId, message.typeIndex)));
        context.setPacketHandled(true);
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SwemAddonMod.addNetworkMessage(StartSurgeryMinigameMessage.class, StartSurgeryMinigameMessage::buffer,
                StartSurgeryMinigameMessage::new, StartSurgeryMinigameMessage::handler);
    }
}
