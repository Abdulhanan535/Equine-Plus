package net.gojo.swemaddon.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public class VetKeyManager extends SavedData {

    private static final String DATA_NAME = "swemaddon_vetkeys";
    private final Set<String> vetPlayers = new HashSet<>();
    private final Set<String> redeemableKeys = new HashSet<>();

    public VetKeyManager() {
        super();
    }

    public static VetKeyManager load(CompoundTag tag) {
        VetKeyManager manager = new VetKeyManager();
        ListTag list = tag.getList("vetPlayers", Tag.TAG_STRING);
        for (int i = 0; i < list.size(); i++) {
            manager.vetPlayers.add(list.getString(i));
        }
        ListTag keysList = tag.getList("redeemableKeys", Tag.TAG_STRING);
        for (int i = 0; i < keysList.size(); i++) {
            manager.redeemableKeys.add(keysList.getString(i));
        }
        return manager;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (String uuid : vetPlayers) {
            list.add(StringTag.valueOf(uuid));
        }
        tag.put("vetPlayers", list);

        ListTag keysList = new ListTag();
        for (String k : redeemableKeys) {
            keysList.add(StringTag.valueOf(k));
        }
        tag.put("redeemableKeys", keysList);
        return tag;
    }

    public static VetKeyManager get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(VetKeyManager::load, VetKeyManager::new, DATA_NAME);
    }

    public boolean hasVetKey(String uuid) {
        return vetPlayers.contains(uuid);
    }

    public void grantVetKey(String uuid) {
        vetPlayers.add(uuid);
        setDirty();
    }

    public boolean revokeVetKey(String uuid) {
        boolean removed = vetPlayers.remove(uuid);
        if (removed)
            setDirty();
        return removed;
    }

    public String generateKey() {
        String code = "VET-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        redeemableKeys.add(code);
        setDirty();
        return code;
    }

    public boolean redeemKey(String playerUuid, String key) {
        if (key == null) return false;
        String upperKey = key.trim().toUpperCase();
        if (redeemableKeys.remove(upperKey)) {
            grantVetKey(playerUuid);
            setDirty();
            return true;
        }
        return false;
    }
}
