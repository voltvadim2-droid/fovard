package ru.fovard.client.module.impl.visuals;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.render.fx.FxPipelines;
import ru.fovard.client.render.lightning.LightningLinesPipeline;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.ModeSetting;
import ru.fovard.client.setting.NumberSetting;

/**
 * Крылья за спиной (8 форм) с анимацией взмахов. Порт модуля Wings:
 * геометрия и позы оригинала, заливка без шейдера (обычная).
 */
public class WingsModule extends Module {
	private static WingsModule instance;

	private static final float DEFAULT_SPREAD = 8.0f;
	private static final int DEFAULT_ALPHA = 220;
	private static final float OUTLINE_WIDTH = 3.0f;
	private static final float RIB_WIDTH = 2.0f;

	private static final WingPoint[][] SHAPES = new WingPoint[8][];
	private static final int ANGELIC = 0, DRAGON = 1, BUTTERFLY = 2, PHOENIX = 3,
			CRYSTAL = 4, MECHANICAL = 5, FAIRY = 6, DEMON = 7;

	static {
		SHAPES[ANGELIC] = new WingPoint[]{
				new WingPoint(0.08f, 0.10f, 0.88f),
				new WingPoint(0.28f, 0.34f, 0.78f),
				new WingPoint(0.56f, 0.82f, 0.62f),
				new WingPoint(0.86f, 0.30f, 0.52f),
				new WingPoint(1.14f, 0.46f, 0.40f),
				new WingPoint(1.24f, 0.04f, 0.30f),
				new WingPoint(1.02f, -0.18f, 0.28f),
				new WingPoint(1.18f, -0.64f, 0.22f),
				new WingPoint(0.86f, -0.46f, 0.20f),
				new WingPoint(0.80f, -0.98f, 0.14f),
				new WingPoint(0.54f, -0.74f, 0.16f),
				new WingPoint(0.30f, -1.16f, 0.12f),
				new WingPoint(0.10f, -0.54f, 0.18f)
		};

		SHAPES[DRAGON] = new WingPoint[]{
				new WingPoint(0.10f, 0.12f, 0.90f),
				new WingPoint(0.22f, 0.40f, 0.80f),
				new WingPoint(0.48f, 0.72f, 0.65f),
				new WingPoint(0.80f, 0.60f, 0.55f),
				new WingPoint(1.10f, 0.70f, 0.42f),
				new WingPoint(1.30f, 0.30f, 0.35f),
				new WingPoint(1.20f, -0.10f, 0.30f),
				new WingPoint(1.05f, -0.50f, 0.25f),
				new WingPoint(0.70f, -0.35f, 0.22f),
				new WingPoint(0.50f, -0.70f, 0.18f),
				new WingPoint(0.20f, -0.50f, 0.15f),
				new WingPoint(0.05f, -0.30f, 0.20f)
		};

		SHAPES[BUTTERFLY] = new WingPoint[]{
				new WingPoint(0.12f, 0.15f, 0.92f),
				new WingPoint(0.30f, 0.50f, 0.85f),
				new WingPoint(0.50f, 0.90f, 0.70f),
				new WingPoint(0.70f, 0.80f, 0.60f),
				new WingPoint(0.85f, 0.55f, 0.50f),
				new WingPoint(0.75f, 0.20f, 0.45f),
				new WingPoint(0.55f, -0.15f, 0.40f),
				new WingPoint(0.40f, -0.60f, 0.30f),
				new WingPoint(0.25f, -0.85f, 0.20f),
				new WingPoint(0.12f, -0.65f, 0.25f),
				new WingPoint(0.06f, -0.35f, 0.30f)
		};

		SHAPES[PHOENIX] = new WingPoint[]{
				new WingPoint(0.10f, 0.14f, 0.90f),
				new WingPoint(0.25f, 0.45f, 0.82f),
				new WingPoint(0.52f, 0.78f, 0.68f),
				new WingPoint(0.82f, 0.50f, 0.55f),
				new WingPoint(1.15f, 0.55f, 0.42f),
				new WingPoint(1.28f, 0.15f, 0.32f),
				new WingPoint(1.20f, -0.25f, 0.28f),
				new WingPoint(1.10f, -0.55f, 0.24f),
				new WingPoint(1.25f, -0.85f, 0.18f),
				new WingPoint(0.90f, -0.65f, 0.16f),
				new WingPoint(0.60f, -0.90f, 0.14f),
				new WingPoint(0.30f, -0.70f, 0.12f),
				new WingPoint(0.08f, -0.40f, 0.16f)
		};

		SHAPES[CRYSTAL] = new WingPoint[]{
				new WingPoint(0.15f, 0.10f, 0.85f),
				new WingPoint(0.40f, 0.35f, 0.75f),
				new WingPoint(0.70f, 0.60f, 0.60f),
				new WingPoint(1.00f, 0.40f, 0.50f),
				new WingPoint(0.85f, 0.10f, 0.45f),
				new WingPoint(1.10f, -0.15f, 0.35f),
				new WingPoint(0.90f, -0.45f, 0.30f),
				new WingPoint(0.65f, -0.30f, 0.25f),
				new WingPoint(0.45f, -0.60f, 0.20f),
				new WingPoint(0.20f, -0.40f, 0.22f),
				new WingPoint(0.08f, -0.15f, 0.30f)
		};

		SHAPES[MECHANICAL] = new WingPoint[]{
				new WingPoint(0.08f, 0.08f, 0.90f),
				new WingPoint(0.20f, 0.25f, 0.82f),
				new WingPoint(0.45f, 0.40f, 0.70f),
				new WingPoint(0.70f, 0.35f, 0.58f),
				new WingPoint(0.95f, 0.25f, 0.48f),
				new WingPoint(0.90f, 0.00f, 0.40f),
				new WingPoint(1.10f, -0.15f, 0.32f),
				new WingPoint(0.80f, -0.30f, 0.28f),
				new WingPoint(0.55f, -0.20f, 0.25f),
				new WingPoint(0.40f, -0.45f, 0.20f),
				new WingPoint(0.15f, -0.30f, 0.22f),
				new WingPoint(0.05f, -0.10f, 0.28f)
		};

		SHAPES[FAIRY] = new WingPoint[]{
				new WingPoint(0.10f, 0.12f, 0.90f),
				new WingPoint(0.25f, 0.38f, 0.82f),
				new WingPoint(0.42f, 0.65f, 0.68f),
				new WingPoint(0.55f, 0.70f, 0.58f),
				new WingPoint(0.60f, 0.45f, 0.50f),
				new WingPoint(0.50f, 0.15f, 0.42f),
				new WingPoint(0.38f, -0.10f, 0.35f),
				new WingPoint(0.30f, -0.35f, 0.28f),
				new WingPoint(0.18f, -0.45f, 0.22f),
				new WingPoint(0.08f, -0.25f, 0.26f)
		};

		SHAPES[DEMON] = new WingPoint[]{
				new WingPoint(0.10f, 0.12f, 0.88f),
				new WingPoint(0.25f, 0.38f, 0.80f),
				new WingPoint(0.55f, 0.65f, 0.65f),
				new WingPoint(0.85f, 0.50f, 0.52f),
				new WingPoint(1.15f, 0.55f, 0.40f),
				new WingPoint(1.25f, 0.20f, 0.32f),
				new WingPoint(1.10f, -0.10f, 0.28f),
				new WingPoint(1.30f, -0.45f, 0.22f),
				new WingPoint(1.15f, -0.70f, 0.18f),
				new WingPoint(0.85f, -0.55f, 0.16f),
				new WingPoint(0.55f, -0.85f, 0.14f),
				new WingPoint(0.25f, -0.65f, 0.12f),
				new WingPoint(0.08f, -0.35f, 0.18f)
		};
	}

	private static final int[] RIBS_DEFAULT = {2, 4, 7, 9, 11};
	private static final int[] RIBS_SMALL = {2, 4, 6, 8};

	private final ModeSetting wingType;
	private final ModeSetting colorSetting;
	private final BooleanSetting selfSetting;
	private final BooleanSetting playersSetting;
	private final NumberSetting scaleSetting;
	private final BooleanSetting flappingSetting;
	private final NumberSetting flapStrengthSetting;
	private final NumberSetting flapSpeedSetting;
	private final BooleanSetting throughWallsSetting;

	private float selfBodyYaw;
	private boolean selfBodyYawInitialized;

	public WingsModule() {
		super("Wings", "Крылья за спиной: 8 форм, взмахи, свечение", Category.VISUALS);
		instance = this;
		this.wingType = addSetting(new ModeSetting("Wing Type", "Angelic", "Angelic", "Dragon", "Butterfly", "Phoenix", "Crystal", "Mechanical", "Fairy", "Demon"));
		this.colorSetting = addSetting(new ModeSetting("Color", "White", "White", "Cyan", "Pink", "Gold", "Red", "Purple", "Green", "Rainbow"));
		this.selfSetting = addSetting(new BooleanSetting("Self", true));
		this.playersSetting = addSetting(new BooleanSetting("Players", false));
		this.scaleSetting = addSetting(new NumberSetting("Scale", 1.0, 0.3, 3.0, 0.1, ""));
		this.flappingSetting = addSetting(new BooleanSetting("Flapping", true));
		this.flapStrengthSetting = addSetting(new NumberSetting("Flap Strength", 30.0, 5.0, 60.0, 1.0, ""));
		this.flapSpeedSetting = addSetting(new NumberSetting("Flap Speed", 3.0, 0.5, 8.0, 0.5, ""));
		this.throughWallsSetting = addSetting(new BooleanSetting("Through Walls", false));
		flapStrengthSetting.visibleWhen(() -> flappingSetting.getValue());
		flapSpeedSetting.visibleWhen(() -> flappingSetting.getValue());
	}

	@Override
	protected void onDisable() {
		selfBodyYawInitialized = false;
	}

	public static void render(PoseStack stack) {
		if (instance == null || !instance.isEnabled()) {
			return;
		}
		instance.renderInternal(stack);
	}

	private WingPoint[] currentShape() {
		return switch (wingType.getMode()) {
			case "Dragon" -> SHAPES[DRAGON];
			case "Butterfly" -> SHAPES[BUTTERFLY];
			case "Phoenix" -> SHAPES[PHOENIX];
			case "Crystal" -> SHAPES[CRYSTAL];
			case "Mechanical" -> SHAPES[MECHANICAL];
			case "Fairy" -> SHAPES[FAIRY];
			case "Demon" -> SHAPES[DEMON];
			default -> SHAPES[ANGELIC];
		};
	}

	private int baseColor(float time) {
		int rgb = switch (colorSetting.getMode()) {
			case "Rainbow" -> java.awt.Color.HSBtoRGB((time * 0.004f) % 1f, 0.6f, 1f) & 0xFFFFFF;
			case "Cyan" -> 0x50DCFF;
			case "Pink" -> 0xFF6EC8;
			case "Gold" -> 0xFFD25A;
			case "Red" -> 0xFF4646;
			case "Purple" -> 0xA06EFF;
			case "Green" -> 0x64F096;
			default -> 0xFFFFFF;
		};
		return (DEFAULT_ALPHA << 24) | rgb;
	}


	private void renderInternal(PoseStack stack) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || mc.gameRenderer == null || !FxPipelines.isReady()
				|| !LightningLinesPipeline.isReady()) {
			return;
		}
		float tickDelta = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 camera = mc.gameRenderer.getMainCamera().position();
		boolean walls = throughWallsSetting.getValue();

		// Tesselator один на всех: слои строим и рисуем строго по очереди.
		for (int pass = 0; pass < 3; pass++) {
			BufferBuilder buffer = pass == 2 ? LightningLinesPipeline.beginLines() : FxPipelines.beginQuads();
			boolean any = false;

			if (selfSetting.getValue() && !mc.options.getCameraType().isFirstPerson()
					&& mc.player.isAlive() && !hasElytra(mc.player)) {
				any |= renderWings(stack, mc.player, tickDelta, camera, buffer, pass);
			}
			if (playersSetting.getValue()) {
				for (Player player : mc.level.players()) {
					if (player == mc.player || !player.isAlive() || hasElytra(player)) {
						continue;
					}
					any |= renderWings(stack, player, tickDelta, camera, buffer, pass);
				}
			}

			MeshData mesh = buffer.build();
			if (mesh == null) {
				continue;
			}
			if (!any) {
				mesh.close();
				continue;
			}
			if (pass == 0) {
				FxPipelines.drawAdditive(mesh, walls);
			} else if (pass == 1) {
				FxPipelines.drawTranslucent(mesh, walls);
			} else if (walls) {
				LightningLinesPipeline.drawLinesNoDepth(mesh);
			} else {
				LightningLinesPipeline.drawLines(mesh);
			}
		}
	}

	private boolean renderWings(PoseStack stack, Player player, float tickDelta, Vec3 camera,
								BufferBuilder buffer, int pass) {
		WingPose pose = resolvePose(player, tickDelta);
		if (pose == null) {
			return false;
		}

		double x = Mth.lerp(tickDelta, player.xo, player.getX()) - camera.x;
		double y = Mth.lerp(tickDelta, player.yo, player.getY()) - camera.y;
		double z = Mth.lerp(tickDelta, player.zo, player.getZ()) - camera.z;

		float bodyYaw = resolveBodyYaw(player, tickDelta);
		float move = Mth.clamp((float) player.getDeltaMovement().horizontalDistance() * 10f, 0f, 1f);

		float flap = 0f;
		if (flappingSetting.getValue()) {
			float speedMul = (float) flapSpeedSetting.getValue() / 3.0f;
			float ampMul = (float) flapStrengthSetting.getValue() / 30.0f;
			flap = (float) Math.sin((player.tickCount + tickDelta) * pose.flapSpeed * speedMul) * pose.flapAmplitude * ampMul;
		}
		float open = (DEFAULT_SPREAD + flap + move * pose.motionSpreadBoost) * pose.openMultiplier;
		float ws = (float) scaleSetting.getValue() * pose.scaleMultiplier;

		WingPoint[] shape = currentShape();
		int[] ribIndices = shape.length <= 10 ? RIBS_SMALL : RIBS_DEFAULT;

		float time = player.tickCount + tickDelta;
		int base = baseColor(time);
		int tip = shiftHue(base, 0.09f);
		float pulse = 0.85f + 0.15f * (float) Math.sin(time * 0.12f);
		int glowColor = interpolateColor(base, 0xFFFFFFFF, 0.28f);
		int coreColor = interpolateColor(base, 0xFFFFFFFF, 0.55f);

		stack.pushPose();
		stack.translate(x, y, z);
		stack.mulPose(Axis.YP.rotationDegrees(180f - bodyYaw));
		if (pose.preTranslateY != 0f || pose.preTranslateZ != 0f) {
			stack.translate(0f, pose.preTranslateY, pose.preTranslateZ);
		}
		if (pose.pitchRotation != 0f) {
			stack.mulPose(Axis.XP.rotationDegrees(pose.pitchRotation));
		}
		if (pose.rollRotation != 0f) {
			stack.mulPose(Axis.ZP.rotationDegrees(pose.rollRotation));
		}
		stack.translate(0f, pose.anchorY, pose.anchorZ);
		stack.scale(ws, ws, ws);

		for (float side : new float[]{-1f, 1f}) {
			stack.pushPose();
			stack.translate(side * pose.sideOffset, pose.sideYOffset, pose.sideZOffset);
			stack.mulPose(Axis.YP.rotationDegrees(side * open));
			stack.mulPose(Axis.ZP.rotationDegrees(side * pose.sideRoll));
			stack.mulPose(Axis.XP.rotationDegrees(pose.sidePitch));
			PoseStack.Pose entry = stack.last();

			if (pass == 0) {
				layer(buffer, entry, side, 1.30f, setAlpha(glowColor, (int) (DEFAULT_ALPHA * 0.20f * pulse)), setAlpha(tip, 0), shape);
				layer(buffer, entry, side, 1.12f, setAlpha(glowColor, (int) (DEFAULT_ALPHA * 0.16f * pulse)), setAlpha(tip, 0), shape);
				layer(buffer, entry, side, 0.84f, setAlpha(coreColor, (int) (DEFAULT_ALPHA * 0.26f * pulse)), setAlpha(coreColor, 0), shape);
			} else if (pass == 1) {
				layer(buffer, entry, side, 1.0f, setAlpha(base, DEFAULT_ALPHA), setAlpha(tip, 40), shape);
			} else {
				outline(buffer, entry, side, setAlpha(tip, (int) (DEFAULT_ALPHA * 0.75f)), shape);
				ribs(buffer, entry, side, 0.96f, setAlpha(glowColor, (int) (DEFAULT_ALPHA * 0.20f)), shape, ribIndices);
			}

			stack.popPose();
		}
		stack.popPose();
		return true;
	}

	/** Веер треугольников от корня (треугольник = квад с повторной вершиной). */
	private static void layer(BufferBuilder b, PoseStack.Pose entry, float side, float scale,
							  int rootColor, int edgeColor, WingPoint[] shape) {
		for (int i = 0; i < shape.length; i++) {
			WingPoint cur = shape[i];
			WingPoint next = shape[(i + 1) % shape.length];
			int cc = applyPointAlpha(edgeColor, cur.alphaMul);
			int nc = applyPointAlpha(edgeColor, next.alphaMul);
			b.addVertex(entry, 0f, 0f, 0f).setColor(rootColor);
			b.addVertex(entry, side * cur.x * scale, cur.y * scale, 0f).setColor(cc);
			b.addVertex(entry, side * next.x * scale, next.y * scale, 0f).setColor(nc);
			b.addVertex(entry, side * next.x * scale, next.y * scale, 0f).setColor(nc);
		}
	}

	private static void outline(BufferBuilder b, PoseStack.Pose entry, float side, int color, WingPoint[] shape) {
		for (int i = 0; i < shape.length; i++) {
			WingPoint cur = shape[i];
			WingPoint next = shape[(i + 1) % shape.length];
			line(b, entry, side * cur.x, cur.y, side * next.x, next.y, color, color, OUTLINE_WIDTH);
		}
	}

	private static void ribs(BufferBuilder b, PoseStack.Pose entry, float side, float scale, int color,
							 WingPoint[] shape, int[] ribIndices) {
		for (int idx : ribIndices) {
			if (idx >= shape.length) {
				continue;
			}
			WingPoint p = shape[idx];
			int rootCol = setAlpha(color, Math.max(8, (int) (alpha(color) * 0.75f)));
			line(b, entry, 0f, 0f, side * p.x * scale, p.y * scale, rootCol, applyPointAlpha(color, p.alphaMul), RIB_WIDTH);
		}
	}

	private static void line(BufferBuilder b, PoseStack.Pose entry, float x1, float y1, float x2, float y2,
							 int c1, int c2, float width) {
		float dx = x2 - x1;
		float dy = y2 - y1;
		float len = (float) Math.sqrt(dx * dx + dy * dy);
		if (len < 1e-5f) {
			return;
		}
		float nx = dx / len;
		float ny = dy / len;
		b.addVertex(entry, x1, y1, 0f).setColor(c1).setNormal(entry, nx, ny, 0f).setLineWidth(width);
		b.addVertex(entry, x2, y2, 0f).setColor(c2).setNormal(entry, nx, ny, 0f).setLineWidth(width);
	}

	private static int applyPointAlpha(int color, float multiplier) {
		return setAlpha(color, Math.max(0, Math.min(255, (int) (alpha(color) * multiplier))));
	}

	private static int setAlpha(int color, int a) {
		return (Mth.clamp(a, 0, 255) << 24) | (color & 0x00FFFFFF);
	}

	private static int alpha(int color) {
		return (color >> 24) & 0xFF;
	}

	private static int interpolateColor(int c1, int c2, float t) {
		int a = (int) (alpha(c1) + (alpha(c2) - alpha(c1)) * t);
		int r = (int) (((c1 >> 16) & 0xFF) + (((c2 >> 16) & 0xFF) - ((c1 >> 16) & 0xFF)) * t);
		int g = (int) (((c1 >> 8) & 0xFF) + (((c2 >> 8) & 0xFF) - ((c1 >> 8) & 0xFF)) * t);
		int bl = (int) ((c1 & 0xFF) + ((c2 & 0xFF) - (c1 & 0xFF)) * t);
		return (a << 24) | (r << 16) | (g << 8) | bl;
	}

	private static int shiftHue(int argb, float shift) {
		float[] hsb = java.awt.Color.RGBtoHSB((argb >> 16) & 0xFF, (argb >> 8) & 0xFF, argb & 0xFF, null);
		int rgb = java.awt.Color.HSBtoRGB((hsb[0] + shift) % 1f, Math.max(0.15f, hsb[1] * 0.9f), 1f) & 0xFFFFFF;
		return (argb & 0xFF000000) | rgb;
	}
	private static boolean hasElytra(Player player) {
		return player.getItemBySlot(EquipmentSlot.CHEST).is(Items.ELYTRA);
	}

	private float resolveBodyYaw(Player player, float tickDelta) {
		float target = Mth.rotLerp(tickDelta, player.yBodyRotO, player.yBodyRot);
		if (player != Minecraft.getInstance().player) {
			return target;
		}
		if (!selfBodyYawInitialized || player.tickCount < 2) {
			selfBodyYaw = target;
			selfBodyYawInitialized = true;
			return selfBodyYaw;
		}
		float delta = Mth.clamp(Mth.wrapDegrees(target - selfBodyYaw), -14f, 14f);
		selfBodyYaw += delta;
		return selfBodyYaw;
	}

	private WingPose resolvePose(Player player, float tickDelta) {
		float pitch = Mth.lerp(tickDelta, player.xRotO, player.getXRot());

		if (player.isFallFlying()) {
			float flightTicks = (float) player.getFallFlyingTicks() + tickDelta;
			float flightProgress = Mth.clamp(flightTicks * flightTicks / 100f, 0f, 1f);
			float pitchRotation = flightProgress * (-90f - pitch);
			return new WingPose(0.34f, 0.46f, 0f, 0f, pitchRotation, 0f,
					0.76f, 0.92f, 0.10f, 0.58f, 0.05f, 0.06f, -5f, -2f, 0.13f);
		}
		if (player.isInWater()) {
			return null;
		}
		if (player.isShiftKeyDown()) {
			return new WingPose(0f, 0f, 0.96f, 0.10f, 18f, 0f,
					1f, 1f, 0.18f, 4.5f, 0.06f, 0.02f, -11f, -4f, 0.12f);
		}
		return new WingPose(0f, 0f, 1.38f, 0.10f, 0f, 0f,
				1f, 1f, 0.18f, 4.5f, 0.06f, 0.02f, -11f, -4f, 0.12f);
	}

	private static final class WingPoint {
		final float x, y, alphaMul;

		WingPoint(float x, float y, float alphaMul) {
			this.x = x;
			this.y = y;
			this.alphaMul = alphaMul;
		}
	}

	private static final class WingPose {
		final float preTranslateY, preTranslateZ;
		final float anchorY, anchorZ;
		final float pitchRotation, rollRotation;
		final float openMultiplier, scaleMultiplier;
		final float motionSpreadBoost, flapAmplitude;
		final float sideOffset, sideYOffset, sideZOffset;
		final float sideRoll, sidePitch, flapSpeed;

		WingPose(float preTranslateY, float preTranslateZ, float anchorY, float anchorZ,
				 float pitchRotation, float rollRotation, float openMultiplier, float scaleMultiplier,
				 float motionSpreadBoost, float flapAmplitude, float sideOffset, float sideZOffset,
				 float sideRoll, float sidePitch, float flapSpeed) {
			this.preTranslateY = preTranslateY;
			this.preTranslateZ = preTranslateZ;
			this.anchorY = anchorY;
			this.anchorZ = anchorZ;
			this.pitchRotation = pitchRotation;
			this.rollRotation = rollRotation;
			this.openMultiplier = openMultiplier;
			this.scaleMultiplier = scaleMultiplier;
			this.motionSpreadBoost = motionSpreadBoost;
			this.flapAmplitude = flapAmplitude;
			this.sideOffset = sideOffset;
			this.sideYOffset = 0f;
			this.sideZOffset = sideZOffset;
			this.sideRoll = sideRoll;
			this.sidePitch = sidePitch;
			this.flapSpeed = flapSpeed;
		}
	}
}
