/**
 *
 */
package org.emrila.simpledyeablelantern.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.ItemModelGenerators;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.model.ModelTemplates;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.RegistryObject;
import org.emrila.simpledyeablelantern.ModBlocks;

import java.util.stream.Stream;

public class ModModelProvider extends ModelProvider {
    public ModModelProvider(PackOutput output) {
        super(output);
    }

    @Override
    protected Stream<Block> getKnownBlocks() {
        return ModBlocks.DYEABLE_LANTERNS.asList().stream().map(RegistryObject::get);
    }

    @Override
    protected Stream<Item> getKnownItems() {
        return ModBlocks.DYEABLE_LANTERN_ITEMS.asList().stream().map(RegistryObject::get);
    }

    @Override
    protected BlockModelGenerators getBlockModelGenerators(BlockStateGeneratorCollector blocks, ItemInfoCollector items, SimpleModelCollector models) {
        return new BlockModelGenerators(blocks, items, models) {
            @Override
            public void run() {
                ModBlocks.DYEABLE_LANTERNS.forEach(holder ->
                        ModModelGeneration.generateBlocks(holder.get(), blocks, models));            }
        };
    }

    @Override
    protected ItemModelGenerators getItemModelGenerators(ItemInfoCollector items, SimpleModelCollector models) {
        return new ItemModelGenerators(items, models) {
            @Override
            public void run() {
                ModBlocks.DYEABLE_LANTERNS.forEach(holder -> generateFlatItem(holder.get().asItem(), ModelTemplates.FLAT_ITEM)); //ModModelGeneration.generateItems(holder.get(), items));
            }
        };
    }
}
