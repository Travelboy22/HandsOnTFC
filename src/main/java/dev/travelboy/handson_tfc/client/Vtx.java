package dev.travelboy.handson_tfc.client;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/** The start of one vertex, from a pose or a matrix: Minecraft 1.20.1's vertex consumer takes only the matrix. */
final class Vtx {
    private Vtx() {
    }

    static VertexConsumer at(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z) {
        return out.vertex(pose.pose(), x, y, z);
    }

    static VertexConsumer at(VertexConsumer out, Matrix4f matrix, float x, float y, float z) {
        return out.vertex(matrix, x, y, z);
    }
}
