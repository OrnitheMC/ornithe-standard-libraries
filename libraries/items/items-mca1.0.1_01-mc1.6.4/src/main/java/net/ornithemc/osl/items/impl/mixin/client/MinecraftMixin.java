package net.ornithemc.osl.items.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalIntRef;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import org.spongepowered.asm.mixin.injection.ModifyVariable;

import net.minecraft.block.Block;
import net.minecraft.client.Minecraft;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.world.World;
import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.api.ItemRegistry;
import net.ornithemc.osl.items.impl.access.BlockItemAccess;

@Mixin(Minecraft.class)
public class MinecraftMixin {

	@Conditional(minecraftVersion = @Version(">=b1.8-pre2 <1.2.5"))
	@ModifyVariable(
		method = "doPick",
		index = 1,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;getBlock(III)I",
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private int osl$items$fixBlockItemId1(int id) {
		Block block = Block.BY_ID[id];
		if (block == null) {
			return 0;
		}

		Item item = ItemRegistry.getItem(block);
		if (item == null) {
			return 0;
		}

		return item.id;
	}

	@Conditional(minecraftVersion = @Version("1.2.5"))
	@ModifyVariable(
		method = "doPick",
		index = 2,
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/world/World;getBlock(III)I",
			shift = Shift.BY,
			by = 2 // after local store
		)
	)
	private int osl$items$fixBlockItemId2(int id, @Share("osl$items$blockId") LocalIntRef blockId) {
		blockId.set(id);

		Block block = Block.BY_ID[id];
		if (block == null) {
			return 0;
		}

		Item item = ItemRegistry.getItem(block);
		if (item == null) {
			return 0;
		}

		return item.id;
	}

	@Conditional(minecraftVersion = @Version("1.2.5"))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "doPick",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private Block osl$items$fixBlockCheck1(Block[] BY_ID, int id, Operation<Block> op, @Share("osl$items$blockId") LocalIntRef blockId) {
		return op.call(BY_ID, blockId.get());
	}

	@Conditional(minecraftVersion = @Version(">1.2.5 <12w34a"))
	@WrapOperation(
		method = "doPick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/block/Block;getPickItem(Lnet/minecraft/world/World;III)I"
		)
	)
	private int osl$items$captureBlock(Block block, World world, int x, int y, int z, Operation<Integer> op, @Share("osl$items$block") LocalRef<Block> capture) {
		capture.set(block);
		return op.call(block, world, x, y, z);
	}

	@Conditional(minecraftVersion = @Version(">1.2.5 <12w34a"))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "doPick",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION",
			ordinal = 1
		)
	)
	private Block osl$items$fixBlockCheck1(Block[] BY_ID, int id, Operation<Block> op, @Local(index = 2) int item, @Share("osl$items$block") LocalRef<Block> block) {
		if (Item.BY_ID[item] instanceof BlockItem) {
			id = ((BlockItemAccess) Item.BY_ID[item]).osl$items$getBlock();
		} else {
			id = block.get().id;
		}

		return op.call(BY_ID, id);
	}

	@Conditional(minecraftVersion = @Version(">=12w34a"))
	@Inject(
		method = "doPick",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/item/Item;hasCustomData()Z"
		)
	)
	private void osl$items$captureBlock(CallbackInfo ci, @Local Block block, @Share("osl$items$block") LocalRef<Block> capture) {
		capture.set(block);
	}

	@Conditional(minecraftVersion = @Version(">=12w34a"))
	@ModifyVariable(
		method = "doPick",
		index = 9,
		at = @At(
			value = "FIELD",
			target = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;",
			ordinal = 2
		)
	)
	private int osl$items$fixBlockId(int blockId, @Share("osl$items$block") LocalRef<Block> block, @Local(index = 2) int item) {
		if (Item.BY_ID[item] instanceof BlockItem && !block.get().hasPickItemMetadata()) {
			blockId = ((BlockItemAccess) Item.BY_ID[item]).osl$items$getBlock();
		}

		return blockId;
	}
}
