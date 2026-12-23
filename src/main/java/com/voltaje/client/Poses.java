package com.voltaje.client;

import com.voltaje.Voltaje;
import com.voltaje.vehiculo.PatineteEntity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import net.neoforged.neoforge.client.event.RenderLivingEvent;

/** Posturas de los brazos que no tiene el juego. Se añaden a su lista desde META-INF/enumextensions.json. */
@EventBusSubscriber(modid = Voltaje.MOD_ID, value = Dist.CLIENT)
public final class Poses {

    /** Con las dos manos en un manillar. */
    public static final EnumProxy<HumanoidModel.ArmPose> MANILLAR = new EnumProxy<>(HumanoidModel.ArmPose.class, false,
            (IArmPoseTransformer) (modelo, entidad, brazo) -> {
                boolean derecho = brazo == HumanoidArm.RIGHT;
                ModelPart b = derecho ? modelo.rightArm : modelo.leftArm;
                b.xRot = -0.95f;
                b.yRot = derecho ? -0.06f : 0.06f;
                b.zRot = derecho ? -0.08f : 0.08f;
            });

    private Poses() {
    }

    @SubscribeEvent
    public static void alDibujar(RenderLivingEvent.Pre<?, ?> e) {
        if (e.getEntity().getVehicle() instanceof PatineteEntity && e.getRenderer().getModel() instanceof HumanoidModel<?> m)
            m.rightArmPose = m.leftArmPose = MANILLAR.getValue();
    }
}
