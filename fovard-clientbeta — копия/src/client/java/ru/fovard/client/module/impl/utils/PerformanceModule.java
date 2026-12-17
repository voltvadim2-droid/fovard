package ru.fovard.client.module.impl.utils;

import net.minecraft.client.CloudStatus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.server.level.ParticleStatus;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.ModeSetting;

/**
 * FPS Boost: снижает нагрузку через настройки клиента и запоминает исходные значения,
 * чтобы вернуть их при выключении (и при закрытии игры).
 */
public class PerformanceModule extends Module {
	private static PerformanceModule instance;

	private final ModeSetting modeSetting;
	private final BooleanSetting unlimitedFpsSetting;

	private Snapshot snapshot;
	private boolean pendingApply;
	private String appliedMode;

	private static final class Snapshot {
		int renderDistance;
		int simulationDistance;
		ParticleStatus particles;
		CloudStatus clouds;
		boolean ambientOcclusion;
		boolean entityShadows;
		double entityDistance;
		int biomeBlend;
		int mipmaps;
		boolean vignette;
		boolean improvedTransparency;
		boolean cutoutLeaves;
		int weatherRadius;
		int framerateLimit;
		boolean vsync;
	}

	public PerformanceModule() {
		super("FPS Boost", "Оптимизация клиента: меньше нагрузки, выше FPS", Category.UTILS);
		instance = this;
		this.modeSetting = addSetting(new ModeSetting("Mode", "Balanced", "Balanced", "Aggressive", "Extreme"));
		this.unlimitedFpsSetting = addSetting(new BooleanSetting("Unlimited FPS", true));
	}

	/** Множитель плотности наших эффектов (частицы смерти и т.п.). */
	public static float qualityScale() {
		if (instance == null || !instance.isEnabled()) {
			return 1.0f;
		}
		return switch (instance.modeSetting.getMode()) {
			case "Aggressive" -> 0.45f;
			case "Extreme" -> 0.25f;
			default -> 0.7f;
		};
	}

	/** Вызывать при закрытии игры, чтобы options.txt не сохранились с урезанными настройками. */
	public static void shutdown() {
		if (instance != null) {
			instance.restore();
		}
	}

	@Override
	protected void onEnable() {
		pendingApply = true;
	}

	@Override
	protected void onDisable() {
		pendingApply = false;
		restore();
	}

	@Override
	public void onTick(Minecraft mc) {
		if (!isEnabled() || mc.options == null) {
			return;
		}
		String mode = modeSetting.getMode();
		if (pendingApply || !mode.equals(appliedMode)) {
			pendingApply = false;
			restore();
			apply(mc.options, mode);
			appliedMode = mode;
		}
	}

	private void apply(Options o, String mode) {
		Snapshot s = new Snapshot();
		s.renderDistance = o.renderDistance().get();
		s.simulationDistance = o.simulationDistance().get();
		s.particles = o.particles().get();
		s.clouds = o.cloudStatus().get();
		s.ambientOcclusion = o.ambientOcclusion().get();
		s.entityShadows = o.entityShadows().get();
		s.entityDistance = o.entityDistanceScaling().get();
		s.biomeBlend = o.biomeBlendRadius().get();
		s.mipmaps = o.mipmapLevels().get();
		s.vignette = o.vignette().get();
		s.improvedTransparency = o.improvedTransparency().get();
		s.cutoutLeaves = o.cutoutLeaves().get();
		s.weatherRadius = o.weatherRadius().get();
		s.framerateLimit = o.framerateLimit().get();
		s.vsync = o.enableVsync().get();
		this.snapshot = s;

		int rd;
		int sd;
		double ed;
		int blend;
		int mip;
		int weather;
		ParticleStatus particles;
		CloudStatus clouds;
		switch (mode) {
			case "Extreme" -> {
				rd = 6;
				sd = 5;
				ed = 0.5;
				blend = 0;
				mip = 0;
				weather = 3;
				particles = ParticleStatus.MINIMAL;
				clouds = CloudStatus.OFF;
			}
			case "Aggressive" -> {
				rd = 8;
				sd = 6;
				ed = 0.5;
				blend = 0;
				mip = 0;
				weather = 4;
				particles = ParticleStatus.MINIMAL;
				clouds = CloudStatus.OFF;
			}
			default -> {
				rd = 12;
				sd = 8;
				ed = 0.75;
				blend = 1;
				mip = 2;
				weather = 5;
				particles = ParticleStatus.DECREASED;
				clouds = CloudStatus.FAST;
			}
		}

		o.renderDistance().set(Math.max(2, Math.min(s.renderDistance, rd)));
		o.simulationDistance().set(Math.max(5, Math.min(s.simulationDistance, sd)));
		o.entityDistanceScaling().set(Math.max(0.5, Math.min(s.entityDistance, ed)));
		o.biomeBlendRadius().set(Math.min(s.biomeBlend, blend));
		o.mipmapLevels().set(Math.min(s.mipmaps, mip));
		o.weatherRadius().set(Math.max(3, Math.min(s.weatherRadius, weather)));
		o.particles().set(worse(s.particles, particles));
		o.cloudStatus().set(clouds.ordinal() < s.clouds.ordinal() ? clouds : s.clouds);
		o.ambientOcclusion().set(false);
		o.entityShadows().set(false);
		o.vignette().set(false);
		o.improvedTransparency().set(false);
		o.cutoutLeaves().set(false);
		if (unlimitedFpsSetting.getValue()) {
			o.framerateLimit().set(260);
			o.enableVsync().set(false);
		}
	}

	private static ParticleStatus worse(ParticleStatus current, ParticleStatus wanted) {
		return wanted.ordinal() > current.ordinal() ? wanted : current;
	}

	private void restore() {
		Minecraft mc = Minecraft.getInstance();
		Snapshot s = snapshot;
		snapshot = null;
		appliedMode = null;
		if (s == null || mc == null || mc.options == null) {
			return;
		}
		Options o = mc.options;
		o.renderDistance().set(s.renderDistance);
		o.simulationDistance().set(s.simulationDistance);
		o.particles().set(s.particles);
		o.cloudStatus().set(s.clouds);
		o.ambientOcclusion().set(s.ambientOcclusion);
		o.entityShadows().set(s.entityShadows);
		o.entityDistanceScaling().set(s.entityDistance);
		o.biomeBlendRadius().set(s.biomeBlend);
		o.mipmapLevels().set(s.mipmaps);
		o.vignette().set(s.vignette);
		o.improvedTransparency().set(s.improvedTransparency);
		o.cutoutLeaves().set(s.cutoutLeaves);
		o.weatherRadius().set(s.weatherRadius);
		o.framerateLimit().set(s.framerateLimit);
		o.enableVsync().set(s.vsync);
	}
}
