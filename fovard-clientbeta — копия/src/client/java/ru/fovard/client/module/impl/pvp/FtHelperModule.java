package ru.fovard.client.module.impl.pvp;

import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import ru.fovard.client.setting.BindToggleSetting;

public class FtHelperModule extends ServerHelperModule {
	public FtHelperModule() {
		super("FT Helper", "Помощник предметов для FunTime", false);
		addSetting(new BindToggleSetting("Дезорентация", false, GLFW.GLFW_KEY_K,
				new String[]{"дезориент", "дезорент", "disorient"}, Items.ENDER_EYE));
		addSetting(new BindToggleSetting("Трапка", false, GLFW.GLFW_KEY_X,
				new String[]{"трапка", "trap"}, Items.NETHERITE_SCRAP));
		addSetting(new BindToggleSetting("Снежок заморозка", true, GLFW.GLFW_KEY_V,
				new String[]{"замороз", "снежок", "freeze"}, Items.SNOWBALL));
		addSetting(new BindToggleSetting("Божья аура", false, GLFW.GLFW_KEY_H,
				new String[]{"божья аура", "аура", "aura"}, Items.PHANTOM_MEMBRANE));
		addSetting(new BindToggleSetting("Пласт", true, GLFW.GLFW_KEY_B,
				new String[]{"пласт", "plast"}, Items.DRIED_KELP));
		finalizeSettings();
	}
}
