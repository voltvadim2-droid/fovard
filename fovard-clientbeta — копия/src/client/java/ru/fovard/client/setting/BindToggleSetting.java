package ru.fovard.client.setting;

import net.minecraft.world.item.Item;
import org.lwjgl.glfw.GLFW;

public class BindToggleSetting extends Setting {
	private boolean enabled;
	private int keyCode;
	private final String[] matchKeywords;
	private final Item[] fallbackItems;

	public BindToggleSetting(String name, boolean defaultEnabled, int defaultKeyCode, String[] matchKeywords, Item... fallbackItems) {
		super(name);
		this.enabled = defaultEnabled;
		this.keyCode = defaultKeyCode;
		this.matchKeywords = matchKeywords;
		this.fallbackItems = fallbackItems;
	}

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public void toggle() {
		this.enabled = !this.enabled;
	}

	public int getKeyCode() {
		return keyCode;
	}

	public void setKeyCode(int keyCode) {
		this.keyCode = keyCode;
	}

	public boolean isBound() {
		return keyCode != GLFW.GLFW_KEY_UNKNOWN && keyCode > 0;
	}

	public String getKeyName() {
		return KeybindSetting.formatKeyName(keyCode);
	}

	public String[] getMatchKeywords() {
		return matchKeywords;
	}

	public Item[] getFallbackItems() {
		return fallbackItems;
	}
}
