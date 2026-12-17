package ru.fovard.client.module.impl.pvp;

import net.minecraft.world.item.Items;
import org.lwjgl.glfw.GLFW;
import ru.fovard.client.setting.BindToggleSetting;

public class HwHelperModule extends ServerHelperModule {
	public HwHelperModule() {
		super("HW Helper", "Помощник предметов для HolyWorld", true);
		addSetting(new BindToggleSetting("Трапка", false, GLFW.GLFW_KEY_UNKNOWN,
				new String[]{"трапка", "trap"}, Items.NETHERITE_SCRAP));
		addSetting(new BindToggleSetting("Снежок", false, GLFW.GLFW_KEY_UNKNOWN,
				new String[]{"снежок", "snowball"}, Items.SNOWBALL));
		addSetting(new BindToggleSetting("Взрывная трапка", false, GLFW.GLFW_KEY_UNKNOWN,
				new String[]{"взрывная трапка", "взрыв", "explosive"}, Items.TNT, Items.NETHERITE_SCRAP));
		addSetting(new BindToggleSetting("Стан", false, GLFW.GLFW_KEY_UNKNOWN,
				new String[]{"стан", "stun"}, Items.NETHER_STAR, Items.LIGHTNING_ROD));
		finalizeSettings();
	}
}
