package com.voltaje.cromo.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.arma.PistolaItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Cómo se coge la pistola inteligente: con las dos manos y dando un tirón en cada tiro. */
@EventBusSubscriber(modid = VoltajeCromo.MOD_ID, value = Dist.CLIENT)
public final class PistolaCliente implements IClientItemExtensions {

    static boolean disparando(LivingEntity e) {
        return e.isUsingItem() && e.getUseItem().getItem() instanceof PistolaItem;
    }

    /** Usar un objeto hace andar muy despacio. Disparando, casi nada. */
    @SubscribeEvent
    public static void andar(MovementInputUpdateEvent event) {
        if (disparando(event.getEntity()) && !event.getEntity().isPassenger()) {
            event.getInput().forwardImpulse *= 4;
            event.getInput().leftImpulse *= 4;
        }
    }

    @Override
    public HumanoidModel.ArmPose getArmPose(LivingEntity e, InteractionHand mano, ItemStack s) {
        return mano == InteractionHand.MAIN_HAND ? HumanoidModel.ArmPose.BOW_AND_ARROW : null;
    }

    @Override
    public boolean applyForgeHandTransform(PoseStack ms, LocalPlayer p, HumanoidArm brazo, ItemStack s, float pt, float saca, float gesto) {
        int lado = brazo == HumanoidArm.RIGHT ? 1 : -1;
        float g = 0;
        if (disparando(p)) {
            float t = (s.getUseDuration(p) - p.getUseItemRemainingTicks() + pt) % PistolaItem.CADA;
            g = Mth.clamp(1 - t / 2.6f, 0, 1);
        }
        ms.translate(lado * 0.42f, -0.42f - saca * 0.6f, -0.68f + g * 0.07f);
        ms.mulPose(Axis.XP.rotationDegrees(g * 7));
        ms.mulPose(Axis.YP.rotationDegrees(lado * 4));
        return true;
    }

    static LivingEntity blanco(Minecraft mc) {
        return mc.player != null && mc.player.getMainHandItem().getItem() instanceof PistolaItem ? com.voltaje.cromo.arma.BalaEntity.blanco(mc.player) : null;
    }
}
