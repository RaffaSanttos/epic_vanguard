package io.github.raffasanttos.epicvanguard.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import io.github.raffasanttos.epicvanguard.entity.WarriorCompanionEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

/** Estandarte do Porta-estandarte preso nas costas. Com o Epic Fight, quem chama o desenho é o EpicFightBannerLayer. */
public class WarriorBannerLayer extends RenderLayer<WarriorCompanionEntity, HumanoidModel<WarriorCompanionEntity>> {

    public WarriorBannerLayer(RenderLayerParent<WarriorCompanionEntity, HumanoidModel<WarriorCompanionEntity>> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack poseStack, MultiBufferSource buffer, int packedLight, WarriorCompanionEntity entity,
                       float limbSwing, float limbSwingAmount, float partialTick, float ageInTicks, float netHeadYaw, float headPitch) {
        poseStack.pushPose();
        this.getParentModel().body.translateAndRotate(poseStack);
        renderOnBack(entity, poseStack, buffer, packedLight);
        poseStack.popPose();
    }

    /** Desenha no espaço do corpo do modelo vanilla: origem no pescoço, +Y para baixo, +Z para as costas. */
    public static void renderOnBack(WarriorCompanionEntity entity, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
        ItemStack banner = entity.getBackBanner();
        if (banner.isEmpty() || entity.isInvisible()) return;
        poseStack.pushPose();
        poseStack.translate(0.0D, -0.1D, 0.32D);
        poseStack.mulPose(Axis.XP.rotationDegrees(-6.0F)); // topo um pouco para trás, para não entrar na cabeça
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        Minecraft.getInstance().getItemRenderer().renderStatic(banner, ItemDisplayContext.NONE, packedLight,
                OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        poseStack.popPose();
    }
}
