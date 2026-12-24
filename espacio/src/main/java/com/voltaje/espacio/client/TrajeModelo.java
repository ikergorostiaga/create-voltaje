package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.world.entity.LivingEntity;

/**
 * El traje espacial en 3D: el casco con su visera dorada y el foco, el cuello, la mochila con las bombonas y los tubos, la caja
 * de mandos del pecho, y las botas gordas. Los pantalones son una capa normal.
 * La textura es textures/models/armor/espacial_layer_1.png (128x64), de herramientas/texturas/arte_espacio.py.
 */
public class TrajeModelo {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("traje_espacial"), "main");
    private static HumanoidModel<LivingEntity> modelo;

    private TrajeModelo() {
    }

    /** El modelo ya montado (se crea la primera vez que hace falta), con los propulsores o sin ellos. */
    public static HumanoidModel<LivingEntity> get(boolean propulsores) {
        if (modelo == null)
            modelo = new HumanoidModel<>(Minecraft.getInstance().getEntityModels().bakeLayer(CAPA));
        modelo.body.getChild("propulsores").visible = propulsores;
        return modelo;
    }

    public static LayerDefinition crear() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition raiz = mesh.getRoot();
        CubeDeformation gordo = new CubeDeformation(0.75f), nada = CubeDeformation.NONE;
        raiz.addOrReplaceChild("head", CubeListBuilder.create()
                // la escafandra, con la visera un poco salida
                .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(1.15f))
                .texOffs(32, 0).addBox(-4, -7.2f, -5.9f, 8, 6, 1, new CubeDeformation(0.35f))
                // las orejeras, el foco y la antena
                .texOffs(52, 0).addBox(-6, -6, -1.5f, 1, 4, 3, nada)
                .texOffs(52, 0).addBox(5, -6, -1.5f, 1, 4, 3, nada)
                .texOffs(60, 0).addBox(-1.5f, -10.2f, -5, 3, 1, 3, nada)
                .texOffs(60, 6).addBox(5.2f, -11.5f, 0, 0.6f, 6, 0.6f, nada), PartPose.ZERO);
        raiz.addOrReplaceChild("hat", CubeListBuilder.create(), PartPose.ZERO);
        PartDefinition cuerpo = raiz.addOrReplaceChild("body", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-4, 0, -2, 8, 12, 4, gordo)
                // el aro del cuello
                .texOffs(72, 0).addBox(-4.5f, -1.1f, -3, 9, 1.4f, 6, new CubeDeformation(0.5f))
                // la caja de mandos
                .texOffs(72, 8).addBox(-2.5f, 3, -4.2f, 5, 4, 1.6f, nada)
                // la mochila con las dos bombonas encima
                .texOffs(0, 34).addBox(-4.5f, -0.5f, 2.6f, 9, 11, 4, nada)
                .texOffs(28, 34).addBox(-4, 1, 6.4f, 3, 9, 2, nada)
                .texOffs(28, 34).addBox(1, 1, 6.4f, 3, 9, 2, nada)
                .texOffs(40, 34).addBox(-1.5f, -2.5f, 3.6f, 3, 2, 2, nada)
                // los tubos del aire, de la mochila al pecho por encima de la cintura
                .texOffs(72, 16).addBox(-5.4f, 5.5f, -3.2f, 1, 1, 7, nada)
                .texOffs(72, 16).addBox(4.4f, 5.5f, -3.2f, 1, 1, 7, nada), PartPose.ZERO);
        cuerpo.addOrReplaceChild("propulsores", CubeListBuilder.create()
                // el respaldo que abraza la mochila, con sus dos torres
                .texOffs(96, 24).addBox(-6.2f, -1.5f, 3.2f, 1.6f, 13, 4, nada)
                .texOffs(96, 24).addBox(4.6f, -1.5f, 3.2f, 1.6f, 13, 4, nada)
                .texOffs(92, 41).addBox(-6.2f, 10.5f, 3.2f, 12.4f, 1.6f, 4, nada)
                // las toberas de las cuatro esquinas
                .texOffs(108, 24).addBox(-7.6f, -2.2f, 3.8f, 1.6f, 2.4f, 2.8f, nada)
                .texOffs(108, 24).addBox(6, -2.2f, 3.8f, 1.6f, 2.4f, 2.8f, nada)
                .texOffs(108, 24).addBox(-7.6f, 10, 3.8f, 1.6f, 2.4f, 2.8f, nada)
                .texOffs(108, 24).addBox(6, 10, 3.8f, 1.6f, 2.4f, 2.8f, nada)
                // los reposabrazos con los mandos
                .texOffs(92, 47).addBox(-6.4f, 6.6f, -3.6f, 1.4f, 1.2f, 7, nada)
                .texOffs(92, 47).addBox(5, 6.6f, -3.6f, 1.4f, 1.2f, 7, nada)
                .texOffs(118, 24).addBox(-6.2f, 5.2f, -3.4f, 1, 1.4f, 1, nada)
                .texOffs(118, 24).addBox(5.2f, 5.2f, -3.4f, 1, 1.4f, 1, nada), PartPose.ZERO);
        raiz.addOrReplaceChild("right_arm", CubeListBuilder.create().texOffs(40, 16).addBox(-3, -2, -2, 4, 12, 4, gordo)
                .texOffs(52, 34).addBox(-4.1f, 3, -1.5f, 1, 2, 3, nada), PartPose.offset(-5, 2, 0));
        raiz.addOrReplaceChild("left_arm", CubeListBuilder.create().texOffs(40, 16).mirror().addBox(-1, -2, -2, 4, 12, 4, gordo), PartPose.offset(5, 2, 0));
        raiz.addOrReplaceChild("right_leg", bota(), PartPose.offset(-1.9f, 12, 0));
        raiz.addOrReplaceChild("left_leg", bota(), PartPose.offset(1.9f, 12, 0));
        return LayerDefinition.create(mesh, 128, 64);
    }

    private static CubeListBuilder bota() {
        return CubeListBuilder.create().texOffs(0, 16).addBox(-2, 6, -2, 4, 6, 4, new CubeDeformation(0.85f))
                .texOffs(64, 34).addBox(-2.6f, 11.2f, -3.6f, 5.2f, 1.6f, 6.4f, new CubeDeformation(0.2f));
    }
}
