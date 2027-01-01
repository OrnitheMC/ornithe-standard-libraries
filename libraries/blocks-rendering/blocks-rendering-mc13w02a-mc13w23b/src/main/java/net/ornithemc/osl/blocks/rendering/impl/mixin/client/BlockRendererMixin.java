package net.ornithemc.osl.blocks.rendering.impl.mixin.client;

import org.lwjgl.opengl.GL11;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.client.render.block.BlockRenderer;
import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.vertex.Tesselator;
import net.minecraft.world.WorldView;

import net.ornithemc.osl.blocks.rendering.api.rendering.BlockModelRenderer;
import net.ornithemc.osl.blocks.rendering.api.rendering.BlockRendererExtension;
import net.ornithemc.osl.blocks.rendering.impl.rendering.BlockModelRendererRegistryImpl;

@Mixin(BlockRenderer.class)
public class BlockRendererMixin implements BlockRendererExtension {

	@Shadow
	private WorldView world;

	@Shadow
	private Sprite getSprite(Block block, int face, int metadata) { return null; }
	@Shadow
	private void tesselateBottomFace(Block block, double x, double y, double z, Sprite sprite) { }
	@Shadow
	private void tesselateTopFace(Block block, double x, double y, double z, Sprite sprite) { }
	@Shadow
	private void tesselateNorthFace(Block block, double x, double y, double z, Sprite sprite) { }
	@Shadow
	private void tesselateSouthFace(Block block, double x, double y, double z, Sprite sprite) { }
	@Shadow
	private void tesselateWestFace(Block block, double x, double y, double z, Sprite sprite) { }
	@Shadow
	private void tesselateEastFace(Block block, double x, double y, double z, Sprite sprite) { }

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
			boolean rendered = renderer.renderAsItem((BlockRenderer) (Object) this, block, metadata);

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

	@Override
	public boolean tesselateBlockItem(Block block, int metadata) {
		Tesselator tesselator = Tesselator.INSTANCE;

		block.resetShape();
		GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

		tesselator.begin();
		tesselator.normal(0.0F, -1.0F, 0.0F);
		this.tesselateBottomFace(block, 0.0D, 0.0D, 0.0D, this.getSprite(block, 0, metadata));
		tesselator.end();

		tesselator.begin();
		tesselator.normal(0.0F, 1.0F, 0.0F);
		this.tesselateTopFace(block, 0.0D, 0.0D, 0.0D, this.getSprite(block, 1, metadata));
		tesselator.end();

		tesselator.begin();
		tesselator.normal(0.0F, 0.0F, -1.0F);
		this.tesselateNorthFace(block, 0.0D, 0.0D, 0.0D, this.getSprite(block, 2, metadata));
		tesselator.end();

		tesselator.begin();
		tesselator.normal(0.0F, 0.0F, 1.0F);
		this.tesselateSouthFace(block, 0.0D, 0.0D, 0.0D, this.getSprite(block, 3, metadata));
		tesselator.end();

		tesselator.begin();
		tesselator.normal(-1.0F, 0.0F, 0.0F);
		this.tesselateWestFace(block, 0.0D, 0.0D, 0.0D, this.getSprite(block, 4, metadata));
		tesselator.end();

		tesselator.begin();
		tesselator.normal(1.0F, 0.0F, 0.0F);
		this.tesselateEastFace(block, 0.0D, 0.0D, 0.0D, this.getSprite(block, 5, metadata));
		tesselator.end();

		GL11.glTranslatef(0.5F, 0.5F, 0.5F);

		return true;
	}
}
