package ru.fovard.client.module.impl.misc;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.NumberSetting;

public class ClientSoundsModule extends Module {
	private static ClientSoundsModule instance;
	private final NumberSetting volumeSetting;

	public ClientSoundsModule() {
		super("Client Sounds", "Звуки переключения модулей в Менюшке", Category.MISC);
		instance = this;
		this.volumeSetting = addSetting(new NumberSetting("Volume", 0.6, 0.1, 1.0, 0.1, ""));
		setEnabled(true);
	}

	public static void playToggleSound(boolean enabled) {
		if (instance == null || !instance.isEnabled()) {
			return;
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.getSoundManager() == null) {
			return;
		}
		float pitch = enabled ? 1.25f : 0.9f;
		float vol = (float) instance.volumeSetting.getValue();
		mc.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), pitch, vol));
	}
}
