package io.github.raffasanttos.epicvanguard.compat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;
import java.util.Collections;
import java.util.List;

/**
 * Ponte opcional com o Aincrad Market (por reflexão, sem dependência). Com o mercado instalado e a opção ligada,
 * as moedas de Col substituem a Moeda de Ouro em tudo (ver {@link Currency}).
 */
public final class MarketBridge {
    private static Method enabled, colPerCoin, coinValue, coinTotal, pay, give, stacks;
    private static boolean checked;

    private MarketBridge() {}

    private static boolean init() {
        if (!checked) {
            checked = true;
            if (ModList.get() != null && ModList.get().isLoaded("aincradmarket")) {
                try {
                    Class<?> api = Class.forName("io.github.raffasanttos.aincradmarket.api.MarketApi");
                    enabled = api.getMethod("vanguardRecruitWithCol");
                    colPerCoin = api.getMethod("vanguardColPerCoin");
                    coinValue = api.getMethod("coinValue", ItemStack.class);
                    coinTotal = api.getMethod("coinTotal", Player.class);
                    pay = api.getMethod("payWithCoins", ServerPlayer.class, long.class);
                    give = api.getMethod("giveCoins", ServerPlayer.class, long.class);
                    stacks = api.getMethod("coinStacks", long.class);
                } catch (ReflectiveOperationException | LinkageError e) {
                    // Mercado antigo, sem moedas de Col: o Vanguard continua com a Moeda de Ouro.
                    enabled = null;
                }
            }
        }
        return enabled != null;
    }

    /** Mercado com moedas de Col instalado e a opção ligada. */
    public static boolean active() {
        try {
            return init() && (boolean) enabled.invoke(null);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /** Col por Moeda de Ouro (preços do Vanguard em Col = moedas × isto). */
    public static long colPerCoin() {
        try {
            return init() ? Math.max(1L, (long) colPerCoin.invoke(null)) : 1L;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 1L;
        }
    }

    public static long coinValue(ItemStack stack) {
        try {
            return init() ? (long) coinValue.invoke(null, stack) : 0L;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0L;
        }
    }

    public static long coinTotal(Player player) {
        try {
            return init() ? (long) coinTotal.invoke(null, player) : 0L;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0L;
        }
    }

    public static boolean pay(ServerPlayer player, long amount) {
        try {
            return init() && (boolean) pay.invoke(null, player, amount);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    public static void give(ServerPlayer player, long amount) {
        try {
            if (init() && amount > 0) give.invoke(null, player, amount);
        } catch (ReflectiveOperationException | RuntimeException ignored) {
        }
    }

    @SuppressWarnings("unchecked")
    public static List<ItemStack> stacks(long amount) {
        try {
            return init() ? (List<ItemStack>) stacks.invoke(null, amount) : Collections.emptyList();
        } catch (ReflectiveOperationException | RuntimeException e) {
            return Collections.emptyList();
        }
    }
}
