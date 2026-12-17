package ru.fovard.client.setting;

import java.util.function.BooleanSupplier;

public abstract class Setting {
	private final String name;
	private BooleanSupplier visibility = () -> true;

	protected Setting(String name) {
		this.name = name;
	}

	public String getName() {
		return name;
	}

	public Setting visibleWhen(BooleanSupplier visibility) {
		this.visibility = visibility;
		return this;
	}

	public boolean isVisible() {
		return visibility.getAsBoolean();
	}
}
