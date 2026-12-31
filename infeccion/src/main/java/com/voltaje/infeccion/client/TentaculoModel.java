package com.voltaje.infeccion.client;

import com.voltaje.infeccion.VoltajeInfeccion;

import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;


/** Un tentáculo: seis trozos que se doblan uno detrás de otro. Sirve para los del suelo y para los que saca el Paciente Cero. */
public class TentaculoModel {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeInfeccion.rl("tentaculo"), "main");

    public final ModelPart raiz;
    private final ModelPart[] trozos = new ModelPart[6];

    public TentaculoModel(ModelPart raiz) {
        this.raiz = raiz;
        ModelPart p = raiz;
        for (int i = 0; i < 6; i++)
            trozos[i] = p = p.getChild(i < 5 ? "seg" + i : "punta");
    }

    /** Cómo se mueve: el reloj, cuánto se enrosca, cuánto ondula y hacia dónde se inclina. */
    public void poner(float t, float curva, float ola, float incX, float incZ) {
        for (int i = 0; i < 6; i++) {
            ModelPart p = trozos[i];
            p.resetPose();
            float k = i * 0.75f, g = 0.35f + i * 0.13f;
            p.xRot += (Mth.sin(t - k) * ola + curva) * g + incX * (i == 0 ? 0.5f : 0.22f);
            p.zRot += Mth.cos(t * 0.83f - k) * ola * g * 0.8f + incZ * (i == 0 ? 0.5f : 0.22f);
        }
    }
}
