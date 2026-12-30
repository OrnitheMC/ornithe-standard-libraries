package net.ornithemc.osl.blocks.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.block.Block;
import net.minecraft.client.render.texture.Sprite;

import net.ornithemc.osl.blocks.rendering.api.block.BlockExtension;
import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;

@Mixin(Block.class)
public class BlockMixin implements BlockExtension {

	@Shadow
	private Sprite sprite;

	@Unique
	private String spriteName;

	@Shadow
	private String getTranslationKey() { return null; }

	@WrapOperation(
		method = "loadSprites",
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/block/Block;key:Ljava/lang/String;"
		)
	)
	private String osl$blocks$useSpriteName(Block block, Operation<String> op) {
		return this.getSpriteName();
	}

	@Override
	public Block setSpriteName(String name) {
		this.spriteName = name;
		return (Block) (Object) this;
	}

	@Override
	public Block setSpriteName(NamespacedIdentifier name) {
		this.spriteName = name.toString();
		return (Block) (Object) this;
	}

	@Override
	public String getSpriteName() {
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

		return this.spriteName;
	}
}
