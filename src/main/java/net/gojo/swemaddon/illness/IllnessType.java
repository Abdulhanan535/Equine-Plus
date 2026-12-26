package net.gojo.swemaddon.illness;

import static net.gojo.swemaddon.illness.Symptom.*;

public enum IllnessType {

	COLIC("Colic",
			new Symptom[] { REFUSING_TO_EAT, REFUSING_TO_STAND },
			TreatmentType.SELF_HEALING, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.UNCOMMON),

	GASTRIC_ULCERS("Gastric Ulcers",
			new Symptom[] { LOSS_OF_APPETITE, IRRITABLE, LETHARGIC, UNCOMFORTABLE },
			TreatmentType.GASTROGARD, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.COMMON),

	MOUTH_ULCERS("Mouth Ulcers",
			new Symptom[] { LOSS_OF_APPETITE, DIFFICULTY_SWALLOWING, IRRITABLE, UNCOMFORTABLE },
			TreatmentType.ANTIBIOTICS_3, IllnessEffect.NO_BRIDLE,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.UNCOMMON),

	RAIN_ROT("Rain Rot",
			new Symptom[] { HAIR_LOSS, ITCHY, UNCOMFORTABLE, TENDER_SKIN },
			TreatmentType.MEDICATED_SHAMPOO_AND_BRUSH, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.NOT_GROOMED_7_DAYS, false, 0, true, PreventionType.NONE, Rarity.COMMON),

	SMALL_CUT("Small Cut",
			new Symptom[] { BLEEDING, UNCOMFORTABLE, LIGHT_SWELLING },
			TreatmentType.TERRAMYCIN_AND_WRAP, IllnessEffect.NONE,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.COMMON),

	FRACTURED_BONE("Fractured Bone",
			new Symptom[] { SEVERE_SWELLING, PAIN, RELUCTANT_TO_MOVE },
			TreatmentType.SURGERY, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.RARE),

	BROKEN_BONE("Broken Bone",
			new Symptom[] { SEVERE_SWELLING, EXTREME_PAIN, RELUCTANT_TO_MOVE },
			TreatmentType.SURGERY, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.RARE),

	KISSING_SPINE("Kissing Spine",
			new Symptom[] { RELUCTANT_TO_MOVE, SWOLLEN_BACK, SORE_BACK },
			TreatmentType.INJECTION, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, false, PreventionType.NONE, Rarity.UNCOMMON),

	ARTHRITIS("Arthritis",
			new Symptom[] { LAMENESS, STIFFNESS, RELUCTANT_TO_MOVE },
			TreatmentType.INJECTION, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, false, PreventionType.NONE, Rarity.RARE),

	CATARACTS("Cataracts",
			new Symptom[] { WHITE_EYES, STUMBLING, EASILY_STARTLED },
			TreatmentType.SURGERY, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.RARE),

	MANGE("Mange",
			new Symptom[] { HAIR_LOSS, ITCHY, PATCHY_SKIN, UNCOMFORTABLE },
			TreatmentType.IVERMECTIN_3, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.NOT_GROOMED_7_DAYS, true, 10, true, PreventionType.NONE, Rarity.COMMON),

	THRUSH("Thrush",
			new Symptom[] { SMELLY_HOOF, BLACK_DISCHARGE_FROM_FROG, UNCOMFORTABLE },
			TreatmentType.THRUSH_BUSTER, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.HOOVES_NOT_CLEANED_7_DAYS, false, 0, true, PreventionType.NONE, Rarity.COMMON),

	HOOF_BRUISE("Hoof Bruise",
			new Symptom[] { SENSITIVE_HOOF, BRUISED_HOOF, RELUCTANT_TO_MOVE },
			TreatmentType.EPSOM_SALT, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.UNCOMMON),

	NAVICULAR("Navicular",
			new Symptom[] { RELUCTANT_TO_MOVE, SHORT_STRIDE, DIFFICULTY_TURNING },
			TreatmentType.PAIN_RELIEF_AND_INJECTION, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, false, 0, false, PreventionType.NONE, Rarity.RARE),

	ABSCESS("Abscess",
			new Symptom[] { RELUCTANT_TO_MOVE, EXTREME_PAIN, SEVERE_SWELLING, SENSITIVE_HOOVES },
			TreatmentType.EPSOM_SALT_AND_WRAP, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.COMMON),

	LAMINITIS("Laminitis",
			new Symptom[] { RELUCTANT_TO_MOVE, SENSITIVE_HOOVES, LAMENESS, PAIN },
			TreatmentType.ANTI_INFLAMMATORY_DAILY, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, false, PreventionType.NONE, Rarity.RARE),

	WHITE_LINE_DISEASE("White Line Disease",
			new Symptom[] { SENSITIVE_HOOF, SMELLY_HOOF, LAMENESS },
			TreatmentType.THRUSH_BUSTER_7, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.HOOVES_NOT_CLEANED_7_DAYS, false, 0, true, PreventionType.NONE, Rarity.RARE),

	EPM("EPM",
			new Symptom[] { STUMBLING, MUSCLE_WEAKNESS, DIFFICULTY_SWALLOWING },
			TreatmentType.ANTI_INFLAMMATORY_DAILY, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, false, PreventionType.NONE, Rarity.RARE),

	LYME_DISEASE("Lyme Disease",
			new Symptom[] { WEIGHT_LOSS, LETHARGIC, FEVER, STIFFNESS },
			TreatmentType.ANTIBIOTICS_AND_ANTI_INFLAMMATORY, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.NONE, Rarity.RARE),

	RECOVERING_FROM_SURGERY("Recovering from Surgery",
			new Symptom[] { PAIN, STIFFNESS, RELUCTANT_TO_MOVE },
			TreatmentType.SURGERY_RECOVERY, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.SURGERY, false, 0, true, PreventionType.NONE, Rarity.COMMON),

	WORMS("Worms",
			new Symptom[] { WEIGHT_LOSS, COUGHING, NASAL_DISCHARGE },
			TreatmentType.IVERMECTIN_7, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, true, 10, true, PreventionType.DEWORMER, Rarity.COMMON),

	TETANUS("Tetanus",
			new Symptom[] { MUSCLE_STIFFNESS, DIFFICULTY_SWALLOWING, SWEATING },
			TreatmentType.ANTIBIOTICS_7, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.VACCINE, Rarity.UNCOMMON),

	WEST_NILE("West Nile",
			new Symptom[] { FEVER, MUSCLE_WEAKNESS, DEPRESSION },
			TreatmentType.ANTI_INFLAMMATORY_DAILY, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, false, 0, false, PreventionType.VACCINE, Rarity.UNCOMMON),

	BOTULISM("Botulism",
			new Symptom[] { DIFFICULTY_SWALLOWING, MUSCLE_WEAKNESS, REFUSING_TO_STAND },
			TreatmentType.SURGERY, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, false, 0, true, PreventionType.VACCINE, Rarity.UNCOMMON),

	INFLUENZA("Influenza",
			new Symptom[] { FEVER, COUGHING, LOSS_OF_APPETITE, LETHARGIC },
			TreatmentType.ANTIBIOTICS_7, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, true, 10, true, PreventionType.VACCINE, Rarity.UNCOMMON),

	STRANGLES("Strangles",
			new Symptom[] { FEVER, NASAL_DISCHARGE, DIFFICULTY_SWALLOWING, LETHARGIC },
			TreatmentType.ANTIBIOTICS_7, IllnessEffect.ALMOST_FULL_SLOW,
			IllnessCause.RANDOM, true, 10, true, PreventionType.VACCINE, Rarity.UNCOMMON),

	EHV("EHV",
			new Symptom[] { FEVER, COUGHING, NASAL_DISCHARGE, DEPRESSION },
			TreatmentType.ANTI_INFLAMMATORY_DAILY, IllnessEffect.FULL_SLOW,
			IllnessCause.RANDOM, true, 10, false, PreventionType.VACCINE, Rarity.UNCOMMON);

	public enum Rarity {
		COMMON(60),
		UNCOMMON(30),
		RARE(10);

		private final int weight;

		Rarity(int weight) {
			this.weight = weight;
		}

		public int getWeight() {
			return weight;
		}
	}

	private final String displayName;
	private final Symptom[] symptoms;
	private final TreatmentType treatmentType;
	private final IllnessEffect effect;
	private final IllnessCause cause;
	private final boolean contagious;
	private final int contagionRadius;
	private final boolean curable;
	private final PreventionType preventionType;
	private final Rarity rarity;

	IllnessType(String displayName, Symptom[] symptoms, TreatmentType treatmentType,
			IllnessEffect effect, IllnessCause cause, boolean contagious,
			int contagionRadius, boolean curable, PreventionType preventionType, Rarity rarity) {
		this.displayName = displayName;
		this.symptoms = symptoms;
		this.treatmentType = treatmentType;
		this.effect = effect;
		this.cause = cause;
		this.contagious = contagious;
		this.contagionRadius = contagionRadius;
		this.curable = curable;
		this.preventionType = preventionType;
		this.rarity = rarity;
	}

	public String getDisplayName() {
		return displayName;
	}

	public Symptom[] getSymptoms() {
		return symptoms;
	}

	public TreatmentType getTreatmentType() {
		return treatmentType;
	}

	public IllnessEffect getEffect() {
		return effect;
	}

	public IllnessCause getCause() {
		return cause;
	}

	public boolean isContagious() {
		return contagious;
	}

	public int getContagionRadius() {
		return contagionRadius;
	}

	public boolean isCurable() {
		return curable;
	}

	public PreventionType getPreventionType() {
		return preventionType;
	}

	public Rarity getRarity() {
		return rarity;
	}

	public boolean isVaccinePreventable() {
		return preventionType == PreventionType.VACCINE;
	}

	public boolean isDewormerPreventable() {
		return preventionType == PreventionType.DEWORMER;
	}

	public static IllnessType fromName(String name) {
		if (name == null || name.isEmpty())
			return null;
		try {
			return valueOf(name.toUpperCase());
		} catch (IllegalArgumentException e) {

			for (IllnessType type : values()) {
				if (type.displayName.equalsIgnoreCase(name)) {
					return type;
				}
			}

			for (IllnessType type : values()) {
				if (type.displayName.equalsIgnoreCase(name.replace("_", " "))) {
					return type;
				}
			}
			return null;
		}
	}
}
