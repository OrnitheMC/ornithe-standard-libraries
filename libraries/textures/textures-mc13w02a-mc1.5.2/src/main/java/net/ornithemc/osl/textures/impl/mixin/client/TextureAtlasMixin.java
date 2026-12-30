package net.ornithemc.osl.textures.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.client.render.texture.Sprite;
import net.minecraft.client.render.texture.SpriteRegistry;
import net.minecraft.client.render.texture.TextureAtlas;
import net.minecraft.client.resource.pack.TexturePack;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.resource.loader.api.resource.ResourcePath;
import net.ornithemc.osl.resource.loader.api.resource.ResourceType;

@Mixin(TextureAtlas.class)
public abstract class TextureAtlasMixin implements SpriteRegistry {

	@Shadow
	private String path;
	@Shadow
	private String extension;

	@ModifyVariable(
		method = "reload",
		ordinal = 1,
		at = @At(
			value = "STORE",
			ordinal = 0
		)
	)
	private String osl$textures$fixPathForNamespacedTextures1(String path, @Local(ordinal = 0) String name) {
		return this.fixPathForNamespacedTexture(path, name, this.extension);
	}

	@ModifyVariable(
		method = "reload",
		ordinal = 1,
		at = @At(
			value = "STORE",
			ordinal = 1
		)
	)
	private String osl$textures$fixPathForNamespacedTextures2(String path, @Local(ordinal = 0) String name) {
		return this.fixPathForNamespacedTexture(path, name);
	}

	@WrapOperation(
		method = "reload",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/resource/pack/TexturePack;hasResource(Ljava/lang/String;Z)Z"
		)
	)
	private boolean osl$textures$fixPathForNamespacedTextures3(TexturePack pack, String path, boolean orDefault, Operation<Boolean> op, @Local(ordinal = 0) String name) {
		return op.call(pack, "/" + this.fixPathForNamespacedTexture(path.substring(1), name), orDefault);
	}

	@Unique
	private String fixPathForNamespacedTexture(String path) {
		return this.fixPathForNamespacedTexture(path, path.substring(this.path.length(), path.lastIndexOf('.')));
	}

	@Unique
	private String fixPathForNamespacedTexture(String path, String name) {
		return this.fixPathForNamespacedTexture(path, name, path.substring(path.lastIndexOf('.')));
	}

	@Unique
	private String fixPathForNamespacedTexture(String path, String name, String extension) {
		int i = name.indexOf(NamespacedIdentifier.SEPARATOR);

		if (i > 0) {
			String namespace = name.substring(0, i);
			String identifier = name.substring(i + 1);
			NamespacedIdentifier location = ResourceLocation.of(namespace, this.path + identifier + extension);

			path = ResourcePath.nameOf(ResourceType.CLIENT_ASSETS, location);
		}

		return path;
	}

	@Override
	public Sprite registerSprite(NamespacedIdentifier name) {
		return this.registerSprite(name.toString());
	}
}
