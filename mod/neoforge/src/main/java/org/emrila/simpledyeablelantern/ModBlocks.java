package org.emrila.simpledyeablelantern;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ColorCollection;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static org.emrila.simpledyeablelantern.ModConstants.MOD_ID;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);

    public static final ColorCollection<DeferredBlock<DyeableLanternBlock>> DYEABLE_LANTERNS = ColorCollection.VALUES.map(color -> BLOCKS.registerBlock(
                    ModUtil.lanternPath(color),
                    properties -> new DyeableLanternBlock(color, properties, ModBlocks::getDyeableLantern),
                    () -> DyeableLanternBlock.properties(color)
            ));

    public static final ColorCollection<DeferredItem<BlockItem>> DYEABLE_LANTERN_ITEMS = DYEABLE_LANTERNS.map(ITEMS::registerSimpleBlockItem);

    
    public static DyeableLanternBlock getDyeableLantern(DyeColor color) {
        return DYEABLE_LANTERNS.pick(color).get();
    }
}
