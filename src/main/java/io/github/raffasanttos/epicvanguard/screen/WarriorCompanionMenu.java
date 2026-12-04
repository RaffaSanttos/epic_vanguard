package io.github.raffasanttos.epicvanguard.screen;

import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.init.ModMenus;
import io.github.raffasanttos.epicvanguard.inventory.WarriorInventory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.ItemStack;

public class WarriorCompanionMenu extends AbstractContainerMenu {
    private final int entityId;
    private final WarriorInventory warriorInv;
    /** Posição do espaço do estandarte na lista de slots (depois do inventário do jogador). */
    private static final int BANNER_MENU_SLOT = 57;
    private final boolean standardBearer;

    public WarriorCompanionMenu(int containerId, Inventory playerInv, FriendlyByteBuf extraData) {
        this(containerId, playerInv, extraData.readInt());
    }

    public WarriorCompanionMenu(int containerId, Inventory playerInv, int entityId) {
        super(ModMenus.WARRIOR_COMPANION_MENU.get(), containerId);
        this.entityId = entityId;

        Player player = playerInv.player;
        Entity entity = player.level().getEntity(entityId);
        this.standardBearer = entity instanceof WarriorCompanionEntity w
                && w.getSpecialization() == WarriorCompanionEntity.SPEC_STANDARD_BEARER;
        if (entity instanceof WarriorCompanionEntity warrior) {
            this.warriorInv = warrior.getWarriorInventory();
            if (!player.level().isClientSide) {
                warrior.setInventoryOpenPlayer(player);
            }
        } else {
            this.warriorInv = new WarriorInventory();
        }

        // ── Equipment Slots (Left Panel) ───────────────────────────────────────
        // Slot 0 – Helmet (x=13, y=21)
        this.addSlot(new Slot(this.warriorInv, WarriorInventory.SLOT_HELMET, 13, 21) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return WarriorInventory.isArmorForSlot(stack, EquipmentSlot.HEAD);
            }
        });
        // Slot 1 – Chestplate (x=13, y=39)
        this.addSlot(new Slot(this.warriorInv, WarriorInventory.SLOT_CHEST, 13, 39) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return WarriorInventory.isArmorForSlot(stack, EquipmentSlot.CHEST);
            }
        });
        // Slot 2 – Leggings (x=13, y=57)
        this.addSlot(new Slot(this.warriorInv, WarriorInventory.SLOT_LEGS, 13, 57) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return WarriorInventory.isArmorForSlot(stack, EquipmentSlot.LEGS);
            }
        });
        // Slot 3 – Boots (x=13, y=75)
        this.addSlot(new Slot(this.warriorInv, WarriorInventory.SLOT_BOOTS, 13, 75) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return WarriorInventory.isArmorForSlot(stack, EquipmentSlot.FEET);
            }
        });
        // Slot 4 – Main Weapon (x=33, y=21)
        this.addSlot(new Slot(this.warriorInv, WarriorInventory.SLOT_WEAPON_MAIN, 33, 21) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return WarriorInventory.isWeaponOrShield(stack);
            }
        });
        // Slot 5 – Off Weapon / Shield (x=33, y=39)
        this.addSlot(new Slot(this.warriorInv, WarriorInventory.SLOT_WEAPON_OFF, 33, 39) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return WarriorInventory.isWeaponOrShield(stack);
            }
        });

        // ── Backpack slots 6-20 (5 cols x 3 rows, starting x=61, y=21) ────────
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 5; col++) {
                int slotIndex = WarriorInventory.SLOT_BACKPACK_START + row * 5 + col;
                this.addSlot(new Slot(this.warriorInv, slotIndex, 61 + col * 18, 21 + row * 18));
            }
        }

        // ── Player inventory (9 cols x 3 rows, x=32, y=109) ───────────────────
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInv, col + row * 9 + 9, 32 + col * 18, 109 + row * 18));
            }
        }

        // ── Player hotbar (9 cols x 1 row, x=32, y=167) ───────────────────────
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInv, col, 32 + col * 18, 167));
        }

        // ── Estandarte (x=33, y=57), só no Porta-estandarte ───────────────────
        this.addSlot(new Slot(this.warriorInv, WarriorInventory.SLOT_BANNER, 33, 57) {
            @Override
            public boolean mayPlace(ItemStack stack) {
                return standardBearer && stack.getItem() instanceof BannerItem;
            }

            @Override
            public int getMaxStackSize() {
                return 1;
            }

            @Override
            public boolean isActive() {
                return standardBearer;
            }
        });
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            itemstack = stackInSlot.copy();

            int warriorSlots = 21; // indices 0 a 20
            int playerInvStart = 21;
            int playerInvEnd = BANNER_MENU_SLOT;

            if (index < warriorSlots || index == BANNER_MENU_SLOT) {
                // Do Guerreiro -> Vai para o Inventário do Jogador
                if (!this.moveItemStackTo(stackInSlot, playerInvStart, playerInvEnd, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // Do Jogador -> Vai para o Guerreiro com roteamento inteligente
                boolean moved = false;

                // 1. Armaduras vão diretamente para seus respectivos slots de armadura (0-3)
                if (WarriorInventory.isArmorForSlot(stackInSlot, EquipmentSlot.HEAD)) {
                    moved = this.moveItemStackTo(stackInSlot, WarriorInventory.SLOT_HELMET, WarriorInventory.SLOT_HELMET + 1, false);
                } else if (WarriorInventory.isArmorForSlot(stackInSlot, EquipmentSlot.CHEST)) {
                    moved = this.moveItemStackTo(stackInSlot, WarriorInventory.SLOT_CHEST, WarriorInventory.SLOT_CHEST + 1, false);
                } else if (WarriorInventory.isArmorForSlot(stackInSlot, EquipmentSlot.LEGS)) {
                    moved = this.moveItemStackTo(stackInSlot, WarriorInventory.SLOT_LEGS, WarriorInventory.SLOT_LEGS + 1, false);
                } else if (WarriorInventory.isArmorForSlot(stackInSlot, EquipmentSlot.FEET)) {
                    moved = this.moveItemStackTo(stackInSlot, WarriorInventory.SLOT_BOOTS, WarriorInventory.SLOT_BOOTS + 1, false);
                }
                // 2. Armas / Escudos vão diretamente para os slots de mãos (4 e 5)
                else if (WarriorInventory.isWeaponOrShield(stackInSlot)) {
                    // Tenta colocar na Arma Principal (Slot 4)
                    moved = this.moveItemStackTo(stackInSlot, WarriorInventory.SLOT_WEAPON_MAIN, WarriorInventory.SLOT_WEAPON_MAIN + 1, false);
                    // Se não couber e ainda houver itens, tenta colocar na Arma Secundária / Escudo (Slot 5)
                    if (!stackInSlot.isEmpty() && !moved) {
                        moved = this.moveItemStackTo(stackInSlot, WarriorInventory.SLOT_WEAPON_OFF, WarriorInventory.SLOT_WEAPON_OFF + 1, false);
                    }
                }

                // Estandarte vai para as costas do Porta-estandarte
                else if (stackInSlot.getItem() instanceof BannerItem) {
                    moved = this.moveItemStackTo(stackInSlot, BANNER_MENU_SLOT, BANNER_MENU_SLOT + 1, false);
                }

                // 3. Se não couber nos slots de equipamento OU se for qualquer outro item comum (comida, blocos, etc.),
                // vai direto para a Mochila (slots 6 a 20)
                if (!stackInSlot.isEmpty() && !moved) {
                    if (!this.moveItemStackTo(stackInSlot, WarriorInventory.SLOT_BACKPACK_START, WarriorInventory.SLOT_BACKPACK_END + 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return itemstack;
    }

    @Override
    public boolean stillValid(Player player) {
        Entity entity = player.level().getEntity(entityId);
        if (entity instanceof WarriorCompanionEntity warrior && warrior.isAlive() && warrior.distanceTo(player) < 8.0F) {
            if (!player.level().isClientSide) {
                // Inventário de guerreiro recrutado só fica aberto para o dono
                if (warrior.isRecruited() && !warrior.isOwner(player)) return false;
                warrior.setInventoryOpenPlayer(player);
            }
            return true;
        }
        return false;
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        if (!player.level().isClientSide) {
            Entity entity = player.level().getEntity(entityId);
            if (entity instanceof WarriorCompanionEntity warrior) {
                warrior.clearInventoryOpenPlayer(player);
            }
        }
    }

    public Slot getBannerSlot() {
        return this.slots.get(BANNER_MENU_SLOT);
    }

    public int getEntityId() {
        return entityId;
    }
}
