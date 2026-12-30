package net.ornithemc.osl.items.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.item.ItemStack;
import net.minecraft.world.gen.structure.LootEntry;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.impl.LootEntryAccess;

@Conditional(minecraftVersion = @Version(">=b1.8-pre1"))
@Mixin(LootEntry.class)
public abstract class LootEntryMixin implements LootEntryAccess {

	@Conditional(minecraftVersion = @Version("<12w50a"))
	@Shadow
	private int f_82867366; // item
	@Conditional(minecraftVersion = @Version(">=12w50a"))
	@Shadow
	private ItemStack item;

	@Conditional(minecraftVersion = @Version("<12w50a"))
	@Override
	public int osl$items$getItem() {
		return this.f_82867366;
	}

	@Conditional(minecraftVersion = @Version("<12w50a"))
	@Override
	public void osl$items$setItem(int item) {
		this.f_82867366 = item;
	}

	@Conditional(minecraftVersion = @Version(">=12w50a"))
	@Override
	public ItemStack osl$items$getItemStack() {
		return this.item;
	}
}
