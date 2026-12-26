package com.voltaje.espacio.client;

import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.espacio.europa.MedusaEntity;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** La medusa: la campana se encoge y se abre al dar cada impulso, y los tentáculos van detrás. */
public class MedusaModel extends HierarchicalModel<MedusaEntity> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeEspacio.rl("medusa_europa"), "main");

    private final ModelPart raiz, campana, nucleo;
    private final ModelPart[] tentaculos = new ModelPart[8], brazos = new ModelPart[4];

    public MedusaModel(ModelPart raiz) {
        super(net.minecraft.client.renderer.RenderType::entityTranslucentCull);
        this.raiz = raiz;
        campana = raiz.getChild("campana");
        nucleo = raiz.getChild("nucleo");
        for (int i = 0; i < 8; i++)
            tentaculos[i] = raiz.getChild("tentaculo" + i);
        for (int i = 0; i < 4; i++)
            brazos[i] = raiz.getChild("brazo" + i);
    }

    @Override
    public ModelPart root() {
        return raiz;
    }

    @Override
    public void setupAnim(MedusaEntity e, float paso, float fuerza, float edad, float giro, float inclina) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        // edad trae el ángulo de los tentáculos del calamar, que es el del impulso (de 0, cerrados, a 0.8)
        float t = e.tickCount * 0.09f, abre = edad;
        campana.xScale = campana.zScale = 0.86f + abre * 0.32f + 0.03f * Mth.sin(t);
        campana.yScale = 1.08f - abre * 0.22f;
        nucleo.y += Mth.sin(t * 0.8f) * 0.6f;
        for (int i = 0; i < 8; i++) {
            tentaculos[i].xRot += -0.12f - abre * 0.75f + Mth.sin(t + i * 1.7f) * 0.1f;
            tentaculos[i].yScale = 1.15f - abre * 0.2f;
        }
        for (int i = 0; i < 4; i++) {
            brazos[i].xRot += abre * -0.25f + Mth.sin(t * 1.2f + i * 2.1f) * 0.09f;
            brazos[i].zRot += Mth.cos(t + i * 1.3f) * 0.08f;
        }
    }
}
