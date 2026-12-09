package net.ornithemc.osl.lifecycle.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

import net.minecraft.world.WorldData;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

@Conditional(minecraftVersion = @Version("<b1.8-pre1"))
@Mixin(WorldData.class)
public interface WorldDataAccess {

	@Invoker("<init>")
	static WorldData of(long seed, String name) {
		throw new AbstractMethodError();
	}
}
