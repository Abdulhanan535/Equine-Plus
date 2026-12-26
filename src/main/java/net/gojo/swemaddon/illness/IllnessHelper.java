package net.gojo.swemaddon.illness;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;

import java.util.ArrayList;
import java.util.List;

import net.gojo.swemaddon.util.TimeHelper;

public final class IllnessHelper {

    public static final String ILLNESSES_KEY = "swemaddon_illnesses";
    public static final String VACCINATIONS_KEY = "swemaddon_vaccinations";
    public static final String DEWORMED_KEY = "swemaddon_dewormed";

    private IllnessHelper() {
    }

    public static List<IllnessInstance> getIllnesses(Entity entity) {
        List<IllnessInstance> list = new ArrayList<>();
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(ILLNESSES_KEY, Tag.TAG_LIST))
            return list;

        ListTag listTag = data.getList(ILLNESSES_KEY, Tag.TAG_COMPOUND);
        for (int i = 0; i < listTag.size(); i++) {
            IllnessInstance instance = IllnessInstance.load(listTag.getCompound(i));
            if (instance != null) {
                list.add(instance);
            }
        }
        return list;
    }

    public static void setIllnesses(Entity entity, List<IllnessInstance> illnesses) {
        ListTag listTag = new ListTag();
        for (IllnessInstance instance : illnesses) {
            listTag.add(instance.save());
        }
        entity.getPersistentData().put(ILLNESSES_KEY, listTag);
    }

    public static boolean addIllness(Entity entity, IllnessType type) {
        List<IllnessInstance> illnesses = getIllnesses(entity);

        for (IllnessInstance existing : illnesses) {
            if (existing.getType() == type)
                return false;
        }
        long startTick = entity.level().getGameTime();
        illnesses.add(new IllnessInstance(type, startTick));
        setIllnesses(entity, illnesses);
        return true;
    }

    public static boolean removeIllness(Entity entity, IllnessType type) {
        List<IllnessInstance> illnesses = getIllnesses(entity);
        boolean removed = illnesses.removeIf(i -> i.getType() == type);
        if (removed) {
            setIllnesses(entity, illnesses);
        }
        return removed;
    }

    public static boolean hasIllness(Entity entity, IllnessType type) {
        for (IllnessInstance instance : getIllnesses(entity)) {
            if (instance.getType() == type)
                return true;
        }
        return false;
    }

    public static IllnessInstance getIllness(Entity entity, IllnessType type) {
        for (IllnessInstance instance : getIllnesses(entity)) {
            if (instance.getType() == type)
                return instance;
        }
        return null;
    }

    public static void clearIllnesses(Entity entity) {
        entity.getPersistentData().put(ILLNESSES_KEY, new ListTag());
    }

    private static CompoundTag getVaccinationData(Entity entity) {
        CompoundTag data = entity.getPersistentData();
        if (!data.contains(VACCINATIONS_KEY, Tag.TAG_COMPOUND)) {
            data.put(VACCINATIONS_KEY, new CompoundTag());
        }
        return data.getCompound(VACCINATIONS_KEY);
    }

    public static long getVaccinationTimestamp(Entity entity, IllnessType type) {
        if (type.getPreventionType() != PreventionType.VACCINE)
            return 0L;
        CompoundTag vaccinations = getVaccinationData(entity);
        long timestamp = 0L;

        String enumKey = type.name().toLowerCase(java.util.Locale.ROOT);
        String display = type.getDisplayName().toLowerCase(java.util.Locale.ROOT);
        for (String key : new String[] {
                enumKey,
                display,
                display.replace(' ', '_'),
                enumKey.replace('_', ' ') }) {
            timestamp = Math.max(timestamp, vaccinations.getLong(key));
        }
        return timestamp;
    }

    public static boolean isVaccinatedAgainst(Entity entity, IllnessType type) {
        long timestamp = getVaccinationTimestamp(entity, type);
        if (timestamp <= 0)
            return false;

        long vaccineMs = getVaccineProtectionMs();
        return (System.currentTimeMillis() - timestamp) < vaccineMs;
    }

    public static void vaccinate(Entity entity, IllnessType type) {
        CompoundTag vaccinations = getVaccinationData(entity);
        vaccinations.putLong(type.name().toLowerCase(), System.currentTimeMillis());
        entity.getPersistentData().put(VACCINATIONS_KEY, vaccinations);
    }

    public static boolean isDewormed(Entity entity) {
        long timestamp = entity.getPersistentData().getLong(DEWORMED_KEY);
        if (timestamp <= 0)
            return false;
        long vaccineMs = getVaccineProtectionMs();
        return (System.currentTimeMillis() - timestamp) < vaccineMs;
    }

    public static void deworm(Entity entity) {
        entity.getPersistentData().putLong(DEWORMED_KEY, System.currentTimeMillis());
    }

    public static boolean isProtectedAgainst(Entity entity, IllnessType type) {
        if (entity.getPersistentData().getBoolean("swem_addon_eternal_wellness"))
            return true;
        if (type.getPreventionType() == PreventionType.VACCINE) {
            return isVaccinatedAgainst(entity, type);
        }
        if (type.getPreventionType() == PreventionType.DEWORMER) {
            return isDewormed(entity);
        }
        return false;
    }

    private static long getVaccineProtectionMs() {
        try {
            if (net.gojo.swemaddon.SWEMAddonConfig.SPEC.isLoaded()) {
                int days = net.gojo.swemaddon.SWEMAddonConfig.VACCINE_PROTECTION_DAYS.get();

                return (long) days * 24L * 60L * 60L * 1000L;
            }
        } catch (Exception e) {

        }
        return 30L * 24L * 60L * 60L * 1000L;
    }
}
