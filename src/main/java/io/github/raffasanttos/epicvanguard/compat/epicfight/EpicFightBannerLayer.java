package io.github.raffasanttos.epicvanguard.compat.epicfight;

import com.mojang.blaze3d.vertex.PoseStack;
import io.github.raffasanttos.epicvanguard.client.renderer.WarriorBannerLayer;
import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.entity.LivingEntity;
import yesman.epicfight.api.utils.math.MathUtils;
import yesman.epicfight.api.utils.math.OpenMatrix4f;
import yesman.epicfight.api.utils.math.Vec3f;
import yesman.epicfight.client.renderer.patched.layer.PatchedLayer;
import yesman.epicfight.gameasset.Armatures;
import yesman.epicfight.world.capabilities.entitypatch.LivingEntityPatch;

/** Estandarte nas costas no modelo animado do Epic Fight: segue o osso do peito, como a capa do jogador. */
public class EpicFightBannerLayer extends PatchedLayer<LivingEntity, LivingEntityPatch<LivingEntity>,
        HumanoidModel<LivingEntity>, RenderLayer<LivingEntity, HumanoidModel<LivingEntity>>> {

    @Override
    protected void renderLayer(LivingEntityPatch<LivingEntity> patch, LivingEntity entity,
                               RenderLayer<LivingEntity, HumanoidModel<LivingEntity>> layer, PoseStack poseStack,
                               MultiBufferSource buffer, int packedLight, OpenMatrix4f[] poses,
                               float bob, float yRot, float xRot, float partialTicks) {
        if (!(entity instanceof WarriorCompanionEntity warrior)) return;
        OpenMatrix4f chest = new OpenMatrix4f().scale(new Vec3f(-1.0F, -1.0F, 1.0F))
                .mulFront(poses[Armatures.BIPED.get().chest.getId()]);
        poseStack.pushPose();
        MathUtils.mulStack(poseStack, chest);
        poseStack.translate(0.0D, -0.4D, -0.025D); // do osso do peito para o pescoço (mesmo ajuste da capa)
        WarriorBannerLayer.renderOnBack(warrior, poseStack, buffer, packedLight);
        poseStack.popPose();
    }
}
