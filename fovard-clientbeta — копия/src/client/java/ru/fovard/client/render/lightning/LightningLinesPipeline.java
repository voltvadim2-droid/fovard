package ru.fovard.client.render.lightning;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import ru.fovard.FovardMod;

import java.util.OptionalDouble;
import java.util.OptionalInt;

/**
 * Отправка линий молний в 1.21.11 через явный RenderPipeline.
 * Два пайплайна: обычный (LEQUAL) и "сквозь стены" (GREATER).
 */
public final class LightningLinesPipeline {
	private static final Vector4f WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
	private static final Vector3f NO_MODEL_OFFSET = new Vector3f(0.0F, 0.0F, 0.0F);
	private static final Matrix4f IDENTITY = new Matrix4f();

	private static RenderPipeline linePipeline;
	private static RenderPipeline xrayPipeline;
	private static RenderPipeline noDepthPipeline;

	private LightningLinesPipeline() {
	}

	/** Вызывать после старта клиента (CLIENT_STARTED). */
	public static synchronized void init() {
		if (linePipeline != null && xrayPipeline != null && noDepthPipeline != null) {
			return;
		}
		linePipeline = build("pipeline/lightning_lines", DepthTestFunction.LEQUAL_DEPTH_TEST);
		xrayPipeline = build("pipeline/lightning_xray", DepthTestFunction.GREATER_DEPTH_TEST);
		noDepthPipeline = build("pipeline/lines_nodepth", DepthTestFunction.NO_DEPTH_TEST);
	}

	public static boolean isReady() {
		return linePipeline != null && xrayPipeline != null && noDepthPipeline != null;
	}

	private static RenderPipeline build(String path, DepthTestFunction depthTest) {
		return RenderPipelines.register(
				RenderPipeline.builder(RenderPipelines.LINES_SNIPPET)
						.withLocation(FovardMod.id(path))
						.withBlend(BlendFunction.ADDITIVE)
						.withCull(false)
						.withDepthWrite(false)
						.withDepthTestFunction(depthTest)
						.build()
		);
	}

	public static BufferBuilder beginLines() {
		return Tesselator.getInstance().begin(
				VertexFormat.Mode.LINES,
				DefaultVertexFormat.POSITION_COLOR_NORMAL_LINE_WIDTH
		);
	}

	public static void drawLines(MeshData mesh) {
		draw(mesh, linePipeline);
	}

	public static void drawXrayLines(MeshData mesh) {
		draw(mesh, xrayPipeline);
	}

	public static void drawLinesNoDepth(MeshData mesh) {
		draw(mesh, noDepthPipeline);
	}

	public static void draw(MeshData mesh, RenderPipeline pipeline) {
		if (mesh == null) {
			return;
		}
		if (pipeline == null) {
			mesh.close();
			return;
		}

		try (mesh) {
			MeshData.DrawState state = mesh.drawState();
			VertexFormat format = state.format();

			GpuBufferSlice transforms = RenderSystem.getDynamicUniforms().writeTransform(
					RenderSystem.getModelViewMatrix(), WHITE, NO_MODEL_OFFSET, IDENTITY
			);
			GpuBuffer vertexBuffer = format.uploadImmediateVertexBuffer(mesh.vertexBuffer());
			RenderSystem.AutoStorageIndexBuffer sequential = RenderSystem.getSequentialBuffer(state.mode());
			GpuBuffer indexBuffer = sequential.getBuffer(state.indexCount());
			VertexFormat.IndexType indexType = sequential.type();

			RenderTarget target = Minecraft.getInstance().getMainRenderTarget();
			if (target == null) {
				return;
			}

			try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
					() -> "Fovard Lightning",
					target.getColorTextureView(),
					OptionalInt.empty(),
					target.useDepth ? target.getDepthTextureView() : null,
					OptionalDouble.empty()
			)) {
				pass.setPipeline(pipeline);
				pass.disableScissor();
				RenderSystem.bindDefaultUniforms(pass);
				pass.setUniform("DynamicTransforms", transforms);
				pass.setVertexBuffer(0, vertexBuffer);
				pass.setIndexBuffer(indexBuffer, indexType);
				pass.drawIndexed(0, 0, state.indexCount(), 1);
			}
		}
	}
}
