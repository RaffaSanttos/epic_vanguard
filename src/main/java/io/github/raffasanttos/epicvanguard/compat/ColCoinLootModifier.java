package io.github.raffasanttos.epicvanguard.compat;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.raffasanttos.epicvanguard.EpicVanguardMod;
import io.github.raffasanttos.epicvanguard.init.ModItems;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraftforge.common.loot.IGlobalLootModifier;
import net.minecraftforge.common.loot.LootModifier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.NotNull;

/** Com o Aincrad Market, qualquer Moeda de Ouro gerada em loot vira moedas de Col do mesmo valor. */
public class ColCoinLootModifier extends LootModifier {
    public static final DeferredRegister<Codec<? extends IGlobalLootModifier>> SERIALIZERS =
            DeferredRegister.create(ForgeRegistries.Keys.GLOBAL_LOOT_MODIFIER_SERIALIZERS, EpicVanguardMod.MOD_ID);

    public static final RegistryObject<Codec<ColCoinLootModifier>> CODEC = SERIALIZERS.register("col_coins",
            () -> RecordCodecBuilder.create(inst -> codecStart(inst).apply(inst, ColCoinLootModifier::new)));

    public ColCoinLootModifier(LootItemCondition[] conditions) {
        super(conditions);
    }

    public static void register(IEventBus modBus) {
        SERIALIZERS.register(modBus);
    }

    @Override
    protected @NotNull ObjectArrayList<ItemStack> doApply(ObjectArrayList<ItemStack> loot, LootContext context) {
        if (!Currency.col()) return loot;
        long gold = 0;
        for (int i = loot.size() - 1; i >= 0; i--) {
            ItemStack s = loot.get(i);
            if (s.is(ModItems.GOLD_COIN.get())) {
                gold += s.getCount();
                loot.remove(i);
            }
        }
        if (gold > 0) loot.addAll(MarketBridge.stacks(Currency.price((int) gold)));
        return loot;
    }

    @Override
    public Codec<? extends IGlobalLootModifier> codec() {
        return CODEC.get();
    }
}
