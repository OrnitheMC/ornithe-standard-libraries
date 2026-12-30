package net.ornithemc.osl.items.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.stat.ItemStat;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

@Conditional(minecraftVersion = @Version(">=b1.4"))
@Mixin(ItemStat.class)
public interface ItemStatAccess {

	@Accessor("item")
	int accessItem();

	@Mutable
	@Accessor("item")
	void setItem(int item);

}
