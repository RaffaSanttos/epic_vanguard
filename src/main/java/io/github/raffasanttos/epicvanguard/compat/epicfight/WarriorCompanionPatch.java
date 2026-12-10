package io.github.raffasanttos.epicvanguard.compat.epicfight;

import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.util.WarriorRangedHelper;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraftforge.event.entity.EntityAttributeModificationEvent;
import yesman.epicfight.api.animation.Animator;
import yesman.epicfight.api.animation.LivingMotions;
import yesman.epicfight.gameasset.Animations;
import yesman.epicfight.world.capabilities.entitypatch.Factions;
import yesman.epicfight.world.capabilities.entitypatch.HumanoidMobPatch;
import yesman.epicfight.gameasset.MobCombatBehaviors;
import yesman.epicfight.world.entity.ai.attribute.EpicFightAttributes;
import yesman.epicfight.world.entity.ai.goal.AnimatedAttackGoal;
import yesman.epicfight.world.entity.ai.goal.CombatBehaviors;
import yesman.epicfight.world.entity.ai.goal.TargetChasingGoal;

public class WarriorCompanionPatch extends HumanoidMobPatch<WarriorCompanionEntity> {

    public WarriorCompanionPatch() {
        super(Factions.NEUTRAL);
    }

    public static void initAttributes(EntityAttributeModificationEvent event) {
        // Guerreiro Padrão
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.WARRIOR_COMPANION.get(), EpicFightAttributes.IMPACT.get(), 0.5D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.WARRIOR_COMPANION.get(), EpicFightAttributes.WEIGHT.get(), 20.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.WARRIOR_COMPANION.get(), EpicFightAttributes.STUN_ARMOR.get(), 0.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.WARRIOR_COMPANION.get(), EpicFightAttributes.MAX_STAMINA.get(), 15.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.WARRIOR_COMPANION.get(), EpicFightAttributes.STAMINA_REGEN.get(), 1.0D);

        // Berserker: Alto impacto e força bruta
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.BERSERKER_COMPANION.get(), EpicFightAttributes.IMPACT.get(), 1.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.BERSERKER_COMPANION.get(), EpicFightAttributes.WEIGHT.get(), 22.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.BERSERKER_COMPANION.get(), EpicFightAttributes.STUN_ARMOR.get(), 1.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.BERSERKER_COMPANION.get(), EpicFightAttributes.MAX_STAMINA.get(), 18.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.BERSERKER_COMPANION.get(), EpicFightAttributes.STAMINA_REGEN.get(), 1.2D);

        // Guardião: Alta blindagem, peso e resistência extrema a atordoamento
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.GUARDIAN_COMPANION.get(), EpicFightAttributes.IMPACT.get(), 0.6D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.GUARDIAN_COMPANION.get(), EpicFightAttributes.WEIGHT.get(), 32.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.GUARDIAN_COMPANION.get(), EpicFightAttributes.STUN_ARMOR.get(), 3.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.GUARDIAN_COMPANION.get(), EpicFightAttributes.MAX_STAMINA.get(), 24.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.GUARDIAN_COMPANION.get(), EpicFightAttributes.STAMINA_REGEN.get(), 1.0D);

        // Duelista: Leveza, agilidade e recuperação acelerada de estamina para esquivas
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.DUELIST_COMPANION.get(), EpicFightAttributes.IMPACT.get(), 0.7D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.DUELIST_COMPANION.get(), EpicFightAttributes.WEIGHT.get(), 14.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.DUELIST_COMPANION.get(), EpicFightAttributes.STUN_ARMOR.get(), 0.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.DUELIST_COMPANION.get(), EpicFightAttributes.MAX_STAMINA.get(), 20.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.DUELIST_COMPANION.get(), EpicFightAttributes.STAMINA_REGEN.get(), 1.6D);

        // Arqueiro: leve, pouca resistência a atordoamento
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.ARCHER_COMPANION.get(), EpicFightAttributes.IMPACT.get(), 0.4D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.ARCHER_COMPANION.get(), EpicFightAttributes.WEIGHT.get(), 16.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.ARCHER_COMPANION.get(), EpicFightAttributes.STUN_ARMOR.get(), 0.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.ARCHER_COMPANION.get(), EpicFightAttributes.MAX_STAMINA.get(), 15.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.ARCHER_COMPANION.get(), EpicFightAttributes.STAMINA_REGEN.get(), 1.2D);

        // Porta-estandarte: firme, aguenta empurrões
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.STANDARD_BEARER_COMPANION.get(), EpicFightAttributes.IMPACT.get(), 0.4D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.STANDARD_BEARER_COMPANION.get(), EpicFightAttributes.WEIGHT.get(), 26.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.STANDARD_BEARER_COMPANION.get(), EpicFightAttributes.STUN_ARMOR.get(), 2.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.STANDARD_BEARER_COMPANION.get(), EpicFightAttributes.MAX_STAMINA.get(), 20.0D);
        event.add(io.github.raffasanttos.epicvanguard.init.ModEntityTypes.STANDARD_BEARER_COMPANION.get(), EpicFightAttributes.STAMINA_REGEN.get(), 1.0D);
    }

    @Override
    public void setAIAsInfantry(boolean holdingRangedWeapon) {
        addMeleeGoals(this.getHoldingItemWeaponMotionBuilder());
    }

    @Override
    public void setAIAsMounted(Entity ridingEntity) {
        if (this.isArmed() && ridingEntity instanceof AbstractHorse) {
            addMeleeGoals(MobCombatBehaviors.MOUNT_HUMANOID_BEHAVIORS);
        }
    }

    /**
     * As mesmas IAs que o Epic Fight instala (perseguir o alvo e golpear), com as mesmas prioridades, mas paradas
     * enquanto o guerreiro pode atirar. Com arco, o Epic Fight usa golpes de soco e passa na frente do
     * WarriorRangedCombatGoal: o Arqueiro corria até o monstro para bater com a mão.
     */
    private void addMeleeGoals(CombatBehaviors.Builder<HumanoidMobPatch<?>> behaviors) {
        if (behaviors == null) return;
        WarriorCompanionEntity warrior = this.original;
        warrior.goalSelector.addGoal(0, new AnimatedAttackGoal<HumanoidMobPatch<?>>(this, behaviors.build(this)) {
            @Override
            public boolean canUse() {
                return !WarriorRangedHelper.canFightAtRange(warrior) && super.canUse();
            }
        });
        warrior.goalSelector.addGoal(1, new TargetChasingGoal(this, warrior, 1.0D, true) {
            @Override
            public boolean canUse() {
                return !WarriorRangedHelper.canFightAtRange(warrior) && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !WarriorRangedHelper.canFightAtRange(warrior) && super.canContinueToUse();
            }
        });
    }

    @Override
    public void initAnimator(Animator animator) {
        super.initAnimator(animator);
        animator.addLivingAnimation(LivingMotions.IDLE, Animations.BIPED_IDLE);
        animator.addLivingAnimation(LivingMotions.WALK, Animations.BIPED_WALK);
        animator.addLivingAnimation(LivingMotions.CHASE, Animations.BIPED_RUN);
        animator.addLivingAnimation(LivingMotions.FALL, Animations.BIPED_FALL);
        animator.addLivingAnimation(LivingMotions.MOUNT, Animations.BIPED_MOUNT);
        animator.addLivingAnimation(LivingMotions.DEATH, Animations.BIPED_DEATH);
        // Braços por cima do corpo: puxar o arco, carregar a besta e erguer o escudo (o item na mão pode trocar estas)
        animator.addLivingAnimation(LivingMotions.AIM, Animations.BIPED_BOW_AIM);
        animator.addLivingAnimation(LivingMotions.SHOT, Animations.BIPED_BOW_SHOT);
        animator.addLivingAnimation(LivingMotions.RELOAD, Animations.BIPED_CROSSBOW_RELOAD);
        animator.addLivingAnimation(LivingMotions.BLOCK_SHIELD, Animations.BIPED_BLOCK);
    }

    @Override
    public void updateMotion(boolean isClientSide) {
        // Antes só escolhia andar/correr: o arco puxado e o escudo erguido não apareciam no modelo do Epic Fight
        if (WarriorRangedHelper.isRangedWeapon(this.original.getMainHandItem())) {
            this.commonAggressiveRangedMobUpdateMotion(isClientSide);
        } else {
            this.commonAggressiveMobUpdateMotion(isClientSide);
        }
        if (this.original.isUsingItem() && this.original.getUseItem().getUseAnimation() == UseAnim.BLOCK) {
            this.currentCompositeMotion = LivingMotions.BLOCK_SHIELD;
        }
    }

    @Override
    public boolean isTargetInvulnerable(Entity target) {
        if (this.original != null && this.original.isRecruited() && !this.original.isDuelMode() && this.original.getOwnerUUID().isPresent()) {
            if (target != null && target.getUUID().equals(this.original.getOwnerUUID().get())) {
                return true; // Immune to Epic Fight attacks and sweep collisions
            }
        }
        return super.isTargetInvulnerable(target);
    }
}
