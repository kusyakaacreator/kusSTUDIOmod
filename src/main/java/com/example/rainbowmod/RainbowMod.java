package com.example.rainbowmod;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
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
                    })
                    .build());

    public RainbowMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        TABS.register(bus);
    }
}
