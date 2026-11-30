package com.xianxia.immortalsword.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.SwordType;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Deque;
import java.util.Iterator;

public class SwordTrailRenderer {

    /**
     * Renders a smooth tapering spiritual energy ribbon from a world-space point history.
     * Uses a single translucent triangle/quad strip batch for high FPS on Apple Silicon M2.
     */
    public static void renderTrail(
        PoseStack poseStack,
        MultiBufferSource bufferSource,
        Deque<Vec3> worldPoints,
        Vec3 cameraRelativeOrigin,
        SwordType sword,
        float baseWidth
    ) {
        if (!ModConfig.get().enableSwordTrails || worldPoints.size() < 2) return;

        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());
        Matrix4f matrix = poseStack.last().pose();

        float r1 = sword.primaryRed();
        float g1 = sword.primaryGreen();
        float b1 = sword.primaryBlue();

        float r2 = sword.secondaryRed();
        float g2 = sword.secondaryGreen();
        float b2 = sword.secondaryBlue();

        int count = worldPoints.size();
        Iterator<Vec3> it = worldPoints.iterator();
        Vec3 prev = it.next().subtract(cameraRelativeOrigin);
        int index = 1;

        while (it.hasNext()) {
            Vec3 curr = it.next().subtract(cameraRelativeOrigin);
            float t0 = (float) (index - 1) / (float) (count - 1);
            float t1 = (float) index / (float) (count - 1);

            float w0 = baseWidth * t0;
            float w1 = baseWidth * t1;
            float a0 = 0.72f * t0;
            float a1 = 0.72f * t1;

            float rStart = r2 + (r1 - r2) * t0;
            float gStart = g2 + (g1 - g2) * t0;
            float bStart = b2 + (b1 - b2) * t0;

            float rEnd = r2 + (r1 - r2) * t1;
            float gEnd = g2 + (g1 - g2) * t1;
            float bEnd = b2 + (b1 - b2) * t1;

            // Horizontal ribbon segment
            consumer.addVertex(matrix, (float) prev.x, (float) (prev.y - w0), (float) prev.z)
                .setColor(rStart, gStart, bStart, a0);
            consumer.addVertex(matrix, (float) prev.x, (float) (prev.y + w0), (float) prev.z)
                .setColor(rStart, gStart, bStart, a0);
            consumer.addVertex(matrix, (float) curr.x, (float) (curr.y + w1), (float) curr.z)
                .setColor(rEnd, gEnd, bEnd, a1);
            consumer.addVertex(matrix, (float) curr.x, (float) (curr.y - w1), (float) curr.z)
                .setColor(rEnd, gEnd, bEnd, a1);

            prev = curr;
            index++;
        }
    }
}
