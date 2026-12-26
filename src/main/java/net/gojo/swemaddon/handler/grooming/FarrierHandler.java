package net.gojo.swemaddon.handler.grooming;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.entity.living.LivingEvent;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.network.chat.Component;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.illness.ShoeType;
import net.gojo.swemaddon.illness.IllnessType;
import net.gojo.swemaddon.illness.IllnessHelper;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.TimeHelper;
import net.gojo.swemaddon.util.VetPermissionHelper;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.resources.ResourceLocation;

@Mod.EventBusSubscriber
public class FarrierHandler {

    public static final String TAG_TOE_LENGTH = "swemaddon_toeLength";
    public static final String TAG_LAST_TRIM_STAMP = "swemaddon_lastTrimStamp";
    public static final String TAG_SHOE_TYPE = "swemaddon_shoeType";
    public static final String TAG_HAS_SHOES = "swemaddon_hasShoes";
    public static final String TAG_TRIM_STEP = "swemaddon_trimStep";
    public static final String TAG_SHOE_STAMP = "swemaddon_shoeStamp";

    public static final String TAG_JUST_REMOVED_SHOES = "swemaddon_justRemovedShoes";

    private static final int CHECK_INTERVAL = 200;

    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        Entity entity = event.getEntity();
        if (entity == null || entity.level().isClientSide())
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded() || !SWEMAddonConfig.ENABLE_FARRIER.get())
            return;

        if (!HorseHelper.isSupportedHorse(entity))
            return;

        var data = entity.getPersistentData();

        boolean irlMode = TimeHelper.isIrlMode();
        if (irlMode) {
            long lastTrim = data.getLong(TAG_LAST_TRIM_STAMP);
            if (lastTrim <= 0) {

                data.putLong(TAG_LAST_TRIM_STAMP, System.currentTimeMillis());
                data.putLong(TAG_TOE_LENGTH, 0);
            }
        } else {

            long toe = data.getLong(TAG_TOE_LENGTH);
            data.putLong(TAG_TOE_LENGTH, toe + 1);
        }

        int toeDays = getToeLengthDays(entity);

        if (toeDays >= SWEMAddonConfig.TOE_LENGTH_NEGLECT_DAYS.get()
                && toeDays < SWEMAddonConfig.TOE_LENGTH_INFECT_DAYS.get()
                && entity.tickCount % 20 == 0) {
            if (entity.level() instanceof ServerLevel serverLevel) {
                serverLevel.sendParticles(
                        ParticleTypes.FALLING_SPORE_BLOSSOM,
                        entity.getX(), entity.getY() + 0.5, entity.getZ(),
                        2, 0.3, 0.3, 0.3, 0.01);
            }
        }

        if (toeDays >= SWEMAddonConfig.TOE_LENGTH_INFECT_DAYS.get()
                && !data.getBoolean("swem_addon_eternal_wellness")) {
            if ((entity.tickCount + entity.getId()) % CHECK_INTERVAL == 0) {
                if (!IllnessHelper.hasIllness(entity, IllnessType.HOOF_BRUISE)) {
                    if (IllnessHelper.addIllness(entity, IllnessType.HOOF_BRUISE)) {
                        net.gojo.swemaddon.procedures.SyncProcedure.executeLight(entity);
                    }
                }
            }
        }
    }

    public static int getToeLengthDays(Entity entity) {

        if (SWEMAddonConfig.SPEC.isLoaded() && !SWEMAddonConfig.ENABLE_FARRIER.get())
            return 0;
        var data = entity.getPersistentData();
        if (TimeHelper.isIrlMode()) {
            long lastTrim = data.getLong(TAG_LAST_TRIM_STAMP);
            if (lastTrim <= 0)
                return 0;
            long elapsed = System.currentTimeMillis() - lastTrim;
            return (int) (elapsed / TimeHelper.daysToUnit(1));
        }
        long ticks = data.getLong(TAG_TOE_LENGTH);
        return (int) (ticks / 24000L);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getTarget() == null || event.isCanceled())
            return;
        if (event.getEntity().level().isClientSide())
            return;
        if (!SWEMAddonConfig.SPEC.isLoaded() || !SWEMAddonConfig.ENABLE_FARRIER.get())
            return;

        Entity target = event.getTarget();
        if (!HorseHelper.isSupportedHorse(target))
            return;

        Player player = event.getEntity();

        ItemStack mainStack = player.getMainHandItem();
        ItemStack offStack = player.getOffhandItem();

        ItemStack held = mainStack;
        FarrierTool tool = FarrierTool.fromStack(mainStack);
        boolean isShoe = mainStack.is(SwemAddonItems.HORSE_SHOE.get());

        if (tool == null && !isShoe) {
            held = offStack;
            tool = FarrierTool.fromStack(offStack);
            isShoe = offStack.is(SwemAddonItems.HORSE_SHOE.get());
        }

        if ((tool != null || isShoe) && !VetPermissionHelper.canUseVetItems(player)) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal(
                    "§cYou need a vet key (or OP permission) to use farrier items on this server."), true);
            return;
        }

        if (isShoe) {
            String shoeId = held.getOrCreateTag().getString("swemaddon_shoe_type");
            ShoeType shoe = ShoeType.fromId(shoeId);
            if (shoe == ShoeType.NONE) {
                player.displayClientMessage(
                        Component.literal("§cThis shoe isn't typed. Right-click air to select a shoe type or use /swem hv shoe <type>."),
                        true);
                return;
            }
            event.setCanceled(true);
            applyShoe(player, target, shoe, held);
            return;
        }

        if (tool == null)
            return;

        event.setCanceled(true);

        var data = target.getPersistentData();
        int step = data.getInt(TAG_TRIM_STEP);

        int readyDays = SWEMAddonConfig.SPEC.isLoaded()
                ? SWEMAddonConfig.TOE_LENGTH_NEGLECT_DAYS.get()
                : 30;
        if (getToeLengthDays(target) < readyDays
                && tool != FarrierTool.PINCERS
                && tool != FarrierTool.HAMMER) {
            player.displayClientMessage(Component.literal(
                    "§eThese hooves are not ready to trim yet ("
                            + getToeLengthDays(target) + "/" + readyDays + " days)."), true);
            return;
        }

        switch (tool) {
            case PINCERS:
                handlePincers(player, target, data, held);
                break;
            case HOOF_KNIFE:

                if (data.getInt(TAG_TRIM_STEP) == 0 && !data.getBoolean(TAG_HAS_SHOES)) {
                    data.putInt(TAG_TRIM_STEP, 1);
                }
                handleOrderTool(player, target, data, held, 1, FarrierTool.HOOF_KNIFE,
                        "§cRemove the old shoes with the pincers before using the hoof knife!");
                break;
            case NIPPERS:
                handleOrderTool(player, target, data, held, 2, FarrierTool.NIPPERS,
                        "§cUse the hoof knife before the nippers!");
                break;
            case RASP:
                handleOrderTool(player, target, data, held, 3, FarrierTool.RASP,
                        "§cUse the nippers before the rasp!");
                break;
            case HAMMER:
                handleHammer(player, target, data, held);
                break;
            default:
                break;
        }

        Level level = target.level();
        level.playSound(null, target.blockPosition(), SoundEvents.HORSE_ARMOR, SoundSource.NEUTRAL, 1.0F, 1.0F);
        if (tool == FarrierTool.HAMMER) {
            level.playSound(null, target.blockPosition(), SoundEvents.ANVIL_LAND, SoundSource.NEUTRAL, 0.4F, 1.2F);
        }
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.HEART,
                    target.getX(), target.getY() + 1.5, target.getZ(),
                    3, 0.4, 0.3, 0.4, 0.01);
        }
    }

    private static void handlePincers(Player player, Entity target, net.minecraft.nbt.CompoundTag data,
            ItemStack held) {
        boolean hasShoes = data.getBoolean(TAG_HAS_SHOES);
        int step = data.getInt(TAG_TRIM_STEP);
        if (hasShoes) {
            if (step != 0) {
                player.displayClientMessage(Component.literal(
                        "§eFinish the current trim or reset it before pulling shoes."), true);
                return;
            }
            data.putBoolean(TAG_HAS_SHOES, false);
            data.putString(TAG_SHOE_TYPE, ShoeType.NONE.getId());
            data.putInt(TAG_TRIM_STEP, 1);
            data.putBoolean(TAG_JUST_REMOVED_SHOES, true);
            player.displayClientMessage(Component.literal(
                    "§aOld shoes removed. You can re-shoe now, or continue with the hoof knife."), true);
        } else {
            player.displayClientMessage(Component.literal(
                    "§eThis horse has no shoes to remove. Use the hoof knife to trim."), true);
        }
        net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
        damageTool(player, held);
    }

    private static void handleOrderTool(Player player, Entity target, net.minecraft.nbt.CompoundTag data,
            ItemStack held, int requiredStep, FarrierTool tool, String wrongMsg) {
        int step = data.getInt(TAG_TRIM_STEP);
        if (step != requiredStep) {

            player.displayClientMessage(Component.literal(wrongMsg), true);
            return;
        }
        data.putInt(TAG_TRIM_STEP, requiredStep + 1);
        if (tool == FarrierTool.RASP) {

            resetTrim(target, data);
            data.putInt(TAG_TRIM_STEP, 4);
            target.level().playSound(null, target.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.4F, 1.5F);
            player.displayClientMessage(Component.literal("§aHooves trimmed! Toe length reset. Next: place a horse shoe or done."), true);
        } else {
            player.displayClientMessage(Component.literal("§aGood. Next: " + nextToolName(step + 1)), true);
        }
        net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
        damageTool(player, held);
    }

    private static void handleHammer(Player player, Entity target, net.minecraft.nbt.CompoundTag data,
            ItemStack held) {
        int step = data.getInt(TAG_TRIM_STEP);

        if (step != 5) {
            player.displayClientMessage(Component.literal("§eThe hammer is only used to set shoes."), true);
            return;
        }
        String pending = data.getString("swemaddon_pendingShoe");
        if (pending.isEmpty() || ShoeType.NONE.getId().equals(pending)) {
            player.displayClientMessage(Component.literal("§eNo shoe pending to set. Use a horse shoe first."), true);
            return;
        }
        data.putString(TAG_SHOE_TYPE, pending);
        data.putBoolean(TAG_HAS_SHOES, true);
        data.putLong(TAG_SHOE_STAMP, TimeHelper.stamp());
        data.remove("swemaddon_pendingShoe");
        data.putBoolean(TAG_JUST_REMOVED_SHOES, false);
        data.putInt(TAG_TRIM_STEP, 0);
        player.displayClientMessage(Component.literal("§a" + ShoeType.fromId(pending).getDisplayName()
                + " applied and set!"), true);
        net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
        damageTool(player, held);
    }

    public static void applyShoe(Player player, Entity target, ShoeType shoe, ItemStack held) {
        var data = target.getPersistentData();
        boolean hasShoes = data.getBoolean(TAG_HAS_SHOES);
        if (hasShoes) {
            player.displayClientMessage(Component.literal("§cThis horse is already shod! Use pincers to remove old shoes first."), true);
            return;
        }
        int step = data.getInt(TAG_TRIM_STEP);
        int toeDays = getToeLengthDays(target);
        int readyDays = SWEMAddonConfig.SPEC.isLoaded()
                ? SWEMAddonConfig.TOE_LENGTH_NEGLECT_DAYS.get()
                : 30;
        boolean justRemoved = data.getBoolean(TAG_JUST_REMOVED_SHOES);

        if (!justRemoved && toeDays >= readyDays && step < 4) {
            player.displayClientMessage(Component.literal(
                    "§cTrim the hooves first (hoof knife → nippers → rasp), or pull the old shoes and re-shoe."),
                    true);
            return;
        }
        if (step == 5) {
            player.displayClientMessage(Component.literal("§cUse the hammer to finish setting the current shoe."), true);
            return;
        }
        data.putString("swemaddon_pendingShoe", shoe.getId());
        data.putInt(TAG_TRIM_STEP, 5);
        target.level().playSound(null, target.blockPosition(), SoundEvents.ANVIL_PLACE, SoundSource.NEUTRAL, 0.5F, 1.0F);
        player.displayClientMessage(Component.literal("§a" + shoe.getDisplayName()
                + " placed. Use the hammer to set them."), true);
        net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
        if (!player.isCreative())
            held.shrink(1);
    }

    private static String nextToolName(int step) {
        switch (step) {
            case 1:
                return "hoof knife";
            case 2:
                return "nippers";
            case 3:
                return "rasp";
            case 4:
                return "horse shoe + hammer";
            default:
                return "done";
        }
    }

    private static void resetTrim(Entity target, net.minecraft.nbt.CompoundTag data) {
        if (TimeHelper.isIrlMode()) {
            data.putLong(TAG_LAST_TRIM_STAMP, System.currentTimeMillis());
        }
        data.putLong(TAG_TOE_LENGTH, 0);
        data.putInt(TAG_TRIM_STEP, 0);
        data.putBoolean(TAG_JUST_REMOVED_SHOES, false);
        data.remove("swemaddon_pendingShoe");
    }

    private static void damageTool(Player player, ItemStack held) {
        if (!player.isCreative() && held.getMaxDamage() > 0) {
            held.hurtAndBreak(1, player, p -> p.broadcastBreakEvent(p.getUsedItemHand()));
        }
    }

    public enum FarrierTool {
        PINCERS(SwemAddonItems.PINCERS),
        HOOF_KNIFE(SwemAddonItems.HOOF_KNIFE),
        NIPPERS(SwemAddonItems.NIPPERS),
        RASP(SwemAddonItems.RASP),
        HAMMER(SwemAddonItems.HAMMER);

        private final net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item> item;

        FarrierTool(net.minecraftforge.registries.RegistryObject<net.minecraft.world.item.Item> item) {
            this.item = item;
        }

        public static FarrierTool fromStack(ItemStack stack) {
            if (stack.isEmpty())
                return null;
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
            for (FarrierTool tool : values()) {
                if (key != null && key.getNamespace().equals("swem_addon")
                        && key.getPath().equals(tool.item.getId().getPath()))
                    return tool;
            }
            return null;
        }
    }
}
