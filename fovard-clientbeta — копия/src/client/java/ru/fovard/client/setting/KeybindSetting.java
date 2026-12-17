package ru.fovard.client.setting;

import org.lwjgl.glfw.GLFW;

public class KeybindSetting extends Setting {
	private int keyCode;

	public KeybindSetting(String name, int defaultKeyCode) {
		super(name);
		this.keyCode = defaultKeyCode;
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
		return formatKeyName(keyCode);
	}

	public static String formatKeyName(int keyCode) {
		if (keyCode <= 0 || keyCode == GLFW.GLFW_KEY_UNKNOWN) {
			return "-";
		}
		return switch (keyCode) {
			case GLFW.GLFW_KEY_SPACE -> "SPACE";
			case GLFW.GLFW_KEY_LEFT_SHIFT -> "LSHIFT";
			case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RSHIFT";
			case GLFW.GLFW_KEY_LEFT_CONTROL -> "LCTRL";
			case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RCTRL";
			case GLFW.GLFW_KEY_LEFT_ALT -> "LALT";
			case GLFW.GLFW_KEY_RIGHT_ALT -> "RALT";
			case GLFW.GLFW_KEY_TAB -> "TAB";
			case GLFW.GLFW_KEY_CAPS_LOCK -> "CAPS";
			case GLFW.GLFW_KEY_ENTER -> "ENTER";
			case GLFW.GLFW_KEY_BACKSPACE -> "BACK";
			default -> {
				String name = GLFW.glfwGetKeyName(keyCode, 0);
				if (name != null && !name.isBlank()) {
					yield name.toUpperCase();
				}
				if (keyCode >= GLFW.GLFW_KEY_F1 && keyCode <= GLFW.GLFW_KEY_F25) {
					yield "F" + (keyCode - GLFW.GLFW_KEY_F1 + 1);
				}
				yield "KEY " + keyCode;
			}
		};
	}
}
