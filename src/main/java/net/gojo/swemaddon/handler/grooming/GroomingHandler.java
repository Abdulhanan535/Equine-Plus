package net.gojo.swemaddon.handler.grooming;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.event.entity.player.PlayerEvent;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.util.GroomingPoints;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.TimeHelper;

@Mod.EventBusSubscriber
public class GroomingHandler {

    private static final String TAG_BRUSH_TIMER = "swemaddon_brushTimer";
    private static final String TAG_HOOF_TIMER = "swemaddon_hoofTimer";
    private static final String TAG_NEEDS_BRUSH = "swemaddon_needsBrush";
    private static final String TAG_NEEDS_HOOFPICK = "swemaddon_needsHoofpick";

    private static boolean tickEnabled() {
        return !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_GROOMING_TICK.get();
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        Player player = event.getEntity();
        if (player.level().isClientSide())
            return;
        normalizeStackableTool(player.getMainHandItem());
        normalizeStackableTool(player.getOffhandItem());
        for (ItemStack stack : player.getInventory().items)
            normalizeStackableTool(stack);
    }

    private static void normalizeStackableTool(ItemStack stack) {
        if (stack.isEmpty())
            return;
        if (!stack.is(SwemAddonItems.SWEAT_SCRAPER.get())
                && !stack.is(SwemAddonItems.MANE_TAIL_BRUSH.get()))
            return;
        CompoundTag tag = stack.getTag();
        if (tag == null)
            return;
        boolean changed = tag.contains("Damage") || tag.contains("swemaddon_custom_uses");
        tag.remove("Damage");
        tag.remove("swemaddon_custom_uses");
        if (changed && tag.getAllKeys().isEmpty())
            stack.setTag(null);
    }

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;

        if (!tickEnabled())
            return;

        if (!HorseHelper.isSupportedHorse(entity))
            return;

        var data = entity.getPersistentData();

        boolean irlMode = TimeHelper.isIrlMode();
        int intervalDays = 1;
        int intervalTicks = SWEMAddonConfig.GROOMING_INTERVAL_TICKS.get();

        if (irlMode) {
            long lastBrush = data.getLong(TAG_BRUSH_TIMER);
            long lastHoof = data.getLong(TAG_HOOF_TIMER);
            long now = System.currentTimeMillis();

            if (lastBrush <= 0) data.putLong(TAG_BRUSH_TIMER, now);
            if (lastHoof <= 0) data.putLong(TAG_HOOF_TIMER, now);

            long brushElapsed = now - data.getLong(TAG_BRUSH_TIMER);
            long hoofElapsed = now - data.getLong(TAG_HOOF_TIMER);
            long irlInterval = TimeHelper.daysToUnit(intervalDays);

            if (brushElapsed >= irlInterval && !data.getBoolean(TAG_NEEDS_BRUSH))
                data.putBoolean(TAG_NEEDS_BRUSH, true);
            if (hoofElapsed >= irlInterval && !data.getBoolean(TAG_NEEDS_HOOFPICK))
                data.putBoolean(TAG_NEEDS_HOOFPICK, true);
        } else {
            long brushTimer = data.getLong(TAG_BRUSH_TIMER);
            long hoofTimer = data.getLong(TAG_HOOF_TIMER);
            brushTimer++;
            hoofTimer++;
            data.putLong(TAG_BRUSH_TIMER, brushTimer);
            data.putLong(TAG_HOOF_TIMER, hoofTimer);

            if (brushTimer >= intervalTicks && !data.getBoolean(TAG_NEEDS_BRUSH))
                data.putBoolean(TAG_NEEDS_BRUSH, true);
            if (hoofTimer >= intervalTicks && !data.getBoolean(TAG_NEEDS_HOOFPICK))
                data.putBoolean(TAG_NEEDS_HOOFPICK, true);
        }

        boolean hasEternalWellness = data.getBoolean("swem_addon_eternal_wellness");
        if (!hasEternalWellness
                && (data.getBoolean(TAG_NEEDS_BRUSH) || data.getBoolean(TAG_NEEDS_HOOFPICK))
                && entity.tickCount % 20 == 0
                && entity.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.FALLING_SPORE_BLOSSOM,
                    entity.getX(), entity.getY() + 1.0, entity.getZ(),
                    5, 0.5, 0.5, 0.5, 0.01);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() == null || event.isCanceled())
            return;
        if (event.getEntity().level().isClientSide())
            return;

        Entity target = event.getTarget();
        if (!HorseHelper.isSupportedHorse(target))
            return;

        Player player = event.getEntity();
        InteractionHand hand = InteractionHand.MAIN_HAND;
        ItemStack held = player.getMainHandItem();
        if (!isGroomingItem(held)) {
            held = player.getOffhandItem();
            hand = InteractionHand.OFF_HAND;
        }
        if (!isGroomingItem(held))
            return;

        normalizeStackableTool(held);
        event.setCanceled(true);

        boolean isHoofPick = isHoofPick(held);
        boolean isBrush = isSwemBrush(held);
        boolean isManeTail = held.is(SwemAddonItems.MANE_TAIL_BRUSH.get());
        boolean isHoofOil = held.is(SwemAddonItems.HOOF_OIL.get());
        boolean ticks = tickEnabled();

        var data = target.getPersistentData();
        boolean needsBrush = data.getBoolean(TAG_NEEDS_BRUSH);
        boolean needsHoof = data.getBoolean(TAG_NEEDS_HOOFPICK);

        if (ticks && isBrush && !needsBrush) {
            player.displayClientMessage(Component.literal("§eThis horse's coat is already clean!"), true);
            return;
        }
        if (ticks && isHoofPick && !needsHoof) {
            player.displayClientMessage(Component.literal("§eThis horse's hooves are already clean!"), true);
            return;
        }

        int awarded = 0;
        String actionMessage;

        if (isBrush) {
            data.putLong(TAG_BRUSH_TIMER, TimeHelper.isIrlMode() ? System.currentTimeMillis() : 0);
            data.putBoolean(TAG_NEEDS_BRUSH, false);
            awarded = GroomingPoints.add(target, 2);
            actionMessage = "§aHorse's coat brushed!";
            if (ticks && !player.isCreative()) {
                int maxUses = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.BRUSH_MAX_USES.get() : 7;
                consumeToolUse(player, held, hand, maxUses);
            }
        } else if (isHoofPick) {
            data.putLong(TAG_HOOF_TIMER, TimeHelper.isIrlMode() ? System.currentTimeMillis() : 0);
            data.putBoolean(TAG_NEEDS_HOOFPICK, false);
            awarded = GroomingPoints.add(target, 2);
            actionMessage = "§aHorse's hooves picked!";
            if (ticks && !player.isCreative()) {
                int maxUses = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.HOOF_PICK_MAX_USES.get() : 7;
                consumeToolUse(player, held, hand, maxUses);
            }
        } else if (isManeTail) {
            awarded = GroomingPoints.add(target, 1);
            actionMessage = "§aMane and tail brushed!";
            if (ticks && !player.isCreative()) {
                int maxUses = SWEMAddonConfig.SPEC.isLoaded()
                        ? SWEMAddonConfig.MANE_TAIL_BRUSH_MAX_USES.get()
                        : 100;
                consumeToolUse(player, held, hand, maxUses);
            }
        } else if (isHoofOil) {
            awarded = GroomingPoints.add(target, 1);
            actionMessage = "§aHooves oiled!";
            if (ticks && !player.isCreative())
                held.shrink(1);
        } else {
            return;
        }

        Level level = target.level();
        level.playSound(null, target.blockPosition(),
                SoundEvents.HORSE_ARMOR, SoundSource.NEUTRAL, 1.0F, 1.0F);

        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(isHoofOil ? ParticleTypes.WAX_ON : ParticleTypes.HEART,
                    target.getX(), target.getY() + 1.2, target.getZ(),
                    5, 0.5, 0.3, 0.5, 0.01);
        }

        if (GroomingPoints.isEnabled()) {
            player.displayClientMessage(Component.literal(actionMessage
                    + " §7(" + GroomingPoints.getPoints(target) + "/"
                    + GroomingPoints.MAX_PER_DAY + " points)"), true);
        } else {
            player.displayClientMessage(Component.literal(actionMessage), true);
        }
    }

    private static boolean isGroomingItem(ItemStack stack) {
        return isSwemBrush(stack) || isHoofPick(stack)
                || stack.is(SwemAddonItems.MANE_TAIL_BRUSH.get())
                || stack.is(SwemAddonItems.HOOF_OIL.get());
    }

    private static boolean isSwemBrush(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && "swem".equals(key.getNamespace()) && key.getPath().contains("brush");
    }

    private static boolean isHoofPick(ItemStack stack) {
        if (stack.isEmpty())
            return false;
        if (stack.is(SwemAddonItems.HOOF_PICK.get()))
            return true;
        ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
        return key != null && "swem".equals(key.getNamespace())
                && key.getPath().contains("hoof") && key.getPath().contains("pick");
    }

    public static void consumeToolUse(Player player, ItemStack stack, InteractionHand hand, int maxUses) {
        var tag = stack.getOrCreateTag();
        int uses = tag.getInt("swemaddon_custom_uses") + 1;
        if (uses >= maxUses) {
            boolean hadExtraItems = stack.getCount() > 1;
            stack.shrink(1);
            if (hadExtraItems)
                stack.getOrCreateTag().remove("swemaddon_custom_uses");
            player.broadcastBreakEvent(hand);
        } else {
            tag.putInt("swemaddon_custom_uses", uses);
            if (stack.getMaxDamage() > 0)
                stack.setDamageValue((int) ((uses / (float) maxUses) * stack.getMaxDamage()));
        }
    }
}
