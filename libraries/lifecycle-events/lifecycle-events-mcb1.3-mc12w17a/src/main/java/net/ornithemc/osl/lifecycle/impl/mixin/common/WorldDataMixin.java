package net.ornithemc.osl.lifecycle.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.world.WorldData;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.GameSide;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.lifecycle.api.world.WorldDataExtension;

@Conditional(minecraftVersion = @Version(value = "<12w15a", gameSide = GameSide.SERVER))
@Mixin(WorldData.class)
public class WorldDataMixin implements WorldDataExtension {

	@Shadow
	private String name;

	@Override
	public String getName() {
		return this.name;
	}
}
