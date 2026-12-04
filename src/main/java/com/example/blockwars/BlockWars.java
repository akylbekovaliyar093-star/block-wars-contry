package com.example.blockwars;

import com.example.blockwars.registry.ModBlocks;
import com.example.blockwars.registry.ModItems;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(BlockWars.MOD_ID)
public class BlockWars {
    public static final String MOD_ID = "blockwars";

    public BlockWars() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        // Register blocks before their corresponding BlockItems.
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);

        // Make both faction blocks visible in the vanilla Building Blocks tab.
        modEventBus.addListener(this::addCreative);
    }

    private void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.BUILDING_BLOCKS) {
            event.accept(ModItems.RED_BLOCK_ITEM.get());
            event.accept(ModItems.BLUE_BLOCK_ITEM.get());
        }
    }
}
