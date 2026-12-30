package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.minecraft.client.render.texture.Sprite;
import net.minecraft.item.Item;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.items.rendering.api.item.ItemExtension;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;

@Mixin(Item.class)
public class ItemMixin implements ItemExtension {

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
			target = "Lnet/minecraft/item/Item;key:Ljava/lang/String;"
		)
	)
	private String osl$items$useSpriteName(Item item, Operation<String> op) {
		return this.getSpriteName();
	}

	@Override
	public Item setSpriteName(String name) {
		this.spriteName = name;
		return (Item) (Object) this;
	}

	@Override
	public Item setSpriteName(NamespacedIdentifier name) {
		this.spriteName = name.toString();
		return (Item) (Object) this;
	}

	@Override
	public String getSpriteName() {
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

		return this.spriteName;
	}
}
