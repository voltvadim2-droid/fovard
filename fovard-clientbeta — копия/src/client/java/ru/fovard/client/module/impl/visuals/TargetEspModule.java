package ru.fovard.client.module.impl.visuals;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import ru.fovard.client.module.Category;
import ru.fovard.client.module.Module;
import ru.fovard.client.render.lightning.LightningBoltGeometry;
import ru.fovard.client.render.lightning.LightningColor;
import ru.fovard.client.render.lightning.LightningLinesPipeline;
import ru.fovard.client.render.lightning.LightningState;
import ru.fovard.client.setting.BooleanSetting;
import ru.fovard.client.setting.ModeSetting;

public class TargetEspModule extends Module {
	private static TargetEspModule instance;

	private final ModeSetting colorSetting;
	private final BooleanSetting rayTraceSetting;
	private final BooleanSetting throughWallsSetting;
	private final LightningState state = new LightningState();

	public TargetEspModule() {
		super("Target ESP", "Молнии вокруг цели (Lightning), видны и сквозь стены", Category.VISUALS);
		instance = this;
		this.colorSetting = addSetting(new ModeSetting("Color", "Cyan", "Cyan", "Purple", "Pink", "Gold", "Red", "White"));
		this.rayTraceSetting = addSetting(new BooleanSetting("Ray Trace", true));
		this.throughWallsSetting = addSetting(new BooleanSetting("Through Walls", true));
	}

	@Override
	protected void onDisable() {
		state.clearTarget();
	}

	public static void render(PoseStack matrices) {
		if (instance == null || !instance.isEnabled()) {
			return;
		}
		instance.renderInternal(matrices);
	}

	private void renderInternal(PoseStack matrices) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null || mc.gameRenderer == null || !LightningLinesPipeline.isReady()) {
			return;
		}
		Camera camera = mc.gameRenderer.getMainCamera();

		LivingEntity target = resolveTarget(mc);
		state.updateTarget(target);
		state.tick(target != null);

		LivingEntity drawTarget = state.getLastTarget();
		float progress = state.getProgress();
		if (drawTarget == null || progress == 0.0F) {
			return;
		}
		if (!drawTarget.isAlive() && progress < 0.02F) {
			state.clearTarget();
			return;
		}

		state.setOccluded(isOccluded(mc, drawTarget, camera));
		float time = state.getTime();
		LightningColor base = currentColor();

		drawPass(matrices, drawTarget, base, progress, time, 1.0F, false);

		float xray = state.getOcclusion();
		if (throughWallsSetting.getValue() && xray > 0.01F) {
			drawPass(matrices, drawTarget, base, progress, time, xray, true);
		}
	}

	private void drawPass(PoseStack matrices, LivingEntity entity, LightningColor base,
						  float progress, float time, float alphaScale, boolean xray) {
		BufferBuilder buffer = LightningLinesPipeline.beginLines();
		LightningBoltGeometry.build(matrices, buffer, entity, base, progress, time, alphaScale);
		MeshData built = buffer.build();
		if (built == null) {
			return;
		}
		if (xray) {
			LightningLinesPipeline.drawXrayLines(built);
		} else {
			LightningLinesPipeline.drawLines(built);
		}
	}

	private LivingEntity resolveTarget(Minecraft mc) {
		if (rayTraceSetting.getValue() && mc.crosshairPickEntity instanceof LivingEntity aimed
				&& aimed.isAlive() && aimed != mc.player) {
			return aimed;
		}
		LivingEntity hud = TargetHudModule.getCurrentTarget();
		if (hud != null && hud != mc.player && hud.isAlive()) {
			return hud;
		}
		if (mc.crosshairPickEntity instanceof LivingEntity aimed && aimed.isAlive() && aimed != mc.player) {
			return aimed;
		}
		return null;
	}

	private static boolean isOccluded(Minecraft mc, LivingEntity entity, Camera camera) {
		if (entity.isInWater()) {
			return true;
		}
		return mc.level.clip(new ClipContext(
				camera.position(),
				entity.getEyePosition(),
				ClipContext.Block.COLLIDER,
				ClipContext.Fluid.NONE,
				mc.player
		)).getType() != HitResult.Type.MISS;
	}

	private LightningColor currentColor() {
		return switch (colorSetting.getMode()) {
			case "Purple" -> new LightningColor(170, 90, 255);
			case "Pink" -> new LightningColor(255, 90, 200);
			case "Gold" -> new LightningColor(255, 200, 60);
			case "Red" -> new LightningColor(255, 60, 60);
			case "White" -> new LightningColor(255, 255, 255);
			default -> new LightningColor(60, 220, 255);
		};
	}
}
