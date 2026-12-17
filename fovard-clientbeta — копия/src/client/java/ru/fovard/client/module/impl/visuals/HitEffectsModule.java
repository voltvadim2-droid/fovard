package ru.fovard.client.module.impl.visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.NumberSetting;

import java.util.concurrent.ThreadLocalRandom;

public class HitEffectsModule extends Module {
	private static HitEffectsModule instance;

	private final ModeSetting particleSetting;
	private final NumberSetting amountSetting;
	private final ModeSetting soundSetting;
	private final NumberSetting volumeSetting;

	public HitEffectsModule() {
		super("Hit Effects", "Эффектные частицы и звук при ударе по цели", Category.VISUALS);
		instance = this;
		this.particleSetting = addSetting(new ModeSetting("Particles", "Spark", "Crit", "Spark", "Totem", "Soul", "Heart", "EndRod", "Off"));
		this.amountSetting = addSetting(new NumberSetting("Amount", 12, 4, 28, 2, ""));
		this.soundSetting = addSetting(new ModeSetting("Hit Sound", "Bell", "Off", "Orb", "Bell", "Amethyst", "Pop"));
		this.volumeSetting = addSetting(new NumberSetting("Volume", 0.6, 0.1, 1.0, 0.1, ""));
	}

	public static void onHit(Minecraft mc, Entity target) {
		if (instance == null || !instance.isEnabled() || mc.level == null || target == null) {
			return;
		}

		if (!instance.particleSetting.is("Off")) {
			ParticleOptions type = switch (instance.particleSetting.getMode()) {
				case "Crit" -> ParticleTypes.ENCHANTED_HIT;
				case "Totem" -> ParticleTypes.TOTEM_OF_UNDYING;
				case "Soul" -> ParticleTypes.SOUL_FIRE_FLAME;
				case "Heart" -> ParticleTypes.HEART;
				case "EndRod" -> ParticleTypes.END_ROD;
				default -> ParticleTypes.ELECTRIC_SPARK;
			};

			int count = instance.amountSetting.getIntValue();
			ThreadLocalRandom rng = ThreadLocalRandom.current();
			double baseY = target.getY() + target.getBbHeight() * 0.55;
			for (int i = 0; i < count; i++) {
				double ox = rng.nextDouble(-0.45, 0.45);
				double oy = rng.nextDouble(-0.35, 0.45);
				double oz = rng.nextDouble(-0.45, 0.45);
				double vx = rng.nextDouble(-0.18, 0.18);
				double vy = rng.nextDouble(0.05, 0.28);
				double vz = rng.nextDouble(-0.18, 0.18);
				mc.level.addParticle(type, target.getX() + ox, baseY + oy, target.getZ() + oz, vx, vy, vz);
			}
		}

		if (!instance.soundSetting.is("Off") && mc.getSoundManager() != null) {
			SoundEvent sound = switch (instance.soundSetting.getMode()) {
				case "Orb" -> SoundEvents.EXPERIENCE_ORB_PICKUP;
				case "Amethyst" -> SoundEvents.AMETHYST_BLOCK_CHIME;
				case "Pop" -> SoundEvents.BUBBLE_POP;
				default -> SoundEvents.BELL_BLOCK;
			};
			float vol = (float) instance.volumeSetting.getValue();
			mc.getSoundManager().play(SimpleSoundInstance.forUI(sound, 1.15f, vol));
		}
	}
}
