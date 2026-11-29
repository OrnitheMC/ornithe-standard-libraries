package net.ornithemc.osl.crashreports.impl;

@SuppressWarnings("serial")
public class WrappedThrowable extends Exception {

	private final Throwable throwable;

	public WrappedThrowable(Throwable throwable) {
		this.throwable = throwable;
	}

	public Throwable unwrap() {
		return this.throwable;
	}

	@Override
	public void printStackTrace() {
		this.throwable.printStackTrace();
	}
}
