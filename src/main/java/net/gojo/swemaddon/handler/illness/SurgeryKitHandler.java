package net.gojo.swemaddon.handler.illness;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.illness.IllnessHelper;
import net.gojo.swemaddon.illness.IllnessInstance;
import net.gojo.swemaddon.illness.IllnessType;
import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.network.StartSurgeryMinigameMessage;
import net.gojo.swemaddon.procedures.SyncProcedure;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.VetPermissionHelper;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;

@Mod.EventBusSubscriber
public class SurgeryKitHandler {

    private static final IllnessType[] TARGETS = new IllnessType[] {
            IllnessType.FRACTURED_BONE,
            IllnessType.BROKEN_BONE,
            IllnessType.CATARACTS,
            IllnessType.KISSING_SPINE
    };

    private static final Map<UUID, SurgerySession> SESSIONS = new ConcurrentHashMap<>();

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() != null)
            SESSIONS.remove(event.getEntity().getUUID());
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide())
            return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty() || !held.is(SwemAddonItems.SURGERY_KIT.get()))
            return;

        Entity target = event.getTarget();
        if (target == null || !HorseHelper.isSupportedHorse(target))
            return;

        event.setCanceled(true);

        if (!VetPermissionHelper.canUseVetItems(player)) {
            player.displayClientMessage(Component.literal(
                    "§cYou need a vet key (or OP permission) to use veterinary items on this server."), true);
            return;
        }

        IllnessInstance chosen = null;
        IllnessInstance undiagnosed = null;
        for (IllnessInstance illness : IllnessHelper.getIllnesses(target)) {
            if (!isTarget(illness.getType()))
                continue;
            if (illness.isDiagnosed()) {
                chosen = illness;
                break;
            }
            if (undiagnosed == null)
                undiagnosed = illness;
        }

        if (chosen == null) {
            if (undiagnosed != null) {
                player.displayClientMessage(Component.literal(
                        "§cThis condition must be diagnosed before surgery. Use an X-Ray to confirm it."), true);
            } else {
                player.displayClientMessage(Component.literal(
                        "§eThis horse doesn't have anything that needs surgery."), true);
            }
            return;
        }

        long sessionId = ThreadLocalRandom.current().nextLong();
        SESSIONS.put(player.getUUID(), new SurgerySession(target.getId(), sessionId, chosen.getType()));
        int typeIndex = indexOf(chosen.getType());
        SwemAddonMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) player),
                new StartSurgeryMinigameMessage(sessionId, typeIndex));
        player.displayClientMessage(Component.literal("§6=== Surgery ==="), false);
        player.displayClientMessage(Component.literal(
                "§7Complete all 4 steps. Click when the marker is in the red zone."), false);
    }

    public static void onResultReceived(ServerPlayer player, long sessionId, boolean won) {
        SurgerySession session = SESSIONS.get(player.getUUID());
        if (session == null || session.sessionId != sessionId)
            return;

        if (!won) {
            SESSIONS.remove(player.getUUID());
            player.displayClientMessage(Component.literal(
                    "§cSurgery failed. Right-click the horse to try again."), true);
            return;
        }

        ServerLevel level = player.serverLevel();
        Entity horse = level.getEntity(session.horseId);
        if (horse == null || !HorseHelper.isSupportedHorse(horse) || !horse.isAlive()) {
            SESSIONS.remove(player.getUUID());
            player.displayClientMessage(Component.literal("§cThe horse is gone. Surgery cancelled."), true);
            return;
        }

        if (!IllnessHelper.hasIllness(horse, session.target)) {
            SESSIONS.remove(player.getUUID());
            player.displayClientMessage(Component.literal(
                    "§eThere's nothing left to operate on. Great timing!"), true);
            return;
        }

        SESSIONS.remove(player.getUUID());

        boolean needsRecovery = false;
        switch (session.target) {
            case FRACTURED_BONE:
            case BROKEN_BONE:
                IllnessHelper.removeIllness(horse, IllnessType.FRACTURED_BONE);
                IllnessHelper.removeIllness(horse, IllnessType.BROKEN_BONE);
                needsRecovery = true;
                player.displayClientMessage(Component.literal(
                        "§aSurgery successful! The bone has been repaired."), false);
                break;
            case CATARACTS:
                IllnessHelper.removeIllness(horse, IllnessType.CATARACTS);
                player.displayClientMessage(Component.literal(
                        "§aSurgery successful! The cataracts have been removed."), false);
                break;
            case KISSING_SPINE:
                IllnessHelper.removeIllness(horse, IllnessType.KISSING_SPINE);
                needsRecovery = true;
                player.displayClientMessage(Component.literal(
                        "§aSurgery successful! Kissing Spine has been treated."), false);
                break;
            default:
                break;
        }

        if (needsRecovery && !IllnessHelper.hasIllness(horse, IllnessType.RECOVERING_FROM_SURGERY)) {
            IllnessHelper.addIllness(horse, IllnessType.RECOVERING_FROM_SURGERY);
            player.displayClientMessage(Component.literal(
                    "§eThe horse is now recovering. Give Pain-Relief Pills + an Ice Pack daily for 3 days."), false);
        }

        SyncProcedure.execute(horse);
        playSurgeryEffects(horse, level);
    }

    private static boolean isTarget(IllnessType type) {
        for (IllnessType target : TARGETS) {
            if (target == type)
                return true;
        }
        return false;
    }

    private static int indexOf(IllnessType type) {
        for (int i = 0; i < TARGETS.length; i++) {
            if (TARGETS[i] == type)
                return i;
        }
        return 0;
    }

    private static void playSurgeryEffects(Entity horse, Level level) {
        level.playSound(null, horse.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.NEUTRAL, 0.5F, 1.5F);
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    horse.getX(), horse.getY() + 1.5, horse.getZ(), 12, 0.5, 0.3, 0.5, 0.01);
        }
    }

    private static class SurgerySession {
        final int horseId;
        final long sessionId;
        final IllnessType target;

        SurgerySession(int horseId, long sessionId, IllnessType target) {
            this.horseId = horseId;
            this.sessionId = sessionId;
            this.target = target;
        }
    }
}
