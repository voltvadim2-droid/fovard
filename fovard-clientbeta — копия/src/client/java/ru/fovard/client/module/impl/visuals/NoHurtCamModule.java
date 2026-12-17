package ru.fovard.client.module.impl.visuals;

import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;

public class NoHurtCamModule extends Module {
	private static NoHurtCamModule instance;

	public NoHurtCamModule() {
		super("No Hurt Cam", "Убирает тряску камеры при получении урона", Category.VISUALS);
		instance = this;
	}

	public static boolean isActive() {
		return instance != null && instance.isEnabled();
	}
}
