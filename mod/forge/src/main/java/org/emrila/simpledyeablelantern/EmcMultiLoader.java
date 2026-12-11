package org.emrila.simpledyeablelantern;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.bus.BusGroup;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(ModConstants.MOD_ID)
public class EmcMultiLoader {

    public EmcMultiLoader(FMLJavaModLoadingContext context) {
        BusGroup modBusGroup = context.getModBusGroup();

        ModBlocks.BLOCKS.register(modBusGroup);
        ModBlocks.ITEMS.register(modBusGroup);

        FMLCommonSetupEvent.getBus(modBusGroup).addListener(EmcMultiLoader::commonSetup);
        BuildCreativeModeTabContentsEvent.BUS.addListener(EmcMultiLoader::addCreative);
        GatherDataEvent.getBus(modBusGroup).addListener(EmcMultiLoaderDataGen::gatherData);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            ModBlocks.DYEABLE_LANTERN_ITEMS.forEach(item -> event.accept(item.get()));
        }
    }
}
