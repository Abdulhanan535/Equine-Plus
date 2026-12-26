package net.gojo.swemaddon.handler.personality;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import net.gojo.swemaddon.SWEMAddonConfig;

import java.util.List;

@Mod.EventBusSubscriber
public class PersonalityTrainingHandler {

    private static final String TRAINING_MODIFIER_KEY = "swem_addon_training_modifier";
    private static final String REFUSE_MODIFIER_KEY = "swem_addon_refuse_modifier";
    private static final String NEAR_HORSES_KEY = "swem_addon_near_horses";

    private static final int UPDATE_INTERVAL = 20;

    private static final double SOCIAL_SEARCH_RADIUS = 16.0;

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null)
            return;

        if (entity.level().isClientSide())
            return;

        if (!net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(entity))
            return;

        if ((entity.tickCount + entity.getId()) % UPDATE_INTERVAL != 0)
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded())
            return;

        String personality = entity.getPersistentData().getString("personality");
        if (personality == null || personality.isEmpty())
            return;

        LivingEntity living = (LivingEntity) entity;

        double trainingModifier = 0.0;
        double refuseModifier = 0.0;
        int nearbyHorses = 0;

        switch (personality) {
            case "Gentle":

                refuseModifier = -SWEMAddonConfig.GENTLE_REFUSE_REDUCTION.get();
                break;

            case "Stubborn":

                trainingModifier = SWEMAddonConfig.STUBBORN_TRAINING_BOOST.get();
                refuseModifier = SWEMAddonConfig.STUBBORN_REFUSE_INCREASE.get();
                break;

            case "Lazy":

                trainingModifier = -SWEMAddonConfig.LAZY_TRAINING_PENALTY.get();
                break;

            case "Social":

                nearbyHorses = countNearbyHorses(living);
                if (nearbyHorses > 0) {

                    trainingModifier = SWEMAddonConfig.SOCIAL_TRAINING_BOOST.get();
                }
                break;

            default:

                break;
        }

        entity.getPersistentData().putDouble(TRAINING_MODIFIER_KEY, trainingModifier);
        entity.getPersistentData().putDouble(REFUSE_MODIFIER_KEY, refuseModifier);
        entity.getPersistentData().putInt(NEAR_HORSES_KEY, nearbyHorses);
    }

    private static int countNearbyHorses(LivingEntity entity) {
        Level level = entity.level();
        AABB searchBox = entity.getBoundingBox().inflate(SOCIAL_SEARCH_RADIUS);

        List<Entity> nearbyEntities = level.getEntities(entity, searchBox, e -> {
            if (e == entity)
                return false;
            return net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(e);
        });

        return nearbyEntities.size();
    }

    public static double getTrainingModifier(Entity entity) {
        if (entity == null)
            return 0.0;
        return entity.getPersistentData().getDouble(TRAINING_MODIFIER_KEY);
    }

    public static double getRefuseModifier(Entity entity) {
        if (entity == null)
            return 0.0;
        return entity.getPersistentData().getDouble(REFUSE_MODIFIER_KEY);
    }

    public static int getNearbyHorseCount(Entity entity) {
        if (entity == null)
            return 0;
        return entity.getPersistentData().getInt(NEAR_HORSES_KEY);
    }

    public static double applyTrainingModifier(Entity entity, double baseValue) {
        double modifier = getTrainingModifier(entity);
        return baseValue * (1.0 + modifier / 100.0);
    }

    public static double applyRefuseModifier(Entity entity, double baseChance) {
        double modifier = getRefuseModifier(entity);
        double adjusted = baseChance * (1.0 + modifier / 100.0);

        return Math.max(0.0, Math.min(100.0, adjusted));
    }
}
