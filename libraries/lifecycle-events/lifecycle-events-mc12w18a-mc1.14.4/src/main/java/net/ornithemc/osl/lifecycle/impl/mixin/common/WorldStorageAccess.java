package net.ornithemc.osl.lifecycle.impl.mixin.common;

import java.io.File;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.world.storage.AlphaWorldStorage;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

@Conditional(minecraftVersion = @Version(">=19w04a"))
@Mixin(AlphaWorldStorage.class)
public interface WorldStorageAccess {

	@Accessor("dir")
	File osl$lifecycle$getDirectory();

}
