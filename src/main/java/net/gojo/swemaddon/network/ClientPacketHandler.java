package net.gojo.swemaddon.network;

import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;

public class ClientPacketHandler {
    public static void handleEntityDataSync(int entityId, CompoundTag data) {
        Level world = Minecraft.getInstance().level;
        if (world != null) {
            Entity entity = world.getEntity(entityId);
            if (entity != null) {
                entity.getPersistentData().merge(data);
            }
        }
    }
}
