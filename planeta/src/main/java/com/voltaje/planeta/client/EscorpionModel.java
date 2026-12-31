package com.voltaje.planeta.client;

import com.voltaje.planeta.VoltajePlaneta;
import com.voltaje.planeta.centro.EscorpionEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** El Escorpión de cristal: ocho patas, dos pinzas y la cola por encima, que baja cuando está agotado. */
public class EscorpionModel extends HierarchicalModel<EscorpionEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajePlaneta.rl("escorpion_cristal"), "main");

    private final ModelPart raiz, cuerpo, cabeza, brazoD, brazoI, manoD, manoI, dedoD, dedoI, bulbo;
    private final ModelPart[] patas = new ModelPart[8], tibias = new ModelPart[8], cola = new ModelPart[4];

    public EscorpionModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        cabeza = cuerpo.getChild("cabeza");
        brazoD = cuerpo.getChild("brazo_d");
        brazoI = cuerpo.getChild("brazo_i");
        manoD = brazoD.getChild("mano_d");
        manoI = brazoI.getChild("mano_i");
        dedoD = manoD.getChild("dedo_d");
        dedoI = manoI.getChild("dedo_i");
        for (int i = 0; i < 8; i++) {
            String n = (i % 4 + 1) + (i < 4 ? "_d" : "_i");
            patas[i] = cuerpo.getChild("pata" + n);
            tibias[i] = patas[i].getChild("tibia" + n);
        }
        cola[0] = cuerpo.getChild("cola1");
        for (int i = 1; i < 4; i++)
            cola[i] = cola[i - 1].getChild("cola" + (i + 1));
        bulbo = cola[3].getChild("bulbo");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    private static float suave(float k) {
        k = Mth.clamp(k, 0, 1);
        return k * k * (3 - 2 * k);
    }

    @Override
    public void setupAnim(EscorpionEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount, t = e.tiempo(pt), h = e.hundido(pt), anda = Math.min(1, fuerza * 1.6f), ciclo = paso * 0.9f;
        int est = e.estado();
        cuerpo.y += Mth.sin(edad * 0.07f) * 0.4f;
        for (int i = 0; i < 8; i++) {
            float lado = i < 4 ? 1 : -1, fase = ciclo + (i % 2 == 0 ? 0 : Mth.PI) + (i < 4 ? 0 : Mth.PI);
            patas[i].yRot += Mth.sin(fase) * 0.34f * anda * lado;
            patas[i].zRot += Math.max(0, Mth.cos(fase)) * 0.32f * anda * lado;
        }
        cabeza.yRot += Mth.clamp(giro, -30, 30) * Mth.DEG_TO_RAD * 0.5f;
        float abre = 0.16f + 0.14f * Mth.sin(edad * 0.13f);
        dedoD.yRot -= abre;
        dedoI.yRot += abre;
        // la cola se mece
        for (int i = 0; i < 4; i++) {
            cola[i].yRot += Mth.sin(edad * 0.06f + i * 0.5f) * 0.05f;
            cola[i].xRot += Mth.sin(edad * 0.09f + i * 0.7f) * 0.02f;
        }
        if (est == EscorpionEntity.PINZAS) {
            golpe(brazoD, manoD, dedoD, t - 3, 1);
            golpe(brazoI, manoI, dedoI, t - 11, -1);
        } else if (est == EscorpionEntity.PUAS) {
            // levanta las dos pinzas y las clava
            float sube = suave(t / 12), baja = suave((t - 13) / 3), vuelve = 1 - suave((t - 30) / 9), k = (sube * 0.9f - baja * 1.35f) * vuelve;
            brazoD.xRot -= k;
            brazoI.xRot -= k;
            cuerpo.xRot -= (sube * 0.22f - baja * 0.34f) * vuelve;
        } else if (est == EscorpionEntity.RAYO) {
            float k = suave(t / 12) * (1 - suave((t - EscorpionEntity.RAYA) / 6)), tiembla = t > EscorpionEntity.CARGA ? 0.02f : 0.035f * t / EscorpionEntity.CARGA;
            bulbo.xRot += Mth.sin(edad * 2.3f) * tiembla * k;
            cola[2].yRot += Mth.sin(edad * 2.9f) * tiembla * k;
            brazoD.yRot += 0.35f * k;
            brazoI.yRot -= 0.35f * k;
            cuerpo.xRot += 0.07f * k;
            bulbo.xScale = bulbo.yScale = bulbo.zScale = 1 + 0.22f * k + 0.05f * Mth.sin(edad * 0.9f) * k;
        } else if (est == EscorpionEntity.AGOTADO) {
            float k = suave(t / 14);
            for (int i = 0; i < 4; i++)
                cola[i].xRot -= (i == 0 ? 0.42f : 0.50f) * k;
            bulbo.xRot -= 0.35f * k;
            cuerpo.y += 5 * k;
            cuerpo.xRot += 0.05f * Mth.sin(edad * 0.2f) * k;
            cabeza.xRot += 0.35f * k;
            for (int i = 0; i < 8; i++)
                patas[i].zRot += (i < 4 ? 1 : -1) * 0.30f * k;
            brazoD.xRot += 0.28f * k;
            brazoI.xRot += 0.28f * k;
        }
        if (h > 0) {
            cuerpo.y += 40 * h;
            cuerpo.xRot += (est == EscorpionEntity.HUNDE ? 0.35f : -0.45f) * Mth.sin(h * Mth.PI);
            for (int i = 0; i < 8; i++)
                patas[i].yRot += Mth.sin(edad * 1.7f + i * 2) * 0.4f * Mth.sin(h * Mth.PI);
        }
        cuerpo.visible = h < 0.98f;
        if (e.deathTime > 0) {
            float k = suave((e.deathTime + pt) / 14);
            for (int i = 0; i < 8; i++)
                patas[i].zRot -= (i < 4 ? 1 : -1) * 0.9f * k;
            cola[0].xRot -= 0.8f * k;
        }
    }

    private static void golpe(ModelPart brazo, ModelPart mano, ModelPart dedo, float t, float lado) {
        float carga = suave(t / 4), da = suave((t - 4) / 3), vuelve = 1 - suave((t - 9) / 6);
        brazo.yRot += lado * (0.55f * carga - 1.35f * da) * vuelve;
        brazo.xRot -= 0.35f * carga * vuelve;
        mano.yRot += lado * (0.30f * carga + 0.35f * da) * vuelve;
        dedo.yRot -= lado * (0.75f * carga - 0.95f * da) * vuelve;
    }
}
