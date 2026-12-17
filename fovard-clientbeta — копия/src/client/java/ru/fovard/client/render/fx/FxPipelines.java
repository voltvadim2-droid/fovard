package ru.fovard.client.render.fx;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.renderer.RenderPipelines;
import ru.fovard.FovardMod;
import ru.fovard.client.render.lightning.LightningLinesPipeline;

/** Пайплайны для цветных квадов (частицы смерти, крылья). */
public final class FxPipelines {
	private static RenderPipeline additive;
	private static RenderPipeline additiveNoDepth;
	private static RenderPipeline translucent;
	private static RenderPipeline translucentNoDepth;

	private FxPipelines() {
	}

	public static synchronized void init() {
		if (additive != null) {
			return;
		}
		additive = build("pipeline/fx_additive", BlendFunction.ADDITIVE, DepthTestFunction.LEQUAL_DEPTH_TEST);
		additiveNoDepth = build("pipeline/fx_additive_nodepth", BlendFunction.ADDITIVE, DepthTestFunction.NO_DEPTH_TEST);
		translucent = build("pipeline/fx_translucent", BlendFunction.TRANSLUCENT, DepthTestFunction.LEQUAL_DEPTH_TEST);
		translucentNoDepth = build("pipeline/fx_translucent_nodepth", BlendFunction.TRANSLUCENT, DepthTestFunction.NO_DEPTH_TEST);
	}

	public static boolean isReady() {
		return additive != null;
	}

	private static RenderPipeline build(String path, BlendFunction blend, DepthTestFunction depth) {
		return RenderPipelines.register(
				RenderPipeline.builder(RenderPipelines.DEBUG_FILLED_SNIPPET)
						.withLocation(FovardMod.id(path))
						.withVertexFormat(DefaultVertexFormat.POSITION_COLOR, VertexFormat.Mode.QUADS)
						.withBlend(blend)
						.withCull(false)
						.withDepthWrite(false)
						.withDepthTestFunction(depth)
						.build()
		);
	}

	public static BufferBuilder beginQuads() {
		return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
	}

	public static void drawAdditive(MeshData mesh, boolean throughWalls) {
		LightningLinesPipeline.draw(mesh, throughWalls ? additiveNoDepth : additive);
	}

	public static void drawTranslucent(MeshData mesh, boolean throughWalls) {
		LightningLinesPipeline.draw(mesh, throughWalls ? translucentNoDepth : translucent);
	}
}
