package dev.chaosclient.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.chaosclient.morph.render.MorphRenderStateUtil;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.layers.ItemInHandLayer;
import net.minecraft.client.renderer.entity.state.ArmedEntityRenderState;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandLayer.class)
public abstract class ItemInHandLayerMorphMixin {
    @Inject(method = "submit", at = @At("HEAD"), cancellable = true)
    private void chaos$hideHeldItems(PoseStack poseStack, SubmitNodeCollector collector, int light,
                                     ArmedEntityRenderState state, float yRot, float xRot, CallbackInfo ci) {
        if (state instanceof AvatarRenderState avatar && MorphRenderStateUtil.isLocalMorphActive(avatar)) {
            ci.cancel();
        }
    }
}
