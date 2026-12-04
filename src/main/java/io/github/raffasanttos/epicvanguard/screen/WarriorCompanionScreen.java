package io.github.raffasanttos.epicvanguard.screen;


import net.minecraft.client.resources.language.I18n;
import io.github.raffasanttos.epicvanguard.EpicVanguardMod;
import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.networking.Messages;
import io.github.raffasanttos.epicvanguard.networking.packet.PacketRenameWarrior;
import io.github.raffasanttos.epicvanguard.networking.packet.PacketWarriorCancelAction;
import io.github.raffasanttos.epicvanguard.networking.packet.PacketWarriorCombatMode;
import io.github.raffasanttos.epicvanguard.networking.packet.PacketWarriorTactics;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.ArrayList;
import java.util.List;

public class WarriorCompanionScreen extends AbstractContainerScreen<WarriorCompanionMenu> {
    private static final ResourceLocation LOOM_TEXTURE = new ResourceLocation("textures/gui/container/loom.png");
    private static final ResourceLocation TEXTURE =
            new ResourceLocation(EpicVanguardMod.MOD_ID, "textures/gui/warrior_hud.png");

    // Chaves dos nomes dos modos, traduzidas na hora de desenhar. Um array estático com I18n.get
    // ficava preso no idioma ativo quando a classe carregou e não mudava ao trocar o idioma.
    private static final String[] MODE_KEYS = {
            "epicvanguard.ui.warrior_companion_screen.1", "epicvanguard.ui.warrior_companion_screen.2", "epicvanguard.ui.warrior_companion_screen.3"
    };

    /** Conteúdo original da tela (textura warrior_hud.png). */
    private static final int CONTENT_W = 224;
    private static final int CONTENT_H = 192;
    private static final int PAD_X = (ScreenTabs.FRAME_W - CONTENT_W) / 2;
    private static final int PAD_Y = (ScreenTabs.FRAME_H - CONTENT_H) / 2;

    private int currentMode = 0;
    private boolean targetHostiles = true;
    private boolean targetPassives = false;
    private int pickupMode = WarriorCompanionEntity.PICKUP_OFF;
    /** Ticks em que a tela não relê o estado do guerreiro depois de um clique (espera o servidor confirmar). */
    private int localEditTicks = 0;

    private Button modeButton;
    private Button cancelButton;
    private Button hostilesButton;
    private Button passivesButton;
    private Button pickupButton;
    private Button tabMochilaButton;
    private Button tabHabilidadesButton;
    private Button tabTalentosButton;
    private Button pencilButton;

    private EditBox renameEditBox;
    private Button renameConfirmButton;
    private Button renameCancelButton;
    private boolean isRenaming = false;

    public WarriorCompanionScreen(WarriorCompanionMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        // Mesmo tamanho da árvore de habilidades (ScreenTabs): o conteúdo de 224x192 fica centralizado na moldura
        this.imageWidth = ScreenTabs.FRAME_W;
        this.imageHeight = ScreenTabs.FRAME_H;
        this.inventoryLabelY = 98;
        this.inventoryLabelX = 31;
        this.titleLabelX = 12;
        this.titleLabelY = 8;

        if (Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(menu.getEntityId());
            if (entity instanceof WarriorCompanionEntity warrior) {
                this.currentMode = warrior.getCombatMode() % 3;
                this.targetHostiles = warrior.isTargetHostiles();
                this.targetPassives = warrior.isTargetPassives();
                this.pickupMode = warrior.getPickupMode();
            }
        }
    }

    @Override
    protected void init() {
        super.init();
        // leftPos/topPos apontam para o conteúdo (slots e botões); a moldura começa PAD antes
        this.leftPos += PAD_X;
        this.topPos += PAD_Y;
        int frameLeft = leftPos - PAD_X;
        int frameTop = topPos - PAD_Y;

        // Painel Direito: Botão 1 - Modo de Postura (Y = 37, 46x16)
        modeButton = Button.builder(
                Component.translatable(MODE_KEYS[currentMode % 3]),
                btn -> {
                    currentMode = (currentMode + 1) % 3;
                    localEditTicks = 20;
                    btn.setMessage(Component.translatable(MODE_KEYS[currentMode]));
                    Messages.sendToServer(new PacketWarriorCombatMode(menu.getEntityId(), currentMode));
                })
                .bounds(leftPos + 163, topPos + 37, 46, 16)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.1")))
                .build();

        // Painel Direito: Botão 2 - Cessar-fogo / Cancelar Alvo (Y = 55, 46x16)
        cancelButton = Button.builder(
                Component.translatable("epicvanguard.text.warrior_companion_screen.2"),
                btn -> {
                    Messages.sendToServer(new PacketWarriorCancelAction(menu.getEntityId()));
                })
                .bounds(leftPos + 163, topPos + 55, 46, 16)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.3")))
                .build();

        // Painel Direito: linha de 3 táticas (Y = 73, 14x18 cada): monstros, caça, coleta de itens
        hostilesButton = Button.builder(
                Component.literal(targetHostiles ? "§c⚔" : "§8⚔"),
                btn -> {
                    targetHostiles = !targetHostiles;
                    localEditTicks = 20;
                    btn.setMessage(Component.literal(targetHostiles ? "§c⚔" : "§8⚔"));
                    Messages.sendToServer(new PacketWarriorTactics(menu.getEntityId(), targetHostiles, targetPassives, pickupMode));
                })
                .bounds(leftPos + 163, topPos + 73, 14, 18)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.4")))
                .build();

        passivesButton = Button.builder(
                Component.literal(targetPassives ? "§6🍖" : "§8🍖"),
                btn -> {
                    targetPassives = !targetPassives;
                    localEditTicks = 20;
                    btn.setMessage(Component.literal(targetPassives ? "§6🍖" : "§8🍖"));
                    Messages.sendToServer(new PacketWarriorTactics(menu.getEntityId(), targetHostiles, targetPassives, pickupMode));
                })
                .bounds(leftPos + 179, topPos + 73, 14, 18)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.5")))
                .build();

        pickupButton = Button.builder(
                Component.literal(pickupLabel(pickupMode)),
                btn -> {
                    pickupMode = pickupMode == WarriorCompanionEntity.PICKUP_OFF ? WarriorCompanionEntity.PICKUP_ALL : WarriorCompanionEntity.PICKUP_OFF;
                    localEditTicks = 20;
                    btn.setMessage(Component.literal(pickupLabel(pickupMode)));
                    btn.setTooltip(pickupTooltip(pickupMode));
                    Messages.sendToServer(new PacketWarriorTactics(menu.getEntityId(), targetHostiles, targetPassives, pickupMode));
                })
                .bounds(leftPos + 195, topPos + 73, 14, 18)
                .tooltip(pickupTooltip(pickupMode))
                .build();

        // Abas superiores: Mochila, Habilidades, Talentos (mesmas posições da árvore)
        tabMochilaButton = Button.builder(
                Component.translatable("epicvanguard.text.warrior_companion_screen.6"),
                btn -> {})
                .bounds(frameLeft + ScreenTabs.TAB1_X, frameTop - ScreenTabs.TAB_H, ScreenTabs.TAB1_W, ScreenTabs.TAB_H)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.7")))
                .build();
        tabMochilaButton.active = false; // Já estamos nesta tela

        tabHabilidadesButton = Button.builder(
                Component.translatable("epicvanguard.text.warrior_companion_screen.8"),
                btn -> {
                    Minecraft.getInstance().setScreen(new WarriorSkillTreeScreen(this.menu.getEntityId(), false));
                })
                .bounds(frameLeft + ScreenTabs.TAB2_X, frameTop - ScreenTabs.TAB_H, ScreenTabs.TAB2_W, ScreenTabs.TAB_H)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.9")))
                .build();

        tabTalentosButton = Button.builder(
                Component.translatable("epicvanguard.ui.perks.tab"),
                btn -> {
                    Minecraft.getInstance().setScreen(new WarriorSkillTreeScreen(this.menu.getEntityId(), true));
                })
                .bounds(frameLeft + ScreenTabs.TAB3_X, frameTop - ScreenTabs.TAB_H, ScreenTabs.TAB3_W, ScreenTabs.TAB_H)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.ui.perks.tab.tooltip")))
                .build();

        // Botão de lápis ao lado do nome do guerreiro
        WarriorCompanionEntity warrior = getCompanion();
        String warriorName = warrior != null ? warrior.getWarriorName() : WarriorCompanionEntity.DEFAULT_NAME;
        String nameText = "§f" + warriorName;
        int nameW = this.font.width(nameText);
        if (nameW > 78) nameW = 78;
        int pencilX = leftPos + 60 + nameW + 4;
        if (pencilX > leftPos + 142) pencilX = leftPos + 142;

        pencilButton = Button.builder(
                Component.literal("§e✏"),
                btn -> openRenameModal())
                .bounds(pencilX, topPos + 5, 14, 14)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.10")))
                .build();

        // Modal de Renomear Companheiro
        int dialogW = 160;
        int dialogH = 68;
        int dialogX = leftPos + (CONTENT_W - dialogW) / 2;
        int dialogY = topPos + 40;

        String initialName = warrior != null ? warrior.getWarriorName() : "";

        this.renameEditBox = new EditBox(this.font, dialogX + 15, dialogY + 20, dialogW - 30, 16, Component.translatable("epicvanguard.text.warrior_companion_screen.11"));
        this.renameEditBox.setMaxLength(20);
        this.renameEditBox.setValue(initialName);
        this.renameEditBox.setVisible(false);

        this.renameConfirmButton = Button.builder(Component.translatable("epicvanguard.text.warrior_companion_screen.12"), btn -> confirmRename())
                .bounds(dialogX + 15, dialogY + 42, 60, 18)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.13")))
                .build();
        this.renameConfirmButton.visible = false;

        this.renameCancelButton = Button.builder(Component.translatable("epicvanguard.text.warrior_companion_screen.14"), btn -> closeRenameModal())
                .bounds(dialogX + dialogW - 75, dialogY + 42, 60, 18)
                .tooltip(Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.15")))
                .build();
        this.renameCancelButton.visible = false;

        this.addRenderableWidget(tabMochilaButton);
        this.addRenderableWidget(tabHabilidadesButton);
        this.addRenderableWidget(tabTalentosButton);
        this.addRenderableWidget(pencilButton);
        this.addRenderableWidget(modeButton);
        this.addRenderableWidget(cancelButton);
        this.addRenderableWidget(hostilesButton);
        this.addRenderableWidget(passivesButton);
        this.addRenderableWidget(pickupButton);

        this.addRenderableWidget(this.renameEditBox);
        this.addRenderableWidget(this.renameConfirmButton);
        this.addRenderableWidget(this.renameCancelButton);
    }

    /** Clique fora da moldura (não só do conteúdo) é que conta como fora da tela. */
    @Override
    protected boolean hasClickedOutside(double mouseX, double mouseY, int guiLeft, int guiTop, int mouseButton) {
        int fx = leftPos - PAD_X, fy = topPos - PAD_Y;
        return mouseX < fx || mouseY < fy || mouseX >= fx + ScreenTabs.FRAME_W || mouseY >= fy + ScreenTabs.FRAME_H;
    }

    @Override
    protected void renderBg(GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        RenderSystem.setShader(GameRenderer::getPositionTexShader);
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        RenderSystem.setShaderTexture(0, TEXTURE);
        // Moldura do tamanho padrão (estilo do inventário vanilla) e, dentro, o miolo da textura de 224x192
        int fx = leftPos - PAD_X, fy = topPos - PAD_Y;
        int fw = ScreenTabs.FRAME_W, fh = ScreenTabs.FRAME_H;
        guiGraphics.fill(fx, fy, fx + fw, fy + fh, 0xFFC6C6C6);
        guiGraphics.fill(fx, fy, fx + fw - 2, fy + 1, 0xFFFFFFFF);
        guiGraphics.fill(fx, fy, fx + 1, fy + fh - 2, 0xFFFFFFFF);
        guiGraphics.fill(fx + fw - 2, fy + 1, fx + fw, fy + fh, 0xFF373737);
        guiGraphics.fill(fx + 1, fy + fh - 2, fx + fw, fy + fh, 0xFF373737);
        guiGraphics.fill(fx + fw - 2, fy + 1, fx + fw - 1, fy + fh - 1, 0xFF555555);
        guiGraphics.fill(fx + 1, fy + fh - 2, fx + fw - 1, fy + fh - 1, 0xFF555555);
        guiGraphics.blit(TEXTURE, leftPos + 1, topPos + 1, 1, 1, CONTENT_W - 3, CONTENT_H - 3);
        // Espaço do estandarte (só no Porta-estandarte): copia o quadro da mão secundária e o desenho do tear vanilla
        Slot bannerSlot = menu.getBannerSlot();
        if (bannerSlot.isActive()) {
            guiGraphics.blit(TEXTURE, leftPos + bannerSlot.x - 1, topPos + bannerSlot.y - 1, 32, 38, 18, 18);
            if (!bannerSlot.hasItem()) {
                guiGraphics.blit(LOOM_TEXTURE, leftPos + bannerSlot.x, topPos + bannerSlot.y, 176, 0, 16, 16);
            }
        }

        WarriorCompanionEntity warrior = getCompanion();
        if (warrior != null) {
            // 1. Barra de Vida (Painel Direito)
            float hp = Math.max(0.0F, warrior.getHealth());
            float maxHp = Math.max(1.0F, warrior.getMaxHealth());
            float pct = Math.min(1.0F, hp / maxHp);

            int barX = leftPos + 164;
            int barY = topPos + 28;
            int barW = 44;
            int barH = 5;

            // Fundo escuro da barra de vida
            guiGraphics.fill(barX, barY, barX + barW, barY + barH, 0xFF350505);

            // Preenchimento dinâmico
            int filled = (int) (pct * barW);
            if (filled > 0) {
                int fillColor = pct > 0.5F ? 0xFF2ECC71 : (pct > 0.25F ? 0xFFF39C12 : 0xFFE74C3C);
                guiGraphics.fill(barX, barY, barX + filled, barY + barH, fillColor);
            }

            // 2. Barra de Experiência e Nível (Abaixo da Mochila)
            int lvl = warrior.getWarriorLevel();
            int currentXp = warrior.getWarriorExperience();
            int nextXp = WarriorCompanionEntity.getXpForNextLevel(lvl);
            float xpPct = (lvl >= 20) ? 1.0F : (nextXp > 0 ? Math.min(1.0F, (float) currentXp / nextXp) : 0.0F);

            int xpBarX = leftPos + 61;
            int xpBarY = topPos + 85;
            int xpBarW = 88;
            int xpBarH = 5;

            // Borda externa escura com relevo
            guiGraphics.fill(xpBarX - 1, xpBarY - 1, xpBarX + xpBarW + 1, xpBarY + xpBarH + 1, 0xFF373737);
            // Fundo escuro interno
            guiGraphics.fill(xpBarX, xpBarY, xpBarX + xpBarW, xpBarY + xpBarH, 0xFF141A14);

            // Preenchimento de XP
            int fillW = (int) (xpPct * xpBarW);
            if (fillW > 0) {
                if (lvl >= 20) {
                    // Dourado reluzente para nível máximo
                    guiGraphics.fill(xpBarX, xpBarY, xpBarX + fillW, xpBarY + xpBarH, 0xFFFFD700);
                    guiGraphics.fill(xpBarX, xpBarY, xpBarX + fillW, xpBarY + 1, 0xFFFFF2A3);
                } else {
                    // Verde esmeralda de XP Minecraft com brilho superior e sombra inferior
                    guiGraphics.fill(xpBarX, xpBarY, xpBarX + fillW, xpBarY + xpBarH, 0xFF00D836);
                    guiGraphics.fill(xpBarX, xpBarY, xpBarX + fillW, xpBarY + 1, 0xFF80FF80);
                    guiGraphics.fill(xpBarX, xpBarY + xpBarH - 1, xpBarX + fillW, xpBarY + xpBarH, 0xFF009922);
                }
            }
        }
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (isRenaming) {
            return;
        }

        WarriorCompanionEntity warrior = getCompanion();
        String warriorName = warrior != null ? warrior.getWarriorName() : WarriorCompanionEntity.DEFAULT_NAME;

        // Título da coluna de equipamentos
        guiGraphics.drawString(this.font, "Equip.", 12, 8, 0x404040, false);

        // Nome da Companhia (sem o prefixo 'Mochila:' para dar espaço total ao nome)
        String displayName = "§f" + warriorName;
        if (this.font.width(displayName) > 78) {
            displayName = this.font.plainSubstrByWidth(displayName, 70) + "...";
        }
        guiGraphics.drawString(this.font, displayName, 60, 8, 0xFFFFFF, true);
        // Removido o rótulo 'Inventário' para eliminar poluição visual e não encostar na barra de XP

        // Painel Direito: Vida Total da Companhia
        guiGraphics.drawString(this.font, I18n.get("epicvanguard.ui.warrior_companion_screen.4"), 168, 7, 0x404040, false);
        if (warrior != null) {
            int curHp = (int) Math.ceil(warrior.getHealth());
            int maxHp = (int) warrior.getMaxHealth();
            String hpStr = curHp + "/" + maxHp;
            int textW = this.font.width(hpStr);
            guiGraphics.drawString(this.font, hpStr, 186 - (textW / 2), 18, 0x202020, false);

            // Indicador de Nível e Classe acima da barra de XP (centralizado: x=105)
            int lvl = warrior.getWarriorLevel();
            int currentXp = warrior.getWarriorExperience();
            int nextXp = WarriorCompanionEntity.getXpForNextLevel(lvl);
            float xpPct = (lvl >= 20) ? 1.0F : (nextXp > 0 ? Math.min(1.0F, (float) currentXp / nextXp) : 0.0F);

            String title = warrior.getFormattedSpecializationTitle().getString();
            String levelText = I18n.get("epicvanguard.ui.warrior_companion_screen.5") + lvl + "§r §8• " + title;
            int lvlW = this.font.width(levelText);
            // Cabe entre a mochila e o painel da direita (x 59..151); nomes longos (Porta-estandarte) encolhem
            int maxW = 92;
            if (lvlW > maxW) {
                float s = (float) maxW / lvlW;
                guiGraphics.pose().pushPose();
                guiGraphics.pose().translate(105 - maxW / 2.0F, 75 + (9 * (1 - s)) / 2.0F, 0);
                guiGraphics.pose().scale(s, s, 1.0F);
                guiGraphics.drawString(this.font, levelText, 0, 0, 0x404040, false);
                guiGraphics.pose().popPose();
            } else {
                guiGraphics.drawString(this.font, levelText, 105 - (lvlW / 2), 75, 0x404040, false);
            }

            // Texto numérico de XP abaixo da barra (alinhado à direita)
            String xpText;
            if (lvl >= 20) {
                xpText = I18n.get("epicvanguard.ui.warrior_companion_screen.6");
            } else {
                xpText = "§8" + currentXp + "/" + nextXp + I18n.get("epicvanguard.ui.warrior_companion_screen.7") + (int) (xpPct * 100) + "%)";
            }
            int xpW = this.font.width(xpText);
            int xpX = 149 - xpW;
            guiGraphics.drawString(this.font, xpText, xpX, 93, 0x505050, false);
        }
    }

    private WarriorCompanionEntity getCompanion() {
        if (Minecraft.getInstance().level != null) {
            Entity entity = Minecraft.getInstance().level.getEntity(menu.getEntityId());
            if (entity instanceof WarriorCompanionEntity warrior) {
                return warrior;
            }
        }
        return null;
    }

    @Override
    protected void containerTick() {
        super.containerTick();
        // A tela pode abrir antes de o cliente receber o estado novo do guerreiro (ex.: logo após contratar,
        // quando ele vira pacífico). Relê o estado sincronizado para os botões não mostrarem nem reenviarem
        // valores antigos. Logo após um clique, espera o servidor confirmar.
        if (localEditTicks > 0) {
            localEditTicks--;
            return;
        }
        WarriorCompanionEntity warrior = getCompanion();
        if (warrior == null) return;
        int mode = warrior.getCombatMode() % 3;
        if (mode != currentMode) {
            currentMode = mode;
            if (modeButton != null) modeButton.setMessage(Component.translatable(MODE_KEYS[currentMode]));
        }
        if (warrior.isTargetHostiles() != targetHostiles) {
            targetHostiles = warrior.isTargetHostiles();
            if (hostilesButton != null) hostilesButton.setMessage(Component.literal(targetHostiles ? "§c⚔" : "§8⚔"));
        }
        if (warrior.isTargetPassives() != targetPassives) {
            targetPassives = warrior.isTargetPassives();
            if (passivesButton != null) passivesButton.setMessage(Component.literal(targetPassives ? "§6🍖" : "§8🍖"));
        }
        if (warrior.getPickupMode() != pickupMode) {
            pickupMode = warrior.getPickupMode();
            if (pickupButton != null) {
                pickupButton.setMessage(Component.literal(pickupLabel(pickupMode)));
                pickupButton.setTooltip(pickupTooltip(pickupMode));
            }
        }
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float delta) {
        renderBackground(guiGraphics);

        if (isRenaming) {
            // Desenha apenas o fundo da HUD sem renderizar nenhum slot ou item da mochila
            renderBg(guiGraphics, delta, mouseX, mouseY);

            int dialogW = 160;
            int dialogH = 68;
            int dialogX = leftPos + (CONTENT_W - dialogW) / 2;
            int dialogY = topPos + 40;

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(0, 0, 400.0F);

            // Fundo escurecido cobrindo toda a tela
            guiGraphics.fill(0, 0, this.width, this.height, 0xAA000000);

            // Janela modal sólida (borda em relevo e interior escuro opaco)
            guiGraphics.fill(dialogX - 2, dialogY - 2, dialogX + dialogW + 2, dialogY + dialogH + 2, 0xFF101010);
            guiGraphics.fill(dialogX - 1, dialogY - 1, dialogX + dialogW + 1, dialogY + dialogH + 1, 0xFF555555);
            guiGraphics.fill(dialogX, dialogY, dialogX + dialogW, dialogY + dialogH, 0xFF242424);

            // Título do modal
            String modalTitle = I18n.get("epicvanguard.ui.warrior_companion_screen.8");
            int titleW = this.font.width(modalTitle);
            guiGraphics.drawString(this.font, modalTitle, dialogX + (dialogW - titleW) / 2, dialogY + 6, 0xFFFFFF, false);

            // Renderizar componentes do modal
            this.renameEditBox.render(guiGraphics, mouseX, mouseY, delta);
            this.renameConfirmButton.render(guiGraphics, mouseX, mouseY, delta);
            this.renameCancelButton.render(guiGraphics, mouseX, mouseY, delta);

            guiGraphics.pose().popPose();
        } else {
            super.render(guiGraphics, mouseX, mouseY, delta);
            renderTooltip(guiGraphics, mouseX, mouseY);
            if (hoveredSlot == menu.getBannerSlot() && !hoveredSlot.hasItem() && menu.getCarried().isEmpty()) {
                guiGraphics.renderTooltip(this.font, Component.translatable("epicvanguard.ui.banner_slot"), mouseX, mouseY);
            }

            // Tooltip rica ao passar o mouse sobre o nível e a barra de XP
            WarriorCompanionEntity warrior = getCompanion();
            if (warrior != null) {
                int xpAreaX = leftPos + 60;
                int xpAreaY = topPos + 74;
                if (mouseX >= xpAreaX && mouseX <= xpAreaX + 90 && mouseY >= xpAreaY && mouseY <= topPos + 102) {
                    int lvl = warrior.getWarriorLevel();
                    int currentXp = warrior.getWarriorExperience();
                    int nextXp = WarriorCompanionEntity.getXpForNextLevel(lvl);
                    float xpPct = (lvl >= 20) ? 1.0F : (nextXp > 0 ? Math.min(1.0F, (float) currentXp / nextXp) : 0.0F);

                    List<Component> tooltip = new ArrayList<>();
                    tooltip.add(Component.translatable("epicvanguard.text.warrior_companion_screen.16"));
                    tooltip.add(Component.translatable("epicvanguard.text.warrior_companion_screen.17", lvl, warrior.getFormattedSpecializationTitle()));
                    if (lvl >= 20) {
                        tooltip.add(Component.translatable("epicvanguard.text.warrior_companion_screen.18"));
                        tooltip.add(Component.translatable("epicvanguard.text.warrior_companion_screen.19"));
                    } else {
                        tooltip.add(Component.translatable("epicvanguard.text.warrior_companion_screen.20", currentXp, nextXp, (int) (xpPct * 100)));
                        tooltip.add(Component.translatable("epicvanguard.text.warrior_companion_screen.21", (nextXp - currentXp)));
                        tooltip.add(Component.translatable("epicvanguard.text.warrior_companion_screen.22"));
                    }
                    guiGraphics.renderComponentTooltip(this.font, tooltip, mouseX, mouseY);
                }
            }
        }
    }

    private void openRenameModal() {
        this.isRenaming = true;
        WarriorCompanionEntity warrior = getCompanion();
        String curName = warrior != null ? warrior.getWarriorName() : "";
        this.renameEditBox.setValue(curName);
        this.renameEditBox.moveCursorToEnd();
        this.renameEditBox.setVisible(true);
        this.renameConfirmButton.visible = true;
        this.renameCancelButton.visible = true;

        // Oculta botões de fundo para que o mouse não atravesse e não clique neles
        this.modeButton.visible = false;
        this.cancelButton.visible = false;
        this.hostilesButton.visible = false;
        this.passivesButton.visible = false;
        this.pickupButton.visible = false;
        if (this.pencilButton != null) this.pencilButton.visible = false;
        if (this.tabMochilaButton != null) this.tabMochilaButton.visible = false;
        if (this.tabHabilidadesButton != null) this.tabHabilidadesButton.visible = false;

        this.setFocused(this.renameEditBox);
        this.renameEditBox.setFocused(true);
        this.renameEditBox.setCanLoseFocus(false);
    }

    private void closeRenameModal() {
        this.isRenaming = false;
        this.renameEditBox.setVisible(false);
        this.renameConfirmButton.visible = false;
        this.renameCancelButton.visible = false;
        this.renameEditBox.setFocused(false);
        this.renameEditBox.setCanLoseFocus(true);
        this.setFocused(null);

        // Restaura visibilidade de todos os botões do fundo
        this.modeButton.visible = true;
        this.cancelButton.visible = true;
        this.hostilesButton.visible = true;
        this.passivesButton.visible = true;
        this.pickupButton.visible = true;
        if (this.pencilButton != null) {
            this.pencilButton.visible = true;
            updatePencilPosition();
        }
        if (this.tabMochilaButton != null) this.tabMochilaButton.visible = true;
        if (this.tabHabilidadesButton != null) this.tabHabilidadesButton.visible = true;
    }

    private void confirmRename() {
        String newName = this.renameEditBox.getValue().trim();
        if (!newName.isEmpty()) {
            if (newName.length() > 20) {
                newName = newName.substring(0, 20);
            }
            Messages.sendToServer(new PacketRenameWarrior(menu.getEntityId(), newName));
            WarriorCompanionEntity warrior = getCompanion();
            if (warrior != null) {
                warrior.setWarriorName(newName);
            }
        }
        closeRenameModal();
    }

    private void updatePencilPosition() {
        if (this.pencilButton == null) return;
        WarriorCompanionEntity warrior = getCompanion();
        String warriorName = warrior != null ? warrior.getWarriorName() : WarriorCompanionEntity.DEFAULT_NAME;
        String nameText = "§f" + warriorName;
        int nameW = this.font.width(nameText);
        if (nameW > 78) nameW = 78;
        int pencilX = leftPos + 60 + nameW + 4;
        if (pencilX > leftPos + 142) pencilX = leftPos + 142;
        this.pencilButton.setX(pencilX);
        this.pencilButton.setY(topPos + 5);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (isRenaming) {
            if (this.renameConfirmButton.mouseClicked(mouseX, mouseY, button)) return true;
            if (this.renameCancelButton.mouseClicked(mouseX, mouseY, button)) return true;
            if (this.renameEditBox.mouseClicked(mouseX, mouseY, button)) {
                this.setFocused(this.renameEditBox);
                this.renameEditBox.setFocused(true);
                return true;
            }
            return true; // Bloqueia 100% de qualquer clique fora do modal
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (isRenaming) {
            if (this.renameConfirmButton.mouseReleased(mouseX, mouseY, button)) return true;
            if (this.renameCancelButton.mouseReleased(mouseX, mouseY, button)) return true;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (isRenaming) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (isRenaming) {
            if (keyCode == 257 || keyCode == 335) { // Enter / Numpad Enter
                confirmRename();
                return true;
            }
            if (keyCode == 256) { // Escape
                closeRenameModal();
                return true;
            }
            if (this.renameEditBox.keyPressed(keyCode, scanCode, modifiers)) {
                return true;
            }
            return true; // Previne que tecla de inventário ('E') feche a tela
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char codePoint, int modifiers) {
        if (isRenaming) {
            if (this.renameEditBox.charTyped(codePoint, modifiers)) {
                return true;
            }
            return true;
        }
        return super.charTyped(codePoint, modifiers);
    }

    private static String pickupLabel(int mode) {
        return switch (mode) {
            case WarriorCompanionEntity.PICKUP_ALL -> "§a✋";
            default -> "§8✋";
        };
    }

    private static Tooltip pickupTooltip(int mode) {
        String state = switch (mode) {
            case WarriorCompanionEntity.PICKUP_ALL -> "epicvanguard.text.warrior_companion_screen.pickup.all";
            default -> "epicvanguard.text.warrior_companion_screen.pickup.off";
        };
        return Tooltip.create(Component.translatable("epicvanguard.text.warrior_companion_screen.pickup")
                .append("\n").append(Component.translatable(state)));
    }
}
