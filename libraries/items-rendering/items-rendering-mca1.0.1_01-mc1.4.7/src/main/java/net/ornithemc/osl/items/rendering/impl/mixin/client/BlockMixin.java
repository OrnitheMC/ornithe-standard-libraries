package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.block.Block;

import net.ornithemc.osl.items.rendering.api.block.BlockExtension;

@Mixin(Block.class)
public class BlockMixin implements BlockExtension {

	@Override
	public String getItemSpriteName() {
		return null;
	}
}
