package net.ornithemc.osl.blocks.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;

import net.ornithemc.osl.blocks.rendering.api.block.BlockExtension;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;

@Mixin(Block.class)
public class BlockMixin implements BlockExtension {

	@Shadow
	private String spriteName;
	@Shadow
	private Sprite sprite;


	@Shadow
	private String getTranslationKey() { return null; }
	@Shadow
	private Block setSpriteName(String name) { return null; }

	@Inject(
		method = "getSpriteName",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$blocks$useSpriteName(CallbackInfoReturnable<String> cir) {
		if (this.spriteName == null) {
			String key = this.getTranslationKey();
			String name = key.substring("tile.".length());

			if (name.indexOf('.') < 0) {
				this.setSpriteName(name);
			} else {
				int i = name.indexOf('.');
				String namespace = name.substring(0, i);
				String identifier = name.substring(i + 1);

				this.setSpriteName(ResourceLocation.of(namespace, identifier));
			}
		}
	}

	@Override
	public Block setSpriteName(NamespacedIdentifier name) {
		this.spriteName = name.toString();
		return (Block) (Object) this;
	}
}
