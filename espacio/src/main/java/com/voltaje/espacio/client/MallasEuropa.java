package com.voltaje.espacio.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Las formas de los bichos de Europa. Este archivo lo escribe herramientas/texturas/bichos_europa.py: los cambios, allí. */
final class MallasEuropa {

    private MallasEuropa() {
    }

    static LayerDefinition medusa() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("campana", CubeListBuilder.create().texOffs(0, 0).addBox(-7, -9, -7, 14, 8, 14).texOffs(56, 22).addBox(-5, -12, -5, 10, 3, 10).texOffs(56, 0).addBox(-8, -2, -8, 16, 3, 16), PartPose.offset(0, 6, 0));
        raiz.addOrReplaceChild("nucleo", CubeListBuilder.create().texOffs(96, 22).addBox(-3, -7, -3, 6, 6, 6), PartPose.offset(0, 6, 0));
        raiz.addOrReplaceChild("tentaculo0", CubeListBuilder.create().texOffs(20, 22).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offsetAndRotation(6.6f, 6.5f, 0, 0, 1.571f, 0));
        raiz.addOrReplaceChild("tentaculo1", CubeListBuilder.create().texOffs(16, 22).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offsetAndRotation(4.67f, 6.5f, 4.67f, 0, 0.785f, 0));
        raiz.addOrReplaceChild("tentaculo2", CubeListBuilder.create().texOffs(12, 22).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offset(0, 6.5f, 6.6f));
        raiz.addOrReplaceChild("tentaculo3", CubeListBuilder.create().texOffs(8, 22).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offsetAndRotation(-4.67f, 6.5f, 4.67f, 0, -0.785f, 0));
        raiz.addOrReplaceChild("tentaculo4", CubeListBuilder.create().texOffs(4, 22).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offsetAndRotation(-6.6f, 6.5f, 0, 0, -1.571f, 0));
        raiz.addOrReplaceChild("tentaculo5", CubeListBuilder.create().texOffs(0, 22).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offsetAndRotation(-4.67f, 6.5f, -4.67f, 0, -2.356f, 0));
        raiz.addOrReplaceChild("tentaculo6", CubeListBuilder.create().texOffs(124, 0).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offsetAndRotation(0, 6.5f, -6.6f, 0, -3.142f, 0));
        raiz.addOrReplaceChild("tentaculo7", CubeListBuilder.create().texOffs(120, 0).addBox(-0.5f, 0, -0.5f, 1, 18, 1), PartPose.offsetAndRotation(4.67f, 6.5f, -4.67f, 0, -3.927f, 0));
        raiz.addOrReplaceChild("brazo0", CubeListBuilder.create().texOffs(48, 22).addBox(-1.5f, 0, -0.5f, 3, 13, 1), PartPose.offsetAndRotation(1.42f, 6, 1.41f, 0, 0.78f, 0));
        raiz.addOrReplaceChild("brazo1", CubeListBuilder.create().texOffs(40, 22).addBox(-1.5f, 0, -0.5f, 3, 13, 1), PartPose.offsetAndRotation(-1.41f, 6, 1.42f, 0, -0.791f, 0));
        raiz.addOrReplaceChild("brazo2", CubeListBuilder.create().texOffs(32, 22).addBox(-1.5f, 0, -0.5f, 3, 13, 1), PartPose.offsetAndRotation(-1.42f, 6, -1.41f, 0, -2.362f, 0));
        raiz.addOrReplaceChild("brazo3", CubeListBuilder.create().texOffs(24, 22).addBox(-1.5f, 0, -0.5f, 3, 13, 1), PartPose.offsetAndRotation(1.41f, 6, -1.42f, 0, -3.932f, 0));
        return LayerDefinition.create(malla, 128, 64);
    }

    static LayerDefinition rape() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -7, -5, 12, 13, 12).texOffs(0, 38).addBox(-5, -9, -2, 10, 2, 8).texOffs(44, 25).addBox(-5, 6, -3, 10, 2, 9), PartPose.offset(0, 15, 0));
        cuerpo.addOrReplaceChild("frente", CubeListBuilder.create().texOffs(82, 25).addBox(-5.5f, -5, -4, 11, 6, 5).texOffs(104, 38).addBox(-5, 1, -4, 10, 3, 1).texOffs(114, 25).addBox(-6, -4, -4.4f, 3, 3, 2).texOffs(116, 0).addBox(3, -4, -4.4f, 3, 3, 2), PartPose.offsetAndRotation(0, -1, -5, 0.12f, 0, 0));
        cuerpo.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(0, 25).addBox(-6, 0, -9, 12, 3, 10).texOffs(26, 48).addBox(-6, -4, -9, 12, 4, 1).texOffs(52, 38).addBox(-5, -1, -7, 10, 1, 8), PartPose.offsetAndRotation(0, 4, -3, 0.5f, 0, 0));
        PartDefinition cola = cuerpo.addOrReplaceChild("cola", CubeListBuilder.create().texOffs(88, 0).addBox(-3.5f, -5, 0, 7, 9, 5).texOffs(36, 38).addBox(-2, -3, 5, 4, 6, 4), PartPose.offset(0, 0, 7));
        cola.addOrReplaceChild("aleta_cola", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5f, -8, 0, 1, 16, 9), PartPose.offset(0, 0, 8));
        cuerpo.addOrReplaceChild("dorsal", CubeListBuilder.create().texOffs(68, 0).addBox(-0.5f, -6, 0, 1, 7, 9), PartPose.offsetAndRotation(0, -9, 1, -0.25f, 0, 0));
        cuerpo.addOrReplaceChild("aleta_d", CubeListBuilder.create().texOffs(0, 48).addBox(-7, 0, -1, 7, 1, 6), PartPose.offsetAndRotation(-6, 2, 1, 0, 0.55f, 0.25f));
        PartDefinition cana = cuerpo.addOrReplaceChild("cana", CubeListBuilder.create().texOffs(112, 0).addBox(-0.5f, -11, -0.5f, 1, 11, 1), PartPose.offsetAndRotation(0, -8, -3, 0.95f, 0, 0));
        cana.addOrReplaceChild("farol", CubeListBuilder.create().texOffs(88, 38).addBox(-2, -2, -2, 4, 4, 4), PartPose.offsetAndRotation(0, -11, 0, -0.95f, 0, 0));
        cuerpo.addOrReplaceChild("aleta_i", CubeListBuilder.create().mirror().texOffs(0, 48).addBox(0, 0, -1, 7, 1, 6), PartPose.offsetAndRotation(6, 2, 1, 0, -0.55f, -0.25f));
        return LayerDefinition.create(malla, 128, 64);
    }

    static LayerDefinition cabeza() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition craneo = raiz.addOrReplaceChild("craneo", CubeListBuilder.create().texOffs(0, 0).addBox(-10, -10, -24, 20, 14, 28).texOffs(162, 42).addBox(-7, -13, -20, 14, 3, 24).texOffs(94, 73).addBox(-8, 4, -10, 16, 5, 14), PartPose.offset(0, 0, 0));
        PartDefinition morro = craneo.addOrReplaceChild("morro", CubeListBuilder.create().texOffs(88, 42).addBox(-8, -6, -20, 16, 9, 21).texOffs(38, 73).addBox(-5, -8, -17, 10, 2, 18).texOffs(16, 95).addBox(-8, 3, -20, 16, 6, 1).texOffs(222, 73).addBox(-8, 3, -12, 1, 5, 12).texOffs(196, 73).addBox(7, 3, -12, 1, 5, 12), PartPose.offsetAndRotation(0, -2, -23, 0.1f, 0, 0));
        craneo.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(96, 0).addBox(-8, 0, -33, 16, 5, 35).texOffs(0, 42).addBox(-7, -1, -31, 14, 1, 30).texOffs(50, 95).addBox(-8, -6, -33, 16, 6, 1).texOffs(0, 73).addBox(-8, -4, -26, 1, 4, 18).texOffs(218, 0).addBox(7, -4, -26, 1, 4, 18), PartPose.offsetAndRotation(0, 5, -8, 0.25f, 0, 0));
        craneo.addOrReplaceChild("ojo1_d", CubeListBuilder.create().texOffs(0, 95).addBox(-1, -2.5f, -3, 2, 5, 6), PartPose.offset(-10, -5, -17));
        craneo.addOrReplaceChild("ojo2_d", CubeListBuilder.create().texOffs(84, 95).addBox(-1, -1.5f, -2, 2, 3, 4), PartPose.offset(-10, -6, -8));
        craneo.addOrReplaceChild("cuerno1_d", CubeListBuilder.create().texOffs(198, 0).addBox(-2, -4, -2, 4, 24, 4), PartPose.offsetAndRotation(-7, -11, 0, 1.2733f, 0.25f, -0.175f));
        craneo.addOrReplaceChild("cuerno2_d", CubeListBuilder.create().texOffs(238, 42).addBox(-1.5f, -3, -1.5f, 3, 17, 3), PartPose.offsetAndRotation(-9, -5, 3, 1.1858f, 0.35f, -0.35f));
        craneo.addOrReplaceChild("aleta_d", CubeListBuilder.create().texOffs(154, 73).addBox(-20, -9, 0, 20, 18, 1), PartPose.offsetAndRotation(-9, 1, -2, 0, 0.45f, 0.35f));
        morro.addOrReplaceChild("bigote_d", CubeListBuilder.create().texOffs(214, 0).addBox(-0.5f, 0, -0.5f, 1, 22, 1), PartPose.offsetAndRotation(-7, 1, -15, 0.35f, 0.35f, 0.5f));
        craneo.addOrReplaceChild("ojo1_i", CubeListBuilder.create().mirror().texOffs(0, 95).addBox(-1, -2.5f, -3, 2, 5, 6), PartPose.offset(10, -5, -17));
        craneo.addOrReplaceChild("ojo2_i", CubeListBuilder.create().mirror().texOffs(84, 95).addBox(-1, -1.5f, -2, 2, 3, 4), PartPose.offset(10, -6, -8));
        craneo.addOrReplaceChild("cuerno1_i", CubeListBuilder.create().mirror().texOffs(198, 0).addBox(-2, -4, -2, 4, 24, 4), PartPose.offsetAndRotation(7, -11, 0, 1.2733f, -0.25f, 0.175f));
        craneo.addOrReplaceChild("cuerno2_i", CubeListBuilder.create().mirror().texOffs(238, 42).addBox(-1.5f, -3, -1.5f, 3, 17, 3), PartPose.offsetAndRotation(9, -5, 3, 1.1858f, -0.35f, 0.35f));
        craneo.addOrReplaceChild("aleta_i", CubeListBuilder.create().mirror().texOffs(154, 73).addBox(0, -9, 0, 20, 18, 1), PartPose.offsetAndRotation(9, 1, -2, 0, -0.45f, -0.35f));
        morro.addOrReplaceChild("bigote_i", CubeListBuilder.create().mirror().texOffs(214, 0).addBox(-0.5f, 0, -0.5f, 1, 22, 1), PartPose.offsetAndRotation(7, 1, -15, 0.35f, -0.35f, -0.5f));
        return LayerDefinition.create(malla, 256, 256);
    }

    static LayerDefinition cuerpo() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition anillo = raiz.addOrReplaceChild("anillo", CubeListBuilder.create().texOffs(0, 0).addBox(-9, -9, -12, 18, 18, 24).texOffs(72, 42).addBox(-6, -11, -11, 12, 2, 22).texOffs(0, 42).addBox(-7, 9, -11, 14, 2, 22).texOffs(166, 0).addBox(-9.5f, -2, -11, 1, 3, 22).texOffs(120, 0).addBox(8.5f, -2, -11, 1, 3, 22), PartPose.offset(0, 0, 0));
        anillo.addOrReplaceChild("cresta", CubeListBuilder.create().texOffs(84, 0).addBox(-0.5f, -13, -4, 1, 14, 17), PartPose.offsetAndRotation(0, -11, -4, -0.3f, 0, 0));
        anillo.addOrReplaceChild("pincho_d", CubeListBuilder.create().texOffs(212, 0).addBox(-9, -1, -1, 10, 2, 2), PartPose.offsetAndRotation(-8, 5, 0, 0, 0, 0.7f));
        anillo.addOrReplaceChild("pincho_i", CubeListBuilder.create().mirror().texOffs(212, 0).addBox(-1, -1, -1, 10, 2, 2), PartPose.offsetAndRotation(8, 5, 0, 0, 0, -0.7f));
        return LayerDefinition.create(malla, 256, 128);
    }

    static LayerDefinition cola() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition base = raiz.addOrReplaceChild("base", CubeListBuilder.create().texOffs(38, 0).addBox(-6, -6, -12, 12, 12, 18).texOffs(38, 48).addBox(-4, -4, 6, 8, 8, 14).texOffs(92, 78).addBox(-6.5f, -1, -11, 1, 2, 17).texOffs(82, 48).addBox(5.5f, -1, -11, 1, 2, 17), PartPose.offset(0, 0, 0));
        base.addOrReplaceChild("cresta", CubeListBuilder.create().texOffs(0, 48).addBox(-0.5f, -11, -4, 1, 12, 18), PartPose.offsetAndRotation(0, -6, -6, -0.25f, 0, 0));
        base.addOrReplaceChild("pala_d", CubeListBuilder.create().texOffs(0, 78).addBox(-26, 0, -3, 26, 1, 20), PartPose.offsetAndRotation(-2, 0, 16, 0, -0.45f, 0.08f));
        base.addOrReplaceChild("timon", CubeListBuilder.create().texOffs(0, 0).addBox(-0.5f, -15, 0, 1, 30, 18), PartPose.offset(0, 0, 16));
        base.addOrReplaceChild("pala_i", CubeListBuilder.create().mirror().texOffs(0, 78).addBox(0, 0, -3, 26, 1, 20), PartPose.offsetAndRotation(2, 0, 16, 0, 0.45f, -0.08f));
        return LayerDefinition.create(malla, 128, 128);
    }
}
