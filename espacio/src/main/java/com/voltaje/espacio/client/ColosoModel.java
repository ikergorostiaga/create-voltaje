package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.venus.ColosoEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** El coloso: dormido es un montón de rocas; despierto golpea, lanza y ruge abriendo las placas del pecho. */
public class ColosoModel extends HierarchicalModel<ColosoEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("coloso"), "main");

    private final ModelPart raiz, cadera, torso, nucleo, placaD, placaI, cabeza, mandibula, brazoD, brazoI, antebrazoD, antebrazoI, piernaD, piernaI, pieD, pieI;

    public ColosoModel(ModelPart raiz) {
        this.raiz = raiz;
        cadera = raiz.getChild("cadera");
        torso = cadera.getChild("torso");
        nucleo = torso.getChild("nucleo");
        placaD = torso.getChild("placa_d");
        placaI = torso.getChild("placa_i");
        cabeza = torso.getChild("cabeza");
        mandibula = cabeza.getChild("mandibula");
        brazoD = torso.getChild("brazo_d");
        brazoI = torso.getChild("brazo_i");
        antebrazoD = brazoD.getChild("antebrazo_d");
        antebrazoI = brazoI.getChild("antebrazo_i");
        piernaD = raiz.getChild("pierna_d");
        piernaI = raiz.getChild("pierna_i");
        pieD = piernaD.getChild("pie_d");
        pieI = piernaI.getChild("pie_i");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(ColosoEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount;
        float f = e.alzado(pt), s = f * f * (3 - 2 * f), t = e.tiempo(pt), pecho = e.pecho(pt), respira = Mth.sin(edad * 0.05f);
        int est = e.estado();
        // de pie, andando
        float anda = Math.min(1, fuerza * 2.2f) * s, ciclo = paso * 0.42f;
        piernaD.xRot += Mth.cos(ciclo) * 0.65f * anda;
        piernaI.xRot += Mth.cos(ciclo + Mth.PI) * 0.65f * anda;
        pieD.xRot += Math.max(0, Mth.sin(ciclo)) * 0.6f * anda;
        pieI.xRot += Math.max(0, Mth.sin(ciclo + Mth.PI)) * 0.6f * anda;
        cadera.y += -Math.abs(Mth.sin(ciclo)) * 1.2f * anda;
        torso.yRot += Mth.cos(ciclo) * 0.10f * anda;
        torso.zRot += Mth.sin(ciclo) * 0.05f * anda;
        torso.xRot += 0.10f + respira * 0.02f;
        brazoD.xRot += Mth.cos(ciclo + Mth.PI) * 0.5f * anda + respira * 0.04f;
        brazoI.xRot += Mth.cos(ciclo) * 0.5f * anda + respira * 0.04f;
        brazoD.zRot += 0.14f;
        brazoI.zRot -= 0.14f;
        antebrazoD.xRot -= 0.35f;
        antebrazoI.xRot -= 0.35f;
        cabeza.yRot += Mth.clamp(giro, -50, 50) * Mth.DEG_TO_RAD * s;
        cabeza.xRot += inclina * Mth.DEG_TO_RAD * 0.6f * s;
        if (est == ColosoEntity.GOLPE) {
            // sube los dos puños y los baja de golpe
            float sube = Mth.clamp(t / 17, 0, 1), baja = Mth.clamp((t - 19) / 5, 0, 1), vuelve = Mth.clamp((t - 34) / 14, 0, 1);
            float brazo = (-2.75f * suave(sube) + 2.0f * baja * baja) * (1 - suave(vuelve));
            brazoD.xRot += brazo;
            brazoI.xRot += brazo;
            brazoD.zRot -= 0.3f * sube * (1 - vuelve);
            brazoI.zRot += 0.3f * sube * (1 - vuelve);
            antebrazoD.xRot += 0.2f * sube * (1 - vuelve);
            antebrazoI.xRot += 0.2f * sube * (1 - vuelve);
            torso.xRot += (-0.35f * suave(sube) + 1.15f * baja) * (1 - suave(vuelve));
            cadera.y += 5 * baja * (1 - suave(vuelve));
            piernas(0.55f * baja * (1 - suave(vuelve)));
        } else if (est == ColosoEntity.LANZA) {
            // se agacha a por la piedra, la levanta y la tira
            float baja = Mth.clamp(t / 9, 0, 1) * (1 - Mth.clamp((t - 9) / 9, 0, 1)), arriba = Mth.clamp((t - 9) / 9, 0, 1), tira = Mth.clamp((t - 27) / 4, 0, 1), vuelve = Mth.clamp((t - 34) / 10, 0, 1);
            torso.xRot += 1.05f * suave(baja) + (-0.3f * arriba + 0.75f * tira) * (1 - vuelve);
            cadera.y += 4 * suave(baja);
            piernas(0.45f * suave(baja));
            float brazo = -0.5f * suave(baja) + (-2.95f * suave(arriba) + 1.9f * tira) * (1 - vuelve);
            brazoD.xRot += brazo;
            brazoI.xRot += brazo;
            brazoD.zRot -= 0.25f * arriba * (1 - vuelve);
            brazoI.zRot += 0.25f * arriba * (1 - vuelve);
        } else if (est == ColosoEntity.LLUVIA) {
            float k = suave(Mth.clamp(t / 14, 0, 1)) * (1 - suave(Mth.clamp((t - 96) / 14, 0, 1))), tiembla = Mth.sin(edad * 1.9f) * 0.03f * k;
            torso.xRot -= 0.42f * k;
            torso.zRot += tiembla;
            cabeza.xRot -= 0.5f * k;
            mandibula.xRot += 0.75f * k;
            brazoD.zRot += 1.0f * k;
            brazoI.zRot -= 1.0f * k;
            brazoD.xRot -= 0.5f * k;
            brazoI.xRot -= 0.5f * k;
            antebrazoD.xRot -= 0.5f * k;
            antebrazoI.xRot -= 0.5f * k;
        } else if (est == ColosoEntity.ABIERTO) {
            // de rodillas, sin fuerzas
            float k = suave(Mth.clamp(t / 10, 0, 1)) * (1 - suave(Mth.clamp((t - 96) / 14, 0, 1)));
            cadera.y += 7 * k;
            piernas(0.95f * k);
            torso.xRot += 0.25f * k;
            cabeza.xRot += 0.45f * k;
            brazoD.xRot -= 0.35f * k;
            brazoI.xRot -= 0.35f * k;
            brazoD.zRot += 0.3f * k;
            brazoI.zRot -= 0.3f * k;
        } else if (est == ColosoEntity.DESPIERTA)
            mandibula.xRot += 0.7f * Mth.sin(Mth.clamp((t - 14) / 30, 0, 1) * Mth.PI);
        // las placas del pecho se abren como dos puertas y el corazón late
        placaD.yRot += 2.1f * pecho;
        placaI.yRot -= 2.1f * pecho;
        float late = 1 + (0.06f + 0.14f * pecho) * Math.max(0, Mth.sin(edad * (0.18f + 0.22f * pecho)));
        nucleo.xScale = nucleo.yScale = nucleo.zScale = late;
        // dormido: sentado, hecho una bola
        float z = 1 - s;
        cadera.y += 13 * z;
        torso.xRot = Mth.lerp(z, torso.xRot, 0.85f);
        cabeza.xRot = Mth.lerp(z, cabeza.xRot, 0.65f);
        piernaD.y += 12 * z;
        piernaI.y += 12 * z;
        piernaD.xRot = Mth.lerp(z, piernaD.xRot, -1.45f);
        piernaI.xRot = Mth.lerp(z, piernaI.xRot, -1.45f);
        piernaD.yRot += 0.35f * z;
        piernaI.yRot -= 0.35f * z;
        pieD.xRot = Mth.lerp(z, pieD.xRot, 0.2f);
        pieI.xRot = Mth.lerp(z, pieI.xRot, 0.2f);
        brazoD.xRot = Mth.lerp(z, brazoD.xRot, -1.25f);
        brazoI.xRot = Mth.lerp(z, brazoI.xRot, -1.25f);
        brazoD.zRot = Mth.lerp(z, brazoD.zRot, -0.25f);
        brazoI.zRot = Mth.lerp(z, brazoI.zRot, 0.25f);
        antebrazoD.xRot = Mth.lerp(z, antebrazoD.xRot, -0.9f);
        antebrazoI.xRot = Mth.lerp(z, antebrazoI.xRot, -0.9f);
    }

    /** Dobla las rodillas para que los pies no se hundan al agacharse. */
    private void piernas(float k) {
        piernaD.y += 5 * k;
        piernaI.y += 5 * k;
        piernaD.xRot -= 0.9f * k;
        piernaI.xRot -= 0.9f * k;
        pieD.xRot += 0.9f * k;
        pieI.xRot += 0.9f * k;
    }

    private static float suave(float x) {
        return x * x * (3 - 2 * x);
    }
}
