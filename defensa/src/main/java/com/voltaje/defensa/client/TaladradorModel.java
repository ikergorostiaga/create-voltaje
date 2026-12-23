package com.voltaje.defensa.client;

import com.voltaje.defensa.VoltajeDefensa;
import com.voltaje.defensa.nucleo.TaladradorEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/**
 * El Taladrador: un minero encorvado con casco, un motor a la espalda y un taladro enorme que sujeta con los dos brazos.
 * La textura la pinta herramientas/texturas/arte_defensa_v2.py con estas mismas medidas.
 */
public class TaladradorModel extends HierarchicalModel<TaladradorEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(
            ResourceLocation.fromNamespaceAndPath(VoltajeDefensa.MOD_ID, "taladrador"), "main");

    private final ModelPart raiz, cuerpo, cabeza, taladro, broca, piernaD, piernaI;

    public TaladradorModel(ModelPart raiz) {
        this.raiz = raiz;
        this.cuerpo = raiz.getChild("cuerpo");
        this.cabeza = cuerpo.getChild("cabeza");
        this.taladro = cuerpo.getChild("taladro");
        this.broca = taladro.getChild("broca");
        this.piernaD = raiz.getChild("pierna_d");
        this.piernaI = raiz.getChild("pierna_i");
    }

    public static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition r = malla.getRoot();
        PartDefinition cuerpo = r.addOrReplaceChild("cuerpo", CubeListBuilder.create()
                .texOffs(0, 20).addBox(-5, -12, -3, 10, 12, 6)
                .texOffs(32, 20).addBox(-4, -11, 3, 8, 9, 4),          // motor
                PartPose.offset(0, 12, 0));
        cuerpo.addOrReplaceChild("cabeza", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8)
                .texOffs(32, 0).addBox(-4, -8.6f, -4, 8, 2, 8, new CubeDeformation(0.7f))  // casco
                .texOffs(0, 0).addBox(-1, -8.4f, -5.6f, 2, 2, 1),      // lámpara
                PartPose.offset(0, -12, -1));
        PartDefinition taladro = cuerpo.addOrReplaceChild("taladro", CubeListBuilder.create()
                .texOffs(0, 38).addBox(-3, -3, -8, 6, 6, 5)
                .texOffs(0, 50).addBox(-7, -1.5f, -7.5f, 3, 10, 3)
                .texOffs(0, 50).mirror().addBox(4, -1.5f, -7.5f, 3, 10, 3),
                PartPose.offset(0, -6, 0));
        taladro.addOrReplaceChild("broca", CubeListBuilder.create()
                .texOffs(22, 38).addBox(-2.5f, -2.5f, -4, 5, 5, 4)
                .texOffs(40, 38).addBox(-1.5f, -1.5f, -8, 3, 3, 4)
                .texOffs(54, 38).addBox(-0.5f, -0.5f, -12, 1, 1, 4),
                PartPose.offset(0, 0, -8));
        r.addOrReplaceChild("pierna_d", CubeListBuilder.create().texOffs(16, 48).addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(-2.6f, 12, 0));
        r.addOrReplaceChild("pierna_i", CubeListBuilder.create().texOffs(16, 48).mirror().addBox(-2, 0, -2, 4, 12, 4), PartPose.offset(2.6f, 12, 0));
        return LayerDefinition.create(malla, 64, 64);
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(TaladradorEntity e, float paso, float fuerza, float edad, float giroCabeza, float inclCabeza) {
        cabeza.yRot = Mth.clamp(giroCabeza, -45, 45) * Mth.DEG_TO_RAD;
        cabeza.xRot = inclCabeza * Mth.DEG_TO_RAD * 0.7f;
        float anda = Mth.cos(paso * 0.6662f) * Math.min(1, fuerza) * 1.2f;
        piernaD.xRot = anda;
        piernaI.xRot = -anda;
        // encorvado, y más cuando empuja el taladro
        float empuja = e.taladrando() ? 1 : 0;
        cuerpo.xRot = 0.12f + 0.16f * empuja;
        cuerpo.zRot = Mth.cos(paso * 0.6662f) * Math.min(1, fuerza) * 0.05f;
        taladro.xRot = -cuerpo.xRot + Mth.sin(edad * 0.08f) * 0.03f + (attackTime > 0 ? -Mth.sin(attackTime * Mth.PI) * 0.6f : 0);
        // tiembla al taladrar
        taladro.x = empuja * Mth.sin(edad * 5.1f) * 0.25f;
        taladro.y = -6 + empuja * Mth.cos(edad * 6.3f) * 0.25f;
        taladro.z = -empuja * 1.5f;
        broca.zRot = Mth.lerp(edad - e.tickCount, e.brocaAntes, e.broca) * Mth.DEG_TO_RAD;
    }
}
