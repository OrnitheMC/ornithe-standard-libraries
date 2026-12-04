package net.ornithemc.osl.core.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.resource.Identifier;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.core.api.util.NamespacedIdentifier;
import net.ornithemc.osl.core.api.util.NamespacedIdentifiers;

@Conditional(minecraftVersion = @Version(">=13w21a"))
@Mixin(Identifier.class)
public class IdentifierMixin implements NamespacedIdentifier {

	@Shadow
	private String namespace;
	@Shadow
	private String path;

	@Inject(
		method = "equals",
		remap = false,
		cancellable = true,
		at = @At(
			value = "HEAD"
		)
	)
	private void osl$core$equalsNamespacedIdentifier(Object o, CallbackInfoReturnable<Boolean> cir) {
		if (o instanceof NamespacedIdentifier) {
			cir.setReturnValue(NamespacedIdentifiers.equals(this, (NamespacedIdentifier) o));
		}
	}

	@Override
	public String namespace() {
		return namespace;
	}

	@Override
	public String identifier() {
		return path;
	}

	@Override
	public Identifier namespaced(String namespace) {
		return new Identifier(namespace + SEPARATOR + path);
	}

	@Override
	public Identifier prefixed(String prefix) {
		return new Identifier(namespace + SEPARATOR + prefix + path);
	}

	@Override
	public Identifier suffixed(String suffix) {
		return new Identifier(namespace + SEPARATOR + path + suffix);
	}

	@Override
	public Identifier subidentifier(int beginIndex) {
		return new Identifier(namespace + SEPARATOR + path.substring(beginIndex));
	}

	@Override
	public Identifier subidentifier(int beginIndex, int endIndex) {
		return new Identifier(namespace + SEPARATOR + path.substring(beginIndex, endIndex));
	}
}
