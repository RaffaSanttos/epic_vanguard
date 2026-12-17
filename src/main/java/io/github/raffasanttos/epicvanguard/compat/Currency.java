package io.github.raffasanttos.epicvanguard.compat;

import io.github.raffasanttos.epicvanguard.init.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;

/**
 * Dinheiro do Vanguard. Sozinho: Moedas de Ouro (valor 1 cada). Com o Aincrad Market: moedas de Col,
 * e os preços (definidos em Moedas de Ouro) viram Col × colPerGoldCoin. Valores sempre em "unidades" deste dinheiro.
 */
public final class Currency {
    private Currency() {}

    public static boolean col() {
        return MarketBridge.active();
    }

    /** Valor de uma unidade do item (0 = não serve como dinheiro). */
    public static long unit(ItemStack stack) {
        if (stack.isEmpty()) return 0;
        if (col()) return MarketBridge.coinValue(stack);
        return stack.is(ModItems.GOLD_COIN.get()) ? 1 : 0;
    }

    public static boolean accepts(ItemStack stack) {
        return unit(stack) > 0;
    }

    /** Preço definido em Moedas de Ouro, no dinheiro atual. */
    public static long price(int goldCoins) {
        return col() ? goldCoins * MarketBridge.colPerCoin() : goldCoins;
    }

    /** Dinheiro no inventário principal e na mão secundária. */
    public static long held(Player player) {
        if (col()) return MarketBridge.coinTotal(player);
        long total = 0;
        for (ItemStack s : stacks(player)) if (s.is(ModItems.GOLD_COIN.get())) total += s.getCount();
        return total;
    }

    /** Paga do inventário (troco em moedas de Col). false e nada muda se não bastar. */
    public static boolean pay(ServerPlayer player, long amount) {
        if (amount <= 0 || player.isCreative()) return true;
        if (col()) return MarketBridge.pay(player, amount);
        if (held(player) < amount) return false;
        long left = amount;
        for (ItemStack s : stacks(player)) {
            if (left <= 0) break;
            if (!s.is(ModItems.GOLD_COIN.get())) continue;
            int take = (int) Math.min(left, s.getCount());
            s.shrink(take);
            left -= take;
        }
        player.getInventory().setChanged();
        return true;
    }

    /** Devolve dinheiro (troco) ao jogador. */
    public static void refund(ServerPlayer player, long amount) {
        if (amount <= 0) return;
        if (col()) {
            MarketBridge.give(player, amount);
            return;
        }
        ItemStack s = new ItemStack(ModItems.GOLD_COIN.get(), (int) Math.min(amount, 64 * 36));
        if (!player.getInventory().add(s) && !s.isEmpty()) player.drop(s, false);
    }

    /** "2.000 Col" ou "20 Moedas de Ouro", traduzido no cliente (para mensagens do servidor). */
    public static Component component(long amount) {
        String n = NumberFormat.getIntegerInstance().format(amount);
        return Component.translatable(col() ? "epicvanguard.currency.col" : "epicvanguard.currency.gold", n);
    }

    /** Mesmo texto, já como String (telas do cliente). */
    public static String format(long amount) {
        return component(amount).getString();
    }

    private static List<ItemStack> stacks(Player player) {
        List<ItemStack> list = new ArrayList<>(player.getInventory().items);
        list.addAll(player.getInventory().offhand);
        return list;
    }
}
