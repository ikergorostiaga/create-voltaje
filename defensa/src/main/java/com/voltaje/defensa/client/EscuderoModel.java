package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.EscuderoEntity;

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
 * El Escudero: un soldado con armadura, un escudo en el brazo y el generador de la burbuja a la espalda.
 * La textura la pinta herramientas/texturas/arte_defensa_v2.py con estas mismas medidas.
 */
public class EscuderoModel extends HierarchicalModel<EscuderoEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "escudero"), "main");

    private final ModelPart raiz, cuerpo, cabeza, brazoD, brazoI, bola, piernaD, piernaI;

    public EscuderoModel(ModelPart raiz) {
        this.raiz = raiz;
        this.cuerpo = raiz.getChild("cuerpo");
        this.cabeza = cuerpo.getChild("cabeza");
        this.brazoD = cuerpo.getChild("brazo_d");
        this.brazoI = cuerpo.getChild("brazo_i");
        this.bola = cuerpo.getChild("bola");
        this.piernaD = raiz.getChild("pierna_d");
        this.piernaI = raiz.getChild("pierna_i");
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition r = malla.getRoot();
        PartDefinition cuerpo = r.addOrReplaceChild("cuerpo", CubeListBuilder.create()
                .texOffs(0, 18).addBox(-4.5f, -12, -2.5f, 9, 12, 5)
                .texOffs(0, 36).addBox(-3.5f, -12, 2.5f, 7, 10, 4)     // generador
                .texOffs(22, 36).addBox(-3.2f, -22, 4, 1, 10, 1)       // antenas
                .texOffs(22, 36).addBox(2.2f, -22, 4, 1, 10, 1),
                PartPose.offset(0, 12, 0));
        cuerpo.addOrReplaceChild("cabeza", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -9, -4, 8, 9, 8),
                PartPose.offset(0, -12, 0));
        cuerpo.addOrReplaceChild("bola", CubeListBuilder.create().texOffs(28, 36).addBox(-1.5f, -1.5f, -1.5f, 3, 3, 3),
                PartPose.offset(0, -20, 4.5f));
        cuerpo.addOrReplaceChild("brazo_d", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4, -2.5f, -3, 5, 4, 6)         // hombrera
                .texOffs(28, 18).addBox(-3, 0, -1.5f, 3, 12, 3),
                PartPose.offset(-5, -10, 0));
        cuerpo.addOrReplaceChild("brazo_i", CubeListBuilder.create().mirror()
                .texOffs(32, 0).addBox(-1, -2.5f, -3, 5, 4, 6)
                .texOffs(28, 18).addBox(0, 0, -1.5f, 3, 12, 3)
                .texOffs(0, 49).addBox(-3.5f, 2, -3.2f, 9, 14, 1),     // escudo
                PartPose.offset(5, -10, 0));
        r.addOrReplaceChild("pierna_d", CubeListBuilder.create().texOffs(40, 18).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2.2f, 12, 0));
        r.addOrReplaceChild("pierna_i", CubeListBuilder.create().texOffs(40, 18).mirror().addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2.2f, 12, 0));
        return LayerDefinition.create(malla, 64, 64);
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(EscuderoEntity e, float paso, float fuerza, float edad, float giroCabeza, float inclCabeza) {
        cabeza.yRot = Mth.clamp(giroCabeza, -60, 60) * Mth.DEG_TO_RAD;
        cabeza.xRot = inclCabeza * Mth.DEG_TO_RAD;
        float anda = Mth.cos(paso * 0.6662f) * Math.min(1, fuerza) * 1.2f;
        piernaD.xRot = anda;
        piernaI.xRot = -anda;
        brazoD.xRot = -anda * 0.8f + (attackTime > 0 ? -Mth.sin(attackTime * Mth.PI) * 1.6f : 0);
        brazoD.zRot = 0.06f;
        // el escudo, siempre por delante
        brazoI.xRot = -0.85f + Mth.sin(edad * 0.07f) * 0.03f;
        brazoI.yRot = 0.35f;
        // la bola del generador flota entre las antenas (y cae si la burbuja se ha roto)
        boolean on = e.getEscudo() > 0;
        bola.y = -20 + (on ? Mth.sin(edad * 0.15f) * 0.8f : 7);
        bola.yRot = on ? edad * 0.2f : 0;
        bola.xRot = on ? edad * 0.13f : 0;
    }
}
