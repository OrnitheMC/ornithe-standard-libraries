package net.ornithemc.osl.registries.impl;

import net.minecraft.text.LiteralText;

import net.ornithemc.osl.core.impl.util.MinecraftVersion;
import net.ornithemc.osl.lifecycle.impl.server.InternalServerEvents;
import net.ornithemc.osl.networking.api.client.ClientConnectionEvents;
import net.ornithemc.osl.networking.api.client.ClientPlayNetworking;
import net.ornithemc.osl.registries.impl.registry.RegistriesImpl;
import net.ornithemc.osl.registries.impl.registry.SyncedRegistriesImpl;
import net.ornithemc.osl.registries.impl.registry.sync.RegistryMappingException;
import net.ornithemc.osl.registries.impl.registry.sync.RegistryMappingSource;
import net.ornithemc.osl.registries.impl.registry.sync.RegistryMappingStorage;
import net.ornithemc.osl.registries.impl.registry.sync.SyncedRegistriesPacketSerializer;

public final class RegistriesInit {

	public static final boolean OLD_CRUDE_IDENTITY_HASH_MAP = MinecraftVersion.resolve().compareTo("1.7.10-pre3") < 0 || (MinecraftVersion.resolve().compareTo("14w02a") >= 0 && MinecraftVersion.resolve().compareTo("14w25a") < 0);

	public static void init() {
		InternalServerEvents.OPEN_WORLD.register(RegistryMappingStorage::loadRegistryMappings);
		InternalServerEvents.STOP_WORLD.register(RegistryMappingStorage::saveRegistryMappings);
		InternalServerEvents.CLOSE_WORLD.register((server, world) -> {
			if (!server.isDedicated()) {
				SyncedRegistriesImpl.undoMappings();
			}
		});
	}

	public static void initClient() {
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

					if (context.networkHandler().getConnection().isConnected()) {
						context.networkHandler().getConnection().disconnect(new LiteralText("Failed to remap registries: " + e.getMessage()));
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
	}
}
