package net.gojo.swemaddon.handler.grooming;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;

import net.gojo.swemaddon.util.GroomingPoints;
import net.gojo.swemaddon.util.HorseHelper;

@Mod.EventBusSubscriber
public class FlySprayHandler {

    public static final String TAG_FLY_SPRAY_TIMESTAMP = "swemaddon_flySprayTimestamp";

    public static final long FLY_SPRAY_PROTECTION_MS = 3L * 24L * 60L * 60L * 1000L;

    public static final int FLY_SPRAY_MAX_USES = 8;

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide() || event.isCanceled())
            return;

        Entity target = event.getTarget();
        if (target == null || !HorseHelper.isSupportedHorse(target))
            return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();

        if (!isFlySpray(held)) {
            held = player.getOffhandItem();
            if (!isFlySpray(held))
                return;
        }

        target.getPersistentData().putLong(TAG_FLY_SPRAY_TIMESTAMP, System.currentTimeMillis());
        int awarded = GroomingPoints.add(target, 1);

        player.displayClientMessage(Component.literal("§aFly spray applied! Protection lasts 3 days."
                + (GroomingPoints.isEnabled() ? " §7(+" + awarded + " grooming point)" : "")), true);

        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.COMPOSTER,
                    target.getX(), target.getY() + 1.0, target.getZ(),
                    8, 0.5, 0.4, 0.5, 0.02);
        }
    }

    public static boolean isFlySpray(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && "swem".equals(key.getNamespace()) && key.getPath().contains("spray_fly");
    }

    public static boolean isProtected(Entity entity) {
        long timestamp = entity.getPersistentData().getLong(TAG_FLY_SPRAY_TIMESTAMP);
        if (timestamp <= 0)
            return false;
        return (System.currentTimeMillis() - timestamp) < FLY_SPRAY_PROTECTION_MS;
    }
}
