package com.voltaje.planeta.client;

import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.centro.TopoEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** El topo minero: anda a pasitos, olisquea, se sienta, y al cavar se mete en el suelo de cabeza. */
public class TopoModel extends HierarchicalModel<TopoEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajePlaneta.rl("topo_minero"), "main");

    private final ModelPart raiz, cuerpo, cabeza, casco, manoD, manoI, pieD, pieI, cola;

    public TopoModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        cabeza = cuerpo.getChild("cabeza");
        casco = cabeza.getChild("casco");
        manoD = cuerpo.getChild("mano_d");
        manoI = cuerpo.getChild("mano_i");
        pieD = cuerpo.getChild("pie_d");
        pieI = cuerpo.getChild("pie_i");
        cola = cuerpo.getChild("cola");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(TopoEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        // el casco se lo pone cuando ya es de alguien
        casco.visible = e.isTame();
        float ciclo = paso * 1.6f, h = e.hundido(edad - e.tickCount);
        manoD.yRot += Mth.cos(ciclo) * 0.5f * fuerza;
        manoI.yRot += Mth.cos(ciclo) * 0.5f * fuerza;
        pieD.xRot += Mth.cos(ciclo + Mth.PI) * 0.7f * fuerza;
        pieI.xRot += Mth.cos(ciclo) * 0.7f * fuerza;
        cuerpo.zRot += Mth.sin(ciclo) * 0.07f * fuerza;
        cola.yRot += Mth.sin(edad * 0.15f) * 0.25f;
        cabeza.yRot += Mth.clamp(giro, -40, 40) * Mth.DEG_TO_RAD * 0.7f;
        cabeza.xRot += inclina * Mth.DEG_TO_RAD * 0.5f + Mth.sin(edad * 0.6f) * 0.03f;
        if (e.isInSittingPose()) {
            cuerpo.xRot -= 0.55f;
            cuerpo.y += 1;
            cabeza.xRot += 0.5f;
            manoD.xRot += 0.5f;
            manoI.xRot += 0.5f;
        }
        if (h > 0) {
            cuerpo.xRot += 0.9f * Math.min(1, h * 3) * (1 - Math.max(0, h - 0.7f));
            cuerpo.y += 18 * h;
            manoD.xRot += Mth.sin(edad * 1.4f) * 0.8f;
            manoI.xRot += Mth.sin(edad * 1.4f + Mth.PI) * 0.8f;
        }
    }
}
