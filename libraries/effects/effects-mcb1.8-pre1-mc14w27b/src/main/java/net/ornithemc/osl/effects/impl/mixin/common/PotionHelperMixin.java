package net.ornithemc.osl.effects.impl.mixin.common;

import java.util.HashMap;
import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.entity.living.effect.PotionHelper;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.registries.api.registry.RegistryKeys;
import net.ornithemc.osl.registries.api.registry.SyncedRegistries;
import net.ornithemc.osl.registries.api.registry.sync.IntegerMapMapper;

@Mixin(PotionHelper.class)
public class PotionHelperMixin {

	private static final boolean HASH_MAPS = MinecraftVersion.resolve().compareTo("14w02a") < 0;
	private static final boolean COLOR_CACHE_EXISTS = MinecraftVersion.resolve().compareTo("b1.9-pre4") >= 0;

	@Conditional(minecraftVersion = @Version("<14w02a"))
	@Shadow @Final
	private static HashMap<Integer, String> DURATION_RECIPES;
	@Conditional(minecraftVersion = @Version("<14w02a"))
	@Shadow @Final
	private static HashMap<Integer, String> AMPLIFIER_RECIPES;
	@Conditional(minecraftVersion = @Version(">=b1.9-pre4 <14w02a"))
	@Shadow @Final
	private static HashMap<Integer, Integer> COLOR_CACHE;

	@Conditional(minecraftVersion = @Version(">=14w02a"))
	@Shadow @Final
	private static Map<Integer, String> f_94426072;
	@Conditional(minecraftVersion = @Version(">=14w02a"))
	@Shadow @Final
	private static Map<Integer, String> f_97062450;
	@Conditional(minecraftVersion = @Version(">=14w02a"))
	@Shadow @Final
	private static Map<Integer, Integer> f_68427683;

	@Inject(
		method = "<clinit>",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$effects$registerMappers(CallbackInfo ci) {
		if (HASH_MAPS) {
			SyncedRegistries.registerMapper(RegistryKeys.STATUS_EFFECT, NamespacedIdentifiers.from("potion/duration_recipes"), IntegerMapMapper.of(DURATION_RECIPES));
			SyncedRegistries.registerMapper(RegistryKeys.STATUS_EFFECT, NamespacedIdentifiers.from("potion/amplifier_recipes"), IntegerMapMapper.of(AMPLIFIER_RECIPES));
			if (COLOR_CACHE_EXISTS) {
				SyncedRegistries.registerMapper(RegistryKeys.STATUS_EFFECT, NamespacedIdentifiers.from("potion/colors"), IntegerMapMapper.of(COLOR_CACHE));
			}
		} else {
			SyncedRegistries.registerMapper(RegistryKeys.STATUS_EFFECT, NamespacedIdentifiers.from("potion/duration_recipes"), IntegerMapMapper.of(f_94426072));
			SyncedRegistries.registerMapper(RegistryKeys.STATUS_EFFECT, NamespacedIdentifiers.from("potion/amplifier_recipes"), IntegerMapMapper.of(f_97062450));
			SyncedRegistries.registerMapper(RegistryKeys.STATUS_EFFECT, NamespacedIdentifiers.from("potion/colors"), IntegerMapMapper.of(f_68427683));
		}
	}
}
