package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.alien.ReinaEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** La reina: seis patas que se turnan, cuatro guadañas, el abdomen que late y el rugido con la cabeza en alto. */
public class ReinaModel extends HierarchicalModel<ReinaEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("reina_selenita"), "main");

    private final ModelPart raiz, cuerpo, abdomen, cuello, cabeza, mandibula;
    private final ModelPart[] brazos = new ModelPart[4], hojas = new ModelPart[4], patas = new ModelPart[6], tibias = new ModelPart[6];

    public ReinaModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        abdomen = cuerpo.getChild("abdomen");
        cuello = cuerpo.getChild("cuello");
        cabeza = cuello.getChild("cabeza");
        mandibula = cabeza.getChild("mandibula");
        for (int i = 0; i < 4; i++) {
            String n = (i / 2 + 1) + (i % 2 == 0 ? "_d" : "_i");
            brazos[i] = cuerpo.getChild("brazo" + n);
            hojas[i] = brazos[i].getChild("hoja" + n);
        }
        for (int i = 0; i < 6; i++) {
            String n = (i / 2 + 1) + (i % 2 == 0 ? "_d" : "_i");
            patas[i] = raiz.getChild("pata" + n);
            tibias[i] = patas[i].getChild("tibia" + n);
        }
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(ReinaEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount, f = Math.min(1, fuerza * 1.5f), respira = Mth.sin(edad * 0.07f);
        cuello.yRot = Mth.clamp(giro, -50, 50) * Mth.DEG_TO_RAD * 0.5f;
        cabeza.yRot = Mth.clamp(giro, -50, 50) * Mth.DEG_TO_RAD * 0.5f;
        cabeza.xRot += inclina * Mth.DEG_TO_RAD * 0.7f;
        cuerpo.y += respira * 0.8f;
        abdomen.xRot += respira * 0.05f;
        float late = 1 + 0.03f * Mth.sin(edad * 0.16f) + 0.12f * e.pone(pt);
        abdomen.xScale = abdomen.yScale = late;
        // las patas van de tres en tres, como las de un insecto
        for (int i = 0; i < 6; i++) {
            int lado = i % 2 == 0 ? 1 : -1;
            float t = paso * 0.75f + ((i / 2 + i % 2) % 2 == 0 ? 0 : Mth.PI);
            float alza = Math.max(0, Mth.sin(t)) * f;
            patas[i].yRot += Mth.cos(t) * 0.35f * f * lado;
            patas[i].zRot += alza * 0.35f * lado;
            tibias[i].zRot -= alza * 0.25f * lado;
        }
        float z = e.zarpazo(pt), alza = z > 0.65f ? (1 - z) / 0.35f : z / 0.65f, r = e.ruge(pt), grita = Math.min(1, Math.min(r, 1 - r) * 6);
        for (int i = 0; i < 4; i++) {
            int lado = i % 2 == 0 ? 1 : -1;
            brazos[i].xRot += Mth.sin(edad * 0.08f + i * 1.4f) * 0.07f - alza * (i < 2 ? 1.5f : 0.7f) - grita * 0.9f;
            brazos[i].zRot += (respira * 0.04f + grita * 0.5f) * lado;
            hojas[i].xRot += alza * 0.9f + grita * 0.7f + Mth.sin(edad * 0.1f + i) * 0.05f;
        }
        cuerpo.xRot += -alza * 0.2f - grita * 0.25f;
        cuello.xRot -= grita * 0.45f;
        cabeza.xRot -= grita * 0.35f;
        mandibula.xRot += 0.06f * (1 + respira) + grita * 0.75f;
        if (grita > 0) {
            cabeza.zRot += Mth.sin(edad * 1.9f) * 0.05f * grita;
            mandibula.xRot += Mth.sin(edad * 2.7f) * 0.06f * grita;
        }
    }
}
