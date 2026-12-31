package com.voltaje.infeccion.client;

import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.TrepadorEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;


/** El trepador: seis patas afiladas que no paran, y si va en la cabeza de alguien se le agarra. */
public class TrepadorModel extends HierarchicalModel<TrepadorEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("trepador"), "main");

    private final ModelPart raiz, cuerpo, cabeza, colmilloD, colmilloI, cola1, cola2;
    private final ModelPart[] patas = new ModelPart[6], tibias = new ModelPart[6];

    public TrepadorModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        cabeza = cuerpo.getChild("cabeza");
        colmilloD = cabeza.getChild("colmillo_d");
        colmilloI = cabeza.getChild("colmillo_i");
        cola1 = cuerpo.getChild("cola1");
        cola2 = cola1.getChild("cola2");
        for (int i = 0; i < 6; i++) {
            String n = (i / 2 + 1) + (i % 2 == 0 ? "_d" : "_i");
            patas[i] = cuerpo.getChild("pata" + n);
            tibias[i] = patas[i].getChild("tibia" + n);
        }
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(TrepadorEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float ciclo = paso * 1.7f, f = Math.min(1, fuerza * 1.4f);
        boolean agarrado = e.isPassenger();
        for (int i = 0; i < 6; i++) {
            float lado = i % 2 == 0 ? 1 : -1, fase = ciclo + (i / 2 + i % 2) * Mth.PI;
            patas[i].yRot += Mth.cos(fase) * 0.45f * f * lado;
            patas[i].zRot += Math.max(0, Mth.sin(fase)) * 0.45f * f * lado;
            if (agarrado) {
                patas[i].zRot -= (0.75f + Mth.sin(edad * 0.8f + i) * 0.08f) * lado;
                tibias[i].zRot -= 0.35f * lado;
            }
        }
        if (agarrado) {
            cuerpo.y += 3.5f;
            cabeza.xRot += 0.7f;
        }
        float muerde = Mth.sin(edad * (agarrado ? 1.3f : 0.35f)) * 0.25f;
        colmilloD.xRot += muerde;
        colmilloI.xRot += muerde;
        cabeza.yRot += Mth.clamp(giro, -40, 40) * Mth.DEG_TO_RAD * 0.6f;
        cola1.yRot += Mth.sin(edad * 0.21f) * 0.4f;
        cola2.yRot += Mth.sin(edad * 0.21f - 1) * 0.6f;
        cola1.xRot += Mth.sin(edad * 0.13f) * 0.12f;
        if (e.trepa() && !agarrado) {
            // por la pared, con la panza pegada a ella
            cuerpo.xRot -= 1.35f;
            cuerpo.y -= 3;
        }
    }
}
