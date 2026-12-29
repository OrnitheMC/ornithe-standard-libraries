package net.ornithemc.osl.items.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;

import net.minecraft.block.Block;
import net.minecraft.client.render.entity.ItemRenderer;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.items.impl.access.BlockItemAccess;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "render",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private Block osl$items$fixBlockCheck1(Block[] BY_ID, int id, Operation<Block> op, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) item.getItem()).osl$items$getBlock()) : null;
	}

	@Conditional(minecraftVersion = @Version("<=12w30b"))
	@ModifyExpressionValue(
		method = "render",
		at = @At(
			value = "CONSTANT",
			args = "intValue=256"
		)
	)
	private int osl$items$fixBlockIdCheck1(int maxBlockId, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? item.id + 1 : 0;
	}

	@Conditional(minecraftVersion = @Version(">=1.6"))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID.length")
	@WrapOperation(
		method = "render",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private int osl$items$fixBlockIdCheck2(Block[] BY_ID, Operation<Integer> op, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call((Object) BY_ID) : 0;
	}

	@Conditional(minecraftVersion = @Version(">=12w50a"))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "m_29207578",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private Block osl$items$fixBlockCheck2(Block[] BY_ID, int id, Operation<Block> op, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) item.getItem()).osl$items$getBlock()) : null;
	}

	@Conditional(minecraftVersion = @Version({"<b1.5", ">=12w34a <13w02a"}))
	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "CONSTANT",
			args = "intValue=256"
		)
	)
	private int osl$items$fixBlockIdCheck3(int maxBlockId, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? item.id + 1 : 0;
	}

	@Conditional(minecraftVersion = @Version(">=b1.5 <12w34a"))
	@ModifyExpressionValue(
		method = "renderGuiItem",
		at = @At(
			value = "CONSTANT",
			args = "intValue=256"
		)
	)
	private int osl$items$fixBlockIdCheck4(int maxBlockId, @Local(ordinal = 0) int item) {
		return Item.BY_ID[item] instanceof BlockItem ? item + 1 : 0;
	}

	@Conditional(minecraftVersion = @Version({"<b1.5", ">=12w34a <13w02a"}))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private Block osl$items$fixBlockCheck3(Block[] BY_ID, int id, Operation<Block> op, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) item.getItem()).osl$items$getBlock()) : null;
	}

	@Conditional(minecraftVersion = @Version(">=b1.5 <12w34a"))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private Block osl$items$fixBlockCheck4(Block[] BY_ID, int id, Operation<Block> op, @Local(ordinal = 0) int item) {
		return Item.BY_ID[item] instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) Item.BY_ID[item]).osl$items$getBlock()) : null;
	}

	@Conditional(minecraftVersion = @Version(">=13w02a"))
	@Definition(
		id = "BY_ID",
		field = "Lnet/minecraft/block/Block;BY_ID:[Lnet/minecraft/block/Block;"
	)
	@Expression("BY_ID[?]")
	@WrapOperation(
		method = "renderGuiItem",
		at = @At(
			value = "MIXINEXTRAS:EXPRESSION"
		)
	)
	private Block osl$items$fixBlockCheck5(Block[] BY_ID, int id, Operation<Block> op, @Local ItemStack item) {
		return item.getItem() instanceof BlockItem ? op.call(BY_ID, ((BlockItemAccess) item.getItem()).osl$items$getBlock()) : null;
	}
}
