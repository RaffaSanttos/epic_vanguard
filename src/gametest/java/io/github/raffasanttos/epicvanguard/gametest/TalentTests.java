package io.github.raffasanttos.epicvanguard.gametest;

import io.github.raffasanttos.epicvanguard.EpicVanguardMod;
import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.WarriorPerk;
import io.github.raffasanttos.epicvanguard.entity.util.WarriorRangedHelper;
import io.github.raffasanttos.epicvanguard.init.ModEntityTypes;
import io.github.raffasanttos.epicvanguard.inventory.WarriorInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Cow;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.List;
import java.util.UUID;

/** Os 10 talentos de cada classe. Os efeitos por sorteio (crítico, sangramento...) ficam para o teste no jogo. */
@GameTestHolder(EpicVanguardMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class TalentTests {

    private static final String PLATFORM = TestUtil.PLATFORM;
    private static final BlockPos CENTER = new BlockPos(4, 1, 4);

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) helper.fail(message);
    }

    private static List<EntityType<? extends WarriorCompanionEntity>> classes() {
        return List.of(ModEntityTypes.BERSERKER_COMPANION.get(), ModEntityTypes.GUARDIAN_COMPANION.get(),
                ModEntityTypes.DUELIST_COMPANION.get(), ModEntityTypes.ARCHER_COMPANION.get(), ModEntityTypes.STANDARD_BEARER_COMPANION.get());
    }

    /** Companheiro nível 20, sem armadura, com os talentos pedidos. */
    private static WarriorCompanionEntity spawn(GameTestHelper helper, EntityType<? extends WarriorCompanionEntity> type,
                                                int dx, int dz, WarriorPerk... perks) {
        WarriorCompanionEntity w = helper.spawnWithNoFreeWill(type, CENTER.offset(dx, 0, dz));
        w.setWarriorLevel(20);
        for (WarriorPerk perk : perks) check(helper, w.unlockPerk(perk), "deveria comprar " + perk);
        w.getAttribute(Attributes.ARMOR).setBaseValue(0.0D);
        w.getAttribute(Attributes.ARMOR_TOUGHNESS).setBaseValue(0.0D);
        for (EquipmentSlot slot : EquipmentSlot.values()) w.setItemSlot(slot, ItemStack.EMPTY);
        w.setHealth(w.getMaxHealth());
        return w;
    }

    private static Zombie zombie(GameTestHelper helper, int dx, int dz) {
        Zombie z = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(dx, 0, dz));
        z.getAttribute(Attributes.MAX_HEALTH).setBaseValue(200.0D);
        z.getAttribute(Attributes.ARMOR).setBaseValue(0.0D);
        z.setHealth(200.0F);
        return z;
    }

    private static float hit(WarriorCompanionEntity w, LivingEntity attacker, float amount) {
        w.setHealth(w.getMaxHealth());
        w.invulnerableTime = 0;
        w.hurt(w.damageSources().mobAttack(attacker), amount);
        return w.getMaxHealth() - w.getHealth();
    }

    private static float hurtEvent(LivingEntity victim, DamageSource source, float amount) {
        LivingHurtEvent event = new LivingHurtEvent(victim, source, amount);
        MinecraftForge.EVENT_BUS.post(event);
        return event.getAmount();
    }

    private static boolean near(float a, float b) {
        return Math.abs(a - b) < 0.05F;
    }

    @GameTest(template = PLATFORM)
    public static void everyClassBuysItsTenTalentsOnly(GameTestHelper helper) {
        for (EntityType<? extends WarriorCompanionEntity> type : classes()) {
            WarriorCompanionEntity w = helper.spawnWithNoFreeWill(type, CENTER);
            w.setWarriorLevel(20);
            int bought = 0;
            for (WarriorPerk perk : WarriorPerk.values()) {
                boolean own = perk.getSpecialization() == w.getSpecialization();
                check(helper, w.unlockPerk(perk) == own, type + " x " + perk);
                if (own) bought++;
            }
            check(helper, bought == 10 && w.getSkillPoints() == 0, "10 pontos deveriam comprar os 10 talentos: " + type);
            check(helper, WarriorPerk.forSpec(w.getSpecialization()).stream().allMatch(w::hasPerk), "lista da classe errada: " + type);
            w.discard();
        }
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void guardianTakesLessDamage(GameTestHelper helper) {
        Zombie z = zombie(helper, 2, 0);
        EntityType<? extends WarriorCompanionEntity> g = ModEntityTypes.GUARDIAN_COMPANION.get();
        check(helper, near(hit(spawn(helper, g, 0, 0), z, 10.0F), 9.5F), "base deveria reduzir 5%");
        WarriorCompanionEntity w = spawn(helper, g, 0, 2, WarriorPerk.THICK_SKIN, WarriorPerk.SENTINEL);
        check(helper, near(hit(w, z, 10.0F), 8.5F), "Casca Grossa deveria reduzir 15%");
        w.setOwnerUUID(UUID.randomUUID());
        w.setRecruited(true);
        w.setCombatMode(WarriorCompanionEntity.MODE_GUARD);
        check(helper, near(hit(w, z, 10.0F), 7.225F), "Sentinela deveria reduzir mais 15% de Guarda");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void thornsReturnTheFullHitEvenWhenBlocked(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.GUARDIAN_COMPANION.get(), 0, 0,
                WarriorPerk.THORNS, WarriorPerk.WALL, WarriorPerk.SHIELD_BASH);
        w.setItemSlot(EquipmentSlot.OFFHAND, new ItemStack(Items.SHIELD));
        Zombie z = zombie(helper, 2, 0);
        boolean blocked = false;
        for (int i = 0; i < 40 && !blocked; i++) {
            z.setHealth(200.0F);
            z.invulnerableTime = 0;
            blocked = hit(w, z, 10.0F) < 5.0F;
            check(helper, near(200.0F - z.getHealth(), 3.0F), "Espinhos deveria devolver 3, devolveu " + (200.0F - z.getHealth()));
        }
        check(helper, blocked, "deveria bloquear ao menos uma vez em 40 golpes");
        check(helper, z.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "Golpe de Escudo deveria deixar o zumbi lento");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void lastBastionTriggersOncePerMinute(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.GUARDIAN_COMPANION.get(), 0, 0, WarriorPerk.LAST_BASTION);
        w.hurt(w.damageSources().generic(), w.getMaxHealth() * 0.80F);
        check(helper, w.isAlive() && w.hasEffect(MobEffects.DAMAGE_RESISTANCE), "deveria ganhar Resistência com pouca vida");
        w.removeEffect(MobEffects.DAMAGE_RESISTANCE);
        w.invulnerableTime = 0;
        w.hurt(w.damageSources().generic(), 1.0F);
        check(helper, !w.hasEffect(MobEffects.DAMAGE_RESISTANCE), "ainda deveria estar recarregando");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void bodyguardSharesOwnerDamage(GameTestHelper helper) {
        ServerPlayer owner = TestUtil.player(helper, false, 4, 4);
        TestUtil.withPlayers(() -> {
            WarriorCompanionEntity w = spawn(helper, ModEntityTypes.GUARDIAN_COMPANION.get(), 1, 0, WarriorPerk.BODYGUARD, WarriorPerk.THORNS);
            w.setOwnerUUID(owner.getUUID());
            w.setRecruited(true);
            Zombie z = zombie(helper, 2, 2);
            check(helper, near(hurtEvent(owner, owner.damageSources().mobAttack(z), 20.0F), 15.0F), "o dono deveria levar 75% do dano");
            check(helper, w.getHealth() < w.getMaxHealth(), "o Guardião deveria levar o resto");
            check(helper, z.getHealth() == 200.0F, "Espinhos não vale para o dano do dono");
            check(helper, hurtEvent(owner, owner.damageSources().fall(), 20.0F) == 20.0F, "queda não é dividida");
            w.setHealth(1.0F);
            check(helper, hurtEvent(owner, owner.damageSources().mobAttack(z), 20.0F) == 20.0F, "com pouca vida o Guardião não protege");
        }, owner);
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void berserkerRageStartsEarlier(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.BERSERKER_COMPANION.get(), 0, 0);
        w.setHealth(w.getMaxHealth() * 0.50F);
        check(helper, !w.isEnraged(), "com 50% da vida ainda não é fúria");
        check(helper, w.unlockPerk(WarriorPerk.EARLY_RAGE) && w.isEnraged(), "com Fúria Precoce, 50% já é fúria");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void whirlingBlowOnlyHitsEnemies(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.BERSERKER_COMPANION.get(), 0, 0, WarriorPerk.WHIRLING_BLOW);
        Zombie target = zombie(helper, 1, 0);
        Zombie other = zombie(helper, 2, 0);
        Cow cow = helper.spawnWithNoFreeWill(EntityType.COW, CENTER.offset(1, 0, 1));
        WarriorCompanionEntity stranger = spawn(helper, ModEntityTypes.DUELIST_COMPANION.get(), 1, -1);
        w.doHurtTarget(target);
        float main = 200.0F - target.getHealth(), side = 200.0F - other.getHealth();
        check(helper, main > 0.0F && near(side, main * 0.40F), "o segundo zumbi deveria levar 40%: " + main + " / " + side);
        check(helper, cow.getHealth() == cow.getMaxHealth() && stranger.getHealth() == stranger.getMaxHealth(), "só monstros deveriam se machucar");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void bladeDanceGrowsOnTheSameEnemy(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.DUELIST_COMPANION.get(), 0, 0, WarriorPerk.BLADE_DANCE);
        Zombie z = zombie(helper, 1, 0);
        float[] dealt = new float[7];
        for (int i = 0; i < dealt.length; i++) {
            z.setHealth(200.0F);
            z.invulnerableTime = 0;
            w.doHurtTarget(z);
            dealt[i] = 200.0F - z.getHealth();
        }
        check(helper, near(dealt[1], dealt[0] * 1.05F) && near(dealt[6], dealt[0] * 1.25F), "dano por golpe: " + java.util.Arrays.toString(dealt));
        check(helper, w.getDanceHits(zombie(helper, 2, 0)) == 0, "outro inimigo começa do zero");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void archerTalents(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.ARCHER_COMPANION.get(), 0, 0);
        int draw = WarriorRangedHelper.getDrawTicks(w);
        check(helper, w.unlockPerk(WarriorPerk.SHARPSHOOTER) && WarriorRangedHelper.getDrawTicks(w) < draw, "Atirador deveria puxar mais rápido");

        check(helper, w.unlockPerk(WarriorPerk.MARKED_TARGET) && w.unlockPerk(WarriorPerk.FROST_ARROW), "deveria comprar");
        UUID owner = UUID.randomUUID();
        w.setOwnerUUID(owner);
        w.setRecruited(true);
        WarriorCompanionEntity friend = spawn(helper, ModEntityTypes.DUELIST_COMPANION.get(), 2, 2);
        friend.setOwnerUUID(owner);
        friend.setRecruited(true);
        WarriorCompanionEntity stranger = spawn(helper, ModEntityTypes.DUELIST_COMPANION.get(), -2, 2);
        Zombie z = zombie(helper, 2, 0);
        Arrow arrow = new Arrow(helper.getLevel(), w);
        check(helper, near(hurtEvent(z, z.damageSources().arrow(arrow, w), 10.0F), 10.0F), "a flecha que marca não ganha o bônus");
        check(helper, z.hasEffect(MobEffects.GLOWING) && z.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "o alvo deveria brilhar e ficar lento");
        check(helper, near(hurtEvent(z, z.damageSources().mobAttack(friend), 10.0F), 11.5F), "companheiro do mesmo dono deveria causar +15%");
        check(helper, near(hurtEvent(z, z.damageSources().mobAttack(stranger), 10.0F), 10.0F), "estranho não ganha o bônus");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void bannerAuraTalents(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.STANDARD_BEARER_COMPANION.get(), 0, 0, WarriorPerk.HIGH_BANNER,
                WarriorPerk.MARCH, WarriorPerk.LEARNING, WarriorPerk.COURAGE, WarriorPerk.INSPIRATION, WarriorPerk.PLANTED_BANNER);
        w.getWarriorInventory().setItem(WarriorInventory.SLOT_WEAPON_OFF, new ItemStack(Items.RED_BANNER));
        UUID owner = UUID.randomUUID();
        w.setOwnerUUID(owner);
        w.setRecruited(true);
        w.setCombatMode(0);
        check(helper, w.getBannerAuraRadius() == 12.0D, "Estandarte Alto deveria dar 12 blocos");
        w.setCombatMode(WarriorCompanionEntity.MODE_GUARD);
        check(helper, w.getBannerAuraRadius() == 18.0D, "de Guarda deveria dar 18 blocos");

        WarriorCompanionEntity ally = spawn(helper, ModEntityTypes.DUELIST_COMPANION.get(), 2, 0);
        ally.setOwnerUUID(owner);
        ally.setRecruited(true);
        ally.setWarriorLevel(10);
        ally.setWarriorExperience(0);
        ally.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 200));
        w.applyBannerAura();
        check(helper, ally.hasEffect(MobEffects.MOVEMENT_SPEED) && !ally.hasEffect(MobEffects.WEAKNESS), "Marcha e Coragem não funcionaram");
        Zombie z = zombie(helper, 2, 2);
        check(helper, near(hurtEvent(z, z.damageSources().mobAttack(ally), 10.0F), 11.0F), "Inspiração deveria dar +10%");
        ally.addWarriorExperience(10);
        check(helper, ally.getWarriorExperience() == 12, "Aprendizado deveria dar +20% de XP: " + ally.getWarriorExperience());
        helper.succeed();
    }
}
