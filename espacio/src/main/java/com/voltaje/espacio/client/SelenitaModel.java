package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.alien.SelenitaEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** El selenita: anda a saltitos con las patas dobladas hacia atrás, mueve las antenas y levanta las guadañas para golpear. */
public class SelenitaModel extends HierarchicalModel<SelenitaEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("selenita"), "main");

    private final ModelPart raiz, cuerpo, abdomen, cabeza, antenaD, antenaI, brazoD, brazoI, guadanaD, guadanaI, bracitoD, bracitoI, piernaD, piernaI, espinillaD, espinillaI;

    public SelenitaModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        abdomen = cuerpo.getChild("abdomen");
        cabeza = cuerpo.getChild("cabeza");
        antenaD = cabeza.getChild("antena_d");
        antenaI = cabeza.getChild("antena_i");
        brazoD = cuerpo.getChild("brazo_d");
        brazoI = cuerpo.getChild("brazo_i");
        guadanaD = brazoD.getChild("guadana_d");
        guadanaI = brazoI.getChild("guadana_i");
        bracitoD = cuerpo.getChild("bracito_d");
        bracitoI = cuerpo.getChild("bracito_i");
        piernaD = raiz.getChild("pierna_d");
        piernaI = raiz.getChild("pierna_i");
        espinillaD = piernaD.getChild("espinilla_d");
        espinillaI = piernaI.getChild("espinilla_i");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(SelenitaEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount, f = Math.min(1, fuerza), respira = Mth.sin(edad * 0.09f);
        cabeza.yRot = Mth.clamp(giro, -60, 60) * Mth.DEG_TO_RAD;
        cabeza.xRot = inclina * Mth.DEG_TO_RAD - 0.18f;
        // las patas, y las rodillas que se encogen al adelantarlas
        float a = Mth.cos(paso * 0.6662f);
        piernaD.xRot += a * 0.9f * f;
        piernaI.xRot -= a * 0.9f * f;
        espinillaD.xRot += Math.max(0, -Mth.sin(paso * 0.6662f)) * 0.7f * f;
        espinillaI.xRot += Math.max(0, Mth.sin(paso * 0.6662f)) * 0.7f * f;
        cuerpo.y += Mth.abs(a) * f - 0.3f * respira;
        cuerpo.xRot += 0.18f * f + respira * 0.02f;
        abdomen.xRot += respira * 0.06f + Mth.sin(paso * 0.6662f) * 0.1f * f;
        // las antenas van por libre
        antenaD.xRot += Mth.sin(edad * 0.13f) * 0.15f;
        antenaI.xRot += Mth.sin(edad * 0.11f + 1.3f) * 0.15f;
        antenaD.zRot += Mth.sin(edad * 0.07f) * 0.1f;
        antenaI.zRot += Mth.sin(edad * 0.08f + 2) * 0.1f;
        bracitoD.xRot += Mth.sin(edad * 0.2f) * 0.2f;
        bracitoI.xRot += Mth.sin(edad * 0.23f + 1) * 0.2f;
        brazoD.xRot += -a * 0.25f * f + respira * 0.05f;
        brazoI.xRot += a * 0.25f * f + respira * 0.05f;
        // el zarpazo: arriba y de golpe abajo; y al escupir echa la cabeza atrás y la suelta
        float z = e.zarpazo(pt), alza = z > 0.6f ? (1 - z) / 0.4f : z / 0.6f;
        brazoD.xRot -= alza * 1.7f;
        brazoI.xRot -= alza * 1.7f;
        guadanaD.xRot += alza * 0.9f;
        guadanaI.xRot += alza * 0.9f;
        cuerpo.xRot += z > 0 && z <= 0.6f ? z * 0.5f : 0;
        float s = e.escupe(pt);
        cabeza.xRot += s > 0.6f ? -(1 - s) * 1.4f : s * 0.8f;
        cabeza.z -= s * 2;
    }
}
