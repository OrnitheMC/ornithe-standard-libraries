package net.ornithemc.osl.effects.impl.mixin.common;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.entity.living.effect.StatusEffectInstance;
import net.minecraft.item.PotionItem;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;
import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.items.api.ItemRegistry;
import net.ornithemc.osl.items.impl.item.ItemPostInit;
import net.ornithemc.osl.registries.api.registry.RegistryKeys;
import net.ornithemc.osl.registries.api.registry.SyncedRegistries;
import net.ornithemc.osl.registries.impl.registry.RegistriesImpl;

@Mixin(PotionItem.class)
public class PotionItemMixin implements ItemPostInit {

	private static final boolean HASH_MAPS = MinecraftVersion.resolve().compareTo("14w02a") < 0;

	@Conditional(minecraftVersion = @Version(">=12w22a"))
	@Shadow @Final
	private static Map<List<StatusEffectInstance>, Integer> ITEM_STACKS;

	@Conditional(minecraftVersion = @Version("<14w02a"))
	@Shadow
	private HashMap<Integer, List<StatusEffectInstance>> potionEffectsByMetadataCache;

	@Conditional(minecraftVersion = @Version(">=14w02a"))
	@Shadow
	private Map<Integer, List<StatusEffectInstance>> f_68457919;

	@Conditional(minecraftVersion = @Version(">=12w22a"))
	@Inject(
		method = "<clinit>",
		at = @At(
			value = "TAIL"
		)
	)
	private static void osl$effects$registerFixers(CallbackInfo ci) {
		SyncedRegistries.registerFixer(RegistryKeys.STATUS_EFFECT, NamespacedIdentifiers.from("potion/item_metadata"), () -> ITEM_STACKS.clear());
	}

	@Override
	public void osl$items$postInit() {
		PotionItem item = (PotionItem) (Object) this;
		NamespacedIdentifier identifier = ItemRegistry.getIdentifier(item);

		if (identifier == null) {
			RegistriesImpl.LOGGER.warn("Unable to register PotionItem effects mappers for unregistered item {}", item);
		} else {
			SyncedRegistries.registerFixer(RegistryKeys.STATUS_EFFECT, identifier.prefixed("potion/").suffixed("/mob_effects"), () -> {
				if (HASH_MAPS) {
					this.potionEffectsByMetadataCache.clear();
				} else {
					this.f_68457919.clear();
				}
			});
		}
	}
}
