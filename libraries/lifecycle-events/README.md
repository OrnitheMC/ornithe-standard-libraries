# Lifecycle Events API

The Lifecycle Events API provides events to track the lifecycle of the Minecraft client, server, and worlds.

## Game Instances

The `MinecraftInstance` and `MinecraftServerInstance` classes provide static access to the Minecraft client and server instances respectively. Attempting to access a game instance when it does not exist (i.e. before it has started or after it has shut down) will throw an error.

```java
// this will only work in client environments!
Minecraft minecraft = MinecraftInstance.get();

// this will work for both dedicated servers and client-side integrated servers!
MinecraftServer server = MinecraftServerInstance.get();
```

## Client Events

Events to track the lifecycle of the Minecraft client and client world.

### `MinecraftClientEvents`

- `START`: invoked before the client is initialized.
- `READY`: invoked after the client has been initialized.
- `STOP`: invoked before client shut-down.
- `CLOSE`: invoked after client shut-down.
- `TICK_START`: invoked at the start of a client tick.
- `TICK_END`: invoked at the end of a client tick.

The following events exist only 12w17a and below, when there was no integrated server and the client ran singleplayer games directly.
- `LOAD_WORLD_SAVE`: invoked before a singleplayer game starts.
- `PREPARE_SPAWN_REGION`: invoked after a singleplayer world has started, before the spawn region is loaded.
- `FINALIZE_SPAWN_REGION`: invoked after the spawn region of a singleplayer world has been loaded.
- `STOP_WORLD_SAVE`: invoked before a singleplayer game is stopped.
- `CLOSE_WORLD_SAVE`: invoked after a singleplayer game has been stopped and saved.

### `ClientWorldEvents`

- `TICK_START`: invoked at the start of a client world tick.
- `TICK_END`: invoked at the end of a client world tick.

## Server Events

Events to track the lifecycle of the Minecraft server and server world.

### `MinecraftServerEvents`

- `START`: invoked before the server is initialized.
- `READY`: invoked after the server has been initialized.
- `STOP`: invoked before server shut-down.
- `CLOSE`: invoked after server shut-down.
- `TICK_START`: invoked at the start of a server tick.
- `TICK_END`: invoked at the end of a server tick.
- `LOAD_WORLD_SAVE`: invoked before the world is loaded.
- `PREPARE_SPAWN_REGION`: invoked after all worlds have been created, before the spawn region is loaded.
- `FINALIZE_SPAWN_REGION`: invoked after the spawn region of has been loaded.
- `STOP_WORLD_SAVE`: invoked before on server shut-down, before worlds are saved.
- `CLOSE_WORLD_SAVE`: invoked on server shutdown, after worlds have been saved.

### `ServerWorldEvents`

- `TICK_START`: invoked at the start of a server world tick.
- `TICK_END`: invoked at the end of a server world tick.
