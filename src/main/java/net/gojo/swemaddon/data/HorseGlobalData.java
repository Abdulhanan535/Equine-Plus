package net.gojo.swemaddon.data;

import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.nbt.CompoundTag;

public class HorseGlobalData extends SavedData {
    private static final String DATA_NAME = "swem_addon_horse_data";
    private int nextId = 1;

    public void setNextId(int id) {
        this.nextId = id;
        this.setDirty();
    }

    public int getNextId() {
        int id = this.nextId;
        this.nextId++;
        this.setDirty();
        return id;
    }

    public static HorseGlobalData get(Level level) {
        if (level instanceof ServerLevel serverLevel) {
            return serverLevel.getServer().overworld().getDataStorage().computeIfAbsent(
                    HorseGlobalData::load,
                    HorseGlobalData::create,
                    DATA_NAME);
        }
        return null;
    }

    public static HorseGlobalData load(CompoundTag tag) {
        HorseGlobalData data = new HorseGlobalData();
        data.nextId = tag.getInt("nextId");
        return data;
    }

    public static HorseGlobalData create() {
        return new HorseGlobalData();
    }

    @Override
    public CompoundTag save(@javax.annotation.Nonnull CompoundTag tag) {
        tag.putInt("nextId", this.nextId);
        return tag;
    }
}
