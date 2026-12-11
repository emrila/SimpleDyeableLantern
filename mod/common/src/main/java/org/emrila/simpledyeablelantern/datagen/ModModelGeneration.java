/**
 *
 */
package org.emrila.simpledyeablelantern.datagen;

import net.minecraft.client.data.models.BlockModelGenerators;
import net.minecraft.client.data.models.MultiVariant;
import net.minecraft.client.data.models.blockstates.BlockModelDefinitionGenerator;
import net.minecraft.client.data.models.blockstates.MultiVariantGenerator;
import net.minecraft.client.data.models.blockstates.PropertyDispatch;
import net.minecraft.client.data.models.model.ModelInstance;
import net.minecraft.client.data.models.model.ModelTemplate;
import net.minecraft.client.data.models.model.TextureMapping;
import net.minecraft.client.data.models.model.TextureSlot;
import net.minecraft.client.renderer.block.dispatch.Variant;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.Direction;
import net.minecraft.resources.Identifier;
import net.minecraft.util.random.WeightedList;
import org.emrila.simpledyeablelantern.DyeableLanternBlock;

import java.util.Optional;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static org.emrila.simpledyeablelantern.ModUtil.id;


public class ModModelGeneration {

    private static final ModelTemplate STANDING_LANTERN = new ModelTemplate(
            Optional.of(id("block/template_dyeable_night_light")),
            Optional.empty(),
            TextureSlot.PARTICLE,
            TextureSlot.TOP
    );

    private static final ModelTemplate HANGING_LANTERN = new ModelTemplate(
            Optional.of(id("block/template_dyeable_night_light_hanging")),
            Optional.of("_hanging"),
            TextureSlot.PARTICLE,
            TextureSlot.TOP
    );

    private static final ModelTemplate WALL_LANTERN = new ModelTemplate(
            Optional.of(id("block/template_dyeable_night_light_wall")),
            Optional.of("_wall"),
            TextureSlot.PARTICLE,
            TextureSlot.TOP
    );

    private static final Material PARTICLE_TEXTURE = new Material(id("block/dyeable_night_light_bottom"));

    public static void generateBlocks(DyeableLanternBlock lantern, Consumer<BlockModelDefinitionGenerator> blockStateOutput, BiConsumer<Identifier, ModelInstance> modelOutput) {
        TextureMapping textures = TextureMapping.particle(PARTICLE_TEXTURE).put(TextureSlot.TOP, new Material(LanternTextureProvider.topTexture(lantern.color())));

        MultiVariant standing = createVariant(STANDING_LANTERN.create(lantern, textures, modelOutput));
        MultiVariant hanging = createVariant(HANGING_LANTERN.create(lantern, textures, modelOutput));
        MultiVariant wall = createVariant(WALL_LANTERN.create(lantern, textures, modelOutput));

        blockStateOutput.accept(MultiVariantGenerator.dispatch(lantern)
                .with(PropertyDispatch.initial(DyeableLanternBlock.FACING)
                        .select(Direction.UP, standing)
                        .select(Direction.DOWN, hanging)
                        .select(Direction.NORTH, wall)
                        .select(Direction.EAST, wall.with(BlockModelGenerators.Y_ROT_90))
                        .select(Direction.SOUTH, wall.with(BlockModelGenerators.Y_ROT_180))
                        .select(Direction.WEST, wall.with(BlockModelGenerators.Y_ROT_270))
                ));
    }

    private static MultiVariant createVariant(Identifier model) {
        return new MultiVariant(WeightedList.of(new Variant(model)));
    }

/*    public static void generateItems(DyeableLanternBlock lantern, ItemModelOutput itemModelOutput) {
        Identifier key = BuiltInRegistries.ITEM.getKey(lantern.asItem());

        itemModelOutput.accept(lantern.asItem(), ItemModelUtils.plainModel(LanternTextureProvider.itemTexture(lantern.color())));
    }*/

}
