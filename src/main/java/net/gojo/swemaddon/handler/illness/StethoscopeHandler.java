package net.gojo.swemaddon.handler.illness;

import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.illness.IllnessHelper;
import net.gojo.swemaddon.illness.IllnessInstance;
import net.gojo.swemaddon.illness.IllnessType;
import net.gojo.swemaddon.illness.TreatmentType;
import net.gojo.swemaddon.init.SwemAddonItems;
import net.gojo.swemaddon.network.StartDiagnosticMinigameMessage;
import net.gojo.swemaddon.procedures.SyncProcedure;
import net.gojo.swemaddon.util.HorseHelper;
import net.gojo.swemaddon.util.VetPermissionHelper;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber
public class StethoscopeHandler {

    private static final Set<IllnessType> XRAY_ONLY = Set.of(
            IllnessType.FRACTURED_BONE,
            IllnessType.BROKEN_BONE,
            IllnessType.KISSING_SPINE,
            IllnessType.NAVICULAR,
            IllnessType.ARTHRITIS,
            IllnessType.WHITE_LINE_DISEASE,
            IllnessType.LAMINITIS);

    private static final ConcurrentHashMap<UUID, Session> ACTIVE_SESSIONS = new ConcurrentHashMap<>();

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        if (event.getLevel().isClientSide())
            return;

        Entity target = event.getTarget();
        if (target == null || !HorseHelper.isSupportedHorse(target))
            return;

        Player player = event.getEntity();
        ItemStack held = player.getMainHandItem();
        if (held.isEmpty())
            return;

        Instrument instrument;
        if (held.is(SwemAddonItems.STETHOSCOPE.get())) {
            instrument = Instrument.STETHOSCOPE;
        } else if (held.is(SwemAddonItems.XRAY_MACHINE.get())) {
            instrument = Instrument.XRAY;
        } else {
            return;
        }

        event.setCanceled(true);

        if (!VetPermissionHelper.canUseVetItems(player)) {
            player.displayClientMessage(Component.literal(
                    "§cYou need a vet key (or OP permission) to use veterinary items on this server."), true);
            return;
        }

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(target);
        if (illnesses.isEmpty()) {
            player.displayClientMessage(Component.literal("§aNo abnormalities detected."), false);
            if (instrument == Instrument.XRAY)
                giveXRayFilm(player, horseName(target), "No abnormalities detected");
            return;
        }

        List<IllnessInstance> undiagnosed = illnesses.stream()
                .filter(i -> !i.isDiagnosed())
                .sorted(Comparator.comparingLong(IllnessInstance::getStartTick)
                        .thenComparingLong(IllnessInstance::getStartTimestamp))
                .toList();

        if (undiagnosed.isEmpty()) {
            player.displayClientMessage(Component.literal("§aNo abnormalities detected."), false);
            if (instrument == Instrument.XRAY)
                giveXRayFilm(player, horseName(target), "No abnormalities detected");
            return;
        }

        IllnessInstance targetIllness = null;
        Iterator<IllnessInstance> iterator = undiagnosed.iterator();
        while (iterator.hasNext()) {
            IllnessInstance instance = iterator.next();
            boolean needsXRay = XRAY_ONLY.contains(instance.getType());
            if ((instrument == Instrument.XRAY) == needsXRay) {
                targetIllness = instance;
                break;
            }
        }

        if (targetIllness == null) {
            if (instrument == Instrument.XRAY) {
                player.displayClientMessage(Component.literal("§aNo abnormalities detected."), false);
                giveXRayFilm(player, horseName(target), "No abnormalities detected");
                return;
            }
            targetIllness = undiagnosed.get(0);
        }

        boolean diagnosable = instrument == Instrument.XRAY
                ? XRAY_ONLY.contains(targetIllness.getType())
                : !XRAY_ONLY.contains(targetIllness.getType());
        String name = horseName(target);
        long sessionId = UUID.randomUUID().getMostSignificantBits();
        Session session = new Session(target.getId(), sessionId, instrument,
                diagnosable ? targetIllness.getType() : null, name);
        ACTIVE_SESSIONS.put(player.getUUID(), session);
        SwemAddonMod.PACKET_HANDLER.send(PacketDistributor.PLAYER.with(() -> (ServerPlayer) player),
                new StartDiagnosticMinigameMessage(sessionId, instrument.id));
    }

    public static void onResultReceived(ServerPlayer player, long sessionId, boolean won) {
        Session session = ACTIVE_SESSIONS.get(player.getUUID());
        if (session == null || session.sessionId != sessionId)
            return;

        ACTIVE_SESSIONS.remove(player.getUUID());
        if (!won)
            return;

        ServerLevel level = player.serverLevel();
        Entity horse = level.getEntity(session.horseId);
        if (horse == null || !HorseHelper.isSupportedHorse(horse) || !horse.isAlive())
            return;

        if (session.target == null) {
            if (session.instrument == Instrument.STETHOSCOPE) {
                player.displayClientMessage(Component.literal("§eAdditional testing required"), false);
                player.displayClientMessage(Component.literal(
                        "§7-> §fDiagnosis inconclusive. An X-ray is recommended"), false);
            } else {
                giveXRayFilm(player, session.horseName, "No abnormalities detected");
            }
            return;
        }

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
        IllnessInstance instance = null;
        for (IllnessInstance candidate : illnesses) {
            if (candidate.getType() == session.target) {
                instance = candidate;
                break;
            }
        }
        if (instance == null)
            return;

        instance.setDiagnosed(true);
        IllnessHelper.setIllnesses(horse, illnesses);
        SyncProcedure.execute(horse);

        if (session.instrument == Instrument.XRAY)
            giveXRayFilm(player, session.horseName, session.target.getDisplayName());

        player.displayClientMessage(Component.literal("§eDiagnosis complete"), false);
        player.displayClientMessage(Component.literal(
                "§7-> §f" + session.horseName + ": §c" + session.target.getDisplayName()), false);
        player.displayClientMessage(Component.literal(
                "§7-> §fTreatment: §6" + treatmentDisplayName(session.target.getTreatmentType())), false);
    }

    private static void giveXRayFilm(Player player, String horseName, String result) {
        ItemStack film = new ItemStack(SwemAddonItems.XRAY.get());
        film.getOrCreateTag().putString("swemaddon_xray_horse", horseName);
        film.getOrCreateTag().putString("swemaddon_xray_result", result);
        if (!player.getInventory().add(film)) {
            ItemEntity drop = player.drop(film, false);
            if (drop != null)
                drop.setPickUpDelay(0);
        }
    }

    private static String horseName(Entity horse) {
        return horse.hasCustomName() ? horse.getCustomName().getString() : "Horse";
    }

    private static String treatmentDisplayName(TreatmentType treatment) {
        switch (treatment) {
            case SURGERY:
                return "Surgery";
            case INJECTION:
                return "Vet Injection";
            case SELF_HEALING:
                return "Self-healing (rest)";
            case NONE:
                return "No treatment";
            default:
                break;
        }

        String itemId = treatment.getPrimaryItemId();
        if (itemId == null)
            return treatment.name().replace('_', ' ');

        Item item = ForgeRegistries.ITEMS.getValue(new ResourceLocation(SwemAddonMod.MODID, itemId));
        if (item != null && item != Items.AIR) {
            String base = new ItemStack(item).getHoverName().getString();
            int days = treatment.getDefaultDays();
            return days > 0 ? base + " x" + days + " days" : base;
        }
        return treatment.name().replace('_', ' ');
    }

    public enum Instrument {
        STETHOSCOPE(0),
        XRAY(1);

        public final int id;

        Instrument(int id) {
            this.id = id;
        }

        public static Instrument byId(int id) {
            return id == 1 ? XRAY : STETHOSCOPE;
        }
    }

    private static class Session {
        final int horseId;
        final long sessionId;
        final Instrument instrument;
        final IllnessType target;
        final String horseName;

        Session(int horseId, long sessionId, Instrument instrument, IllnessType target, String horseName) {
            this.horseId = horseId;
            this.sessionId = sessionId;
            this.instrument = instrument;
            this.target = target;
            this.horseName = horseName;
        }
    }
}
