package io.github.raffasanttos.epicvanguard.compat;

import io.github.raffasanttos.epicvanguard.init.ModItems;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * Ponte opcional com o Aincrad Market (por reflexão, sem dependência): a parte do recrutamento que faltar
 * em Moedas de Ouro pode ser paga em Col, pelo valor de mercado da moeda.
 */
public final class MarketBridge {
    private static Method balance, withdraw, value, enabled, clientBalance;
    private static boolean checked;

    private MarketBridge() {}

    private static boolean init() {
        if (!checked) {
            checked = true;
            if (ModList.get().isLoaded("aincradmarket")) {
                try {
                    Class<?> api = Class.forName("io.github.raffasanttos.aincradmarket.api.MarketApi");
                    balance = api.getMethod("balance", ServerPlayer.class);
                    withdraw = api.getMethod("withdraw", ServerPlayer.class, long.class);
                    value = api.getMethod("value", Item.class);
                    enabled = api.getMethod("vanguardRecruitWithCol");
                } catch (ReflectiveOperationException | LinkageError e) {
                    balance = null;
                }
            }
        }
        return balance != null;
    }

    /** Mercado instalado, opção ligada e a moeda tem valor. */
    public static boolean active() {
        try {
            return init() && (boolean) enabled.invoke(null) && coinValue() > 0;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /** Valor de uma Moeda de Ouro em Col. */
    public static long coinValue() {
        if (!init()) return 0;
        try {
            return (long) value.invoke(null, ModItems.GOLD_COIN.get());
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0;
        }
    }

    /** Col necessário para cobrir tantas moedas. */
    public static long colFor(int coins) {
        return coins <= 0 ? 0 : coinValue() * coins;
    }

    public static long balance(ServerPlayer p) {
        if (!init()) return 0;
        try {
            return (long) balance.invoke(null, p);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0;
        }
    }

    public static boolean withdraw(ServerPlayer p, long amount) {
        if (!init()) return false;
        try {
            return (boolean) withdraw.invoke(null, p, amount);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return false;
        }
    }

    /** Saldo no cliente (para a tela do contrato). */
    public static long clientBalance() {
        if (!init()) return 0;
        try {
            if (clientBalance == null) {
                clientBalance = Class.forName("io.github.raffasanttos.aincradmarket.client.ClientMarket").getMethod("balance");
            }
            return (long) clientBalance.invoke(null);
        } catch (ReflectiveOperationException | LinkageError | RuntimeException e) {
            return 0;
        }
    }
}
