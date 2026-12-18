package io.github.raffasanttos.epicvanguard.compat;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.ForgeRegistries;

/**
 * Integração opcional com o Souls Like Universe (mod id {@code slu}), sem dependência de compilação.
 *
 * <p>No SLU a Repairstone ({@code slu:repairstone}) é o material de reparo das armas, escudos e armaduras
 * do próprio mod (é o que o {@code isValidRepairItem} delas aceita na bigorna, 25% por pedra). Alguns itens
 * do SLU usam outro material; para não deixar o guerreiro sem consertar uma peça do SLU, a pedra também vale
 * para qualquer item danificável com id {@code slu:*}. Sem o SLU instalado nada disso é usado.</p>
 */
public final class SluRepairCompat {

    private SluRepairCompat() {}

    public static final String MOD_ID = "slu";
    public static final ResourceLocation REPAIR_STONE_ID = new ResourceLocation(MOD_ID, "repairstone");

    private static Boolean loaded;
    private static Item repairStone;

    private static boolean isLoaded() {
        if (loaded == null) {
            loaded = ModList.get() != null && ModList.get().isLoaded(MOD_ID);
        }
        return loaded;
    }

    /** O item Repairstone do SLU, ou null sem o SLU. */
    public static Item repairStone() {
        if (repairStone == null && isLoaded()) {
            Item item = ForgeRegistries.ITEMS.getValue(REPAIR_STONE_ID);
            if (item != null && item != net.minecraft.world.item.Items.AIR) repairStone = item;
        }
        return repairStone;
    }

    /** True se {@code material} é a Repairstone e {@code toRepair} é um item do SLU. */
    public static boolean repairsSluItem(ItemStack toRepair, ItemStack material) {
        Item stone = repairStone();
        if (stone == null || material.isEmpty() || !material.is(stone)) return false;
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(toRepair.getItem());
        return id != null && MOD_ID.equals(id.getNamespace());
    }
}
