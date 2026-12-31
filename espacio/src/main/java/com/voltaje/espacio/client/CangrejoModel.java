package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.venus.CangrejoEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** El cangrejo de escoria: cerrado es una piedra apoyada en el suelo; abierto saca las patas, las pinzas y los ojos. */
public class CangrejoModel extends HierarchicalModel<CangrejoEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("cangrejo_escoria"), "main");

    private final ModelPart raiz, cuerpo, ojoD, ojoI, pinzaD, pinzaI, manoD, manoI, dedoD, dedoI, pata1D, pata2D, pata3D, pata1I, pata2I, pata3I;

    public CangrejoModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        ojoD = cuerpo.getChild("ojo_d");
        ojoI = cuerpo.getChild("ojo_i");
        pinzaD = cuerpo.getChild("pinza_d");
        pinzaI = cuerpo.getChild("pinza_i");
        manoD = pinzaD.getChild("mano_d");
        manoI = pinzaI.getChild("mano_i");
        dedoD = manoD.getChild("dedo_d");
        dedoI = manoI.getChild("dedo_i");
        pata1D = cuerpo.getChild("pata1_d");
        pata2D = cuerpo.getChild("pata2_d");
        pata3D = cuerpo.getChild("pata3_d");
        pata1I = cuerpo.getChild("pata1_i");
        pata2I = cuerpo.getChild("pata2_i");
        pata3I = cuerpo.getChild("pata3_i");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(CangrejoEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount;
        float f = e.abierto(pt), s = f * f * (3 - 2 * f), p = e.pellizco(pt);
        cuerpo.y += (1 - s) * 4 + Mth.sin(edad * 0.09f) * 0.3f * s;
        cuerpo.zRot += Mth.sin(paso * 1.3f) * 0.05f * fuerza;
        ModelPart[] patas = { pata1D, pata2D, pata3D, pata1I, pata2I, pata3I };
        for (int i = 0; i < 6; i++) {
            float lado = i < 3 ? 1 : -1, fase = paso * 1.5f + (i % 3) * 2.1f + (i < 3 ? 0 : Mth.PI);
            patas[i].visible = s > 0.04f;
            patas[i].yRot += Mth.sin(fase) * 0.45f * fuerza * lado;
            patas[i].zRot += Math.max(0, Mth.cos(fase)) * 0.4f * fuerza * lado;
            encoger(patas[i], s);
        }
        ojoD.visible = ojoI.visible = s > 0.04f;
        ojoD.yScale = ojoI.yScale = s;
        ojoD.xRot += Mth.sin(edad * 0.13f) * 0.12f;
        ojoI.xRot += Mth.sin(edad * 0.13f + 1.4f) * 0.12f;
        // amenaza abriendo y cerrando las pinzas; al pellizcar las lanza hacia delante
        pinzaD.visible = pinzaI.visible = s > 0.04f;
        encoger(pinzaD, s);
        encoger(pinzaI, s);
        float abre = 0.2f + 0.2f * Mth.sin(edad * 0.17f), golpe = Mth.sin(p * Mth.PI);
        pinzaD.yRot += -golpe * 0.5f;
        pinzaI.yRot += golpe * 0.5f;
        pinzaD.xRot -= 0.25f * s + golpe * 0.3f;
        pinzaI.xRot -= 0.25f * s + golpe * 0.3f;
        dedoD.yRot -= abre + golpe * 0.6f;
        dedoI.yRot += abre + golpe * 0.6f;
    }

    private static void encoger(ModelPart p, float s) {
        p.xScale = p.yScale = p.zScale = Math.max(0.05f, s);
    }
}
