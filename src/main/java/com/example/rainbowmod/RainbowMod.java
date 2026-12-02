package com.example.rainbowmod;

import com.example.rainbowmod.network.ModNetwork;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(RainbowMod.MODID)
public class RainbowMod {
    public static final String MODID = "rainbowmod";

    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);
    public static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
    public static final DeferredRegister<ParticleType<?>> PARTICLES =
            DeferredRegister.create(ForgeRegistries.PARTICLE_TYPES, MODID);
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(ForgeRegistries.MOB_EFFECTS, MODID);
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(ForgeRegistries.ENTITY_TYPES, MODID);

    public static final RegistryObject<MobEffect> WEB_BIND =
            EFFECTS.register("web_bind", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xD6E8E8) {});
    public static final RegistryObject<MobEffect> BOXING_STUN =
            EFFECTS.register("boxing_stun", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xF5C842) {});
    public static final RegistryObject<MobEffect> ICE_FREEZE =
            EFFECTS.register("ice_freeze", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xA9E8FF) {
                @Override
                public boolean isDurationEffectTick(int duration, int amplifier) {
                    return true;
                }

                @Override
                public void applyEffectTick(net.minecraft.world.entity.LivingEntity entity, int amplifier) {
                    entity.setDeltaMovement(0, 0, 0);
                }
            });
    public static final RegistryObject<MobEffect> ICE_SHELL =
            EFFECTS.register("ice_shell", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xCFF3FF) {});
    public static final RegistryObject<MobEffect> SNOW_COVER =
            EFFECTS.register("snow_cover", () -> new MobEffect(MobEffectCategory.HARMFUL, 0xF5FAFF) {});
    public static final RegistryObject<EntityType<PoopProjectile>> POOP_PROJECTILE =
            ENTITY_TYPES.register("poop_projectile", () -> EntityType.Builder
                    .<PoopProjectile>of(PoopProjectile::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10)
                    .build(MODID + ":poop_projectile"));
    public static final RegistryObject<EntityType<LightningProjectile>> LIGHTNING_PROJECTILE =
            ENTITY_TYPES.register("lightning_projectile", () -> EntityType.Builder
                    .<LightningProjectile>of(LightningProjectile::new, MobCategory.MISC)
                    .sized(0.35f, 0.35f).clientTrackingRange(4).updateInterval(10)
                    .build(MODID + ":lightning_projectile"));
    public static final RegistryObject<EntityType<SnowShooterProjectile>> SNOW_PROJECTILE =
            ENTITY_TYPES.register("snow_projectile", () -> EntityType.Builder
                    .<SnowShooterProjectile>of(SnowShooterProjectile::new, MobCategory.MISC)
                    .sized(0.25f, 0.25f).clientTrackingRange(4).updateInterval(10)
                    .build(MODID + ":snow_projectile"));
    public static final RegistryObject<EntityType<SpellProjectile>> SPELL_PROJECTILE =
            ENTITY_TYPES.register("spell_projectile", () -> EntityType.Builder
                    .<SpellProjectile>of(SpellProjectile::new, MobCategory.MISC)
                    .sized(0.4f, 0.4f).clientTrackingRange(6).updateInterval(2)
                    .build(MODID + ":spell_projectile"));

    public static final RegistryObject<EntityType<JesterBlastProjectile>> CONFETTI_PROJECTILE =
            ENTITY_TYPES.register("confetti_projectile", () -> EntityType.Builder
                    .<JesterBlastProjectile>of(JesterBlastProjectile::confetti, MobCategory.MISC)
                    .sized(0.3f, 0.3f).clientTrackingRange(6).updateInterval(2)
                    .build(MODID + ":confetti_projectile"));
    public static final RegistryObject<EntityType<JesterBlastProjectile>> JESTER_HEAD_PROJECTILE =
            ENTITY_TYPES.register("jester_head_projectile", () -> EntityType.Builder
                    .<JesterBlastProjectile>of(JesterBlastProjectile::head, MobCategory.MISC)
                    .sized(0.6f, 0.6f).clientTrackingRange(8).updateInterval(2)
                    .build(MODID + ":jester_head_projectile"));
    public static final RegistryObject<EntityType<FallenKnight>> FALLEN_KNIGHT =
            ENTITY_TYPES.register("fallen_knight", () -> EntityType.Builder
                    .<FallenKnight>of(FallenKnight::new, MobCategory.MONSTER)
                    .sized(0.6f, 1.95f).clientTrackingRange(8)
                    .build(MODID + ":fallen_knight"));
    public static final RegistryObject<EntityType<JesterMinion>> JESTER_MINION =
            ENTITY_TYPES.register("jester_minion", () -> EntityType.Builder
                    .<JesterMinion>of(JesterMinion::new, MobCategory.CREATURE)
                    .sized(0.45f, 0.95f).clientTrackingRange(8)
                    .build(MODID + ":jester_minion"));

    public static final RegistryObject<MobEffect> INFECTED =
            EFFECTS.register("infected", () -> new MobEffect(MobEffectCategory.HARMFUL, 0x7BA21A) {}
                    .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH,
                            "5d9c0f0e-3b1f-4a52-9d1e-4f7a1c2b8e31", -0.5,
                            net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.MULTIPLY_TOTAL));

    // Частицы-«код» для хакерских предметов
    public static final RegistryObject<SimpleParticleType> CODE_PARTICLE =
            PARTICLES.register("code", () -> new SimpleParticleType(false));

    /** Версия мода (берётся из mods.toml, а туда она попадает из build.gradle). */
    public static String version() {
        return ModList.get().getModContainerById(MODID)
                .map(c -> c.getModInfo().getVersion().toString())
                .orElse("?");
    }

    // ---------------- Блоки ----------------

    // Радужный блок
    public static final RegistryObject<Block> RAINBOW_BLOCK = BLOCKS.register("rainbow_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 8)));

    public static final RegistryObject<Item> RAINBOW_BLOCK_ITEM = ITEMS.register("rainbow_block",
            () -> new BlockItem(RAINBOW_BLOCK.get(), new Item.Properties()));

    // Hacker Block
    public static final RegistryObject<Block> HACKER_BLOCK = BLOCKS.register("hacker_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BLACK)
                    .strength(3.0f, 8.0f)
                    .sound(SoundType.METAL)
                    .lightLevel(state -> 5)));

    public static final RegistryObject<Item> HACKER_BLOCK_ITEM = ITEMS.register("hacker_block",
            () -> new BlockItem(HACKER_BLOCK.get(), new Item.Properties()));

    // Блок Лавы (светится)
    public static final RegistryObject<Block> LAVA_BLOCK = BLOCKS.register("lava_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.FIRE)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.STONE)
                    .lightLevel(state -> 15)));

    public static final RegistryObject<Item> LAVA_BLOCK_ITEM = ITEMS.register("lava_block",
            () -> new BlockItem(LAVA_BLOCK.get(), new Item.Properties()));

    // Блок Воды (полупрозрачная текстура)
    public static final RegistryObject<Block> WATER_BLOCK = BLOCKS.register("water_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.WATER)
                    .strength(1.0f, 3.0f)
                    .sound(SoundType.GLASS)
                    .noOcclusion()));

    public static final RegistryObject<Item> WATER_BLOCK_ITEM = ITEMS.register("water_block",
            () -> new BlockItem(WATER_BLOCK.get(), new Item.Properties()));

    // Денежный блок (3D-модель: куча стопок денег)
    public static final RegistryObject<Block> MONEY_BLOCK = BLOCKS.register("money_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.EMERALD)
                    .strength(1.0f, 3.0f)
                    .sound(SoundType.WOOL)
                    .noOcclusion()));

    public static final RegistryObject<Item> MONEY_BLOCK_ITEM = ITEMS.register("money_block",
            () -> new BlockItem(MONEY_BLOCK.get(), new Item.Properties()));

    // ---------------- Инструменты ----------------

    // Материал радужных инструментов: уровень алмаза, но прочнее и быстрее
    public static final ForgeTier RAINBOW_TIER = new ForgeTier(
            3,          // уровень добычи (как у алмаза)
            2500,       // прочность
            9.0f,       // скорость добычи
            4.0f,       // бонус к урону
            22,         // зачаровываемость
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(RainbowMod.RAINBOW_BLOCK_ITEM.get()));

    // Радужный Меч
    public static final RegistryObject<Item> RAINBOW_SWORD = ITEMS.register("rainbow_sword",
            () -> new SwordItem(RAINBOW_TIER, 3, -2.4f, new Item.Properties()));

    // Радужная кирка
    public static final RegistryObject<Item> RAINBOW_PICKAXE = ITEMS.register("rainbow_pickaxe",
            () -> new PickaxeItem(RAINBOW_TIER, 1, -2.8f, new Item.Properties()));

    // ---------------- Сердца ----------------
    public static final RegistryObject<Item> HEARTS = ITEMS.register("hearts",
            () -> new HeartsItem(new Item.Properties().stacksTo(1)));


    // ---------------- Новое в 1.1.1: блоки ----------------

    // Игрушка со скином автора (ПКМ — говорит)
    public static final RegistryObject<Block> TOY = BLOCKS.register("toy",
            () -> new ToyBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_LIGHT_BLUE)
                    .strength(0.5f)
                    .sound(SoundType.WOOL)
                    .noOcclusion()));

    public static final RegistryObject<Item> TOY_ITEM = ITEMS.register("toy",
            () -> new BlockItem(TOY.get(), new Item.Properties()));

    // ---------------- Новое в 1.1.1: предметы ----------------

    // Паутина: ЛКМ — выбрать режим, ПКМ — действие
    public static final RegistryObject<Block> TEMPORARY_WEB = BLOCKS.register("temporary_web",
            () -> new TemporaryWebBlock(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.COBWEB)));
    public static final RegistryObject<Block> POOP_SPLAT = BLOCKS.register("poop_splat",
            () -> new PoopSplatBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_BROWN).noCollission().noOcclusion().instabreak().replaceable()));
    public static final RegistryObject<Block> CAGE_TRAP = BLOCKS.register("cage_trap",
            () -> new CageTrapBlock(BlockBehaviour.Properties.of().mapColor(MapColor.WOOD)
                    .strength(2.5f).sound(SoundType.WOOD).noOcclusion()));
    public static final RegistryObject<Block> CAGE_BAR = BLOCKS.register("cage_bar",
            () -> new CageBarBlock(BlockBehaviour.Properties.copy(net.minecraft.world.level.block.Blocks.IRON_BARS)
                    .noOcclusion()));

    public static final RegistryObject<Item> SPIDER_WEB = ITEMS.register("spider_web",
            () -> new SpiderWebItem(new Item.Properties().stacksTo(1)));

    // Мухомор (красный): увеличивает. Синий мухомор: уменьшает.
    public static final RegistryObject<Item> AMANITA = ITEMS.register("amanita",
            () -> new SizeMushroomItem(1, new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(2).saturationMod(0.3f).alwaysEat().build())));

    public static final RegistryObject<Item> BLUE_AMANITA = ITEMS.register("blue_amanita",
            () -> new SizeMushroomItem(-1, new Item.Properties().food(
                    new FoodProperties.Builder().nutrition(2).saturationMod(0.3f).alwaysEat().build())));
    public static final RegistryObject<Item> POOP = ITEMS.register("poop",
            () -> new PoopItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> LIGHTNING = ITEMS.register("lightning",
            () -> new LightningItem(new Item.Properties().stacksTo(16)));
    public static final RegistryObject<Item> SNOW_SHOOTER = ITEMS.register("snow_shooter",
            () -> new SnowShooterItem(new Item.Properties().durability(512)));
    public static final RegistryObject<Item> CAGE_TRAP_ITEM = ITEMS.register("cage_trap",
            () -> new BlockItem(CAGE_TRAP.get(), new Item.Properties().stacksTo(16)));

    // Шоколадка Milkey (4 укуса)
    public static final RegistryObject<Item> MILKEY = ITEMS.register("milkey",
            () -> new MilkeyItem(new Item.Properties().durability(4).food(
                    new FoodProperties.Builder().nutrition(4).saturationMod(0.5f).alwaysEat().build())));

    // 3D-купюра
    public static final RegistryObject<Item> BANKNOTE = ITEMS.register("banknote",
            () -> new Item(new Item.Properties()));

    // Хакерские инструменты
    public static final ForgeTier HACKER_TIER = new ForgeTier(
            3, 2000, 8.0f, 3.5f, 20,
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(RainbowMod.HACKER_BLOCK_ITEM.get()));

    public static final RegistryObject<Item> HACKER_SWORD = ITEMS.register("hacker_sword",
            () -> new HackerSwordItem(HACKER_TIER, 3, -2.4f, new Item.Properties()));

    public static final RegistryObject<Item> HACKER_PICKAXE = ITEMS.register("hacker_pickaxe",
            () -> new HackerPickaxeItem(HACKER_TIER, 1, -2.8f, new Item.Properties()));

    // Головные уборы
    public static final RegistryObject<Item> PROPELLER_CAP = ITEMS.register("propeller_cap",
            () -> new HeadwearItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> CROWN = ITEMS.register("crown",
            () -> new HeadwearItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> BOXING_GLOVE = ITEMS.register("boxing_glove",
            () -> new BoxingGloveItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> SPELL = ITEMS.register("spell",
            () -> new SpellItem(new Item.Properties().stacksTo(16)));

    public static final ForgeTier KING_TIER = new ForgeTier(
            3, 1800, 8.0f, 3.0f, 22,
            BlockTags.NEEDS_DIAMOND_TOOL,
            () -> Ingredient.of(net.minecraft.world.item.Items.GOLD_INGOT));

    public static final RegistryObject<Item> KING_SWORD = ITEMS.register("king_sword",
            () -> new KingSwordItem(KING_TIER, 4, -2.4f, new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final RegistryObject<Item> FALLEN_KING_SWORD = ITEMS.register("fallen_king_sword",
            () -> new FallenKingSwordItem(KING_TIER, 3, -2.4f, new Item.Properties().rarity(net.minecraft.world.item.Rarity.EPIC)));

    public static final RegistryObject<Item> FALLEN_KING_HELMET = ITEMS.register("fallen_king_helmet",
            () -> new HeadwearItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> JESTER_STAFF = ITEMS.register("jester_staff",
            () -> new JesterStaffItem(new Item.Properties().stacksTo(1).rarity(net.minecraft.world.item.Rarity.EPIC)));

    // Скрытые предметы-модели для снарядов
    public static final RegistryObject<Item> CONFETTI_ITEM = ITEMS.register("confetti_ball",
            () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> JESTER_HEAD_ITEM = ITEMS.register("jester_head",
            () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> PHONE = ITEMS.register("phone",
            () -> new PhoneItem(new Item.Properties().stacksTo(1)));

    public static final RegistryObject<Item> ANGEL_WINGS = ITEMS.register("angel_wings",
            () -> new AngelWingsItem(new Item.Properties().durability(432)));

    // Предмет-логотип: нужен только как иконка вкладки
    public static final RegistryObject<Item> LOGO_ITEM = ITEMS.register("kusstudio_logo",
            () -> new Item(new Item.Properties()));

    // Своя вкладка "KusStudioYT" в творческом режиме
    public static final RegistryObject<CreativeModeTab> KUS_TAB = TABS.register("kusstudioyt",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.rainbowmod.kusstudioyt").append(Component.literal(" v" + version())))
                    .icon(() -> new ItemStack(LOGO_ITEM.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(RAINBOW_BLOCK_ITEM.get());
                        output.accept(HACKER_BLOCK_ITEM.get());
                        output.accept(LAVA_BLOCK_ITEM.get());
                        output.accept(WATER_BLOCK_ITEM.get());
                        output.accept(MONEY_BLOCK_ITEM.get());
                        output.accept(RAINBOW_SWORD.get());
                        output.accept(RAINBOW_PICKAXE.get());
                        output.accept(HEARTS.get());
                        output.accept(TOY_ITEM.get());
                        output.accept(SPIDER_WEB.get());
                        output.accept(AMANITA.get());
                        output.accept(BLUE_AMANITA.get());
                        output.accept(POOP.get());
                        output.accept(LIGHTNING.get());
                        output.accept(SNOW_SHOOTER.get());
                        output.accept(CAGE_TRAP_ITEM.get());
                        output.accept(MILKEY.get());
                        output.accept(BANKNOTE.get());
                        output.accept(HACKER_SWORD.get());
                        output.accept(HACKER_PICKAXE.get());
                        output.accept(PROPELLER_CAP.get());
                        output.accept(CROWN.get());
                        output.accept(BOXING_GLOVE.get());
                        output.accept(ANGEL_WINGS.get());
                        output.accept(SPELL.get());
                        output.accept(KING_SWORD.get());
                        output.accept(FALLEN_KING_SWORD.get());
                        output.accept(FALLEN_KING_HELMET.get());
                        output.accept(JESTER_STAFF.get());
                        output.accept(PHONE.get());
                    })
                    .build());

    public RainbowMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        PARTICLES.register(bus);
        EFFECTS.register(bus);
        ENTITY_TYPES.register(bus);
        bus.addListener(this::commonSetup);
        bus.addListener(this::onAttributes);
    }

    private void onAttributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent event) {
        event.put(FALLEN_KNIGHT.get(), FallenKnight.createAttributes().build());
        event.put(JESTER_MINION.get(), JesterMinion.createAttributes().build());
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
