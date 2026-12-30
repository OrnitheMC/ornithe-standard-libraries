package net.ornithemc.osl.items.rendering.api.rendering;

import net.minecraft.block.Block;
import net.minecraft.item.Item;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;

public interface ItemModelRegistry {

	/**
	 * @param item       the item for which to register the item model.
	 * @param identifier the identifier of the item model.
	 */
	void register(Item item, NamespacedIdentifier identifier);

	/**
	 * @param item       the item for which to register the item model.
	 * @param metadata   the metadata of the item for which to register the item model.
	 * @param identifier the identifier of the item model.
	 */
	void register(Item item, int metadata, NamespacedIdentifier identifier);

	/**
	 * @param block      the block for which to register the item model.
	 * @param identifier the identifier of the item model.
	 */
	void register(Block block, NamespacedIdentifier identifier);

	/**
	 * @param block      the block for which to register the item model.
	 * @param metadata   the metadata of the block for which to register the item model.
	 * @param identifier the identifier of the item model.
	 */
	void register(Block block, int metadata, NamespacedIdentifier identifier);

}
