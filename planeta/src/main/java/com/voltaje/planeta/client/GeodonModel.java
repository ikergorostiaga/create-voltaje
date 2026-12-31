package com.voltaje.planeta.client;

import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.centro.GeodonEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** El geodón: de pie anda como un armadillo, hecho una bola rueda, y mareado se abre por la mitad. */
public class GeodonModel extends HierarchicalModel<GeodonEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajePlaneta.rl("geodon"), "main");

    private final ModelPart raiz, bola, conchaD, conchaI, cabeza, pata1D, pata2D, pata1I, pata2I;

    public GeodonModel(ModelPart raiz) {
        this.raiz = raiz;
        bola = raiz.getChild("bola");
        conchaD = bola.getChild("concha_d");
        conchaI = bola.getChild("concha_i");
        cabeza = raiz.getChild("cabeza");
        pata1D = raiz.getChild("pata1_d");
        pata2D = raiz.getChild("pata2_d");
        pata1I = raiz.getChild("pata1_i");
        pata2I = raiz.getChild("pata2_i");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(GeodonEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount, b = e.bola(pt), a = e.abre(pt), s = a * a * (3 - 2 * a), ciclo = paso * 1.3f;
        ModelPart[] patas = { pata1D, pata2D, pata1I, pata2I };
        for (int i = 0; i < 4; i++) {
            patas[i].visible = b < 0.95f;
            patas[i].y -= 4 * b;
            patas[i].xRot += Mth.cos(ciclo + (i == 0 || i == 3 ? 0 : Mth.PI)) * 0.8f * fuerza;
        }
        cabeza.visible = b < 0.9f;
        cabeza.z += 7 * b;
        cabeza.y += 2 * s;
        cabeza.yRot += Mth.clamp(giro, -35, 35) * Mth.DEG_TO_RAD * (1 - b) + Mth.sin(edad * 0.5f) * 0.4f * s;
        cabeza.zRot += Mth.sin(edad * 0.33f) * 0.35f * s;
        bola.y += 1.4f * b + Math.abs(Mth.sin(ciclo)) * -0.8f * fuerza * (1 - b) + 2 * s;
        bola.xRot += e.rueda(pt) * b;
        // las dos mitades se separan por abajo, como un huevo
        conchaD.zRot -= 0.80f * s + Mth.sin(edad * 0.4f) * 0.03f * s;
        conchaI.zRot += 0.80f * s + Mth.sin(edad * 0.4f + 1) * 0.03f * s;
    }
}
