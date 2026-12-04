package io.github.raffasanttos.epicvanguard.entity.util;

import io.github.raffasanttos.epicvanguard.config.EpicVanguardConfig;
import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.WarriorPerk;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;

import javax.annotation.Nullable;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;

/** Passivas de classe e efeitos dos talentos ({@link WarriorPerk}) em combate. */
public final class WarriorTalents {

    // Marcas com prazo (tempo do mundo), guardadas na própria entidade
    private static final String INSPIRED_UNTIL = "EpicVanguardInspiredUntil";
    private static final String LEARNING_UNTIL = "EpicVanguardLearningUntil";
    private static final String MARK_UNTIL = "EpicVanguardMarkUntil";
    private static final String MARK_OWNER = "EpicVanguardMarkOwner";

    private static final double BODYGUARD_RANGE = 6.0D;
    private static final float BODYGUARD_SHARE = 0.25F;

    private WarriorTalents() {}

    // ── Passivas (com o talento que melhora cada uma) ────────────────────────

    /** Berserker: chance de crítico. Config em 0 desliga. */
    public static float critChance(WarriorCompanionEntity w) {
        float base = EpicVanguardConfig.berserkerCritChance();
        return base <= 0.0F ? 0.0F : base + (w.hasPerk(WarriorPerk.CRITICAL_HIT) ? 0.10F : 0.0F);
    }

    /** Duelista: chance de esquiva; com Reflexos, pelo menos metade dos projéteis. Config em 0 desliga. */
    public static float dodgeChance(WarriorCompanionEntity w, DamageSource source) {
        float base = EpicVanguardConfig.duelistDodgeChance();
        if (base <= 0.0F) return 0.0F;
        if (w.hasPerk(WarriorPerk.PERFECT_DODGE)) base += 0.10F;
        if (w.hasPerk(WarriorPerk.REFLEXES) && source.is(DamageTypeTags.IS_PROJECTILE)) base = Math.max(base, 0.50F);
        return base;
    }

    /** Arqueiro: dano com arco e besta. */
    public static double rangedMultiplier(WarriorCompanionEntity w) {
        if (w.getSpecialization() != WarriorCompanionEntity.SPEC_ARCHER) return 1.0D;
        return w.hasPerk(WarriorPerk.MARKSMANSHIP) ? 1.40D : 1.20D;
    }

    /** Porta-estandarte: raio da aura. */
    public static double auraRadius(WarriorCompanionEntity w) {
        double radius = EpicVanguardConfig.bannerAuraRadius();
        if (w.hasPerk(WarriorPerk.HIGH_BANNER)) radius += 4.0D;
        if (w.hasPerk(WarriorPerk.PLANTED_BANNER) && onGuard(w)) radius += 6.0D;
        return radius;
    }

    /** Intervalo entre golpes, com Frenesi (Berserker) ou Mão Leve (Duelista). */
    public static int attackDelay(WarriorCompanionEntity w, int base) {
        boolean fast = w.hasPerk(WarriorPerk.FRENZY) || w.hasPerk(WarriorPerk.QUICK_HAND);
        return fast ? Math.max(5, Math.round(base * 0.70F)) : base;
    }

    private static boolean onGuard(WarriorCompanionEntity w) {
        return w.isRecruited() && w.getCombatMode() == WarriorCompanionEntity.MODE_GUARD;
    }

    // ── Recebendo dano ───────────────────────────────────────────────────────

    public static float reduceDamage(WarriorCompanionEntity w, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
        if (w.getSpecialization() == WarriorCompanionEntity.SPEC_GUARDIAN && source.getDirectEntity() != null) {
            amount *= w.hasPerk(WarriorPerk.THICK_SKIN) ? 0.85F : 0.95F;
        }
        if (w.hasPerk(WarriorPerk.SENTINEL) && onGuard(w)) amount *= 0.85F;
        if (w.hasPerk(WarriorPerk.HOT_BLOOD) && w.isEnraged()) amount *= 0.80F;
        return amount;
    }

    /** Monstro que bateu de perto (nunca um aliado, nem o dano de espinhos), ou {@code null}. */
    @Nullable
    private static Mob meleeAttacker(WarriorCompanionEntity w, DamageSource source) {
        return !w.isBodyguarding() && source.getDirectEntity() instanceof Mob mob && source.getEntity() == mob
                && !source.is(DamageTypes.THORNS) && !w.isAlliedTo(mob) ? mob : null;
    }

    /** Golpe de Escudo: bloqueou, empurra e deixa lento. */
    public static void onShieldBlock(WarriorCompanionEntity w, DamageSource source) {
        if (!w.hasPerk(WarriorPerk.SHIELD_BASH)) return;
        Mob mob = meleeAttacker(w, source);
        if (mob == null) return;
        mob.knockback(0.8D, w.getX() - mob.getX(), w.getZ() - mob.getZ());
        mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 40, 1), w);
    }

    /** @param fullHit o golpe inteiro, antes do escudo e das reduções */
    public static void afterHurt(WarriorCompanionEntity w, DamageSource source, float fullHit) {
        if (w.hasPerk(WarriorPerk.THORNS)) {
            Mob mob = meleeAttacker(w, source);
            if (mob != null) mob.hurt(w.damageSources().thorns(w), fullHit * 0.30F);
        }
        if (w.hasPerk(WarriorPerk.LAST_BASTION) && w.isAlive() && w.getHealth() < w.getMaxHealth() * 0.30F
                && w.startBastionCooldown()) {
            w.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 1, false, true));
        }
    }

    /** Guarda-costas: um Guardião perto do dono fica com 25% do dano. Devolve o que sobra para o dono. */
    public static float shareOwnerDamage(Player owner, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (amount <= 0.0F || attacker == null || attacker == owner || source.is(DamageTypeTags.BYPASSES_INVULNERABILITY)) return amount;
        for (WarriorCompanionEntity w : owner.level().getEntitiesOfClass(WarriorCompanionEntity.class,
                owner.getBoundingBox().inflate(BODYGUARD_RANGE),
                w -> w.isAlive() && w.hasPerk(WarriorPerk.BODYGUARD) && w.isRecruited() && w.isOwner(owner)
                        && !w.isPrisoner() && !w.isDuelMode() && w.getHealth() > w.getMaxHealth() * 0.30F
                        && w != attacker && !w.isAlliedTo(attacker))) {
            if (w.takeBodyguardHit(source, amount * BODYGUARD_SHARE)) return amount * (1.0F - BODYGUARD_SHARE);
        }
        return amount;
    }

    // ── Batendo ──────────────────────────────────────────────────────────────

    /** Bônus de dano corpo a corpo que dependem do alvo e da situação. */
    public static float meleeMultiplier(WarriorCompanionEntity w, Entity target) {
        float mult = 1.0F;
        if (w.hasPerk(WarriorPerk.BRUTAL_BLOW)) mult *= 1.15F;
        if (w.hasPerk(WarriorPerk.EXECUTIONER) && target instanceof LivingEntity living
                && living.getHealth() < living.getMaxHealth() * 0.30F) {
            mult *= 1.30F;
        }
        if (w.hasPerk(WarriorPerk.DUEL) && enemiesNear(w, w, 8.0D, target).isEmpty()) mult *= 1.20F;
        if (w.hasPerk(WarriorPerk.BLADE_DANCE)) mult *= 1.0F + 0.05F * w.getDanceHits(target);
        return mult;
    }

    /** Depois de um golpe que acertou. */
    public static void afterMeleeHit(WarriorCompanionEntity w, Entity target, DamageSource source, float damage) {
        if (w.hasPerk(WarriorPerk.BLOODTHIRST)) w.heal(damage * 0.15F);
        if (w.hasPerk(WarriorPerk.BLADE_DANCE)) w.countDanceHit(target);
        if (w.hasPerk(WarriorPerk.WHIRLING_BLOW)) {
            List<LivingEntity> near = enemiesNear(w, target, 3.0D, target);
            near.sort(Comparator.comparingDouble(target::distanceToSqr));
            for (LivingEntity enemy : near.subList(0, Math.min(3, near.size()))) {
                enemy.hurt(source, damage * 0.40F);
            }
            if (!near.isEmpty() && w.level() instanceof ServerLevel level) {
                level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY(0.5D), target.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
            }
        }
        if (target instanceof Mob mob && mob.isAlive()) {
            if (w.hasPerk(WarriorPerk.DISARM) && w.getRandom().nextFloat() < 0.20F) {
                mob.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 80, 0), w);
            }
            if (w.hasPerk(WarriorPerk.DEEP_CUT) && w.getRandom().nextFloat() < 0.25F) {
                mob.addEffect(new MobEffectInstance(MobEffects.WITHER, 80, 1), w); // 1 de dano por segundo, 4 s
            }
        }
    }

    /** Só inimigos de verdade: nunca dono, companheiros, aldeões, animais ou neutros calmos. */
    private static List<LivingEntity> enemiesNear(WarriorCompanionEntity w, Entity center, double range, Entity except) {
        return w.level().getEntitiesOfClass(LivingEntity.class, center.getBoundingBox().inflate(range),
                e -> e != except && e != w && WarriorCompanionEntity.isWarcryTarget(e) && !w.isAlliedTo(e));
    }

    /** Embalo: matou, fica rápido e forte. */
    public static void onKill(WarriorCompanionEntity w) {
        if (!w.hasPerk(WarriorPerk.MOMENTUM)) return;
        w.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 100, 0, false, true));
        w.addEffect(new MobEffectInstance(MobEffects.DAMAGE_BOOST, 100, 0, false, true));
    }

    /** Dano de qualquer um contra {@code victim}: Inspiração, Alvo Marcado e as flechas do Arqueiro. */
    public static float modifyDealtDamage(LivingEntity victim, DamageSource source, float amount) {
        Entity attacker = source.getEntity();
        if (attacker == null || attacker == victim || victim.level().isClientSide) return amount;
        long now = victim.level().getGameTime();

        if (attacker.getPersistentData().getLong(INSPIRED_UNTIL) > now) amount *= 1.10F;

        CompoundTag mark = victim.getPersistentData();
        UUID side = attacker instanceof WarriorCompanionEntity w ? w.getOwnerUUID().orElse(null) : attacker.getUUID();
        if (mark.getLong(MARK_UNTIL) > now && mark.hasUUID(MARK_OWNER) && mark.getUUID(MARK_OWNER).equals(side)) {
            amount *= 1.15F;
        }

        if (attacker instanceof WarriorCompanionEntity archer && source.getDirectEntity() instanceof AbstractArrow) {
            if (archer.hasPerk(WarriorPerk.LONG_SHOT) && archer.distanceToSqr(victim) > 12.0D * 12.0D) amount *= 1.30F;
            if (archer.hasPerk(WarriorPerk.FROST_ARROW)) {
                victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 1), archer);
            }
            if (archer.hasPerk(WarriorPerk.MARKED_TARGET) && archer.isRecruited() && side != null) {
                mark.putLong(MARK_UNTIL, now + 100L);
                mark.putUUID(MARK_OWNER, side);
                victim.addEffect(new MobEffectInstance(MobEffects.GLOWING, 100, 0), archer);
            }
        }
        return amount;
    }

    // ── Aura do Porta-estandarte ─────────────────────────────────────────────

    /** Aplica a aura uma vez (a cada 40 ticks). */
    public static void applyAura(WarriorCompanionEntity w) {
        boolean heal = w.hasPerk(WarriorPerk.HIGH_MORALE) && w.tickCount % 120 == 0; // a cada 6 s
        long until = w.level().getGameTime() + 60L;
        for (LivingEntity ally : w.getAuraAllies(auraRadius(w))) {
            boolean saved = w.hasPerk(WarriorPerk.LAST_STAND) && ally.getHealth() < ally.getMaxHealth() * 0.50F;
            ally.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 60, saved ? 1 : 0, true, true));
            if (w.hasPerk(WarriorPerk.MARCH)) ally.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, 0, true, true));
            if (w.hasPerk(WarriorPerk.COURAGE)) {
                ally.removeEffect(MobEffects.WEAKNESS);
                ally.removeEffect(MobEffects.MOVEMENT_SLOWDOWN);
            }
            if (w.hasPerk(WarriorPerk.INSPIRATION)) ally.getPersistentData().putLong(INSPIRED_UNTIL, until);
            if (w.hasPerk(WarriorPerk.LEARNING)) ally.getPersistentData().putLong(LEARNING_UNTIL, until);
            if (heal) ally.heal(1.0F);
        }
    }

    /** Aprendizado: +20% de XP dentro da aura. */
    public static int boostExperience(WarriorCompanionEntity w, int amount) {
        return w.getPersistentData().getLong(LEARNING_UNTIL) > w.level().getGameTime() ? Math.round(amount * 1.20F) : amount;
    }
}
