package net.gojo.swemaddon.handler.grooming;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Entity;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.illness.ShoeType;
import net.gojo.swemaddon.util.HorseHelper;

import java.util.UUID;

@Mod.EventBusSubscriber
public class ShoeEffectHandler {

    private static final UUID SHOE_SPEED_UUID = UUID.fromString("b3c4d5e6-f7a8-9012-bcde-f23456789012");

    @SubscribeEvent
    public static void onEntityTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;
        if (!(entity instanceof LivingEntity living))
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded()
                || !SWEMAddonConfig.ENABLE_FARRIER.get()
                || !HorseHelper.isSupportedHorse(entity)) {
            removeModifier(living, Attributes.MOVEMENT_SPEED, SHOE_SPEED_UUID);
            return;
        }
        String shoeId = entity.getPersistentData().getString(FarrierHandler.TAG_SHOE_TYPE);
        ShoeType shoe = ShoeType.fromId(shoeId);

        if (shoe == ShoeType.EGG_BAR_SHOES || shoe == ShoeType.HEART_BAR_SHOES || shoe == ShoeType.NONE) {
            removeModifier(living, Attributes.MOVEMENT_SPEED, SHOE_SPEED_UUID);
            return;
        }

        double boost = shoe.getSpeedBoost();
        if (boost <= 0) {
            removeModifier(living, Attributes.MOVEMENT_SPEED, SHOE_SPEED_UUID);
            return;
        }

        String personality = entity.getPersistentData().getString("personality");
        if ("Athletic".equals(personality) || "Loyal".equals(personality)) {
            removeModifier(living, Attributes.MOVEMENT_SPEED, SHOE_SPEED_UUID);
            return;
        }
        if ("Social".equals(personality)
                && net.gojo.swemaddon.handler.personality.PersonalityTrainingHandler.getNearbyHorseCount(entity) > 0) {
            removeModifier(living, Attributes.MOVEMENT_SPEED, SHOE_SPEED_UUID);
            return;
        }

        applyModifier(living, Attributes.MOVEMENT_SPEED, SHOE_SPEED_UUID, "Shoe Speed Boost", boost);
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
        instance.addPermanentModifier(new AttributeModifier(uuid, name, amount, AttributeModifier.Operation.MULTIPLY_BASE));
    }

    private static void removeModifier(LivingEntity entity,
            net.minecraft.world.entity.ai.attributes.Attribute attribute, UUID uuid) {
        AttributeInstance instance = entity.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(uuid);
        }
    }
}
