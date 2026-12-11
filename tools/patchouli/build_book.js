// Gera o livro do Patchouli (Guia da Vanguarda) em inglês e português.
// Uso: node tools/patchouli/build_book.js   (a partir da raiz do mod)
// Edite o texto aqui e rode de novo: os JSON em src/main/resources são sobrescritos.
const fs = require('fs');
const path = require('path');

const ROOT = path.resolve(__dirname, '..', '..');
const NS = 'epicvanguard';
const BOOK = 'guide';
const ASSETS = path.join(ROOT, 'src/main/resources/assets', NS, 'patchouli_books', BOOK);

// ── Categorias ─────────────────────────────────────────────────────────────
const categories = [
  { id: 'getting_started', icon: 'epicvanguard:gold_coin', sortnum: 0,
    en: ['Getting Started', 'Gold coins, where to find mercenaries and how to hire them.'],
    pt: ['Primeiros Passos', 'Moedas de ouro, onde achar mercenários e como contratá-los.'] },
  { id: 'commanding', icon: 'minecraft:iron_sword', sortnum: 1,
    en: ['Commanding Companions', 'The companion screen, stances, inventory and how they protect you.'],
    pt: ['Comandando Companheiros', 'A tela do companheiro, posturas, inventário e como eles te protegem.'] },
  { id: 'classes', icon: 'minecraft:experience_bottle', sortnum: 2,
    en: ['Classes & Progression', 'Levels, the three classes and their warcries.'],
    pt: ['Classes e Progressão', 'Níveis, as três classes e seus gritos de guerra.'] },
  { id: 'vanguard_point', icon: 'epicvanguard:vanguard_point', sortnum: 3,
    en: ['The Vanguard Point', 'Summon new mercenary companies to your base.'],
    pt: ['O Vanguard Point', 'Convoque novas companhias de mercenários para a sua base.'] },
  { id: 'reference', icon: 'minecraft:command_block', sortnum: 4,
    en: ['Commands & Settings', 'Chat commands, friendly fire and the server config file.'],
    pt: ['Comandos e Configurações', 'Comandos de chat, fogo amigo e o arquivo de config do servidor.'] },
];

// ── Entradas ───────────────────────────────────────────────────────────────
// Cada página: { type, ...campos } com text/title em { en, pt }.
const t = (en, pt) => ({ en, pt });

const entries = [
  // ═══ Primeiros passos ═══
  { category: 'getting_started', id: 'introduction', icon: 'epicvanguard:warrior_companion_spawn_egg', sortnum: 0,
    name: t('Welcome, Commander', 'Bem-vindo, Comandante'),
    pages: [
      { type: 'text', text: t(
        'Epic Vanguard adds $(thing)mercenary companions$(): warriors you hire with $(item)Gold Coins$(), equip, and lead into battle.$(br2)They level up, belong to a $(thing)class$() with its own warcry, eat and drink potions on their own and follow you through teleports and dimensions.',
        'O Epic Vanguard adiciona $(thing)companheiros mercenários$(): guerreiros que você contrata com $(item)Moedas de Ouro$(), equipa e leva para a batalha.$(br2)Eles sobem de nível, pertencem a uma $(thing)classe$() com grito de guerra próprio, comem e bebem poções sozinhos e te seguem por teleportes e dimensões.') },
      { type: 'entity', entity: 'epicvanguard:guardian_companion', scale: 0.9, text: t(
        'With $(item)Epic Fight$() installed, companions fight with its animations. Without it, they use regular Minecraft combat.',
        'Com o $(item)Epic Fight$() instalado, os companheiros lutam com as animações dele. Sem ele, usam o combate normal do Minecraft.') },
    ] },
  { category: 'getting_started', id: 'gold_coins', icon: 'epicvanguard:gold_coin', sortnum: 1,
    name: t('Gold Coins', 'Moedas de Ouro'),
    pages: [
      { type: 'spotlight', item: 'epicvanguard:gold_coin', text: t(
        'Mercenaries only work for $(item)Gold Coins$(). You need them to hire a companion and to post a request at a $(l:epicvanguard:vanguard_point/vanguard_point)Vanguard Point$().',
        'Mercenários só trabalham por $(item)Moedas de Ouro$(). Você precisa delas para contratar um companheiro e para publicar um edital no $(l:epicvanguard:vanguard_point/vanguard_point)Vanguard Point$().') },
      { type: 'crafting', recipe: 'epicvanguard:gold_coin', recipe2: 'epicvanguard:gold_nuggets_from_coin', text: t(
        'Two gold ingots make one coin. A coin can be melted back into 18 gold nuggets.',
        'Dois lingotes de ouro fazem uma moeda. Uma moeda pode ser desfeita em 18 pepitas de ouro.') },
    ] },
  { category: 'getting_started', id: 'finding_mercenaries', icon: 'minecraft:compass', sortnum: 2,
    name: t('Finding Mercenaries', 'Onde Achar Mercenários'),
    pages: [
      { type: 'text', title: t('Warrior Houses', 'Casas de Guerreiro'), text: t(
        'Small $(thing)warrior houses$() are scattered across the Overworld. When you get close to one for the first time, a mercenary is waiting there to be hired.$(br2)Every mercenary belongs to one of the classes: $(l:epicvanguard:classes/berserker)Berserker$(), $(l:epicvanguard:classes/guardian)Guardian$(), $(l:epicvanguard:classes/duelist)Duelist$(), $(l:epicvanguard:classes/archer)Archer$() or $(l:epicvanguard:classes/standard_bearer)Standard-bearer$().',
        'Pequenas $(thing)casas de guerreiro$() estão espalhadas pelo Overworld. Na primeira vez que você chega perto de uma, há um mercenário esperando para ser contratado.$(br2)Todo mercenário pertence a uma das classes: $(l:epicvanguard:classes/berserker)Berserker$(), $(l:epicvanguard:classes/guardian)Guardião$(), $(l:epicvanguard:classes/duelist)Duelista$(), $(l:epicvanguard:classes/archer)Arqueiro$() ou $(l:epicvanguard:classes/standard_bearer)Porta-estandarte$().') },
      { type: 'text', title: t('Prisoners of War', 'Prisioneiros de Guerra'), text: t(
        'Next to $(thing)Pillager Outposts$() you may find a wooden cage holding a $(thing)prisoner$(): weak, unarmed and wounded.$(br2)Rescue them for free: see $(l:epicvanguard:getting_started/recruiting)Hiring a Companion$().',
        'Perto dos $(thing)Postos de Saqueadores$() pode haver uma cela de madeira com um $(thing)prisioneiro$(): fraco, desarmado e ferido.$(br2)Você pode resgatá-lo de graça: veja $(l:epicvanguard:getting_started/recruiting)Contratando um Companheiro$().') },
      { type: 'text', title: t('Calling a Company', 'Convocando uma Companhia'), text: t(
        'You can also build a $(l:epicvanguard:vanguard_point/vanguard_point)Vanguard Point$() at your base and pay to have a new mercenary march to you.',
        'Você também pode construir um $(l:epicvanguard:vanguard_point/vanguard_point)Vanguard Point$() na sua base e pagar para um novo mercenário marchar até você.') },
    ] },
  { category: 'getting_started', id: 'recruiting', icon: 'minecraft:writable_book', sortnum: 3,
    name: t('Hiring a Companion', 'Contratando um Companheiro'),
    pages: [
      { type: 'text', title: t('Contract of Honor', 'Contrato de Honra'), text: t(
        '$(thing)Right-click$() a mercenary to open the $(thing)Contract of Honor$(). It shows their name, rank and price.$(br2)If you carry enough $(item)Gold Coins$(), press $(thing)Seal Pact$(). The coins are taken from your inventory and the mercenary swears loyalty to you.',
        'Clique com o $(thing)botão direito$() num mercenário para abrir o $(thing)Contrato de Honra$(). Ele mostra o nome, a patente e o preço.$(br2)Se você tiver $(item)Moedas de Ouro$() suficientes, aperte $(thing)Selar Pacto$(). As moedas saem do seu inventário e o mercenário jura lealdade a você.') },
      { type: 'text', title: t('Ranks and Prices', 'Patentes e Preços'), text: t(
        'The price depends on the gear they come with:$(br)$(li)$(thing)Recruit$(): leather and wood, level 1, 20 to 30 coins.$(li)$(thing)Veteran$(): chainmail, stone and shield, level 2, 40 to 50 coins.$(li)$(thing)Elite$(): iron and shield, level 3, 60 to 80 coins.$(br2)Their starting gear is yours to keep and upgrade.',
        'O preço depende do equipamento com que ele vem:$(br)$(li)$(thing)Recruta$(): couro e madeira, nível 1, 20 a 30 moedas.$(li)$(thing)Veterano$(): cota de malha, pedra e escudo, nível 2, 40 a 50 moedas.$(li)$(thing)Elite$(): ferro e escudo, nível 3, 60 a 80 moedas.$(br2)O equipamento inicial passa a ser seu para melhorar.') },
      { type: 'text', title: t('Rescuing a Prisoner', 'Resgatando um Prisioneiro'), text: t(
        'A prisoner joins you for free. $(thing)Right-click$() them holding $(item)food$(), a $(item)potion$() or a $(item)sword or axe$().$(br2)They are healed, lose their weakness and swear loyalty. A weapon you hand over goes straight to their main hand.',
        'Um prisioneiro se junta a você de graça. Clique nele com o $(thing)botão direito$() segurando $(item)comida$(), uma $(item)poção$() ou uma $(item)espada ou machado$().$(br2)Ele é curado, perde a fraqueza e jura lealdade. A arma que você entregar vai direto para a mão principal dele.') },
    ] },

  // ═══ Comandando ═══
  { category: 'commanding', id: 'companion_screen', icon: 'minecraft:chest', sortnum: 0,
    name: t('The Companion Screen', 'A Tela do Companheiro'),
    pages: [
      { type: 'text', text: t(
        '$(thing)Right-click$() your companion to open their screen (owner only).$(br)On the right side:$(li)$(thing)Stance$(): cycles between $(l:epicvanguard:commanding/stances)Follow, Guard and Stay$().$(li)$(thing)Stop$(): ends the current fight and clears the target.$(li)Three $(thing)tactic buttons$(), explained on the next page.',
        'Clique com o $(thing)botão direito$() no seu companheiro para abrir a tela dele (só o dono).$(br)No lado direito:$(li)$(thing)Postura$(): alterna entre $(l:epicvanguard:commanding/stances)Seguir, Guarda e Parado$().$(li)$(thing)Parar$(): encerra a luta atual e limpa o alvo.$(li)Três $(thing)botões de tática$(), explicados na próxima página.') },
      { type: 'text', title: t('Tactics', 'Táticas'), text: t(
        'Lit buttons are on, grey ones are off.$(li)$(thing)Sword$(): attack hostile monsters. Off for new recruits.$(li)$(thing)Meat$(): hunt adult animals for food.$(li)$(thing)Hand$(): item pick-up. Green picks up everything they walk over, including what you drop for them; grey picks up nothing. New recruits start with it off.',
        'Botão aceso está ligado, cinza está desligado.$(li)$(thing)Espada$(): atacar monstros hostis. Desligado ao recrutar.$(li)$(thing)Carne$(): caçar animais adultos para comida.$(li)$(thing)Mão$(): coleta de itens. Verde pega tudo por onde passa, inclusive o que você joga para ele; cinza não pega nada. Recrutas novos começam com ela desligada.') },
      { type: 'text', title: t('Tabs and Name', 'Abas e Nome'), text: t(
        'The $(thing)Backpack$() tab shows their gear and health; the $(thing)Skills$() tab shows what every companion unlocks by level; the $(thing)Talents$() tab has the ones unique to their class.$(br2)To rename a companion, press the $(thing)pencil$(), use a named $(item)Name Tag$() on them, or the $(l:epicvanguard:reference/commands)rename command$().',
        'A aba $(thing)Mochila$() mostra o equipamento e a vida; a aba $(thing)Habilidades$() mostra o que todo companheiro libera por nível; a aba $(thing)Talentos$() tem os únicos da classe dele.$(br2)Para renomear um companheiro, aperte o $(thing)lápis$(), use uma $(item)Etiqueta$() com nome nele, ou o $(l:epicvanguard:reference/commands)comando de renomear$().') },
    ] },
  { category: 'commanding', id: 'stances', icon: 'minecraft:shield', sortnum: 1,
    name: t('Stances', 'Posturas'),
    pages: [
      { type: 'text', text: t(
        '$(thing)Follow$() (default): walks with you and fights what threatens you. More than 13 blocks behind for 2 seconds, they teleport to your side, even across dimensions or from unloaded chunks. In a fight they finish it, unless you get over 32 blocks away.',
        '$(thing)Seguir$() (padrão): anda com você e luta contra o que te ameaça. Mais de 13 blocos para trás por 2 segundos, se teleporta para o seu lado, até entre dimensões ou de chunks descarregados. Numa luta, termina a luta, a menos que você passe de 32 blocos.') },
      { type: 'text', text: t(
        '$(thing)Guard$(): defends the spot where you set it. They attack enemies up to about 16 blocks from the post (24 with a bow) and then walk back to it. Enemies further away are ignored, unless you order an attack with the $(l:epicvanguard:commanding/war_horn)War Horn$().$(br2)$(thing)Stay$(): stands still and chases nothing, but defends themselves.$(br2)In $(thing)Guard$() or $(thing)Stay$() they never teleport to you. Use the $(l:epicvanguard:reference/commands)call command$() to bring them back.',
        '$(thing)Guarda$(): defende o ponto escolhido. Ataca inimigos a até uns 16 blocos do posto (24 com arco) e depois volta para ele. Inimigos mais longe são ignorados, a não ser que você mande atacar com a $(l:epicvanguard:commanding/war_horn)Corneta$().$(br2)$(thing)Parado$(): fica imóvel e não persegue nada, mas se defende.$(br2)Em $(thing)Guarda$() ou $(thing)Parado$() eles nunca se teleportam até você. Use o $(l:epicvanguard:reference/commands)comando de chamar$() para trazê-los de volta.') },
      { type: 'text', title: t('Quick Orders', 'Ordens Rápidas'), text: t(
        '$(thing)Sneak + right-click$() your companion with an empty hand to cycle $(thing)Follow$() → $(thing)Guard$() → $(thing)Stay$() without opening the screen. Guard protects the spot where they are at that moment.$(br2)To command everyone at once, use the $(l:epicvanguard:commanding/war_horn)Vanguard War Horn$().',
        '$(thing)Agachado + botão direito$() no companheiro, de mão vazia, alterna $(thing)Seguir$() → $(thing)Guarda$() → $(thing)Parado$() sem abrir a tela. A Guarda protege o lugar onde ele está naquele momento.$(br2)Para comandar todos de uma vez, use a $(l:epicvanguard:commanding/war_horn)Corneta da Vanguarda$().') },
    ] },
  { category: 'commanding', id: 'inventory', icon: 'minecraft:bundle', sortnum: 2,
    name: t('Gear and Backpack', 'Equipamento e Mochila'),
    pages: [
      { type: 'text', text: t(
        'Every companion has $(thing)4 armor slots$(), a $(thing)main weapon$() slot, an $(thing)off-hand$() slot for a shield or second weapon, and a $(thing)15-slot backpack$().$(br2)Swords, axes, Epic Fight weapons and most modded weapons fit the weapon slots. Shift-click sends armor and weapons to the right slot.',
        'Todo companheiro tem $(thing)4 slots de armadura$(), um slot de $(thing)arma principal$(), um slot de $(thing)mão secundária$() para escudo ou segunda arma, e uma $(thing)mochila de 15 slots$().$(br2)Espadas, machados, armas do Epic Fight e a maioria das armas de outros mods cabem nos slots de arma. Shift + clique manda armadura e armas para o slot certo.') },
      { type: 'text', text: t(
        'Weapon enchantments work: $(thing)Sharpness$(), $(thing)Smite$(), $(thing)Knockback$(), $(thing)Fire Aspect$() and others. Weapons lose durability like yours and break when worn out.$(br2)Companions $(thing)pick up items$() they walk over, including what you drop for them, when the $(thing)Hand$() button is on.',
        'Os encantamentos da arma funcionam: $(thing)Afiação$(), $(thing)Julgamento$(), $(thing)Repulsão$(), $(thing)Aspecto Flamejante$() e outros. As armas gastam como as suas e quebram quando acabam.$(br2)Companheiros $(thing)pegam itens$() do chão ao passar por cima, inclusive o que você joga para eles, quando o botão $(thing)Mão$() está ligado.') },
      { type: 'text', title: t('Auto-Equip', 'Auto-Equipar'), text: t(
        'Put better gear in the $(thing)backpack$() and the companion wears it on their own after a moment out of combat: armor by protection, melee weapon by damage, a shield if the off-hand is empty (not for the Archer; the Standard-bearer puts a banner on their back instead). The old piece goes back to the backpack.$(br2)They never swap out a bow or crossbow, and skip nearly broken items.',
        'Coloque equipamento melhor na $(thing)mochila$() e o companheiro veste sozinho depois de um tempo fora de combate: armadura pela proteção, arma corpo a corpo pelo dano, escudo se a mão secundária estiver vazia (menos o Arqueiro; o Porta-estandarte põe um estandarte nas costas). A peça antiga volta para a mochila.$(br2)Ele nunca troca um arco ou besta e ignora itens quase quebrados.') },
      { type: 'text', title: t('Wear and Repair', 'Desgaste e Reparo'), text: t(
        'Armor, shields and weapons wear out like yours. When an item drops below $(thing)10%$() durability you get a warning in chat. If it breaks, they swap to the best spare from the backpack on their own.$(br2)$(thing)Repair$(): while sitting to rest (see $(l:epicvanguard:vanguard_point/base_life)Life at the Base$()) they use materials from the backpack, the same ones an anvil takes (ingots, leather, planks...). Each one restores a quarter of the item.',
        'Armadura, escudo e armas gastam como as suas. Quando um item fica abaixo de $(thing)10%$() de durabilidade, você recebe um aviso no chat. Se quebrar, ele troca sozinho pelo melhor reserva da mochila.$(br2)$(thing)Reparo$(): enquanto está sentado descansando (veja $(l:epicvanguard:vanguard_point/base_life)Vida na Base$()), ele usa materiais da mochila, os mesmos da bigorna (lingotes, couro, tábuas...). Cada um recupera um quarto do item.') },
      { type: 'text', title: t('Bows and Crossbows', 'Arco e Besta'), text: t(
        'Any companion with a $(item)bow$() or $(item)crossbow$() in the main hand and $(item)arrows$() in the backpack fights at range, keeping distance from the target. If a monster gets close, they run away from it and keep shooting. Their arrows pass through you and your other companions.$(br2)Out of arrows in a fight, they draw the best melee weapon from the backpack. The $(l:epicvanguard:classes/archer)Archer$() goes back to the bow when there are arrows again.',
        'Qualquer companheiro com $(item)arco$() ou $(item)besta$() na mão principal e $(item)flechas$() na mochila luta de longe, mantendo distância do alvo. Se um monstro chega perto, ele corre para longe e continua atirando. As flechas dele atravessam você e seus outros companheiros.$(br2)Sem flechas numa luta, ele saca a melhor arma corpo a corpo da mochila. O $(l:epicvanguard:classes/archer)Arqueiro$() volta ao arco quando tiver flechas de novo.') },
      { type: 'text', title: t('If They Fall', 'Se Ele Cair'), text: t(
        'When a companion dies you get a $(thing)chat message$() with their name, how they died and the coordinates and dimension where their items dropped. Everything they carried is on the ground there (grave mods also catch these items).$(br2)The companion is gone for good, so keep them fed and well armored.',
        'Quando um companheiro morre, você recebe uma $(thing)mensagem no chat$() com o nome, como ele morreu e as coordenadas e a dimensão onde os itens caíram. Tudo o que ele carregava fica no chão ali (mods de lápide também guardam esses itens).$(br2)Ele não volta, então mantenha-o alimentado e bem protegido.') },
    ] },
  { category: 'commanding', id: 'survival', icon: 'minecraft:golden_apple', sortnum: 3,
    name: t('Food and Healing', 'Comida e Cura'),
    pages: [
      { type: 'text', text: t(
        'Companions take care of themselves with what is in their $(thing)backpack$():$(li)Out of combat and hurt, they eat $(item)food$() until healed.$(li)They drink $(item)Healing$() and $(item)Regeneration$() potions; the empty bottle is discarded.$(li)In an emergency they prefer the strongest items, like $(item)golden apples$().',
        'Os companheiros se cuidam com o que está na $(thing)mochila$():$(li)Fora de combate e feridos, comem $(item)comida$() até se curarem.$(li)Bebem poções de $(item)Cura$() e $(item)Regeneração$(); o frasco vazio é descartado.$(li)Numa emergência preferem os itens mais fortes, como $(item)maçãs douradas$().') },
      { type: 'text', title: t('Retreat', 'Recuo'), text: t(
        'When their health gets low and they carry something to heal with, they $(thing)roll away$(), retreat and eat before returning to the fight.$(br2)Without any food they keep fighting. They do not regenerate on their own: carry food and potions for them. (Servers can turn natural regeneration on in the config.)',
        'Quando a vida fica baixa e eles têm algo para se curar, eles $(thing)rolam para trás$(), recuam e comem antes de voltar à luta.$(br2)Sem nenhuma comida, continuam lutando. Eles não se regeneram sozinhos: leve comida e poções para eles. (O servidor pode ligar a regeneração natural na config.)') },
    ] },
  { category: 'commanding', id: 'protection', icon: 'minecraft:totem_of_undying', sortnum: 4,
    name: t('Protecting You', 'Protegendo Você'),
    pages: [
      { type: 'text', text: t(
        'Companions in $(thing)Follow$() or $(thing)Guard$() attack whatever hurts you.$(br2)$(thing)Heroic Intervention$(): if your health drops to 3 hearts or less, a nearby companion rushes to the creature attacking you (those with a bow and arrows shoot it instead).$(br2)Companions holding a $(item)shield$() raise it against arrows and incoming blows, and everyone tries to get away from creepers about to explode.',
        'Companheiros em $(thing)Seguir$() ou $(thing)Guarda$() atacam o que te machuca.$(br2)$(thing)Intervenção Heroica$(): se sua vida cair para 3 corações ou menos, um companheiro próximo corre até a criatura que te ataca (quem tem arco e flechas atira de longe).$(br2)Companheiros com $(item)escudo$() o levantam contra flechas e golpes, e todos tentam fugir de creepers prestes a explodir.') },
      { type: 'text', title: t('Friendly Fire', 'Fogo Amigo'), text: t(
        'By default your attacks never hurt your own companions, and companions of the same owner never hit each other. An operator can change this: see $(l:epicvanguard:reference/friendly_fire)Friendly Fire$().',
        'Por padrão seus ataques nunca ferem seus companheiros, e companheiros do mesmo dono nunca se acertam. Um operador pode mudar isso: veja $(l:epicvanguard:reference/friendly_fire)Fogo Amigo$().') },
    ] },
  { category: 'commanding', id: 'war_horn', icon: 'epicvanguard:vanguard_horn', sortnum: 5,
    name: t('Vanguard War Horn', 'Corneta da Vanguarda'),
    pages: [
      { type: 'text', text: t(
        'Blow the horn ($(thing)right-click$()) to give an order to all your companions within 32 blocks:$(li)$(thing)aiming at a creature$(): they all attack it, even if peaceful;$(li)$(thing)aiming at nothing$(): they stop fighting and regroup.$(br2)Companions in $(thing)Guard$() chase the target even far from their post, then go back to it. Companions in $(thing)Stay$() hold their position.$(br2)Players, companions, tamed animals (anyone\'s), villagers, golems and armor stands can\'t be targeted: the horn aims past them.',
        'Toque a corneta ($(thing)botão direito$()) para dar uma ordem a todos os seus companheiros num raio de 32 blocos:$(li)$(thing)mirando numa criatura$(): todos atacam, mesmo pacíficos;$(li)$(thing)mirando no nada$(): param de lutar e se reagrupam.$(br2)Quem está de $(thing)Guarda$() persegue o alvo mesmo longe do posto e depois volta para ele. Quem está em $(thing)Parado$() segura a posição.$(br2)Jogadores, companheiros, animais domesticados (de qualquer um), aldeões, golens e suportes de armadura não podem ser alvo: a corneta mira através deles.') },
      { type: 'text', title: t('Formations', 'Formações'), text: t(
        '$(thing)Sneak + right-click$() with the horn to change how companions in $(thing)Follow$() walk with you:$(li)$(thing)Free$(): each one follows close by (default).$(li)$(thing)Column$(): single file behind you.$(li)$(thing)Line$(): side by side, one row behind you.$(li)$(thing)Circle$(): an escort around you.$(br2)The formation turns with you. In a fight they break formation and come back after.',
        '$(thing)Agachado + botão direito$() com a corneta troca como os companheiros em $(thing)Seguir$() andam com você:$(li)$(thing)Livre$(): cada um segue de perto (padrão).$(li)$(thing)Coluna$(): fila indiana atrás de você.$(li)$(thing)Linha$(): lado a lado, uma fileira atrás de você.$(li)$(thing)Círculo$(): uma escolta em volta de você.$(br2)A formação gira com você. Numa luta eles saem da formação e voltam depois.') },
      { type: 'crafting', recipe: 'epicvanguard:vanguard_horn', text: t(
        'Four copper ingots and a gold coin.', 'Quatro barras de cobre e uma moeda de ouro.') },
    ] },
  { category: 'commanding', id: 'my_company', icon: 'minecraft:filled_map', sortnum: 7,
    name: t('My Company', 'Minha Companhia'),
    pages: [
      { type: 'text', text: t(
        'Press $(thing)J$() (change it in Controls) to open $(thing)My Company$(): a list of all your companions, even the ones far away or in other dimensions.$(br2)Each row shows the class, level, health, stance and where they are: the distance, or the dimension and coordinates. $(thing)far$() means their area is not loaded.',
        'Aperte $(thing)J$() (dá para mudar em Controles) para abrir a $(thing)Minha Companhia$(): a lista de todos os seus companheiros, mesmo os que estão longe ou em outra dimensão.$(br2)Cada linha mostra a classe, o nível, a vida, a postura e onde ele está: a distância, ou a dimensão e as coordenadas. $(thing)longe$() quer dizer que a área dele não está carregada.') },
      { type: 'text', text: t(
        '$(li)$(thing)Call$(): brings that companion to you.$(li)$(thing)Call everyone$(): brings all of them.$(li)The $(thing)stance$() button cycles Follow, Guard and Stay. It only works for companions whose area is loaded: call them first.$(li)$(thing)Formation$(): the same choice as the $(l:epicvanguard:commanding/war_horn)War Horn$().',
        '$(li)$(thing)Chamar$(): traz aquele companheiro até você.$(li)$(thing)Chamar todos$(): traz todos.$(li)O botão de $(thing)postura$() alterna Seguir, Guarda e Parado. Só funciona com quem está numa área carregada: chame-o primeiro.$(li)$(thing)Formação$(): a mesma escolha da $(l:epicvanguard:commanding/war_horn)Corneta$().') },
    ] },
  { category: 'commanding', id: 'mounts', icon: 'minecraft:saddle', sortnum: 6,
    name: t('Mounts', 'Montarias'),
    pages: [
      { type: 'text', text: t(
        'When you ride a horse, companions in $(thing)Follow$() look for a free horse within 16 blocks and ride along. It has to be $(thing)yours$(): tamed by you and saddled. Wild horses and horses of other players are left alone.$(br2)When you get off, they get off too. In a fight, melee companions dismount to fight and archers keep shooting from the saddle. If you ride far away, each companion teleports together with their horse.',
        'Quando você monta num cavalo, companheiros em $(thing)Seguir$() procuram um cavalo livre a até 16 blocos e montam junto. O cavalo precisa ser $(thing)seu$(): domado por você e com sela. Cavalos selvagens e de outros jogadores ficam de fora.$(br2)Quando você desce, eles descem também. Numa luta, quem luta corpo a corpo desce para lutar e quem tem arco continua atirando montado. Se você cavalgar para longe, cada companheiro se teleporta junto com o cavalo.') },
      { type: 'text', text: t(
        'Tip: keep a few saddled horses at your base, one for each companion. Donkeys and mules work too.$(br2)Companions in $(thing)Guard$() or $(thing)Stay$() never mount: they hold their position.$(br2)Servers can turn mounts off or change the search radius in the config.',
        'Dica: deixe alguns cavalos selados na base, um para cada companheiro. Burros e mulas também servem.$(br2)Companheiros em $(thing)Guarda$() ou $(thing)Parado$() nunca montam: eles seguram a posição.$(br2)O servidor pode desligar as montarias ou mudar o raio de busca na config.') },
    ] },

  // ═══ Classes ═══
  { category: 'classes', id: 'leveling', icon: 'minecraft:experience_bottle', sortnum: 0,
    name: t('Levels and Experience', 'Níveis e Experiência'),
    pages: [
      { type: 'text', text: t(
        'Companions gain XP by fighting:$(li)Killing a monster themselves gives the most.$(li)Helping with a kill gives some.$(li)When $(thing)you$() kill a monster, companions within 24 blocks also learn.$(br2)The maximum level is $(thing)20$(). Each level-up heals them by half their health.',
        'Os companheiros ganham XP lutando:$(li)Matar um monstro eles mesmos dá mais.$(li)Ajudar numa morte dá um pouco.$(li)Quando $(thing)você$() mata um monstro, companheiros a até 24 blocos também aprendem.$(br2)O nível máximo é $(thing)20$(). Cada nível novo cura metade da vida.') },
      { type: 'text', title: t('Per Level', 'Por Nível'), text: t(
        'Every level adds:$(li)+1.5 max health$(li)+0.25 base damage$(li)+0.5 natural armor$(li)a little armor toughness and speed$(br2)From $(thing)level 5$() they unlock their class $(l:epicvanguard:classes/warcries)warcry$().',
        'Cada nível adiciona:$(li)+1,5 de vida máxima$(li)+0,25 de dano base$(li)+0,5 de armadura natural$(li)um pouco de resistência de armadura e velocidade$(br2)A partir do $(thing)nível 5$() eles liberam o $(l:epicvanguard:classes/warcries)grito de guerra$() da classe.') },
      { type: 'text', title: t('Classes', 'Classes'), text: t(
        'Every companion already has a class when you meet them: $(l:epicvanguard:classes/berserker)Berserker$(), $(l:epicvanguard:classes/guardian)Guardian$(), $(l:epicvanguard:classes/duelist)Duelist$(), $(l:epicvanguard:classes/archer)Archer$() or $(l:epicvanguard:classes/standard_bearer)Standard-bearer$(). The class never changes.$(br2)Level, XP and gear grow with them; talent points (1 every 2 levels) buy talents that only their class has. There are 10 for each class, and at level 20 the points buy them all.',
        'Todo companheiro já tem uma classe quando você o encontra: $(l:epicvanguard:classes/berserker)Berserker$(), $(l:epicvanguard:classes/guardian)Guardião$(), $(l:epicvanguard:classes/duelist)Duelista$(), $(l:epicvanguard:classes/archer)Arqueiro$() ou $(l:epicvanguard:classes/standard_bearer)Porta-estandarte$(). A classe não muda.$(br2)Nível, XP e equipamento evoluem com ele; os pontos de talento (1 a cada 2 níveis) compram talentos que só a classe dele tem. São 10 por classe, e no nível 20 os pontos compram todos.') },
      { type: 'text', title: t('Skills', 'Habilidades'), text: t(
        'Every companion unlocks these on their own:$(li)$(thing)2$(): +4 health$(li)$(thing)3$(): drinks potions$(li)$(thing)4$(): +2 armor$(li)$(thing)5$(): warcry$(li)$(thing)6$(): gear lasts longer$(li)$(thing)8$(): +8% speed$(li)$(thing)10$(): heals 50% more$(li)$(thing)15$(): survives a lethal blow$(li)$(thing)20$(): stronger warcry',
        'Todo companheiro libera estas sozinho:$(li)$(thing)2$(): +4 de vida$(li)$(thing)3$(): bebe poções$(li)$(thing)4$(): +2 de armadura$(li)$(thing)5$(): grito de guerra$(li)$(thing)6$(): itens duram mais$(li)$(thing)8$(): +8% de velocidade$(li)$(thing)10$(): cura 50% a mais$(li)$(thing)15$(): escapa de um golpe fatal$(li)$(thing)20$(): grito mais forte') },
    ] },
  { category: 'classes', id: 'berserker', icon: 'epicvanguard:berserker_companion_spawn_egg', sortnum: 1,
    name: t('Berserker', 'Berserker'),
    pages: [
      { type: 'entity', entity: 'epicvanguard:berserker_companion', scale: 0.9, name: t('Berserker', 'Berserker'), text: t(
        'All-out offense. Hits harder than the other classes and fights until 20% health before retreating.',
        'Ataque total. Bate mais forte que as outras classes e luta até 20% da vida antes de recuar.') },
      { type: 'text', text: t(
        '$(li)Deals 90% of the weapon damage (other classes deal 75%).$(li)$(thing)Critical hits$(): 20% chance to deal 1.5x damage (up to 30% with talents).$(li)$(thing)Fury$(): below 40% health, deals 20% more damage.$(br2)$(thing)Warcry$(): Fierce Blood Cry. See $(l:epicvanguard:classes/warcries)Warcries$().',
        '$(li)Causa 90% do dano da arma (as outras classes causam 75%).$(li)$(thing)Críticos$(): 20% de chance de causar 1,5x de dano (até 30% com talentos).$(li)$(thing)Fúria$(): abaixo de 40% da vida, causa 20% mais dano.$(br2)$(thing)Grito de guerra$(): Grito de Sangue Feroz. Veja $(l:epicvanguard:classes/warcries)Gritos de Guerra$().') },
      { type: 'text', title: t('Talents', 'Talentos'), text: t(
        'Level needed for each one:$(li)$(thing)2$(): Critical Hit, Brutal Blow$(li)$(thing)4$(): Momentum, Bloodthirst$(li)$(thing)6$(): Frenzy$(li)$(thing)8$(): Early Rage$(li)$(thing)10$(): Blood Rage$(li)$(thing)12$(): Whirling Blow$(li)$(thing)14$(): Executioner$(li)$(thing)16$(): Hot Blood$(br2)Hover over them in the $(thing)Talents$() tab to see what they do.',
        'Nível de cada um:$(li)$(thing)2$(): Golpe Crítico, Golpe Brutal$(li)$(thing)4$(): Embalo, Sede de Sangue$(li)$(thing)6$(): Frenesi$(li)$(thing)8$(): Fúria Precoce$(li)$(thing)10$(): Fúria Sangrenta$(li)$(thing)12$(): Golpe Giratório$(li)$(thing)14$(): Executor$(li)$(thing)16$(): Sangue Quente$(br2)Passe o mouse na aba $(thing)Talentos$() para ver o que fazem.') },
    ] },
  { category: 'classes', id: 'guardian', icon: 'epicvanguard:guardian_companion_spawn_egg', sortnum: 2,
    name: t('Guardian', 'Guardião'),
    pages: [
      { type: 'entity', entity: 'epicvanguard:guardian_companion', scale: 0.9, name: t('Guardian', 'Guardião'), text: t(
        'A living wall. Takes the hits so you do not have to. Give them a shield.',
        'Uma muralha viva. Aguenta os golpes por você. Dê um escudo a ele.') },
      { type: 'text', text: t(
        '$(li)+30% max health.$(li)+6 natural armor and +2 armor toughness.$(li)40% knockback resistance.$(li)Takes 5% less damage from hits (up to 15% with talents).$(li)Pairs best with a shield, which stops attacks from creatures (not falls, fire or lava). With a shield, they keep it raised between attacks and lower it only to strike.$(br2)$(thing)Warcry$(): Bastion\'s Roar, which pulls every nearby monster onto the Guardian.',
        '$(li)+30% de vida máxima.$(li)+6 de armadura natural e +2 de resistência de armadura.$(li)40% de resistência a empurrão.$(li)Recebe 5% menos dano de golpes (até 15% com talentos).$(li)Combina com um escudo, que para ataques de criaturas (não queda, fogo ou lava). Com escudo, ele o mantém erguido entre os ataques e só abaixa para golpear.$(br2)$(thing)Grito de guerra$(): Rugido do Bastião, que puxa todos os monstros próximos para o Guardião.') },
      { type: 'text', title: t('Talents', 'Talentos'), text: t(
        'Level needed for each one:$(li)$(thing)2$(): Thick Skin, Provoker$(li)$(thing)4$(): Wall, Firm Footing$(li)$(thing)6$(): Thorns$(li)$(thing)8$(): Shield Bash$(li)$(thing)10$(): Bodyguard$(li)$(thing)12$(): Quick Roar$(li)$(thing)14$(): Last Bastion$(li)$(thing)16$(): Sentinel$(br2)Hover over them in the $(thing)Talents$() tab to see what they do.',
        'Nível de cada um:$(li)$(thing)2$(): Casca Grossa, Provocador$(li)$(thing)4$(): Muralha, Pé Firme$(li)$(thing)6$(): Espinhos$(li)$(thing)8$(): Golpe de Escudo$(li)$(thing)10$(): Guarda-costas$(li)$(thing)12$(): Rugido Rápido$(li)$(thing)14$(): Último Bastião$(li)$(thing)16$(): Sentinela$(br2)Passe o mouse na aba $(thing)Talentos$() para ver o que fazem.') },
    ] },
  { category: 'classes', id: 'duelist', icon: 'epicvanguard:duelist_companion_spawn_egg', sortnum: 3,
    name: t('Duelist', 'Duelista'),
    pages: [
      { type: 'entity', entity: 'epicvanguard:duelist_companion', scale: 0.9, name: t('Duelist', 'Duelista'), text: t(
        'Fast and slippery. Dodges blows instead of blocking them.',
        'Rápido e escorregadio. Desvia dos golpes em vez de bloqueá-los.') },
      { type: 'text', text: t(
        '$(li)+15% movement speed.$(li)$(thing)Perfect Dodge$(): 18% chance to avoid all damage from an attack or projectile (up to 28% with talents).$(li)Can dodge-roll twice as often as other classes.$(br2)$(thing)Warcry$(): Storm Cry, which staggers nearby enemies and speeds up you and the Duelist.',
        '$(li)+15% de velocidade.$(li)$(thing)Esquiva Perfeita$(): 18% de chance de evitar todo o dano de um ataque ou projétil (até 28% com talentos).$(li)Pode rolar para esquivar duas vezes mais que as outras classes.$(br2)$(thing)Grito de guerra$(): Grito da Tempestade, que desestabiliza inimigos próximos e acelera você e o Duelista.') },
      { type: 'text', title: t('Talents', 'Talentos'), text: t(
        'Level needed for each one:$(li)$(thing)2$(): Perfect Dodge, Quick Hand$(li)$(thing)4$(): Riposte, Reflexes$(li)$(thing)6$(): Shadow Step$(li)$(thing)8$(): Disarm$(li)$(thing)10$(): Duel$(li)$(thing)12$(): Weak Spot$(li)$(thing)14$(): Deep Cut$(li)$(thing)16$(): Blade Dance$(br2)Hover over them in the $(thing)Talents$() tab to see what they do.',
        'Nível de cada um:$(li)$(thing)2$(): Esquiva Perfeita, Mão Leve$(li)$(thing)4$(): Contra-ataque, Reflexos$(li)$(thing)6$(): Passo Sombrio$(li)$(thing)8$(): Desarmar$(li)$(thing)10$(): Duelo$(li)$(thing)12$(): Ponto Fraco$(li)$(thing)14$(): Corte Profundo$(li)$(thing)16$(): Dança das Lâminas$(br2)Passe o mouse na aba $(thing)Talentos$() para ver o que fazem.') },
    ] },
  { category: 'classes', id: 'archer', icon: 'epicvanguard:archer_companion_spawn_egg', sortnum: 4,
    name: t('Archer', 'Arqueiro'),
    pages: [
      { type: 'entity', entity: 'epicvanguard:archer_companion', scale: 0.9, name: t('Archer', 'Arqueiro'), text: t(
        'Fights from a distance with a bow or crossbow. Keep arrows in the backpack.',
        'Luta de longe com arco ou besta. Mantenha flechas na mochila.') },
      { type: 'text', text: t(
        '$(li)Starts with a bow (sometimes a crossbow), arrows and a spare sword for when arrows run out.$(li)Draws 20% faster than other companions with a bow.$(li)+20% bow damage (up to 40% with talents).$(li)Leaves the off hand empty: no shield.$(br2)$(thing)Warcry$(): Arrow Rain. See $(l:epicvanguard:classes/warcries)Warcries$().',
        '$(li)Começa com arco (às vezes besta), flechas e uma espada reserva para quando as flechas acabam.$(li)Puxa o arco 20% mais rápido que os outros companheiros.$(li)+20% de dano com arco (até 40% com talentos).$(li)Deixa a mão secundária vazia: sem escudo.$(br2)$(thing)Grito de guerra$(): Chuva de Flechas. Veja $(l:epicvanguard:classes/warcries)Gritos de Guerra$().') },
      { type: 'text', title: t('Talents', 'Talentos'), text: t(
        'Level needed for each one:$(li)$(thing)2$(): Marksmanship, Sharpshooter$(li)$(thing)4$(): Full Quiver, Quick Escape$(li)$(thing)6$(): Frost Arrow$(li)$(thing)8$(): Piercing Arrow$(li)$(thing)10$(): Eagle Eye$(li)$(thing)12$(): Double Shot$(li)$(thing)14$(): Marked Target$(li)$(thing)16$(): Long Shot$(br2)Hover over them in the $(thing)Talents$() tab to see what they do.',
        'Nível de cada um:$(li)$(thing)2$(): Pontaria, Atirador$(li)$(thing)4$(): Aljava Cheia, Fuga Rápida$(li)$(thing)6$(): Flecha Gelada$(li)$(thing)8$(): Flecha Perfurante$(li)$(thing)10$(): Olho de Águia$(li)$(thing)12$(): Tiro Duplo$(li)$(thing)14$(): Alvo Marcado$(li)$(thing)16$(): Tiro Longo$(br2)Passe o mouse na aba $(thing)Talentos$() para ver o que fazem.') },
    ] },
  { category: 'classes', id: 'standard_bearer', icon: 'epicvanguard:standard_bearer_companion_spawn_egg', sortnum: 5,
    name: t('Standard-bearer', 'Porta-estandarte'),
    pages: [
      { type: 'entity', entity: 'epicvanguard:standard_bearer_companion', scale: 0.9, name: t('Standard-bearer', 'Porta-estandarte'), text: t(
        'Carries a banner into battle and keeps everyone around standing.',
        'Leva um estandarte para a batalha e mantém todos de pé.') },
      { type: 'text', text: t(
        '$(li)With a $(item)banner$() on their back (own slot, below the off hand), gives $(thing)Resistance I$() to you, to themselves and to your companions within 8 blocks (more with talents).$(li)Without the banner there is no aura: keep one in the backpack.$(br2)$(thing)Warcry$(): Rally. See $(l:epicvanguard:classes/warcries)Warcries$().',
        '$(li)Com um $(item)estandarte$() nas costas (espaço próprio, abaixo da mão secundária), dá $(thing)Resistência I$() a você, a ele mesmo e aos seus companheiros a até 8 blocos (mais com talentos).$(li)Sem estandarte não há aura: deixe um na mochila.$(br2)$(thing)Grito de guerra$(): Reagrupar. Veja $(l:epicvanguard:classes/warcries)Gritos de Guerra$().') },
      { type: 'text', title: t('Talents', 'Talentos'), text: t(
        'Level needed for each one:$(li)$(thing)2$(): High Banner, Commanding Voice$(li)$(thing)4$(): March, Learning$(li)$(thing)6$(): High Morale$(li)$(thing)8$(): Courage$(li)$(thing)10$(): Inspiration$(li)$(thing)12$(): Rally Call$(li)$(thing)14$(): Planted Banner$(li)$(thing)16$(): Last Stand$(br2)Hover over them in the $(thing)Talents$() tab to see what they do.',
        'Nível de cada um:$(li)$(thing)2$(): Estandarte Alto, Voz de Comando$(li)$(thing)4$(): Marcha, Aprendizado$(li)$(thing)6$(): Moral Alta$(li)$(thing)8$(): Coragem$(li)$(thing)10$(): Inspiração$(li)$(thing)12$(): Toque de Reunir$(li)$(thing)14$(): Estandarte Fincado$(li)$(thing)16$(): Último Reduto$(br2)Passe o mouse na aba $(thing)Talentos$() para ver o que fazem.') },
    ] },
  { category: 'classes', id: 'warcries', icon: 'minecraft:goat_horn', sortnum: 6,
    name: t('Warcries', 'Gritos de Guerra'),
    pages: [
      { type: 'text', text: t(
        'From $(thing)level 5$(), companions shout a warcry in tough fights: when you or they drop below 40% health, or when 2 or more monsters are within 10 blocks. It recharges in $(thing)50 seconds$(). Buffs reach you within ~16 blocks.$(br2)$(thing)Berserker$(): nearby monsters get Weakness for 10 s. The Berserker gets Strength II and you get Strength I.',
        'A partir do $(thing)nível 5$(), os companheiros dão um grito de guerra em lutas difíceis: quando você ou eles ficam abaixo de 40% da vida, ou quando há 2 ou mais monstros a até 10 blocos. Ele recarrega em $(thing)50 segundos$(). Os bônus te alcançam a até ~16 blocos.$(br2)$(thing)Berserker$(): monstros próximos recebem Fraqueza por 10 s. O Berserker ganha Força II e você ganha Força I.') },
      { type: 'text', text: t(
        '$(thing)Guardian$(): every monster within 12 blocks targets the Guardian. The Guardian gets Resistance II, and you get Strength I and Resistance I for 15 s.$(br2)$(thing)Duelist$(): enemies within 6 blocks are slowed and weakened for a moment. You and the Duelist get Speed II and Strength I for 12 s.',
        '$(thing)Guardião$(): todo monstro a até 12 blocos passa a mirar no Guardião. Ele ganha Resistência II, e você ganha Força I e Resistência I por 15 s.$(br2)$(thing)Duelista$(): inimigos a até 6 blocos ficam lentos e fracos por um instante. Você e o Duelista ganham Velocidade II e Força I por 12 s.') },
      { type: 'text', text: t(
        '$(thing)Archer$(): a rain of arrows falls on up to 6 monsters within 16 blocks.$(br2)$(thing)Standard-bearer$(): you and your companions within 12 blocks heal 2 hearts and get Absorption II for 20 s.$(br2)At $(thing)level 20$() every warcry recharges twice as fast.',
        '$(thing)Arqueiro$(): uma chuva de flechas cai sobre até 6 monstros a até 16 blocos.$(br2)$(thing)Porta-estandarte$(): você e seus companheiros a até 12 blocos curam 2 corações e ganham Absorção II por 20 s.$(br2)No $(thing)nível 20$() todo grito recarrega duas vezes mais rápido.') },
    ] },

  // ═══ Vanguard Point ═══
  { category: 'vanguard_point', id: 'vanguard_point', icon: 'epicvanguard:vanguard_point', sortnum: 0,
    name: t('Posting a Request', 'Publicando um Edital'),
    pages: [
      { type: 'crafting', recipe: 'epicvanguard:vanguard_point_shaped', text: t(
        'The $(item)Vanguard Point$() is a notice board where you call new mercenaries to your base.',
        'O $(item)Vanguard Point$() é um mural onde você chama novos mercenários para a sua base.') },
      { type: 'text', text: t(
        '$(thing)Right-click$() it, put $(item)20 Gold Coins$() in the slot and press $(thing)Post Request$(). Only the player who deposited the coins can use or take them back, and any extra coins are returned.$(br2)A company starts marching and arrives in $(thing)7 in-game days$(). Sleeping through the night counts too.',
        'Clique com o $(thing)botão direito$(), coloque $(item)20 Moedas de Ouro$() no slot e aperte $(thing)Publicar Edital$(). Só quem depositou as moedas pode usá-las ou retirá-las, e as moedas a mais são devolvidas.$(br2)Uma companhia começa a marchar e chega em $(thing)7 dias do jogo$(). Dormir à noite também conta.') },
      { type: 'text', title: t('Arrival', 'Chegada'), text: t(
        'Fireworks and horns announce the arrival. A new mercenary of a random class appears next to the Vanguard Point.$(br2)The 20 coins only pay for the march. To keep the mercenary, you still need to $(l:epicvanguard:getting_started/recruiting)hire them$() normally.$(br2)The march only advances while its chunk is loaded.',
        'Fogos de artifício e cornetas anunciam a chegada. Um novo mercenário de classe sorteada aparece ao lado do Vanguard Point.$(br2)As 20 moedas só pagam a marcha. Para ficar com o mercenário, você ainda precisa $(l:epicvanguard:getting_started/recruiting)contratá-lo$() normalmente.$(br2)A marcha só avança com o chunk carregado.') },
    ] },
  { category: 'vanguard_point', id: 'base_life', icon: 'minecraft:campfire', sortnum: 1,
    name: t('Life at the Base', 'Vida na Base'),
    pages: [
      { type: 'text', text: t(
        'Your companions in $(thing)Guard$() or $(thing)Stay$() near a $(item)Vanguard Point$() patrol around it when there is nothing to fight.$(br2)Near a lit $(item)campfire$(), resting companions sit down around the fire.$(br2)Mercenaries who are not hired yet hang around the closest Vanguard Point.',
        'Seus companheiros em $(thing)Guarda$() ou $(thing)Parado$() perto de um $(item)Vanguard Point$() patrulham em volta dele quando não há nada para enfrentar.$(br2)Perto de uma $(item)fogueira$() acesa, companheiros descansando sentam em volta do fogo.$(br2)Mercenários ainda não contratados ficam pelo Vanguard Point mais próximo.') },
      { type: 'text', title: t('Resting', 'Descanso'), text: t(
        'Out of combat, companions sit to rest next to a lit $(item)campfire$() or, once hired, next to a $(item)Vanguard Point$() (within 8 blocks).$(li)In $(thing)Guard$() or $(thing)Stay$() they rest whenever they can.$(li)In $(thing)Follow$() only while you stand still or sneak nearby.$(br2)While sitting, or in $(thing)Guard$() after 10 seconds without taking damage, they $(thing)repair their gear$() with materials from the backpack.',
        'Fora de combate, os companheiros sentam para descansar perto de uma $(item)fogueira$() acesa ou, depois de contratados, perto de um $(item)Vanguard Point$() (a até 8 blocos).$(li)Em $(thing)Guarda$() ou $(thing)Parado$() descansam sempre que podem.$(li)Em $(thing)Seguir$() só enquanto você fica parado ou agachado por perto.$(br2)Sentados, ou em $(thing)Guarda$() depois de 10 segundos sem levar dano, eles $(thing)reparam o equipamento$() com materiais da mochila.') },
    ] },

  // ═══ Referência ═══
  { category: 'reference', id: 'commands', icon: 'minecraft:command_block', sortnum: 0,
    name: t('Commands', 'Comandos'),
    pages: [
      { type: 'text', text: t(
        '$(thing)/companions$(): lists your companions with clickable buttons.$(li)$(thing)call$(): brings every companion to you.$(li)$(thing)bring <target>$(): brings one companion.$(li)$(thing)goto <target>$(): teleports you to one.$(li)$(thing)rename <target> <name>$()$(li)$(thing)dismiss <target>$(): releases a companion.$(li)$(thing)clean$(): removes missing entries.',
        '$(thing)/companhias$(): lista seus companheiros com botões clicáveis.$(li)$(thing)chamar$(): traz todos até você.$(li)$(thing)trazer <alvo>$(): traz um companheiro.$(li)$(thing)ir <alvo>$(): te teleporta até um.$(li)$(thing)renomear <alvo> <nome>$()$(li)$(thing)dispensar <alvo>$(): libera um companheiro.$(li)$(thing)limpar$(): remove registros perdidos.') },
      { type: 'text', text: t(
        'The $(thing)<target>$() can be the number from the list (like $(thing)#1$()), the name or the ID.$(br2)$(thing)/vanguard$() and $(thing)/companion$() work the same way, and the Portuguese names ($(thing)/companhias chamar$() and others) also work.$(br2)Only operators can use these commands on companions of other players.',
        'O $(thing)<alvo>$() pode ser o número da lista (como $(thing)#1$()), o nome ou o ID.$(br2)$(thing)/vanguard$() e $(thing)/companions$() funcionam igual, e os nomes em inglês ($(thing)/companions call$() e outros) também.$(br2)Só operadores podem usar esses comandos nos companheiros de outros jogadores.') },
    ] },
  { category: 'reference', id: 'friendly_fire', icon: 'minecraft:blaze_powder', sortnum: 1,
    name: t('Friendly Fire', 'Fogo Amigo'),
    pages: [
      { type: 'text', text: t(
        '$(thing)/friendlyfire$() shows the current mode. Operators can change it for the whole server:$(li)$(thing)off$(): your attacks never hurt your companions (default).$(li)$(thing)melee$(): only physical hits and Epic Fight attacks hurt.$(li)$(thing)spells$(): only spells and magic hurt.$(li)$(thing)all$(): everything hurts.',
        '$(thing)/fogoamigo$() mostra o modo atual. Operadores podem mudá-lo para o servidor inteiro:$(li)$(thing)livre$(): seus ataques nunca ferem seus companheiros (padrão).$(li)$(thing)fisico$(): só golpes físicos e ataques do Epic Fight ferem.$(li)$(thing)magias$(): só magias ferem.$(li)$(thing)total$(): tudo fere.') },
    ] },
  { category: 'reference', id: 'server_config', icon: 'minecraft:comparator', sortnum: 2,
    name: t('Server Settings', 'Configurações do Servidor'),
    pages: [
      { type: 'text', text: t(
        'The file $(thing)config/epicvanguard-common.toml$() lets the server owner change:$(li)recruit cost and XP gain;$(li)warcry cooldown and class chances (critical hit, fury, dodge, taunt);$(li)regeneration, ranged combat, wear and repair, mounts;$(li)Vanguard Point requests and follow distances.$(br2)Values in this book are the defaults.',
        'O arquivo $(thing)config/epicvanguard-common.toml$() deixa o dono do servidor mudar:$(li)custo de contratação e ganho de XP;$(li)recarga do grito e chances das classes (crítico, fúria, esquiva, provocação);$(li)regeneração, combate à distância, desgaste e reparo, montarias;$(li)editais do Vanguard Point e distâncias do Seguir.$(br2)Os valores deste livro são os padrões.') },
    ] },
];

// ── Geração ────────────────────────────────────────────────────────────────
function writeJson(file, obj) {
  fs.mkdirSync(path.dirname(file), { recursive: true });
  fs.writeFileSync(file, JSON.stringify(obj, null, 2) + '\n', 'utf8');
}

const LANGS = { en: 'en_us', pt: 'pt_br' };
fs.rmSync(ASSETS, { recursive: true, force: true });

for (const [k, folder] of Object.entries(LANGS)) {
  for (const c of categories) {
    writeJson(path.join(ASSETS, folder, 'categories', c.id + '.json'), {
      name: c[k][0], description: c[k][1], icon: c.icon, sortnum: c.sortnum,
    });
  }
  for (const e of entries) {
    const pages = e.pages.map(p => {
      const out = { type: 'patchouli:' + p.type };
      for (const [key, val] of Object.entries(p)) {
        if (key === 'type') continue;
        out[key] = (val && typeof val === 'object' && 'en' in val) ? val[k] : val;
      }
      return out;
    });
    writeJson(path.join(ASSETS, folder, 'entries', e.category, e.id + '.json'), {
      name: e.name[k], icon: e.icon, category: `${NS}:${e.category}`, sortnum: e.sortnum, pages,
    });
  }
}

// Confere se todos os links $(l:ns:categoria/entrada) apontam para entradas que existem
const ids = new Set(entries.map(e => `${NS}:${e.category}/${e.id}`));
let broken = 0;
for (const e of entries) for (const p of e.pages) for (const v of Object.values(p)) {
  if (!v || typeof v !== 'object' || !('en' in v)) continue;
  for (const s of [v.en, v.pt]) for (const m of s.matchAll(/\$\(l:([^)]+)\)/g)) {
    if (!ids.has(m[1].split('#')[0])) { console.error('Link quebrado em', e.id, '->', m[1]); broken++; }
  }
}
console.log(`${categories.length} categorias, ${entries.length} entradas por idioma, ${broken} links quebrados`);
process.exit(broken ? 1 : 0);
