package com.voltaje.planeta.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Las formas de los bichos del Centro de la Tierra. Este archivo lo escribe herramientas/texturas/bichos_centro.py: los cambios, allí. */
final class MallasCentro {

    private MallasCentro() {
    }

    static LayerDefinition topo() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -4, -7, 10, 8, 13).texOffs(26, 21).addBox(-4, -5, -5, 8, 1, 9).texOffs(30, 32).addBox(-4, -3, 6, 8, 6, 2), PartPose.offset(0, 18, 0));
        PartDefinition cabeza = cuerpo.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(0, 21).addBox(-4, -3, -5, 8, 6, 5).texOffs(30, 41).addBox(-2, 0, -8, 4, 3, 3).texOffs(32, 48).addBox(-1.5f, 0, -9, 3, 2, 1).texOffs(40, 48).addBox(-1, 3, -8, 2, 1, 1), PartPose.offset(0, 0, -6));
        cabeza.addOrReplaceChild("ojo_d", CubeListBuilder.create().texOffs(60, 21).addBox(-0.5f, -0.5f, -0.4f, 1, 1, 1), PartPose.offset(-3, -1, -5));
        cabeza.addOrReplaceChild("casco", CubeListBuilder.create().texOffs(0, 32).addBox(-4.5f, -3, -3, 9, 3, 6).texOffs(44, 41).addBox(-3, -4, -2, 6, 1, 4).texOffs(10, 48).addBox(-4.5f, -0.6f, -5, 9, 1, 2).texOffs(0, 48).addBox(-1.5f, -3, -4.4f, 3, 3, 2), PartPose.offsetAndRotation(0, -3, -2, -0.1f, 0, 0));
        cuerpo.addOrReplaceChild("mano_d", CubeListBuilder.create().texOffs(46, 0).addBox(-3, -1, -3, 4, 3, 4).texOffs(14, 41).addBox(-3, 0, -7, 4, 2, 4), PartPose.offsetAndRotation(-5, 2, -4, 0, 0.25f, 0.1f));
        cuerpo.addOrReplaceChild("pie_d", CubeListBuilder.create().texOffs(50, 32).addBox(-1.5f, 0, -2, 3, 3, 4), PartPose.offsetAndRotation(-4, 3, 4, 0, 0.2f, 0));
        cuerpo.addOrReplaceChild("cola", CubeListBuilder.create().texOffs(0, 41).addBox(-0.5f, -0.5f, 0, 1, 1, 6), PartPose.offsetAndRotation(0, 0, 7, 0.3f, 0, 0));
        cabeza.addOrReplaceChild("ojo_i", CubeListBuilder.create().mirror().texOffs(60, 21).addBox(-0.5f, -0.5f, -0.4f, 1, 1, 1), PartPose.offset(3, -1, -5));
        cuerpo.addOrReplaceChild("mano_i", CubeListBuilder.create().mirror().texOffs(46, 0).addBox(-1, -1, -3, 4, 3, 4).texOffs(14, 41).addBox(-1, 0, -7, 4, 2, 4), PartPose.offsetAndRotation(5, 2, -4, 0, -0.25f, -0.1f));
        cuerpo.addOrReplaceChild("pie_i", CubeListBuilder.create().mirror().texOffs(50, 32).addBox(-1.5f, 0, -2, 3, 3, 4), PartPose.offsetAndRotation(4, 3, 4, 0, -0.2f, 0));
        return LayerDefinition.create(malla, 64, 64);
    }

    static LayerDefinition geodon() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition bola = raiz.addOrReplaceChild("bola", CubeListBuilder.create().texOffs(54, 0).addBox(-4, -5, -6, 8, 11, 12), PartPose.offset(0, 13, 0));
        bola.addOrReplaceChild("punta1", CubeListBuilder.create().texOffs(70, 35).addBox(-2, -6, -2, 4, 7, 4), PartPose.offsetAndRotation(0, -4, -2, 0.2f, 0, 0.1f));
        bola.addOrReplaceChild("punta2", CubeListBuilder.create().texOffs(108, 35).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(1, -3, 3, -0.35f, 0.3f, -0.15f));
        bola.addOrReplaceChild("punta3", CubeListBuilder.create().texOffs(0, 48).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(0, 0, -5, 1.1f, 0, 0));
        bola.addOrReplaceChild("concha_d", CubeListBuilder.create().texOffs(0, 0).addBox(-9, -17, -9, 9, 17, 18).texOffs(94, 0).addBox(-10, -14, -6, 1, 11, 12).texOffs(0, 35).addBox(-7, -18, -6, 7, 1, 12).texOffs(54, 35).addBox(-7, -15, -10, 7, 12, 1).texOffs(38, 35).addBox(-7, -15, 9, 7, 12, 1), PartPose.offset(0, 8, 0));
        raiz.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(86, 35).addBox(-3, -3, -4, 6, 5, 5).texOffs(120, 35).addBox(-3.4f, -2, -4.4f, 2, 2, 1).texOffs(120, 0).addBox(1.4f, -2, -4.4f, 2, 2, 1), PartPose.offset(0, 15, -9));
        raiz.addOrReplaceChild("pata1_d", CubeListBuilder.create().texOffs(28, 48).addBox(-2, 0, -2, 4, 4, 4), PartPose.offset(-6, 20, -5));
        raiz.addOrReplaceChild("pata2_d", CubeListBuilder.create().texOffs(12, 48).addBox(-2, 0, -2, 4, 4, 4), PartPose.offset(-6, 20, 5));
        bola.addOrReplaceChild("concha_i", CubeListBuilder.create().mirror().texOffs(0, 0).addBox(0, -17, -9, 9, 17, 18).texOffs(94, 0).addBox(9, -14, -6, 1, 11, 12).texOffs(0, 35).addBox(0, -18, -6, 7, 1, 12).texOffs(54, 35).addBox(0, -15, -10, 7, 12, 1).texOffs(38, 35).addBox(0, -15, 9, 7, 12, 1), PartPose.offset(0, 8, 0));
        raiz.addOrReplaceChild("pata1_i", CubeListBuilder.create().mirror().texOffs(28, 48).addBox(-2, 0, -2, 4, 4, 4), PartPose.offset(6, 20, -5));
        raiz.addOrReplaceChild("pata2_i", CubeListBuilder.create().mirror().texOffs(12, 48).addBox(-2, 0, -2, 4, 4, 4), PartPose.offset(6, 20, 5));
        return LayerDefinition.create(malla, 128, 128);
    }

    static LayerDefinition escorpion() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -4, -10, 16, 8, 19).texOffs(12, 43).addBox(-7, -6, -9, 14, 2, 6).texOffs(150, 43).addBox(-6, -6, -2, 12, 2, 5).texOffs(226, 43).addBox(-5, -6, 4, 10, 2, 4).texOffs(102, 0).addBox(-7, 4, -9, 14, 1, 17), PartPose.offset(0, 14, 0));
        cuerpo.addOrReplaceChild("lomo1", CubeListBuilder.create().texOffs(236, 0).addBox(-2, -8, -2, 4, 9, 4), PartPose.offsetAndRotation(0, -6, -5, -0.35f, 0, 0));
        cuerpo.addOrReplaceChild("lomo2_d", CubeListBuilder.create().texOffs(238, 27).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(-5, -5, -3, -0.3f, 0, -0.5f));
        cuerpo.addOrReplaceChild("lomo3_d", CubeListBuilder.create().texOffs(0, 43).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(-4, -5, 3, -0.55f, 0, -0.42f));
        PartDefinition cabeza = cuerpo.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(202, 27).addBox(-6, -3, -5, 12, 6, 6).texOffs(128, 52).addBox(-5, -4, -4, 10, 1, 4).texOffs(164, 52).addBox(-5, -2, -5.5f, 3, 2, 1).texOffs(156, 52).addBox(2, -2, -5.5f, 3, 2, 1).texOffs(172, 52).addBox(-1.5f, -3, -5.5f, 3, 1, 1), PartPose.offset(0, 0, -10));
        cabeza.addOrReplaceChild("colmillo_d", CubeListBuilder.create().texOffs(184, 43).addBox(-1.5f, -1, -4, 3, 3, 4), PartPose.offsetAndRotation(-2, 2, -5, 0.1f, 0, 0));
        PartDefinition brazo_d = cuerpo.addOrReplaceChild("brazo_d", CubeListBuilder.create().texOffs(32, 27).addBox(-2, -2, -11, 4, 4, 12), PartPose.offsetAndRotation(-7, 1, -8, 0, 0.75f, 0));
        PartDefinition mano_d = brazo_d.addOrReplaceChild("mano_d", CubeListBuilder.create().texOffs(164, 0).addBox(-5, -4, -8, 9, 8, 9).texOffs(52, 43).addBox(-4, -5, -7, 7, 1, 7).texOffs(96, 27).addBox(-5, -3, -17, 4, 6, 9), PartPose.offsetAndRotation(0, 0, -10, 0, -1.05f, 0));
        mano_d.addOrReplaceChild("dedo_d", CubeListBuilder.create().texOffs(178, 27).addBox(-1, -2.5f, -9, 3, 5, 9), PartPose.offset(2.5f, 0, -7));
        PartDefinition pata1_d = cuerpo.addOrReplaceChild("pata1_d", CubeListBuilder.create().texOffs(96, 52).addBox(-12, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(-7, 1, -6, 0, -0.5f, 0.55f));
        PartDefinition pata2_d = cuerpo.addOrReplaceChild("pata2_d", CubeListBuilder.create().texOffs(64, 52).addBox(-12, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(-7, 1, -2, 0, -0.15f, 0.55f));
        PartDefinition pata3_d = cuerpo.addOrReplaceChild("pata3_d", CubeListBuilder.create().texOffs(32, 52).addBox(-12, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(-7, 1, 2, 0, 0.2f, 0.55f));
        PartDefinition pata4_d = cuerpo.addOrReplaceChild("pata4_d", CubeListBuilder.create().texOffs(0, 52).addBox(-12, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(-7, 1, 6, 0, 0.55f, 0.55f));
        pata1_d.addOrReplaceChild("tibia1_d", CubeListBuilder.create().texOffs(94, 0).addBox(-1.4f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(-11.5f, 0, 0, 0, 0, -0.8f));
        pata2_d.addOrReplaceChild("tibia2_d", CubeListBuilder.create().texOffs(86, 0).addBox(-1.4f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(-11.5f, 0, 0, 0, 0, -0.8f));
        pata3_d.addOrReplaceChild("tibia3_d", CubeListBuilder.create().texOffs(78, 0).addBox(-1.4f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(-11.5f, 0, 0, 0, 0, -0.8f));
        pata4_d.addOrReplaceChild("tibia4_d", CubeListBuilder.create().texOffs(70, 0).addBox(-1.4f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(-11.5f, 0, 0, 0, 0, -0.8f));
        PartDefinition cola1 = cuerpo.addOrReplaceChild("cola1", CubeListBuilder.create().texOffs(200, 0).addBox(-4, -3, -1, 8, 6, 10).texOffs(80, 43).addBox(-3, -4, 1, 6, 1, 7), PartPose.offsetAndRotation(0, -2, 8, 0.55f, 0, 0));
        PartDefinition cola2 = cola1.addOrReplaceChild("cola2", CubeListBuilder.create().texOffs(0, 27).addBox(-3, -3, -1, 6, 6, 10).texOffs(128, 43).addBox(-2, -4, 1, 4, 1, 7), PartPose.offsetAndRotation(0, 0, 9, 0.62f, 0, 0));
        PartDefinition cola3 = cola2.addOrReplaceChild("cola3", CubeListBuilder.create().texOffs(64, 27).addBox(-3, -2.5f, -1, 6, 5, 10).texOffs(106, 43).addBox(-2, -3.5f, 1, 4, 1, 7), PartPose.offsetAndRotation(0, 0, 9, 0.8f, 0, 0));
        PartDefinition cola4 = cola3.addOrReplaceChild("cola4", CubeListBuilder.create().texOffs(122, 27).addBox(-2.5f, -2.5f, -1, 5, 5, 9), PartPose.offsetAndRotation(0, 0, 9, 0.8f, 0, 0));
        cola4.addOrReplaceChild("bulbo", CubeListBuilder.create().texOffs(150, 27).addBox(-3.5f, -3.5f, -1, 7, 7, 7).texOffs(212, 43).addBox(-2, -2, 6, 4, 4, 3).texOffs(198, 43).addBox(-1, -1, 9, 2, 2, 5), PartPose.offsetAndRotation(0, 0, 8, 0.55f, 0, 0));
        cuerpo.addOrReplaceChild("lomo2_i", CubeListBuilder.create().mirror().texOffs(238, 27).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(5, -5, -3, -0.3f, 0, 0.5f));
        cuerpo.addOrReplaceChild("lomo3_i", CubeListBuilder.create().mirror().texOffs(0, 43).addBox(-1.5f, -5, -1.5f, 3, 6, 3), PartPose.offsetAndRotation(4, -5, 3, -0.55f, 0, 0.42f));
        cabeza.addOrReplaceChild("colmillo_i", CubeListBuilder.create().mirror().texOffs(184, 43).addBox(-1.5f, -1, -4, 3, 3, 4), PartPose.offsetAndRotation(2, 2, -5, 0.1f, 0, 0));
        PartDefinition brazo_i = cuerpo.addOrReplaceChild("brazo_i", CubeListBuilder.create().mirror().texOffs(32, 27).addBox(-2, -2, -11, 4, 4, 12), PartPose.offsetAndRotation(7, 1, -8, 0, -0.75f, 0));
        PartDefinition mano_i = brazo_i.addOrReplaceChild("mano_i", CubeListBuilder.create().mirror().texOffs(164, 0).addBox(-4, -4, -8, 9, 8, 9).texOffs(52, 43).addBox(-3, -5, -7, 7, 1, 7).texOffs(96, 27).addBox(1, -3, -17, 4, 6, 9), PartPose.offsetAndRotation(0, 0, -10, 0, 1.05f, 0));
        mano_i.addOrReplaceChild("dedo_i", CubeListBuilder.create().mirror().texOffs(178, 27).addBox(-2, -2.5f, -9, 3, 5, 9), PartPose.offset(-2.5f, 0, -7));
        PartDefinition pata1_i = cuerpo.addOrReplaceChild("pata1_i", CubeListBuilder.create().mirror().texOffs(96, 52).addBox(-1, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(7, 1, -6, 0, 0.5f, -0.55f));
        PartDefinition pata2_i = cuerpo.addOrReplaceChild("pata2_i", CubeListBuilder.create().mirror().texOffs(64, 52).addBox(-1, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(7, 1, -2, 0, 0.15f, -0.55f));
        PartDefinition pata3_i = cuerpo.addOrReplaceChild("pata3_i", CubeListBuilder.create().mirror().texOffs(32, 52).addBox(-1, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(7, 1, 2, 0, -0.2f, -0.55f));
        PartDefinition pata4_i = cuerpo.addOrReplaceChild("pata4_i", CubeListBuilder.create().mirror().texOffs(0, 52).addBox(-1, -1.5f, -1.5f, 13, 3, 3), PartPose.offsetAndRotation(7, 1, 6, 0, -0.55f, -0.55f));
        pata1_i.addOrReplaceChild("tibia1_i", CubeListBuilder.create().mirror().texOffs(94, 0).addBox(-0.6f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(11.5f, 0, 0, 0, 0, 0.8f));
        pata2_i.addOrReplaceChild("tibia2_i", CubeListBuilder.create().mirror().texOffs(86, 0).addBox(-0.6f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(11.5f, 0, 0, 0, 0, 0.8f));
        pata3_i.addOrReplaceChild("tibia3_i", CubeListBuilder.create().mirror().texOffs(78, 0).addBox(-0.6f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(11.5f, 0, 0, 0, 0, 0.8f));
        pata4_i.addOrReplaceChild("tibia4_i", CubeListBuilder.create().mirror().texOffs(70, 0).addBox(-0.6f, -1, -1, 2, 17, 2), PartPose.offsetAndRotation(11.5f, 0, 0, 0, 0, 0.8f));
        return LayerDefinition.create(malla, 256, 128);
    }
}
