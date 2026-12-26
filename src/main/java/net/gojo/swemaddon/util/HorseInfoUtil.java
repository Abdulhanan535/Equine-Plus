package net.gojo.swemaddon.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.network.chat.Component;

import net.gojo.swemaddon.illness.IllnessHelper;
import net.gojo.swemaddon.illness.IllnessInstance;
import net.gojo.swemaddon.illness.ShoeType;
import net.gojo.swemaddon.illness.IllnessType;
import net.gojo.swemaddon.illness.TreatmentType;
import net.gojo.swemaddon.handler.grooming.FarrierHandler;
import net.gojo.swemaddon.handler.grooming.FlySprayHandler;

import java.util.List;

public class HorseInfoUtil {

    private HorseInfoUtil() {}

    public static String buildInfo(Entity horse) {
        var data = horse.getPersistentData();
        StringBuilder sb = new StringBuilder();

        sb.append("§6══ Horse Info ══\n");
        String name = horse.hasCustomName() ? horse.getCustomName().getString() : "Unnamed";
        sb.append("§7Name: §f").append(name).append("\n");
        int id = data.getInt("swem_addon_id");
        sb.append("§7ID: §f").append(id == 0 ? "—" : String.format("#%04d", id)).append("\n");

        sb.append("§7Tokens: §f");
        if (data.getBoolean("swem_addon_immortal"))
            sb.append("Immortality ");
        if (data.getBoolean("swem_addon_eternal_wellness"))
            sb.append("EternalWellness ");
        if (data.getBoolean("swem_addon_temp_immortal"))
            sb.append("TempImmortality ");
        if (!data.getBoolean("swem_addon_immortal") && !data.getBoolean("swem_addon_eternal_wellness")
                && !data.getBoolean("swem_addon_temp_immortal"))
            sb.append("None");
        sb.append("\n");

        String gender = HorseHelper.getGenderDisplay(horse);
        if (gender == null)
            gender = data.getString("Gender");
        sb.append("§7Gender: §9").append(gender.isEmpty() ? "—" : gender).append("\n");
        sb.append("§7Age: §f").append(data.getString("age").isEmpty() ? "—" : data.getString("age")).append("\n");
        sb.append("§7Personality: §f")
                .append(data.getString("personality").isEmpty() ? "—" : data.getString("personality")).append("\n");
        sb.append("§7Brand: §f").append(data.getString("swemaddon_brand").isEmpty() ? "None"
                : data.getString("swemaddon_brand")).append("\n");

        List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
        if (illnesses.isEmpty()) {
            sb.append("§7Diagnoses: §cHealthy\n");
            sb.append("§7Symptoms: §eNone\n");
        } else {
            StringBuilder diag = new StringBuilder();
            StringBuilder sym = new StringBuilder();
            for (IllnessInstance illness : illnesses) {
                if (diag.length() > 0)
                    diag.append(", ");
                diag.append(illness.isDiagnosed() ? illness.getType().getDisplayName() : "Undiagnosed");
                if (!illness.isSymptomsHidden()) {
                    for (net.gojo.swemaddon.illness.Symptom s : illness.getType().getSymptoms()) {
                        if (sym.length() > 0)
                            sym.append(", ");
                        sym.append(s.getDisplayName());
                    }
                }
            }
            sb.append("§7Diagnoses: §c").append(diag).append("\n");
            sb.append("§7Symptoms: §e").append(sym.length() == 0 ? "None" : sym).append("\n");
            sb.append("§7Treatment: §f").append(buildTreatmentProgress(illnesses)).append("\n");
        }

        int points = GroomingPoints.getPoints(horse);
        sb.append("§7Grooming: §f").append(points).append("/").append(GroomingPoints.MAX_PER_DAY);
        if (!GroomingPoints.isEnabled())
            sb.append(" §7(grooming disabled)");
        sb.append("\n");

        sb.append("§7Fly Spray: §f")
                .append(remainingTime(data.getLong(FlySprayHandler.TAG_FLY_SPRAY_TIMESTAMP),
                        FlySprayHandler.FLY_SPRAY_PROTECTION_MS))
                .append("\n");
        sb.append("§7Ice Pack: §f")
                .append(remainingTime(data.getLong("swemaddon_lastIcePack"),
                        7L * 24L * 60L * 60L * 1000L))
                .append("\n");

        appendProtection(sb, "Botulism", IllnessHelper.isVaccinatedAgainst(horse, IllnessType.BOTULISM));
        appendProtection(sb, "EHV", IllnessHelper.isVaccinatedAgainst(horse, IllnessType.EHV));
        appendProtection(sb, "Influenza", IllnessHelper.isVaccinatedAgainst(horse, IllnessType.INFLUENZA));
        appendProtection(sb, "Strangles", IllnessHelper.isVaccinatedAgainst(horse, IllnessType.STRANGLES));
        appendProtection(sb, "Tetanus", IllnessHelper.isVaccinatedAgainst(horse, IllnessType.TETANUS));
        appendProtection(sb, "West Nile", IllnessHelper.isVaccinatedAgainst(horse, IllnessType.WEST_NILE));
        appendProtection(sb, "Dewormer", IllnessHelper.isDewormed(horse));

        sb.append("§7Toe Length: §f").append(FarrierHandler.getToeLengthDays(horse)).append(" days\n");
        ShoeType shoe = ShoeType.fromId(data.getString(FarrierHandler.TAG_SHOE_TYPE));
        sb.append("§7Shoes: §f").append(shoe.getDisplayName()).append("\n");

        return sb.toString();
    }

    private static void appendProtection(StringBuilder sb, String label, boolean protected_) {
        sb.append("§7").append(label).append(": ")
                .append(protected_ ? "§aProtected" : "§cUnprotected").append("\n");
    }

    private static String remainingTime(long stamp, long durationMs) {
        if (stamp <= 0)
            return "None";
        long remaining = durationMs - (System.currentTimeMillis() - stamp);
        if (remaining <= 0)
            return "Expired";
        long hours = (remaining + 3_599_999L) / 3_600_000L;
        return hours + "h remaining";
    }

    private static String buildTreatmentProgress(List<IllnessInstance> illnesses) {
        StringBuilder out = new StringBuilder();
        for (IllnessInstance illness : illnesses) {
            TreatmentType treatment = illness.getType().getTreatmentType();
            int days = treatment.getDefaultDays();
            String text;

            if (days > 0) {
                text = illness.getType().getDisplayName() + " "
                        + illness.getTreatmentDaysCompleted() + "/" + days;
            } else if (treatment == TreatmentType.PAIN_RELIEF_AND_INJECTION) {
                boolean treatedThisWeek = illness.getLastTreatmentTimestamp() > 0
                        && (System.currentTimeMillis() - illness.getLastTreatmentTimestamp())
                                < 7L * 24L * 60L * 60L * 1000L;
                text = illness.getType().getDisplayName() + " "
                        + (treatedThisWeek ? "1/1" : "0/1") + " (weekly)";
            } else if (treatment == TreatmentType.INJECTION) {
                text = illness.getType().getDisplayName() + " (weekly injection)";
            } else if (treatment == TreatmentType.SURGERY) {
                text = illness.getType().getDisplayName() + " (surgery required)";
            } else if (treatment == TreatmentType.SELF_HEALING) {
                text = illness.getType().getDisplayName() + " (self-healing)";
            } else if (treatment == TreatmentType.ANTI_INFLAMMATORY_DAILY) {
                text = illness.getType().getDisplayName() + " (daily medication)";
            } else if (treatment == TreatmentType.NONE) {
                text = illness.getType().getDisplayName() + " (no treatment)";
            } else {
                text = illness.getType().getDisplayName();
            }

            if (out.length() > 0)
                out.append(", ");
            out.append(text);
        }
        return out.length() == 0 ? "None" : out.toString();
    }
}
