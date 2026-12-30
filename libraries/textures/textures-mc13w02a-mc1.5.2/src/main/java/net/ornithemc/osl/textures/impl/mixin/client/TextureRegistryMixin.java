package net.ornithemc.osl.textures.impl.mixin.client;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.render.texture.TextureRegistry;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.resource.loader.api.resource.ResourceType;

@Mixin(TextureRegistry.class)
public class TextureRegistryMixin {

	private static final Pattern NAMESPACED_PATH_PATTERN = Pattern.compile("^" + ResourceType.CLIENT_ASSETS.directory() + "\\/([a-z0-9.\\-_]*)\\/(.+)$");

	@Shadow
	private String getTextureName(String path) { return null; }

	@Inject(
		method = "getTextureName",
		cancellable = true,
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$textures$fixNamespacedTextureId(String path, CallbackInfoReturnable<String> cir) {
		Matcher matcher = NAMESPACED_PATH_PATTERN.matcher(path);

		if (matcher.matches()) {
			String namespace = matcher.group(1);
			String identifier = matcher.group(2);

			cir.setReturnValue(namespace + NamespacedIdentifier.SEPARATOR + identifier.substring(0, identifier.lastIndexOf('.')));
		}
	}
}
