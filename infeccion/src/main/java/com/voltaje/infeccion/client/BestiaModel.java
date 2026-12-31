package com.voltaje.infeccion.client;

import com.voltaje.infeccion.VoltajeInfeccion;
import com.voltaje.infeccion.bicho.BestiaEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;


/** La bestia: corre como un perro, y al atacar la cabeza se le abre en cuatro. */
public class BestiaModel extends HierarchicalModel<BestiaEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("bestia"), "main");

    private final ModelPart raiz, cuerpo, cuello, cabeza, arriba, abajo, derecha, izquierda, cola1, cola2;
    private final ModelPart[] patas = new ModelPart[4], pies = new ModelPart[4];

    public BestiaModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        cuello = cuerpo.getChild("cuello");
        cabeza = cuello.getChild("cabeza");
        arriba = cabeza.getChild("petalo_ar");
        abajo = cabeza.getChild("petalo_ab");
        derecha = cabeza.getChild("petalo_d");
        izquierda = cabeza.getChild("petalo_i");
        cola1 = cuerpo.getChild("cola1");
        cola2 = cola1.getChild("cola2");
        String[] n = { "1_d", "1_i", "2_d", "2_i" };
        for (int i = 0; i < 4; i++) {
            patas[i] = cuerpo.getChild("pata" + n[i]);
            pies[i] = patas[i].getChild("pie" + n[i]);
        }
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(BestiaEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float ciclo = paso * 0.75f, f = Math.min(1, fuerza);
        for (int i = 0; i < 4; i++) {
            // al galope: las de delante casi a la vez, y las de atrás después
            float fase = ciclo + (i < 2 ? 0 : 2.2f) + (i % 2) * (f > 0.7f ? 0.7f : Mth.PI);
            patas[i].xRot += Mth.cos(fase) * 0.95f * f;
            pies[i].xRot += Math.max(0, Mth.sin(fase)) * 0.9f * f;
        }
        cuerpo.xRot += Mth.sin(ciclo + 1) * 0.10f * f;
        cuerpo.y += Mth.sin(ciclo * 2) * 0.8f * f + Mth.sin(edad * 0.11f) * 0.2f;
        cuello.xRot += inclina * Mth.DEG_TO_RAD * 0.5f + Mth.sin(edad * 0.09f) * 0.05f;
        cabeza.yRot += Mth.clamp(giro, -60, 60) * Mth.DEG_TO_RAD * 0.6f;
        cuello.yRot += Mth.clamp(giro, -60, 60) * Mth.DEG_TO_RAD * 0.4f;
        cola1.yRot += Mth.sin(edad * 0.17f) * 0.35f;
        cola2.yRot += Mth.sin(edad * 0.17f - 0.9f) * 0.55f;
        // la boca: se le escapa un temblor de vez en cuando; con hambre se abre
        float muerde = e.muerde() > 0 ? Mth.sin((10 - e.muerde() + edad - e.tickCount) / 10 * Mth.PI) : 0;
        float abre = (e.furiosa() ? 0.42f + Mth.sin(edad * 0.6f) * 0.08f : 0.05f + Math.max(0, Mth.sin(edad * 0.07f) - 0.86f) * 2.2f) + muerde * 0.85f;
        arriba.xRot -= abre;
        abajo.xRot += abre;
        derecha.yRot += abre;
        izquierda.yRot -= abre;
        cuello.xRot -= muerde * 0.3f;
        cabeza.z -= muerde * 2;
    }
}
