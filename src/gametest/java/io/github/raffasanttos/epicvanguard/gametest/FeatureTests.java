package io.github.raffasanttos.epicvanguard.gametest;

import io.github.raffasanttos.epicvanguard.EpicVanguardMod;
import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import io.github.raffasanttos.epicvanguard.entity.WarriorPerk;
import io.github.raffasanttos.epicvanguard.entity.WarriorSkill;
import io.github.raffasanttos.epicvanguard.entity.util.WarriorEquipmentWear;
import io.github.raffasanttos.epicvanguard.entity.util.WarriorMountHelper;
import io.github.raffasanttos.epicvanguard.entity.util.WarriorRangedHelper;
import io.github.raffasanttos.epicvanguard.init.ModEntityTypes;
import io.github.raffasanttos.epicvanguard.inventory.WarriorInventory;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.horse.Horse;
import net.minecraft.world.entity.monster.Zombie;
import net.minecraft.world.entity.projectile.Arrow;
import net.minecraft.world.item.BannerItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.UUID;

/**
 * Recursos novos: talentos, desgaste/aviso/reparo, combate à distância, Arqueiro, Porta-estandarte e montarias.
 * Rodar com {@code ./gradlew runGameTestServer}.
 */
@GameTestHolder(EpicVanguardMod.MOD_ID)
@PrefixGameTestTemplate(false)
public class FeatureTests {

    private static final String PLATFORM = TestUtil.PLATFORM;
    private static final BlockPos CENTER = new BlockPos(4, 1, 4);

    /** Guerreiro sem IA (testa a lógica, não a IA andando por aí). */
    private static <T extends WarriorCompanionEntity> T spawn(GameTestHelper helper, EntityType<T> type, int dx, int dz) {
        return helper.spawnWithNoFreeWill(type, CENTER.offset(dx, 0, dz));
    }

    /*
     * O dono é só um UUID: o jogador falso do GameTest não tem conexão de rede e qualquer pacote
     * enviado a ele (efeito, mensagem, modo de jogo) derruba o teste.
     */
    private static void recruit(WarriorCompanionEntity w, UUID owner) {
        w.setOwnerUUID(owner);
        w.setRecruited(true);
    }

    private static void check(GameTestHelper helper, boolean condition, String message) {
        if (!condition) helper.fail(message);
    }

    // ── árvore de talentos ───────────────────────────────────────────────────

    @GameTest(template = PLATFORM)
    public static void perksApplyAndPersist(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.GUARDIAN_COMPANION.get(), 0, 0);
        float before = w.getMaxHealth();
        w.setWarriorLevel(2);
        check(helper, w.getMaxHealth() >= before + 4.0F, "nível 2 deveria liberar Vitalidade (+4) para qualquer classe");
        check(helper, !w.hasSkill(WarriorSkill.POTIONS), "poções só no nível 3");

        w.setWarriorLevel(20);
        check(helper, w.getSkillPoints() == 10, "nível 20 deveria dar 10 pontos, deu " + w.getSkillPoints());
        check(helper, w.unlockPerk(WarriorPerk.WALL) && !w.unlockPerk(WarriorPerk.WALL), "cada talento só pode ser comprado uma vez");
        check(helper, w.unlockPerk(WarriorPerk.SENTINEL), "o último talento deveria ser comprado");

        CompoundTag tag = new CompoundTag();
        w.saveWithoutId(tag);
        WarriorCompanionEntity copy = ModEntityTypes.GUARDIAN_COMPANION.get().create(helper.getLevel());
        check(helper, copy != null, "não criou a cópia");
        copy.load(tag);
        check(helper, copy.hasPerk(WarriorPerk.WALL) && copy.hasPerk(WarriorPerk.SENTINEL) && !copy.hasPerk(WarriorPerk.THORNS),
                "talentos não sobreviveram ao NBT");
        check(helper, copy.getSkillPoints() == 8, "pontos depois do NBT deveriam ser 8");

        // Save antigo: Vitalidade (bit 0) volta como ponto; o talento de classe (bit 6) vira o equivalente
        tag.remove("ClassTalents");
        tag.putInt("Perks", 1 | (1 << 6));
        copy.load(tag);
        check(helper, copy.hasPerk(WarriorPerk.WALL) && copy.getSkillPoints() == 9, "talentos do save antigo não foram convertidos");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void perksRespectRequirements(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.GUARDIAN_COMPANION.get(), 0, 0);
        w.setWarriorLevel(4); // 2 pontos
        check(helper, !w.unlockPerk(WarriorPerk.THORNS), "Espinhos exige nível 6");
        check(helper, !w.unlockPerk(WarriorPerk.CRITICAL_HIT), "talento de outra classe não deveria ser comprado");
        check(helper, w.unlockPerk(WarriorPerk.THICK_SKIN) && w.unlockPerk(WarriorPerk.WALL), "os dois deveriam desbloquear");
        check(helper, w.getSkillPoints() == 0, "deveria ter gasto os 2 pontos");
        check(helper, !w.unlockPerk(WarriorPerk.PROVOKER), "sem pontos não compra");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void secondWindCancelsDeathAndKeepsInventory(GameTestHelper helper) {
        UUID owner = UUID.randomUUID();
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 1, 0);
        recruit(w, owner);
        w.setWarriorLevel(16);
        check(helper, w.hasSkill(WarriorSkill.SECOND_WIND), "Segundo Fôlego deveria estar liberado");
        w.getWarriorInventory().setItem(WarriorInventory.SLOT_BACKPACK_START, new ItemStack(Items.DIAMOND));

        w.hurt(w.damageSources().generic(), 1000.0F);
        check(helper, w.isAlive() && w.getHealth() > 0.0F, "o guerreiro deveria sobreviver ao golpe fatal");
        check(helper, w.getSecondWindCooldown() > 0, "a recarga do Segundo Fôlego deveria começar");
        check(helper, w.getWarriorInventory().getItem(WarriorInventory.SLOT_BACKPACK_START).is(Items.DIAMOND),
                "a mochila não deveria ser esvaziada quando a morte é cancelada");
        helper.succeed();
    }

    // ── desgaste, aviso e reparo ─────────────────────────────────────────────

    @GameTest(template = PLATFORM)
    public static void brokenWeaponIsReplacedFromBackpack(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 0, 0);
        WarriorInventory inv = w.getWarriorInventory();
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.setDamageValue(sword.getMaxDamage() - 1);
        inv.setItem(WarriorInventory.SLOT_WEAPON_MAIN, sword);
        inv.setItem(WarriorInventory.SLOT_BACKPACK_START, new ItemStack(Items.WOODEN_SWORD));
        inv.setItem(WarriorInventory.SLOT_BACKPACK_START + 1, new ItemStack(Items.STONE_SWORD));

        WarriorEquipmentWear.damageMainWeapon(w, 1);
        check(helper, inv.getItem(WarriorInventory.SLOT_WEAPON_MAIN).is(Items.STONE_SWORD),
                "deveria equipar a melhor espada da mochila (pedra), equipou " + inv.getItem(WarriorInventory.SLOT_WEAPON_MAIN));
        check(helper, inv.getItem(WarriorInventory.SLOT_BACKPACK_START).is(Items.WOODEN_SWORD), "a espada de madeira deveria ficar na mochila");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void lowDurabilityIsFlaggedOnce(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 0, 0);
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.setDamageValue(sword.getMaxDamage() - 12); // ~5% restante
        w.getWarriorInventory().setItem(WarriorInventory.SLOT_WEAPON_MAIN, sword);

        WarriorEquipmentWear.damageMainWeapon(w, 1);
        ItemStack after = w.getWarriorInventory().getItem(WarriorInventory.SLOT_WEAPON_MAIN);
        check(helper, after.hasTag() && after.getTag().getBoolean(WarriorEquipmentWear.LOW_WARNED_TAG),
                "item com pouca durabilidade deveria ser marcado como avisado");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void fieldRepairUsesBackpackMaterial(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 0, 0);
        WarriorInventory inv = w.getWarriorInventory();
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.setDamageValue(200);
        sword.getOrCreateTag().putBoolean(WarriorEquipmentWear.LOW_WARNED_TAG, true);
        inv.setItem(WarriorInventory.SLOT_WEAPON_MAIN, sword);
        inv.setItem(WarriorInventory.SLOT_BACKPACK_START, new ItemStack(Items.IRON_INGOT, 2));

        check(helper, WarriorEquipmentWear.tryFieldRepair(w), "deveria reparar");
        ItemStack after = inv.getItem(WarriorInventory.SLOT_WEAPON_MAIN);
        int expected = 200 - after.getMaxDamage() / 4;
        check(helper, after.getDamageValue() == expected, "dano esperado " + expected + ", ficou " + after.getDamageValue());
        check(helper, inv.getItem(WarriorInventory.SLOT_BACKPACK_START).getCount() == 1, "deveria gastar 1 lingote");
        check(helper, !after.hasTag() || !after.getTag().getBoolean(WarriorEquipmentWear.LOW_WARNED_TAG),
                "o aviso deveria ser liberado depois do reparo");

        inv.setItem(WarriorInventory.SLOT_BACKPACK_START, ItemStack.EMPTY);
        check(helper, !WarriorEquipmentWear.tryFieldRepair(w), "sem material não deveria reparar");
        helper.succeed();
    }

    /** Pelo tick de verdade: o guerreiro de Guarda gasta o material da mochila e a armadura e a arma perdem o dano. */
    @GameTest(template = PLATFORM, timeoutTicks = 300)
    public static void guardRepairsOwnGearOnTick(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.GUARDIAN_COMPANION.get(), 0, 0);
        recruit(w, UUID.randomUUID());
        w.setCombatMode(WarriorCompanionEntity.MODE_GUARD);
        // O guerreiro afunda na plataforma do teste e leva dano "inWall", que reinicia a espera de 10 s da Guarda
        w.setInvulnerable(true);
        WarriorInventory inv = w.getWarriorInventory();
        ItemStack chest = new ItemStack(Items.IRON_CHESTPLATE);
        chest.setDamageValue(chest.getMaxDamage() * 6 / 10); // o mais gasto: consertado primeiro
        ItemStack sword = new ItemStack(Items.IRON_SWORD);
        sword.setDamageValue(sword.getMaxDamage() * 55 / 100); // depois a espada
        inv.setItem(WarriorInventory.SLOT_CHEST, chest);
        inv.setItem(WarriorInventory.SLOT_WEAPON_MAIN, sword);
        inv.setItem(WarriorInventory.SLOT_BACKPACK_START + 3, new ItemStack(Items.IRON_INGOT, 3));
        int chestBefore = chest.getDamageValue();
        int swordBefore = sword.getDamageValue();

        // (Guardião: o Guerreiro base vira uma classe sorteada no primeiro tick)
        // Um reparo a cada 5 s: depois de ~10 s, os dois itens consertados e 2 lingotes gastos
        helper.runAfterDelay(210, () -> {
            ItemStack c = inv.getItem(WarriorInventory.SLOT_CHEST);
            ItemStack s = inv.getItem(WarriorInventory.SLOT_WEAPON_MAIN);
            check(helper, c.getDamageValue() < chestBefore, "a armadura deveria perder dano (" + c.getDamageValue() + ")");
            check(helper, s.getDamageValue() < swordBefore, "a espada deveria perder dano (" + s.getDamageValue() + ")");
            check(helper, inv.getItem(WarriorInventory.SLOT_BACKPACK_START + 3).getCount() == 1,
                    "deveria gastar 2 lingotes, sobraram " + inv.getItem(WarriorInventory.SLOT_BACKPACK_START + 3).getCount());
            helper.succeed();
        });
    }

    /** Na Guarda, um alvo marcado longe não trava o reparo; um alvo ao lado, sim. Fora da Guarda (Seguir), não repara. */
    @GameTest(template = PLATFORM)
    public static void guardRepairOnlyBlockedByNearbyFight(GameTestHelper helper) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), -4, -4);
        recruit(w, UUID.randomUUID());
        w.setCombatMode(WarriorCompanionEntity.MODE_FOLLOW);
        check(helper, !w.canRepairGearNow(), "seguindo o dono não deveria reparar");

        w.setCombatMode(WarriorCompanionEntity.MODE_GUARD);
        check(helper, w.canRepairGearNow(), "de Guarda e sem luta deveria poder reparar");

        Zombie far = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, new BlockPos(4, 1, 4).offset(4, 20, 4));
        w.setTarget(far);
        check(helper, w.canRepairGearNow(), "alvo a mais de 8 blocos não deveria travar o reparo");

        Zombie near = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(-3, 0, -4));
        w.setTarget(near);
        check(helper, !w.canRepairGearNow(), "alvo ao lado deveria travar o reparo");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void repairMaterialMatchesItem(GameTestHelper helper) {
        check(helper, WarriorEquipmentWear.isRepairMaterial(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.IRON_INGOT)),
                "lingote de ferro conserta espada de ferro");
        check(helper, WarriorEquipmentWear.isRepairMaterial(new ItemStack(Items.LEATHER_BOOTS), new ItemStack(Items.LEATHER)),
                "couro conserta bota de couro");
        check(helper, !WarriorEquipmentWear.isRepairMaterial(new ItemStack(Items.IRON_SWORD), new ItemStack(Items.DIAMOND)),
                "diamante não conserta espada de ferro");
        // Sem o SLU no ambiente de teste, a integração fica desligada
        check(helper, io.github.raffasanttos.epicvanguard.compat.SluRepairCompat.repairStone() == null,
                "sem o SLU não deveria achar a Repairstone");
        helper.succeed();
    }

    // ── combate à distância e fogo amigo ─────────────────────────────────────

    @GameTest(template = PLATFORM)
    public static void warriorArrowsSpareAllies(GameTestHelper helper) {
        UUID owner = UUID.randomUUID();
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 1, 0);
        recruit(w, owner);
        WarriorCompanionEntity ally = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 2, 0);
        recruit(ally, owner);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(-2, 0, 0));

        float allyHealth = ally.getHealth();
        boolean allyHurt = ally.hurt(w.damageSources().arrow(new Arrow(helper.getLevel(), w), w), 5.0F);
        check(helper, !allyHurt && ally.getHealth() == allyHealth, "a flecha do guerreiro não deveria ferir um aliado do mesmo dono");
        boolean zombieHurt = zombie.hurt(w.damageSources().arrow(new Arrow(helper.getLevel(), w), w), 5.0F);
        check(helper, zombieHurt, "a flecha do guerreiro deveria ferir o zumbi");
        helper.succeed();
    }

    private static WarriorCompanionEntity bowman(GameTestHelper helper, UUID owner) {
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.ARCHER_COMPANION.get(), -4, 0);
        recruit(w, owner);
        w.getWarriorInventory().setItem(WarriorInventory.SLOT_WEAPON_MAIN, new ItemStack(Items.BOW));
        w.getWarriorInventory().setItem(WarriorInventory.SLOT_BACKPACK_START, new ItemStack(Items.ARROW, 64));
        w.syncEquipmentWithInventory();
        return w;
    }

    /** Atira e move a flecha na hora: o chunk do teste pode ainda não estar ativo. */
    private static void shootAndFly(GameTestHelper helper, WarriorCompanionEntity archer, Zombie zombie) {
        WarriorRangedHelper.shootAt(archer, zombie, 1.0F);
        for (Arrow arrow : helper.getLevel().getEntitiesOfClass(Arrow.class, archer.getBoundingBox().inflate(4.0D), a -> a.getOwner() == archer)) {
            for (int i = 0; i < 10 && !arrow.isRemoved(); i++) arrow.tick();
        }
    }

    /** Colega no meio, colado no zumbi: a flecha atravessa o colega e acerta o zumbi. */
    @GameTest(template = PLATFORM, timeoutTicks = 60)
    public static void arrowPassesThroughAllyAndHitsEnemy(GameTestHelper helper) {
        UUID owner = UUID.randomUUID();
        WarriorCompanionEntity archer = bowman(helper, owner);
        WarriorCompanionEntity ally = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 1, 0);
        recruit(ally, owner);
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(2, 0, 0));
        float allyHealth = ally.getHealth();
        shootAndFly(helper, archer, zombie);
        check(helper, zombie.getHealth() < zombie.getMaxHealth(), "a flecha deveria atravessar o colega e ferir o zumbi");
        check(helper, ally.getHealth() == allyHealth, "o colega não deveria se ferir");
        helper.succeed();
    }

    /** Monstro que acabou de apanhar de outro companheiro: a flecha fere em vez de ricochetear. */
    @GameTest(template = PLATFORM, timeoutTicks = 60)
    public static void arrowHurtsRecentlyHitEnemy(GameTestHelper helper) {
        WarriorCompanionEntity archer = bowman(helper, UUID.randomUUID());
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(2, 0, 0));
        zombie.hurt(zombie.damageSources().generic(), 12.0F);
        float before = zombie.getHealth();
        shootAndFly(helper, archer, zombie);
        check(helper, zombie.getHealth() < before, "a flecha deveria ferir o zumbi que acabou de apanhar");
        helper.succeed();
    }

    /** Puxando o arco, o corpo fica virado exatamente para o alvo. */
    @GameTest(template = PLATFORM, timeoutTicks = 200)
    public static void bowmanFacesTargetWhileDrawing(GameTestHelper helper) {
        WarriorCompanionEntity w = helper.spawn(ModEntityTypes.ARCHER_COMPANION.get(), CENTER.offset(-4, 0, -4));
        w.getWarriorInventory().setItem(WarriorInventory.SLOT_WEAPON_MAIN, new ItemStack(Items.BOW));
        w.getWarriorInventory().setItem(WarriorInventory.SLOT_BACKPACK_START, new ItemStack(Items.ARROW, 64));
        w.syncEquipmentWithInventory();
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(4, 0, 4));
        helper.onEachTick(() -> {
            w.setTarget(zombie);
            if (w.isUsingItem() && w.getTicksUsingItem() > 3) {
                double want = Math.toDegrees(Math.atan2(zombie.getZ() - w.getZ(), zombie.getX() - w.getX())) - 90.0D;
                double off = Math.abs(net.minecraft.util.Mth.wrapDegrees(want - w.yBodyRot));
                check(helper, off < 3.0D, "puxando o arco deveria estar virado para o alvo, desvio de " + off + " graus");
                helper.succeed();
            }
        });
    }

    /** A mira acerta o meio do alvo em toda distância de tiro, parado ou andando. */
    @GameTest(template = PLATFORM)
    public static void arrowAimHitsAtEveryRange(GameTestHelper helper) {
        for (double speed : new double[]{1.9D, 2.5D, 3.15D}) {
            for (double dist = 2.0D; dist <= 30.0D; dist += 1.0D) {
                for (double walk : new double[]{0.0D, 0.15D}) {
                    net.minecraft.world.phys.Vec3 target = new net.minecraft.world.phys.Vec3(dist, -0.5D, 0.0D);
                    net.minecraft.world.phys.Vec3 move = new net.minecraft.world.phys.Vec3(0.0D, 0.0D, walk);
                    net.minecraft.world.phys.Vec3 v = WarriorRangedHelper.aimDirection(net.minecraft.world.phys.Vec3.ZERO, target, move, speed)
                            .normalize().scale(speed);
                    net.minecraft.world.phys.Vec3 pos = net.minecraft.world.phys.Vec3.ZERO;
                    double best = 99.0D;
                    for (int t = 0; t < 60; t++) { // mesma física do AbstractArrow
                        for (int k = 0; k <= 10; k++) {
                            best = Math.min(best, pos.add(v.scale(k / 10.0D)).distanceTo(target.add(move.scale(t + k / 10.0D))));
                        }
                        pos = pos.add(v);
                        v = v.scale(0.99D).subtract(0.0D, 0.05D, 0.0D);
                    }
                    check(helper, best < 0.35D, "errou por " + best + " a " + dist + " blocos, velocidade " + speed);
                }
            }
        }
        helper.succeed();
    }

    // ── especializações ──────────────────────────────────────────────────────

    @GameTest(template = PLATFORM)
    public static void archerStartsWithBowAndArrows(GameTestHelper helper) {
        WarriorCompanionEntity archer = spawn(helper, ModEntityTypes.ARCHER_COMPANION.get(), 0, 0);
        archer.applyEquipmentTier(0);
        ItemStack main = archer.getWarriorInventory().getItem(WarriorInventory.SLOT_WEAPON_MAIN);
        check(helper, main.getItem() instanceof BowItem || main.getItem() instanceof CrossbowItem, "Arqueiro deveria ter arco, tem " + main);
        check(helper, WarriorRangedHelper.findArrowSlot(archer) != -1, "Arqueiro deveria ter flechas");
        check(helper, WarriorRangedHelper.canFightAtRange(archer), "Arqueiro deveria lutar à distância");
        check(helper, archer.getSpecialization() == WarriorCompanionEntity.SPEC_ARCHER, "especialização errada");

        WarriorCompanionEntity plain = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 2, 0);
        plain.getWarriorInventory().setItem(WarriorInventory.SLOT_WEAPON_MAIN, new ItemStack(Items.BOW));
        plain.syncEquipmentWithInventory();
        archer.syncEquipmentWithInventory();
        if (archer.getMainHandItem().getItem() instanceof BowItem) {
            check(helper, WarriorRangedHelper.getDrawTicks(archer) < WarriorRangedHelper.getDrawTicks(plain),
                    "Arqueiro deveria puxar o arco mais rápido");
        }
        helper.succeed();
    }

    /** A IA do Epic Fight (perseguir e socar) tinha prioridade sobre a do arco: o Arqueiro com flechas ia bater com a mão. */
    @GameTest(template = PLATFORM, timeoutTicks = 100)
    public static void archerWithArrowsUsesTheBowGoal(GameTestHelper helper) {
        WarriorCompanionEntity archer = helper.spawn(ModEntityTypes.ARCHER_COMPANION.get(), CENTER.offset(-2, 0, 0));
        WarriorInventory inv = archer.getWarriorInventory();
        inv.setItem(WarriorInventory.SLOT_WEAPON_MAIN, new ItemStack(Items.BOW));
        inv.setItem(WarriorInventory.SLOT_BACKPACK_START, new ItemStack(Items.ARROW, 64));
        archer.syncEquipmentWithInventory();
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(2, 0, 0));
        helper.onEachTick(() -> {
            archer.setTarget(zombie);
            // A IA de perseguir do Epic Fight só procura alvo a cada 20 ticks: olha a luta toda, não um instante
            String running = archer.goalSelector.getRunningGoals()
                    .map(g -> g.getGoal().getClass().getName()).toList().toString();
            check(helper, !running.contains("epicfight"), "deveria lutar só com o arco, está em " + running);
        });
        helper.runAfterDelay(60, () -> {
            check(helper, archer.goalSelector.getRunningGoals().anyMatch(g -> g.getGoal() instanceof io.github.raffasanttos.epicvanguard.entity.ai.WarriorRangedCombatGoal),
                    "deveria estar lutando com o arco");
            helper.succeed();
        });
    }

    @GameTest(template = PLATFORM)
    public static void archerSwapsToMeleeWithoutArrows(GameTestHelper helper) {
        UUID owner = UUID.randomUUID();
        WarriorCompanionEntity archer = spawn(helper, ModEntityTypes.ARCHER_COMPANION.get(), 0, 0);
        recruit(archer, owner);
        WarriorInventory inv = archer.getWarriorInventory();
        inv.setItem(WarriorInventory.SLOT_WEAPON_MAIN, new ItemStack(Items.BOW));
        inv.setItem(WarriorInventory.SLOT_BACKPACK_START, new ItemStack(Items.IRON_SWORD));
        Zombie zombie = helper.spawnWithNoFreeWill(EntityType.ZOMBIE, CENTER.offset(-2, 0, 0));
        archer.setTarget(zombie);

        WarriorRangedHelper.manageWeaponSwap(archer);
        check(helper, inv.getItem(WarriorInventory.SLOT_WEAPON_MAIN).is(Items.IRON_SWORD), "sem flechas deveria sacar a espada");

        archer.setTarget(null);
        inv.setItem(WarriorInventory.SLOT_BACKPACK_START + 1, new ItemStack(Items.ARROW, 8));
        WarriorRangedHelper.manageWeaponSwap(archer);
        check(helper, inv.getItem(WarriorInventory.SLOT_WEAPON_MAIN).is(Items.BOW), "com flechas e fora de combate deveria voltar ao arco");
        helper.succeed();
    }

    @GameTest(template = PLATFORM)
    public static void standardBearerAuraProtectsAllies(GameTestHelper helper) {
        UUID owner = UUID.randomUUID();
        WarriorCompanionEntity bearer = spawn(helper, ModEntityTypes.STANDARD_BEARER_COMPANION.get(), 0, 0);
        recruit(bearer, owner);
        bearer.applyEquipmentTier(0);
        check(helper, bearer.getWarriorInventory().getItem(WarriorInventory.SLOT_BANNER).getItem() instanceof BannerItem,
                "Porta-estandarte deveria começar com estandarte");
        check(helper, bearer.getBackBanner().getItem() instanceof BannerItem, "o estandarte deveria aparecer nas costas");
        check(helper, bearer.getOffhandItem().isEmpty(), "o estandarte não deveria ocupar a mão");

        // Save antigo: estandarte na mão secundária vai para as costas
        net.minecraft.nbt.CompoundTag old = new net.minecraft.nbt.CompoundTag();
        WarriorInventory oldInv = new WarriorInventory();
        oldInv.setItem(WarriorInventory.SLOT_WEAPON_OFF, new ItemStack(Items.RED_BANNER));
        bearer.addAdditionalSaveData(old);
        net.minecraft.nbt.CompoundTag oldInvTag = new net.minecraft.nbt.CompoundTag();
        oldInv.saveToNBT(oldInvTag);
        old.put("WarriorInventory", oldInvTag);
        bearer.readAdditionalSaveData(old);
        check(helper, bearer.getWarriorInventory().getItem(WarriorInventory.SLOT_BANNER).is(Items.RED_BANNER)
                && bearer.getWarriorInventory().getItem(WarriorInventory.SLOT_WEAPON_OFF).isEmpty(), "o estandarte antigo deveria ir para as costas");

        WarriorCompanionEntity ally = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 2, 0);
        recruit(ally, owner);
        WarriorCompanionEntity stranger = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), -2, 0);

        bearer.applyBannerAura();
        check(helper, ally.hasEffect(MobEffects.DAMAGE_RESISTANCE), "aliado deveria receber Resistência");
        check(helper, bearer.hasEffect(MobEffects.DAMAGE_RESISTANCE), "o próprio Porta-estandarte deveria receber Resistência");
        check(helper, !stranger.hasEffect(MobEffects.DAMAGE_RESISTANCE), "guerreiro de outro dono não deveria receber a aura");

        bearer.getWarriorInventory().setItem(WarriorInventory.SLOT_BANNER, ItemStack.EMPTY);
        check(helper, !bearer.hasBannerRaised(), "sem estandarte não há aura");
        helper.succeed();
    }

    // ── montarias ────────────────────────────────────────────────────────────

    @GameTest(template = PLATFORM)
    public static void warriorMountsOwnersSaddledHorse(GameTestHelper helper) {
        UUID owner = UUID.randomUUID();
        WarriorCompanionEntity w = spawn(helper, ModEntityTypes.WARRIOR_COMPANION.get(), 1, 0);
        recruit(w, owner);

        Horse wild = helper.spawn(EntityType.HORSE, CENTER.offset(-2, 0, -2));
        check(helper, !WarriorMountHelper.isSuitableMount(w, wild), "cavalo selvagem não serve");

        Horse horse = helper.spawn(EntityType.HORSE, CENTER.offset(2, 0, 2));
        horse.setAge(0);
        horse.setTamed(true);
        horse.setOwnerUUID(owner);
        check(helper, !WarriorMountHelper.isSuitableMount(w, horse), "cavalo sem sela não serve");
        horse.equipSaddle(null);
        check(helper, WarriorMountHelper.isSuitableMount(w, horse), "cavalo domado e selado do dono deveria servir");

        Horse otherOwners = helper.spawn(EntityType.HORSE, CENTER.offset(-2, 0, 2));
        otherOwners.setAge(0);
        otherOwners.setTamed(true);
        otherOwners.setOwnerUUID(UUID.randomUUID());
        otherOwners.equipSaddle(null);
        check(helper, !WarriorMountHelper.isSuitableMount(w, otherOwners), "cavalo de outro jogador não serve");

        WarriorMountHelper.ride(w, horse);
        check(helper, w.getVehicle() == horse, "o guerreiro deveria estar montado");
        check(helper, horse.getControllingPassenger() == w, "o guerreiro deveria controlar o cavalo");
        check(helper, horse.getUUID().equals(w.getMountUUID()), "a montaria deveria ser lembrada");

        // Dono ausente/a pé: o guerreiro desmonta
        WarriorMountHelper.tickMounted(w);
        check(helper, !w.isPassenger(), "sem o dono montado o guerreiro deveria desmontar");
        helper.succeed();
    }
}
