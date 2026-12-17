package ru.fovard.client.setting;

import java.util.Arrays;
import java.util.List;

public class ModeSetting extends Setting {
	private final List<String> modes;
	private int index;

	public ModeSetting(String name, String defaultMode, String... modes) {
		super(name);
		this.modes = Arrays.asList(modes);
		int found = this.modes.indexOf(defaultMode);
		this.index = Math.max(0, found);
	}

	public List<String> getModes() {
		return modes;
	}

	public String getMode() {
		return modes.get(index);
	}

	public boolean is(String mode) {
		return getMode().equalsIgnoreCase(mode);
	}

	public void setMode(String mode) {
		for (int i = 0; i < modes.size(); i++) {
			if (modes.get(i).equalsIgnoreCase(mode)) {
				this.index = i;
				return;
			}
		}
	}

	public void cycle() {
		this.index = (this.index + 1) % modes.size();
	}
}
