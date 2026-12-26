package net.gojo.swemaddon.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class BrandManager extends SavedData {

    private static final String DATA_NAME = "swemaddon_brands";
    private int nextBrandId = 1;
    private final Map<String, BrandData> brands = new HashMap<>();

    public static class BrandData {
        public int id;
        public String name;
        public String ownerUUID;
        public Set<String> coOwnerUUIDs = new HashSet<>();
        public boolean abandoned = false;

        public BrandData(int id, String name, String ownerUUID) {
            this.id = id;
            this.name = name;
            this.ownerUUID = ownerUUID;
        }

        public CompoundTag save() {
            CompoundTag tag = new CompoundTag();
            tag.putInt("id", id);
            tag.putString("name", name);
            tag.putString("owner", ownerUUID);
            tag.putBoolean("abandoned", abandoned);
            ListTag coOwners = new ListTag();
            for (String uuid : coOwnerUUIDs) {
                coOwners.add(StringTag.valueOf(uuid));
            }
            tag.put("coOwners", coOwners);
            return tag;
        }

        public static BrandData load(CompoundTag tag) {
            BrandData data = new BrandData(
                    tag.getInt("id"),
                    tag.getString("name"),
                    tag.getString("owner"));
            data.abandoned = tag.getBoolean("abandoned");
            ListTag coOwners = tag.getList("coOwners", Tag.TAG_STRING);
            for (int i = 0; i < coOwners.size(); i++) {
                data.coOwnerUUIDs.add(coOwners.getString(i));
            }
            return data;
        }
    }

    public BrandManager() {
        super();
    }

    public static BrandManager load(CompoundTag tag) {
        BrandManager manager = new BrandManager();
        manager.nextBrandId = tag.getInt("nextBrandId");
        CompoundTag brandsTag = tag.getCompound("brands");
        for (String key : brandsTag.getAllKeys()) {
            manager.brands.put(key, BrandData.load(brandsTag.getCompound(key)));
        }
        return manager;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        tag.putInt("nextBrandId", nextBrandId);
        CompoundTag brandsTag = new CompoundTag();
        for (Map.Entry<String, BrandData> entry : brands.entrySet()) {
            brandsTag.put(entry.getKey(), entry.getValue().save());
        }
        tag.put("brands", brandsTag);
        return tag;
    }

    public static BrandManager get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(BrandManager::load, BrandManager::new, DATA_NAME);
    }

    public BrandData createBrand(String name, String ownerUUID) {
        if (brands.containsKey(name.toLowerCase()))
            return null;
        BrandData data = new BrandData(nextBrandId++, name, ownerUUID);
        brands.put(name.toLowerCase(), data);
        setDirty();
        return data;
    }

    public BrandData getBrand(String name) {
        return brands.get(name.toLowerCase());
    }

    public boolean abandonBrand(String name, String ownerUUID) {
        BrandData data = brands.get(name.toLowerCase());
        if (data != null && data.ownerUUID.equals(ownerUUID) && !data.abandoned) {
            data.abandoned = true;
            setDirty();
            return true;
        }
        return false;
    }

    public Map<String, BrandData> getBrandsForPlayer(String ownerUUID) {
        Map<String, BrandData> result = new HashMap<>();
        for (Map.Entry<String, BrandData> entry : brands.entrySet()) {
            if (entry.getValue().ownerUUID.equals(ownerUUID) && !entry.getValue().abandoned) {
                result.put(entry.getKey(), entry.getValue());
            }
        }
        return result;
    }

    public Map<String, BrandData> getAccessibleBrands(String playerUUID) {
        Map<String, BrandData> result = new HashMap<>();
        for (Map.Entry<String, BrandData> entry : brands.entrySet()) {
            BrandData data = entry.getValue();
            if (!data.abandoned && (data.ownerUUID.equals(playerUUID) || data.coOwnerUUIDs.contains(playerUUID))) {
                result.put(entry.getKey(), data);
            }
        }
        return result;
    }

    public Map<String, BrandData> getAllBrands() {
        return new HashMap<>(brands);
    }

    public boolean addCoOwner(String brandName, String ownerUUID, String coOwnerUUID) {
        BrandData data = brands.get(brandName.toLowerCase());
        if (data != null && data.ownerUUID.equals(ownerUUID)) {
            data.coOwnerUUIDs.add(coOwnerUUID);
            setDirty();
            return true;
        }
        return false;
    }

    public boolean removeCoOwner(String brandName, String ownerUUID, String coOwnerUUID) {
        BrandData data = brands.get(brandName.toLowerCase());
        if (data != null && data.ownerUUID.equals(ownerUUID)) {
            boolean removed = data.coOwnerUUIDs.remove(coOwnerUUID);
            if (removed)
                setDirty();
            return removed;
        }
        return false;
    }

    public boolean deleteBrand(String name) {
        BrandData removed = brands.remove(name.toLowerCase());
        if (removed != null) {
            setDirty();
            return true;
        }
        return false;
    }

    public static void clearHorseBrand(Entity horse) {
        if (horse != null) {
            horse.getPersistentData().putString("swemaddon_brand", "");
        }
    }
}
