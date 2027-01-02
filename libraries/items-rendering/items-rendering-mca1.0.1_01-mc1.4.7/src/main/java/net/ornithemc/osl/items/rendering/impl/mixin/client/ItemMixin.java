package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.items.rendering.api.item.ItemExtension;
import net.ornithemc.osl.resource.loader.api.resource.ResourceLocation;
import net.ornithemc.osl.textures.api.texture.atlas.Sprite;
import net.ornithemc.osl.textures.api.texture.atlas.SpriteRegistry;

@Mixin(Item.class)
public class ItemMixin implements ItemExtension {

	@Shadow
	private int sprite;

	@Unique
	private String spriteName;
	@Unique
	private Sprite _sprite;

	@Conditional(minecraftVersion = @Version(">=b1.0"))
	@Shadow
	private String getTranslationKey() { return null; }

	@Inject(
		method = "<init>",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$items$useCustomSpriteByDefault(CallbackInfo ci) {
		// unlike in Block, the sprite index isn't passed into the constructor
		// but set through the setSprite methods - thus we can assume if those
		// methods are never called, a custom sprite is intended to be used
		this.sprite = CUSTOM_SPRITE;
	}

	@Override
	public int getAtlasType() {
		return ATLAS_ITEMS;
	}

	@Override
	public void loadSprites(SpriteRegistry registry) {
		if (this.sprite == CUSTOM_SPRITE) {
			this._sprite = registry.registerSprite(this.getSpriteName());
		}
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

			if (this.sprite != CUSTOM_SPRITE || name.indexOf('.') < 0) {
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

	@Override
	public Sprite getSprite(ItemStack stack) {
		return this.getSprite(stack.getMetadata());
	}

	@Override
	public Sprite getSprite(int metadata) {
		return this._sprite;
	}

	@Override
	public Sprite getSprite(int metadata, int layer) {
		return this.getSprite(metadata);
	}
}
