package net.gojo.swemaddon.handler.illness;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityMountEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.illness.*;
import net.gojo.swemaddon.util.HorseHelper;

import java.util.List;
import java.util.UUID;

@Mod.EventBusSubscriber
public class IllnessEffectHandler {

    private static final UUID ILLNESS_SPEED_UUID = UUID.fromString("b2c3d4e5-f6a7-8901-bcde-f12345678901");
    private static final int EFFECT_CHECK_INTERVAL = 40;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;
        if (entity.tickCount % EFFECT_CHECK_INTERVAL != 0)
            return;

        if (!HorseHelper.isSupportedHorse(entity))
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded() || !SWEMAddonConfig.ENABLE_ILLNESS.get()) {
            removeSpeedModifier((LivingEntity) entity);
            return;
        }

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(entity);

        IllnessEffect worstEffect = IllnessEffect.NONE;
        for (IllnessInstance illness : illnesses) {
            IllnessEffect effect = illness.getActiveEffect(entity);
            if (getEffectPriority(effect) > getEffectPriority(worstEffect)) {
                worstEffect = effect;
            }
        }

        if (worstEffect == IllnessEffect.ALMOST_FULL_SLOW) {
            double reduction = SWEMAddonConfig.ILLNESS_SPEED_REDUCTION.get() / 100.0;
            applySpeedModifier((LivingEntity) entity, -reduction);
        } else if (worstEffect == IllnessEffect.FULL_SLOW) {
            applySpeedModifier((LivingEntity) entity, -0.99);
        } else {
            removeSpeedModifier((LivingEntity) entity);
        }

        if (entity.tickCount % 40 == 0 && entity.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            boolean hasUndiagnosed = false;
            for (IllnessInstance illness : illnesses) {
                if (!illness.isDiagnosed()) {
                    hasUndiagnosed = true;
                    break;
                }
            }
            if (hasUndiagnosed) {
                serverLevel.sendParticles(
                        net.minecraft.core.particles.ParticleTypes.DAMAGE_INDICATOR,
                        entity.getX(), entity.getY() + 1.2, entity.getZ(),
                        3, 0.3, 0.3, 0.3, 0.05);
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onMount(EntityMountEvent event) {
        if (event.getLevel().isClientSide())
            return;
        if (!event.isMounting())
            return;

        Entity mounted = event.getEntityBeingMounted();
        if (mounted == null)
            return;

        if (!HorseHelper.isSupportedHorse(mounted))
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded() || !SWEMAddonConfig.ENABLE_ILLNESS.get())
            return;

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(mounted);
        for (IllnessInstance illness : illnesses) {
            if (illness.getActiveEffect(mounted) == IllnessEffect.CANT_RIDE) {
                event.setCanceled(true);
                Entity rider = event.getEntityMounting();
                if (rider instanceof Player player) {
                    player.displayClientMessage(
                            Component.literal("§cThis horse has " + illness.getType().getDisplayName()
                                    + " and cannot be ridden."),
                            true);
                }
                return;
            }
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide())
            return;

        Entity target = event.getTarget();
        if (target == null)
            return;

        if (!HorseHelper.isSupportedHorse(target))
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded() || !SWEMAddonConfig.ENABLE_ILLNESS.get())
            return;

        ItemStack held = event.getItemStack();
        if (held.isEmpty())
            return;
        ResourceLocation itemKey = ForgeRegistries.ITEMS.getKey(held.getItem());
        if (itemKey == null)
            return;
        boolean isBridle = "swem".equals(itemKey.getNamespace()) && itemKey.getPath().contains("bridle");
        if (!isBridle)
            return;

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(target);
        for (IllnessInstance illness : illnesses) {
            if (illness.getActiveEffect() == IllnessEffect.NO_BRIDLE) {
                event.setCanceled(true);
                Player player = event.getEntity();
                player.displayClientMessage(
                        Component.literal("§cThis horse has " + illness.getType().getDisplayName()
                                + " and cannot wear a bridle."),
                        true);
                return;
            }
        }
    }

    private static void applySpeedModifier(LivingEntity entity, double amount) {
        AttributeInstance instance = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (instance == null)
            return;

        AttributeModifier existing = instance.getModifier(ILLNESS_SPEED_UUID);
        if (existing != null) {
            if (Math.abs(existing.getAmount() - amount) < 0.001)
                return;
            instance.removeModifier(ILLNESS_SPEED_UUID);
        }

        instance.addTransientModifier(new AttributeModifier(
                ILLNESS_SPEED_UUID, "Illness Speed Debuff", amount,
                AttributeModifier.Operation.MULTIPLY_TOTAL));
    }

    private static void removeSpeedModifier(LivingEntity entity) {
        AttributeInstance instance = entity.getAttribute(Attributes.MOVEMENT_SPEED);
        if (instance != null) {
            instance.removeModifier(ILLNESS_SPEED_UUID);
        }
    }

    private static int getEffectPriority(IllnessEffect effect) {
        switch (effect) {
            case FULL_SLOW:
                return 4;
            case CANT_RIDE:
                return 3;
            case ALMOST_FULL_SLOW:
                return 2;
            case NO_BRIDLE:
                return 1;
            case NONE:
            default:
                return 0;
        }
    }
}
