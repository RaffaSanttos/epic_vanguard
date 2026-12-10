package io.github.raffasanttos.epicvanguard.entity.ai;

import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.util.WarriorRangedHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.phys.Vec3;

import java.util.EnumSet;

/**
 * Combate à distância com arco ou besta na mão principal:
 * mantém de 6 a 14 blocos do alvo (Arqueiro: 8 a 18), circula de lado e, se qualquer monstro chegar perto,
 * <b>foge andando</b> para longe dele (pathfinding, em velocidade de corrida) e continua atirando.
 * Puxa o arco e atira (gastando flechas da mochila, a não ser com Infinidade ou a config infiniteArrows).
 * As flechas atravessam o dono e os companheiros.
 *
 * <p>Antes o recuo usava só {@code MoveControl.strafe}, que anda a 25% da velocidade: o zumbi alcançava o
 * arqueiro com facilidade. E sem visão do alvo ele ia direto até ele, terminando colado no inimigo.
 */
public class WarriorRangedCombatGoal extends Goal {

    private double minRangeSqr() { return WarriorRangedHelper.isArcher(warrior) ? 8.0D * 8.0D : 6.0D * 6.0D; }
    private double maxRangeSqr() {
        if (hasEagleEye()) return 26.0D * 26.0D;
        return WarriorRangedHelper.isArcher(warrior) ? 18.0D * 18.0D : 14.0D * 14.0D;
    }
    private double shootRangeSqr() {
        if (hasEagleEye()) return 30.0D * 30.0D;
        return WarriorRangedHelper.isArcher(warrior) ? 22.0D * 22.0D : 18.0D * 18.0D;
    }
    private boolean hasEagleEye() { return warrior.hasPerk(io.github.raffasanttos.epicvanguard.entity.WarriorPerk.EAGLE_EYE); }

    /** Puxando o arco, anda na metade da velocidade, como o jogador. */
    private static final float DRAW_SLOWDOWN = 0.5F;

    private final WarriorCompanionEntity warrior;
    private final double speedModifier;
    private int drawTicks = 0;
    private int shotCooldown = 0;
    private int strafeTicks = 0;
    private int strafeDir = 1;
    private int seeTime = 0;
    private int pathRecalcTicks = 0;
    private int retreatRecalcTicks = 0;
    private boolean retreating = false;
    private int threatScanTicks = 0;
    private LivingEntity threat = null;

    public WarriorRangedCombatGoal(WarriorCompanionEntity warrior, double speedModifier) {
        this.warrior = warrior;
        this.speedModifier = speedModifier;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    @Override
    public boolean canUse() {
        if (!WarriorRangedHelper.canFightAtRange(warrior)) return false;
        if (warrior.isTalking() || warrior.isInventoryOpen() || warrior.isDuelMode()
                || warrior.shouldAvoidCombat() || warrior.isPrisoner()) {
            return false;
        }
        if (warrior.isRecruited() && warrior.getCombatMode() == 2) return false;
        LivingEntity target = warrior.getTarget();
        if (target == null || !target.isAlive()) return false;
        if (warrior.isRecruited() && target == warrior.getOwner()) {
            warrior.setTarget(null);
            return false;
        }
        // No modo Guarda não persegue alvo que se afastou do posto (mesma regra da escolha de alvo)
        if (!warrior.canEngageFromGuard(target, 2.0D)) {
            warrior.clearCombatTarget();
            return false;
        }
        return true;
    }

    @Override
    public boolean canContinueToUse() {
        return canUse();
    }

    @Override
    public void start() {
        this.drawTicks = 0;
        this.seeTime = 0;
        this.strafeTicks = 0;
        this.retreating = false;
        this.threat = null;
        this.threatScanTicks = 0;
        this.warrior.setAggressive(true);
    }

    @Override
    public void stop() {
        this.warrior.setAggressive(false);
        this.seeTime = 0;
        this.drawTicks = 0;
        this.retreating = false;
        this.threat = null;
        if (warrior.isUsingItem() && WarriorRangedHelper.isRangedWeapon(warrior.getUseItem())) {
            warrior.stopUsingItem();
        }
        if (!warrior.isPassenger()) warrior.getNavigation().stop();
        warrior.syncEquipmentWithInventory();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = warrior.getTarget();
        if (target == null) return;

        double distSq = warrior.distanceToSqr(target);
        boolean canSee = warrior.getSensing().hasLineOfSight(target);
        seeTime = canSee ? seeTime + 1 : 0;
        if (shotCooldown > 0) shotCooldown--;

        warrior.getLookControl().setLookAt(target, 30.0F, 30.0F);

        // ── Movimento: foge de quem chega perto, aproxima ou mantém distância (montado, quem anda é o cavalo) ──
        LivingEntity danger = nearestThreat(target);
        double dangerSq = danger != null ? warrior.distanceToSqr(danger) : Double.MAX_VALUE;
        double minR = Math.sqrt(minRangeSqr());
        // Histerese: começa a fugir abaixo do mínimo e só para uns blocos depois, para não ficar indo e voltando
        double fleeUntilSq = (minR + 3.0D) * (minR + 3.0D);
        if (warrior.isPassenger()) {
            // nada: WarriorMountHelper guia o cavalo atrás do dono
            retreating = false;
        } else if (danger != null && (dangerSq < minRangeSqr() || (retreating && dangerSq < fleeUntilSq))) {
            retreatFrom(danger, dangerSq);
        } else if ((!canSee || distSq > maxRangeSqr()) && distSq > minRangeSqr()) {
            // Sem visão ou longe: chega mais perto, mas nunca até colar (abaixo do mínimo quem manda é a fuga)
            retreating = false;
            if (warrior.isUsingItem() && canSee) {
                warrior.getNavigation().stop();
                warrior.getMoveControl().strafe(0.3F * DRAW_SLOWDOWN, 0.0F);
            } else if (--pathRecalcTicks <= 0) {
                pathRecalcTicks = 10;
                warrior.getNavigation().moveTo(target, speedModifier);
            }
        } else {
            if (retreating) {
                retreating = false;
            }
            warrior.getNavigation().stop();
            if (++strafeTicks >= 40) {
                strafeTicks = 0;
                if (warrior.getRandom().nextFloat() < 0.4F) strafeDir = -strafeDir;
            }
            float forward = distSq < minRangeSqr() ? -0.6F : (distSq > maxRangeSqr() * 0.8D ? 0.3F : 0.0F);
            float slow = warrior.isUsingItem() ? DRAW_SLOWDOWN : 1.0F;
            warrior.getMoveControl().strafe(forward * slow, 0.45F * strafeDir * slow);
        }

        // Fugindo de verdade (correndo pela rota): não puxa o arco, atira quando abrir distância
        if (retreating) {
            if (warrior.isUsingItem()) {
                warrior.stopUsingItem();
                drawTicks = 0;
            }
            return;
        }

        // ── Tiro ──
        boolean inRange = distSq <= shootRangeSqr();
        if (!canSee || !inRange || shotCooldown > 0) {
            // Perdeu a visão ou o alcance: abaixa o arco
            if (warrior.isUsingItem() && (!canSee || !inRange)) {
                warrior.stopUsingItem();
                drawTicks = 0;
            }
            return;
        }

        if (!warrior.isUsingItem()) {
            warrior.startUsingItem(InteractionHand.MAIN_HAND);
            drawTicks = 0;
            faceTarget(target);
            return;
        }

        drawTicks++;
        faceTarget(target);
        int drawTime = WarriorRangedHelper.getDrawTicks(warrior);
        if (drawTicks >= drawTime && (seeTime >= 5 || distSq < minRangeSqr())) {
            float power = Math.min(1.0F, drawTicks / 20.0F);
            WarriorRangedHelper.shootAt(warrior, target, power);
            warrior.stopUsingItem();
            drawTicks = 0;
            shotCooldown = warrior.getMainHandItem().getItem() instanceof CrossbowItem ? 20 : 10;
        }
    }

    /**
     * Monstro mais perto que ameaça o atirador: o próprio alvo ou qualquer inimigo a menos de (mínimo + 3) blocos.
     * Procura a cada 5 ticks para não pesar.
     */
    private LivingEntity nearestThreat(LivingEntity target) {
        if (--threatScanTicks <= 0 || threat == null || !threat.isAlive()) {
            threatScanTicks = 5;
            double r = Math.sqrt(minRangeSqr()) + 3.0D;
            LivingEntity best = target;
            double bestSq = warrior.distanceToSqr(target);
            for (Mob m : warrior.level().getEntitiesOfClass(Mob.class, warrior.getBoundingBox().inflate(r),
                    m -> m.isAlive() && m != warrior && m instanceof Enemy && !(m instanceof WarriorCompanionEntity))) {
                double d = warrior.distanceToSqr(m);
                if (d < bestSq) {
                    bestSq = d;
                    best = m;
                }
            }
            threat = best;
        }
        return threat;
    }

    /** Anda (pathfinding, mais rápido que andar normal) para um ponto longe da ameaça; sem rota, recua de lado. */
    private void retreatFrom(LivingEntity danger, double dangerSq) {
        if (!retreating || --retreatRecalcTicks <= 0 || warrior.getNavigation().isDone()) {
            retreatRecalcTicks = 10;
            Vec3 away = DefaultRandomPos.getPosAway(warrior, 12, 5, danger.position());
            if (away != null && away.distanceToSqr(danger.position()) > dangerSq && staysNearPost(away)) {
                double speed = speedModifier * (warrior.hasPerk(io.github.raffasanttos.epicvanguard.entity.WarriorPerk.QUICK_ESCAPE) ? 1.38D : 1.15D); // Fuga Rápida: +20%
                warrior.getNavigation().moveTo(away.x, away.y, away.z, speed);
                retreating = true;
                return;
            }
            retreating = false;
        }
        if (!retreating) {
            // Encurralado (parede, posto da Guarda): recua de lado na velocidade máxima do strafe
            warrior.getNavigation().stop();
            float slow = warrior.isUsingItem() ? DRAW_SLOWDOWN : 1.0F;
            warrior.getMoveControl().strafe(-1.0F * slow, 0.6F * strafeDir * slow);
            if (warrior.horizontalCollision) strafeDir = -strafeDir;
        }
        // Colado: passo tático para trás para reabrir distância
        if (dangerSq < 3.0D * 3.0D && warrior.getDodgeCooldown() <= 0) {
            Vec3 back = warrior.position().subtract(danger.position()).multiply(1.0D, 0.0D, 1.0D);
            if (back.lengthSqr() > 1.0E-4D) {
                warrior.performTacticalStep(back.normalize(), 0.45D);
                warrior.setDodgeCooldown(40);
            }
        }
    }

    /** Corpo, cabeça e mira virados exatamente para o alvo (enquanto puxa o arco). */
    private void faceTarget(LivingEntity target) {
        double dx = target.getX() - warrior.getX();
        double dz = target.getZ() - warrior.getZ();
        float yaw = (float) (net.minecraft.util.Mth.atan2(dz, dx) * (180.0D / Math.PI)) - 90.0F;
        warrior.setYRot(yaw);
        warrior.setYBodyRot(yaw);
        warrior.setYHeadRot(yaw);
    }

    /** De Guarda, não foge para longe do posto (fica dentro do raio de combate à distância). */
    private boolean staysNearPost(Vec3 pos) {
        if (!warrior.isRecruited() || warrior.getCombatMode() != WarriorCompanionEntity.MODE_GUARD) return true;
        net.minecraft.core.BlockPos post = warrior.getGuardPos();
        if (post == null) return true;
        double r = WarriorCompanionEntity.guardRangedRadius();
        return pos.distanceToSqr(Vec3.atBottomCenterOf(post)) <= r * r;
    }
}
