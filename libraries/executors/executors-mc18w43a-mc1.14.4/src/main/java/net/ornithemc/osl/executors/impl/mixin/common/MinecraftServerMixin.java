package net.ornithemc.osl.executors.impl.mixin.common;

import org.spongepowered.asm.mixin.Mixin;

import net.minecraft.server.MinecraftServer;
import net.minecraft.util.BlockableEventLoop;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.executors.api.MainThreadExecutor;

@Mixin(MinecraftServer.class)
public abstract class MinecraftServerMixin implements MainThreadExecutor {

	@Override
	public boolean isRunningOnSameThread() {
		return ((BlockableEventLoop) (Object) this).isOnSameThread();
	}

	@Conditional(minecraftVersion = @Version("<18w45a"))
	@Mixin(MinecraftServer.class)
	public static abstract class Early extends BlockableEventLoop implements MainThreadExecutor {

		private Early() {
			super(null);
		}

		@Override
		public void schedule(Runnable task) {
			synchronized (this.tasks) {
				this.tasks.add(task);
			}
		}
	}

	@Conditional(minecraftVersion = @Version(">=18w45a <19w11a"))
	@Mixin(MinecraftServer.class)
	public static abstract class Middle extends BlockableEventLoop implements MainThreadExecutor {

		private Middle() {
			super(null);
		}

		@Override
		public void schedule(Runnable task) {
			synchronized (this.tasks) {
				this.tasks.add(this.wrapTask(task));
			}
		}
	}

	@Conditional(minecraftVersion = @Version(">=19w11a"))
	@Mixin(MinecraftServer.class)
	public static abstract class Late implements MainThreadExecutor {

		@Override
		public void schedule(Runnable task) {
			((BlockableEventLoop) (Object) this).tell(((BlockableEventLoop) (Object) this).wrapTask(task));
		}
	}
}
