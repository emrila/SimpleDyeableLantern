package org.emrila.simpledyeablelantern;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import static org.emrila.simpledyeablelantern.ModConstants.MOD_ID;

public class ModBlocks {
    public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, MOD_ID);
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final ColorCollection<RegistryObject<DyeableLanternBlock>> DYEABLE_LANTERNS = ColorCollection.VALUES.map(color -> {
        String path = ModUtil.lanternPath(color);
        return BLOCKS.register(path, () -> new DyeableLanternBlock(
                color,
                DyeableLanternBlock.properties(color).setId(BLOCKS.key(path)),
                ModBlocks::getDyeableLantern
        ));
    });

    public static final ColorCollection<RegistryObject<BlockItem>> DYEABLE_LANTERN_ITEMS = ColorCollection.VALUES.map(color -> {
        String path = ModUtil.lanternPath(color);
        return ITEMS.register(path, () -> new BlockItem(getDyeableLantern(color),
                new Item.Properties().useBlockDescriptionPrefix().setId(ITEMS.key(path))));
    });

    public static DyeableLanternBlock getDyeableLantern(DyeColor color) {
        return DYEABLE_LANTERNS.pick(color).get();
    }
}
