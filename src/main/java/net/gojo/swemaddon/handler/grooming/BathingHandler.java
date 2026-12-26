package net.gojo.swemaddon.handler.grooming;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.util.GroomingPoints;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.TimeHelper;

@Mod.EventBusSubscriber
public class BathingHandler {

    public static final String TAG_STAGE = "swemaddon_bathStage";
    public static final String TAG_WET_UNTIL = "swemaddon_bathWetUntil";
    public static final String TAG_BATH_DAY = "swemaddon_bathDay";
    public static final String TAG_MEDICATED = "swemaddon_bathMedicated";

    private static final int STAGE_DRY = 0;
    private static final int STAGE_WET = 1;
    private static final int STAGE_SHAMPOOED = 2;
    private static final int STAGE_CLEAN = 3;

    private static final long WET_DURATION_TICKS = 6000L;

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide())
            return;

        Entity target = event.getTarget();
        if (!HorseHelper.isSupportedHorse(target))
            return;

        Player player = event.getEntity();
        InteractionHand hand = heldBathingHand(player);
        if (hand == null)
            return;

        ItemStack held = player.getItemInHand(hand);
        if (held.isEmpty())
            return;

        if (held.is(Items.WATER_BUCKET)) {
            event.setCanceled(true);
            useWater(player, target, held, hand);
        } else if (held.is(SwemAddonItems.SHAMPOO.get())
                || held.is(SwemAddonItems.MEDICATED_SHAMPOO.get())) {
            event.setCanceled(true);
            useShampoo(player, target, held, hand,
                    held.is(SwemAddonItems.MEDICATED_SHAMPOO.get()));
        } else if (held.is(SwemAddonItems.SWEAT_SCRAPER.get())) {
            event.setCanceled(true);
            useScraper(player, target, held, hand);
        }
    }

    private static InteractionHand heldBathingHand(Player player) {
        if (isBathingItem(player.getMainHandItem()))
            return InteractionHand.MAIN_HAND;
        if (isBathingItem(player.getOffhandItem()))
            return InteractionHand.OFF_HAND;
        return null;
    }

    private static boolean isBathingItem(ItemStack stack) {
        return !stack.isEmpty()
                && (stack.is(Items.WATER_BUCKET)
                        || stack.is(SwemAddonItems.SHAMPOO.get())
                        || stack.is(SwemAddonItems.MEDICATED_SHAMPOO.get())
                        || stack.is(SwemAddonItems.SWEAT_SCRAPER.get()));
    }

    private static void useWater(Player player, Entity horse, ItemStack held, InteractionHand hand) {
        var data = horse.getPersistentData();
        int stage = data.getInt(TAG_STAGE);
        long today = TimeHelper.currentDay(horse);

        if ((stage == STAGE_CLEAN || stage == STAGE_DRY) && data.getLong(TAG_BATH_DAY) == today) {
            player.displayClientMessage(Component.literal(
                    "§eThis horse has already been bathed today. Try again tomorrow."), true);
            return;
        }

        if (stage == STAGE_CLEAN) {
            data.putInt(TAG_STAGE, STAGE_DRY);
            stage = STAGE_DRY;
        }
        if (stage == STAGE_WET) {
            player.displayClientMessage(Component.literal(
                    "§eThe horse is already wet. Apply shampoo next."), true);
            return;
        }
        if (stage == STAGE_SHAMPOOED) {
            player.displayClientMessage(Component.literal(
                    "§eThe horse is already lathered. Use the sweat scraper."), true);
            return;
        }

        data.putInt(TAG_STAGE, STAGE_WET);
        data.putLong(TAG_WET_UNTIL, horse.level().getGameTime() + WET_DURATION_TICKS);
        data.putBoolean(TAG_MEDICATED, false);

        if (!player.isCreative()) {
            held.shrink(1);
            ItemStack bucket = new ItemStack(Items.BUCKET);
            if (!player.getInventory().add(bucket))
                player.drop(bucket, false);
        }

        horse.level().playSound(null, horse.blockPosition(),
                SoundEvents.BUCKET_EMPTY, SoundSource.NEUTRAL, 1.0F, 1.0F);
        player.displayClientMessage(Component.literal(
                "§bYou wet the horse. Now apply shampoo."), true);
    }

    private static void useShampoo(Player player, Entity horse, ItemStack held, InteractionHand hand,
            boolean medicated) {
        var data = horse.getPersistentData();
        int stage = data.getInt(TAG_STAGE);

        if (stage == STAGE_DRY) {
            player.displayClientMessage(Component.literal(
                    "§eWet the horse with a water bucket first."), true);
            return;
        }
        if (stage == STAGE_SHAMPOOED) {
            player.displayClientMessage(Component.literal(
                    "§eThe horse is already lathered. Use the sweat scraper."), true);
            return;
        }
        if (stage == STAGE_CLEAN) {
            player.displayClientMessage(Component.literal(
                    "§eThis horse is already clean."), true);
            return;
        }

        data.putInt(TAG_STAGE, STAGE_SHAMPOOED);
        data.putBoolean(TAG_MEDICATED, medicated);

        if (!player.isCreative())
            held.shrink(1);

        horse.level().playSound(null, horse.blockPosition(),
                SoundEvents.BOTTLE_EMPTY, SoundSource.NEUTRAL, 0.8F, 1.2F);
        player.displayClientMessage(Component.literal(medicated
                ? "§dMedicated shampoo lathered in. Now use the sweat scraper."
                : "§bShampoo lathered in. Now use the sweat scraper."), true);
    }

    private static void useScraper(Player player, Entity horse, ItemStack held, InteractionHand hand) {
        var data = horse.getPersistentData();
        int stage = data.getInt(TAG_STAGE);

        if (stage == STAGE_DRY) {
            player.displayClientMessage(Component.literal(
                    "§eThe horse needs a water bucket and shampoo first."), true);
            return;
        }
        if (stage == STAGE_WET) {
            player.displayClientMessage(Component.literal(
                    "§eApply shampoo before using the sweat scraper."), true);
            return;
        }
        if (stage != STAGE_SHAMPOOED) {
            player.displayClientMessage(Component.literal(
                    "§eThis horse is already clean."), true);
            return;
        }

        boolean medicated = data.getBoolean(TAG_MEDICATED);
        data.putInt(TAG_STAGE, STAGE_CLEAN);
        data.remove(TAG_WET_UNTIL);
        data.putLong(TAG_BATH_DAY, TimeHelper.currentDay(horse));
        data.putBoolean(TAG_MEDICATED, false);

        int awarded = GroomingPoints.add(horse, 4);

        if (!player.isCreative()) {
            int maxUses = net.gojo.swemaddon.SWEMAddonConfig.SPEC.isLoaded()
                    ? net.gojo.swemaddon.SWEMAddonConfig.SWEAT_SCRAPER_MAX_USES.get()
                    : 100;
            GroomingHandler.consumeToolUse(player, held, hand, maxUses);
        }

        horse.level().playSound(null, horse.blockPosition(),
                SoundEvents.ARMOR_EQUIP_LEATHER, SoundSource.NEUTRAL, 1.0F, 1.2F);

        if (horse.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    horse.getX(), horse.getY() + 1.2, horse.getZ(),
                    10, 0.7, 0.4, 0.7, 0.01);
        }

        if (medicated) {
            net.gojo.swemaddon.handler.illness.TreatmentInteractionHandler
                    .completeMedicatedBath(horse, player);
        } else if (net.gojo.swemaddon.illness.IllnessHelper.hasIllness(horse,
                net.gojo.swemaddon.illness.IllnessType.RAIN_ROT)) {
            player.displayClientMessage(Component.literal(
                    "§eRain Rot requires medicated shampoo, not regular shampoo."), true);
        }

        player.displayClientMessage(Component.literal(awarded > 0
                ? "§aBath complete! Grooming points +" + awarded + "."
                : "§aBath complete!"), true);
        net.gojo.swemaddon.procedures.SyncProcedure.executeLight(horse);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;
        if (!HorseHelper.isSupportedHorse(entity))
            return;

        var data = entity.getPersistentData();
        int stage = data.getInt(TAG_STAGE);
        if (stage != STAGE_WET && stage != STAGE_SHAMPOOED)
            return;

        long wetUntil = data.getLong(TAG_WET_UNTIL);
        if (wetUntil > 0 && entity.level().getGameTime() > wetUntil) {
            data.putInt(TAG_STAGE, STAGE_DRY);
            data.remove(TAG_WET_UNTIL);
            data.putBoolean(TAG_MEDICATED, false);
            net.gojo.swemaddon.procedures.SyncProcedure.executeLight(entity);
            return;
        }

        if ((entity.tickCount + entity.getId()) % 10 != 0)
            return;

        if (entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.SPLASH,
                    entity.getX(), entity.getY() + 0.9, entity.getZ(),
                    4, 0.45, 0.25, 0.45, 0.02);
            if (stage == STAGE_SHAMPOOED) {
                serverLevel.sendParticles(ParticleTypes.BUBBLE_POP,
                        entity.getX(), entity.getY() + 1.1, entity.getZ(),
                        3, 0.4, 0.3, 0.4, 0.01);
            }
        }
    }
}
