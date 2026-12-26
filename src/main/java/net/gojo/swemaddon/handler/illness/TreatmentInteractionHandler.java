package net.gojo.swemaddon.handler.illness;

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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;

import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.illness.*;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.VetPermissionHelper;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Mod.EventBusSubscriber
public class TreatmentInteractionHandler {

    private static final Map<UUID, Long> lastInteractTimes = new HashMap<>();

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide() || event.isCanceled())
            return;

        Player eventPlayer = event.getEntity();
        long now = event.getLevel().getGameTime();

        lastInteractTimes.entrySet().removeIf(e -> now - e.getValue() > 60);

        Long lastTime = lastInteractTimes.get(eventPlayer.getUUID());
        if (lastTime != null && now - lastTime < 10)
            return;

        Entity target = event.getTarget();
        if (target == null)
            return;

        if (!HorseHelper.isSupportedHorse(target))
            return;

        if (!SWEMAddonConfig.SPEC.isLoaded())
            return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty())
            return;

        ResourceLocation itemKey = ForgeRegistries.ITEMS.getKey(held.getItem());
        if (itemKey == null || !"swem_addon".equals(itemKey.getNamespace()))
            return;
        String itemId = itemKey.getPath();

        if (VetPermissionHelper.isVetItem(itemId) && !VetPermissionHelper.canUseVetItems(player)) {
            event.setCanceled(true);
            player.displayClientMessage(Component.literal(
                    "§cYou need a vet key (or OP permission) to use veterinary items on this server."), true);
            return;
        }

        if ("shampoo".equals(itemId) || "medicated_shampoo".equals(itemId))
            return;

        if (!SWEMAddonConfig.ENABLE_ILLNESS.get()) {
            List<String> vetItems = List.of(
                "vaccine", "dewormer", "ivermectin", "anti_inflammatory_pills",
                "pain_relief_pills", "antibiotics_pills", "epsom_salt_bag",
                "gastrogard", "medicated_shampoo", "syringe", "terramycin_spray",
                "thrush_buster", "vet_wraps"
            );
            if (vetItems.contains(itemId)) {
                if (!player.isCreative()) {
                    damageOrConsumeItem(player, held, event.getHand());
                }
                playTreatmentEffects(target);
                player.displayClientMessage(Component.literal("§aItem used (Illnesses are disabled)."), true);
                event.setCanceled(true);
                lastInteractTimes.put(eventPlayer.getUUID(), now);
            }
            return;
        }

        if ("vaccine".equals(itemId)
                || ("syringe".equals(itemId) && held.getOrCreateTag().contains("swemaddon_vaccine_for"))) {
            handleVaccine(player, target, held, event);
            return;
        }

        if ("dewormer".equals(itemId)) {
            IllnessHelper.deworm(target);
            if (!player.isCreative())
                held.shrink(1);
            player.displayClientMessage(Component.literal("§aHorse has been dewormed! Protection lasts "
                    + SWEMAddonConfig.VACCINE_PROTECTION_DAYS.get() + " days."), true);
            playTreatmentEffects(target);
            lastInteractTimes.put(eventPlayer.getUUID(), now);
            event.setCanceled(true);
            return;
        }

        if ("ice_pack".equals(itemId)
                && !IllnessHelper.hasIllness(target, IllnessType.RECOVERING_FROM_SURGERY)) {
            target.getPersistentData().putLong("swemaddon_lastIcePack", System.currentTimeMillis());
            if (!player.isCreative())
                held.shrink(1);
            player.displayClientMessage(
                    Component.literal("§aIce pack applied. Protects joints for 7 days."), true);
            playTreatmentEffects(target);
            lastInteractTimes.put(eventPlayer.getUUID(), now);
            event.setCanceled(true);
            return;
        }

        if ("ivermectin".equals(itemId)) {
            List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(target);
            boolean hasWormsOrMange = false;
            for (IllnessInstance illness : illnesses) {
                if (illness.getType() == IllnessType.WORMS || illness.getType() == IllnessType.MANGE) {
                    hasWormsOrMange = true;
                    break;
                }
            }

            if (!hasWormsOrMange) {
                IllnessHelper.deworm(target);
                if (!player.isCreative())
                    held.shrink(1);
                player.displayClientMessage(Component.literal("§aHorse has been dewormed! Protection lasts "
                        + SWEMAddonConfig.VACCINE_PROTECTION_DAYS.get() + " days."), true);
                playTreatmentEffects(target);
                lastInteractTimes.put(eventPlayer.getUUID(), now);
                event.setCanceled(true);
                return;
            }
        }

        if ("anti_inflammatory_pills".equals(itemId)) {
            if (handleDailySymptomHiding(player, target, held, event, IllnessType.WEST_NILE, IllnessType.EHV, IllnessType.LAMINITIS, IllnessType.EPM)) {
                lastInteractTimes.put(eventPlayer.getUUID(), now);
                return;
            }
        }

        if ("pain_relief_pills".equals(itemId)
                && !IllnessHelper.hasIllness(target, IllnessType.RECOVERING_FROM_SURGERY)) {
            if (handleDailySymptomHiding(player, target, held, event, IllnessType.NAVICULAR)) {
                lastInteractTimes.put(eventPlayer.getUUID(), now);
                return;
            }
        }

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(target);
        long currentGameTick = event.getLevel().getGameTime();

        for (IllnessInstance illness : illnesses) {
            TreatmentType treatment = illness.getType().getTreatmentType();
            if (treatment.isVetOnly())
                continue;
            if (treatment == TreatmentType.SELF_HEALING)
                continue;
            if (treatment == TreatmentType.NONE)
                continue;
            if (treatment.getDefaultDays() < 0)
                continue;

            String primaryItem = treatment.getPrimaryItemId();
            boolean isCombo = treatment.isComboTreatment();
            String secondaryItem = isCombo ? treatment.getSecondaryItemId() : null;

            boolean matchesPrimary = primaryItem != null && primaryItem.equals(itemId);
            boolean matchesSecondary = secondaryItem != null && secondaryItem.equals(itemId);

            if (!matchesPrimary && !matchesSecondary)
                continue;

            ItemStack offhand = player.getOffhandItem();
            ResourceLocation offhandKey = ForgeRegistries.ITEMS.getKey(offhand.getItem());
            String offhandId = offhandKey != null && "swem_addon".equals(offhandKey.getNamespace())
                    ? offhandKey.getPath()
                    : "";

            boolean hasRequiredOtherItem = false;
            String missingItemName = "";
            boolean consumeFromOffhand = false;

            if (isCombo) {
                String requiredOtherId = matchesPrimary ? secondaryItem : primaryItem;
                missingItemName = requiredOtherId;

                if (requiredOtherId.equals(offhandId)) {
                    hasRequiredOtherItem = true;
                    consumeFromOffhand = true;
                } else {

                    hasRequiredOtherItem = findAndConsumeFromInventory(player, requiredOtherId, false);
                }

                if (!hasRequiredOtherItem) {
                    player.displayClientMessage(
                            Component.literal("§eYou also need " + requiredOtherId.replace("_", " ")
                                    + " to treat " + illness.getType().getDisplayName() + "."),
                            true);
                    event.setCanceled(true);
                    lastInteractTimes.put(eventPlayer.getUUID(), now);
                    return;

                }
            }

            if (illness.alreadyTreatedToday(currentGameTick)) {
                player.displayClientMessage(
                        Component.literal("§eThis horse has already been treated for "
                                + illness.getType().getDisplayName() + " today. Treat again tomorrow."),
                        true);
                event.setCanceled(true);
                lastInteractTimes.put(eventPlayer.getUUID(), now);
                return;
            }

            if (isCombo && !player.isCreative()) {
                String requiredOtherId = matchesPrimary ? secondaryItem : primaryItem;
                if (consumeFromOffhand) {
                    damageOrConsumeItem(player, offhand, event.getHand());
                } else {
                    findAndConsumeFromInventory(player, requiredOtherId, true);
                }
            }

            boolean complete = illness.applyTreatmentDay(currentGameTick);

            if (!player.isCreative()) {
                damageOrConsumeItem(player, held, event.getHand());
            }

            event.setCanceled(true);
            lastInteractTimes.put(eventPlayer.getUUID(), now);

            if (complete) {
                IllnessHelper.removeIllness(target, illness.getType());
                player.displayClientMessage(
                        Component.literal("§a" + illness.getType().getDisplayName()
                                + " has been fully treated! Horse is cured."),
                        true);
            } else {

                IllnessHelper.setIllnesses(target, illnesses);
                player.displayClientMessage(
                        Component.literal("§6Day " + illness.getTreatmentDaysCompleted()
                                + "/" + treatment.getDefaultDays() + " of treatment for "
                                + illness.getType().getDisplayName() + "."),
                        true);
            }

            playTreatmentEffects(target);
            net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
            return;
        }
    }

    private static void handleVaccine(Player player, Entity target, ItemStack held,
            PlayerInteractEvent.EntityInteract event) {

        String name = "";
        if (held.hasTag() && held.getOrCreateTag().contains("swemaddon_vaccine_for")) {
            name = held.getOrCreateTag().getString("swemaddon_vaccine_for");
        } else if (held.hasCustomHoverName()) {
            name = held.getHoverName().getString();
        }

        IllnessType vaccineFor = null;
        String normalized = name.toLowerCase(java.util.Locale.ROOT).replace('_', ' ').trim();
        String compact = normalized.replace(" ", "");

        for (IllnessType type : IllnessType.values()) {
            if (type.getPreventionType() == PreventionType.VACCINE) {
                String display = type.getDisplayName().toLowerCase(java.util.Locale.ROOT);
                String enumName = type.name().toLowerCase(java.util.Locale.ROOT).replace("_", "");
                if (normalized.contains(display) || compact.equals(enumName)) {
                    vaccineFor = type;
                    break;
                }
            }
        }

        if (vaccineFor == null) {
            event.setCanceled(true);
            player.displayClientMessage(
                    Component.literal("§cThis vaccine doesn't seem to be labeled for any disease."), true);
            return;
        }

        if (IllnessHelper.isVaccinatedAgainst(target, vaccineFor)) {
            event.setCanceled(true);
            player.displayClientMessage(
                    Component.literal("§eThis horse is already vaccinated against "
                            + vaccineFor.getDisplayName() + "."),
                    true);
            return;
        }

        IllnessHelper.vaccinate(target, vaccineFor);
        if (!player.isCreative())
            held.shrink(1);
        event.setCanceled(true);
        player.displayClientMessage(
                Component.literal("§aHorse vaccinated against " + vaccineFor.getDisplayName()
                        + "! Protection lasts " + SWEMAddonConfig.VACCINE_PROTECTION_DAYS.get() + " days."),
                true);
        playTreatmentEffects(target);
    }

    private static boolean handleDailySymptomHiding(Player player, Entity target, ItemStack held,
            PlayerInteractEvent.EntityInteract event,
            IllnessType... types) {
        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(target);
        for (IllnessInstance illness : illnesses) {
            for (IllnessType type : types) {
                if (illness.getType() == type) {
                    long currentTick = target.level().getGameTime();
                    if (illness.alreadyTreatedToday(currentTick)) {
                        event.setCanceled(true);
                        player.displayClientMessage(
                                Component.literal("§eThis horse has already received "
                                        + type.getDisplayName() + " medication today."),
                                true);
                        return true;
                    }

                    illness.applyTreatmentDay(currentTick);
                    illness.hideSymptoms(1);
                    IllnessHelper.setIllnesses(target, illnesses);
                    if (!player.isCreative())
                        damageOrConsumeItem(player, held, event.getHand());
                    event.setCanceled(true);
                    player.displayClientMessage(
                            Component.literal("§6Administered medication for "
                                    + type.getDisplayName() + ". Symptoms hidden for 1 day."),
                            true);
                    playTreatmentEffects(target);
                    net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
                    return true;
                }
            }
        }
        return false;
    }

    public static void completeMedicatedBath(Entity target, Player player) {
        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(target);
        long currentGameTick = target.level().getGameTime();

        for (IllnessInstance illness : illnesses) {
            TreatmentType treatment = illness.getType().getTreatmentType();
            if (treatment != TreatmentType.MEDICATED_SHAMPOO_AND_BRUSH)
                continue;

            if (illness.alreadyTreatedToday(currentGameTick)) {
                player.displayClientMessage(Component.literal(
                        "§eThis horse has already been treated for "
                                + illness.getType().getDisplayName() + " today."), true);
                return;
            }

            boolean complete = illness.applyTreatmentDay(currentGameTick);
            if (complete) {
                IllnessHelper.removeIllness(target, illness.getType());
                player.displayClientMessage(Component.literal(
                        "§a" + illness.getType().getDisplayName()
                                + " has been fully treated! Horse is cured."), true);
            } else {
                IllnessHelper.setIllnesses(target, illnesses);
                player.displayClientMessage(Component.literal(
                        "§6Day " + illness.getTreatmentDaysCompleted() + "/"
                                + treatment.getDefaultDays() + " of treatment for "
                                + illness.getType().getDisplayName() + "."), true);
            }

            playTreatmentEffects(target);
            net.gojo.swemaddon.procedures.SyncProcedure.executeLight(target);
            return;
        }
    }

    private static final String USES_KEY = "swemaddon_custom_uses";

    private static void damageOrConsumeItem(Player player, ItemStack stack, net.minecraft.world.InteractionHand hand) {
        if (player.isCreative())
            return;

        int maxUses = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.VET_ITEM_USES.get() : 7;
        net.minecraft.nbt.CompoundTag tag = stack.getOrCreateTag();
        int uses = tag.getInt(USES_KEY) + 1;
        if (uses >= maxUses) {
            boolean hadExtraItems = stack.getCount() > 1;
            stack.shrink(1);
            if (hadExtraItems) {

                stack.getOrCreateTag().remove(USES_KEY);
            }
            player.broadcastBreakEvent(hand);
        } else {
            tag.putInt(USES_KEY, uses);

            if (stack.getMaxDamage() > 0) {
                stack.setDamageValue((int) ((uses / (float) maxUses) * stack.getMaxDamage()));
            }
        }
    }

    private static boolean findAndConsumeFromInventory(Player player, String itemId, boolean consume) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.isEmpty())
                continue;
            ResourceLocation key = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (key != null && "swem_addon".equals(key.getNamespace()) && itemId.equals(key.getPath())) {
                if (consume && !player.isCreative()) {
                    net.minecraft.nbt.CompoundTag tag = stack.getOrCreateTag();
                    int maxUses = SWEMAddonConfig.SPEC.isLoaded() ? SWEMAddonConfig.VET_ITEM_USES.get() : 7;
                    int uses = tag.getInt("swemaddon_custom_uses") + 1;
                    if (uses >= maxUses) {
                        boolean hadExtraItems = stack.getCount() > 1;
                        stack.shrink(1);
                        if (hadExtraItems)
                            stack.getOrCreateTag().remove("swemaddon_custom_uses");
                    } else {
                        tag.putInt("swemaddon_custom_uses", uses);
                        if (stack.getMaxDamage() > 0) {
                            stack.setDamageValue((int) ((uses / (float) maxUses) * stack.getMaxDamage()));
                        }
                    }
                }
                return true;
            }
        }
        return false;
    }

    private static void playTreatmentEffects(Entity target) {
        target.level().playSound(null, target.blockPosition(),
                SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.5F, 1.5F);

        if (target.level() instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(
                    ParticleTypes.HAPPY_VILLAGER,
                    target.getX(), target.getY() + 1.5, target.getZ(),
                    8, 0.5, 0.3, 0.5, 0.01);
        }
    }
}
