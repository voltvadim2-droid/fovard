package ru.fovard.client.module.impl.pvp;

import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import ru.fovard.client.setting.BindToggleSetting;

public class RwHelperModule extends ServerHelperModule {
	public RwHelperModule() {
		super("RW Helper", "Помощник предметов для ReallyWorld", true);
		addSetting(new BindToggleSetting("Трапка", false, GLFW.GLFW_KEY_UNKNOWN,
				new String[]{"трапка", "trap"}, Items.NETHERITE_SCRAP));
		addSetting(new BindToggleSetting("Анти флай", false, GLFW.GLFW_KEY_UNKNOWN,
				new String[]{"анти флай", "анти-флай", "antifly", "anti fly"}, Items.FIREWORK_STAR, Items.FEATHER));
		finalizeSettings();
	}
}
