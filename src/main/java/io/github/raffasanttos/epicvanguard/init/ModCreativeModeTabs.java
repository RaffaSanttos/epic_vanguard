package io.github.raffasanttos.epicvanguard.init;

import io.github.raffasanttos.epicvanguard.EpicVanguardMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class ModCreativeModeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, EpicVanguardMod.MOD_ID);

    public static final RegistryObject<CreativeModeTab> VANGUARD_TAB = CREATIVE_MODE_TABS.register("vanguard_tab",
            () -> CreativeModeTab.builder()
                    .icon(() -> new ItemStack(ModItems.VANGUARD_POINT.get()))
                    .title(Component.translatable("itemGroup.epicvanguard.vanguard_tab"))
                    .displayItems((parameters, output) -> {
                        // Com o Aincrad Market as moedas de Col substituem a Moeda de Ouro.
                        if (!io.github.raffasanttos.epicvanguard.compat.Currency.col()) output.accept(ModItems.GOLD_COIN.get());
                        output.accept(ModItems.VANGUARD_POINT.get());
                        output.accept(ModItems.VANGUARD_HORN.get());
                        output.accept(ModItems.BERSERKER_SPAWN_EGG.get());
                        output.accept(ModItems.GUARDIAN_SPAWN_EGG.get());
                        output.accept(ModItems.DUELIST_SPAWN_EGG.get());
                        output.accept(ModItems.ARCHER_SPAWN_EGG.get());
                        output.accept(ModItems.STANDARD_BEARER_SPAWN_EGG.get());
                    })
                    .build());
}
