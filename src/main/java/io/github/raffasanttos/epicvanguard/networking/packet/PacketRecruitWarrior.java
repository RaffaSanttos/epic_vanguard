package io.github.raffasanttos.epicvanguard.networking.packet;

import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.init.ModItems;
import io.github.raffasanttos.epicvanguard.screen.WarriorCompanionMenu;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkHooks;

import java.util.function.Supplier;

public class PacketRecruitWarrior {
    private final int entityId;

    public PacketRecruitWarrior(int entityId) {
        this.entityId = entityId;
    }

    public PacketRecruitWarrior(FriendlyByteBuf buf) {
        this.entityId = buf.readInt();
    }

    public void toBytes(FriendlyByteBuf buf) {
        buf.writeInt(entityId);
    }

    public boolean handle(Supplier<NetworkEvent.Context> supplier) {
        NetworkEvent.Context context = supplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;

            // Precisa existir, estar vivo e perto; durante um duelo só vale vencer o duelo
            WarriorCompanionEntity warrior = io.github.raffasanttos.epicvanguard.networking.PacketGuards.nearbyWarrior(player, entityId);
            if (warrior == null) return;

            if (warrior.isRecruited() || warrior.isDuelMode() || warrior.distanceTo(player) > 8.0F) return;

            // Preço em Moedas de Ouro; com o Aincrad Market vira Col e só se paga com moedas de Col.
            long cost = io.github.raffasanttos.epicvanguard.compat.Currency.price(warrior.getRecruitCost());
            boolean paid = cost <= 0 || io.github.raffasanttos.epicvanguard.compat.Currency.pay(player, cost);
            if (paid) {
                warrior.setOwnerUUID(player.getUUID());
                warrior.setRecruited(true);
                warrior.applyRecruitDefaults(); // Seguir + pacífico
                if (warrior.isPrisoner()) {
                    warrior.setPrisoner(false);
                    warrior.removeEffect(net.minecraft.world.effect.MobEffects.WEAKNESS);
                    warrior.setHealth(warrior.getMaxHealth());
                }
                warrior.updateSavedData(); // registra já (o /companions e o resgate do Seguir não esperam os 10 s)

                if (player.level() instanceof ServerLevel serverLevel) {
                    serverLevel.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                            warrior.getX(), warrior.getY() + 1.0D, warrior.getZ(),
                            20, 0.5D, 0.5D, 0.5D, 0.05D);
                    serverLevel.playSound(null, warrior.blockPosition(), SoundEvents.PLAYER_LEVELUP, SoundSource.PLAYERS, 1.0F, 1.0F);
                }

                player.sendSystemMessage(Component.translatable("epicvanguard.text.packet_recruit_warrior.1", warrior.getWarriorName()));

                // Abre a tela de gerenciamento do guerreiro
                NetworkHooks.openScreen(player, new SimpleMenuProvider(
                        (id, inv, p) -> new WarriorCompanionMenu(id, inv, warrior.getId()),
                        Component.translatable("epicvanguard.text.warrior_companion_entity.11", warrior.getWarriorName())
                ), buf -> buf.writeInt(warrior.getId()));
            } else {
                player.sendSystemMessage(Component.translatable("epicvanguard.text.packet_recruit_warrior.2",
                        io.github.raffasanttos.epicvanguard.compat.Currency.component(cost), warrior.getWarriorName()));
            }
        });
        return true;
    }

    /** Dinheiro do jogador no inventário (Moedas de Ouro, ou Col em moedas com o Aincrad Market). */
    public static int countGoldCoins(ServerPlayer player) {
        return (int) Math.min(Integer.MAX_VALUE, io.github.raffasanttos.epicvanguard.compat.Currency.held(player));
    }

    /** Paga do inventário; criativo não paga. */
    public static boolean consumeGoldCoins(ServerPlayer player, int amount) {
        return io.github.raffasanttos.epicvanguard.compat.Currency.pay(player, amount);
    }
}
