
package net.gojo.swemaddon.command;

import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.common.util.FakePlayerFactory;
import net.minecraftforge.registries.ForgeRegistries;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Direction;
import net.minecraft.commands.Commands;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;

import net.gojo.swemaddon.procedures.RenameProcedure;
import net.gojo.swemaddon.procedures.SyncProcedure;
import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.data.BrandManager;
import net.gojo.swemaddon.util.HorseHelper;

import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;

import net.gojo.swemaddon.data.DisciplineManager;
import net.gojo.swemaddon.data.VetKeyManager;
import net.gojo.swemaddon.illness.*;

import java.util.List;
import java.util.Map;

@Mod.EventBusSubscriber
public class SWEMCommand {

	private static final String[] VALID_AGES = { "Yearling", "Adolescent", "Adult", "Senior" };
	private static final String[] VALID_PERSONALITIES = { "Gentle", "Stubborn", "Lazy", "Social", "Athletic",
			"Loyal" };

	private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> SUGGEST_DISCIPLINES = (
			context, builder) -> {
		if (SWEMAddonConfig.SPEC.isLoaded()) {
			java.util.List<String> strings = SWEMAddonConfig.DISCIPLINES.get().stream().map(Object::toString).collect(java.util.stream.Collectors.toList());
			return net.minecraft.commands.SharedSuggestionProvider.suggest(strings, builder);
		}
		return com.mojang.brigadier.suggestion.Suggestions.empty();
	};

	private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> SUGGEST_ONLINE_PLAYERS = (
			context, builder) -> {
		return net.minecraft.commands.SharedSuggestionProvider.suggest(context.getSource().getServer().getPlayerNames(), builder);
	};

	private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> SUGGEST_ACCESSIBLE_BRANDS = (
			context, builder) -> {
		try {
			ServerPlayer player = context.getSource().getPlayerOrException();
			BrandManager manager = BrandManager.get(context.getSource().getLevel());
			Map<String, BrandManager.BrandData> brands = manager.getAccessibleBrands(player.getStringUUID());
			return net.minecraft.commands.SharedSuggestionProvider.suggest(brands.values().stream().map(b -> b.name),
					builder);
		} catch (Exception e) {
			return com.mojang.brigadier.suggestion.Suggestions.empty();
		}
	};

	private static final com.mojang.brigadier.suggestion.SuggestionProvider<CommandSourceStack> SUGGEST_ALL_BRANDS = (
			context, builder) -> {
		try {
			BrandManager manager = BrandManager.get(context.getSource().getLevel());
			Map<String, BrandManager.BrandData> brands = manager.getAllBrands();
			return net.minecraft.commands.SharedSuggestionProvider.suggest(brands.values().stream().map(b -> b.name),
					builder);
		} catch (Exception e) {
			return com.mojang.brigadier.suggestion.Suggestions.empty();
		}
	};

	@SubscribeEvent
	public static void registerCommand(RegisterCommandsEvent event) {
		event.getDispatcher().register(Commands.literal("swem")
				.then(Commands.literal("horse")

						.then(Commands.literal("rename")
								.then(Commands.argument("name", StringArgumentType.string()).executes(arguments -> {
									Entity entity = arguments.getSource().getEntity();
									if (entity == null) {
										ServerLevel sl = arguments.getSource().getLevel();
										entity = FakePlayerFactory.getMinecraft(sl);
									}
									RenameProcedure.execute(arguments, entity);
									return 1;
								})))

						.then(Commands.literal("brand")
								.executes(arguments -> executeBrandHorse(arguments.getSource(), null))
								.then(Commands.argument("brandName", StringArgumentType.string())
										.suggests(SUGGEST_ACCESSIBLE_BRANDS)
										.executes(arguments -> executeBrandHorse(arguments.getSource(), StringArgumentType.getString(arguments, "brandName")))))

						.then(Commands.literal("breeding").then(Commands.literal("cycle").executes(arguments -> {
							CommandSourceStack source = arguments.getSource();
							ServerPlayer player = source.getPlayerOrException();
							Entity vehicle = player.getVehicle();
							if (vehicle == null) {
								source.sendFailure(Component.literal("You must be riding a supported horse."));
								return 0;
							}
							var data = vehicle.getPersistentData();
							boolean inHeat = data.getBoolean("swemaddon_isInHeat");
							long timer = data.getLong("swemaddon_heatTimer");
							long cyclePos = timer % 192000L;
							String status = inHeat ? "§cIn Heat" : "§aNormal";
							long ticksRemaining = inHeat ? (48000L - cyclePos) : (192000L - cyclePos);
							long daysRemaining = ticksRemaining / 24000L;

							source.sendSuccess(() -> Component.literal("§6=== Breeding Cycle ==="), false);
							source.sendSuccess(() -> Component.literal("Status: " + status), false);
							source.sendSuccess(() -> Component.literal("Days until change: ~" + daysRemaining), false);
							return 1;
						})))

						.then(Commands.literal("age").requires(src -> src.hasPermission(2))
								.then(Commands.argument("stage", StringArgumentType.word())
										.suggests((context, builder) -> net.minecraft.commands.SharedSuggestionProvider.suggest(VALID_AGES, builder))
										.executes(args -> executeAgeCommand(args.getSource(), StringArgumentType.getString(args, "stage"), "0y", "0m", "0d"))
										.then(Commands.argument("years", StringArgumentType.word())
												.executes(args -> executeAgeCommand(args.getSource(),
														StringArgumentType.getString(args, "stage"),
														StringArgumentType.getString(args, "years"), "0m", "0d"))
												.then(Commands.argument("months", StringArgumentType.word())
														.executes(args -> executeAgeCommand(args.getSource(),
																StringArgumentType.getString(args, "stage"),
																StringArgumentType.getString(args, "years"),
																StringArgumentType.getString(args, "months"), "0d"))
														.then(Commands.argument("days", StringArgumentType.word())
																.executes(args -> executeAgeCommand(args.getSource(),
																		StringArgumentType.getString(args, "stage"),
																		StringArgumentType.getString(args, "years"),
																		StringArgumentType.getString(args, "months"),
																		StringArgumentType.getString(args, "days"))))))))

						.then(Commands.literal("toe").requires(src -> src.hasPermission(2))
								.then(Commands.argument("days", IntegerArgumentType.integer(0, 365))
										.executes(args -> executeToeCommand(args.getSource(), IntegerArgumentType.getInteger(args, "days")))))

						.then(Commands.literal("trigger").requires(src -> src.hasPermission(2))
								.then(Commands.literal("death").executes(arguments -> {
									return executeTriggerDeath(arguments.getSource());
								})))

						.then(Commands.literal("personality").requires(src -> src.hasPermission(2))
								.then(Commands.literal("gentle")
										.executes(args -> executePersonalityCommand(args.getSource(), "Gentle")))
								.then(Commands.literal("stubborn")
										.executes(args -> executePersonalityCommand(args.getSource(), "Stubborn")))
								.then(Commands.literal("lazy")
										.executes(args -> executePersonalityCommand(args.getSource(), "Lazy")))
								.then(Commands.literal("social")
										.executes(args -> executePersonalityCommand(args.getSource(), "Social")))
								.then(Commands.literal("athletic")
										.executes(args -> executePersonalityCommand(args.getSource(), "Athletic")))
								.then(Commands.literal("loyal")
										.executes(args -> executePersonalityCommand(args.getSource(), "Loyal"))))

						.then(Commands.literal("id").requires(src -> src.hasPermission(2))
								.then(Commands.literal("set")
										.then(Commands.argument("newId", IntegerArgumentType.integer(0))
												.executes(args -> executeSetId(args.getSource(), IntegerArgumentType.getInteger(args, "newId"))))))

						.then(Commands.argument("id", IntegerArgumentType.integer(0))
								.then(Commands.literal("teleport").requires(src -> src.hasPermission(2))
										.executes(arguments -> {
											return executeTeleportById(arguments.getSource(),
													IntegerArgumentType.getInteger(arguments, "id"));
										})))

						.then(Commands.literal("cure").requires(src -> src.hasPermission(2)).executes(arguments -> {
							return executeCure(arguments.getSource());
						}))

						.then(Commands.literal("token:immortality").requires(src -> src.hasPermission(2))
								.executes(args -> executeTokenApply(args.getSource(), "swem_addon_immortal", "Immortality Token")))

						.then(Commands.literal("token:eternal_wellness").requires(src -> src.hasPermission(2))
								.executes(args -> executeTokenApply(args.getSource(), "swem_addon_eternal_wellness", "Eternal Wellness Token")))

						.then(Commands.literal("token:temporary_immortality").requires(src -> src.hasPermission(2))
								.executes(args -> executeTokenApply(args.getSource(), "swem_addon_temp_immortal", "Temporary Immortality Token")))

						.then(Commands.literal("remove")
								.then(Commands.literal("token:immortality").requires(src -> src.hasPermission(2))
										.executes(args -> executeTokenRemove(args.getSource(), "swem_addon_immortal", "Immortality Token")))
								.then(Commands.literal("token:eternal_wellness").requires(src -> src.hasPermission(2))
										.executes(args -> executeTokenRemove(args.getSource(), "swem_addon_eternal_wellness", "Eternal Wellness Token")))
								.then(Commands.literal("token:temporary_immortality").requires(src -> src.hasPermission(2))
										.executes(args -> executeTokenRemove(args.getSource(), "swem_addon_temp_immortal", "Temporary Immortality Token")))
							.then(Commands.literal("brand").requires(src -> src.hasPermission(2))
										.executes(args -> executeRemoveBrand(args.getSource()))))
				)

				.then(Commands.literal("brand")
						.then(Commands.literal("create")
								.then(Commands.argument("name", StringArgumentType.string()).executes(arguments -> {
									CommandSourceStack source = arguments.getSource();
									ServerPlayer player = source.getPlayerOrException();
									String name = StringArgumentType.getString(arguments, "name");
									ServerLevel level = source.getLevel();
									BrandManager manager = BrandManager.get(level);

									if (!manager.getBrandsForPlayer(player.getStringUUID()).isEmpty()) {
										source.sendFailure(Component.literal(
												"You already own an active brand! Abandon it first to create a new one."));
										return 0;
									}

									BrandManager.BrandData brand = manager.createBrand(name, player.getStringUUID());
									if (brand == null) {
										source.sendFailure(Component.literal("A brand with that name already exists."));
										return 0;
									}

									if (SWEMAddonConfig.SPEC.isLoaded() && SWEMAddonConfig.ENABLE_BRAND_FEE.get()) {
										try {
											String cmdTemplate = SWEMAddonConfig.BRAND_FEE_COMMAND.get();
											String balCmd = cmdTemplate.replace("%player%", player.getName().getString());
											level.getServer().getCommands().performPrefixedCommand(
													level.getServer().createCommandSourceStack(), balCmd);

											source.sendSuccess(() -> Component.literal("Created brand: " + brand.name + " (ID #"
													+ String.format("%03d", brand.id) + ") — §cFee has been charged."), false);
										} catch (Exception e) {

											net.gojo.swemaddon.SwemAddonMod.LOGGER.warn("Could not execute brand fee command: " + e.getMessage());
											source.sendSuccess(() -> Component.literal("Created brand: " + brand.name + " (ID #"
													+ String.format("%03d", brand.id) + ")"), false);
										}
									} else {
										source.sendSuccess(() -> Component.literal("Created brand: " + brand.name + " (ID #"
												+ String.format("%03d", brand.id) + ")"), false);
									}
									return 1;
								})))

						.then(Commands.literal("list").executes(arguments -> {
							CommandSourceStack source = arguments.getSource();
							ServerLevel level = source.getLevel();
							BrandManager manager = BrandManager.get(level);
							Map<String, BrandManager.BrandData> allBrands = manager.getAllBrands();
							if (allBrands.isEmpty()) {
								source.sendSuccess(() -> Component.literal("No brands have been created yet."), false);
								return 0;
							}
							source.sendSuccess(() -> Component.literal("§6=== All Brands ==="), false);
							java.util.List<BrandManager.BrandData> sortedBrands = new java.util.ArrayList<>(allBrands.values());
							sortedBrands.sort(java.util.Comparator.comparingInt(b -> b.id));
							for (BrandManager.BrandData b : sortedBrands) {

								String ownerName = resolvePlayerName(level, b.ownerUUID);
								String abandonedTag = b.abandoned ? " §c[ABANDONED]" : "";
								source.sendSuccess(
										() -> Component.literal("  #" + String.format("%03d", b.id) + " - " + b.name
												+ " §7(Owner: " + ownerName + ")" + abandonedTag),
										false);
							}
							return 1;
						}))

						.then(Commands.literal("abandon")
								.then(Commands.argument("name", StringArgumentType.string())
										.suggests(SUGGEST_ACCESSIBLE_BRANDS).executes(arguments -> {
											CommandSourceStack source = arguments.getSource();
											ServerPlayer player = source.getPlayerOrException();
											String name = StringArgumentType.getString(arguments, "name");
											ServerLevel level = source.getLevel();
											BrandManager manager = BrandManager.get(level);
											if (manager.abandonBrand(name, player.getStringUUID())) {
												source.sendSuccess(
														() -> Component
																.literal("Brand '" + name + "' has been abandoned. It will show §c[ABANDONED]§r in the brand list."),
														false);
												return 1;
											} else {
												source.sendFailure(
														Component.literal("You don't own a brand with that name (co-owners cannot abandon brands)."));
												return 0;
											}
										})))

						.then(Commands.literal("delete").requires(src -> src.hasPermission(2))
								.then(Commands.argument("name", StringArgumentType.string())
										.suggests(SUGGEST_ALL_BRANDS).executes(arguments -> {
											CommandSourceStack source = arguments.getSource();
											String name = StringArgumentType.getString(arguments, "name");
											ServerLevel level = source.getLevel();
											BrandManager manager = BrandManager.get(level);
											if (manager.deleteBrand(name)) {
												source.sendSuccess(
														() -> Component.literal("Brand '" + name + "' has been deleted."),
														true);
												return 1;
											} else {
												source.sendFailure(Component.literal("No brand found with that name."));
												return 0;
											}
										})))

						.then(Commands.literal("co-owner")
								.then(Commands.literal("add")
										.then(Commands.argument("brand", StringArgumentType.string())
												.suggests(SUGGEST_ACCESSIBLE_BRANDS).then(Commands
														.argument("player", StringArgumentType.string())
														.executes(arguments -> {
															CommandSourceStack source = arguments.getSource();
															ServerPlayer player = source.getPlayerOrException();
															String brandName = StringArgumentType.getString(arguments,
																	"brand");
															String targetName = StringArgumentType.getString(arguments,
																	"player");
															ServerLevel level = source.getLevel();

															ServerPlayer target = level.getServer().getPlayerList()
																	.getPlayerByName(targetName);
															if (target == null) {
																source.sendFailure(Component.literal(
																		"Player '" + targetName
																				+ "' not found online."));
																return 0;
															}

															BrandManager manager = BrandManager.get(level);
															if (manager.addCoOwner(brandName, player.getStringUUID(),
																	target.getStringUUID())) {
																source.sendSuccess(
																		() -> Component.literal("Added " + targetName
																				+ " as co-owner of '" + brandName
																				+ "'."),
																		false);
																return 1;
															}
															source.sendFailure(Component
																	.literal(
																			"Could not add co-owner. Do you own that brand?"));
															return 0;
														}))))
								.then(Commands.literal("remove")
										.then(Commands.argument("brand", StringArgumentType.string())
												.suggests(SUGGEST_ACCESSIBLE_BRANDS).then(Commands
														.argument("player", StringArgumentType.string())
														.executes(arguments -> {
															CommandSourceStack source = arguments.getSource();
															ServerPlayer player = source.getPlayerOrException();
															String brandName = StringArgumentType.getString(arguments,
																	"brand");
															String targetName = StringArgumentType.getString(arguments,
																	"player");
															ServerLevel level = source.getLevel();

															ServerPlayer target = level.getServer().getPlayerList()
																	.getPlayerByName(targetName);
															if (target == null) {
																source.sendFailure(Component.literal(
																		"Player '" + targetName
																				+ "' not found online."));
																return 0;
															}

															BrandManager manager = BrandManager.get(level);
															if (manager.removeCoOwner(brandName, player.getStringUUID(),
																	target.getStringUUID())) {
																source.sendSuccess(
																		() -> Component.literal("Removed " + targetName
																				+ " from co-owners of '" + brandName
																				+ "'."),
																		false);
																return 1;
															}
															source.sendFailure(Component.literal(
																	"Could not remove co-owner. Do you own that brand?"));
															return 0;
														})))))));

		event.getDispatcher().register(Commands.literal("swem")

				.then(Commands.literal("discipline")
						.then(Commands.literal("assign").requires(src -> src.hasPermission(2))
								.then(Commands.argument("user", StringArgumentType.string())
										.suggests(SUGGEST_ONLINE_PLAYERS)
										.then(Commands.argument("discipline", StringArgumentType.greedyString())
												.suggests(SUGGEST_DISCIPLINES)
												.executes(args -> executeDisciplineAssign(args.getSource(),
														StringArgumentType.getString(args, "user"),
														StringArgumentType.getString(args, "discipline"))))))
						.then(Commands.literal("remove").requires(src -> src.hasPermission(2))
								.then(Commands.argument("user", StringArgumentType.string())
										.suggests(SUGGEST_ONLINE_PLAYERS)
										.then(Commands.argument("discipline", StringArgumentType.greedyString())
												.suggests(SUGGEST_DISCIPLINES)
												.executes(args -> executeDisciplineRemove(args.getSource(),
														StringArgumentType.getString(args, "user"),
														StringArgumentType.getString(args, "discipline"))))))
						.then(Commands.literal("list")
								.then(Commands.argument("user", StringArgumentType.string())
										.suggests(SUGGEST_ONLINE_PLAYERS)
										.executes(args -> executeDisciplineList(args.getSource(),
												StringArgumentType.getString(args, "user"))))))

				.then(buildVetNode("vet"))
				.then(buildVetNode("hv")));
	}

	private static LiteralArgumentBuilder<CommandSourceStack> buildVetNode(String name) {
		return Commands.literal(name)

				.then(Commands.literal("key")
						.then(Commands.literal("generate").requires(src -> src.hasPermission(2))
								.executes(args -> executeVetKeyGenerate(args.getSource())))
						.then(Commands.literal("redeem")
								.then(Commands.argument("key", StringArgumentType.string())
										.executes(args -> executeVetKeyRedeem(args.getSource(), StringArgumentType.getString(args, "key")))))
						.then(Commands.literal("grant").requires(src -> src.hasPermission(2))
								.then(Commands.argument("player", StringArgumentType.string())
										.suggests(SUGGEST_ONLINE_PLAYERS)
										.executes(args -> executeVetKeyGrant(args.getSource(), StringArgumentType.getString(args, "player")))))
						.then(Commands.literal("assign").requires(src -> src.hasPermission(2))
								.then(Commands.argument("player", StringArgumentType.string())
										.suggests(SUGGEST_ONLINE_PLAYERS)
										.executes(args -> executeVetKeyGrant(args.getSource(), StringArgumentType.getString(args, "player")))
										.then(Commands.literal("swem:vet")
												.executes(args -> executeVetKeyGrant(args.getSource(), StringArgumentType.getString(args, "player"))))))
						.then(Commands.literal("revoke").requires(src -> src.hasPermission(2))
								.then(Commands.argument("player", StringArgumentType.string())
										.suggests(SUGGEST_ONLINE_PLAYERS)
										.executes(args -> executeVetKeyRevoke(args.getSource(), StringArgumentType.getString(args, "player")))))
						.then(Commands.literal("remove").requires(src -> src.hasPermission(2))
								.then(Commands.argument("player", StringArgumentType.string())
										.suggests(SUGGEST_ONLINE_PLAYERS)
										.executes(args -> executeVetKeyRevoke(args.getSource(), StringArgumentType.getString(args, "player")))
										.then(Commands.literal("swem:vet")
												.executes(args -> executeVetKeyRevoke(args.getSource(), StringArgumentType.getString(args, "player")))))))

				.then(Commands.literal("diagnose").executes(args -> executeDiagnose(args.getSource())))

				.then(Commands.literal("surgery")
						.then(Commands.literal("bone")
								.executes(args -> executeSurgery(args.getSource(), "bone")))
						.then(Commands.literal("kissing_spine")
								.executes(args -> executeSurgery(args.getSource(), "kissing_spine")))
						.then(Commands.literal("spine")
								.executes(args -> executeSurgery(args.getSource(), "kissing_spine")))
						.then(Commands.literal("cataracts")
								.executes(args -> executeSurgery(args.getSource(), "cataracts")))
						.then(Commands.literal("botulism")
								.executes(args -> executeSurgery(args.getSource(), "botulism"))))

				.then(Commands.literal("inject").executes(args -> executeInject(args.getSource())))

				.then(Commands.literal("vaccine")
						.then(Commands.literal("tetanus")
								.executes(args -> executeVaccineGive(args.getSource(), "Tetanus")))
						.then(Commands.literal("west_nile")
								.executes(args -> executeVaccineGive(args.getSource(), "West Nile")))
						.then(Commands.literal("botulism")
								.executes(args -> executeVaccineGive(args.getSource(), "Botulism")))
						.then(Commands.literal("influenza")
								.executes(args -> executeVaccineGive(args.getSource(), "Influenza")))
						.then(Commands.literal("strangles")
								.executes(args -> executeVaccineGive(args.getSource(), "Strangles")))
						.then(Commands.literal("ehv")
								.executes(args -> executeVaccineGive(args.getSource(), "EHV")))
						.then(Commands.literal("ALL")
								.executes(args -> executeVaccineGiveAll(args.getSource()))))

				.then(Commands.literal("shoe")
						.then(Commands.literal("racing_plates")
								.executes(args -> executeShoeGive(args.getSource(), "racing_plates")))
						.then(Commands.literal("keg_horseshoes")
								.executes(args -> executeShoeGive(args.getSource(), "keg_horseshoes")))
						.then(Commands.literal("egg_bar_shoes")
								.executes(args -> executeShoeGive(args.getSource(), "egg_bar_shoes")))
						.then(Commands.literal("heart_bar_shoes")
								.executes(args -> executeShoeGive(args.getSource(), "heart_bar_shoes"))))

				.then(Commands.literal("infect")
						.then(Commands.argument("disease", StringArgumentType.string())
								.executes(args -> executeInfect(args.getSource(),
										StringArgumentType.getString(args, "disease")))));
	}

	private static int executeVetKeyGenerate(CommandSourceStack source) {
		VetKeyManager manager = VetKeyManager.get(source.getLevel());
		String code = manager.generateKey();
		source.sendSuccess(() -> Component.literal("§aGenerated Vet Key: §e" + code + " §a(Redeem with /swem vet key redeem " + code + ")"), true);
		return 1;
	}

	private static int executeVetKeyRedeem(CommandSourceStack source, String key) {
		if (!(source.getEntity() instanceof ServerPlayer player)) {
			source.sendFailure(Component.literal("Only players can redeem vet keys."));
			return 0;
		}
		VetKeyManager manager = VetKeyManager.get(source.getLevel());
		if (manager.hasVetKey(player.getStringUUID())) {
			source.sendFailure(Component.literal("§eYou already have vet permissions!"));
			return 0;
		}
		if (manager.redeemKey(player.getStringUUID(), key)) {
			source.sendSuccess(() -> Component.literal("§aSuccessfully redeemed Vet Key! You now have vet permissions."), true);
			return 1;
		} else {
			source.sendFailure(Component.literal("§cInvalid or already-redeemed Vet Key."));
			return 0;
		}
	}

	private static int executeVetKeyGrant(CommandSourceStack source, String targetName) {
		ServerPlayer target = source.getLevel().getServer().getPlayerList().getPlayerByName(targetName);
		if (target == null) {
			source.sendFailure(Component.literal("Player '" + targetName + "' not found online."));
			return 0;
		}
		VetKeyManager manager = VetKeyManager.get(source.getLevel());
		manager.grantVetKey(target.getStringUUID());
		source.sendSuccess(() -> Component.literal("§aGranted vet key to " + targetName + "."), true);
		return 1;
	}

	private static int executeVetKeyRevoke(CommandSourceStack source, String targetName) {
		ServerPlayer target = source.getLevel().getServer().getPlayerList().getPlayerByName(targetName);
		if (target == null) {
			source.sendFailure(Component.literal("Player '" + targetName + "' not found online."));
			return 0;
		}
		VetKeyManager manager = VetKeyManager.get(source.getLevel());
		if (manager.revokeVetKey(target.getStringUUID())) {
			source.sendSuccess(() -> Component.literal("§cRevoked vet key from " + targetName + "."), true);
			return 1;
		}
		source.sendFailure(Component.literal(targetName + " does not have the vet key."));
		return 0;
	}

	private static int executeTokenApply(CommandSourceStack source, String nbtKey, String tokenName) {
		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		if (horse.getPersistentData().getBoolean(nbtKey)) {
			source.sendFailure(Component.literal("This horse already has the " + tokenName + "."));
			return 0;
		}

		horse.getPersistentData().putBoolean(nbtKey, true);

		if ("swem_addon_eternal_wellness".equals(nbtKey)) {
			IllnessHelper.clearIllnesses(horse);
			horse.getPersistentData().putString("illness", "N/A");
			horse.getPersistentData().putString("symptoms", "Healthy");
		}

		if ("swem_addon_temp_immortal".equals(nbtKey)) {
			horse.getPersistentData().putString("swemaddon_tempImmortalOwner",
					net.gojo.swemaddon.util.HorseHelper.getOwnerUUIDString(horse));
		}

		SyncProcedure.execute(horse);
		source.sendSuccess(() -> Component.literal("§a" + tokenName + " applied to horse."), true);
		return 1;
	}

	private static int executeTokenRemove(CommandSourceStack source, String nbtKey, String tokenName) {
		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		if (!horse.getPersistentData().getBoolean(nbtKey)) {
			source.sendFailure(Component.literal("This horse does not have the " + tokenName + "."));
			return 0;
		}

		horse.getPersistentData().putBoolean(nbtKey, false);
		if ("swem_addon_temp_immortal".equals(nbtKey)) {
			horse.getPersistentData().remove("swemaddon_tempImmortalOwner");
		}
		SyncProcedure.execute(horse);
		source.sendSuccess(() -> Component.literal("§c" + tokenName + " removed from horse."), true);
		return 1;
	}

	private static int executeAgeCommand(CommandSourceStack source, String age, String yStr, String mStr, String dStr) {

		String normalizedAge = null;
		for (String valid : VALID_AGES) {
			if (valid.equalsIgnoreCase(age)) {
				normalizedAge = valid;
				break;
			}
		}

		if (normalizedAge == null) {
			source.sendFailure(Component.literal("Invalid age. Valid ages: Yearling, Adolescent, Adult, Senior"));
			return 0;
		}

		int y = 0, m = 0, d = 0;
		try {
			if (yStr != null) y = Integer.parseInt(yStr.toLowerCase().replaceAll("[ymd]$", ""));
			if (mStr != null) m = Integer.parseInt(mStr.toLowerCase().replaceAll("[ymd]$", ""));
			if (dStr != null) d = Integer.parseInt(dStr.toLowerCase().replaceAll("[ymd]$", ""));
		} catch (Exception e) {
			source.sendFailure(Component.literal("Invalid format for years/months/days. Example: 10y 8m 4d or 10 8 4"));
			return 0;
		}

		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		if (SWEMAddonConfig.SPEC.isLoaded()) {
			boolean irlMode = net.gojo.swemaddon.util.TimeHelper.isIrlMode();
			long totalDays = 0;

			if (y == 0 && m == 0 && d == 0) {

				long yearlingDays = SWEMAddonConfig.YEARLING_TIME.get();
				long adolescentDays = SWEMAddonConfig.ADOLESCENT_TIME.get();
				long adultDays = SWEMAddonConfig.ADULT_TIME.get();

				switch (normalizedAge) {
					case "Yearling":    totalDays = 0; break;
					case "Adolescent":  totalDays = yearlingDays; break;
					case "Adult":       totalDays = yearlingDays + adolescentDays; break;
					case "Senior":      totalDays = yearlingDays + adolescentDays + adultDays; break;
					default:            totalDays = 0;
				}
			} else {

				int daysPerDay = SWEMAddonConfig.DAYS_PER_DAY.get();
				int daysPerMonth = SWEMAddonConfig.DAYS_PER_MONTH.get();
				int daysPerYear = SWEMAddonConfig.DAYS_PER_YEAR.get();
				totalDays = (y * (long)daysPerYear) + (m * (long)daysPerMonth) + (d * (long)daysPerDay);
			}

			if (irlMode) {
				long offset = totalDays * 86400000L;
				horse.getPersistentData().putLong("swemaddon_birthStamp", System.currentTimeMillis() - offset);
			} else {
				long timer = totalDays * 24000L;
				horse.getPersistentData().putLong("ageTimer", timer);
			}
		}

		SyncProcedure.execute(horse);
		final String finalAge = normalizedAge;
		final int finalY = y;
		final int finalM = m;
		final int finalD = d;
		source.sendSuccess(() -> Component.literal("Horse age set! Stage: " + finalAge + " Time elapsed: " + finalY + "y " + finalM + "m " + finalD + "d"), true);
		return 1;
	}

	private static int executeToeCommand(CommandSourceStack source, int days) {
		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		var data = horse.getPersistentData();
		if (net.gojo.swemaddon.util.TimeHelper.isIrlMode()) {
			long offset = days * 86400000L;
			data.putLong(net.gojo.swemaddon.handler.grooming.FarrierHandler.TAG_LAST_TRIM_STAMP, System.currentTimeMillis() - offset);
		} else {
			data.putLong(net.gojo.swemaddon.handler.grooming.FarrierHandler.TAG_TOE_LENGTH, days * 24000L);
		}

		SyncProcedure.execute(horse);
		source.sendSuccess(() -> Component.literal("§aHorse toe length set to " + days + " days."), true);
		return 1;
	}

	private static int executeTriggerDeath(CommandSourceStack source) {
		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		if (horse.getPersistentData().getBoolean("swem_addon_immortal")) {
			horse.getPersistentData().putBoolean("swem_addon_immortal", false);
			source.sendSuccess(() -> Component.literal("§eImmortality Token removed."), false);
		}

		if (horse.getPersistentData().getBoolean("swem_addon_temp_immortal")) {
			horse.getPersistentData().putBoolean("swem_addon_temp_immortal", false);
			source.sendSuccess(() -> Component.literal("§eTemporary Immortality Token removed."), false);
		}

		horse.getPersistentData().putString("age", "Senior");
		SyncProcedure.execute(horse);

		if (horse instanceof net.minecraft.world.entity.LivingEntity livingEntity) {
			livingEntity.setHealth(0);
			livingEntity.kill();
		} else {
			horse.discard();
		}

		source.sendSuccess(() -> Component.literal("§aHorse has been killed."), true);
		return 1;
	}

	private static int executePersonalityCommand(CommandSourceStack source, String personality) {

		String normalizedPersonality = null;
		for (String valid : VALID_PERSONALITIES) {
			if (valid.equalsIgnoreCase(personality)) {
				normalizedPersonality = valid;
				break;
			}
		}

		if (normalizedPersonality == null) {
			source.sendFailure(
					Component.literal("Invalid personality. Valid: Gentle, Stubborn, Lazy, Social, Athletic, Loyal"));
			return 0;
		}

		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		horse.getPersistentData().putString("personality", normalizedPersonality);
		SyncProcedure.execute(horse);
		final String finalPersonality = normalizedPersonality;
		source.sendSuccess(() -> Component.literal("Horse personality set to: " + finalPersonality), true);
		return 1;
	}

	public static final java.util.concurrent.ConcurrentHashMap<Integer, java.util.UUID> HORSE_ID_INDEX
			= new java.util.concurrent.ConcurrentHashMap<>();

	private static int executeTeleportById(CommandSourceStack source, int targetId) {
		if (!(source.getEntity() instanceof ServerPlayer player)) {
			source.sendFailure(Component.literal("This command can only be used by players."));
			return 0;
		}

		ServerLevel level = source.getLevel();

		java.util.UUID cachedUUID = HORSE_ID_INDEX.get(targetId);
		if (cachedUUID != null) {
			Entity cached = level.getEntity(cachedUUID);
			if (cached != null && HorseHelper.isSupportedHorse(cached)) {
				player.teleportTo(level, cached.getX(), cached.getY(), cached.getZ(),
						player.getYRot(), player.getXRot());
				source.sendSuccess(() -> Component.literal("Teleported to horse #" + String.format("%04d", targetId)),
						true);
				return 1;
			}

			HORSE_ID_INDEX.remove(targetId);
		}

		for (Entity entity : level.getAllEntities()) {
			if (!HorseHelper.isSupportedHorse(entity))
				continue;

			int horseId = entity.getPersistentData().getInt("swem_addon_id");
			if (horseId == targetId) {

				HORSE_ID_INDEX.put(horseId, entity.getUUID());
				player.teleportTo(level, entity.getX(), entity.getY(), entity.getZ(),
						player.getYRot(), player.getXRot());
				source.sendSuccess(() -> Component.literal("Teleported to horse #" + String.format("%04d", targetId)),
						true);
				return 1;
			}
		}

		source.sendFailure(Component.literal("No horse found with ID #" + String.format("%04d", targetId)));
		return 0;
	}

	private static int executeSetId(CommandSourceStack source, int newId) {
		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		horse.getPersistentData().putInt("swem_addon_id", newId);
		SyncProcedure.execute(horse);
		source.sendSuccess(() -> Component.literal("§aHorse ID manually set to #" + String.format("%04d", newId)), true);
		return 1;
	}

	private static int executeCure(CommandSourceStack source) {
		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		IllnessHelper.clearIllnesses(horse);

		horse.getPersistentData().putString("illness", "N/A");
		horse.getPersistentData().putString("symptoms", "Happy");

		SyncProcedure.execute(horse);
		source.sendSuccess(() -> Component.literal("Horse cured! All illnesses cleared."), true);
		return 1;
	}

	private static boolean hasVetPermission(CommandSourceStack source) {
		if (source.hasPermission(2))
			return true;
		try {
			ServerPlayer player = source.getPlayerOrException();
			VetKeyManager manager = VetKeyManager.get(source.getLevel());
			return manager.hasVetKey(player.getStringUUID());
		} catch (Exception e) {
			return false;
		}
	}

	private static int executeDiagnose(CommandSourceStack source) {
		if (!hasVetPermission(source)) {
			source.sendFailure(Component.literal("§cYou need the vet key to use this command."));
			return 0;
		}

		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
		if (illnesses.isEmpty()) {
			source.sendSuccess(() -> Component.literal("§aThis horse is healthy! No illnesses detected."), false);
			return 1;
		}

		StringBuilder diagnosed = new StringBuilder();
		boolean anyNew = false;
		for (IllnessInstance illness : illnesses) {
			if (!illness.isDiagnosed()) {
				illness.setDiagnosed(true);
				anyNew = true;
			}
			if (diagnosed.length() > 0)
				diagnosed.append(", ");
			diagnosed.append(illness.getType().getDisplayName());
		}
		IllnessHelper.setIllnesses(horse, illnesses);

		String horseName = horse.hasCustomName() ? horse.getCustomName().getString() : "Horse";
		if (anyNew) {
			source.sendSuccess(() -> Component.literal("§6" + horseName + " was diagnosed with: §c" + diagnosed),
					false);
		} else {
			source.sendSuccess(
					() -> Component.literal("§6" + horseName + " has: §c" + diagnosed + " §6(already diagnosed)"),
					false);
		}

		SyncProcedure.execute(horse);
		return 1;
	}

	private static int executeSurgery(CommandSourceStack source, String surgeryType) {
		if (!hasVetPermission(source)) {
			source.sendFailure(Component.literal("§cYou need the vet key to use this command."));
			return 0;
		}

		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
		boolean curedAny = false;
		boolean needsRecovery = false;

		switch (surgeryType.toLowerCase()) {
			case "bone":
				curedAny |= illnesses.removeIf(i -> i.getType() == IllnessType.FRACTURED_BONE);
				curedAny |= illnesses.removeIf(i -> i.getType() == IllnessType.BROKEN_BONE);
				needsRecovery = curedAny;
				break;
			case "kissing_spine":
			case "spine":
				curedAny = illnesses.removeIf(i -> i.getType() == IllnessType.KISSING_SPINE);
				needsRecovery = curedAny;
				break;
			case "cataracts":
				curedAny = illnesses.removeIf(i -> i.getType() == IllnessType.CATARACTS);
				break;
			case "botulism":
				curedAny = illnesses.removeIf(i -> i.getType() == IllnessType.BOTULISM);
				break;
		}

		if (curedAny) {
			IllnessHelper.setIllnesses(horse, illnesses);
			if (needsRecovery && !IllnessHelper.hasIllness(horse, IllnessType.RECOVERING_FROM_SURGERY)) {
				IllnessHelper.addIllness(horse, IllnessType.RECOVERING_FROM_SURGERY);
			}
			SyncProcedure.execute(horse);
			final boolean recovery = needsRecovery;
			source.sendSuccess(() -> Component.literal(recovery
					? "§aSurgery successful. The horse is now Recovering from Surgery; give pain relief + an ice pack daily for 3 days."
					: "§aSurgery successful! The condition has been treated."), true);
			return 1;
		} else {
			source.sendFailure(Component
					.literal("§cThis horse does not have a condition that requires " + surgeryType + " surgery."));
			return 0;
		}
	}

	private static int executeInject(CommandSourceStack source) {
		if (!hasVetPermission(source)) {
			source.sendFailure(Component.literal("§cYou need the vet key to use this command."));
			return 0;
		}

		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
		boolean injectedAny = false;

		long injectionTick = horse.level().getGameTime();
		for (IllnessInstance illness : illnesses) {
			if (illness.getType() == IllnessType.KISSING_SPINE
					|| illness.getType() == IllnessType.ARTHRITIS
					|| illness.getType() == IllnessType.NAVICULAR) {

				if (illness.getType().getTreatmentType() == TreatmentType.PAIN_RELIEF_AND_INJECTION)
					illness.applyTreatmentDay(injectionTick);
				illness.hideSymptoms(7);
				injectedAny = true;
			}
		}

		if (injectedAny) {
			IllnessHelper.setIllnesses(horse, illnesses);
			SyncProcedure.execute(horse);
			source.sendSuccess(() -> Component.literal("§aInjection administered. Symptoms hidden for 7 days."), true);
			return 1;
		} else {
			source.sendFailure(Component.literal("§cThis horse doesn't have Kissing Spine, Arthritis, or Navicular."));
			return 0;
		}
	}

	private static int executeVaccineGive(CommandSourceStack source, String diseaseName) {
		if (!hasVetPermission(source)) {
			source.sendFailure(Component.literal("§cYou need the vet key to use this command."));
			return 0;
		}

		try {
			ServerPlayer player = source.getPlayerOrException();
			net.minecraft.world.item.ItemStack vaccine = new net.minecraft.world.item.ItemStack(
					net.gojo.swemaddon.init.SwemAddonItems.VACCINE.get());
			vaccine.setHoverName(Component.literal(diseaseName + " Vaccine"));

			vaccine.getOrCreateTag().putString("swemaddon_vaccine_for", diseaseName);

			if (!player.getInventory().add(vaccine)) {
				player.drop(vaccine, false);
			}
			source.sendSuccess(
					() -> Component
							.literal("§aGave " + diseaseName + " Vaccine to " + player.getName().getString() + "."),
					true);
			return 1;
		} catch (Exception e) {
			source.sendFailure(Component.literal("This command can only be used by players."));
			return 0;
		}
	}

	private static int executeVaccineGiveAll(CommandSourceStack source) {
		if (!hasVetPermission(source)) {
			source.sendFailure(Component.literal("§cYou need the vet key to use this command."));
			return 0;
		}

		try {
			ServerPlayer player = source.getPlayerOrException();
			String[] vaccines = { "Tetanus", "West Nile", "Botulism", "Influenza", "Strangles", "EHV" };

			for (String diseaseName : vaccines) {
				net.minecraft.world.item.ItemStack vaccine = new net.minecraft.world.item.ItemStack(
						net.gojo.swemaddon.init.SwemAddonItems.VACCINE.get());
				vaccine.setHoverName(Component.literal(diseaseName + " Vaccine"));
				vaccine.getOrCreateTag().putString("swemaddon_vaccine_for", diseaseName);

				if (!player.getInventory().add(vaccine)) {
					player.drop(vaccine, false);
				}
			}

			source.sendSuccess(
					() -> Component.literal("§aGave ALL vaccine types to " + player.getName().getString() + "."),
					true);
			return 1;
		} catch (Exception e) {
			source.sendFailure(Component.literal("This command can only be used by players."));
			return 0;
		}
	}

	private static int executeShoeGive(CommandSourceStack source, String shoeId) {
		if (!hasVetPermission(source)) {
			source.sendFailure(Component.literal("§cYou need the vet key to use this command."));
			return 0;
		}

		try {
			ServerPlayer player = source.getPlayerOrException();
			net.gojo.swemaddon.illness.ShoeType shoe = net.gojo.swemaddon.illness.ShoeType.fromId(shoeId);
			if (shoe == net.gojo.swemaddon.illness.ShoeType.NONE) {
				source.sendFailure(Component.literal("§cUnknown shoe type: " + shoeId));
				return 0;
			}
			net.minecraft.world.item.ItemStack shoeStack = new net.minecraft.world.item.ItemStack(
					net.gojo.swemaddon.init.SwemAddonItems.HORSE_SHOE.get());
			shoeStack.setHoverName(Component.literal(shoe.getDisplayName()));

			shoeStack.getOrCreateTag().putString("swemaddon_shoe_type", shoe.getId());

			if (!player.getInventory().add(shoeStack)) {
				player.drop(shoeStack, false);
			}
			source.sendSuccess(
					() -> Component.literal("§aGave " + shoe.getDisplayName() + " to "
							+ player.getName().getString() + "."),
					true);
			return 1;
		} catch (Exception e) {
			source.sendFailure(Component.literal("This command can only be used by players."));
			return 0;
		}
	}

	private static int executeInfect(CommandSourceStack source, String diseaseName) {
		if (!hasVetPermission(source)) {
			source.sendFailure(Component.literal("§cYou need the vet key to use this command."));
			return 0;
		}

		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}

		IllnessType type = IllnessType.fromName(diseaseName);
		if (type == null) {
			source.sendFailure(Component.literal("§cUnknown disease: " + diseaseName
					+ ". Use the enum name or display name (e.g., 'colic', 'broken_bone')."));
			return 0;
		}

		if (IllnessHelper.hasIllness(horse, type)) {
			source.sendFailure(Component.literal("§cThis horse already has " + type.getDisplayName() + "."));
			return 0;
		}

		IllnessHelper.addIllness(horse, type);
		SyncProcedure.execute(horse);
		source.sendSuccess(() -> Component.literal("§cInfected horse with " + type.getDisplayName() + "."), true);
		return 1;
	}

	private static String resolvePlayerName(ServerLevel level, String uuid) {
		try {
			var profile = level.getServer().getProfileCache();
			if (profile != null) {
				var optional = profile.get(java.util.UUID.fromString(uuid));
				if (optional.isPresent()) {
					return optional.get().getName();
				}
			}
		} catch (Exception ignored) {
		}
		return uuid.substring(0, 8) + "...";
	}

	private static String getPlayerUUID(ServerLevel level, String playerName) {
		try {
			var profileCache = level.getServer().getProfileCache();
			if (profileCache != null) {
				var opt = profileCache.get(playerName);
				if (opt.isPresent()) {
					return opt.get().getId().toString();
				}
			}
		} catch (Exception e) {}
		return null;
	}

	private static int executeDisciplineAssign(CommandSourceStack source, String userName, String disciplineInput) {
		String uuid = getPlayerUUID(source.getLevel(), userName);
		if (uuid == null) {
			source.sendFailure(Component.literal("Player not found: " + userName));
			return 0;
		}

		String discipline = disciplineInput.trim().toLowerCase();
		boolean valid = false;
		if (SWEMAddonConfig.SPEC.isLoaded()) {
			for (String d : SWEMAddonConfig.DISCIPLINES.get()) {
				if (d.toLowerCase().equals(discipline)) {
					valid = true;
					discipline = d;
					break;
				}
			}
		}

		if (!valid) {
			source.sendFailure(Component.literal("Invalid discipline: " + disciplineInput + ". Valid options are in the config."));
			return 0;
		}

		DisciplineManager manager = DisciplineManager.get(source.getLevel());
		if (manager.addDiscipline(uuid, discipline)) {
			final String finalDisc = discipline;
			source.sendSuccess(() -> Component.literal("§aAssigned discipline '" + finalDisc + "' to " + userName + "."), true);
			return 1;
		} else {
			source.sendFailure(Component.literal(userName + " already has the discipline '" + disciplineInput + "'."));
			return 0;
		}
	}

	private static int executeDisciplineRemove(CommandSourceStack source, String userName, String disciplineInput) {
		String uuid = getPlayerUUID(source.getLevel(), userName);
		if (uuid == null) {
			source.sendFailure(Component.literal("Player not found: " + userName));
			return 0;
		}

		String discipline = disciplineInput.trim().toLowerCase();

		DisciplineManager manager = DisciplineManager.get(source.getLevel());
		if (manager.removeDiscipline(uuid, discipline)) {
			source.sendSuccess(() -> Component.literal("§cRemoved discipline '" + disciplineInput + "' from " + userName + "."), true);
			return 1;
		} else {
			source.sendFailure(Component.literal(userName + " does not have the discipline '" + disciplineInput + "'."));
			return 0;
		}
	}

	private static int executeDisciplineList(CommandSourceStack source, String userName) {
		String uuid = getPlayerUUID(source.getLevel(), userName);
		if (uuid == null) {
			source.sendFailure(Component.literal("Player not found: " + userName));
			return 0;
		}

		DisciplineManager manager = DisciplineManager.get(source.getLevel());
		java.util.Set<String> disciplines = manager.getDisciplines(uuid);

		if (disciplines.isEmpty()) {
			source.sendSuccess(() -> Component.literal("§e" + userName + " does not have any disciplines."), false);
			return 1;
		}

		source.sendSuccess(() -> Component.literal("§6=== " + userName + "'s Disciplines ==="), false);
		for (String d : disciplines) {
			source.sendSuccess(() -> Component.literal("§7- §a" + d), false);
		}
		return 1;
	}

	private static int executeBrandHorse(CommandSourceStack source, String specifiedBrandName) {
		try {
			ServerPlayer player = source.getPlayerOrException();
			Entity vehicle = player.getVehicle();
			if (vehicle == null || !HorseHelper.isSupportedHorse(vehicle)) {
				source.sendFailure(Component.literal("You must be riding a supported horse to brand it."));
				return 0;
			}
			if (!vehicle.getPersistentData().getString("swemaddon_brand").isEmpty()) {
				source.sendFailure(Component.literal("§cThis horse has already been branded and cannot be rebranded."));
				return 0;
			}

			ServerLevel level = source.getLevel();
			BrandManager manager = BrandManager.get(level);
			Map<String, BrandManager.BrandData> accessibleBrands = manager.getAccessibleBrands(player.getStringUUID());

			if (accessibleBrands.isEmpty()) {
				source.sendFailure(Component.literal("You don't own or co-own any brands. Create one with /swem brand create <name>"));
				return 0;
			}

			BrandManager.BrandData brandToApply = null;

			if (specifiedBrandName != null) {
				brandToApply = accessibleBrands.get(specifiedBrandName.toLowerCase());
				if (brandToApply == null) {
					source.sendFailure(Component.literal("You don't own or co-own a brand named '" + specifiedBrandName + "'."));
					return 0;
				}
			} else {

				if (accessibleBrands.size() == 1) {
					brandToApply = accessibleBrands.values().iterator().next();
				} else {

					for (BrandManager.BrandData b : accessibleBrands.values()) {
						if (b.ownerUUID.equals(player.getStringUUID())) {
							brandToApply = b;
							break;
						}
					}
					if (brandToApply == null) {
						brandToApply = accessibleBrands.values().iterator().next();
					}
				}
			}

			vehicle.getPersistentData().putString("swemaddon_brand",
					brandToApply.name + " #" + String.format("%03d", brandToApply.id));

			final String finalBrandName = brandToApply.name;
			final int finalBrandId = brandToApply.id;
			source.sendSuccess(() -> Component.literal(
					"Branded horse with: " + finalBrandName + " #" + String.format("%03d", finalBrandId)),
					false);

			SyncProcedure.execute(vehicle);
			return 1;
		} catch (Exception e) {
			return 0;
		}
	}

	private static int executeRemoveBrand(CommandSourceStack source) {
		Entity horse = getTargetHorse(source);
		if (horse == null) {
			source.sendFailure(Component.literal("You must be looking at or riding a supported horse."));
			return 0;
		}
		BrandManager.clearHorseBrand(horse);
		SyncProcedure.execute(horse);
		source.sendSuccess(() -> Component.literal("§aBrand removed from horse."), true);
		return 1;
	}

	private static Entity getTargetHorse(CommandSourceStack source) {
		Entity sourceEntity = source.getEntity();
		if (sourceEntity == null)
			return null;

		if (sourceEntity.getVehicle() != null) {
			Entity vehicle = sourceEntity.getVehicle();
			if (HorseHelper.isSupportedHorse(vehicle)) {
				return vehicle;
			}
		}

		if (sourceEntity instanceof Player player) {

			double reach = 5.0;
			net.minecraft.world.phys.Vec3 eyePos = player.getEyePosition();
			net.minecraft.world.phys.Vec3 lookVec = player.getLookAngle();
			net.minecraft.world.phys.Vec3 endPos = eyePos.add(lookVec.scale(reach));

			net.minecraft.world.phys.AABB searchBox = player.getBoundingBox().expandTowards(lookVec.scale(reach))
					.inflate(1.0);

			for (Entity entity : player.level().getEntities(player, searchBox)) {
				if (!HorseHelper.isSupportedHorse(entity))
					continue;

				net.minecraft.world.phys.AABB entityBox = entity.getBoundingBox().inflate(0.3);
				if (entityBox.clip(eyePos, endPos).isPresent()) {
					return entity;
				}
			}
		}

		return null;
	}
}
