package com.voltaje.infeccion.client;

import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.PacienteCeroEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;


/** El Paciente Cero: arraigado al suelo, con cuatro tentáculos en la espalda y las costillas que se le abren cuando la cura hace efecto. */
public class CeroModel extends HierarchicalModel<PacienteCeroEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("paciente_cero"), "main");

    private final ModelPart raiz, falda, tronco, pecho, costillaD, costillaI, corazon, cuello, cabeza, boca, brazoD, brazoI, antebrazoD, antebrazoI, manoD, manoI;
    private final ModelPart[] raices = new ModelPart[8], dedos = new ModelPart[8], cintas = new ModelPart[4], cintasB = new ModelPart[4], cintasC = new ModelPart[4];

    public CeroModel(ModelPart raiz) {
        this.raiz = raiz;
        falda = raiz.getChild("falda");
        tronco = raiz.getChild("tronco");
        pecho = tronco.getChild("pecho");
        costillaD = pecho.getChild("costillar_d");
        costillaI = pecho.getChild("costillar_i");
        corazon = pecho.getChild("corazon");
        cuello = pecho.getChild("cuello");
        cabeza = cuello.getChild("cabeza");
        boca = cabeza.getChild("mandibula");
        brazoD = pecho.getChild("brazo_d");
        brazoI = pecho.getChild("brazo_i");
        antebrazoD = brazoD.getChild("antebrazo_d");
        antebrazoI = brazoI.getChild("antebrazo_i");
        manoD = antebrazoD.getChild("mano_d");
        manoI = antebrazoI.getChild("mano_i");
        for (int i = 0; i < 8; i++) {
            raices[i] = raiz.getChild("raiz" + i);
            dedos[i] = (i < 4 ? manoD : manoI).getChild("dedo" + (i % 4 + 1) + (i < 4 ? "_d" : "_i"));
        }
        for (int i = 0; i < 4; i++) {
            String n = "cinta" + (i / 2 + 1), lado = i % 2 == 0 ? "_d" : "_i";
            cintas[i] = pecho.getChild(n + lado);
            cintasB[i] = cintas[i].getChild(n + "b" + lado);
            cintasC[i] = cintasB[i].getChild(n + "c" + lado);
        }
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(PacienteCeroEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount, t = e.tiempo(pt), abre = e.abierto(pt), f = Math.min(1, fuerza * 2);
        // se balancea, las raíces tiran de él y lo de la espalda se retuerce
        tronco.zRot += Mth.sin(edad * 0.06f) * 0.05f;
        tronco.xRot += Mth.sin(edad * 0.05f) * 0.04f + 0.12f * f;
        for (int i = 0; i < 8; i++) {
            raices[i].yRot += Mth.sin(edad * 0.09f + i * 1.7f) * 0.12f;
            raices[i].xRot += Mth.sin(edad * (0.10f + 0.2f * f) + i * 2.4f) * (0.07f + 0.13f * f);
        }
        float loco = e.estado() == PacienteCeroEntity.ABIERTO || e.estado() == PacienteCeroEntity.MUERE ? 2.2f : 1;
        for (int i = 0; i < 4; i++) {
            float lado = i % 2 == 0 ? 1 : -1, fase = edad * 0.075f * loco + i * 1.9f;
            cintas[i].xRot += Mth.sin(fase) * 0.22f;
            cintas[i].yRot += Mth.cos(fase * 0.8f) * 0.2f * lado;
            cintasB[i].xRot += Mth.sin(fase - 0.8f) * 0.35f;
            cintasC[i].xRot += Mth.sin(fase - 1.6f) * 0.5f;
        }
        brazoD.xRot += Mth.sin(edad * 0.07f) * 0.08f - 0.1f;
        brazoI.xRot += Mth.sin(edad * 0.07f + 1.5f) * 0.08f - 0.1f;
        for (int i = 0; i < 8; i++)
            dedos[i].xRot += Mth.sin(edad * 0.16f + i * 0.9f) * 0.12f;
        cabeza.yRot += Mth.clamp(giro, -60, 60) * Mth.DEG_TO_RAD * 0.8f;
        cuello.xRot += inclina * Mth.DEG_TO_RAD * 0.5f;
        cabeza.zRot += Mth.sin(edad * 0.045f) * 0.09f;
        boca.xRot += Math.max(0, Mth.sin(edad * 0.06f)) * 0.2f;
        // el corazón late más deprisa cuanto peor está
        float prisa = 0.24f + (1 - e.getHealth() / e.getMaxHealth()) * 0.3f + abre * 0.25f, l = Math.max(0, Mth.sin(edad * prisa));
        float s = 1 + l * l * l * l * (0.10f + abre * 0.16f);
        corazon.xScale = corazon.yScale = corazon.zScale = s;
        // las costillas, como dos puertas
        costillaD.yRot += abre * (1.75f + Mth.sin(edad * 0.5f) * 0.04f);
        costillaI.yRot -= abre * (1.75f + Mth.sin(edad * 0.5f) * 0.04f);
        switch (e.estado()) {
            case PacienteCeroEntity.NACE -> {
                float k = Clave.de(t, 0, 0, 20, 0.3f, 26, 0.3f, 50, 1);
                raiz.y += 52 * (1 - k);
                brazoD.xRot -= Clave.de(t, 0, 2.6f, 30, 2.4f, 58, 0);
                brazoI.xRot -= Clave.de(t, 0, 2.6f, 30, 2.4f, 58, 0);
                cuello.xRot -= Clave.de(t, 26, 0, 40, 0.6f, 58, 0);
                boca.xRot += Clave.de(t, 26, 0, 38, 1, 58, 0);
            }
            case PacienteCeroEntity.ZARPAZO -> {
                tronco.yRot += Clave.de(t, 0, 0, 11, -0.9f, 16, 0.8f, 30, 0);
                tronco.xRot += Clave.de(t, 0, 0, 11, -0.1f, 16, 0.5f, 30, 0);
                brazoD.xRot += Clave.de(t, 0, 0, 11, -1.6f, 16, -1.1f, 30, 0);
                brazoD.zRot += Clave.de(t, 0, 0, 11, 1.1f, 16, -0.4f, 30, 0);
                antebrazoD.xRot += Clave.de(t, 0, 0, 11, -0.6f, 16, 0.4f, 30, 0);
            }
            case PacienteCeroEntity.TENTACULOS -> {
                // clava los dos brazos en el suelo y los tentáculos salen por otro lado
                float a = Clave.de(t, 0, 0, 10, -2.3f, 15, 0.15f, 36, 0.15f, 44, 0);
                brazoD.xRot += a;
                brazoI.xRot += a;
                tronco.xRot += Clave.de(t, 0, 0, 10, -0.25f, 15, 0.75f, 36, 0.7f, 44, 0);
                tronco.y += Clave.de(t, 10, 0, 15, 3, 36, 3, 44, 0);
            }
            case PacienteCeroEntity.LLUVIA -> {
                float k = Clave.de(t, 0, 0, 12, 1, 60, 1, 70, 0);
                tronco.xRot -= 0.35f * k;
                cuello.xRot -= 0.9f * k;
                boca.xRot += (0.9f + Mth.sin(t * 1.2f) * 0.2f) * k;
                brazoD.zRot += 0.9f * k;
                brazoI.zRot -= 0.9f * k;
                pecho.xRot += Mth.sin(t * 1.2f) * 0.05f * k;
            }
            case PacienteCeroEntity.ARRASTRA -> {
                float k = Clave.de(t, 0, 0, 8, 1, 42, 1, 50, 0);
                brazoD.xRot -= 1.4f * k;
                brazoI.xRot -= 1.4f * k;
                antebrazoD.xRot += Clave.de(t, 0, 0, 8, 0.5f, 24, -0.7f, 50, 0);
                antebrazoI.xRot += Clave.de(t, 0, 0, 8, 0.5f, 24, -0.7f, 50, 0);
                tronco.xRot += Clave.de(t, 0, 0, 8, 0.4f, 24, -0.2f, 50, 0);
            }
            case PacienteCeroEntity.PARE -> {
                float k = Clave.de(t, 0, 0, 14, 1, 40, 1, 50, 0);
                falda.xScale = falda.zScale = 1 + 0.22f * k + Mth.sin(t * 0.9f) * 0.05f * k;
                tronco.xRot += 0.45f * k;
                cuello.xRot -= 0.6f * k;
                boca.xRot += 0.8f * k;
                brazoD.xRot += 0.4f * k;
                brazoI.xRot += 0.4f * k;
            }
            case PacienteCeroEntity.ABIERTO -> {
                tronco.xRot -= 0.3f * abre;
                cuello.xRot -= 0.8f * abre;
                boca.xRot += 0.7f * abre;
                brazoD.zRot += 0.75f * abre;
                brazoI.zRot -= 0.75f * abre;
                brazoD.xRot += 0.5f * abre;
                brazoI.xRot += 0.5f * abre;
            }
            case PacienteCeroEntity.MUERE -> {
                float k = Clave.de(t, 0, 0, 30, 0.4f, 90, 1);
                tronco.zRot += Mth.sin(t * 1.6f) * 0.10f * (1 - k);
                tronco.xRot += Clave.de(t, 0, -0.4f, 40, -0.5f, 90, 1.1f);
                cuello.xRot -= Clave.de(t, 0, 0.9f, 50, 0.9f, 90, -0.3f);
                boca.xRot += 1;
                brazoD.zRot += 1.1f * (1 - k);
                brazoI.zRot -= 1.1f * (1 - k);
                raiz.y += Clave.de(t, 45, 0, 90, 34);
            }
            default -> {
            }
        }
    }
}
