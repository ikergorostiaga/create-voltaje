package com.voltaje.infeccion.client;

import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.MutanteEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;


/** El mutante: camina apoyando el puño grande, y con él pega, salta, arranca trozos de suelo y embiste. */
public class MutanteModel extends HierarchicalModel<MutanteEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("mutante"), "main");

    private final ModelPart raiz, cintura, pecho, cabeza, boca, brazoG, antebrazoG, puno, brazoF, antebrazoF, piernaD, piernaI, pieD, pieI, lomo1, lomo1b, lomo2, lomo2b;

    public MutanteModel(ModelPart raiz) {
        this.raiz = raiz;
        cintura = raiz.getChild("cintura");
        pecho = cintura.getChild("pecho");
        cabeza = pecho.getChild("cabeza");
        boca = cabeza.getChild("mandibula");
        brazoG = pecho.getChild("brazo_g");
        antebrazoG = brazoG.getChild("antebrazo_g");
        puno = antebrazoG.getChild("puno");
        brazoF = pecho.getChild("brazo_f");
        antebrazoF = brazoF.getChild("antebrazo_f");
        piernaD = raiz.getChild("pierna_d");
        piernaI = raiz.getChild("pierna_i");
        pieD = piernaD.getChild("pie_d");
        pieI = piernaI.getChild("pie_i");
        lomo1 = pecho.getChild("lomo1");
        lomo1b = lomo1.getChild("lomo1b");
        lomo2 = pecho.getChild("lomo2");
        lomo2b = lomo2.getChild("lomo2b");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(MutanteEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float t = e.tiempo(edad - e.tickCount), f = Math.min(1, fuerza * 1.5f), ciclo = paso * 0.55f;
        int que = e.estado();
        // lo de siempre: respira, anda, y lo de la espalda no para quieto
        pecho.xRot += Mth.sin(edad * 0.10f) * 0.025f;
        piernaD.xRot += Mth.cos(ciclo) * 0.7f * f;
        piernaI.xRot += Mth.cos(ciclo + Mth.PI) * 0.7f * f;
        pieD.xRot += Math.max(0, Mth.sin(ciclo)) * 0.7f * f;
        pieI.xRot += Math.max(0, Mth.sin(ciclo + Mth.PI)) * 0.7f * f;
        cintura.y += Mth.abs(Mth.sin(ciclo)) * -1.4f * f;
        cintura.zRot += Mth.sin(ciclo) * 0.07f * f;
        brazoG.xRot += Mth.cos(ciclo + Mth.PI) * 0.45f * f;
        antebrazoG.xRot -= Math.max(0, Mth.sin(ciclo + Mth.PI)) * 0.3f * f;
        brazoF.xRot += Mth.cos(ciclo) * 0.55f * f;
        cabeza.yRot += Mth.clamp(giro, -50, 50) * Mth.DEG_TO_RAD * 0.8f;
        cabeza.xRot += inclina * Mth.DEG_TO_RAD * 0.6f;
        boca.xRot += 0.08f + Mth.sin(edad * 0.13f) * 0.07f;
        lomo1.zRot += Mth.sin(edad * 0.12f) * 0.22f;
        lomo1b.xRot += Mth.sin(edad * 0.16f) * 0.35f;
        lomo2.zRot += Mth.sin(edad * 0.11f + 2) * 0.22f;
        lomo2b.xRot += Mth.sin(edad * 0.15f + 1) * 0.35f;
        switch (que) {
            case MutanteEntity.NACE -> {
                // sale del suelo a tirones, con el puño por delante
                float k = Clave.de(t, 0, 0, 10, 0.35f, 14, 0.35f, 24, 1);
                raiz.y += 46 * (1 - k);
                brazoG.xRot += Clave.de(t, 0, -2.7f, 14, -2.4f, 26, 0);
                boca.xRot += Clave.de(t, 0, 0.7f, 20, 0.7f, 30, 0);
            }
            case MutanteEntity.GOLPE -> {
                brazoG.xRot += Clave.de(t, 0, 0, 9, -2.5f, 13, 0.25f, 18, 0.2f, 26, 0);
                antebrazoG.xRot += Clave.de(t, 0, 0, 9, -0.5f, 13, 0.25f, 26, 0);
                cintura.xRot += Clave.de(t, 0, 0, 9, -0.35f, 13, 0.45f, 18, 0.4f, 26, 0);
                cintura.yRot += Clave.de(t, 0, 0, 9, -0.3f, 13, 0.25f, 26, 0);
                boca.xRot += Clave.de(t, 0, 0, 10, 0.6f, 26, 0);
            }
            case MutanteEntity.SALTO -> {
                // se agacha, vuela con los dos brazos arriba y cae con todo
                boolean vuela = !e.onGround() && t > 12;
                float baja = vuela ? 0 : t < 14 ? Clave.de(t, 0, 0, 10, 1, 14, 1) : Clave.de(t, 16, 1, 40, 0);
                raiz.y += baja * 5;
                piernaD.xRot -= baja * 0.7f;
                piernaI.xRot -= baja * 0.7f;
                pieD.xRot += baja * 1.2f;
                pieI.xRot += baja * 1.2f;
                cintura.xRot += baja * 0.35f - (vuela ? 0.25f : 0);
                float arriba = vuela ? 1 : 0;
                brazoG.xRot -= arriba * 2.4f - baja * 0.4f;
                brazoF.xRot -= arriba * 2.0f - baja * 0.6f;
                boca.xRot += arriba * 0.6f;
            }
            case MutanteEntity.LANZA -> {
                cintura.xRot += Clave.de(t, 0, 0, 12, 0.65f, 16, 0.65f, 23, -0.4f, 28, 0.45f, 34, 0);
                cintura.yRot += Clave.de(t, 0, 0, 12, -0.3f, 23, -0.35f, 28, 0.4f, 34, 0);
                brazoG.xRot += Clave.de(t, 0, 0, 12, 0.1f, 16, 0.1f, 23, -2.7f, 28, -0.9f, 34, 0);
                antebrazoG.xRot += Clave.de(t, 0, 0, 12, -0.3f, 16, -0.6f, 23, -0.6f, 28, 0.2f, 34, 0);
                piernaD.xRot -= Clave.de(t, 0, 0, 12, 0.45f, 23, 0, 34, 0);
                pieD.xRot += Clave.de(t, 0, 0, 12, 0.7f, 23, 0, 34, 0);
            }
            case MutanteEntity.CARGA -> {
                float k = Clave.de(t, 0, 0, MutanteEntity.PREPARA, 1, 54, 1, 60, 0);
                cintura.xRot += 0.5f * k;
                cabeza.xRot -= 0.3f * k;
                brazoG.xRot += 0.55f * k;
                brazoG.zRot += 0.25f * k;
                brazoF.xRot += 0.9f * k;
                // antes de salir escarba el suelo
                if (t < MutanteEntity.PREPARA)
                    piernaI.xRot += Mth.sin(t * 0.9f) * 0.6f;
            }
            case MutanteEntity.RUGE -> {
                float k = Clave.de(t, 0, 0, 8, 1, 34, 1, 40, 0);
                cintura.xRot -= 0.5f * k;
                cabeza.xRot -= 0.5f * k;
                cabeza.zRot += Mth.sin(t * 2.1f) * 0.07f * k;
                boca.xRot += 0.9f * k;
                brazoG.zRot += 0.7f * k;
                brazoG.xRot += 0.5f * k;
                brazoF.zRot -= 0.9f * k;
                pecho.xRot += Mth.sin(t * 1.7f) * 0.03f * k;
            }
            case MutanteEntity.ATURDIDO -> {
                float k = Clave.de(t, 0, 0, 8, 1, 60, 1, 70, 0);
                raiz.y += 5 * k;
                cintura.xRot += 0.4f * k;
                cintura.zRot += Mth.sin(t * 0.17f) * 0.09f * k;
                cabeza.xRot += 0.6f * k;
                piernaD.xRot -= 0.8f * k;
                piernaI.xRot -= 0.8f * k;
                pieD.xRot += 1.5f * k;
                pieI.xRot += 1.5f * k;
                brazoF.xRot += 0.5f * k;
            }
            default -> {
            }
        }
    }
}
