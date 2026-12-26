package net.gojo.swemaddon.illness;

public enum Symptom {
    REFUSING_TO_EAT("Refusing to eat"),
    REFUSING_TO_STAND("Refusing to stand"),
    LOSS_OF_APPETITE("Loss of appetite"),
    IRRITABLE("Irritable"),
    LETHARGIC("Lethargic"),
    DIFFICULTY_SWALLOWING("Difficulty swallowing"),
    UNCOMFORTABLE("Uncomfortable"),
    HAIR_LOSS("Hair loss"),
    ITCHY("Itchy"),
    TENDER_SKIN("Tender skin"),
    BLEEDING("Bleeding"),
    LIGHT_SWELLING("Light swelling"),
    SEVERE_SWELLING("Severe swelling"),
    PAIN("Pain"),
    RELUCTANT_TO_MOVE("Reluctant to move"),
    SWOLLEN_BACK("Swollen back"),
    SORE_BACK("Sore back"),
    LAMENESS("Lameness"),
    STIFFNESS("Stiffness"),
    WHITE_EYES("White eyes"),
    STUMBLING("Stumbling"),
    EASILY_STARTLED("Easily startled"),
    PATCHY_SKIN("Patchy skin"),
    WEIGHT_LOSS("Weight loss"),
    COUGHING("Coughing"),
    NASAL_DISCHARGE("Nasal discharge"),
    MUSCLE_STIFFNESS("Muscle stiffness"),
    SWEATING("Sweating"),
    FEVER("Fever"),
    MUSCLE_WEAKNESS("Muscle weakness"),
    DEPRESSION("Depression"),
    SMELLY_HOOF("Smelly hoof"),
    BLACK_DISCHARGE_FROM_FROG("Black discharge from frog"),
    SENSITIVE_HOOF("Sensitive hoof"),
    BRUISED_HOOF("Bruised hoof"),
    SENSITIVE_HOOVES("Sensitive hooves"),
    WEAK_HOOF_WALL("Weak hoof wall"),
    SHORT_STRIDE("Short stride"),
    EXTREME_PAIN("Extreme pain"),
    DIFFICULTY_TURNING("Difficulty turning");

    private final String displayName;

    Symptom(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
