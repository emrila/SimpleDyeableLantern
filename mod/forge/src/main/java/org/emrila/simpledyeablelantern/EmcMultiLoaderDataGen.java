/**
 *
 */
package org.emrila.simpledyeablelantern;

import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraftforge.common.data.RegistryDataBuilder;
import net.minecraftforge.data.event.GatherDataEvent;
import org.emrila.simpledyeablelantern.datagen.LanternTextureProvider;
import org.emrila.simpledyeablelantern.datagen.ModDataBootstrap;
import org.emrila.simpledyeablelantern.datagen.ModModelProvider;
import org.jspecify.annotations.NonNull;

public class EmcMultiLoaderDataGen {
    public static void gatherData(@NonNull GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput packOutput = generator.getPackOutput();

        if(event.includeClient()){
            generator.addProvider(true, new LanternTextureProvider(packOutput));
            generator.addProvider(true, new ModModelProvider(packOutput));
        }

        if (event.includeServer()) {
            RegistryDataBuilder registryData = RegistryDataBuilder.of().modid(ModConstants.MOD_ID).reloadable(new RegistrySetBuilder().add(new ModDataBootstrap()));
            generator.addProvider(true, registryData.reloadableGenerator(packOutput));

     /*       RegistrySetBuilder builder = new RegistrySetBuilder()
                    .add(Registries.LOOT_TABLE, new LanternLootBootstrap(ModBlocks.DYEABLE_LANTERNS.map(RegistryObject::get).asList()));
            CompletableFuture<HolderLookup.Provider> worldLookup = CompletableFuture.supplyAsync(VanillaRegistries::createWorldLookup, Util.backgroundExecutor());
            CompletableFuture<HolderLookup.Provider> lootRegistries = RegistryPatchGenerator.createReloadableLookup(worldLookup, event.getLookupProvider(), builder)
                    .thenApply(RegistrySetBuilder.PatchedRegistries::patches);

            generator.addProvider(true, RegistriesDatapackGenerator.forReloadableLayer(packOutput, lootRegistries));*/
        }
    }
}
