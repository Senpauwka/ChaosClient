package dev.chaosclient.morph.render;

import net.minecraft.client.renderer.entity.state.AllayRenderState;
import net.minecraft.client.renderer.entity.state.AxolotlRenderState;
import net.minecraft.client.renderer.entity.state.BatRenderState;
import net.minecraft.client.renderer.entity.state.BeeRenderState;
import net.minecraft.client.renderer.entity.state.ChickenRenderState;
import net.minecraft.client.renderer.entity.state.DolphinRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.RabbitRenderState;
import net.minecraft.client.renderer.entity.state.SquidRenderState;
import net.minecraft.client.renderer.entity.state.WolfRenderState;
import net.minecraft.world.entity.player.Player;

/**
 * Supplies player-driven movement and species-specific animation inputs to
 * vanilla render states. It deliberately changes presentation only: no mob AI,
 * navigation, attacks, or world interaction are executed.
 */
public final class VanillaMorphAnimationController {
    private static final float SQUID_TENTACLE_RANGE = (float) Math.PI * 0.25f;

    private VanillaMorphAnimationController() {}

    public static float getLocomotionSpeed(Player player) {
        float horizontalSpeed = (float) Math.sqrt(player.getDeltaMovement().horizontalDistanceSqr());
        float speed = Math.max(player.walkAnimation.speed(), Math.min(1.0f, horizontalSpeed * 4.0f));

        // Flying creatures should visibly flap/hover while the player is airborne,
        // even when horizontal movement is close to zero at the jump apex.
        if (!player.onGround() || player.isSwimming()) {
            speed = Math.max(speed, player.isSwimming() ? 0.45f : 0.35f);
        }
        return speed;
    }

    public static void apply(EntityRenderState state, Player player, float deltaTicks) {
        if (state == null || player == null) return;

        final boolean airborne = !player.onGround();
        final boolean swimming = player.isSwimming();
        final float horizontalSpeed = (float) Math.sqrt(player.getDeltaMovement().horizontalDistanceSqr());
        final boolean moving = horizontalSpeed > 0.015f || player.walkAnimation.speed() > 0.02f;
        final int tick = player.tickCount;
        final float age = state.ageInTicks;

        if (state instanceof AllayRenderState allay) {
            // AllayModel derives its wing flap and hover bob from walkAnimationSpeed
            // and ageInTicks. Keep the optional dance state neutral.
            allay.isDancing = false;
            allay.isSpinning = false;
            allay.spinningProgress = 0.0f;
            allay.holdingAnimationProgress = 0.0f;
        }

        if (state instanceof BatRenderState bat) {
            // A player morph is a flying bat by default; resting would turn it
            // upside down and stop the characteristic wing cycle.
            bat.isResting = false;
            bat.flyAnimationState.startIfStopped(tick);
            bat.restAnimationState.stop();
        }

        if (state instanceof BeeRenderState bee) {
            bee.isOnGround = player.onGround() && !moving;
            bee.isAngry = false;
            bee.hasNectar = false;
            bee.rollAmount = 0.0f;
        }

        if (state instanceof ChickenRenderState chicken) {
            // ChickenModel consumes these exact vanilla render-state inputs.
            chicken.flap = age * 0.7f;
            chicken.flapSpeed = airborne ? 1.0f : (moving ? 0.12f : 0.0f);
        }

        if (state instanceof DolphinRenderState dolphin) {
            dolphin.isMoving = moving || swimming || airborne;
        }

        if (state instanceof RabbitRenderState rabbit) {
            rabbit.hopAnimationState.animateWhen(airborne, tick);
            rabbit.idleHeadTiltAnimationState.stop();
            float verticalSpeed = (float) player.getDeltaMovement().y;
            rabbit.jumpCompletion = clamp((0.42f - verticalSpeed) / 0.84f, 0.0f, 1.0f);
        }

        if (state instanceof SquidRenderState squid) {
            // Vanilla's tentacle angle is a cyclic swim/idle curve.
            squid.tentacleAngle = (float) Math.abs(Math.sin(age * 0.14f)) * SQUID_TENTACLE_RANGE;
        }

        if (state instanceof WolfRenderState wolf) {
            // The vanilla walk cycle already drives the legs and tail. Keep the
            // special shake-off-water transition inactive unless a real wet state exists.
            wolf.shakeAnim = 0.0f;
        }

        if (state instanceof AxolotlRenderState axolotl) {
            boolean inWater = swimming;
            axolotl.inWaterFactor = inWater ? 1.0f : 0.0f;
            axolotl.movingFactor = moving ? 1.0f : 0.0f;
            axolotl.onGroundFactor = player.onGround() ? 1.0f : 0.0f;
            axolotl.playingDeadFactor = 0.0f;

            axolotl.swimAnimation.animateWhen(inWater && moving, tick);
            axolotl.walkAnimationState.animateWhen(!inWater && player.onGround() && moving, tick);
            axolotl.walkUnderWaterAnimationState.animateWhen(inWater && moving, tick);
            axolotl.idleUnderWaterAnimationState.animateWhen(inWater && !moving, tick);
            axolotl.idleUnderWaterOnGroundAnimationState.animateWhen(inWater && player.onGround(), tick);
            axolotl.idleOnGroundAnimationState.animateWhen(!inWater && player.onGround() && !moving, tick);
            axolotl.playDeadAnimationState.stop();
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
