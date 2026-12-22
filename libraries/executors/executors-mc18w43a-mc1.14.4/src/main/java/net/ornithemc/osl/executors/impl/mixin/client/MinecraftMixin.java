package net.ornithemc.osl.executors.impl.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.Minecraft;
import net.minecraft.util.BlockableEventLoop;

import net.ornithemc.conditionalmixin.annotations.Conditional;
import net.ornithemc.conditionalmixin.annotations.Version;

import net.ornithemc.osl.executors.api.MainThreadExecutor;
import net.ornithemc.osl.executors.impl.Executors;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin implements MainThreadExecutor {

	@Override
	public boolean isRunningOnSameThread() {
		return ((BlockableEventLoop) (Object) this).isOnSameThread();
	}

	@Inject(
		method = "shutdown",
		at = @At(
			value = "TAIL"
		)
	)
	private void osl$executors$shutdownBackgroundExecutor(CallbackInfo ci) {
		Executors.shutdownBackgroundExecutor();
	}

	@Conditional(minecraftVersion = @Version("<18w45a"))
	@Mixin(Minecraft.class)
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
	@Mixin(Minecraft.class)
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
	@Mixin(Minecraft.class)
	public static abstract class Late implements MainThreadExecutor {

		@Override
		public void schedule(Runnable task) {
			((BlockableEventLoop) (Object) this).tell(((BlockableEventLoop) (Object) this).wrapTask(task));
		}
	}
}
