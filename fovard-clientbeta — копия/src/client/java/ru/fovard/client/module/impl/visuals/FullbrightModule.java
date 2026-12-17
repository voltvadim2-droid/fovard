package ru.fovard.client.module.impl.visuals;

import net.minecraft.client.Minecraft;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.NumberSetting;

public class FullbrightModule extends Module {
	private static FullbrightModule instance;
	private final NumberSetting brightnessSetting;

	public FullbrightModule() {
		super("Fullbright", "Яркость без факелов и зелий", Category.VISUALS);
		instance = this;
		this.brightnessSetting = addSetting(new NumberSetting("Brightness", 1.0, 0.2, 1.0, 0.1, ""));
	}

	public static boolean isActive() {
		return instance != null && instance.isEnabled();
	}

	public static float getTargetBrightness() {
		return instance == null ? 1.0f : (float) instance.brightnessSetting.getValue();
	}

	@Override
	protected void onEnable() {
		Minecraft.getInstance().gameRenderer.lightTexture().tick();
	}

	@Override
	protected void onDisable() {
		Minecraft.getInstance().gameRenderer.lightTexture().tick();
	}
}
