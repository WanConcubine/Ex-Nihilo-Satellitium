package com.kaifengcrt.exnihilosatellitium.client;

import com.kaifengcrt.exnihilosatellitium.ExNihiloSatellitium;
import com.kaifengcrt.exnihilosatellitium.common.machine.compressor.CompressorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;

/**
 * Client animation for the compressors: the belt pulley disc on the tank's east
 * end spins one revolution per work cycle while the machine is running (idle
 * holds the item-model orientation). The disc is drawn here only; the block
 * model keeps the hub axle cap, the item model keeps a static disc.
 */
public final class CompressorRenderer implements BlockEntityRenderer<CompressorBlockEntity> {

    private static final ResourceLocation WHEEL_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ExNihiloSatellitium.MOD_ID, "textures/block/machine_compressor_wheel.png");
    private static final ResourceLocation RIM_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            ExNihiloSatellitium.MOD_ID, "textures/block/machine_compressor_wheel_rim.png");

    /** Pixel-circle row boxes {y0, y1, z0, z1}, same list as wheel_rows() in generate.py. */
    private static final int[][] ROWS = {
            {3, 4, 6, 10}, {4, 5, 4, 12}, {5, 6, 4, 12}, {6, 7, 3, 13}, {7, 8, 3, 13},
            {8, 9, 3, 13}, {9, 10, 3, 13}, {10, 11, 4, 12}, {11, 12, 4, 12}, {12, 13, 6, 10},
    };
    /**
     * Disc x planes. The west plane is nudged 0.02 px inward from the tank end
     * face (x = 13.5) so the spinning disc's back never z-fights with it.
     */
    private static final float X0 = 13.52F / 16.0F;
    private static final float X1 = 14.8F / 16.0F;

    public CompressorRenderer(final BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(final CompressorBlockEntity compressor, final float partialTick,
                       final PoseStack pose, final MultiBufferSource buffer,
                       final int packedLight, final int packedOverlay) {
        final Level level = compressor.getLevel();
        if (level == null) {
            return;
        }
        final float ticks = Math.max(1, compressor.ticksPerOperation());
        final float phase = ((level.getGameTime() % (long) ticks) + partialTick) / ticks;
        // Fallback: spin whenever material is loaded, even if the Active sync
        // has not arrived yet; a loaded machine with a stall still looks alive.
        final boolean animating = compressor.isActive() || hasInput(compressor);
        final float angle = animating ? phase * 360.0F : 0.0F;

        pose.pushPose();
        // hub centre is (y=8, z=8) px -> (0.5, 0.5) in block units
        pose.translate(0.0F, 0.5F, 0.5F);
        pose.mulPose(Axis.XP.rotationDegrees(angle));
        pose.translate(0.0F, -0.5F, -0.5F);
        // One render type at a time: switching RenderType ends the previous
        // shared BufferBuilder, so never interleave the two consumers.
        final VertexConsumer face = buffer.getBuffer(RenderType.entityCutout(WHEEL_TEXTURE));
        for (final int[] row : ROWS) {
            this.renderFaces(pose, face, row[0], row[1], row[2], row[3],
                    packedLight, packedOverlay);
        }
        final VertexConsumer rim = buffer.getBuffer(RenderType.entityCutout(RIM_TEXTURE));
        for (final int[] row : ROWS) {
            this.renderRims(pose, rim, row[0], row[1], row[2], row[3],
                    packedLight, packedOverlay);
        }
        pose.popPose();
    }

    private static boolean hasInput(final CompressorBlockEntity compressor) {
        for (int slot = CompressorBlockEntity.INPUT_START; slot < compressor.inputEnd(); slot++) {
            if (!compressor.getInventory().getItem(slot).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Disc row east/west faces; UVs replicate the baked model's default UVs so
     * the resting pose matches the item model pixel for pixel.
     */
    private void renderFaces(final PoseStack pose, final VertexConsumer face,
                             final int y0, final int y1, final int z0, final int z1,
                             final int light, final int overlay) {
        final Matrix4f matrix = pose.last().pose();
        final float fy0 = y0 / 16.0F;
        final float fy1 = y1 / 16.0F;
        final float fz0 = z0 / 16.0F;
        final float fz1 = z1 / 16.0F;
        // east face (+x): wheel texture, u = (16 - z) / 16, v = (16 - y) / 16
        this.quad(face, matrix, light, overlay, 1, 0, 0,
                X1, fy1, fz0, (16 - z0) / 16.0F, (16 - y1) / 16.0F,
                X1, fy1, fz1, (16 - z1) / 16.0F, (16 - y1) / 16.0F,
                X1, fy0, fz1, (16 - z1) / 16.0F, (16 - y0) / 16.0F,
                X1, fy0, fz0, (16 - z0) / 16.0F, (16 - y0) / 16.0F);
        // west face (-x): wheel texture, default UV u = z / 16, v = (16 - y) / 16
        this.quad(face, matrix, light, overlay, -1, 0, 0,
                X0, fy1, fz1, z1 / 16.0F, (16 - y1) / 16.0F,
                X0, fy1, fz0, z0 / 16.0F, (16 - y1) / 16.0F,
                X0, fy0, fz0, z0 / 16.0F, (16 - y0) / 16.0F,
                X0, fy0, fz1, z1 / 16.0F, (16 - y0) / 16.0F);
    }

    /** Disc row tread faces; the model stretches uv [0,0,16,16] over each face. */
    private void renderRims(final PoseStack pose, final VertexConsumer rim,
                            final int y0, final int y1, final int z0, final int z1,
                            final int light, final int overlay) {
        final Matrix4f matrix = pose.last().pose();
        final float fy0 = y0 / 16.0F;
        final float fy1 = y1 / 16.0F;
        final float fz0 = z0 / 16.0F;
        final float fz1 = z1 / 16.0F;
        this.quad(rim, matrix, light, overlay, 0, -1, 0,
                X0, fy0, fz1, 0, 0, X0, fy0, fz0, 0, 1,
                X1, fy0, fz0, 1, 1, X1, fy0, fz1, 1, 0);
        this.quad(rim, matrix, light, overlay, 0, 1, 0,
                X0, fy1, fz0, 0, 0, X0, fy1, fz1, 0, 1,
                X1, fy1, fz1, 1, 1, X1, fy1, fz0, 1, 0);
        this.quad(rim, matrix, light, overlay, 0, 0, -1,
                X1, fy1, fz0, 0, 0, X1, fy0, fz0, 0, 1,
                X0, fy0, fz0, 1, 1, X0, fy1, fz0, 1, 0);
        this.quad(rim, matrix, light, overlay, 0, 0, 1,
                X0, fy1, fz1, 0, 0, X0, fy0, fz1, 0, 1,
                X1, fy0, fz1, 1, 1, X1, fy1, fz1, 1, 0);
    }

    private void quad(final VertexConsumer vertices, final Matrix4f matrix,
                      final int light, final int overlay,
                      final float nx, final float ny, final float nz,
                      final float ax, final float ay, final float az, final float au, final float av,
                      final float bx, final float by, final float bz, final float bu, final float bv,
                      final float cx, final float cy, final float cz, final float cu, final float cv,
                      final float dx, final float dy, final float dz, final float du, final float dv) {
        this.vertex(vertices, matrix, ax, ay, az, au, av, light, overlay, nx, ny, nz);
        this.vertex(vertices, matrix, bx, by, bz, bu, bv, light, overlay, nx, ny, nz);
        this.vertex(vertices, matrix, cx, cy, cz, cu, cv, light, overlay, nx, ny, nz);
        this.vertex(vertices, matrix, dx, dy, dz, du, dv, light, overlay, nx, ny, nz);
    }

    private void vertex(final VertexConsumer vertices, final Matrix4f matrix,
                        final float x, final float y, final float z,
                        final float u, final float v,
                        final int light, final int overlay,
                        final float nx, final float ny, final float nz) {
        vertices.addVertex(matrix, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setUv1(overlay & 0xFFFF, overlay >> 16)
                .setUv2(light & 0xFFFF, light >> 16)
                .setNormal(nx, ny, nz);
    }
}
