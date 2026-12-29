package net.ornithemc.osl.registries.impl;

import net.ornithemc.osl.lifecycle.impl.client.InternalClientEvents;
import net.ornithemc.osl.lifecycle.impl.server.InternalServerEvents;
import net.ornithemc.osl.networking.api.client.ClientConnectionEvents;
import net.ornithemc.osl.networking.api.client.ClientPlayNetworking;
import net.ornithemc.osl.registries.impl.mixin.client.ClientNetworkHandlerAccess;
import net.ornithemc.osl.registries.impl.registry.RegistriesImpl;
import net.ornithemc.osl.registries.impl.registry.SyncedRegistriesImpl;
import net.ornithemc.osl.registries.impl.registry.sync.RegistryMappingException;
import net.ornithemc.osl.registries.impl.registry.sync.RegistryMappingSource;
import net.ornithemc.osl.registries.impl.registry.sync.RegistryMappingStorage;
import net.ornithemc.osl.registries.impl.registry.sync.SyncedRegistriesPacketSerializer;

public final class RegistriesInit {

	public static void init() {
	}

	public static void initClient() {
		InternalClientEvents.OPEN_WORLD.register(RegistryMappingStorage::loadRegistryMappings);
		InternalClientEvents.STOP_WORLD.register(RegistryMappingStorage::saveRegistryMappings);
		InternalClientEvents.CLOSE_WORLD.register(RegistryMappingStorage::undoRegistryMappings);

		ClientPlayNetworking.registerListener(Constants.OSL_REGISTRY_SYNC_CHANNEL, (context, buffer) -> {
			try {
				SyncedRegistriesPacketSerializer.deserialize(buffer, RegistryMappingSource.REMOTE_SERVER);

				context.minecraft().execute(() -> {
					SyncedRegistriesImpl.applyMappings();
				});
			} catch (RegistryMappingException e) {
				RegistriesImpl.LOGGER.error("Unable to remap registries!", e);

				context.minecraft().execute(() -> {
					SyncedRegistriesImpl.resetMappings();

					if (!((ClientNetworkHandlerAccess) context.networkHandler()).accessDisconnected()) {
						((ClientNetworkHandlerAccess) context.networkHandler()).accessConnection().disconnect("Failed to remap registries: " + e.getMessage());
					}
				});
			}
		});
		ClientConnectionEvents.DISCONNECT.register(context -> {
			if (context.isMultiplayer()) {
				SyncedRegistriesImpl.undoMappings();
			}
		});
	}

	public static void initServer() {
		InternalServerEvents.OPEN_WORLD.register(RegistryMappingStorage::loadRegistryMappings);
		InternalServerEvents.STOP_WORLD.register(RegistryMappingStorage::saveRegistryMappings);
	}
}
