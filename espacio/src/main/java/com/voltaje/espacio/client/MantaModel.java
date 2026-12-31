package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.venus.MantaEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** La manta de las nubes: las alas baten en onda, del cuerpo a la punta, y la cola va detrás. */
public class MantaModel extends HierarchicalModel<MantaEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("manta_nubes"), "main");

    private final ModelPart raiz, cuerpo, cuernoD, cuernoI, ala1D, ala1I, ala2D, ala2I, ala3D, ala3I, cola1, cola2, cola3, silla;

    public MantaModel(ModelPart raiz) {
        this.raiz = raiz;
        cuerpo = raiz.getChild("cuerpo");
        cuernoD = cuerpo.getChild("cuerno_d");
        cuernoI = cuerpo.getChild("cuerno_i");
        ala1D = cuerpo.getChild("ala1_d");
        ala1I = cuerpo.getChild("ala1_i");
        ala2D = ala1D.getChild("ala2_d");
        ala2I = ala1I.getChild("ala2_i");
        ala3D = ala2D.getChild("ala3_d");
        ala3I = ala2I.getChild("ala3_i");
        cola1 = cuerpo.getChild("cola1");
        cola2 = cola1.getChild("cola2");
        cola3 = cola2.getChild("cola3");
        silla = cuerpo.getChild("silla");
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(MantaEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        float pt = edad - e.tickCount;
        float a = e.aleteo(pt);
        silla.visible = e.silla();
        cuerpo.y += Mth.sin(a) * 1.2f;
        ala1D.zRot += Mth.sin(a) * 0.32f;
        ala1I.zRot -= Mth.sin(a) * 0.32f;
        ala2D.zRot += Mth.sin(a - 0.8f) * 0.38f;
        ala2I.zRot -= Mth.sin(a - 0.8f) * 0.38f;
        ala3D.zRot += Mth.sin(a - 1.7f) * 0.45f;
        ala3I.zRot -= Mth.sin(a - 1.7f) * 0.45f;
        // el borde de atrás de las alas va con retraso
        ala1D.xRot += Mth.cos(a) * 0.08f;
        ala1I.xRot += Mth.cos(a) * 0.08f;
        cola1.xRot += Mth.sin(a * 0.5f) * 0.12f;
        cola2.xRot += Mth.sin(a * 0.5f - 0.7f) * 0.18f;
        cola3.xRot += Mth.sin(a * 0.5f - 1.3f) * 0.2f;
        cola1.yRot += Mth.sin(edad * 0.04f) * 0.12f;
        cola2.yRot += Mth.sin(edad * 0.04f - 0.8f) * 0.2f;
        cuernoD.yRot += Mth.sin(edad * 0.07f) * 0.1f;
        cuernoI.yRot -= Mth.sin(edad * 0.07f) * 0.1f;
    }
}
