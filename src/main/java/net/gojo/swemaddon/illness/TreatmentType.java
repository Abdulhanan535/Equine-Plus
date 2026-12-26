package net.gojo.swemaddon.illness;

public enum TreatmentType {

    GASTROGARD("gastrogard", null, 7),

    ANTIBIOTICS_3("antibiotics_pills", null, 3),
    ANTIBIOTICS_7("antibiotics_pills", null, 7),

    MEDICATED_SHAMPOO_AND_BRUSH("medicated_shampoo", null, 3),

    TERRAMYCIN_AND_WRAP("terramycin_spray", "vet_wraps", 2),

    IVERMECTIN_3("ivermectin", null, 3),

    IVERMECTIN_7("ivermectin", null, 7),

    THRUSH_BUSTER("thrush_buster", null, 4),

    THRUSH_BUSTER_7("thrush_buster", null, 7),

    EPSOM_SALT("epsom_salt_bag", null, 7),

    EPSOM_SALT_AND_WRAP("epsom_salt_bag", "vet_wraps", 7),

    SURGERY(null, null, 0),

    INJECTION(null, null, 0),

    ANTI_INFLAMMATORY_DAILY("anti_inflammatory_pills", null, -1),

    ANTIBIOTICS_AND_ANTI_INFLAMMATORY("antibiotics_pills", "anti_inflammatory_pills", 7),

    PAIN_RELIEF_AND_INJECTION("pain_relief_pills", null, -1),

    SURGERY_RECOVERY("pain_relief_pills", "ice_pack", 3),

    SELF_HEALING(null, null, 1),

    NONE(null, null, 0);

    private final String primaryItemId;
    private final String secondaryItemId;
    private final int defaultDays;

    TreatmentType(String primaryItemId, String secondaryItemId, int defaultDays) {
        this.primaryItemId = primaryItemId;
        this.secondaryItemId = secondaryItemId;
        this.defaultDays = defaultDays;
    }

    public String getPrimaryItemId() {
        return primaryItemId;
    }

    public String getSecondaryItemId() {
        return secondaryItemId;
    }

    public int getDefaultDays() {
        return defaultDays;
    }

    public boolean isVetOnly() {
        return this == SURGERY || this == INJECTION;
    }

    public boolean isComboTreatment() {
        return secondaryItemId != null;
    }
}
