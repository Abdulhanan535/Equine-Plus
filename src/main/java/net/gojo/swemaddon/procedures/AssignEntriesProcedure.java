package net.gojo.swemaddon.procedures;

import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;

import net.minecraft.world.entity.Entity;

@Mod.EventBusSubscriber
public class AssignEntriesProcedure {

	private static final int CURRENT_DATA_VERSION = 3;

	@SubscribeEvent
	public static void onEntitySpawned(EntityJoinLevelEvent event) {
		if (event.getLevel().isClientSide())
			return;
		execute(event.getEntity());
	}

	private static final String[] PERSONALITIES = { "Gentle", "Stubborn", "Lazy", "Social", "Athletic", "Loyal" };
	private static final String[] SYMPTOMS = { "Content", "Happy", "Calm", "Energetic", "Tired", "Irritated",
			"Restless" };
	private static final String[] ILLNESSES = { "N/A", "Coughing", "Fever", "Colic", "Lameness", "Infection" };

	public static void execute(Entity entity) {
		if (entity == null)
			return;

		if (!net.gojo.swemaddon.util.HorseHelper.isSupportedHorse(entity))
			return;

		boolean wasInitialized = entity.getPersistentData().getBoolean("initialized");
		int storedVersion = entity.getPersistentData().getInt("swem_addon_data_version");

		if (!wasInitialized) {

			String personality = PERSONALITIES[(int) (Math.random() * PERSONALITIES.length)];
			entity.getPersistentData().putString("personality", personality);

			String symptom = SYMPTOMS[(int) (Math.random() * SYMPTOMS.length)];
			entity.getPersistentData().putString("symptoms", symptom);

			String illness = ILLNESSES[(int) (Math.random() * ILLNESSES.length)];
			entity.getPersistentData().putString("illness", illness);

			entity.getPersistentData().putString("age", "Yearling");

			net.gojo.swemaddon.data.HorseGlobalData data = net.gojo.swemaddon.data.HorseGlobalData
					.get(entity.level());
			if (data != null) {
				int id = data.getNextId();
				entity.getPersistentData().putInt("swem_addon_id", id);
			}

			entity.getPersistentData().putLong("ageTimer", 0);

			entity.getPersistentData().putBoolean("initialized", true);
		}

		if (storedVersion < CURRENT_DATA_VERSION) {
			applyUpdates(entity, storedVersion);
			entity.getPersistentData().putInt("swem_addon_data_version", CURRENT_DATA_VERSION);
		}

		SyncProcedure.execute(entity);
	}

	private static void applyUpdates(Entity entity, int fromVersion) {

		if (fromVersion < 2) {

			if (!entity.getPersistentData().contains("illness")) {
				entity.getPersistentData().putString("illness", "N/A");
			}
			if (!entity.getPersistentData().contains("symptoms")) {
				entity.getPersistentData().putString("symptoms", "Healthy");
			}

			if (!entity.getPersistentData().contains("personality")) {
				String personality = PERSONALITIES[(int) (Math.random() * PERSONALITIES.length)];
				entity.getPersistentData().putString("personality", personality);
			}

			if (!entity.getPersistentData().contains("age")) {
				entity.getPersistentData().putString("age", "Yearling");
			}

			if (!entity.getPersistentData().contains("ageTimer")) {
				entity.getPersistentData().putLong("ageTimer", 0);
			}
		}

		if (fromVersion < 3 && entity.getPersistentData().getBoolean("initialized")) {
			entity.getPersistentData().putString("age", "Yearling");
			entity.getPersistentData().putLong("ageTimer", 0);
			entity.getPersistentData().remove("swemaddon_birthStamp");
			entity.getPersistentData().remove("swemaddon_memoryDropped");
		}

	}
}
