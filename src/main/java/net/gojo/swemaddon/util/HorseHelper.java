package net.gojo.swemaddon.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.registries.ForgeRegistries;

import net.gojo.swemaddon.SWEMAddonConfig;

import java.lang.reflect.Method;
import java.util.List;
import java.util.UUID;

public class HorseHelper {

    public enum HorseKind {
        SWEM,
        VANILLA,
        RHG,
        OTHER
    }

    private static Method swemGetBreeding;
    private static Method swemIsFemale;
    private static Method swemIsInfertile;
    private static Method rhgIsMale;
    private static Method rhgIsFertile;

    private HorseHelper() {
    }

    public static HorseKind getKind(Entity entity) {
        if (entity == null)
            return HorseKind.OTHER;
        var key = ForgeRegistries.ENTITY_TYPES.getKey(entity.getType());
        return key == null ? HorseKind.OTHER : getKindFromKey(key.toString());
    }

    public static HorseKind getKindFromKey(String entityKey) {
        if (entityKey == null || entityKey.isEmpty())
            return HorseKind.OTHER;

        if ("swem:swem_horse".equals(entityKey)
                || entityKey.contains("swemaddendum")
                || entityKey.contains("swem_addendum"))
            return HorseKind.SWEM;

        if ("minecraft:horse".equals(entityKey)
                || "minecraft:donkey".equals(entityKey)
                || "minecraft:mule".equals(entityKey))
            return HorseKind.VANILLA;

        if ("horse_colors:horse_felinoid".equals(entityKey)
                || "horse_colors:donkey".equals(entityKey)
                || "horse_colors:mule".equals(entityKey))
            return HorseKind.RHG;

        return HorseKind.OTHER;
    }

    public static boolean isKindEnabled(HorseKind kind) {
        if (kind == null || kind == HorseKind.OTHER)
            return false;

        if (!SWEMAddonConfig.SPEC.isLoaded())
            return true;
        switch (kind) {
            case SWEM:
                return SWEMAddonConfig.ENABLE_EQUINE_SWEM.get();
            case VANILLA:
                return SWEMAddonConfig.ENABLE_EQUINE_VANILLA.get();
            case RHG:
                return SWEMAddonConfig.ENABLE_EQUINE_RHG.get();
            default:
                return false;
        }
    }

    public static boolean isSupportedHorse(Entity entity) {
        return isKindEnabled(getKind(entity));
    }

    public static boolean isSwemHorse(Entity entity) {
        return getKind(entity) == HorseKind.SWEM && isKindEnabled(HorseKind.SWEM);
    }

    public static boolean isSwemHorseKey(String entityKey) {
        return getKindFromKey(entityKey) == HorseKind.SWEM;
    }

    public static boolean isVanillaHorse(Entity entity) {
        return getKind(entity) == HorseKind.VANILLA;
    }

    public static boolean isRhgHorse(Entity entity) {
        return getKind(entity) == HorseKind.RHG;
    }

    public static Entity getTargetedHorse(Player player) {
        if (player == null)
            return null;
        Entity vehicle = player.getVehicle();
        if (vehicle != null && isSupportedHorse(vehicle))
            return vehicle;

        Level level = player.level();
        Vec3 eye = player.getEyePosition(1.0F);
        Vec3 look = player.getViewVector(1.0F);
        Vec3 reach = eye.add(look.scale(6.0D));
        AABB box = player.getBoundingBox().expandTowards(look.scale(6.0D)).inflate(2.0D);
        List<Entity> candidates = level.getEntities(player, box,
                e -> isSupportedHorse(e) && e.isAlive());
        Entity best = null;
        double bestDist = Double.MAX_VALUE;
        for (Entity e : candidates) {
            AABB eb = e.getBoundingBox();
            if (eb.clip(eye, reach).isPresent()) {
                double d = eye.distanceToSqr(e.position());
                if (d < bestDist) {
                    bestDist = d;
                    best = e;
                }
            }
        }
        return best;
    }

    public static UUID getOwnerUUID(Entity entity) {
        if (entity == null)
            return null;

        if (entity instanceof OwnableEntity ownable) {
            UUID id = ownable.getOwnerUUID();
            if (id != null)
                return id;
        }

        String swemOwner = invokeString(entity, "getPlayerOwner");
        if (swemOwner != null && !swemOwner.isEmpty()) {
            try {
                return UUID.fromString(swemOwner);
            } catch (IllegalArgumentException ignored) {
            }
        }

        var data = entity.getPersistentData();
        for (String key : new String[] { "OwnerUUID", "Owner", "owner", "swem_owner" }) {
            String value = data.getString(key);
            if (!value.isEmpty()) {
                try {
                    return UUID.fromString(value);
                } catch (IllegalArgumentException ignored) {
                }
            }
        }
        return null;
    }

    public static String getOwnerUUIDString(Entity entity) {
        UUID id = getOwnerUUID(entity);
        return id == null ? "" : id.toString();
    }

    public static String getGenderDisplay(Entity entity) {
        if (entity == null)
            return null;

        HorseKind kind = getKind(entity);
        if (kind == HorseKind.SWEM) {
            try {
                Object breeding = swemGetBreeding().invoke(entity);
                if (breeding == null)
                    return null;
                boolean female = (boolean) swemIsFemale().invoke(breeding);
                boolean infertile = (boolean) swemIsInfertile().invoke(breeding);
                boolean baby = isBaby(entity);
                if (female)
                    return baby ? "Filly" : "Mare";
                if (infertile)
                    return "Gelding";
                return baby ? "Colt" : "Stallion";
            } catch (ReflectiveOperationException | LinkageError e) {
                return null;
            }
        }

        if (kind == HorseKind.RHG) {
            try {
                boolean male = (boolean) rhgIsMale().invoke(entity);
                boolean fertile = true;
                try {
                    fertile = (boolean) rhgIsFertile().invoke(entity);
                } catch (ReflectiveOperationException | LinkageError ignored) {
                }
                boolean baby = isBaby(entity);
                if (male && !fertile)
                    return "Gelding";
                if (male)
                    return baby ? "Colt" : "Stallion";
                return baby ? "Filly" : "Mare";
            } catch (ReflectiveOperationException | LinkageError e) {
                return null;
            }
        }

        return null;
    }

    public static boolean isFemaleHorse(Entity entity) {
        if (entity == null)
            return false;
        HorseKind kind = getKind(entity);
        if (kind == HorseKind.SWEM) {
            try {
                Object breeding = swemGetBreeding().invoke(entity);
                return breeding != null && (boolean) swemIsFemale().invoke(breeding);
            } catch (ReflectiveOperationException | LinkageError e) {
                return false;
            }
        }
        if (kind == HorseKind.RHG) {
            try {
                return !(boolean) rhgIsMale().invoke(entity);
            } catch (ReflectiveOperationException | LinkageError e) {
                return false;
            }
        }
        return false;
    }

    private static Method swemGetBreeding() throws ReflectiveOperationException {
        if (swemGetBreeding == null) {
            Class<?> horse = Class.forName("com.alaharranhonor.swem.forge.entities.horse.SWEMHorseEntityBase");
            swemGetBreeding = horse.getMethod("getBreeding");
        }
        return swemGetBreeding;
    }

    private static Method swemIsFemale() throws ReflectiveOperationException {
        if (swemIsFemale == null) {
            Class<?> breeding = Class.forName(
                    "com.alaharranhonor.swem.forge.entities.horse.behaviors.impl.BreedingBehavior");
            swemIsFemale = breeding.getMethod("isFemale");
        }
        return swemIsFemale;
    }

    private static Method swemIsInfertile() throws ReflectiveOperationException {
        if (swemIsInfertile == null) {
            Class<?> breeding = Class.forName(
                    "com.alaharranhonor.swem.forge.entities.horse.behaviors.impl.BreedingBehavior");
            swemIsInfertile = breeding.getMethod("isInfertile");
        }
        return swemIsInfertile;
    }

    private static Method rhgIsMale() throws ReflectiveOperationException {
        if (rhgIsMale == null) {
            Class<?> horse = Class.forName("sekelsta.horse_colors.entity.AbstractHorseGenetic");
            rhgIsMale = horse.getMethod("isMale");
        }
        return rhgIsMale;
    }

    private static Method rhgIsFertile() throws ReflectiveOperationException {
        if (rhgIsFertile == null) {
            Class<?> horse = Class.forName("sekelsta.horse_colors.entity.AbstractHorseGenetic");
            rhgIsFertile = horse.getMethod("isFertile");
        }
        return rhgIsFertile;
    }

    private static boolean isBaby(Entity entity) {
        return entity instanceof net.minecraft.world.entity.AgeableMob ageable && ageable.isBaby();
    }

    private static String invokeString(Object target, String methodName) {
        try {
            Object result = target.getClass().getMethod(methodName).invoke(target);
            if (result instanceof java.util.Optional<?> optional) {
                if (optional.isEmpty())
                    return "";
                Object value = optional.get();
                if (value instanceof Player player)
                    return player.getUUID().toString();
                return value == null ? "" : value.toString();
            }
            return result == null ? "" : result.toString();
        } catch (ReflectiveOperationException | LinkageError e) {
            return "";
        }
    }
}
