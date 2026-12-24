package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.alien.LarvaEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** La larva: culebrea al andar y abre y cierra las pinzas. */
public class LarvaModel extends HierarchicalModel<LarvaEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("larva_selenita"), "main");

    private final ModelPart raiz, cabeza, pinzaD, pinzaI, seg1, seg2, seg3;
    private final ModelPart[] patas = new ModelPart[6];

    public LarvaModel(ModelPart raiz) {
        this.raiz = raiz;
        cabeza = raiz.getChild("cabeza");
        pinzaD = cabeza.getChild("pinza_d");
        pinzaI = cabeza.getChild("pinza_i");
        seg1 = raiz.getChild("seg1");
        seg2 = seg1.getChild("seg2");
        seg3 = seg2.getChild("seg3");
        for (int i = 0; i < 6; i++)
            patas[i] = raiz.getChild("pata" + (i / 2 + 1) + (i % 2 == 0 ? "_d" : "_i"));
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(LarvaEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float onda = 0.08f + Math.min(1, fuerza) * 0.35f, t = edad * 0.08f + paso * 0.9f;
        cabeza.yRot = Mth.clamp(giro, -35, 35) * Mth.DEG_TO_RAD * 0.6f + Mth.sin(t) * onda * 0.4f;
        cabeza.xRot = inclina * Mth.DEG_TO_RAD * 0.4f;
        seg1.yRot = Mth.sin(t - 0.8f) * onda * 0.4f;
        seg2.yRot = Mth.sin(t - 1.6f) * onda;
        seg3.yRot = Mth.sin(t - 2.4f) * onda * 1.3f;
        seg3.xRot = 0.15f + Mth.sin(edad * 0.1f) * 0.12f;
        float muerde = 0.18f * Mth.sin(edad * 0.35f) + attackTime * 0.6f;
        pinzaD.yRot -= muerde;
        pinzaI.yRot += muerde;
        for (int i = 0; i < 6; i++)
            patas[i].xRot = Mth.cos(paso * 1.6f + i * 2.1f) * 0.9f * Math.min(1, fuerza);
    }
}
