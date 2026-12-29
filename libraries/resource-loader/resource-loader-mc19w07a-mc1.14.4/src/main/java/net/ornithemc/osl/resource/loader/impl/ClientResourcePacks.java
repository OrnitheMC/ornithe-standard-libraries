package net.ornithemc.osl.resource.loader.impl;

import net.minecraft.client.resource.pack.repository.ClientPackSource;

import net.ornithemc.osl.resource.loader.api.resource.pack.ResourcePack;
import net.ornithemc.osl.resource.loader.impl.access.ResourcePacksAccess;
import net.ornithemc.osl.resource.loader.impl.adapter.WrappedPack;
import net.ornithemc.osl.resource.loader.impl.resource.repository.AbstractClientPackSource;

public class ClientResourcePacks extends AbstractClientPackSource {

	// TODO: add programmer_art pack
	private final ClientPackSource resourcePacks;

	public ClientResourcePacks(ClientPackSource resourcePacks) {
		this.resourcePacks = resourcePacks;
	}

	@Override
	protected ResourcePack getOrWrapDefaultPack() {
		return new WrappedPack(this.resourcePacks.getDefaultPack());
	}

	@Override
	protected ResourcePack getOrWrapServerPack() {
		if (((ResourcePacksAccess) this.resourcePacks).osl$resource_loader$getServerPack() != null) {
			return new WrappedPack(((ResourcePacksAccess) this.resourcePacks).osl$resource_loader$getServerPack()); // TODO
		} else {
			return null;
		}
	}
}
