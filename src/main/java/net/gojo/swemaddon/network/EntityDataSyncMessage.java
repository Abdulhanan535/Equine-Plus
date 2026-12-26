package net.gojo.swemaddon.network;

import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.api.distmarker.Dist;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.nbt.CompoundTag;

import net.gojo.swemaddon.SwemAddonMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(bus = Mod.EventBusSubscriber.Bus.MOD)
public class EntityDataSyncMessage {
    int entityId;
    CompoundTag data;

    public EntityDataSyncMessage(int entityId, CompoundTag data) {
        this.entityId = entityId;
        this.data = data;
    }

    public EntityDataSyncMessage(FriendlyByteBuf buffer) {
        this.entityId = buffer.readInt();
        this.data = buffer.readNbt();
    }

    public static void buffer(EntityDataSyncMessage message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.entityId);
        buffer.writeNbt(message.data);
    }

    public static void handler(EntityDataSyncMessage message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> ClientPacketHandler.handleEntityDataSync(message.entityId, message.data));
        });
        context.setPacketHandled(true);
    }

    @SubscribeEvent
    public static void registerMessage(FMLCommonSetupEvent event) {
        SwemAddonMod.addNetworkMessage(EntityDataSyncMessage.class, EntityDataSyncMessage::buffer,
                EntityDataSyncMessage::new, EntityDataSyncMessage::handler);
    }
}
