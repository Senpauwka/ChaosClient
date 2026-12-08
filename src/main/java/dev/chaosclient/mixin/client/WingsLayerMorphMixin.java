package dev.chaosclient.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.chaosclient.morph.render.MorphRenderStateUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.WingsLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(WingsLayer.class)
public abstract class WingsLayerMorphMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void chaos$hideWings(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                 LivingEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state instanceof AvatarRenderState avatar && MorphRenderStateUtil.isLocalMorphActive(avatar)) {
            ci.cancel();
        }
    }
}
