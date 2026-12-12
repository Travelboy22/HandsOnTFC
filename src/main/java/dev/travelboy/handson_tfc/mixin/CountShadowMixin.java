package dev.travelboy.handson_tfc.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Diegesis draws a slot's count twice, a dark copy and a white one, and moves the white one 0.4 along the text's depth. In the
 * station's view that step takes it behind the dark copy, so the shadow covers the number. The white copy steps the other way.
 * Not required: a Diegesis that draws counts another way loads without it.
 */
@Pseudo
@Mixin(targets = "com.pockyl.diegesis.impl.client.render.SceneRenderer", remap = false)
public abstract class CountShadowMixin {
    @ModifyConstant(method = "renderCount(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Ljava/lang/String;FZFZ)V",
            constant = @Constant(floatValue = 0.4F), require = 0)
    private static float handson_tfc$whiteInFront(float depth) {
        return -depth;
    }
}
