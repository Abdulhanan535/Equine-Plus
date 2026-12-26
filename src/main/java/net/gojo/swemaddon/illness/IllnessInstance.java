package net.gojo.swemaddon.illness;

import net.minecraft.nbt.CompoundTag;
import net.gojo.swemaddon.util.TimeHelper;

public class IllnessInstance {
    private IllnessType type;
    private boolean diagnosed;
    private int treatmentDaysCompleted;
    private long lastTreatmentTimestamp;
    private long symptomsHiddenUntil;
    private long startTimestamp;
    private long startTick;

    private long lastTreatmentDay;

    public IllnessInstance(IllnessType type, long startTick) {
        this.type = type;
        this.diagnosed = false;
        this.treatmentDaysCompleted = 0;
        this.lastTreatmentTimestamp = 0;
        this.symptomsHiddenUntil = 0;
        this.startTimestamp = System.currentTimeMillis();
        this.startTick = startTick;
        this.lastTreatmentDay = -1;
    }

    public IllnessInstance(IllnessType type) {
        this(type, 0);
    }

    private IllnessInstance() {

    }

    public CompoundTag save() {
        CompoundTag tag = new CompoundTag();
        tag.putString("type", type.name());
        tag.putBoolean("diagnosed", diagnosed);
        tag.putInt("treatmentDaysCompleted", treatmentDaysCompleted);
        tag.putLong("lastTreatmentTimestamp", lastTreatmentTimestamp);
        tag.putLong("symptomsHiddenUntil", symptomsHiddenUntil);
        tag.putLong("startTimestamp", startTimestamp);
        tag.putLong("startTick", startTick);
        tag.putLong("lastTreatmentDay", lastTreatmentDay);
        return tag;
    }

    public static IllnessInstance load(CompoundTag tag) {
        String typeName = tag.getString("type");
        IllnessType illnessType = IllnessType.fromName(typeName);
        if (illnessType == null)
            return null;

        IllnessInstance instance = new IllnessInstance();
        instance.type = illnessType;
        instance.diagnosed = tag.getBoolean("diagnosed");
        instance.treatmentDaysCompleted = tag.getInt("treatmentDaysCompleted");
        instance.lastTreatmentTimestamp = tag.getLong("lastTreatmentTimestamp");
        instance.symptomsHiddenUntil = tag.getLong("symptomsHiddenUntil");
        instance.startTimestamp = tag.getLong("startTimestamp");
        instance.startTick = tag.getLong("startTick");

        long savedDay = tag.getLong("lastTreatmentDay");
        instance.lastTreatmentDay = (savedDay == 0 && instance.treatmentDaysCompleted == 0) ? -1 : savedDay;
        return instance;
    }

    public boolean isSymptomsHidden() {
        if (symptomsHiddenUntil <= 0)
            return false;
        return System.currentTimeMillis() < symptomsHiddenUntil;
    }

    public boolean isFullyTreated() {
        TreatmentType treatment = type.getTreatmentType();
        if (treatment.getDefaultDays() <= 0)
            return false;
        return treatmentDaysCompleted >= treatment.getDefaultDays();
    }

    public boolean shouldResetTreatment() {
        if (lastTreatmentTimestamp <= 0)
            return false;
        if (treatmentDaysCompleted <= 0)
            return false;
        if (TimeHelper.isIrlMode()) {
            long elapsed = System.currentTimeMillis() - lastTreatmentTimestamp;
            return elapsed > TimeHelper.hoursToMs(48);
        } else {

            return false;
        }
    }

    public boolean shouldSelfHeal(long currentGameTick) {
        if (type.getTreatmentType() != TreatmentType.SELF_HEALING)
            return false;
        if (TimeHelper.isIrlMode()) {
            long elapsed = System.currentTimeMillis() - startTimestamp;
            return elapsed > TimeHelper.daysToUnit(1);
        } else {

            if (startTick > 0) {
                return (currentGameTick - startTick) > 24000L;
            }

            long elapsed = System.currentTimeMillis() - startTimestamp;
            return elapsed > 24L * 60L * 60L * 1000L;
        }
    }

    public boolean applyTreatmentDay(long currentGameTick) {
        long todayIndex = getTodayIndex(currentGameTick);
        if (lastTreatmentDay >= 0 && lastTreatmentDay == todayIndex) {

            return false;
        }
        treatmentDaysCompleted++;
        lastTreatmentTimestamp = System.currentTimeMillis();
        lastTreatmentDay = todayIndex;
        return isFullyTreated();
    }

    public boolean alreadyTreatedToday(long currentGameTick) {
        long todayIndex = getTodayIndex(currentGameTick);
        return lastTreatmentDay >= 0 && lastTreatmentDay == todayIndex;
    }

    private long getTodayIndex(long currentGameTick) {
        if (TimeHelper.isIrlMode()) {
            return System.currentTimeMillis() / (24L * 60L * 60L * 1000L);
        }
        return currentGameTick / 24000L;
    }

    public void resetTreatment() {
        treatmentDaysCompleted = 0;
        lastTreatmentTimestamp = 0;
        lastTreatmentDay = -1;
    }

    public void hideSymptoms(int days) {
        symptomsHiddenUntil = System.currentTimeMillis() + TimeHelper.hoursToMs(days * 24);
    }

    public IllnessEffect getActiveEffect() {
        if (isSymptomsHidden())
            return IllnessEffect.NONE;
        return type.getEffect();
    }

    public IllnessEffect getActiveEffect(net.minecraft.world.entity.Entity horse) {
        if (isSymptomsHidden())
            return IllnessEffect.NONE;
        if (horse != null && isHiddenByShoe(horse))
            return IllnessEffect.NONE;
        return type.getEffect();
    }

    public boolean isHiddenByShoe(net.minecraft.world.entity.Entity horse) {
        String shoeId = horse.getPersistentData().getString(
                net.gojo.swemaddon.handler.grooming.FarrierHandler.TAG_SHOE_TYPE);
        net.gojo.swemaddon.illness.ShoeType shoe = net.gojo.swemaddon.illness.ShoeType.fromId(shoeId);
        if (shoe == net.gojo.swemaddon.illness.ShoeType.EGG_BAR_SHOES)
            return type == IllnessType.WHITE_LINE_DISEASE || type == IllnessType.NAVICULAR;
        if (shoe == net.gojo.swemaddon.illness.ShoeType.HEART_BAR_SHOES)
            return type == IllnessType.LAMINITIS;
        return false;
    }

    public IllnessType getType() {
        return type;
    }

    public boolean isDiagnosed() {
        return diagnosed;
    }

    public void setDiagnosed(boolean diagnosed) {
        this.diagnosed = diagnosed;
    }

    public int getTreatmentDaysCompleted() {
        return treatmentDaysCompleted;
    }

    public long getLastTreatmentTimestamp() {
        return lastTreatmentTimestamp;
    }

    public long getStartTimestamp() {
        return startTimestamp;
    }

    public long getStartTick() {
        return startTick;
    }
}
