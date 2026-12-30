package net.ornithemc.osl.items.impl.mixin.common;

import java.util.HashSet;
import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.block.Block;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.util.registry.IdRegistry;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.impl.util.Util;
import net.ornithemc.osl.items.api.ItemRegistry;
import net.ornithemc.osl.items.impl.ItemRegistryImpl;
import net.ornithemc.osl.items.impl.item.ItemPostInit;

@Mixin(Item.class)
public class ItemMixin {

	@Conditional(minecraftVersion = @Version(">=14w25a"))
	@Shadow @Final @Mutable
	private static Map<Block, Item> f_62044349;

	@Shadow
	private String key;

	@Conditional(minecraftVersion = @Version("<14w25a"))
	@Overwrite
	public static Item byBlock(Block block) {
		return ItemRegistryImpl.BLOCK_ITEMS.get(block);
	}

	@Inject(
		method = "init",
		at = @At(
			value = "HEAD"
		)
	)
	private static void osl$items$unlockItemRegistry(CallbackInfo ci) {
		ItemRegistryImpl.unlock();
	}

	@Conditional(minecraftVersion = @Version("<13w37a"))
	@Inject(
		method = "init",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/registry/IdRegistry;keySet()Ljava/util/Set;"
		)
	)
	private static void osl$items$registerItems(CallbackInfo ci) {
		ItemRegistryImpl.registerItems();

		for (Item item : Item.REGISTRY) {
			if (item instanceof ItemPostInit) {
				((ItemPostInit) item).osl$items$postInit();;
			}
		}
	}

	@Conditional(minecraftVersion = @Version("<13w37a"))
	@WrapOperation(
		method = "init",
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/util/registry/IdRegistry;keySet()Ljava/util/Set;"
			)
		),
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/registry/IdRegistry;register(ILjava/lang/String;Ljava/lang/Object;)V"
		)
	)
	private static void osl$items$registerBlockItems(IdRegistry<Item> registry, int id, String key, Object value, Operation<Void> operation, @Local Block block, @Local BlockItem item) {
		if (item.getClass() != BlockItem.class || !ItemRegistryImpl.BLOCK_ITEMS.containsKey(block)) {
			operation.call(registry, id, key, value);
		}
	}

	@Conditional(minecraftVersion = @Version("<14w25a"))
	@WrapOperation(
		method = "init",
		slice = @Slice(
			from = @At(
				value = "INVOKE",
				target = "Lnet/minecraft/block/Block;getId(Lnet/minecraft/block/Block;)I"
			)
		),
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/registry/IdRegistry;register(ILjava/lang/String;Ljava/lang/Object;)V"
		)
	)
	private static void osl$items$registerVanillaBlockItem(IdRegistry<Item> registry, int id, String key, Object value, Operation<Void> op, @Local Block block) {
		op.call(registry, id, key, value);

		Item item = (Item) value;
		NamespacedIdentifier identifier = ItemRegistry.getIdentifier(item);

		if (identifier != null) {
			ItemRegistryImpl.BLOCK_ITEMS.put(block, item);
		}
	}

	@Conditional(minecraftVersion = @Version(">=13w37a"))
	@Inject(
		method = "init",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/util/registry/IdRegistry;keySet()Ljava/util/Set;"
		)
	)
	private static void osl$items$registerItems(CallbackInfo ci, @Local HashSet<Block> blocksToSkip) {
		ItemRegistryImpl.registerItems();

		for (Item item : Item.REGISTRY) {
			if (item instanceof ItemPostInit) {
				((ItemPostInit) item).osl$items$postInit();;
			}
		}

		// this set contains all blocks for which not to auto-generate block items
		blocksToSkip.addAll(ItemRegistryImpl.BLOCK_ITEMS.keySet());
	}

	@Conditional(minecraftVersion = @Version(">=14w25a"))
	@Inject(
		method = "<clinit>",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$items$replaceBlockItemsMap(CallbackInfo ci) {
		f_62044349 = ItemRegistryImpl.BLOCK_ITEMS;
	}

	@Inject(
		method = "getTranslationKey()Ljava/lang/String;",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$autoAssignTranslationKey1(CallbackInfoReturnable<String> cir) {
		this.ensureTranslationKeyExists();
	}

	@Inject(
		method = "getTranslationKey(Lnet/minecraft/item/ItemStack;)Ljava/lang/String;",
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$items$autoAssignTranslationKey2(CallbackInfoReturnable<String> cir) {
		this.ensureTranslationKeyExists();
	}

	@Unique
	private void ensureTranslationKeyExists() {
		if (this.key == null) {
			NamespacedIdentifier identifier = ItemRegistry.getIdentifier((Item) (Object) this);

			if (identifier == null) {
				this.key = "unknown";
			} else {
				this.key = Util.makeTranslationKey(identifier);
			}
		}
	}
}
