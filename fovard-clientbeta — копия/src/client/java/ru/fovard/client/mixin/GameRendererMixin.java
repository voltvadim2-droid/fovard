package ru.fovard.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.fovard.client.module.impl.visuals.NoHurtCamModule;

@Mixin(GameRenderer.class)
public class GameRendererMixin {
	@Inject(method = "bobHurt", at = @At("HEAD"), cancellable = true)
	private void fovard$cancelHurtCam(PoseStack poseStack, float partialTick, CallbackInfo ci) {
		if (NoHurtCamModule.isActive()) {
			ci.cancel();
		}
	}
}
