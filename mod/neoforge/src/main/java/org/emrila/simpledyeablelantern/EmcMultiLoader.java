package org.emrila.simpledyeablelantern;

import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;

@Mod(ModConstants.MOD_ID)
public class EmcMultiLoader {



    public EmcMultiLoader(IEventBus eventBus) {

        NeoForge.EVENT_BUS.register(this);
        eventBus.addListener(EmcMultiLoader::commonSetup);
        eventBus.addListener(EmcMultiLoader::addCreative);

        ModBlocks.BLOCKS.register(eventBus);
        ModBlocks.ITEMS.register(eventBus);
    }

    private static void commonSetup(FMLCommonSetupEvent event) {
    }

    private static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) {
            ModBlocks.DYEABLE_LANTERN_ITEMS.forEach(item -> event.accept(item.get()));
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
    }
}
