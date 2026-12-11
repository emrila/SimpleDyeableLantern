package org.emrila.simpledyeablelantern;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricDynamicRegistryProvider;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.core.registries.Registries;
import org.emrila.simpledyeablelantern.datagen.LanternTextureProvider;
import org.emrila.simpledyeablelantern.datagen.ModDataBootstrap;
import org.emrila.simpledyeablelantern.datagen.ModModelProvider;

public class EmcMultiLoaderDataGen implements DataGeneratorEntrypoint {

    @Override
    public void onInitializeDataGenerator(FabricDataGenerator fabricDataGenerator) {
        FabricDataGenerator.Pack pack = fabricDataGenerator.createPack();

        pack.addProvider((FabricPackOutput output) -> new LanternTextureProvider(output));
        pack.addProvider(ModModelProvider::new);
        pack.addProvider((output, registries) -> new FabricDynamicRegistryProvider(output, registries) {
            @Override
            protected void configure(HolderLookup.Provider lookup, Entries entries) {
                entries.addAll(lookup.lookupOrThrow(Registries.LOOT_TABLE));
                entries.addAll(lookup.lookupOrThrow(Registries.RECIPE));
                entries.addAll(lookup.lookupOrThrow(Registries.ADVANCEMENT));
            }

            @Override
            public String getName() {
                return "Dyeable lantern loot tables";
            }
        });
    }

    @Override
    public void buildReloadableRegistry(RegistrySetBuilder builder) {
        builder.add(new ModDataBootstrap());
    }
}
