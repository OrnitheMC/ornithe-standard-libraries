package net.ornithemc.osl.datagen.impl.mixin;

import com.google.gson.JsonObject;
import net.minecraft.data.recipe.RecipeData;
import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;
import net.ornithemc.osl.datagen.impl.access.RecipeBuilderAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Conditional(minecraftVersion = @Version(">=19w03a"))
@Mixin(RecipeData.class)
public interface RecipeDataNewMixin extends RecipeBuilderAccess {
    @Shadow
    JsonObject m_77277228();

    @Override
    default JsonObject getRecipe() {
        return this.m_77277228();
    }
}
