/**
 *
 */
package org.emrila.dyeablenightlight.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import org.emrila.dyeablenightlight.DyeableLanternBlock;
import org.emrila.dyeablenightlight.ModBlocks;
import org.emrila.dyeablenightlight.ModConstants;

public class ModModelProvider extends ModelProvider {

    public ModModelProvider(PackOutput output) {
        super(output, ModConstants.MOD_ID);
    }

    @Override
    protected void registerModels(BlockModelGenerators blocks, ItemModelGenerators items) {
        ModBlocks.DYEABLE_LANTERNS.forEach(holder -> {
            DyeableLanternBlock lantern = holder.get();
            ModModelGeneration.generateBlocks(lantern, blocks.blockStateOutput, blocks.modelOutput);
            items.generateFlatItem(lantern.asItem(), ModelTemplates.FLAT_ITEM);
           // ModModelGeneration.generateItems(lantern, items.itemModelOutput);
        });
    }
}
