package com.xianxia.immortalsword.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.xianxia.immortalsword.config.ModConfig;
import com.xianxia.immortalsword.cultivation.SwordType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public class SwordTrailRenderer {

    public static void submitTrail(
        PoseStack poseStack,
        SubmitNodeCollector submitNodeCollector,
        Deque<Vec3> worldPoints,
        Vec3 cameraRelativeOrigin,
        SwordType sword,
        float baseWidth
    ) {
        if (!ModConfig.get().enableSwordTrails || worldPoints.size() < 2) return;

        List<Vec3> points = new ArrayList<>(worldPoints);
        int count = points.size();

        float r1 = sword.primaryRed(), g1 = sword.primaryGreen(), b1 = sword.primaryBlue();
        float r2 = sword.secondaryRed(), g2 = sword.secondaryGreen(), b2 = sword.secondaryBlue();

        submitNodeCollector.submitCustomGeometry(poseStack, RenderTypes.debugQuads(), (pose, consumer) -> {
            Matrix4f matrix = pose.pose();
            Vec3 prev = points.get(0).subtract(cameraRelativeOrigin);

            for (int index = 1; index < count; index++) {
                Vec3 curr = points.get(index).subtract(cameraRelativeOrigin);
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

                consumer.addVertex(matrix, (float) prev.x, (float) (prev.y - w0), (float) prev.z)
                    .setColor(rStart, gStart, bStart, a0);
                consumer.addVertex(matrix, (float) prev.x, (float) (prev.y + w0), (float) prev.z)
                    .setColor(rStart, gStart, bStart, a0);
                consumer.addVertex(matrix, (float) curr.x, (float) (curr.y + w1), (float) curr.z)
                    .setColor(rEnd, gEnd, bEnd, a1);
                consumer.addVertex(matrix, (float) curr.x, (float) (curr.y - w1), (float) curr.z)
                    .setColor(rEnd, gEnd, bEnd, a1);

                prev = curr;
            }
        });
    }
}
