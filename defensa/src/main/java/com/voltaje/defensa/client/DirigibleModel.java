package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.DirigibleEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * El Dirigible de guerra: un globo de lona con aros de acero, aletas, una góndola con ventanas, dos motores con hélice y las
 * bombas colgando. La textura la pinta herramientas/texturas/arte_defensa_v2.py con estas mismas medidas.
 */
public class DirigibleModel extends HierarchicalModel<DirigibleEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "dirigible"), "main");

    private final ModelPart raiz, todo, heliceD, heliceI;

    public DirigibleModel(ModelPart raiz) {
        this.raiz = raiz;
        this.todo = raiz.getChild("todo");
        this.heliceD = todo.getChild("helice_d");
        this.heliceI = todo.getChild("helice_i");
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        // el giro y el balanceo, alrededor del centro del globo (3 px por encima del suelo del modelo)
        PartDefinition t = malla.getRoot().addOrReplaceChild("todo", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-11, -10, -22, 22, 20, 44)       // globo
                .texOffs(132, 0).addBox(-8, -7, -30, 16, 14, 8)        // morro
                .texOffs(132, 22).addBox(-4, -4, -34, 8, 8, 4)
                .texOffs(132, 0).addBox(-8, -7, 22, 16, 14, 8)         // cola
                .texOffs(132, 40).addBox(-12, -11, -15, 24, 22, 3)     // aros
                .texOffs(132, 40).addBox(-12, -11, 12, 24, 22, 3)
                .texOffs(90, 66).addBox(-0.5f, -20, 20, 1, 14, 12)     // aletas
                .texOffs(90, 66).addBox(-0.5f, 5, 20, 1, 14, 12)
                .texOffs(120, 66).addBox(7, -0.5f, 20, 14, 1, 12)
                .texOffs(120, 66).mirror().addBox(-21, -0.5f, 20, 14, 1, 12)
                .texOffs(0, 64).mirror(false).addBox(-5, 14, -14, 10, 7, 24)  // góndola
                .texOffs(68, 64).addBox(-4, 10, -11, 2, 4, 2)
                .texOffs(68, 64).addBox(2, 10, -11, 2, 4, 2)
                .texOffs(68, 64).addBox(-4, 10, 5, 2, 4, 2)
                .texOffs(68, 64).addBox(2, 10, 5, 2, 4, 2)
                .texOffs(180, 66).addBox(-10, 15, -2, 4, 4, 8)         // motores
                .texOffs(180, 66).addBox(6, 15, -2, 4, 4, 8)
                .texOffs(180, 80).addBox(-3.5f, 21, -8, 3, 3, 5)       // bombas
                .texOffs(180, 80).addBox(0.5f, 21, -8, 3, 3, 5)
                .texOffs(180, 80).addBox(-3.5f, 21, 1, 3, 3, 5)
                .texOffs(180, 80).addBox(0.5f, 21, 1, 3, 3, 5),
                PartPose.offset(0, 3, 0));
        for (String lado : new String[] { "d", "i" })
            t.addOrReplaceChild("helice_" + lado, CubeListBuilder.create()
                    .texOffs(210, 66).addBox(-7, -1, 0, 14, 2, 1)
                    .texOffs(210, 70).addBox(-1, -7, 0, 2, 14, 1),
                    PartPose.offset(lado.equals("d") ? -8 : 8, 17, 6));
        return LayerDefinition.create(malla, 256, 128);
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(DirigibleEntity e, float paso, float fuerza, float edad, float giroCabeza, float inclCabeza) {
        todo.zRot = Mth.sin(edad * 0.04f) * 0.04f;
        todo.xRot = Mth.sin(edad * 0.03f) * 0.03f;
        if (e.deathTime > 0) {
            // cae de morro y dando bandazos
            float f = Math.min(1, (e.deathTime + edad - e.tickCount) / 50);
            todo.xRot += 0.55f * f;
            todo.zRot += Mth.sin(edad * 0.25f) * 0.12f * f;
        }
        float h = Mth.lerp(edad - e.tickCount, e.heliceAntes, e.helice) * Mth.DEG_TO_RAD;
        heliceD.zRot = h;
        heliceI.zRot = -h;
    }
}
