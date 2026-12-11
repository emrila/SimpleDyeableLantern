/**
 *
 */
package org.emrila.simpledyeablelantern.datagen;

import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.model.ModelTemplates;
import org.emrila.simpledyeablelantern.ModBlocks;

public class ModModelProvider extends FabricModelProvider {

    public ModModelProvider(FabricPackOutput output) {
        super(output);
    }

    @Override
    public void generateBlockStateModels(BlockModelGenerators gen) {
        ModBlocks.DYEABLE_LANTERNS.forEach(lantern -> ModModelGeneration.generateBlocks(lantern, gen.blockStateOutput, gen.modelOutput));
    }

    @Override
    public void generateItemModels(ItemModelGenerators gen) {

        ModBlocks.DYEABLE_LANTERNS.forEach(lantern -> {
            gen.generateFlatItem(lantern.asItem(), ModelTemplates.FLAT_ITEM);
           // ModModelGeneration.generateItems(lantern, gen.itemModelOutput);
        });
    }
}
