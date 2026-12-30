package net.ornithemc.osl.items.rendering.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.block.Block;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.item.Item;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.items.rendering.api.rendering.ItemModelRegistry;
import net.ornithemc.osl.items.rendering.api.rendering.ItemRenderingEvents;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin implements ItemModelRegistry {

	@Shadow
	private void registerModel(Item item, String key) { }
	@Shadow
	private void registerModel(Item item, int metadata, String key) { }
	@Shadow
	private void registerModel(Block block, String key) { }
	@Shadow
	private void registerModel(Block block, int metadata, String key) { }

	@Inject(
		method = "registerGuiModels",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$items$registerItemModels(CallbackInfo ci) {
		ItemRenderingEvents.REGISTER_ITEM_MODELS.invoker().accept(this);
	}

	@Override
	public void register(Item item, NamespacedIdentifier identifier) {
		this.registerModel(item, identifier.toString());
	}

	@Override
	public void register(Item item, int metadata, NamespacedIdentifier identifier) {
		this.registerModel(item, metadata, identifier.toString());
	}

	@Override
	public void register(Block block, NamespacedIdentifier identifier) {
		this.registerModel(block, identifier.toString());
	}

	@Override
	public void register(Block block, int metadata, NamespacedIdentifier identifier) {
		this.registerModel(block, metadata, identifier.toString());
	}
}
