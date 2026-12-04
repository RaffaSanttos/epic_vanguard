package io.github.raffasanttos.epicvanguard.inventory;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import io.github.raffasanttos.epicvanguard.EpicVanguardMod;
import io.github.raffasanttos.epicvanguard.compat.epicfight.EpicFightCompat;

/**
 * Inventário do Guerreiro Companheiro (Epic Vanguard).
 *
 * Layout dos 22 slots:
 *   0  – Elmo          (ArmorItem HELMET)
 *   1  – Peitoral      (ArmorItem CHESTPLATE)
 *   2  – Calças        (ArmorItem LEGGINGS)
 *   3  – Botas         (ArmorItem BOOTS)
 *   4  – Arma Principal (Espadas, Machados, Arcos, etc.)
 *   5  – Arma Secundária / Escudo (Escudos, Armas secundárias)
 *   6–20 – Mochila livre (15 slots - aceita qualquer item comum)
 *   21 – Estandarte do Porta-estandarte (aparece nas costas)
 */
public class WarriorInventory extends SimpleContainer {

    public static final int SLOT_HELMET         = 0;
    public static final int SLOT_CHEST          = 1;
    public static final int SLOT_LEGS           = 2;
    public static final int SLOT_BOOTS          = 3;
    public static final int SLOT_WEAPON_MAIN    = 4;
    public static final int SLOT_WEAPON_OFF     = 5;
    public static final int SLOT_BACKPACK_START = 6;
    public static final int SLOT_BACKPACK_END   = 20;

    public static final int SLOT_BANNER         = 21;

    private static final int SIZE = 22;

    public WarriorInventory() {
        super(SIZE);
    }

    public static boolean isArmorForSlot(ItemStack stack, EquipmentSlot slot) {
        if (stack.isEmpty()) return false;
        if (stack.getItem() instanceof ArmorItem armor) {
            return armor.getEquipmentSlot() == slot;
        }
        return LivingEntity.getEquipmentSlotForItem(stack) == slot;
    }

    public static boolean isWeaponOrShield(ItemStack stack) {
        if (stack.isEmpty()) return false;
        Item item = stack.getItem();
        if (item instanceof net.minecraft.world.item.ArmorItem) return false; // armadura nunca é arma

        if (item instanceof SwordItem ||
            item instanceof AxeItem ||
            item instanceof ShieldItem ||
            item instanceof BowItem ||
            item instanceof CrossbowItem ||
            item instanceof TridentItem) {
            return true;
        }

        // Tags de armas do Minecraft
        if (stack.is(ItemTags.SWORDS) || stack.is(ItemTags.AXES)) {
            return true;
        }

        // Compatibilidade com armas do Epic Fight (classe isolada: só carrega se o mod estiver presente)
        if (EpicVanguardMod.isEpicFightLoaded() && EpicFightCompat.isEpicFightWeapon(stack)) {
            return true;
        }

        // Itens que possuem dano de ataque (ex: armas de outros mods)
        var modifiers = stack.getAttributeModifiers(EquipmentSlot.MAINHAND);
        if (modifiers.containsKey(Attributes.ATTACK_DAMAGE)) {
            for (var mod : modifiers.get(Attributes.ATTACK_DAMAGE)) {
                if (mod.getAmount() > 1.0D) {
                    return true;
                }
            }
        }

        return false;
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (stack.isEmpty()) return true;
        return switch (slot) {
            case SLOT_HELMET -> isArmorForSlot(stack, EquipmentSlot.HEAD);
            case SLOT_CHEST  -> isArmorForSlot(stack, EquipmentSlot.CHEST);
            case SLOT_LEGS   -> isArmorForSlot(stack, EquipmentSlot.LEGS);
            case SLOT_BOOTS  -> isArmorForSlot(stack, EquipmentSlot.FEET);
            case SLOT_WEAPON_MAIN -> isWeaponOrShield(stack);
            case SLOT_WEAPON_OFF -> isWeaponOrShield(stack);
            case SLOT_BANNER -> stack.getItem() instanceof net.minecraft.world.item.BannerItem;
            default          -> true; // slots 6-20 (mochila) aceitam qualquer item
        };
    }

    public void saveToNBT(CompoundTag tag) {
        ListTag listTag = new ListTag();
        for (int i = 0; i < SIZE; i++) {
            ItemStack stack = this.getItem(i);
            if (!stack.isEmpty()) {
                CompoundTag slotTag = new CompoundTag();
                slotTag.putByte("Slot", (byte) i);
                stack.save(slotTag);
                listTag.add(slotTag);
            }
        }
        tag.put("Items", listTag);
    }

    public void loadFromNBT(CompoundTag tag) {
        for (int i = 0; i < SIZE; i++) {
            this.setItem(i, ItemStack.EMPTY);
        }

        ListTag listTag = tag.getList("Items", Tag.TAG_COMPOUND);
        for (int i = 0; i < listTag.size(); i++) {
            CompoundTag slotTag = listTag.getCompound(i);
            int slot = slotTag.getByte("Slot") & 0xFF;
            if (slot < SIZE) {
                this.setItem(slot, ItemStack.of(slotTag));
            }
        }
    }

    /**
     * Tenta adicionar um item aos slots de mochila (6 a 20).
     * Retorna a quantidade ou ItemStack restante que não coube.
     */
    public ItemStack addItemToBackpack(ItemStack stack) {
        if (stack.isEmpty()) return ItemStack.EMPTY;
        ItemStack toInsert = stack.copy();

        // 1. Tenta mesclar com stacks existentes na mochila
        for (int i = SLOT_BACKPACK_START; i <= SLOT_BACKPACK_END; i++) {
            ItemStack existing = this.getItem(i);
            if (!existing.isEmpty() && ItemStack.isSameItemSameTags(existing, toInsert)) {
                int max = Math.min(this.getMaxStackSize(), existing.getMaxStackSize());
                int available = max - existing.getCount();
                if (available > 0) {
                    int add = Math.min(available, toInsert.getCount());
                    existing.grow(add);
                    toInsert.shrink(add);
                    this.setChanged();
                    if (toInsert.isEmpty()) {
                        return ItemStack.EMPTY;
                    }
                }
            }
        }

        // 2. Tenta colocar em slots vazios da mochila
        for (int i = SLOT_BACKPACK_START; i <= SLOT_BACKPACK_END; i++) {
            ItemStack existing = this.getItem(i);
            if (existing.isEmpty()) {
                int max = Math.min(this.getMaxStackSize(), toInsert.getMaxStackSize());
                int add = Math.min(max, toInsert.getCount());
                ItemStack placed = toInsert.split(add);
                this.setItem(i, placed);
                if (toInsert.isEmpty()) {
                    return ItemStack.EMPTY;
                }
            }
        }

        return toInsert;
    }

    public boolean canHoldInBackpack(ItemStack stack) {
        if (stack.isEmpty()) return false;
        for (int i = SLOT_BACKPACK_START; i <= SLOT_BACKPACK_END; i++) {
            ItemStack existing = this.getItem(i);
            if (existing.isEmpty()) return true;
            if (ItemStack.isSameItemSameTags(existing, stack) && existing.getCount() < Math.min(this.getMaxStackSize(), existing.getMaxStackSize())) {
                return true;
            }
        }
        return false;
    }
}
