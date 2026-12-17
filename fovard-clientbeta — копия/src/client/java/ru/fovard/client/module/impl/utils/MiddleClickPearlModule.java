package ru.fovard.client.module.impl.utils;

import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.KeybindSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.util.InputTracker;
import ru.fovard.client.util.InventoryHelper;

public class MiddleClickPearlModule extends Module {
	private final BooleanSetting middleClickSetting;
	private final KeybindSetting bindSetting;
	private final ModeSetting modeSetting;
	private final InputTracker inputTracker = new InputTracker();
	private boolean middleWasDown = false;

	public MiddleClickPearlModule() {
		super("MC Pearl", "Быстрый бросок Эндер-жемчуга по СКМ или бинду", Category.UTILS);
		this.middleClickSetting = addSetting(new BooleanSetting("Middle Click", true));
		this.bindSetting = addSetting(new KeybindSetting("Bind", GLFW.GLFW_KEY_UNKNOWN));
		this.modeSetting = addSetting(new ModeSetting("Mode", "Hotbar", "Inv", "Hotbar"));
	}

	@Override
	public void onTick(Minecraft mc) {
		if (mc.player == null || mc.screen != null) {
			middleWasDown = false;
			return;
		}

		boolean trigger = false;
		if (middleClickSetting.getValue()) {
			long window = mc.getWindow().handle();
			boolean down = GLFW.glfwGetMouseButton(window, GLFW.GLFW_MOUSE_BUTTON_MIDDLE) == GLFW.GLFW_PRESS;
			if (down && !middleWasDown) {
				trigger = true;
			}
			middleWasDown = down;
		} else {
			middleWasDown = false;
		}

		if (bindSetting.isBound() && inputTracker.isJustPressed(mc, bindSetting.getKeyCode())) {
			trigger = true;
		}

		if (trigger) {
			InventoryHelper.useHelperItem(
					mc,
					mc.player,
					modeSetting.is("Inv"),
					new String[]{"ender_pearl", "жемчуг"},
					Items.ENDER_PEARL
			);
		}
	}
}
