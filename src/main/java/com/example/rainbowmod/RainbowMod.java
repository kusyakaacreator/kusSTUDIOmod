package com.example.rainbowmod;

import com.example.rainbowmod.network.ModNetwork;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.PickaxeItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.common.ForgeTier;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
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

    // Предмет-логотип: нужен только как иконка вкладки
    public static final RegistryObject<Item> LOGO_ITEM = ITEMS.register("kusstudio_logo",
            () -> new Item(new Item.Properties()));

    // Своя вкладка "KusStudioYT" в творческом режиме
    public static final RegistryObject<CreativeModeTab> KUS_TAB = TABS.register("kusstudioyt",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.rainbowmod.kusstudioyt"))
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
                    })
                    .build());

    public RainbowMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
        bus.addListener(this::commonSetup);
    }

    private void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(ModNetwork::register);
    }
}
