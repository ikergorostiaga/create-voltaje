package com.voltaje.infeccion.client;

import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.HinchadoEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;


/** El hinchado: anda bamboleándose, y cuando va a reventar la panza le crece y le late. */
public class HinchadoModel extends HierarchicalModel<HinchadoEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("hinchado"), "main");

    private final ModelPart raiz, panza, cabeza, boca, brazoD, brazoI, manoD, manoI, piernaD, piernaI;

    public HinchadoModel(ModelPart raiz) {
        this.raiz = raiz;
        panza = raiz.getChild("panza");
        cabeza = raiz.getChild("cabeza");
        boca = cabeza.getChild("boca");
        brazoD = raiz.getChild("brazo_d");
        brazoI = raiz.getChild("brazo_i");
        manoD = brazoD.getChild("mano_d");
        manoI = brazoI.getChild("mano_i");
        piernaD = raiz.getChild("pierna_d");
        piernaI = raiz.getChild("pierna_i");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(HinchadoEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float ciclo = paso * 0.8f, f = Math.min(1, fuerza * 1.4f), pt = edad - e.tickCount;
        piernaD.xRot += Mth.cos(ciclo) * 0.8f * f;
        piernaI.xRot += Mth.cos(ciclo + Mth.PI) * 0.8f * f;
        float ladea = Mth.sin(ciclo) * 0.13f * f;
        panza.zRot += ladea;
        cabeza.zRot -= ladea * 0.6f;
        cabeza.x -= ladea * 9;
        brazoD.xRot += Mth.cos(ciclo + Mth.PI) * 0.4f * f + Mth.sin(edad * 0.09f) * 0.06f;
        brazoI.xRot += Mth.cos(ciclo) * 0.4f * f - Mth.sin(edad * 0.09f) * 0.06f;
        // respira hondo, y si está a punto de reventar tiembla
        float h = e.hincha() > 0 ? Math.min(1.1f, (e.hincha() + pt) / HinchadoEntity.REVIENTA) : 0;
        float s = 1 + Mth.sin(edad * 0.12f) * 0.022f + h * h * 0.42f + h * Mth.sin(edad * 1.9f) * 0.035f;
        panza.xScale = panza.zScale = s;
        panza.yScale = 1 + (s - 1) * 0.6f;
        panza.y -= h * h * 2;
        cabeza.y -= h * h * 5;
        cabeza.z -= h * 2;
        brazoD.x -= (s - 1) * 8;
        brazoI.x += (s - 1) * 8;
        brazoD.zRot += h * 0.7f;
        brazoI.zRot -= h * 0.7f;
        // al escupir echa la cabeza atrás y luego la lanza
        float t = e.escupe() > 0 ? e.escupe() - pt : 0;
        float echa = t > 0 ? Mth.sin(Math.min(1, t / 14) * Mth.PI) : 0;
        cabeza.xRot += inclina * Mth.DEG_TO_RAD * 0.6f - echa * 0.6f - h * 0.4f;
        cabeza.yRot += Mth.clamp(giro, -45, 45) * Mth.DEG_TO_RAD * 0.7f;
        boca.xRot += echa * 0.7f + h * 0.8f + Math.max(0, Mth.sin(edad * 0.05f) - 0.7f) * 0.6f;
        manoD.xRot -= h * 0.5f;
        manoI.xRot -= h * 0.5f;
    }
}
