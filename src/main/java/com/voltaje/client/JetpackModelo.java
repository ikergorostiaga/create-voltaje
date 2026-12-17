package com.voltaje.client;

import com.voltaje.Voltaje;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;

/**
 * El jetpack en 3D: dos depósitos de latón con toberas, una caja de control en medio
 * y las correas alrededor del pecho. Va pegado al cuerpo, así que se mueve con él.
 * La textura es assets/voltaje/textures/models/armor/jetpack_layer_1.png (64x64).
 */
public class JetpackModelo {

    public static final ModelLayerLocation CAPA =
            new ModelLayerLocation(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "jetpack"), "main");

    private static HumanoidModel<LivingEntity> modelo;

    /** El modelo ya montado (se crea la primera vez que hace falta). */
    public static HumanoidModel<LivingEntity> get() {
        if (modelo == null)
            modelo = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(CAPA));
        return modelo;
    }

    /** Las piezas. Medidas en píxeles, con el cuerpo de -4 a 4 (ancho), 0 a 12 (alto) y -2 a 2 (fondo). */
    public static LayerDefinition crear() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        // Las demás partes van vacías: solo se dibuja lo que cuelga del cuerpo
        root.addOrReplaceChild("head", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        root.addOrReplaceChild("right_arm", CubeListBuilder.create(), PartPose.offset(-5, 2, 0));
        root.addOrReplaceChild("left_arm", CubeListBuilder.create(), PartPose.offset(5, 2, 0));
        root.addOrReplaceChild("right_leg", CubeListBuilder.create(), PartPose.offset(-1.9f, 12, 0));
        root.addOrReplaceChild("left_leg", CubeListBuilder.create(), PartPose.offset(1.9f, 12, 0));

        CubeDeformation correa = new CubeDeformation(0.3f);
        CubeListBuilder cuerpo = CubeListBuilder.create()
                // Placa que va contra la espalda
                .texOffs(0, 0).addBox(-3.5f, 1, 2, 7, 9, 1)
                // Depósitos
                .texOffs(0, 16).addBox(-4.5f, 0, 3, 3, 10, 3)
                .texOffs(16, 16).addBox(1.5f, 0, 3, 3, 10, 3)
                // Caja de control con la luz
                .texOffs(32, 0).addBox(-1.5f, 2, 3, 3, 6, 2)
                // Toberas
                .texOffs(0, 32).addBox(-4, 10, 3.5f, 2, 2, 2)
                .texOffs(0, 32).addBox(2, 10, 3.5f, 2, 2, 2)
                // Tapones de arriba
                .texOffs(16, 32).addBox(-4, -1, 3.5f, 2, 1, 2)
                .texOffs(16, 32).addBox(2, -1, 3.5f, 2, 1, 2)
                // Correas: cinturón y tirantes
                .texOffs(32, 16).addBox(-4, 5, -2, 8, 1, 4, correa)
                .texOffs(32, 24).addBox(-3, 0, -2, 1, 5, 4, correa)
                .texOffs(32, 24).addBox(2, 0, -2, 1, 5, 4, correa);
        root.addOrReplaceChild("body", cuerpo, PartPose.ZERO);
        return LayerDefinition.create(mesh, 64, 64);
    }
}
