package ru.fovard.client.module;

import net.minecraft.client.Minecraft;
import ru.fovard.client.module.impl.misc.AntiAfkModule;
import ru.fovard.client.module.impl.misc.ClientSoundsModule;
import ru.fovard.client.module.impl.misc.DeathCoordsModule;
import ru.fovard.client.module.impl.misc.LowHpAlertModule;
import ru.fovard.client.module.impl.misc.NameProtectModule;
import ru.fovard.client.module.impl.pvp.ElytraHelperModule;
import ru.fovard.client.module.impl.pvp.FtHelperModule;
import ru.fovard.client.module.impl.pvp.HwHelperModule;
import ru.fovard.client.module.impl.pvp.ItemSwapModule;
import ru.fovard.client.module.impl.pvp.RwHelperModule;
import ru.fovard.client.module.impl.utils.AutoRespawnModule;
import ru.fovard.client.module.impl.utils.AutoSprintModule;
import ru.fovard.client.module.impl.utils.AutoToolModule;
import ru.fovard.client.module.impl.utils.MiddleClickPearlModule;
import ru.fovard.client.module.impl.utils.PerformanceModule;
import ru.fovard.client.module.impl.visuals.DeathEffectsModule;
import ru.fovard.client.module.impl.visuals.FullbrightModule;
import ru.fovard.client.module.impl.visuals.HitEffectsModule;
import ru.fovard.client.module.impl.visuals.HudModule;
import ru.fovard.client.module.impl.visuals.NoHurtCamModule;
import ru.fovard.client.module.impl.visuals.SwingAnimationModule;
import ru.fovard.client.module.impl.visuals.TargetEspModule;
import ru.fovard.client.module.impl.visuals.TargetHudModule;
import ru.fovard.client.module.impl.visuals.WingsModule;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ModuleManager {
	private final List<Module> modules = new ArrayList<>();

	public ModuleManager() {
		// Pvp
		modules.add(new ItemSwapModule());
		modules.add(new FtHelperModule());
		modules.add(new RwHelperModule());
		modules.add(new HwHelperModule());
		modules.add(new ElytraHelperModule());

		// Visuals
		modules.add(new HudModule());
		modules.add(new TargetHudModule());
		modules.add(new TargetEspModule());
		modules.add(new DeathEffectsModule());
		modules.add(new WingsModule());
		modules.add(new PerformanceModule());
		modules.add(new HitEffectsModule());
		modules.add(new SwingAnimationModule());
		modules.add(new FullbrightModule());
		modules.add(new NoHurtCamModule());

		// Utils
		modules.add(new AutoSprintModule());
		modules.add(new AutoToolModule());
		modules.add(new MiddleClickPearlModule());
		modules.add(new AutoRespawnModule());

		// Misc
		modules.add(new ClientSoundsModule());
		modules.add(new DeathCoordsModule());
		modules.add(new LowHpAlertModule());
		modules.add(new AntiAfkModule());
		modules.add(new NameProtectModule());
	}

	public List<Module> getModules() {
		return Collections.unmodifiableList(modules);
	}

	public List<Module> getByCategory(Category category) {
		List<Module> result = new ArrayList<>();
		for (Module module : modules) {
			if (module.getCategory() == category) {
				result.add(module);
			}
		}
		return result;
	}

	public Module getByName(String name) {
		for (Module module : modules) {
			if (module.getName().equalsIgnoreCase(name)) {
				return module;
			}
		}
		return null;
	}

	public void onTick(Minecraft mc) {
		for (Module module : modules) {
			if (module.isEnabled()) {
				module.onTick(mc);
			}
		}
	}
}
