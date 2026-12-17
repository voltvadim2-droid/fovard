package ru.fovard.client.mixin;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.world.level.dimension.DimensionType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import ru.fovard.client.module.impl.visuals.FullbrightModule;

@Mixin(LightTexture.class)
public class LightTextureMixin {
	@Redirect(
			method = "updateLightTexture",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/dimension/DimensionType;ambientLight()F")
	)
	private float fovard$overrideAmbientLight(DimensionType instance) {
		float base = instance.ambientLight();
		if (FullbrightModule.isActive()) {
			return Math.max(base, FullbrightModule.getTargetBrightness());
		}
		return base;
	}
}
