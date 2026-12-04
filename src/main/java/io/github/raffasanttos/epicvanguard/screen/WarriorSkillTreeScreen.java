package io.github.raffasanttos.epicvanguard.screen;


import net.minecraft.client.resources.language.I18n;
import io.github.raffasanttos.epicvanguard.EpicVanguardMod;
import io.github.raffasanttos.epicvanguard.entity.BerserkerCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.DuelistCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.GuardianCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.networking.Messages;
import io.github.raffasanttos.epicvanguard.networking.packet.PacketOpenWarriorGUI;
import io.github.raffasanttos.epicvanguard.entity.util.WarriorProgression;
import io.github.raffasanttos.epicvanguard.init.ModEntityTypes;
import io.github.raffasanttos.epicvanguard.networking.packet.PacketUnlockPerk;
import io.github.raffasanttos.epicvanguard.entity.WarriorPerk;
import io.github.raffasanttos.epicvanguard.entity.WarriorSkill;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class WarriorSkillTreeScreen extends Screen {
    private static final ResourceLocation PARCHMENT =
            new ResourceLocation(EpicVanguardMod.MOD_ID, "textures/gui/skill_tree_bg.png");

    private final int entityId;
    private int selectedSpec = 1; // 1 = Berserker, 2 = Guardião, 3 = Duelista, 4 = Arqueiro, 5 = Porta-estandarte
    private int leftPos;
    private int topPos;
    private final int imageWidth = ScreenTabs.FRAME_W;
    private final int imageHeight = ScreenTabs.FRAME_H;

    private Button tabMochilaButton;
    private Button tabHabilidadesButton;
    private Button tabTalentosButton;
    /** true = aba Talentos (da classe, com pontos); false = aba Habilidades (iguais para todos, por nível). Lembrado entre aberturas. */
    private static boolean showPerks = true;

    private static final int CARD_H = 24;
    private static final int ROW_SPACING = 28;
    private static final int SKILL_GAP = 6;

    /** Abre a tela na aba Habilidades ({@code perks = false}) ou Talentos ({@code perks = true}). */
    public WarriorSkillTreeScreen(int entityId, boolean perks) {
        this(entityId);
        showPerks = perks;
    }

    public WarriorSkillTreeScreen(int entityId) {
        super(Component.translatable("epicvanguard.text.warrior_skill_tree_screen.1"));
        this.entityId = entityId;

        if (Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(entityId);
            if (entity instanceof BerserkerCompanionEntity) {
                this.selectedSpec = 1;
            } else if (entity instanceof GuardianCompanionEntity) {
                this.selectedSpec = 2;
            } else if (entity instanceof DuelistCompanionEntity) {
                this.selectedSpec = 3;
            } else if (entity instanceof WarriorCompanionEntity warrior) {
                int spec = warrior.getSpecialization();
                this.selectedSpec = (spec >= 1 && spec <= WarriorCompanionEntity.SPEC_MAX) ? spec : 1;
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        this.leftPos = (this.width - this.imageWidth) / 2;
        this.topPos = (this.height - this.imageHeight) / 2;

        // Abas superiores de navegação
        this.tabMochilaButton = Button.builder(
                Component.translatable("epicvanguard.text.warrior_skill_tree_screen.2"),
                btn -> {
                    Messages.sendToServer(new PacketOpenWarriorGUI(entityId));
                })
                .bounds(leftPos + ScreenTabs.TAB1_X, topPos - ScreenTabs.TAB_H, ScreenTabs.TAB1_W, ScreenTabs.TAB_H)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_skill_tree_screen.3")))
                .build();

        this.tabHabilidadesButton = Button.builder(
                Component.translatable("epicvanguard.text.warrior_skill_tree_screen.4"),
                btn -> setShowPerks(false))
                .bounds(leftPos + ScreenTabs.TAB2_X, topPos - ScreenTabs.TAB_H, ScreenTabs.TAB2_W, ScreenTabs.TAB_H)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.9")))
                .build();

        this.tabTalentosButton = Button.builder(
                Component.translatable("epicvanguard.ui.perks.tab"),
                btn -> setShowPerks(true))
                .bounds(leftPos + ScreenTabs.TAB3_X, topPos - ScreenTabs.TAB_H, ScreenTabs.TAB3_W, ScreenTabs.TAB_H)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.ui.perks.tab.tooltip")))
                .build();

        this.addRenderableWidget(tabMochilaButton);
        this.addRenderableWidget(tabHabilidadesButton);
        this.addRenderableWidget(tabTalentosButton);

        setShowPerks(showPerks);
    }

    private void setShowPerks(boolean perks) {
        showPerks = perks;
        // Aba ativa fica desabilitada (indicador visual)
        this.tabHabilidadesButton.active = perks;
        this.tabTalentosButton.active = !perks;
    }

    /** Cartões em 2 colunas, nas duas abas. */
    private int cardW() {
        return (imageWidth - 20 - SKILL_GAP) / 2;
    }

    private int cardX(int index) {
        return leftPos + 10 + (index % 2) * (cardW() + SKILL_GAP);
    }

    private int cardY(int row) {
        return topPos + 75 + row * ROW_SPACING;
    }

    private static boolean inside(double mouseX, double mouseY, int x, int y, int w) {
        return mouseX >= x && mouseX <= x + w && mouseY >= y && mouseY <= y + CARD_H;
    }

    private void drawCard(GuiGraphics g, int x, int y, int w, int border, int bg) {
        g.fill(x - 1, y - 1, x + w + 1, y + CARD_H + 1, border);
        g.fill(x, y, x + w, y + CARD_H, bg);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        WarriorCompanionEntity warrior = getCompanion();
        if (showPerks && button == 0 && warrior != null) {
            List<WarriorPerk> perks = WarriorPerk.forSpec(selectedSpec);
            for (int i = 0; i < perks.size(); i++) {
                WarriorPerk perk = perks.get(i);
                if (!inside(mouseX, mouseY, cardX(i), cardY(i / 2), cardW())) continue;
                if (warrior.getPerkLockReason(perk) == null) {
                    Messages.sendToServer(new PacketUnlockPerk(entityId, perk));
                    Minecraft.getInstance().getSoundManager().play(
                            net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F));
                }
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /** Aba Habilidades: 2 colunas x 5 linhas, iguais para todos. Devolve o tooltip da que está sob o mouse. */
    private List<Component> renderSkills(GuiGraphics g, WarriorCompanionEntity warrior, int mouseX, int mouseY) {
        List<Component> tip = new ArrayList<>();
        int w = cardW();
        for (WarriorSkill skill : WarriorSkill.values()) {
            int x = cardX(skill.ordinal());
            int y = cardY(skill.ordinal() / 2);
            boolean unlocked = warrior.hasSkill(skill);
            drawCard(g, x, y, w, unlocked ? 0xFF2ECC71 : 0xFF555555, unlocked ? 0xE61E2E1E : 0xE6242424);

            String name = I18n.get(skill.key() + ".name");
            String level = I18n.get("epicvanguard.ui.skills.level", skill.getLevel());
            g.drawString(this.font, unlocked ? "§a✔" : "§c🔒", x + 4, y + 4, 0xFFFFFF, false);
            drawClampedString(g, (unlocked ? "§f" : "§7") + name, x + 15, y + 3, w - 17, 0xFFFFFF);
            drawClampedString(g, unlocked ? "§7" + I18n.get(skill.key() + ".short") : "§c" + level, x + 15, y + 13, w - 17, 0xFFFFFF);

            if (inside(mouseX, mouseY, x, y, w)) {
                tip.add(Component.literal("§6§l" + name));
                tip.add(Component.literal((unlocked ? "§a" : "§c") + level));
                addLines(tip, I18n.get(skill.key() + ".desc"));
                if (skill == WarriorSkill.WARCRY) addWarcryLines(tip, warrior);
            }
        }
        return tip;
    }

    /** O grito é o mesmo marco para todos, mas o efeito é o da classe. */
    private void addWarcryLines(List<Component> tip, WarriorCompanionEntity warrior) {
        String k = classKey();
        tip.add(Component.literal("§e" + I18n.get(k + "warcry")));
        addLines(tip, I18n.get(k + "warcry.desc"));
        tip.add(Component.literal(I18n.get("epicvanguard.ui.class.warcry.cooldown", warrior.getWarcryCooldownTotal() / 20)));
    }

    /** Aba Talentos: os 10 da classe, 1 ponto cada. Devolve o tooltip do que está sob o mouse. */
    private List<Component> renderPerks(GuiGraphics g, WarriorCompanionEntity warrior, int mouseX, int mouseY) {
        List<Component> tip = new ArrayList<>();
        int w = cardW();
        List<WarriorPerk> perks = WarriorPerk.forSpec(selectedSpec);
        for (int i = 0; i < perks.size(); i++) {
            WarriorPerk perk = perks.get(i);
            int x = cardX(i), y = cardY(i / 2);
            boolean owned = warrior.hasPerk(perk);
            Component reason = warrior.getPerkLockReason(perk);
            boolean available = reason == null;
            boolean hover = inside(mouseX, mouseY, x, y, w);
            drawCard(g, x, y, w,
                    owned ? 0xFFE0B040 : available ? (hover ? 0xFF7CFC9A : 0xFF2ECC71) : 0xFF555555,
                    owned ? 0xE6352A12 : available ? 0xE61E2E1E : 0xE6242424);

            String name = perk.getName().getString();
            String status = owned ? I18n.get("epicvanguard.ui.perks.owned")
                    : available ? I18n.get("epicvanguard.ui.perks.buy")
                    : warrior.getWarriorLevel() < perk.getRequiredLevel()
                            ? "§c" + I18n.get("epicvanguard.ui.skills.level", perk.getRequiredLevel())
                            : I18n.get("epicvanguard.ui.perks.no_points");
            drawClampedString(g, (owned ? "§e" : available ? "§f" : "§7") + name, x + 5, y + 3, w - 8, 0xFFFFFF);
            drawClampedString(g, status, x + 5, y + 13, w - 8, 0xFFFFFF);

            if (hover) {
                tip.add(Component.literal("§6§l" + name));
                addLines(tip, perk.getDescription().getString());
                tip.add(available ? Component.literal(I18n.get("epicvanguard.ui.perks.click"))
                        : Component.literal(owned ? "§6" : "§c").append(reason));
            }
        }
        return tip;
    }

    private static void addLines(List<Component> tip, String text) {
        for (String line : text.split("\n")) tip.add(Component.literal("§7" + line));
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (Minecraft.getInstance().options.keyInventory.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private WarriorCompanionEntity getCompanion() {
        if (Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(entityId);
            if (entity instanceof WarriorCompanionEntity warrior) {
                return warrior;
            }
        }
        return null;
    }

    private String classKey() {
        return "epicvanguard.ui.class." + switch (selectedSpec) {
            case WarriorCompanionEntity.SPEC_GUARDIAN -> "guardian";
            case WarriorCompanionEntity.SPEC_DUELIST -> "duelist";
            case WarriorCompanionEntity.SPEC_ARCHER -> "archer";
            case WarriorCompanionEntity.SPEC_STANDARD_BEARER -> "standard_bearer";
            default -> "berserker";
        } + ".";
    }

    private void drawClampedString(GuiGraphics guiGraphics, String text, int x, int y, int maxW, int color) {
        if (this.font.width(text) > maxW) {
            String trimmed = this.font.plainSubstrByWidth(text, Math.max(10, maxW - 8)) + "...";
            guiGraphics.drawString(this.font, trimmed, x, y, color, false);
        } else {
            guiGraphics.drawString(this.font, text, x, y, color, false);
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);

        // Fundo pergaminho medieval completo (256x230)
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, PARCHMENT);
        guiGraphics.blit(PARCHMENT, leftPos, topPos, 0, 0, imageWidth, imageHeight, 256, 256);

        WarriorCompanionEntity warrior = getCompanion();
        int companionLevel = warrior != null ? warrior.getWarriorLevel() : 1;
        String companionName = warrior != null ? warrior.getWarriorName() : WarriorCompanionEntity.DEFAULT_NAME;
        String companionTitle = warrior != null ? warrior.getFormattedSpecializationTitle().getString() : I18n.get("epicvanguard.ui.warrior_skill_tree_screen.56");
        int currentXp = warrior != null ? warrior.getWarriorExperience() : 0;
        int nextXp = WarriorCompanionEntity.getXpForNextLevel(companionLevel);
        float xpPct = (companionLevel >= 20) ? 1.0F : (nextXp > 0 ? Math.min(1.0F, (float) currentXp / nextXp) : 0.0F);

        // 1. Cabeçalho
        String headerTitle = switch (selectedSpec) {
            case 1 -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.101");
            case 2 -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.102");
            case 3 -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.103");
            case 4 -> I18n.get("epicvanguard.ui.skill.archer.header");
            case 5 -> I18n.get("epicvanguard.ui.skill.standard_bearer.header");
            default -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.57");
        };
        drawClampedString(guiGraphics, headerTitle, leftPos + 12, topPos + 7, 232, 0x222222);

        String subHeader = I18n.get("epicvanguard.ui.warrior_skill_tree_screen.58") + companionName + I18n.get("epicvanguard.ui.warrior_skill_tree_screen.59") + companionLevel + " §8(" + companionTitle + "§8)";
        if (showPerks && warrior != null) {
            String pts = I18n.get("epicvanguard.ui.perks.points", warrior.getSkillPoints());
            int ptsW = this.font.width(pts);
            guiGraphics.drawString(this.font, pts, leftPos + imageWidth - 12 - ptsW, topPos + 18, 0x6B4A10, false);
            drawClampedString(guiGraphics, subHeader, leftPos + 12, topPos + 18, 232 - ptsW - 6, 0x333333);
        } else {
            drawClampedString(guiGraphics, subHeader, leftPos + 12, topPos + 18, 232, 0x333333);
        }

        // 2. Painel de Atributos em Combate
        int panelX = leftPos + 10;
        int panelY = topPos + 29;
        int panelW = imageWidth - 20;
        int panelH = 43;

        // Fundo do painel escuro com borda bronze esculpida
        guiGraphics.fill(panelX, panelY, panelX + panelW, panelY + panelH, 0xE01E1610);
        guiGraphics.fill(panelX - 1, panelY - 1, panelX + panelW + 1, panelY, 0xFF5A4025);
        guiGraphics.fill(panelX - 1, panelY + panelH, panelX + panelW + 1, panelY + panelH + 1, 0xFF5A4025);
        guiGraphics.fill(panelX - 1, panelY, panelX, panelY + panelH, 0xFF5A4025);
        guiGraphics.fill(panelX + panelW, panelY, panelX + panelW + 1, panelY + panelH, 0xFF5A4025);

        if (warrior != null) {
            float hp = warrior.getHealth();
            float maxHp = warrior.getMaxHealth();
            float dmg = warrior.getCalculatedAttackDamage();
            float armor = (float) warrior.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
            double speed = warrior.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED);

            // Linha 1: 4 Atributos principais com ícones coloridos
            String hpStr = "§4❤ §f" + String.format("%.1f", hp) + "/" + String.format("%.1f", maxHp);
            String dmgStr = "§c⚔ §f" + String.format("%.1f", dmg);
            String armStr = "§9🛡 §f" + String.format("%.1f", armor);
            String spdStr = "§e⚡ §f" + (selectedSpec == 3 ? "0.32" : String.format("%.2f", speed));

            guiGraphics.drawString(this.font, hpStr, panelX + 6, panelY + 4, 0xFFFFFF, false);
            guiGraphics.drawString(this.font, dmgStr, panelX + 70, panelY + 4, 0xFFFFFF, false);
            guiGraphics.drawString(this.font, armStr, panelX + 125, panelY + 4, 0xFFFFFF, false);
            guiGraphics.drawString(this.font, spdStr, panelX + 175, panelY + 4, 0xFFFFFF, false);

            // Linha 2: Buffs e Passivas da Classe (Conciso e sem vazamentos)
            String specBuff = switch (selectedSpec) {
                case 1 -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.104");
                case 2 -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.105");
                case 3 -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.106");
                case 4 -> I18n.get("epicvanguard.ui.skill.archer.buff");
                case 5 -> I18n.get("epicvanguard.ui.skill.standard_bearer.buff");
                default -> I18n.get("epicvanguard.ui.warrior_skill_tree_screen.60");
            };
            drawClampedString(guiGraphics, specBuff, panelX + 6, panelY + 16, panelW - 12, 0xFFFFFF);

            // Linha 3: Barra de XP dentro do painel
            int xpX = panelX + 6;
            int xpY = panelY + 28;
            int xpW = panelW - 12;
            int xpH = 4;

            guiGraphics.fill(xpX - 1, xpY - 1, xpX + xpW + 1, xpY + xpH + 1, 0xFF443322);
            guiGraphics.fill(xpX, xpY, xpX + xpW, xpY + xpH, 0xFF141A14);
            int xpFill = (int) (xpPct * xpW);
            if (xpFill > 0) {
                int xpColor = (companionLevel >= 20) ? 0xFFFFD700 : 0xFF00D836;
                guiGraphics.fill(xpX, xpY, xpX + xpFill, xpY + xpH, xpColor);
            }
            String xpLabel = (companionLevel >= 20) ? I18n.get("epicvanguard.ui.warrior_skill_tree_screen.61") : I18n.get("epicvanguard.ui.warrior_skill_tree_screen.62") + currentXp + " §7/ §f" + nextXp + " §8(" + (int)(xpPct * 100) + "%)";
            drawClampedString(guiGraphics, xpLabel, xpX + 2, xpY + 5, xpW - 4, 0xCCCCCC);
        }

        // Rodapé: diz o que a aba é
        drawClampedString(guiGraphics, I18n.get(showPerks ? "epicvanguard.ui.perks.hint" : "epicvanguard.ui.skills.hint"),
                leftPos + 12, topPos + 214, 232, 0x6B4A10);

        // 3. Conteúdo da aba
        List<Component> tooltip = warrior == null ? List.of()
                : showPerks ? renderPerks(guiGraphics, warrior, mouseX, mouseY) : renderSkills(guiGraphics, warrior, mouseX, mouseY);
        super.render(guiGraphics, mouseX, mouseY, delta);
        if (!tooltip.isEmpty()) {
            guiGraphics.renderComponentTooltip(this.font, tooltip, mouseX, mouseY);
        }
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
