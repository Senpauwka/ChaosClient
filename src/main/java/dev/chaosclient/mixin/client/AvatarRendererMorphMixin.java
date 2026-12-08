package dev.chaosclient.mixin.client;

import com.mojang.authlib.GameProfile;
import dev.chaosclient.morph.render.MorphRenderStateUtil;
import dev.chaosclient.morph.render.MorphTextureCache;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMorphMixin {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void chaos$hideVanillaPlayerLayers(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
        if (!MorphRenderStateUtil.isLocalMorphActive(state)) return;
        state.showHat = false;
        state.showJacket = false;
        state.showLeftPants = false;
        state.showRightPants = false;
        state.showLeftSleeve = false;
        state.showRightSleeve = false;
        state.showCape = false;
        state.showExtraEars = false;
    }

    @Inject(method = "getTextureLocation", at = @At("HEAD"), cancellable = true)
    private void chaos$replaceVanillaSkin(AvatarRenderState state, CallbackInfoReturnable<Identifier> cir) {
        if (MorphRenderStateUtil.isLocalMorphActive(state)) {
            cir.setReturnValue(MorphTextureCache.getInvisibleTexture());
        }
    }
}
