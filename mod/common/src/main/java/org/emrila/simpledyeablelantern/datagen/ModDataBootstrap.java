/**
 *
 */
package org.emrila.simpledyeablelantern.datagen;

import net.minecraft.advancements.Advancement;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.MultiRegistryBootstrap;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColorCollection;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.ExplosionCondition;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import org.emrila.simpledyeablelantern.ModConstants;
import org.emrila.simpledyeablelantern.ModUtil;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Set;

public class ModDataBootstrap implements MultiRegistryBootstrap {

    @Override
    public Set<ResourceKey<? extends Registry<?>>> requestedRegistries() {
        return Set.of(
                Registries.RECIPE,
                Registries.ADVANCEMENT,
                Registries.LOOT_TABLE);
    }

    @Override
    public void run(BootstrapGetter registries) {
        buildRecipes(registries.get(Registries.RECIPE), registries.get(Registries.ADVANCEMENT));
        buildLootTables(registries.get(Registries.LOOT_TABLE));
    }

    private void buildRecipes(BootstrapContext<Recipe<?>> recipeOutput, BootstrapContext<Advancement> advancementOutput) {
        new RecipeProvider(recipeOutput, advancementOutput) {
            @Override
            public void buildRecipes() {
                List<Item> resultItems = new ArrayList<>();

                ColorCollection.VALUES.forEach((dyeColor) -> {
                    Item dyeItem = Items.DYE.pick(dyeColor);
                    Identifier id = ModUtil.id(dyeColor);
                    Item result = Objects.requireNonNull(BuiltInRegistries.ITEM.getValue(id));

                    shaped(RecipeCategory.DECORATIONS, result)
                            .define('#', Items.TORCH)
                            .define('X', Items.IRON_NUGGET)
                            .define('P', Items.PAPER)
                            .define('D', dyeItem)
                            .pattern("PDP")
                            .pattern("P#P")
                            .pattern("XXX")
                            .unlockedBy("has_paper", this.has(Items.PAPER))
                            .unlockedBy("has_iron_nugget", this.has(Items.IRON_NUGGET))
                            .unlockedBy("has_iron_ingot", this.has(Items.IRON_INGOT))
                            .save(this.output, ResourceKey.create(Registries.RECIPE, ModUtil.id(RecipeProvider.getConversionRecipeName(result, dyeItem))));

                    resultItems.add(result);

                    if (dyeColor == DyeColor.WHITE) {
                        shaped(RecipeCategory.DECORATIONS, result)
                                .define('#', Items.TORCH)
                                .define('X', Items.IRON_NUGGET)
                                .define('P', Items.PAPER)
                                .pattern("PPP")
                                .pattern("P#P")
                                .pattern("XXX")
                                .unlockedBy("has_paper", this.has(Items.PAPER))
                                .unlockedBy("has_iron_nugget", this.has(Items.IRON_NUGGET))
                                .unlockedBy("has_iron_ingot", this.has(Items.IRON_INGOT))
                                .save(this.output, ResourceKey.create(Registries.RECIPE, ModUtil.id(RecipeProvider.getConversionRecipeName(result, Items.PAPER))));
                    }
                });

                ColorCollection.VALUES.forEach(color -> {
                    Identifier id = ModUtil.id(color);
                    Item result = BuiltInRegistries.ITEM.getValue(id);
                    Item dye = Items.DYE.pick(color);

                    shapeless(RecipeCategory.DECORATIONS, result)
                            .requires(dye)
                            .requires(Ingredient.of(resultItems.stream().filter(item -> item != result)))
                            .group(ModConstants.DYEABLE_LANTERN)
                            .unlockedBy("has_needed_dye", has(dye))
                            .save(output, ResourceKey.create(Registries.RECIPE, ModUtil.id("dye_" + id.getPath())));
                });
            }
        }.buildRecipes();
    }

    private void buildLootTables(BootstrapContext<LootTable> lootTables) {
        ColorCollection.VALUES.forEach(dyeColor -> {
            Block block = BuiltInRegistries.BLOCK.getValue(ModUtil.id(dyeColor));
            ResourceKey<LootTable> key = block.getLootTable().orElseThrow();

            lootTables.register(key, LootTable.lootTable()
                    .setParamSet(LootContextParamSets.BLOCK)
                    .setRandomSequence(key.identifier())
                    .withPool(LootPool.lootPool()
                            .setRolls(ContextIntProviders.exactly(1))
                            .when(ExplosionCondition.survivesExplosion())
                            .add(LootItem.lootTableItem(block)))
                    .build());
        });
    }
}
