package ru.fovard.client.module.impl.visuals;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3fc;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.module.impl.utils.PerformanceModule;
import ru.fovard.client.render.fx.FxPipelines;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.NumberSetting;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

public class DeathEffectsModule extends Module {
	private static final int MAX_PARTICLES = 9000;

	private static DeathEffectsModule instance;

	private final BooleanSetting playersSetting;
	private final BooleanSetting mobsSetting;
	private final BooleanSetting selfSetting;
	private final ModeSetting modeSetting;
	private final NumberSetting durationSetting;
	private final NumberSetting densitySetting;
	private final NumberSetting sizeSetting;
	private final NumberSetting holdSetting;
	private final NumberSetting powerSetting;
	private final ModeSetting colorSetting;
	private final BooleanSetting glowSetting;
	private final BooleanSetting trailsSetting;
	private final BooleanSetting sparklesSetting;
	private final BooleanSetting shockwaveSetting;
	private final BooleanSetting pillarSetting;
	private final BooleanSetting motesSetting;
	private final BooleanSetting wallsSetting;

	private final Random random = new Random();
	private final List<Death> deaths = new ArrayList<>();
	private final Set<Integer> captured = new HashSet<>();

	private record Dot(float x, float y, float z, float vx, float vy, float vz, float heightFrac, float phase, float size) {
	}

	private record Death(List<Dot> dots, List<Dot> motes, Vec3 origin, float height, float width, long born, int id) {
	}

	public DeathEffectsModule() {
		super("Death Animation", "Красивые частицы на месте смерти игроков и мобов", Category.VISUALS);
		instance = this;
		this.playersSetting = addSetting(new BooleanSetting("Players", true));
		this.mobsSetting = addSetting(new BooleanSetting("Mobs", true));
		this.selfSetting = addSetting(new BooleanSetting("Self", false));
		this.modeSetting = addSetting(new ModeSetting("Mode", "Распад", "Распад", "Растворение", "Взрыв", "Душа", "Пепел"));
		this.durationSetting = addSetting(new NumberSetting("Duration", 2600, 800, 6000, 50, "ms"));
		this.densitySetting = addSetting(new NumberSetting("Density", 1.0, 0.3, 3.0, 0.05, ""));
		this.sizeSetting = addSetting(new NumberSetting("Size", 1.0, 0.4, 3.0, 0.05, ""));
		this.holdSetting = addSetting(new NumberSetting("Hold", 0.15, 0.0, 0.6, 0.01, ""));
		this.powerSetting = addSetting(new NumberSetting("Power", 1.0, 0.2, 3.0, 0.05, ""));
		this.colorSetting = addSetting(new ModeSetting("Color", "Gradient", "Gradient", "Rainbow", "Fire", "Aurora", "Sunset", "Cyan", "Gold", "Red", "White"));
		this.glowSetting = addSetting(new BooleanSetting("Glow", true));
		this.trailsSetting = addSetting(new BooleanSetting("Trails", true));
		this.sparklesSetting = addSetting(new BooleanSetting("Sparkles", true));
		this.shockwaveSetting = addSetting(new BooleanSetting("Shockwave", true));
		this.pillarSetting = addSetting(new BooleanSetting("Light Pillar", true));
		this.motesSetting = addSetting(new BooleanSetting("Motes", true));
		this.wallsSetting = addSetting(new BooleanSetting("Through Walls", false));
	}

	@Override
	protected void onDisable() {
		deaths.clear();
		captured.clear();
	}

	public static void render(PoseStack matrices) {
		if (instance == null || !instance.isEnabled()) {
			return;
		}
		instance.renderInternal(matrices);
	}

	private boolean wanted(Minecraft mc, LivingEntity e) {
		if (e instanceof ArmorStand) {
			return false;
		}
		if (e == mc.player) {
			return selfSetting.getValue();
		}
		return e instanceof Player ? playersSetting.getValue() : mobsSetting.getValue();
	}

	private void scan(Minecraft mc, float partial) {
		captured.removeIf(id -> {
			Entity e = mc.level.getEntity(id);
			return !(e instanceof LivingEntity le) || !le.isDeadOrDying();
		});
		for (Entity entity : mc.level.entitiesForRendering()) {
			if (!(entity instanceof LivingEntity le) || !le.isDeadOrDying() || captured.contains(le.getId())) {
				continue;
			}
			captured.add(le.getId());
			if (!wanted(mc, le) || le.deathTime > 3) {
				continue;
			}
			spawn(le, partial);
		}
	}

	private void spawn(LivingEntity entity, float partial) {
		Vec3 origin = entity.getPosition(partial);
		float height = Math.max(0.3f, entity.getBbHeight());
		float width = Math.max(0.2f, entity.getBbWidth());
		float volume = width * width * height;
		float quality = PerformanceModule.qualityScale();
		int n = Math.max(60, Math.min(2400, Math.round(720f * quality * (float) densitySetting.getValue()
				* (float) Math.pow(volume, 2.0 / 3.0))));
		List<Dot> dots = new ArrayList<>(n);
		for (int i = 0; i < n; i++) {
			float y = random.nextFloat() * height;
			float hf = y / height;
			float profile = 0.55f + 0.45f * (float) Math.sin(Math.PI * Math.min(1f, hf * 0.9f + 0.05f));
			float ang = random.nextFloat() * 6.2831855f;
			float rad = width * 0.5f * profile * (random.nextFloat() < 0.6f ? 1f : (float) Math.sqrt(random.nextFloat()));
			float px = (float) Math.cos(ang) * rad;
			float pz = (float) Math.sin(ang) * rad;

			float ox = px, oy = y - height * 0.5f, oz = pz;
			float len = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
			if (len < 1e-3f) {
				ox = random.nextFloat() - 0.5f;
				oy = 0.2f;
				oz = random.nextFloat() - 0.5f;
				len = (float) Math.sqrt(ox * ox + oy * oy + oz * oz);
			}
			ox /= len;
			oy /= len;
			oz /= len;
			dots.add(new Dot(px, y, pz,
					ox + (random.nextFloat() - 0.5f) * 0.6f,
					oy + (random.nextFloat() - 0.5f) * 0.6f,
					oz + (random.nextFloat() - 0.5f) * 0.6f,
					hf, random.nextFloat(), 0.7f + random.nextFloat() * 0.6f));
		}

		List<Dot> motes = new ArrayList<>();
		if (motesSetting.getValue() && quality >= 0.5f) {
			int mc = Math.max(20, n / 4);
			for (int i = 0; i < mc; i++) {
				float ang = random.nextFloat() * 6.2831855f;
				float rad = width * (0.4f + random.nextFloat() * 1.1f);
				float y = random.nextFloat() * height * 1.2f;
				motes.add(new Dot((float) Math.cos(ang) * rad, y, (float) Math.sin(ang) * rad,
						(random.nextFloat() - 0.5f) * 0.3f, 0.25f + random.nextFloat() * 0.55f, (random.nextFloat() - 0.5f) * 0.3f,
						y / (height * 1.2f), random.nextFloat(), 0.6f + random.nextFloat() * 0.8f));
			}
		}

		deaths.add(new Death(dots, motes, origin, height, width, System.currentTimeMillis(), entity.getId()));
		int total = 0;
		for (Death d : deaths) {
			total += d.dots().size() + d.motes().size();
		}
		while (total > MAX_PARTICLES && deaths.size() > 1) {
			Death old = deaths.remove(0);
			total -= old.dots().size() + old.motes().size();
		}
	}

	private int colorAt(float heightFrac, float phase, float t, int id) {
		String mode = modeSetting.getMode();
		return switch (colorSetting.getMode()) {
			case "Rainbow" -> hsv((heightFrac * 0.5f + id * 0.13f + t * 0.25f) % 1f);
			case "Fire" -> lerpRgb(0xFFE38A, 0xFF3A18, Math.min(1f, heightFrac * 0.6f + phase * 0.4f + t * 0.25f));
			case "Aurora" -> lerpRgb(0x3CFFD2, 0xA05AFF, Math.min(1f, heightFrac * 0.7f + phase * 0.3f));
			case "Sunset" -> lerpRgb(0xFFD36B, 0xFF4F9A, Math.min(1f, heightFrac * 0.6f + phase * 0.4f));
			case "Cyan" -> lerpRgb(0x7CF3FF, 0x2C9BFF, phase);
			case "Gold" -> lerpRgb(0xFFE9A0, 0xFFB52E, phase);
			case "Red" -> lerpRgb(0xFF8A8A, 0xFF2A2A, phase);
			case "White" -> 0xFFFFFF;
			default -> mode.equals("Пепел")
					? lerpRgb(0xFFC27A, 0xFF6A2A, Math.min(1f, phase * 0.7f + t * 0.4f))
					: mode.equals("Душа")
					? lerpRgb(0x7CF6FF, 0xB48CFF, Math.min(1f, heightFrac * 0.8f + phase * 0.2f))
					: lerpRgb(0xFF5AA8, 0x7A5CFF, Math.min(1f, heightFrac * 0.8f + phase * 0.2f + t * 0.3f));
		};
	}

	private static int hsv(float h) {
		return java.awt.Color.HSBtoRGB(h, 0.7f, 1.0f) & 0xFFFFFF;
	}

	private static int lerpRgb(int a, int b, float t) {
		t = Math.max(0f, Math.min(1f, t));
		int r = (int) (((a >> 16) & 0xFF) + (((b >> 16) & 0xFF) - ((a >> 16) & 0xFF)) * t);
		int g = (int) (((a >> 8) & 0xFF) + (((b >> 8) & 0xFF) - ((a >> 8) & 0xFF)) * t);
		int bl = (int) ((a & 0xFF) + ((b & 0xFF) - (a & 0xFF)) * t);
		return (r << 16) | (g << 8) | bl;
	}

	private static float smooth(float e0, float e1, float x) {
		float t = Math.max(0f, Math.min(1f, (x - e0) / (e1 - e0)));
		return t * t * (3f - 2f * t);
	}

	private static float hash(int i) {
		double x = Math.sin(i * 12.9898) * 43758.5453;
		return (float) (x - Math.floor(x));
	}

	private void position(String m, Dot dot, Death d, float sec, float lt, float k, float[] out) {
		switch (m) {
			case "Растворение" -> {
				float drift = sec * sec * 0.9f;
				float wob = (float) Math.sin(sec * 3f + dot.phase() * 12f) * 0.25f * lt;
				out[0] = dot.x() + dot.vx() * sec * 0.25f * k + wob;
				out[1] = dot.y() + drift * k + sec * 0.4f;
				out[2] = dot.z() + dot.vz() * sec * 0.25f * k + wob * 0.6f;
			}
			case "Взрыв" -> {
				float speed = 4.5f * k;
				float y = dot.y() + (dot.vy() * speed + 2.5f) * sec - 9.8f * sec * sec * 0.5f;
				out[0] = dot.x() + dot.vx() * speed * sec;
				out[1] = Math.max(0.02f, y);
				out[2] = dot.z() + dot.vz() * speed * sec;
			}
			case "Душа" -> {
				float eased = 1f - (float) Math.pow(1f - lt, 2);
				float ang = eased * 6.5f + dot.phase() * 6.283f;
				float r = (0.15f + 0.35f * (1f - dot.heightFrac())) * (1f - eased * 0.6f) * k;
				float cx = dot.x() * (1f - eased);
				float cz = dot.z() * (1f - eased);
				out[0] = cx + (float) Math.cos(ang) * r * eased;
				out[1] = dot.y() + eased * 2.8f * k + dot.heightFrac() * eased;
				out[2] = cz + (float) Math.sin(ang) * r * eased;
			}
			case "Пепел" -> {
				float fall = Math.min(dot.y(), 0.5f * 9.8f * sec * sec * (0.4f + dot.phase() * 0.6f));
				float spread = Math.min(1f, fall / Math.max(0.1f, d.height())) * 0.5f;
				float sway = (float) Math.sin(sec * 2.2f + dot.phase() * 8f) * 0.06f;
				out[0] = dot.x() + dot.vx() * spread + sway;
				out[1] = Math.max(0.02f, dot.y() - fall);
				out[2] = dot.z() + dot.vz() * spread - sway;
			}
			default -> {
				float travel = (1f - (float) Math.exp(-sec * 1.6f)) * 1.4f * k;
				float rise = sec * 0.35f;
				float swirl = (float) Math.sin(sec * 2.5f + dot.phase() * 9f) * 0.12f * lt;
				out[0] = dot.x() + dot.vx() * travel + swirl;
				out[1] = dot.y() + dot.vy() * travel * 0.6f + rise;
				out[2] = dot.z() + dot.vz() * travel - swirl;
			}
		}
	}

	private void renderInternal(PoseStack matrices) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || !FxPipelines.isReady()) {
			return;
		}
		float partial = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		scan(mc, partial);

		long now = System.currentTimeMillis();
		float dur = (float) durationSetting.getValue();
		deaths.removeIf(d -> now - d.born() > dur);
		if (deaths.isEmpty()) {
			return;
		}

		Camera camera = mc.gameRenderer.getMainCamera();
		Vec3 cam = camera.position();
		Vector3fc left = camera.leftVector();
		Vector3fc up = camera.upVector();
		Vector3fc fwd = camera.forwardVector();
		Matrix4f pose = matrices.last().pose();

		String m = modeSetting.getMode();
		float k = (float) powerSetting.getValue();
		float holdFrac = (float) holdSetting.getValue();
		float baseSize = 0.028f * (float) sizeSetting.getValue();
		boolean glow = glowSetting.getValue();
		boolean lowQ = PerformanceModule.qualityScale() < 0.5f;
		boolean trails = trailsSetting.getValue() && !lowQ;
		boolean sparkles = sparklesSetting.getValue() && !lowQ;
		boolean shock = shockwaveSetting.getValue();
		boolean pillar = pillarSetting.getValue();
		float totalSec = dur / 1000f;
		float[] p = new float[3];
		float[] q = new float[3];

		BufferBuilder b = FxPipelines.beginQuads();
		for (Death d : deaths) {
			float t = Math.min(1f, (now - d.born()) / dur);
			Vec3 off = d.origin().subtract(cam);
			float ox = (float) off.x, oy = (float) off.y, oz = (float) off.z;
			float h = d.height();
			int accent = colorAt(0.5f, 0.5f, t, d.id());
			int accentHot = lerpRgb(accent, 0xFFFFFF, 0.55f);

			// мягкое свечение на земле
			if (t < 0.65f) {
				float a = (1f - smooth(0f, 0.65f, t));
				discFlat(b, pose, ox, oy + 0.03f, oz, h * (0.55f + 0.5f * smooth(0f, 0.4f, t)), 28,
						argb(accent, a * 0.30f), argb(accent, 0f));
			}
			// световой столб
			if (pillar && t < 0.6f) {
				float grow = smooth(0f, 0.18f, t);
				float a = (1f - smooth(0.12f, 0.6f, t)) * 0.55f;
				float top = h * (0.6f + 1.9f * grow) * (0.8f + 0.2f * k);
				float w = d.width() * (0.55f - 0.3f * smooth(0.15f, 0.6f, t));
				pillarPlane(b, pose, ox, oy, oz, 1f, 0f, w, top, argb(accentHot, a), argb(accent, 0f));
				pillarPlane(b, pose, ox, oy, oz, 0f, 1f, w, top, argb(accentHot, a), argb(accent, 0f));
			}
			// вспышка
			if (t < 0.2f) {
				float f = t / 0.2f;
				float a = (1f - f) * (1f - f);
				float r = h * (0.35f + 1.4f * f);
				disc(b, pose, left, up, ox, oy + h * 0.5f, oz, r, 18, argb(accentHot, a * 0.6f), argb(accent, 0f));
				disc(b, pose, left, up, ox, oy + h * 0.5f, oz, r * 0.4f, 12, argb(0xFFFFFF, a * 0.8f), argb(accentHot, 0f));
			}
			// звёздный взрыв лучами
			if ((m.equals("Взрыв") || m.equals("Распад")) && t < 0.26f) {
				float f = t / 0.26f;
				float a = (1f - f) * (1f - f) * 0.85f;
				int rays = m.equals("Взрыв") ? 22 : 12;
				for (int i = 0; i < rays; i++) {
					float ang = (float) (i * 2.0 * Math.PI / rays) + (hash(i + d.id()) - 0.5f) * 0.5f;
					float lenR = h * (0.5f + 1.7f * f) * (0.55f + 0.45f * hash(i * 3 + 1)) * (0.8f + 0.2f * k);
					ray(b, pose, left, up, ox, oy + h * 0.5f, oz, ang, lenR * 0.12f, lenR,
							h * 0.045f * (1f - f), argb(accentHot, a), argb(accent, 0f));
				}
			}
			// кольца по земле
			if (shock) {
				for (int w = 0; w < 2; w++) {
					float tt = (t - w * 0.10f) / 0.5f;
					if (tt <= 0f || tt >= 1f) {
						continue;
					}
					float ease = 1f - (float) Math.pow(1f - tt, 3);
					float radius = (0.3f + h * 1.3f * ease) * (0.8f + 0.2f * k);
					float a = (float) Math.pow(1f - tt, 1.6) * 0.8f;
					ring(b, pose, ox, oy + 0.04f, oz, radius, 0.05f + 0.10f * (1f - tt), 56,
							argb(lerpRgb(accent, 0xFFFFFF, 0.3f), a));
				}
			}
			// орб души
			if (m.equals("Душа") && t < 0.95f) {
				float e = smooth(0f, 0.9f, t);
				float a = 1f - smooth(0.6f, 0.95f, t);
				float r = 0.16f + 0.08f * h;
				for (int j = 0; j < 9; j++) {
					float tj = t - j * 0.014f;
					if (tj < 0f) {
						continue;
					}
					float ej = smooth(0f, 0.9f, tj);
					float cy = oy + h * 0.55f + ej * 3.0f * k;
					float fa = a * (1f - j / 9f);
					disc(b, pose, left, up, ox + (float) Math.sin(tj * 9f) * 0.06f * ej, cy, oz + (float) Math.cos(tj * 9f) * 0.06f * ej,
							r * (1.5f - j * 0.08f), 12, argb(accentHot, fa * 0.45f), argb(accent, 0f));
				}
				float cy = oy + h * 0.55f + e * 3.0f * k;
				float pulse = 1f + 0.12f * (float) Math.sin(now * 0.012);
				disc(b, pose, left, up, ox, cy, oz, r * 3.6f * pulse, 18, argb(accent, a * 0.22f), argb(accent, 0f));
				disc(b, pose, left, up, ox, cy, oz, r * 1.7f * pulse, 14, argb(accentHot, a * 0.5f), argb(accent, 0f));
				disc(b, pose, left, up, ox, cy, oz, r * 0.7f, 10, argb(0xFFFFFF, a * 0.95f), argb(accentHot, 0f));
			}

			// основные частицы
			for (Dot dot : d.dots()) {
				float start = m.equals("Растворение")
						? holdFrac + dot.heightFrac() * 0.45f + dot.phase() * 0.08f
						: holdFrac * (0.6f + dot.phase() * 0.4f);
				float span = Math.max(0.2f, totalSec * (1f - start));
				float lt = Math.max(0f, (t - start) / Math.max(0.05f, 1f - start));
				position(m, dot, d, lt * span, lt, k, p);
				float alpha = t < start ? 1f : (float) Math.pow(1f - lt, 1.3);
				if (alpha <= 0.01f) {
					continue;
				}
				float twinkle = 0.75f + 0.25f * (float) Math.sin(now * 0.012 + dot.phase() * 40);
				int c = colorAt(dot.heightFrac(), dot.phase(), t, d.id());
				int hot = lerpRgb(c, 0xFFFFFF, 0.25f + 0.35f * (1f - lt));
				float pulseSz = 1f + 0.18f * (float) Math.sin(now * 0.01 + dot.phase() * 30);
				float sz = baseSize * dot.size() * pulseSz * (m.equals("Пепел") ? 1f : 1f + lt * 0.4f);
				float cx = ox + p[0];
				float cy = oy + p[1];
				float cz = oz + p[2];

				if (glow) {
					disc(b, pose, left, up, cx, cy, cz, sz * 3.8f, 5,
							argb(c, alpha * 0.32f * twinkle), argb(c, 0f));
				}
				if (trails && lt > 0.001f) {
					float prev = Math.max(0f, lt - 0.10f / span);
					position(m, dot, d, prev * span, prev, k, q);
					trail(b, pose, fwd, p, q, ox, oy, oz, sz * 0.75f, c, alpha * 0.6f * twinkle);
				}
				quad(b, pose, left, up, cx, cy, cz, sz, argb(hot, alpha * twinkle));
				if (sparkles && dot.phase() > 0.72f) {
					float flick = 0.45f + 0.55f * (float) Math.sin(now * 0.02 + dot.phase() * 90);
					star(b, pose, left, up, cx, cy, cz, sz * 6f, sz * 0.45f,
							argb(lerpRgb(c, 0xFFFFFF, 0.7f), alpha * 0.9f * Math.max(0f, flick)));
				}
			}

			// мелкая пыль, парящая дольше основных частиц
			for (Dot mote : d.motes()) {
				float in = smooth(0.05f, 0.25f, t);
				float out = 1f - smooth(0.55f, 1f, t);
				float a = in * out;
				if (a <= 0.01f) {
					continue;
				}
				float sec = t * totalSec;
				float mx = mote.x() + mote.vx() * sec + (float) Math.sin(sec * 1.6f + mote.phase() * 9f) * 0.10f;
				float my = mote.y() + mote.vy() * sec * (m.equals("Пепел") ? -0.3f : 1f);
				float mz = mote.z() + mote.vz() * sec + (float) Math.cos(sec * 1.4f + mote.phase() * 9f) * 0.10f;
				int c = colorAt(mote.heightFrac(), mote.phase(), t, d.id());
				float tw = 0.5f + 0.5f * (float) Math.sin(now * 0.008 + mote.phase() * 50);
				float sz = baseSize * 0.7f * mote.size();
				disc(b, pose, left, up, ox + mx, oy + Math.max(0.02f, my), oz + mz, sz * 3.2f, 5,
						argb(lerpRgb(c, 0xFFFFFF, 0.5f), a * 0.55f * tw), argb(c, 0f));
			}
		}
		MeshData built = b.build();
		if (built != null) {
			FxPipelines.drawAdditive(built, wallsSetting.getValue());
		}
	}

	private static int argb(int rgb, float alpha) {
		int a = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
		return (a << 24) | (rgb & 0xFFFFFF);
	}

	private static void v(BufferBuilder b, Matrix4f pose, float x, float y, float z, int color) {
		b.addVertex(pose, x, y, z).setColor(color);
	}

	private static void quad(BufferBuilder b, Matrix4f pose, Vector3fc left, Vector3fc up,
							 float cx, float cy, float cz, float s, int color) {
		float lx = left.x() * s, ly = left.y() * s, lz = left.z() * s;
		float ux = up.x() * s, uy = up.y() * s, uz = up.z() * s;
		v(b, pose, cx - lx - ux, cy - ly - uy, cz - lz - uz, color);
		v(b, pose, cx + lx - ux, cy + ly - uy, cz + lz - uz, color);
		v(b, pose, cx + lx + ux, cy + ly + uy, cz + lz + uz, color);
		v(b, pose, cx - lx + ux, cy - ly + uy, cz - lz + uz, color);
	}

	private static void disc(BufferBuilder b, Matrix4f pose, Vector3fc left, Vector3fc up,
							 float cx, float cy, float cz, float r, int seg, int centerColor, int edgeColor) {
		for (int i = 0; i < seg; i++) {
			float a0 = (float) (i * 2.0 * Math.PI / seg);
			float a1 = (float) ((i + 1) * 2.0 * Math.PI / seg);
			float c0 = (float) Math.cos(a0) * r, s0 = (float) Math.sin(a0) * r;
			float c1 = (float) Math.cos(a1) * r, s1 = (float) Math.sin(a1) * r;
			v(b, pose, cx, cy, cz, centerColor);
			v(b, pose, cx + left.x() * c0 + up.x() * s0, cy + left.y() * c0 + up.y() * s0, cz + left.z() * c0 + up.z() * s0, edgeColor);
			v(b, pose, cx + left.x() * c1 + up.x() * s1, cy + left.y() * c1 + up.y() * s1, cz + left.z() * c1 + up.z() * s1, edgeColor);
			v(b, pose, cx + left.x() * c1 + up.x() * s1, cy + left.y() * c1 + up.y() * s1, cz + left.z() * c1 + up.z() * s1, edgeColor);
		}
	}

	private static void discFlat(BufferBuilder b, Matrix4f pose, float cx, float cy, float cz,
								 float r, int seg, int centerColor, int edgeColor) {
		for (int i = 0; i < seg; i++) {
			float a0 = (float) (i * 2.0 * Math.PI / seg);
			float a1 = (float) ((i + 1) * 2.0 * Math.PI / seg);
			float x0 = cx + (float) Math.cos(a0) * r, z0 = cz + (float) Math.sin(a0) * r;
			float x1 = cx + (float) Math.cos(a1) * r, z1 = cz + (float) Math.sin(a1) * r;
			v(b, pose, cx, cy, cz, centerColor);
			v(b, pose, x0, cy, z0, edgeColor);
			v(b, pose, x1, cy, z1, edgeColor);
			v(b, pose, x1, cy, z1, edgeColor);
		}
	}

	/** Вертикальная плоскость-столб с мягкими боками и затуханием вверх. */
	private static void pillarPlane(BufferBuilder b, Matrix4f pose, float cx, float cy, float cz,
									float dx, float dz, float halfW, float height, int bottom, int top) {
		int sideBottom = bottom & 0x00FFFFFF;
		int sideTop = top & 0x00FFFFFF;
		float lx = cx - dx * halfW, lz = cz - dz * halfW;
		float rx = cx + dx * halfW, rz = cz + dz * halfW;
		v(b, pose, lx, cy, lz, sideBottom);
		v(b, pose, cx, cy, cz, bottom);
		v(b, pose, cx, cy + height, cz, top);
		v(b, pose, lx, cy + height, lz, sideTop);
		v(b, pose, cx, cy, cz, bottom);
		v(b, pose, rx, cy, rz, sideBottom);
		v(b, pose, rx, cy + height, rz, sideTop);
		v(b, pose, cx, cy + height, cz, top);
	}

	/** Луч-лента от центра: широкая у основания, острая на конце. */
	private static void ray(BufferBuilder b, Matrix4f pose, Vector3fc left, Vector3fc up,
							float cx, float cy, float cz, float ang, float from, float to, float width,
							int near, int far) {
		float dx = left.x() * (float) Math.cos(ang) + up.x() * (float) Math.sin(ang);
		float dy = left.y() * (float) Math.cos(ang) + up.y() * (float) Math.sin(ang);
		float dz = left.z() * (float) Math.cos(ang) + up.z() * (float) Math.sin(ang);
		float nx = -left.x() * (float) Math.sin(ang) + up.x() * (float) Math.cos(ang);
		float ny = -left.y() * (float) Math.sin(ang) + up.y() * (float) Math.cos(ang);
		float nz = -left.z() * (float) Math.sin(ang) + up.z() * (float) Math.cos(ang);
		v(b, pose, cx + dx * from - nx * width, cy + dy * from - ny * width, cz + dz * from - nz * width, near);
		v(b, pose, cx + dx * from + nx * width, cy + dy * from + ny * width, cz + dz * from + nz * width, near);
		v(b, pose, cx + dx * to, cy + dy * to, cz + dz * to, far);
		v(b, pose, cx + dx * to, cy + dy * to, cz + dz * to, far);
	}

	private static void star(BufferBuilder b, Matrix4f pose, Vector3fc left, Vector3fc up,
							 float cx, float cy, float cz, float len, float wid, int color) {
		float lx = left.x(), ly = left.y(), lz = left.z();
		float ux = up.x(), uy = up.y(), uz = up.z();
		int edge = color & 0x00FFFFFF;
		v(b, pose, cx - lx * len, cy - ly * len, cz - lz * len, edge);
		v(b, pose, cx - ux * wid, cy - uy * wid, cz - uz * wid, color);
		v(b, pose, cx + lx * len, cy + ly * len, cz + lz * len, edge);
		v(b, pose, cx + ux * wid, cy + uy * wid, cz + uz * wid, color);
		v(b, pose, cx - ux * len, cy - uy * len, cz - uz * len, edge);
		v(b, pose, cx - lx * wid, cy - ly * wid, cz - lz * wid, color);
		v(b, pose, cx + ux * len, cy + uy * len, cz + uz * len, edge);
		v(b, pose, cx + lx * wid, cy + ly * wid, cz + lz * wid, color);
	}

	private static void trail(BufferBuilder b, Matrix4f pose, Vector3fc fwd, float[] p, float[] q,
							  float ox, float oy, float oz, float width, int rgb, float alpha) {
		float dx = p[0] - q[0], dy = p[1] - q[1], dz = p[2] - q[2];
		float len = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
		if (len < 0.003f) {
			return;
		}
		if (len > 0.9f) {
			float s = 0.9f / len;
			q[0] = p[0] - dx * s;
			q[1] = p[1] - dy * s;
			q[2] = p[2] - dz * s;
			dx *= s;
			dy *= s;
			dz *= s;
		}
		float wx = dy * fwd.z() - dz * fwd.y();
		float wy = dz * fwd.x() - dx * fwd.z();
		float wz = dx * fwd.y() - dy * fwd.x();
		float wl = (float) Math.sqrt(wx * wx + wy * wy + wz * wz);
		if (wl < 1e-5f) {
			return;
		}
		float sc = width / wl;
		wx *= sc;
		wy *= sc;
		wz *= sc;
		int head = argb(rgb, alpha);
		int tail = argb(rgb, 0f);
		v(b, pose, ox + p[0] - wx, oy + p[1] - wy, oz + p[2] - wz, head);
		v(b, pose, ox + p[0] + wx, oy + p[1] + wy, oz + p[2] + wz, head);
		v(b, pose, ox + q[0] + wx, oy + q[1] + wy, oz + q[2] + wz, tail);
		v(b, pose, ox + q[0] - wx, oy + q[1] - wy, oz + q[2] - wz, tail);
	}

	private static void ring(BufferBuilder b, Matrix4f pose, float cx, float cy, float cz,
							 float radius, float thick, int seg, int color) {
		int edge = color & 0x00FFFFFF;
		float rIn = Math.max(0.01f, radius - thick);
		float rOut = radius + thick;
		for (int i = 0; i < seg; i++) {
			float a0 = (float) (i * 2.0 * Math.PI / seg);
			float a1 = (float) ((i + 1) * 2.0 * Math.PI / seg);
			float c0 = (float) Math.cos(a0), s0 = (float) Math.sin(a0);
			float c1 = (float) Math.cos(a1), s1 = (float) Math.sin(a1);
			v(b, pose, cx + c0 * rIn, cy, cz + s0 * rIn, edge);
			v(b, pose, cx + c0 * radius, cy, cz + s0 * radius, color);
			v(b, pose, cx + c1 * radius, cy, cz + s1 * radius, color);
			v(b, pose, cx + c1 * rIn, cy, cz + s1 * rIn, edge);
			v(b, pose, cx + c0 * radius, cy, cz + s0 * radius, color);
			v(b, pose, cx + c0 * rOut, cy, cz + s0 * rOut, edge);
			v(b, pose, cx + c1 * rOut, cy, cz + s1 * rOut, edge);
			v(b, pose, cx + c1 * radius, cy, cz + s1 * radius, color);
		}
	}
}
