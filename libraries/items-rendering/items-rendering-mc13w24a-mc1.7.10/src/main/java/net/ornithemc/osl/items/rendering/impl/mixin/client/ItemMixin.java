package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.Item;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.items.rendering.api.item.ItemExtension;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;

@Mixin(Item.class)
public class ItemMixin implements ItemExtension {

	@Shadow
	private String spriteName;
	@Shadow
	private Sprite sprite;

	@Shadow
	private String getTranslationKey() { return null; }
	@Shadow
	private Item setSpriteName(String name) { return null; }

	@Inject(
		method = "getSpriteName",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$useSpriteName(CallbackInfoReturnable<String> cir) {
		if (this.spriteName == null) {
			String key = this.getTranslationKey();
			String name = key.substring("item.".length());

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
	public Item setSpriteName(NamespacedIdentifier name) {
		this.spriteName = name.toString();
		return (Item) (Object) this;
	}
}
