package com.example.taczbodyfix.mixin;

import com.example.taczbodyfix.TaczBodyFix;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * TACZ calls this (from the tail of HumanoidModel#setupAnim) to pose the third-person player.
 * Parameter order, taken from TACZ's own HumanoidModelMixin: (entity, rightArm, leftArm, body, head, limbSwingAmount).
 *
 * Some TACZ hold animations (the minigun style one) also rewrite the BODY rotation as "head yaw + offset"
 * and move the arms around that rotated body. That makes the torso turn rigidly with the head instead of
 * lagging behind it like vanilla, and it also overwrites the vanilla body pose that Fresh Animations reads.
 *
 * We snapshot the body pose and the arm positions before TACZ runs and put them back afterwards.
 * TACZ's arm and head ROTATIONS are left untouched, so the aiming pose stays the same.
 */
@Mixin(targets = "com.tacz.guns.client.animation.third.InnerThirdPersonManager", remap = false)
public abstract class InnerThirdPersonManagerMixin {

    private static final String TARGET =
            "setRotationAnglesHead(Lnet/minecraft/world/entity/LivingEntity;"
                    + "Lnet/minecraft/client/model/geom/ModelPart;"
                    + "Lnet/minecraft/client/model/geom/ModelPart;"
                    + "Lnet/minecraft/client/model/geom/ModelPart;"
                    + "Lnet/minecraft/client/model/geom/ModelPart;F)V";

    // body: x y z xRot yRot zRot | rightArm: x y z | leftArm: x y z
    @Unique private static final float[] taczbodyfix$saved = new float[12];
    @Unique private static final boolean taczbodyfix$debug = Boolean.getBoolean("taczbodyfix.debug");
    @Unique private static long taczbodyfix$lastLog = 0L;

    @Inject(method = TARGET, at = @At("HEAD"), remap = false)
    private static void taczbodyfix$capture(LivingEntity entity, ModelPart rightArm, ModelPart leftArm,
                                            ModelPart body, ModelPart head, float limbSwingAmount,
                                            CallbackInfo ci) {
        float[] s = taczbodyfix$saved;
        s[0] = body.x;  s[1] = body.y;  s[2] = body.z;
        s[3] = body.xRot; s[4] = body.yRot; s[5] = body.zRot;
        s[6] = rightArm.x; s[7] = rightArm.y; s[8] = rightArm.z;
        s[9] = leftArm.x;  s[10] = leftArm.y; s[11] = leftArm.z;
    }

    @Inject(method = TARGET, at = @At("RETURN"), remap = false)
    private static void taczbodyfix$restore(LivingEntity entity, ModelPart rightArm, ModelPart leftArm,
                                            ModelPart body, ModelPart head, float limbSwingAmount,
                                            CallbackInfo ci) {
        float[] s = taczbodyfix$saved;

        if (taczbodyfix$debug) {
            boolean changed = body.x != s[0] || body.y != s[1] || body.z != s[2]
                    || body.xRot != s[3] || body.yRot != s[4] || body.zRot != s[5]
                    || rightArm.x != s[6] || rightArm.y != s[7] || rightArm.z != s[8]
                    || leftArm.x != s[9] || leftArm.y != s[10] || leftArm.z != s[11];
            long now = System.currentTimeMillis();
            if (changed && now - taczbodyfix$lastLog > 2000L) {
                taczbodyfix$lastLog = now;
                TaczBodyFix.LOGGER.info(
                        "[taczbodyfix] TACZ changed body/arm pose for {}: body rot before=({}, {}, {}) after=({}, {}, {})",
                        entity.getName().getString(),
                        s[3], s[4], s[5], body.xRot, body.yRot, body.zRot);
            }
        }

        body.x = s[0];  body.y = s[1];  body.z = s[2];
        body.xRot = s[3]; body.yRot = s[4]; body.zRot = s[5];
        rightArm.x = s[6]; rightArm.y = s[7]; rightArm.z = s[8];
        leftArm.x = s[9];  leftArm.y = s[10]; leftArm.z = s[11];
    }
}
