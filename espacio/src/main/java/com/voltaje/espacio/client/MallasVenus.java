package com.voltaje.espacio.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Las formas de los bichos de Venus. Este archivo lo escribe herramientas/texturas/bichos_venus.py: los cambios, allí. */
final class MallasVenus {

    private MallasVenus() {
    }

    static LayerDefinition cangrejo() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0).addBox(-7, -4, -6, 14, 7, 13).texOffs(0, 20).addBox(-5, -7, -4, 10, 3, 9).texOffs(0, 32).addBox(-3, -9, -1, 5, 2, 5).texOffs(38, 20).addBox(-5, 3, -5, 10, 1, 10).texOffs(86, 32).addBox(-4, 0, -7, 8, 3, 1), PartPose.offset(0, 16, 0));
        cuerpo.addOrReplaceChild("ojo_d", CubeListBuilder.create().texOffs(112, 20).addBox(-0.5f, -5, -0.5f, 1, 5, 1).texOffs(116, 20).addBox(-1, -7, -1, 2, 2, 2), PartPose.offsetAndRotation(-2, -4, -5, 0.15f, 0, -0.15f));
        PartDefinition pinza_d = cuerpo.addOrReplaceChild("pinza_d", CubeListBuilder.create().texOffs(108, 0).addBox(-1.5f, -1.5f, -6, 3, 3, 7), PartPose.offsetAndRotation(-5, 1, -5, 0, 0.65f, 0));
        PartDefinition mano_d = pinza_d.addOrReplaceChild("mano_d", CubeListBuilder.create().texOffs(54, 0).addBox(-4, -3, -8, 7, 6, 8).texOffs(96, 20).addBox(-4, -2, -14, 2, 4, 6), PartPose.offsetAndRotation(0, 0, -5, 0, -0.8f, 0));
        mano_d.addOrReplaceChild("dedo_d", CubeListBuilder.create().texOffs(78, 20).addBox(-1, -1.5f, -7, 2, 3, 7), PartPose.offset(2, 0, -7));
        PartDefinition pata1_d = cuerpo.addOrReplaceChild("pata1_d", CubeListBuilder.create().texOffs(64, 32).addBox(-7, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(-6, 1, -2, 0, -0.4f, 0.42f));
        PartDefinition pata2_d = cuerpo.addOrReplaceChild("pata2_d", CubeListBuilder.create().texOffs(42, 32).addBox(-7, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(-6, 1, 1.5f, 0, 0, 0.42f));
        PartDefinition pata3_d = cuerpo.addOrReplaceChild("pata3_d", CubeListBuilder.create().texOffs(20, 32).addBox(-7, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(-6, 1, 5, 0, 0.4f, 0.42f));
        pata1_d.addOrReplaceChild("tibia1_d", CubeListBuilder.create().texOffs(100, 0).addBox(-1, -1.4f, -1, 2, 11, 2), PartPose.offsetAndRotation(-6.5f, 0, 0, 0, 0, -0.24f));
        pata2_d.addOrReplaceChild("tibia2_d", CubeListBuilder.create().texOffs(92, 0).addBox(-1, -1.4f, -1, 2, 11, 2), PartPose.offsetAndRotation(-6.5f, 0, 0, 0, 0, -0.24f));
        pata3_d.addOrReplaceChild("tibia3_d", CubeListBuilder.create().texOffs(84, 0).addBox(-1, -1.4f, -1, 2, 11, 2), PartPose.offsetAndRotation(-6.5f, 0, 0, 0, 0, -0.24f));
        cuerpo.addOrReplaceChild("ojo_i", CubeListBuilder.create().mirror().texOffs(112, 20).addBox(-0.5f, -5, -0.5f, 1, 5, 1).texOffs(116, 20).addBox(-1, -7, -1, 2, 2, 2), PartPose.offsetAndRotation(2, -4, -5, 0.15f, 0, 0.15f));
        PartDefinition pinza_i = cuerpo.addOrReplaceChild("pinza_i", CubeListBuilder.create().mirror().texOffs(108, 0).addBox(-1.5f, -1.5f, -6, 3, 3, 7), PartPose.offsetAndRotation(5, 1, -5, 0, -0.65f, 0));
        PartDefinition mano_i = pinza_i.addOrReplaceChild("mano_i", CubeListBuilder.create().mirror().texOffs(54, 0).addBox(-3, -3, -8, 7, 6, 8).texOffs(96, 20).addBox(2, -2, -14, 2, 4, 6), PartPose.offsetAndRotation(0, 0, -5, 0, 0.8f, 0));
        mano_i.addOrReplaceChild("dedo_i", CubeListBuilder.create().mirror().texOffs(78, 20).addBox(-1, -1.5f, -7, 2, 3, 7), PartPose.offset(-2, 0, -7));
        PartDefinition pata1_i = cuerpo.addOrReplaceChild("pata1_i", CubeListBuilder.create().mirror().texOffs(64, 32).addBox(-1, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(6, 1, -2, 0, 0.4f, -0.42f));
        PartDefinition pata2_i = cuerpo.addOrReplaceChild("pata2_i", CubeListBuilder.create().mirror().texOffs(42, 32).addBox(-1, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(6, 1, 1.5f, 0, 0, -0.42f));
        PartDefinition pata3_i = cuerpo.addOrReplaceChild("pata3_i", CubeListBuilder.create().mirror().texOffs(20, 32).addBox(-1, -1.5f, -1.5f, 8, 3, 3), PartPose.offsetAndRotation(6, 1, 5, 0, -0.4f, -0.42f));
        pata1_i.addOrReplaceChild("tibia1_i", CubeListBuilder.create().mirror().texOffs(100, 0).addBox(-1, -1.4f, -1, 2, 11, 2), PartPose.offsetAndRotation(6.5f, 0, 0, 0, 0, 0.24f));
        pata2_i.addOrReplaceChild("tibia2_i", CubeListBuilder.create().mirror().texOffs(92, 0).addBox(-1, -1.4f, -1, 2, 11, 2), PartPose.offsetAndRotation(6.5f, 0, 0, 0, 0, 0.24f));
        pata3_i.addOrReplaceChild("tibia3_i", CubeListBuilder.create().mirror().texOffs(84, 0).addBox(-1, -1.4f, -1, 2, 11, 2), PartPose.offsetAndRotation(6.5f, 0, 0, 0, 0, 0.24f));
        return LayerDefinition.create(malla, 128, 64);
    }

    static LayerDefinition manta() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0).addBox(-7, -3, -12, 14, 6, 24).texOffs(0, 30).addBox(-5, -4, -10, 10, 1, 20).texOffs(72, 51).addBox(-6, -2, -16, 12, 4, 4), PartPose.offset(0, 16, 0));
        cuerpo.addOrReplaceChild("ojo_d", CubeListBuilder.create().texOffs(128, 51).addBox(-1, -1, -1, 2, 2, 3), PartPose.offset(-6.6f, -0.5f, -12.5f));
        cuerpo.addOrReplaceChild("cuerno_d", CubeListBuilder.create().texOffs(210, 30).addBox(-1.5f, -1, -8, 3, 3, 8), PartPose.offsetAndRotation(-5, 0, -14, 0.15f, 0.12f, 0));
        PartDefinition ala1_d = cuerpo.addOrReplaceChild("ala1_d", CubeListBuilder.create().texOffs(76, 0).addBox(-13, -2, -10, 13, 4, 21), PartPose.offset(-6, 0, -1));
        PartDefinition ala2_d = ala1_d.addOrReplaceChild("ala2_d", CubeListBuilder.create().texOffs(60, 30).addBox(-11, -1.5f, -7, 11, 3, 15), PartPose.offset(-13, 0, 1));
        ala2_d.addOrReplaceChild("ala3_d", CubeListBuilder.create().texOffs(170, 30).addBox(-11, -1, -4, 11, 2, 9), PartPose.offset(-11, 0, 1));
        PartDefinition cola1 = cuerpo.addOrReplaceChild("cola1", CubeListBuilder.create().texOffs(112, 30).addBox(-1.5f, -1.5f, 0, 3, 3, 12), PartPose.offset(0, 0, 11));
        PartDefinition cola2 = cola1.addOrReplaceChild("cola2", CubeListBuilder.create().texOffs(206, 0).addBox(-1, -1, 0, 2, 2, 13), PartPose.offset(0, 0, 12));
        cola2.addOrReplaceChild("cola3", CubeListBuilder.create().texOffs(142, 30).addBox(-0.5f, -0.5f, 0, 1, 1, 13).texOffs(236, 0).addBox(-0.5f, -4, 8, 1, 8, 6), PartPose.offset(0, 0, 13));
        cuerpo.addOrReplaceChild("silla", CubeListBuilder.create().texOffs(144, 0).addBox(-5, -1, -9, 10, 1, 21).texOffs(104, 51).addBox(-5, -4, -1, 10, 3, 2).texOffs(232, 30).addBox(-5, -4, 11, 10, 3, 2).texOffs(36, 51).addBox(-8, 0, -6, 16, 8, 2).texOffs(0, 51).addBox(-8, 0, 7, 16, 8, 2).texOffs(142, 51).addBox(-4, -4, -9, 8, 1, 1).texOffs(138, 51).addBox(-4, -3, -9, 1, 3, 1).texOffs(250, 0).addBox(3, -3, -9, 1, 3, 1), PartPose.offset(0, -4, 0));
        cuerpo.addOrReplaceChild("ojo_i", CubeListBuilder.create().mirror().texOffs(128, 51).addBox(-1, -1, -1, 2, 2, 3), PartPose.offset(6.6f, -0.5f, -12.5f));
        cuerpo.addOrReplaceChild("cuerno_i", CubeListBuilder.create().mirror().texOffs(210, 30).addBox(-1.5f, -1, -8, 3, 3, 8), PartPose.offsetAndRotation(5, 0, -14, 0.15f, -0.12f, 0));
        PartDefinition ala1_i = cuerpo.addOrReplaceChild("ala1_i", CubeListBuilder.create().mirror().texOffs(76, 0).addBox(0, -2, -10, 13, 4, 21), PartPose.offset(6, 0, -1));
        PartDefinition ala2_i = ala1_i.addOrReplaceChild("ala2_i", CubeListBuilder.create().mirror().texOffs(60, 30).addBox(0, -1.5f, -7, 11, 3, 15), PartPose.offset(13, 0, 1));
        ala2_i.addOrReplaceChild("ala3_i", CubeListBuilder.create().mirror().texOffs(170, 30).addBox(0, -1, -4, 11, 2, 9), PartPose.offset(11, 0, 1));
        return LayerDefinition.create(malla, 256, 128);
    }

    static LayerDefinition coloso() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cadera = raiz.addOrReplaceChild("cadera", CubeListBuilder.create().texOffs(192, 33).addBox(-7, -4, -5, 14, 8, 10), PartPose.offset(0, 4, 0));
        PartDefinition torso = cadera.addOrReplaceChild("torso", CubeListBuilder.create().texOffs(144, 33).addBox(-7, -7, -5, 14, 8, 10).texOffs(0, 0).addBox(-13, -25, -7, 26, 19, 14).texOffs(0, 72).addBox(-11, -27, -6, 22, 2, 12).texOffs(112, 54).addBox(-7, -22, -7.4f, 14, 15, 1), PartPose.offset(0, -3, 0));
        torso.addOrReplaceChild("nucleo", CubeListBuilder.create().texOffs(104, 72).addBox(-4, -4, -2, 8, 8, 4).texOffs(224, 54).addBox(-3, -5, -1.5f, 6, 10, 3), PartPose.offset(0, -14.5f, -7));
        torso.addOrReplaceChild("placa_d", CubeListBuilder.create().texOffs(48, 33).addBox(0, -9, -3, 9, 18, 3), PartPose.offset(-9, -14.5f, -7));
        PartDefinition cabeza = torso.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(0, 54).addBox(-5, -9, -6, 10, 8, 10).texOffs(128, 72).addBox(-6, -10, -7, 12, 3, 6).texOffs(224, 72).addBox(-4, -6, -6.5f, 3, 2, 1).texOffs(216, 72).addBox(1, -6, -6.5f, 3, 2, 1).texOffs(164, 72).addBox(-4, -1, -5, 8, 1, 7), PartPose.offset(0, -24, -4));
        cabeza.addOrReplaceChild("cresta1", CubeListBuilder.create().texOffs(240, 33).addBox(-2, -7, -2, 4, 8, 4), PartPose.offsetAndRotation(0, -9, 1, -0.5f, 0, 0));
        cabeza.addOrReplaceChild("cresta2_d", CubeListBuilder.create().texOffs(242, 54).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(-4, -8, 1, -0.45f, 0, -0.45f));
        cabeza.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(68, 72).addBox(-5, 0, -6, 10, 4, 8).texOffs(194, 72).addBox(-5, -2, -6, 10, 2, 1), PartPose.offset(0, -1, -1));
        torso.addOrReplaceChild("col1", CubeListBuilder.create().texOffs(128, 0).addBox(-3, -16, -3, 6, 18, 6), PartPose.offsetAndRotation(0, -22, 5, -0.85f, 0, 0));
        torso.addOrReplaceChild("col2_d", CubeListBuilder.create().texOffs(230, 0).addBox(-3, -14, -3, 6, 16, 6), PartPose.offsetAndRotation(-7, -20, 5, -0.95f, 0.1f, -0.35f));
        torso.addOrReplaceChild("col3_d", CubeListBuilder.create().texOffs(72, 33).addBox(-2.5f, -12, -2.5f, 5, 14, 5), PartPose.offsetAndRotation(-3, -14, 6, -1.15f, 0, -0.15f));
        torso.addOrReplaceChild("col4_d", CubeListBuilder.create().texOffs(142, 54).addBox(-2.5f, -9, -2.5f, 5, 11, 5), PartPose.offsetAndRotation(-9, -12, 5, -1.2f, 0.2f, -0.45f));
        PartDefinition brazo_d = torso.addOrReplaceChild("brazo_d", CubeListBuilder.create().texOffs(80, 0).addBox(-8, -7, -7, 10, 12, 14).texOffs(162, 54).addBox(-9, -9, -6, 9, 3, 12).texOffs(40, 54).addBox(-6, 4, -4, 8, 10, 8), PartPose.offset(-14, -19, 0));
        brazo_d.addOrReplaceChild("hombro_d", CubeListBuilder.create().texOffs(204, 54).addBox(-2.5f, -9, -2.5f, 5, 10, 5), PartPose.offsetAndRotation(-5, -8, 0, 0, 0, -0.5f));
        brazo_d.addOrReplaceChild("antebrazo_d", CubeListBuilder.create().texOffs(152, 0).addBox(-5, 0, -5, 10, 13, 10).texOffs(0, 33).addBox(-6, 12, -6, 12, 9, 12), PartPose.offset(-2, 13, 0));
        PartDefinition pierna_d = raiz.addOrReplaceChild("pierna_d", CubeListBuilder.create().texOffs(192, 0).addBox(-5, -1, -5, 9, 12, 10), PartPose.offset(-6, 4, 0));
        pierna_d.addOrReplaceChild("pie_d", CubeListBuilder.create().texOffs(72, 54).addBox(-5, 0, -5, 10, 7, 10).texOffs(92, 33).addBox(-6, 6, -8, 12, 4, 14), PartPose.offset(-0.5f, 10, 0));
        torso.addOrReplaceChild("placa_i", CubeListBuilder.create().mirror().texOffs(48, 33).addBox(-9, -9, -3, 9, 18, 3), PartPose.offset(9, -14.5f, -7));
        cabeza.addOrReplaceChild("cresta2_i", CubeListBuilder.create().mirror().texOffs(242, 54).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(4, -8, 1, -0.45f, 0, 0.45f));
        torso.addOrReplaceChild("col2_i", CubeListBuilder.create().mirror().texOffs(230, 0).addBox(-3, -14, -3, 6, 16, 6), PartPose.offsetAndRotation(7, -20, 5, -0.95f, -0.1f, 0.35f));
        torso.addOrReplaceChild("col3_i", CubeListBuilder.create().mirror().texOffs(72, 33).addBox(-2.5f, -12, -2.5f, 5, 14, 5), PartPose.offsetAndRotation(3, -14, 6, -1.15f, 0, 0.15f));
        torso.addOrReplaceChild("col4_i", CubeListBuilder.create().mirror().texOffs(142, 54).addBox(-2.5f, -9, -2.5f, 5, 11, 5), PartPose.offsetAndRotation(9, -12, 5, -1.2f, -0.2f, 0.45f));
        PartDefinition brazo_i = torso.addOrReplaceChild("brazo_i", CubeListBuilder.create().mirror().texOffs(80, 0).addBox(-2, -7, -7, 10, 12, 14).texOffs(162, 54).addBox(0, -9, -6, 9, 3, 12).texOffs(40, 54).addBox(-2, 4, -4, 8, 10, 8), PartPose.offset(14, -19, 0));
        brazo_i.addOrReplaceChild("hombro_i", CubeListBuilder.create().mirror().texOffs(204, 54).addBox(-2.5f, -9, -2.5f, 5, 10, 5), PartPose.offsetAndRotation(5, -8, 0, 0, 0, 0.5f));
        brazo_i.addOrReplaceChild("antebrazo_i", CubeListBuilder.create().mirror().texOffs(152, 0).addBox(-5, 0, -5, 10, 13, 10).texOffs(0, 33).addBox(-6, 12, -6, 12, 9, 12), PartPose.offset(2, 13, 0));
        PartDefinition pierna_i = raiz.addOrReplaceChild("pierna_i", CubeListBuilder.create().mirror().texOffs(192, 0).addBox(-4, -1, -5, 9, 12, 10), PartPose.offset(6, 4, 0));
        pierna_i.addOrReplaceChild("pie_i", CubeListBuilder.create().mirror().texOffs(72, 54).addBox(-5, 0, -5, 10, 7, 10).texOffs(92, 33).addBox(-6, 6, -8, 12, 4, 14), PartPose.offset(0.5f, 10, 0));
        return LayerDefinition.create(malla, 256, 256);
    }
}
