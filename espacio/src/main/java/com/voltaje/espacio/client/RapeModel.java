package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.europa.RapeEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** El rape abisal: menea la cola, le cuelga el farol y, al morder, abre la boca entera. */
public class RapeModel extends HierarchicalModel<RapeEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("rape_abisal"), "main");

    private final ModelPart raiz, cuerpo, mandibula, frente, cola, aletaCola, aletaD, aletaI, cana, farol;

    public RapeModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        mandibula = cuerpo.getChild("mandibula");
        frente = cuerpo.getChild("frente");
        cola = cuerpo.getChild("cola");
        aletaCola = cola.getChild("aleta_cola");
        aletaD = cuerpo.getChild("aleta_d");
        aletaI = cuerpo.getChild("aleta_i");
        cana = cuerpo.getChild("cana");
        farol = cana.getChild("farol");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(RapeEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float f = 0.25f + Math.min(1, fuerza * 1.5f), onda = Mth.sin(edad * 0.28f), pt = edad - e.tickCount;
        cuerpo.xRot += inclina * Mth.DEG_TO_RAD;
        cuerpo.yRot += -onda * 0.08f * f;
        cuerpo.y += Mth.sin(edad * 0.06f) * 0.6f;
        cola.yRot += onda * 0.4f * f;
        aletaCola.yRot += Mth.sin(edad * 0.28f - 0.9f) * 0.5f * f;
        aletaD.zRot += Mth.sin(edad * 0.2f) * 0.25f;
        aletaI.zRot -= Mth.sin(edad * 0.2f) * 0.25f;
        cana.xRot += Mth.sin(edad * 0.09f) * 0.12f;
        cana.zRot += Mth.sin(edad * 0.07f) * 0.1f;
        farol.xRot -= Mth.sin(edad * 0.09f) * 0.12f;
        // respira, y al morder abre del todo y cierra de golpe
        float m = e.muerde(pt), abre = m > 0.45f ? (1 - m) / 0.55f : m / 0.45f;
        mandibula.xRot += Mth.sin(edad * 0.1f) * 0.05f - 0.1f + abre * 0.75f;
        frente.xRot -= abre * 0.3f;
    }
}
