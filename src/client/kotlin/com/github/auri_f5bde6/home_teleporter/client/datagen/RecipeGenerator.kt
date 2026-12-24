package com.github.auri_f5bde6.home_teleporter.client.datagen

import com.github.auri_f5bde6.home_teleporter.HomeTeleporter
import com.github.auri_f5bde6.home_teleporter.HomeTeleporterItems
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput
import net.fabricmc.fabric.api.datagen.v1.provider.FabricRecipeProvider
import net.minecraft.advancements.Advancement
import net.minecraft.core.HolderLookup
import net.minecraft.data.recipes.RecipeCategory
import net.minecraft.data.recipes.RecipeProvider
import net.minecraft.data.worldgen.BootstrapContext
import net.minecraft.tags.ItemTags
import net.minecraft.world.item.Items
import net.minecraft.world.item.crafting.Recipe
import java.util.concurrent.CompletableFuture

class RecipeGenerator(
    output: FabricPackOutput,
    registriesFuture: CompletableFuture<HolderLookup.Provider>
) : FabricRecipeProvider(output, registriesFuture) {
    override fun createRecipeProvider(
        registries: HolderLookup.Provider,
        recipes: BootstrapContext<Recipe<*>>,
        advancements: BootstrapContext<Advancement>
    ): RecipeProvider {
        return object : RecipeProvider(recipes, advancements) {
            override fun buildRecipes() {
                shaped(RecipeCategory.MISC, HomeTeleporterItems.TELEPORTER.component2())
                    .pattern(" L ")
                    .pattern("LWL")
                    .pattern("PPP")
                    .define('L', Items.LAPIS_LAZULI)
                    .define('W', ItemTags.WOOL)
                    .define('P', ItemTags.PLANKS)
                    .unlockedBy("has_planks", has(ItemTags.PLANKS))
                    .save(output)
                shaped(RecipeCategory.MISC, HomeTeleporterItems.ENHANCED_TELEPORTER.component2())
                    .pattern(" L ")
                    .pattern("LDL")
                    .pattern("PPP")
                    .define('L', Items.LAPIS_LAZULI)
                    .define('D', Items.DIAMOND)
                    .define('P', ItemTags.PLANKS)
                    .unlockedBy("has_planks", has(ItemTags.PLANKS))
                    .save(output)
                shapeless(RecipeCategory.MISC, HomeTeleporterItems.ENHANCED_TELEPORTER.component2())
                    .requires(HomeTeleporterItems.ENHANCED_TELEPORTER.component2())
                    .requires(Items.DIAMOND)
                    .unlockedBy(
                        getHasName(HomeTeleporterItems.ENHANCED_TELEPORTER.component2()),
                        has(HomeTeleporterItems.ENHANCED_TELEPORTER.component2())
                    )
                    .save(output, HomeTeleporter.id("repair_enhanced_teleporter").toString())
            }

        }
    }
}