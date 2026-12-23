package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.ColosoEntity;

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
 * El Coloso de asedio: una mole de acero con hombreras, puños de ariete, chimeneas y un horno en el pecho.
 * La textura la pinta herramientas/texturas/arte_defensa.py con estas mismas medidas.
 */
public class ColosoModel extends HierarchicalModel<ColosoEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "coloso_asedio"), "main");

    private final ModelPart raiz, cuerpo, cabeza, brazoD, brazoI, piernaD, piernaI;

    public ColosoModel(ModelPart raiz) {
        this.raiz = raiz;
        this.cuerpo = raiz.getChild("cuerpo");
        this.cabeza = cuerpo.getChild("cabeza");
        this.brazoD = cuerpo.getChild("brazo_d");
        this.brazoI = cuerpo.getChild("brazo_i");
        this.piernaD = raiz.getChild("pierna_d");
        this.piernaI = raiz.getChild("pierna_i");
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition r = malla.getRoot();
        PartDefinition cuerpo = r.addOrReplaceChild("cuerpo", CubeListBuilder.create()
                .texOffs(80, 0).addBox(-7, -6, -5, 14, 6, 10)       // cintura
                .texOffs(0, 0).addBox(-13, -22, -7, 26, 16, 14)     // pecho
                .texOffs(0, 79).addBox(-5, -19, -8.5f, 10, 10, 2)   // horno
                .texOffs(24, 79).addBox(-9, -30, 5, 4, 14, 4)       // chimeneas
                .texOffs(24, 79).mirror().addBox(5, -30, 5, 4, 14, 4),
                PartPose.offset(0, 6, 0));
        cuerpo.addOrReplaceChild("cabeza", CubeListBuilder.create()
                .texOffs(80, 16).addBox(-5, -8, -7, 10, 9, 10)
                .texOffs(40, 79).addBox(-6, -9.5f, -8, 12, 3, 11),  // visera
                PartPose.offset(0, -22, -2));
        cuerpo.addOrReplaceChild("brazo_d", CubeListBuilder.create()
                .texOffs(0, 30).addBox(-9, -5, -6, 10, 9, 12)       // hombrera
                .texOffs(0, 51).addBox(-8, 4, -4, 8, 14, 8)
                .texOffs(44, 36).addBox(-9, 18, -5, 10, 10, 10),    // puño
                PartPose.offset(-14, -18, 0));
        cuerpo.addOrReplaceChild("brazo_i", CubeListBuilder.create().mirror()
                .texOffs(0, 30).addBox(-1, -5, -6, 10, 9, 12)
                .texOffs(0, 51).addBox(0, 4, -4, 8, 14, 8)
                .texOffs(44, 36).addBox(-1, 18, -5, 10, 10, 10),
                PartPose.offset(14, -18, 0));
        r.addOrReplaceChild("pierna_d", CubeListBuilder.create()
                .texOffs(32, 56).addBox(-4, 0, -4.5f, 8, 13, 9)
                .texOffs(66, 56).addBox(-5, 13, -7, 10, 5, 12),
                PartPose.offset(-6, 6, 0));
        r.addOrReplaceChild("pierna_i", CubeListBuilder.create().mirror()
                .texOffs(32, 56).addBox(-4, 0, -4.5f, 8, 13, 9)
                .texOffs(66, 56).addBox(-5, 13, -7, 10, 5, 12),
                PartPose.offset(6, 6, 0));
        return LayerDefinition.create(malla, 128, 128);
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(ColosoEntity e, float paso, float fuerza, float edad, float giroCabeza, float inclCabeza) {
        cabeza.yRot = Mth.clamp(giroCabeza, -50, 50) * Mth.DEG_TO_RAD;
        cabeza.xRot = inclCabeza * Mth.DEG_TO_RAD * 0.6f;
        float anda = Mth.cos(paso * 0.45f) * Math.min(1, fuerza) * 1.1f;
        piernaD.xRot = anda;
        piernaI.xRot = -anda;
        // se balancea al andar y respira al estar quieto
        cuerpo.zRot = Mth.cos(paso * 0.45f) * Math.min(1, fuerza) * 0.06f;
        cuerpo.xRot = 0.04f + Mth.sin(edad * 0.05f) * 0.015f;
        brazoD.xRot = -anda * 0.6f;
        brazoI.xRot = anda * 0.6f;
        brazoD.zRot = 0.06f + Mth.sin(edad * 0.05f) * 0.02f;
        brazoI.zRot = -brazoD.zRot;
        if (e.getTicksGolpe() > 0) {
            // levanta los dos puños y los baja de golpe
            float t = 1 - (e.getTicksGolpe() - (edad - e.tickCount)) / 12f;
            float alza = t < 0.35f ? t / 0.35f : Math.max(0, 1 - (t - 0.35f) / 0.25f);
            brazoD.xRot = brazoI.xRot = -2.6f * alza - (t > 0.6f ? 0.5f * (1 - t) : 0);
            cuerpo.xRot += t > 0.35f ? 0.3f * Math.max(0, 1 - Math.abs(t - 0.6f) * 2.5f) : -0.15f * alza;
        }
    }
}
