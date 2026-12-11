package org.emrila.simpledyeablelantern;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.references.BlockItemId;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.ColorCollection;

public class ModBlocks {
    public static final ColorCollection<DyeableLanternBlock> DYEABLE_LANTERNS = ColorCollection.VALUES.map(ModBlocks::registerLantern);

    private static DyeableLanternBlock registerLantern(DyeColor color) {
        Identifier name = ModUtil.id(color);
        BlockItemId id = BlockItemId.create(name, name);

        DyeableLanternBlock block = Registry.register(BuiltInRegistries.BLOCK,
                id.block(),
                new DyeableLanternBlock(color, DyeableLanternBlock.properties(color).setId(id.block()), ModBlocks::getDyeableLantern)
        );

        Registry.register(BuiltInRegistries.ITEM,
                id.item(),
                new BlockItem(block, new Item.Properties().useBlockDescriptionPrefix().setId(id.item())));
        return block;
    }

    public static DyeableLanternBlock getDyeableLantern(DyeColor color) {
        return DYEABLE_LANTERNS.pick(color);
    }

    public static void initialize() {
        addCreative();
    }

    private static void addCreative() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS).register(output -> DYEABLE_LANTERNS.forEach(block -> output.accept(block.asItem())));
    }
}
