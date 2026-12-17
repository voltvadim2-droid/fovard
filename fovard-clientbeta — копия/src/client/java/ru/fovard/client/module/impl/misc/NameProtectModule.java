package ru.fovard.client.module.impl.misc;

import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.StringSetting;

public class NameProtectModule extends Module {
	private static NameProtectModule instance;
	private final StringSetting aliasSetting;

	public NameProtectModule() {
		super("Name Protect", "Скрывает ваш ник в HUD и Target HUD (для записи/стрима)", Category.MISC);
		instance = this;
		this.aliasSetting = addSetting(new StringSetting("Alias", "FovardUser"));
	}

	public static String protect(String original) {
		if (instance == null || !instance.isEnabled()) {
			return original;
		}
		String alias = instance.aliasSetting.getValue();
		return alias == null || alias.isBlank() ? "FovardUser" : alias;
	}
}
