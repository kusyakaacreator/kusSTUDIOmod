package com.example.rainbowmod;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(RainbowMod.MODID)
public class RainbowMod {
    public static final String MODID = "rainbowmod";

    // Списки, в которые мы "записываем" свои блоки и предметы
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MODID);

    // Сам блок. Свойства можно менять:
    // strength(твёрдость, взрывоустойчивость), lightLevel - свет (0-15)
    public static final RegistryObject<Block> RAINBOW_BLOCK = BLOCKS.register("rainbow_block",
            () -> new Block(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .strength(2.0f, 6.0f)
                    .sound(SoundType.AMETHYST)
                    .lightLevel(state -> 8)));

    // Предмет-версия блока (то, что лежит в инвентаре)
    public static final RegistryObject<Item> RAINBOW_BLOCK_ITEM = ITEMS.register("rainbow_block",
            () -> new BlockItem(RAINBOW_BLOCK.get(), new Item.Properties()));

    public RainbowMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        bus.addListener(this::addToCreativeTab);
    }

    // Добавляем блок во вкладку "Строительные блоки"
    private void addToCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(RAINBOW_BLOCK_ITEM);
        }
    }
}
