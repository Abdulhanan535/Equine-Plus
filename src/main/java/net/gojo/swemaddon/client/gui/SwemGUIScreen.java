package net.gojo.swemaddon.client.gui;

import net.minecraft.world.level.Level;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.GuiGraphics;

import net.gojo.swemaddon.world.inventory.SwemGUIMenu;
import net.gojo.swemaddon.procedures.SymptomsProcedure;
import net.gojo.swemaddon.procedures.PersonalityProcedure;
import net.gojo.swemaddon.procedures.IllnessProcedure;
import net.gojo.swemaddon.procedures.GetIDProcedure;
import net.gojo.swemaddon.procedures.AgeProcedure;
import net.gojo.swemaddon.SWEMAddonConfig;
import net.gojo.swemaddon.SwemAddonMod;
import net.gojo.swemaddon.illness.IllnessHelper;
import net.gojo.swemaddon.illness.IllnessInstance;
import net.gojo.swemaddon.illness.IllnessType;
import net.gojo.swemaddon.illness.ShoeType;
import net.gojo.swemaddon.handler.grooming.FarrierHandler;
import net.gojo.swemaddon.network.HorseGuiMessage;
import net.gojo.swemaddon.util.GroomingPoints;
import net.gojo.swemaddon.util.HorseHelper;

import com.mojang.blaze3d.systems.RenderSystem;

import java.util.List;
import java.util.ArrayList;

public class SwemGUIScreen extends AbstractContainerScreen<SwemGUIMenu> {
    private final Level world;
    private final Player entity;
    private final SwemGUIMenu menu;

    private static final ResourceLocation TEXTURE = new ResourceLocation("swem_addon:textures/screens/swem_screen.png");
    private static final ResourceLocation ICON_NAME = new ResourceLocation("swem_addon", "textures/gui/icons/icon_name.png");
    private static final ResourceLocation ICON_ID = new ResourceLocation("swem_addon", "textures/gui/icons/icon_id.png");
    private static final ResourceLocation ICON_SHOE = new ResourceLocation("swem_addon", "textures/gui/icons/icon_shoe.png");
    private static final ResourceLocation ICON_AGE = new ResourceLocation("swem_addon", "textures/gui/icons/icon_age.png");
    private static final ResourceLocation ICON_HEALTH = new ResourceLocation("swem_addon", "textures/gui/icons/icon_health.png");
    private static final ResourceLocation ICON_TOKENS = new ResourceLocation("swem_addon", "textures/gui/icons/icon_tokens.png");

    private static final int PANEL_W = 200;
    private static final int PANEL_H = 222;

    private int currentTab = 0;

    private Button tabEquineBtn;
    private Button tabVetBtn;

    public SwemGUIScreen(SwemGUIMenu container, Inventory inventory, Component text) {
        super(container, inventory, text);
        this.menu = container;
        this.world = container.world;
        this.entity = container.entity;
        this.imageWidth = PANEL_W;
        this.imageHeight = PANEL_H;
    }

    @Override
    public void init() {
        super.init();
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        int tabW = 56;
        int tabH = 18;
        int startX = this.leftPos + 12;
        int tabY = this.topPos + 16;

        this.tabEquineBtn = this.addRenderableWidget(Button.builder(Component.literal("Equine+"), b -> {
            currentTab = 0;
            updateTabButtons();
        }).bounds(startX, tabY, tabW, tabH).build());

        this.tabVetBtn = this.addRenderableWidget(Button.builder(Component.literal("Vet"), b -> {
            currentTab = 1;
            updateTabButtons();
        }).bounds(startX + tabW + 8, tabY, tabW, tabH).build());

        this.addRenderableWidget(Button.builder(Component.literal("← Back"), b -> {
            Entity horse = menu.getHorse();
            if (horse != null) {
                SwemAddonMod.PACKET_HANDLER.sendToServer(new HorseGuiMessage(1, horse.getId()));

                if (this.minecraft != null)
                    this.minecraft.setScreen(null);
            }
        }).bounds(this.leftPos + 12, this.topPos + 118, 56, 18).build());

        updateTabButtons();
    }

    private void updateTabButtons() {
        if (tabEquineBtn != null) tabEquineBtn.active = (currentTab != 0);
        if (tabVetBtn != null) tabVetBtn.active = (currentTab != 1);
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(g);
        super.render(g, mouseX, mouseY, partialTicks);

        Entity horse = menu.getHorse();
        if (horse instanceof LivingEntity living) {
            InventoryScreen.renderEntityInInventoryFollowsAngle(g, this.leftPos + 44, this.topPos + 100, 22,
                    (float) Math.atan((this.leftPos + 44 - mouseX) / 40.0),
                    (float) Math.atan((this.topPos + 64 - mouseY) / 40.0), living);
        }
        this.renderTooltip(g, mouseX, mouseY);
        renderHoverTooltips(g, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics g, float partialTicks, int gx, int gy) {
        RenderSystem.setShaderColor(1, 1, 1, 1);
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        g.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight, this.imageWidth, this.imageHeight);
        RenderSystem.disableBlend();
    }

    @Override
    protected void renderLabels(GuiGraphics g, int mouseX, int mouseY) {
        Entity horse = menu.getHorse();
        if (horse == null) {
            g.drawString(this.font, "Loading horse...", 96, 49, 0xFF888888, false);
            return;
        }

        boolean agingEnabled = !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_AGING.get();
        boolean illnessEnabled = !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_ILLNESS.get();

        int iconX = 82;
        int textX = 96;
        int y = 49;
        int labelColor = 0xFF3D3D3D;

        if (currentTab == 0) {

            renderIcon(g, ICON_NAME, iconX, y);
            renderValue(g, "Name: ", truncate(getName(horse), 10), textX, y, labelColor, 0xFF1B4965);
            y += 10;
            renderIcon(g, ICON_ID, iconX, y);
            renderValue(g, "ID: ", GetIDProcedure.fromHorse(horse), textX, y, labelColor, 0xFF8B5A2B);
            y += 10;
            renderIcon(g, ICON_NAME, iconX, y);
            renderValue(g, "Gender: ", getGender(horse), textX, y, labelColor, getGenderColor(horse));
            y += 10;
            if (agingEnabled) {
                renderIcon(g, ICON_AGE, iconX, y);
                renderValue(g, "Age: ", cleanAge(AgeProcedure.fromHorse(horse)), textX, y, labelColor, 0xFF27AE60);
                y += 10;
            }
            renderIcon(g, ICON_SHOE, iconX, y);
            renderValue(g, "Trait: ", truncate(PersonalityProcedure.fromHorse(horse), 10), textX, y, labelColor, 0xFF8E44AD);
            y += 10;
            renderIcon(g, ICON_ID, iconX, y);
            renderValue(g, "Brand: ", truncate(getBrandName(horse), 10), textX, y, labelColor, 0xFFD35400);
            y += 10;
            renderIcon(g, ICON_TOKENS, iconX, y);
            renderTokens(g, horse, textX, y);
            return;
        }

        if (illnessEnabled) {
            List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
            String illnessText = "Healthy";
            String symptomText = "None";
            int illnessColor = 0xFF27AE60;
            int symptomColor = 0xFF27AE60;

            if (!illnesses.isEmpty()) {
                illnessColor = 0xFFEB5757;
                symptomColor = 0xFFEB5757;
                StringBuilder diag = new StringBuilder();
                StringBuilder sym = new StringBuilder();
                for (IllnessInstance inst : illnesses) {
                    if (diag.length() > 0) diag.append(", ");
                    diag.append(inst.isDiagnosed() ? inst.getType().getDisplayName() : "Undiagnosed");
                    if (!inst.isSymptomsHidden()) {
                        for (var s : inst.getType().getSymptoms()) {
                            if (sym.length() > 0) sym.append(", ");
                            sym.append(s.getDisplayName());
                        }
                    }
                }
                illnessText = diag.toString();
                symptomText = sym.length() == 0 ? "None" : sym.toString();
            }

            renderIcon(g, ICON_HEALTH, iconX, y);
            renderValue(g, "Illness: ", truncate(illnessText, 8), textX, y, labelColor, illnessColor);
            y += 10;

            renderIcon(g, ICON_HEALTH, iconX, y);
            renderValue(g, "Symptom: ", truncate(symptomText, 7), textX, y, labelColor, symptomColor);
            y += 10;

            int vCount = getVaccineCount(horse);
            String vText = (vCount == 6) ? "All 6/6" : (vCount > 0 ? vCount + "/6" : "None 0/6");
            int vColor = (vCount == 6) ? 0xFF27AE60 : (vCount > 0 ? 0xFFF2994A : 0xFFEB5757);

            renderIcon(g, ICON_HEALTH, iconX, y);
            renderValue(g, "Vaccines: ", vText, textX, y, labelColor, vColor);
            y += 10;

            boolean dewormed = IllnessHelper.isDewormed(horse);
            renderIcon(g, ICON_HEALTH, iconX, y);
            renderValue(g, "Deworm: ", dewormed ? "Protected" : "Unprotect…", textX, y, labelColor, dewormed ? 0xFF27AE60 : 0xFFEB5757);
            y += 10;
        }

        int points = GroomingPoints.getPoints(horse);
        int pointsColor = points >= 8 ? 0xFF27AE60 : (points >= 4 ? 0xFFF2994A : 0xFFEB5757);
        renderIcon(g, ICON_HEALTH, iconX, y);
        renderValue(g, "Grooming: ", points + "/" + GroomingPoints.MAX_PER_DAY + " pts",
                textX, y, labelColor, pointsColor);
        y += 10;

        int toe = FarrierHandler.getToeLengthDays(horse);
        int neglectDays = SWEMAddonConfig.SPEC.isLoaded()
                ? SWEMAddonConfig.TOE_LENGTH_NEGLECT_DAYS.get() : 30;
        int infectDays = SWEMAddonConfig.SPEC.isLoaded()
                ? SWEMAddonConfig.TOE_LENGTH_INFECT_DAYS.get() : 45;
        int toeColor = (toe >= infectDays) ? 0xFFEB5757
                : (toe >= neglectDays ? 0xFFF2994A : 0xFF27AE60);
        renderIcon(g, ICON_AGE, iconX, y);
        renderValue(g, "Toe: ", toe + "d", textX, y, labelColor, toeColor);
        y += 10;

        ShoeType shoe = ShoeType.fromId(horse.getPersistentData().getString(FarrierHandler.TAG_SHOE_TYPE));
        int shoeColor = (shoe == ShoeType.NONE) ? 0xFF828282 : 0xFF1B4965;
        renderIcon(g, ICON_SHOE, iconX, y);
        renderValue(g, "Shoes: ", truncate(shoe.getDisplayName(), 9), textX, y, labelColor, shoeColor);
    }

    private void renderIcon(GuiGraphics g, ResourceLocation texture, int x, int y) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.enableBlend();
        g.blit(texture, x, y, 0, 0, 11, 9, 11, 9);
        RenderSystem.disableBlend();
    }

    private void renderValue(GuiGraphics g, String label, String value, int x, int y, int labelColor, int valueColor) {
        g.drawString(this.font, label, x, y, labelColor, false);
        g.drawString(this.font, value, x + this.font.width(label), y, valueColor, false);
    }

    private int getGenderColor(Entity h) {
        String g = getGender(h);
        if ("Mare".equalsIgnoreCase(g) || "Filly".equalsIgnoreCase(g)) return 0xFF9B51E0;
        if ("Stallion".equalsIgnoreCase(g) || "Colt".equalsIgnoreCase(g)) return 0xFF2F80ED;
        if ("Geld".equalsIgnoreCase(g) || "Gelding".equalsIgnoreCase(g)) return 0xFF4F4F4F;
        return 0xFF333333;
    }

    private void renderTokens(GuiGraphics g, Entity h, int x, int y) {
        var data = h.getPersistentData();
        g.drawString(this.font, "Tokens:", x, y, 0xFF3D3D3D, false);
        int iconX = x + this.font.width("Tokens:") + 4;
        int iconY = y - 4;
        if (data.getBoolean("swem_addon_immortal")) {
            g.renderItem(new net.minecraft.world.item.ItemStack(
                    net.gojo.swemaddon.init.SwemAddonItems.IMMORTALITY_TOKEN.get()), iconX, iconY);
            iconX += 16;
        }
        if (data.getBoolean("swem_addon_eternal_wellness")) {
            g.renderItem(new net.minecraft.world.item.ItemStack(
                    net.gojo.swemaddon.init.SwemAddonItems.ETERNAL_WELLNESS_TOKEN.get()), iconX, iconY);
            iconX += 16;
        }
        if (data.getBoolean("swem_addon_temp_immortal")) {
            g.renderItem(new net.minecraft.world.item.ItemStack(
                    net.gojo.swemaddon.init.SwemAddonItems.TEMPORARY_IMMORTALITY_TOKEN.get()), iconX, iconY);
        }
    }

    private int getVaccineCount(Entity h) {
        int count = 0;
        if (IllnessHelper.isVaccinatedAgainst(h, IllnessType.TETANUS)) count++;
        if (IllnessHelper.isVaccinatedAgainst(h, IllnessType.WEST_NILE)) count++;
        if (IllnessHelper.isVaccinatedAgainst(h, IllnessType.BOTULISM)) count++;
        if (IllnessHelper.isVaccinatedAgainst(h, IllnessType.INFLUENZA)) count++;
        if (IllnessHelper.isVaccinatedAgainst(h, IllnessType.STRANGLES)) count++;
        if (IllnessHelper.isVaccinatedAgainst(h, IllnessType.EHV)) count++;
        return count;
    }

    private String getName(Entity h) {
        return h.hasCustomName() ? h.getCustomName().getString() : "Unnamed";
    }

    private String getGender(Entity h) {
        String g = HorseHelper.getGenderDisplay(h);
        if (g != null) return g;
        String legacy = h.getPersistentData().getString("Gender");
        return legacy.isEmpty() ? "—" : legacy;
    }

    private String cleanAge(String raw) {
        if (raw == null) return "—";
        if (raw.contains("(") && raw.contains(")"))
            return raw.substring(raw.indexOf("(") + 1, raw.indexOf(")"));
        return raw.isEmpty() ? "—" : raw;
    }

    private String getBrandName(Entity h) {
        String brand = h.getPersistentData().getString("swemaddon_brand");
        return brand.isEmpty() ? "None" : brand;
    }

    private String truncate(String text, int maxLen) {
        if (text == null) return "—";
        if (text.length() > maxLen) return text.substring(0, maxLen - 1) + "…";
        return text;
    }

    private void renderHoverTooltips(GuiGraphics g, int mouseX, int mouseY) {
        Entity horse = menu.getHorse();
        if (horse == null) return;

        int relX = mouseX - this.leftPos;
        int relY = mouseY - this.topPos;

        if (relX < 75 || relX > 195) return;

        boolean agingEnabled = !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_AGING.get();
        boolean illnessEnabled = !SWEMAddonConfig.SPEC.isLoaded() || SWEMAddonConfig.ENABLE_ILLNESS.get();

        if (currentTab == 0) {

            if (relY >= 49 && relY < 59) {
                g.renderComponentTooltip(this.font, List.of(Component.literal("§6Name: §f" + getName(horse))), mouseX, mouseY);
            } else if (relY >= 59 && relY < 69) {
                g.renderComponentTooltip(this.font, List.of(Component.literal("§6Horse ID: §e" + GetIDProcedure.fromHorse(horse))), mouseX, mouseY);
            } else if (relY >= 69 && relY < 79) {
                g.renderComponentTooltip(this.font, List.of(Component.literal("§6Gender: §b" + getGender(horse))), mouseX, mouseY);
            } else if (agingEnabled && relY >= 79 && relY < 89) {
                g.renderComponentTooltip(this.font, List.of(Component.literal("§6Age: §a" + AgeProcedure.fromHorse(horse))), mouseX, mouseY);
            } else if (relY >= 89 && relY < 99) {
                g.renderComponentTooltip(this.font, List.of(Component.literal("§6Personality Trait: §a" + PersonalityProcedure.fromHorse(horse))), mouseX, mouseY);
            } else if (relY >= 99 && relY < 109) {
                g.renderComponentTooltip(this.font, List.of(Component.literal("§6Registered Brand: §b" + getBrandName(horse))), mouseX, mouseY);
            } else {
                checkTokenHover(g, horse, relX, relY, agingEnabled ? 109 : 99, mouseX, mouseY);
            }
            return;
        }

        if (currentTab == 1 && illnessEnabled) {

            List<IllnessInstance> illnesses = IllnessHelper.getIllnesses(horse);
            String illnessText = "Healthy";
            String symptomText = "None";
            if (!illnesses.isEmpty()) {
                StringBuilder diag = new StringBuilder();
                StringBuilder sym = new StringBuilder();
                for (IllnessInstance inst : illnesses) {
                    if (diag.length() > 0) diag.append(", ");
                    diag.append(inst.isDiagnosed() ? inst.getType().getDisplayName() : "Undiagnosed");
                    if (!inst.isSymptomsHidden()) {
                        for (var s : inst.getType().getSymptoms()) {
                            if (sym.length() > 0) sym.append(", ");
                            sym.append(s.getDisplayName());
                        }
                    }
                }
                illnessText = diag.toString();
                symptomText = sym.length() == 0 ? "None" : sym.toString();
            }

            if (relY >= 49 && relY < 59) {
                g.renderComponentTooltip(this.font, List.of(
                        Component.literal("§6Illness Diagnoses:"),
                        Component.literal((illnesses.isEmpty() ? "§a" : "§c") + illnessText)
                ), mouseX, mouseY);
            } else if (relY >= 59 && relY < 69) {
                g.renderComponentTooltip(this.font, List.of(
                        Component.literal("§6Observed Symptoms:"),
                        Component.literal((illnesses.isEmpty() ? "§a" : "§c") + symptomText)
                ), mouseX, mouseY);
            } else if (relY >= 69 && relY < 79) {
                List<Component> vLines = new ArrayList<>();
                vLines.add(Component.literal("§6Vaccination Statuses:"));
                vLines.add(getVaccineTooltipLine(horse, IllnessType.TETANUS, "Tetanus"));
                vLines.add(getVaccineTooltipLine(horse, IllnessType.WEST_NILE, "West Nile"));
                vLines.add(getVaccineTooltipLine(horse, IllnessType.BOTULISM, "Botulism"));
                vLines.add(getVaccineTooltipLine(horse, IllnessType.INFLUENZA, "Influenza"));
                vLines.add(getVaccineTooltipLine(horse, IllnessType.STRANGLES, "Strangles"));
                vLines.add(getVaccineTooltipLine(horse, IllnessType.EHV, "EHV"));
                g.renderComponentTooltip(this.font, vLines, mouseX, mouseY);
            } else if (relY >= 79 && relY < 89) {
                boolean dewormed = IllnessHelper.isDewormed(horse);
                List<Component> dLines = new ArrayList<>();
                dLines.add(Component.literal("§6Dewormer Protection:"));
                if (dewormed) {
                    long lastD = horse.getPersistentData().getLong("swemaddon_dewormed");
                    long elapsedMs = System.currentTimeMillis() - lastD;
                    long maxMs = SWEMAddonConfig.SPEC.isLoaded() ? (long) SWEMAddonConfig.VACCINE_PROTECTION_DAYS.get() * 86400000L : 30L * 86400000L;
                    int daysLeft = Math.max(0, (int) ((maxMs - elapsedMs) / 86400000L));
                    dLines.add(Component.literal("  §aProtected §7(" + daysLeft + "d remaining)"));
                } else {
                    dLines.add(Component.literal("  §cUnprotected §7(Susceptible to worms)"));
                }
                g.renderComponentTooltip(this.font, dLines, mouseX, mouseY);
            }
        }

        int baseY = (currentTab == 1 && illnessEnabled) ? 89 : 49;
        int neglectDays = SWEMAddonConfig.SPEC.isLoaded()
                ? SWEMAddonConfig.TOE_LENGTH_NEGLECT_DAYS.get() : 30;
        int infectDays = SWEMAddonConfig.SPEC.isLoaded()
                ? SWEMAddonConfig.TOE_LENGTH_INFECT_DAYS.get() : 45;

        if (relY >= baseY && relY < baseY + 10) {
            int points = GroomingPoints.getPoints(horse);
            g.renderComponentTooltip(this.font, List.of(
                    Component.literal("§6Grooming Points: §f" + points + "/"
                            + GroomingPoints.MAX_PER_DAY + " today"),
                    Component.literal("§7Brush 2, hoof pick 2, mane/tail brush 1,"),
                    Component.literal("§7bath 4, fly spray 1, hoof oil 1."),
                    Component.literal(GroomingPoints.isEnabled()
                            ? "§7A full week at 0/11 can cause mange or rain rot."
                            : "§7Grooming tick is disabled; always 11/11.")
            ), mouseX, mouseY);
        } else if (relY >= baseY + 10 && relY < baseY + 20) {
            int toe = FarrierHandler.getToeLengthDays(horse);
            g.renderComponentTooltip(this.font, List.of(
                    Component.literal("§6Toe Length: §f" + toe + " days"),
                    Component.literal(toe >= infectDays ? "§c⚠ Overgrown! Hoof bruise risk."
                            : (toe >= neglectDays ? "§eTrim needed soon."
                                    : "§7Normal hoof growth."))
            ), mouseX, mouseY);
        } else if (relY >= baseY + 20 && relY < baseY + 30) {
            ShoeType shoe = ShoeType.fromId(horse.getPersistentData().getString(FarrierHandler.TAG_SHOE_TYPE));
            g.renderComponentTooltip(this.font, List.of(
                    Component.literal("§6Shoe Type: §f" + shoe.getDisplayName()),
                    Component.literal("§7" + getShoeDesc(shoe))
            ), mouseX, mouseY);
        }
    }

    private Component getVaccineTooltipLine(Entity horse, IllnessType type, String displayName) {
        boolean protectedV = IllnessHelper.isVaccinatedAgainst(horse, type);
        if (protectedV) {
            long lastV = IllnessHelper.getVaccinationTimestamp(horse, type);
            long elapsedMs = System.currentTimeMillis() - lastV;
            long maxMs = SWEMAddonConfig.SPEC.isLoaded() ? (long) SWEMAddonConfig.VACCINE_PROTECTION_DAYS.get() * 86400000L : 30L * 86400000L;
            int daysLeft = Math.max(0, (int) ((maxMs - elapsedMs) / 86400000L));
            return Component.literal("  §7• " + displayName + ": §aProtected §7(" + daysLeft + "d left)");
        } else {
            return Component.literal("  §7• " + displayName + ": §cUnprotected");
        }
    }

    private String getShoeDesc(ShoeType shoe) {
        if (shoe == ShoeType.RACING_PLATES || shoe == ShoeType.KEG_HORSESHOES) {
            return "Speed boost (not athletic/loyal, or social near horses).";
        }
        if (shoe == ShoeType.EGG_BAR_SHOES) {
            return "Suppresses White Line & Navicular symptoms.";
        }
        if (shoe == ShoeType.HEART_BAR_SHOES) {
            return "Suppresses Laminitis symptoms.";
        }
        return "Barefoot — no therapeutic shoes.";
    }

    private void checkTokenHover(GuiGraphics g, Entity h, int relX, int relY, int tokenY, int mouseX, int mouseY) {
        if (relY < tokenY - 4 || relY > tokenY + 14) return;
        var data = h.getPersistentData();
        int iconX = 96 + this.font.width("Tokens:") + 4;
        if (data.getBoolean("swem_addon_immortal")) {
            if (relX >= iconX && relX < iconX + 16) {
                g.renderComponentTooltip(this.font, List.of(
                        Component.literal("§6Immortality Token"),
                        Component.literal("§7Horse is immune to all damage & death")
                ), mouseX, mouseY);
                return;
            }
            iconX += 16;
        }
        if (data.getBoolean("swem_addon_eternal_wellness")) {
            if (relX >= iconX && relX < iconX + 16) {
                g.renderComponentTooltip(this.font, List.of(
                        Component.literal("§6Eternal Wellness Token"),
                        Component.literal("§7Prevents all illnesses and auto-grooming dirt")
                ), mouseX, mouseY);
                return;
            }
            iconX += 16;
        }
        if (data.getBoolean("swem_addon_temp_immortal")) {
            if (relX >= iconX && relX < iconX + 16) {
                g.renderComponentTooltip(this.font, List.of(
                        Component.literal("§6Temporary Immortality Token"),
                        Component.literal("§7Grants temporary invulnerability")
                ), mouseX, mouseY);
            }
        }
    }

    @Override
    public boolean keyPressed(int key, int b, int c) {
        if (key == 256) {
            this.minecraft.player.closeContainer();
            return true;
        }
        return super.keyPressed(key, b, c);
    }
}
