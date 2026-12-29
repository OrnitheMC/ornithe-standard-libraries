package net.ornithemc.osl.datagen.api.provider;

import com.google.common.collect.Sets;
import com.google.gson.JsonObject;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.HashCache;
import net.minecraft.data.recipe.RecipeData;
import net.minecraft.data.recipe.RecipesProvider;
import net.minecraft.resource.Identifier;
import net.ornithemc.osl.datagen.api.PackGenerator;
import net.ornithemc.osl.datagen.impl.access.RecipeBuilderAccess;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Set;
import java.util.function.Consumer;

/**
 * A DataProvider for generating recipes.
 */
public abstract class ModRecipesProvider extends RecipesProvider {
    public final ModContainer mod;

    public ModRecipesProvider(PackGenerator generator, ModContainer mod) {
        super((DataGenerator) generator);
        this.mod = mod;
    }

    @Override
    public final void run(HashCache cache) {
        Path path = this.generator.getOutput();
        Set<Identifier> set = Sets.newHashSet();
        this.generateRecipes((c_23159014) -> {
            if (!set.add(c_23159014.getLocation())) {
                throw new IllegalStateException("Duplicate recipe " + c_23159014.getLocation());
            } else {
                this.save(cache, ((RecipeBuilderAccess) c_23159014).getRecipe(), path.resolve("data/" + c_23159014.getLocation().getNamespace() + "/recipes/" + c_23159014.getLocation().getPath() + ".json"));
                JsonObject jsonObject = c_23159014.serializeAdvancement();
                if (jsonObject != null) {
                    this.saveAdvancement(cache, jsonObject, path.resolve("data/" + c_23159014.getLocation().getNamespace() + "/advancements/" + c_23159014.getAdvancementLocation().getPath() + ".json"));
                }

            }
        });
    }

    public String id(String id) {
        return this.mod.getMetadata().getId() + ":" + id;
    }

    /**
     * Generates recipes.
     * @see RecipesProvider#build(Consumer) for usage examples.
     *
     * @param consumer the consumer to accept the recipes
     */
    protected abstract void generateRecipes(Consumer<RecipeData> consumer);
}
