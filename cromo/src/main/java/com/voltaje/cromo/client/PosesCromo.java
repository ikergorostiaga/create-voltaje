package com.voltaje.cromo.client;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.world.entity.HumanoidArm;
import net.neoforged.fml.common.asm.enumextension.EnumProxy;
import net.neoforged.neoforge.client.IArmPoseTransformer;

/** Las posturas de los brazos que no tiene el juego. Se añaden a su lista desde META-INF/enumextensions.json. */
public final class PosesCromo {

    /** Echado hacia delante, con los brazos estirados hasta el manillar. */
    public static final EnumProxy<HumanoidModel.ArmPose> MOTO = de(-1.42f, 0.02f), DETRAS = de(-1.05f, -0.16f);

    private PosesCromo() {
    }

    private static EnumProxy<HumanoidModel.ArmPose> de(float alto, float abre) {
        return new EnumProxy<>(HumanoidModel.ArmPose.class, false, (IArmPoseTransformer) (modelo, entidad, brazo) -> {
            boolean derecho = brazo == HumanoidArm.RIGHT;
            ModelPart b = derecho ? modelo.rightArm : modelo.leftArm;
            b.xRot = alto;
            b.yRot = derecho ? abre : -abre;
            b.zRot = 0;
        });
    }
}
