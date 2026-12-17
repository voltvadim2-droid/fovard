package ru.fovard.client.module;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import ru.fovard.client.setting.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public abstract class Module {
	private final String name;
	private final String description;
	private final Category category;
	private final List<Setting> settings = new ArrayList<>();
	private boolean enabled;
	private int keyCode = GLFW.GLFW_KEY_UNKNOWN;

	protected Module(String name, String description, Category category) {
		this.name = name;
		this.description = description;
		this.category = category;
	}

	public String getName() {
		return name;
	}

	public String getDescription() {
		return description;
	}

	public Category getCategory() {
		return category;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		if (this.enabled == enabled) {
			return;
		}
		this.enabled = enabled;
		if (enabled) {
			onEnable();
		} else {
			onDisable();
		}
	}

	public void toggle() {
		setEnabled(!enabled);
	}

	public int getKeyCode() {
		return keyCode;
	}

	public void setKeyCode(int keyCode) {
		this.keyCode = keyCode;
	}

	public List<Setting> getSettings() {
		return Collections.unmodifiableList(settings);
	}

	protected <T extends Setting> T addSetting(T setting) {
		settings.add(setting);
		return setting;
	}

	protected void onEnable() {
	}

	protected void onDisable() {
	}

	public void onTick(Minecraft mc) {
	}
}
