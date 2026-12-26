package net.gojo.swemaddon.data;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class DisciplineManager extends SavedData {

    private static final String DATA_NAME = "swemaddon_disciplines";

    private final Map<String, Set<String>> playerDisciplines = new HashMap<>();

    public DisciplineManager() {
        super();
    }

    public static DisciplineManager load(CompoundTag tag) {
        DisciplineManager manager = new DisciplineManager();
        if (tag.contains("playerDisciplines", Tag.TAG_COMPOUND)) {
            CompoundTag playersTag = tag.getCompound("playerDisciplines");
            for (String uuid : playersTag.getAllKeys()) {
                Set<String> disciplines = new HashSet<>();
                ListTag list = playersTag.getList(uuid, Tag.TAG_STRING);
                for (int i = 0; i < list.size(); i++) {
                    disciplines.add(list.getString(i));
                }
                manager.playerDisciplines.put(uuid, disciplines);
            }
        }
        return manager;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        CompoundTag playersTag = new CompoundTag();
        for (Map.Entry<String, Set<String>> entry : playerDisciplines.entrySet()) {
            ListTag list = new ListTag();
            for (String discipline : entry.getValue()) {
                list.add(StringTag.valueOf(discipline));
            }
            playersTag.put(entry.getKey(), list);
        }
        tag.put("playerDisciplines", playersTag);
        return tag;
    }

    public static DisciplineManager get(ServerLevel level) {
        return level.getServer().overworld().getDataStorage()
                .computeIfAbsent(DisciplineManager::load, DisciplineManager::new, DATA_NAME);
    }

    public Set<String> getDisciplines(String uuid) {
        return playerDisciplines.getOrDefault(uuid, new HashSet<>());
    }

    public boolean addDiscipline(String uuid, String discipline) {
        Set<String> disciplines = playerDisciplines.computeIfAbsent(uuid, k -> new HashSet<>());
        boolean added = disciplines.add(discipline.toLowerCase());
        if (added) {
            setDirty();
        }
        return added;
    }

    public boolean removeDiscipline(String uuid, String discipline) {
        Set<String> disciplines = playerDisciplines.get(uuid);
        if (disciplines != null) {
            boolean removed = disciplines.remove(discipline.toLowerCase());
            if (removed) {
                if (disciplines.isEmpty()) {
                    playerDisciplines.remove(uuid);
                }
                setDirty();
                return true;
            }
        }
        return false;
    }
}
