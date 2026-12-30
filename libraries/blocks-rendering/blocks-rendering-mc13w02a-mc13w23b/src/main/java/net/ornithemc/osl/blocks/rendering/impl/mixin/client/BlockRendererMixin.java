package net.ornithemc.osl.blocks.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.world.WorldView;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRenderer;
import net.ornithemc.osl.blocks.rendering.impl.rendering.BlockModelRendererRegistryImpl;

@Mixin(BlockRenderer.class)
public class BlockRendererMixin {

	@Shadow
	private WorldView world;

	@Inject(
		method = "tesselateInWorld",
		cancellable = true,
		at = @At(
			value = "RETURN"
		)
	)
	private void osl$blocks$useCustomRenderer(Block block, int x, int y, int z, CallbackInfoReturnable<Boolean> cir) {
		if (!cir.getReturnValueZ()) {
			BlockModelRenderer<Block> renderer = BlockModelRendererRegistryImpl.getBlockModelRenderer(block);

			if (renderer != null) {
				cir.setReturnValue(renderer.tesselateInWorld((BlockRenderer) (Object) this, block, this.world, x, y, z));
			}
		}
	}

	@ModifyVariable(
		method = "renderAsItem",
		ordinal = 2,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/render/block/BlockRenderer;prepare(Lnet/minecraft/block/Block;)V",
			shift = Shift.AFTER
		)
	)
	private int osl$blocks$useCustomRenderer2(int type, Block block, int metadata, float brightness) {
		BlockModelRenderer<Block> renderer = BlockModelRendererRegistryImpl.getBlockModelRenderer(block);

		if (renderer != null) {
			boolean rendered = renderer.renderAsItem((BlockRenderer) (Object) this, block, metadata, brightness);

			if (rendered) {
				type = -172; // skip further rendering
			} else {
				type = 0; // render as simple block
			}
		}

		return type;
	}

	@Inject(
		method = "isItem3d",
		cancellable = true,
		at = @At(
			value = "HEAD"
		)
	)
	private static void osl$blocks$useCustomRenderer(int type, CallbackInfoReturnable<Boolean> cir) {
		BlockModelRenderer<?> renderer = BlockModelRendererRegistryImpl.getBlockModelRenderer(type);

		if (renderer != null) {
			cir.setReturnValue(renderer.isItem3d());
		}
	}
}
