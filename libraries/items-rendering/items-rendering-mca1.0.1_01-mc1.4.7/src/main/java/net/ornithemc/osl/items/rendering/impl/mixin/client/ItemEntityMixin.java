package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.rendering.impl.entity.ItemEntityExtension;

@Conditional(minecraftVersion = @Version("<12w50a"))
@Mixin(ItemEntity.class)
public class ItemEntityMixin implements ItemEntityExtension {

	@Shadow
	private ItemStack f_15367317;

	@Override
	public ItemStack getItem() {
		return this.f_15367317;
	}
}
