package net.gojo.swemaddon.handler.personality;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.SWEMAddonConfig;

import java.util.UUID;

@Mod.EventBusSubscriber
public class PersonalityAttributeHandler {

    private static final UUID ATHLETIC_SPEED_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567890");
    private static final UUID ATHLETIC_JUMP_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567891");
    private static final UUID LOYAL_SPEED_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567892");
    private static final UUID LOYAL_JUMP_UUID = UUID.fromString("a1b2c3d4-e5f6-7890-abcd-ef1234567893");

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null)
            return;

        if (entity.level().isClientSide())
            return;

        if (!net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(entity))
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded())
            return;

        String personality = entity.getPersistentData().getString("personality");
        if (personality == null || personality.isEmpty())
            return;

        LivingEntity living = (LivingEntity) entity;

        switch (personality) {
            case "Athletic":
                handleAthletic(living);
                break;
            case "Loyal":
                handleLoyal(living);
                break;
            default:

                removeModifier(living, Attributes.MOVEMENT_SPEED, ATHLETIC_SPEED_UUID);
                removeModifier(living, Attributes.MOVEMENT_SPEED, LOYAL_SPEED_UUID);

                try {
                    removeModifier(living, Attributes.JUMP_STRENGTH, ATHLETIC_JUMP_UUID);
                    removeModifier(living, Attributes.JUMP_STRENGTH, LOYAL_JUMP_UUID);
                } catch (Exception e) {

                }
                break;
        }
    }

    private static void handleAthletic(LivingEntity entity) {
        double speedBoost = SWEMAddonConfig.ATHLETIC_SPEED_BOOST.get() / 100.0;
        double jumpBoost = SWEMAddonConfig.ATHLETIC_JUMP_BOOST.get() / 100.0;

        applyModifier(entity, Attributes.MOVEMENT_SPEED, ATHLETIC_SPEED_UUID, "Athletic Speed Boost", speedBoost);

        try {
            applyModifier(entity, Attributes.JUMP_STRENGTH, ATHLETIC_JUMP_UUID, "Athletic Jump Boost", jumpBoost);
        } catch (Exception e) {

        }
    }

    private static void handleLoyal(LivingEntity entity) {

        double speedBoost = SWEMAddonConfig.LOYAL_SPEED_BOOST.get() / 100.0;
        double jumpBoost = SWEMAddonConfig.LOYAL_JUMP_BOOST.get() / 100.0;

        applyModifier(entity, Attributes.MOVEMENT_SPEED, LOYAL_SPEED_UUID, "Loyal Speed Boost", speedBoost);

        try {
            applyModifier(entity, Attributes.JUMP_STRENGTH, LOYAL_JUMP_UUID, "Loyal Jump Boost", jumpBoost);
        } catch (Exception e) {

        }
    }

    private static void applyModifier(LivingEntity entity,
            net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID uuid, String name, double amount) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance == null)
            return;

        AttributeModifier existing = instance.getModifier(uuid);
        if (existing != null) {

            if (Math.abs(existing.getAmount() - amount) < 0.0001)
                return;

            instance.removeModifier(uuid);
        }

        AttributeModifier modifier = new AttributeModifier(uuid, name, amount,
                AttributeModifier.Operation.MULTIPLY_BASE);
        instance.addPermanentModifier(modifier);
    }

    private static void removeModifier(LivingEntity entity,
            net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID uuid) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(uuid);
        }
    }
}
