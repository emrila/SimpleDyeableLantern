package org.emrila.dyeablenightlight;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.data.event.GatherDataRegistryEntriesEvent;
import org.emrila.dyeablenightlight.datagen.LanternTextureProvider;
import org.emrila.dyeablenightlight.datagen.ModDataBootstrap;
import org.emrila.dyeablenightlight.datagen.ModModelProvider;

@EventBusSubscriber(modid = ModConstants.MOD_ID)
public class EmcMultiLoaderDataGen {
    @SubscribeEvent
    public static void gatherRegistryEntries(GatherDataRegistryEntriesEvent event) {
       // event.add(Registries.LOOT_TABLE, new LanternLootBootstrap(ModBlocks.DYEABLE_LANTERNS.map(DeferredHolder::get).asList()));
        event.add(new ModDataBootstrap());
    }

    @SubscribeEvent
    public static void gatherClientData(GatherDataEvent.Client event) {
        event.createProvider(LanternTextureProvider::new);
        event.createProvider(ModModelProvider::new);
    }
}
