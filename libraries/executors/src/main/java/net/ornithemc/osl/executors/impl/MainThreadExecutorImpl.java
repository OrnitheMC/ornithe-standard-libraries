package net.ornithemc.osl.executors.impl;

import net.ornithemc.osl.executors.api.MainThreadExecutor;

public interface MainThreadExecutorImpl extends MainThreadExecutor {

	@Override
	default void execute(Runnable task) {
		throw new UnsupportedOperationException();
	}
}
