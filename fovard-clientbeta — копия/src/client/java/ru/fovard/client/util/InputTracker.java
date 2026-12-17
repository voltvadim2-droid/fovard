package ru.fovard.client.util;

import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

import java.util.HashSet;
import java.util.Set;

/**
 * Tracks key states across client ticks to detect single key-down edges
 * without firing repeatedly while a key is held.
 */
public class InputTracker {
	private final Set<Integer> pressedKeys = new HashSet<>();

	public boolean isJustPressed(Minecraft mc, int keyCode) {
		if (keyCode <= 0 || keyCode == GLFW.GLFW_KEY_UNKNOWN) {
			return false;
		}
		long window = mc.getWindow().handle();
		boolean down = GLFW.glfwGetKey(window, keyCode) == GLFW.GLFW_PRESS;
		if (down) {
			return pressedKeys.add(keyCode);
		}
		pressedKeys.remove(keyCode);
		return false;
	}

	public void clear() {
		pressedKeys.clear();
	}
}
