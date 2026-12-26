package net.gojo.swemaddon.procedures;

import net.minecraftforge.network.PacketDistributor;

import net.minecraft.world.entity.Entity;
import net.minecraft.nbt.CompoundTag;

import net.gojo.swemaddon.network.EntityDataSyncMessage;
import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.SwemAddonMod;

public class SyncProcedure {

    public static void execute(Entity entity) {
        if (entity == null)
            return;
        SwemAddonMod.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity),
                new EntityDataSyncMessage(entity.getId(), entity.getPersistentData()));
    }

    private static final String[] BASE_KEYS = {
            "swemaddon_needsBrush",
            "swemaddon_needsHoofpick",
            "swemaddon_groomPoints",
            "swemaddon_groomPointsDay",
            "swemaddon_bathStage",
            "swemaddon_bathWetUntil",
            "swemaddon_flySprayTimestamp",
            "swemaddon_lastIcePack",
            "swem_addon_near_horses",
    };

    private static final String[] AGE_KEYS = {
            "age",
            "ageTimer",
            "swemaddon_birthStamp",
    };

    private static final String[] ILLNESS_KEYS = {
            "illness",
            "symptoms",
            "swemaddon_illnesses",
            "swemaddon_vaccinations",
            "swemaddon_dewormed",
    };

    private static final String[] FARRIER_KEYS = {
            "swemaddon_toeLength",
            "swemaddon_lastTrimStamp",
            "swemaddon_shoeType",
            "swemaddon_hasShoes",
            "swemaddon_trimStep",
            "swemaddon_shoeStamp",
    };

    public static void executeLight(Entity entity) {
        if (entity == null)
            return;

        boolean agingEnabled  = !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_AGING.get();
        boolean illnessEnabled = !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_ILLNESS.get();

        CompoundTag fullData = entity.getPersistentData();
        CompoundTag lightData = new CompoundTag();

        for (String key : BASE_KEYS) {
            if (fullData.contains(key)) {
                lightData.put(key, fullData.get(key).copy());
            }
        }

        if (agingEnabled) {
            for (String key : AGE_KEYS) {
                if (fullData.contains(key)) {
                    lightData.put(key, fullData.get(key).copy());
                }
            }
        }

        if (illnessEnabled) {
            for (String key : ILLNESS_KEYS) {
                if (fullData.contains(key)) {
                    lightData.put(key, fullData.get(key).copy());
                }
            }
        }

        boolean farrierEnabled = !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_FARRIER.get();
        if (farrierEnabled) {
            for (String key : FARRIER_KEYS) {
                if (fullData.contains(key)) {
                    lightData.put(key, fullData.get(key).copy());
                }
            }
        }

        if (!lightData.isEmpty()) {
            SwemAddonMod.PACKET_HANDLER.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity),
                    new EntityDataSyncMessage(entity.getId(), lightData));
        }
    }
}
