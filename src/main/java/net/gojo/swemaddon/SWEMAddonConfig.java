package net.gojo.swemaddon;

import net.minecraftforge.common.ForgeConfigSpec;

public class SWEMAddonConfig {

	public static ForgeConfigSpec.BooleanValue ENABLE_EQUINE_SWEM;
	public static ForgeConfigSpec.BooleanValue ENABLE_EQUINE_VANILLA;
	public static ForgeConfigSpec.BooleanValue ENABLE_EQUINE_RHG;

	public static ForgeConfigSpec.IntValue YEARLING_TIME;
	public static ForgeConfigSpec.IntValue ADOLESCENT_TIME;
	public static ForgeConfigSpec.IntValue ADULT_TIME;
	public static ForgeConfigSpec.IntValue SENIOR_TIME;
	public static ForgeConfigSpec.BooleanValue ENABLE_AGING;
	public static ForgeConfigSpec.BooleanValue ENABLE_DEATH;

	public static ForgeConfigSpec.BooleanValue ENABLE_GROOMING_TICK;
	public static ForgeConfigSpec.IntValue GROOMING_INTERVAL_TICKS;
	public static ForgeConfigSpec.IntValue HOOF_PICK_MAX_USES;
	public static ForgeConfigSpec.IntValue BRUSH_MAX_USES;
	public static ForgeConfigSpec.IntValue SWEAT_SCRAPER_MAX_USES;
	public static ForgeConfigSpec.IntValue MANE_TAIL_BRUSH_MAX_USES;

	public static ForgeConfigSpec.IntValue GENTLE_REFUSE_REDUCTION;
	public static ForgeConfigSpec.IntValue STUBBORN_TRAINING_BOOST;
	public static ForgeConfigSpec.IntValue STUBBORN_REFUSE_INCREASE;
	public static ForgeConfigSpec.IntValue LAZY_TRAINING_PENALTY;
	public static ForgeConfigSpec.IntValue SOCIAL_TRAINING_BOOST;
	public static ForgeConfigSpec.IntValue ATHLETIC_SPEED_BOOST;
	public static ForgeConfigSpec.IntValue ATHLETIC_JUMP_BOOST;
	public static ForgeConfigSpec.IntValue LOYAL_SPEED_BOOST;
	public static ForgeConfigSpec.IntValue LOYAL_JUMP_BOOST;

	public static ForgeConfigSpec.BooleanValue ENABLE_ILLNESS;
	public static ForgeConfigSpec.DoubleValue RANDOM_ILLNESS_CHANCE_PER_DAY;
	public static ForgeConfigSpec.BooleanValue RESET_TREATMENT_ON_MISSED_DAY;
	public static ForgeConfigSpec.IntValue VACCINE_PROTECTION_DAYS;
	public static ForgeConfigSpec.IntValue ILLNESS_SPEED_REDUCTION;
	public static ForgeConfigSpec.IntValue VET_ITEM_USES;
	public static ForgeConfigSpec.IntValue CONTAGION_RADIUS;
	public static ForgeConfigSpec.BooleanValue ENABLE_HORSE_INVULNERABILITY;
	public static ForgeConfigSpec.BooleanValue ALLOW_VET_ITEMS_WITHOUT_KEY;

	public static ForgeConfigSpec.BooleanValue ENABLE_FARRIER;
	public static ForgeConfigSpec.IntValue TOE_LENGTH_NEGLECT_DAYS;
	public static ForgeConfigSpec.IntValue TOE_LENGTH_INFECT_DAYS;
	public static ForgeConfigSpec.IntValue RACING_PLATE_SPEED_BOOST;
	public static ForgeConfigSpec.IntValue KEG_HORSESHOE_SPEED_BOOST;
	public static ForgeConfigSpec.IntValue SHOE_THERAPY_DAYS;

	public static ForgeConfigSpec.BooleanValue ENABLE_PASSAGE_OF_TIME;

	public static ForgeConfigSpec.IntValue DAYS_PER_DAY;
	public static ForgeConfigSpec.IntValue DAYS_PER_MONTH;
	public static ForgeConfigSpec.IntValue DAYS_PER_YEAR;

	public static ForgeConfigSpec.ConfigValue<java.util.List<? extends String>> DISCIPLINES;

	public static ForgeConfigSpec.BooleanValue ENABLE_CRAFTING_RECIPES;

	public static ForgeConfigSpec.BooleanValue ENABLE_BRAND_FEE;
	public static ForgeConfigSpec.ConfigValue<String> BRAND_FEE_COMMAND;

	public static ForgeConfigSpec SPEC;

	static {
		ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();

		builder.push("Compatibility");
		builder.comment("Choose which horse types Equine+ should manage.",
				"All three groups are enabled by default. Disabling a group leaves",
				"that mod's horses completely untouched by Equine+.");
		ENABLE_EQUINE_SWEM = builder
				.comment("Enable Equine+ for SWEM and SWEM Addendum horses?")
				.define("enableEquineSwem", true);
		ENABLE_EQUINE_VANILLA = builder
				.comment("Enable Equine+ for vanilla Minecraft horses, donkeys, and mules?")
				.define("enableEquineVanilla", true);
		ENABLE_EQUINE_RHG = builder
				.comment("Enable Equine+ for Realistic Horse Genetics (RHG) horses, donkeys, and mules?")
				.define("enableEquineRhg", true);
		builder.pop();

		builder.push("Horse Aging");
		ENABLE_AGING = builder.comment("Enable or disable horse aging").define("enableAging", true);
		ENABLE_DEATH = builder.comment("Allow horses to die when senior time ends").define("enableDeath", true);
		YEARLING_TIME = builder
				.comment("Days a horse stays a Yearling. Default 84 = 1 year with default age formatting.")
				.defineInRange("yearlingDays", 84, 0, 9999);
		ADOLESCENT_TIME = builder
				.comment("Days a horse stays an Adolescent. Default 168 = 2 years with default age formatting.")
				.defineInRange("adolescentDays", 168, 0, 9999);
		ADULT_TIME = builder
				.comment("Days a horse stays an Adult. Default 840 = 10 years with default age formatting.")
				.defineInRange("adultDays", 840, 0, 9999);
		SENIOR_TIME = builder
				.comment("Days a horse stays a Senior before dying (if death is enabled). Default 840 = 10 years.")
				.defineInRange("seniorDays", 840, 0, 9999);
		builder.pop();

		builder.push("Personalities");
		builder.comment("Percentage modifiers for each personality type");

		GENTLE_REFUSE_REDUCTION = builder
				.comment("Gentle: Reduce refuse chance by this percentage")
				.defineInRange("gentleRefuseReduction", 25, 0, 100);

		STUBBORN_TRAINING_BOOST = builder
				.comment("Stubborn: Increase training speed by this percentage")
				.defineInRange("stubbornTrainingBoost", 10, 0, 100);
		STUBBORN_REFUSE_INCREASE = builder
				.comment("Stubborn: Increase refuse chance by this percentage")
				.defineInRange("stubbornRefuseIncrease", 10, 0, 100);

		LAZY_TRAINING_PENALTY = builder
				.comment("Lazy: Decrease training speed by this percentage")
				.defineInRange("lazyTrainingPenalty", 10, 0, 100);

		SOCIAL_TRAINING_BOOST = builder
				.comment("Social: Training boost percentage when near other horses")
				.defineInRange("socialTrainingBoost", 10, 0, 100);

		ATHLETIC_SPEED_BOOST = builder
				.comment("Athletic: Permanent speed boost percentage")
				.defineInRange("athleticSpeedBoost", 2, 0, 50);
		ATHLETIC_JUMP_BOOST = builder
				.comment("Athletic: Permanent jump boost percentage")
				.defineInRange("athleticJumpBoost", 2, 0, 50);

		LOYAL_SPEED_BOOST = builder
				.comment("Loyal: Speed boost percentage when ridden by owner")
				.defineInRange("loyalSpeedBoost", 2, 0, 50);
		LOYAL_JUMP_BOOST = builder
				.comment("Loyal: Jump boost percentage when ridden by owner")
				.defineInRange("loyalJumpBoost", 2, 0, 50);

		builder.pop();

		builder.push("Grooming");
		ENABLE_GROOMING_TICK = builder.comment("Enable or disable grooming TICKING (horses getting dirty over time).",
				"When disabled, horses never get dirty and won't show green particles,",
				"but grooming items still work and have no use limit (spam-able).")
				.define("enableGroomingTick", true);
		GROOMING_INTERVAL_TICKS = builder
				.comment("Ticks before a horse becomes dirty in Minecraft-time mode (24000 = 1 MC day).",
						"When Passage of Time (POT) mode is enabled, grooming is instead required once per real-world day.")
				.defineInRange("groomingIntervalTicks", 24000, 100, 1000000);
		HOOF_PICK_MAX_USES = builder.comment("Number of uses before a hoof pick breaks")
				.defineInRange("hoofPickMaxUses", 7, 1, 1000);
		BRUSH_MAX_USES = builder.comment("Number of uses before a brush breaks")
				.defineInRange("brushMaxUses", 7, 1, 1000);
		SWEAT_SCRAPER_MAX_USES = builder.comment("Number of baths before a sweat scraper is used up")
				.defineInRange("sweatScraperMaxUses", 100, 1, 1000);
		MANE_TAIL_BRUSH_MAX_USES = builder.comment("Number of uses before a mane & tail brush is used up")
				.defineInRange("maneTailBrushMaxUses", 100, 1, 1000);
		builder.pop();

		builder.push("Illness");
		ENABLE_ILLNESS = builder.comment("Enable or disable the illness system").define("enableIllness", true);
		RANDOM_ILLNESS_CHANCE_PER_DAY = builder
				.comment("Chance (in %) of a random illness occurring per day per horse.",
						"Supports decimals (e.g. 0.5 = 0.5% per day). Recommended range: 0.1 to 5.",
						"In Minecraft-time mode: checked per MC day (24000 ticks).",
						"In Passage of Time (POT) mode: checked against real-world elapsed time.")
				.defineInRange("randomIllnessChancePerDay", 0.5, 0.0, 100.0);
		RESET_TREATMENT_ON_MISSED_DAY = builder
				.comment("Reset treatment progress if a horse misses a real-world day of treatment.",
						"Only applies when Passage of Time (POT) mode is enabled.")
				.define("resetTreatmentOnMissedDay", true);
		VACCINE_PROTECTION_DAYS = builder
				.comment("How many real-world days a vaccine or dewormer protects a horse.",
						"Vaccines always use real-world time regardless of POT mode setting.")
				.defineInRange("vaccineProtectionDays", 30, 1, 365);
		ILLNESS_SPEED_REDUCTION = builder
				.comment("Speed reduction percentage for the 'almost fully slowed' illness effect")
				.defineInRange("illnessSpeedReduction", 95, 50, 100);
		VET_ITEM_USES = builder.comment("Number of uses before a treatment item stack is consumed.")
				.defineInRange("vetItemUses", 7, 1, 1000);
		CONTAGION_RADIUS = builder.comment("Radius (in blocks) that contagious illnesses can spread to nearby horses.")
				.defineInRange("contagionRadius", 10, 0, 100);
		ENABLE_HORSE_INVULNERABILITY = builder.comment("Make supported horses immune to all ordinary damage.",
					"Disable this if players should be able to kill their horses (e.g. via /kill).")
				.define("enableHorseInvulnerability", true);
		ALLOW_VET_ITEMS_WITHOUT_KEY = builder
				.comment("Can players without the vet key use vet items such as vaccines,",
						"injections, dewormers, and farrier tools?",
						"TRUE (default) = anyone can use them, ideal for single-player.",
						"FALSE = only OPs or players with a vet key can use them.")
				.define("allowVetItemsWithoutKey", true);
		builder.pop();

		builder.push("Farrier");
		ENABLE_FARRIER = builder.comment("Enable or disable the farrier system (toe-length growth and shoeing).")
				.define("enableFarrier", true);
		TOE_LENGTH_NEGLECT_DAYS = builder
				.comment("Days before a horse's hooves become neglected (shows trim-needed warning).")
				.defineInRange("toeLengthNeglectDays", 30, 1, 365);
		TOE_LENGTH_INFECT_DAYS = builder
				.comment("Days before an untrimmed horse auto-develops a Hoof Bruise.")
				.defineInRange("toeLengthInfectDays", 40, 1, 365);
		RACING_PLATE_SPEED_BOOST = builder
				.comment("Speed boost percentage from Racing Plates (non-athletic/loyal horses only;",
						"and social horses do not get it while near other horses).")
				.defineInRange("racingPlateSpeedBoost", 2, 0, 50);
		KEG_HORSESHOE_SPEED_BOOST = builder
				.comment("Speed boost percentage from Keg Horseshoes (non-athletic/loyal horses only;",
						"and social horses do not get it while near other horses).")
				.defineInRange("kegHorseshoeSpeedBoost", 2, 0, 50);
		SHOE_THERAPY_DAYS = builder
				.comment("Days a therapeutic shoe (egg-bar/heart-bar) must be worn for treatment to count.")
				.defineInRange("shoeTherapyDays", 7, 1, 365);
		builder.pop();

		builder.push("Passage Of Time");
		ENABLE_PASSAGE_OF_TIME = builder
				.comment("Enable Passage of Time (POT) mode.",
						"When enabled: horse aging, grooming intervals, illness checks, missed treatment resets,",
						"and vaccine protection will ALL be based on real-world elapsed time.",
						"When disabled (default): everything is based on Minecraft time (24000 ticks = 1 MC day).")
				.define("enablePassageOfTime", false);
		builder.pop();

		builder.push("Age Formatting");
		builder.comment("Adjust how much \"time\" a day, month, and year are worth for GUI formatting.",
				"These correspond to the number of internally tracked days.");
		DAYS_PER_DAY = builder.defineInRange("daysPerDay", 1, 1, 9999);
		DAYS_PER_MONTH = builder.defineInRange("daysPerMonth", 7, 1, 9999);
		DAYS_PER_YEAR = builder.defineInRange("daysPerYear", 84, 1, 9999);
		builder.pop();

		builder.push("Certifications");
		DISCIPLINES = builder.comment("List of available disciplines for player certifications.")
				.defineList("disciplines", java.util.Arrays.asList(
						"western", "eventing", "cross country", "hunters",
						"racing", "archery", "dressage", "showjumping"
				), obj -> obj instanceof String);
		builder.pop();

		builder.push("Crafting");
		ENABLE_CRAFTING_RECIPES = builder
				.comment("Enable or disable crafting recipes for SWEM Addon items.",
						"Disable this if your server gives items through other means (shops, admin commands, etc.)")
				.define("enableCraftingRecipes", true);
		builder.pop();

		builder.push("Brands");
		ENABLE_BRAND_FEE = builder.comment("Enable or disable running a command when a brand is created")
				.define("enableBrandFee", true);
		BRAND_FEE_COMMAND = builder.comment("Command to run from console when a brand is created. Use %player% for the player's name.")
				.define("brandFeeCommand", "balsub %player% 100000");
		builder.pop();

		SPEC = builder.build();
	}
}
