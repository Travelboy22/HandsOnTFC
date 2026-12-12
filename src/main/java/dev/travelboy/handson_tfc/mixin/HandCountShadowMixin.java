package dev.travelboy.handson_tfc.mixin;

import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.MultiBufferSource;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * The count on a stack carried in the hand, and on the hand tray's stacks. Diegesis draws it with Minecraft's own text shadow,
 * which puts the white number a hair in front of the shadow as seen from the player's own camera; in a station's view that is
 * behind, so the grey shadow covers the number. Here the shadow and the number are drawn apart, the number on the station view's
 * side (the way {@link CountShadowMixin} turns the slots' counts). Not required: a Diegesis that draws these another way loads
 * without it.
 */
@Pseudo
@Mixin(targets = {"com.pockyl.diegesis.impl.client.hands.HandProps", "com.pockyl.diegesis.impl.client.hands.HandTray"}, remap = false)
public abstract class HandCountShadowMixin {
    private static final String DRAW = "Lnet/minecraft/client/gui/Font;drawInBatch(Ljava/lang/String;FFIZLorg/joml/Matrix4f;"
            + "Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font$DisplayMode;II)I";

    @WrapOperation(
            method = {
                "count(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/Minecraft;Lnet/minecraft/world/phys/Vec3;Ljava/lang/String;)V",
                "count(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/gui/Font;Ljava/lang/String;)V"
            },
            at = @At(value = "INVOKE", target = DRAW),
            require = 0)
    private static int handson_tfc$numberInFront(Font font, String text, float x, float y, int color, boolean shadow, Matrix4f matrix,
            MultiBufferSource buffers, Font.DisplayMode mode, int background, int light, Operation<Integer> original) {
        if (!shadow) {
            return original.call(font, text, x, y, color, false, matrix, buffers, mode, background, light);
        }
        // Minecraft's shadow: a quarter as bright, one pixel down and right.
        int dark = (color & 0xFF000000) | ((color & 0xFCFCFC) >> 2);
        original.call(font, text, x + 1.0F, y + 1.0F, dark, false, matrix, buffers, mode, background, light);
        Matrix4f front = new Matrix4f(matrix).translate(0.0F, 0.0F, -0.5F);
        return original.call(font, text, x, y, color, false, front, buffers, mode, 0, light);
    }
}
