package com.voltaje.espacio.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Las formas de los selenitas. Este archivo lo escribe herramientas/texturas/bichos.py: los cambios, allí. */
final class MallasAlien {

    private MallasAlien() {
    }

    static LayerDefinition larva() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cabeza = raiz.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(44, 0).addBox(-3, -3, -4, 6, 5, 4).texOffs(32, 11).addBox(-3, -3, -5, 2, 2, 2).texOffs(24, 11).addBox(1, -3, -5, 2, 2, 2), PartPose.offset(0, 20.5f, -4));
        cabeza.addOrReplaceChild("pinza_d", CubeListBuilder.create().texOffs(16, 11).addBox(-1, -0.5f, -3, 1, 1, 3), PartPose.offsetAndRotation(-2, 1, -4, 0, -0.3f, 0));
        PartDefinition seg1 = raiz.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -4, 0, 8, 7, 4), PartPose.offset(0, 20, -4));
        PartDefinition seg2 = seg1.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(24, 0).addBox(-3, -3, 0, 6, 6, 4), PartPose.offset(0, 0.5f, 4));
        seg2.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(0, 11).addBox(-2, -2, 0, 4, 4, 4), PartPose.offset(0, 0.5f, 4));
        raiz.addOrReplaceChild("pata1_d", CubeListBuilder.create().texOffs(48, 11).addBox(-1, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(-3, 21.5f, -3, 0, 0, 0.5f));
        raiz.addOrReplaceChild("pata2_d", CubeListBuilder.create().texOffs(44, 11).addBox(-1, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(-3, 21.5f, -1, 0, 0, 0.5f));
        raiz.addOrReplaceChild("pata3_d", CubeListBuilder.create().texOffs(40, 11).addBox(-1, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(-3, 21.5f, 2, 0, 0, 0.5f));
        cabeza.addOrReplaceChild("pinza_i", CubeListBuilder.create().mirror().texOffs(16, 11).addBox(0, -0.5f, -3, 1, 1, 3), PartPose.offsetAndRotation(2, 1, -4, 0, 0.3f, 0));
        raiz.addOrReplaceChild("pata1_i", CubeListBuilder.create().mirror().texOffs(48, 11).addBox(0, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(3, 21.5f, -3, 0, 0, -0.5f));
        raiz.addOrReplaceChild("pata2_i", CubeListBuilder.create().mirror().texOffs(44, 11).addBox(0, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(3, 21.5f, -1, 0, 0, -0.5f));
        raiz.addOrReplaceChild("pata3_i", CubeListBuilder.create().mirror().texOffs(40, 11).addBox(0, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(3, 21.5f, 2, 0, 0, -0.5f));
        return LayerDefinition.create(malla, 64, 32);
    }

    static LayerDefinition selenita() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(32, 0).addBox(-4, -7, -3, 8, 9, 6).texOffs(52, 15).addBox(-5, -8, 1, 10, 7, 3).texOffs(0, 28).addBox(-1, -6, -4, 2, 7, 1), PartPose.offsetAndRotation(0, 3, 0, 0.18f, 0, 0));
        cuerpo.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 15).addBox(-3, 0, -1, 6, 7, 6).texOffs(92, 0).addBox(-4, 5, 0, 8, 7, 7).texOffs(98, 15).addBox(-2, 11, 2, 4, 4, 4), PartPose.offsetAndRotation(0, 1, 1, 0.75f, 0, 0));
        PartDefinition cabeza = cuerpo.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -7, -6, 8, 7, 8).texOffs(60, 0).addBox(-3, -10, -3, 6, 4, 10).texOffs(20, 28).addBox(-5, -6, -7, 4, 4, 3).texOffs(6, 28).addBox(1, -6, -7, 4, 4, 3).texOffs(54, 28).addBox(-2, -1, -8, 4, 2, 4), PartPose.offset(0, -7, -1));
        cabeza.addOrReplaceChild("antena_d", CubeListBuilder.create().texOffs(94, 15).addBox(-0.5f, -8, -0.5f, 1, 8, 1).texOffs(70, 28).addBox(-1, -10, -1, 2, 2, 2), PartPose.offsetAndRotation(-2, -9, -2, -0.5f, 0, -0.35f));
        PartDefinition brazo_d = cuerpo.addOrReplaceChild("brazo_d", CubeListBuilder.create().texOffs(78, 15).addBox(-1, -1, -1, 2, 8, 2).texOffs(114, 15).addBox(-2, -2, -2, 3, 4, 4), PartPose.offsetAndRotation(-5, -5, -1, -0.55f, 0, 0.35f));
        brazo_d.addOrReplaceChild("guadana_d", CubeListBuilder.create().texOffs(36, 15).addBox(-1, 0, -1, 2, 9, 2).texOffs(122, 0).addBox(-0.5f, 2, 1, 1, 10, 2), PartPose.offsetAndRotation(0, 7, 0, -1.25f, 0, -0.2f));
        cuerpo.addOrReplaceChild("bracito_d", CubeListBuilder.create().texOffs(34, 28).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(-3, 0, -3, -1, 0.3f, 0.2f));
        PartDefinition pierna_d = raiz.addOrReplaceChild("pierna_d", CubeListBuilder.create().texOffs(24, 15).addBox(-1.5f, -1, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(-3, 5, 1, -0.6f, 0, 0.08f));
        PartDefinition espinilla_d = pierna_d.addOrReplaceChild("espinilla_d", CubeListBuilder.create().texOffs(44, 15).addBox(-1, 0, -1, 2, 9, 2), PartPose.offsetAndRotation(0, 7, 0, 1.3f, 0, 0));
        espinilla_d.addOrReplaceChild("pie_d", CubeListBuilder.create().texOffs(86, 15).addBox(-1, 0, -1, 2, 7, 2).texOffs(38, 28).addBox(-1.5f, 5.6f, -4, 3, 1, 5), PartPose.offsetAndRotation(0, 8, 0, -0.7f, 0, -0.08f));
        cabeza.addOrReplaceChild("antena_i", CubeListBuilder.create().mirror().texOffs(94, 15).addBox(-0.5f, -8, -0.5f, 1, 8, 1).texOffs(70, 28).addBox(-1, -10, -1, 2, 2, 2), PartPose.offsetAndRotation(2, -9, -2, -0.5f, 0, 0.35f));
        PartDefinition brazo_i = cuerpo.addOrReplaceChild("brazo_i", CubeListBuilder.create().mirror().texOffs(78, 15).addBox(-1, -1, -1, 2, 8, 2).texOffs(114, 15).addBox(-1, -2, -2, 3, 4, 4), PartPose.offsetAndRotation(5, -5, -1, -0.55f, 0, -0.35f));
        brazo_i.addOrReplaceChild("guadana_i", CubeListBuilder.create().mirror().texOffs(36, 15).addBox(-1, 0, -1, 2, 9, 2).texOffs(122, 0).addBox(-0.5f, 2, 1, 1, 10, 2), PartPose.offsetAndRotation(0, 7, 0, -1.25f, 0, 0.2f));
        cuerpo.addOrReplaceChild("bracito_i", CubeListBuilder.create().mirror().texOffs(34, 28).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(3, 0, -3, -1, -0.3f, -0.2f));
        PartDefinition pierna_i = raiz.addOrReplaceChild("pierna_i", CubeListBuilder.create().mirror().texOffs(24, 15).addBox(-1.5f, -1, -1.5f, 3, 9, 3), PartPose.offsetAndRotation(3, 5, 1, -0.6f, 0, -0.08f));
        PartDefinition espinilla_i = pierna_i.addOrReplaceChild("espinilla_i", CubeListBuilder.create().mirror().texOffs(44, 15).addBox(-1, 0, -1, 2, 9, 2), PartPose.offsetAndRotation(0, 7, 0, 1.3f, 0, 0));
        espinilla_i.addOrReplaceChild("pie_i", CubeListBuilder.create().mirror().texOffs(86, 15).addBox(-1, 0, -1, 2, 7, 2).texOffs(38, 28).addBox(-1.5f, 5.6f, -4, 3, 1, 5), PartPose.offsetAndRotation(0, 8, 0, -0.7f, 0, 0.08f));
        return LayerDefinition.create(malla, 128, 64);
    }

    static LayerDefinition reina() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(124, 0).addBox(-9, -9, -9, 18, 16, 15).texOffs(180, 42).addBox(-11, -12, -5, 22, 8, 12).texOffs(88, 88).addBox(-3, -6, -10, 6, 11, 1), PartPose.offsetAndRotation(0, -8, 0, -0.12f, 0, 0));
        cuerpo.addOrReplaceChild("abdomen", CubeListBuilder.create().texOffs(0, 69).addBox(-8, -7, 0, 16, 14, 5).texOffs(0, 0).addBox(-12, -11, 4, 24, 22, 20).texOffs(96, 42).addBox(-9, -14, 5, 18, 4, 18).texOffs(42, 69).addBox(-7, -6, 23, 14, 13, 6).texOffs(66, 88).addBox(-3, -3, 28, 6, 7, 5), PartPose.offsetAndRotation(0, -2, 5, -0.18f, 0, 0));
        PartDefinition cuello = cuerpo.addOrReplaceChild("cuello", CubeListBuilder.create().texOffs(58, 42).addBox(-5, -12, -5, 10, 14, 9), PartPose.offsetAndRotation(0, -8, -7, 0.35f, 0, 0));
        PartDefinition cabeza = cuello.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(0, 42).addBox(-7, -11, -13, 14, 12, 15).texOffs(82, 69).addBox(-10, -15, -3, 20, 7, 11).texOffs(18, 100).addBox(-8, -7, -14, 5, 4, 4).texOffs(0, 100).addBox(3, -7, -14, 5, 4, 4).texOffs(46, 100).addBox(-5, -10, -14, 3, 2, 2).texOffs(36, 100).addBox(2, -10, -14, 3, 2, 2), PartPose.offsetAndRotation(0, -11, -1, -0.1f, 0, 0));
        cabeza.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(196, 69).addBox(-5, 0, -10, 10, 3, 11), PartPose.offsetAndRotation(0, 0, -4, 0.18f, 0, 0));
        cabeza.addOrReplaceChild("colmillo_d", CubeListBuilder.create().texOffs(240, 88).addBox(-1, -1, -5, 2, 6, 3), PartPose.offsetAndRotation(-5, 0, -12, 0.2f, 0.25f, 0.1f));
        cabeza.addOrReplaceChild("cuerno1_d", CubeListBuilder.create().texOffs(144, 69).addBox(-1.5f, -15, -1.5f, 3, 15, 3), PartPose.offsetAndRotation(-8, -13, 3, -0.5f, 0, -0.55f));
        cabeza.addOrReplaceChild("cuerno2_d", CubeListBuilder.create().texOffs(168, 42).addBox(-1.5f, -19, -1.5f, 3, 19, 3), PartPose.offsetAndRotation(-4, -14, 4, -0.35f, 0, -0.2f));
        cabeza.addOrReplaceChild("cuerno3", CubeListBuilder.create().texOffs(202, 0).addBox(-1.5f, -22, -1.5f, 3, 22, 3), PartPose.offsetAndRotation(0, -14, 4, -0.3f, 0, 0));
        PartDefinition brazo1_d = cuerpo.addOrReplaceChild("brazo1_d", CubeListBuilder.create().texOffs(156, 69).addBox(-4, -4, -4, 6, 8, 8).texOffs(230, 0).addBox(-2, 0, -2, 4, 18, 4), PartPose.offsetAndRotation(-10, -7, -6, -0.5f, 0, 0.6f));
        brazo1_d.addOrReplaceChild("hoja1_d", CubeListBuilder.create().texOffs(214, 0).addBox(-2, -1, -2, 4, 20, 4).texOffs(190, 0).addBox(-0.5f, 4, 2, 1, 24, 5), PartPose.offsetAndRotation(0, 17, 0, -1.5f, 0, -0.35f));
        PartDefinition brazo2_d = cuerpo.addOrReplaceChild("brazo2_d", CubeListBuilder.create().texOffs(184, 69).addBox(-1.5f, -1, -1.5f, 3, 13, 3), PartPose.offsetAndRotation(-7, 2, -8, -0.6f, 0, 0.35f));
        brazo2_d.addOrReplaceChild("hoja2_d", CubeListBuilder.create().texOffs(238, 69).addBox(-1.5f, 0, -1.5f, 3, 11, 3).texOffs(246, 0).addBox(-0.5f, 3, 1, 1, 14, 3), PartPose.offsetAndRotation(0, 11, 0, -1.2f, 0, -0.2f));
        PartDefinition pata1_d = raiz.addOrReplaceChild("pata1_d", CubeListBuilder.create().texOffs(194, 88).addBox(-17, -2.5f, -2.5f, 18, 5, 5), PartPose.offsetAndRotation(-8, -6, -5, 0, -0.55f, 0.62f));
        PartDefinition pata2_d = raiz.addOrReplaceChild("pata2_d", CubeListBuilder.create().texOffs(148, 88).addBox(-17, -2.5f, -2.5f, 18, 5, 5), PartPose.offsetAndRotation(-8, -6, 1, 0, 0.05f, 0.62f));
        PartDefinition pata3_d = raiz.addOrReplaceChild("pata3_d", CubeListBuilder.create().texOffs(102, 88).addBox(-17, -2.5f, -2.5f, 18, 5, 5), PartPose.offsetAndRotation(-8, -6, 6, 0, 0.6f, 0.62f));
        pata1_d.addOrReplaceChild("tibia1_d", CubeListBuilder.create().texOffs(44, 88).addBox(-3, -3, -3, 5, 6, 6).texOffs(112, 0).addBox(-1.5f, 2, -1.5f, 3, 39, 3), PartPose.offsetAndRotation(-16, 0, 0, 0, 0, -0.42f));
        pata2_d.addOrReplaceChild("tibia2_d", CubeListBuilder.create().texOffs(22, 88).addBox(-3, -3, -3, 5, 6, 6).texOffs(100, 0).addBox(-1.5f, 2, -1.5f, 3, 39, 3), PartPose.offsetAndRotation(-16, 0, 0, 0, 0, -0.42f));
        pata3_d.addOrReplaceChild("tibia3_d", CubeListBuilder.create().texOffs(0, 88).addBox(-3, -3, -3, 5, 6, 6).texOffs(88, 0).addBox(-1.5f, 2, -1.5f, 3, 39, 3), PartPose.offsetAndRotation(-16, 0, 0, 0, 0, -0.42f));
        cabeza.addOrReplaceChild("colmillo_i", CubeListBuilder.create().mirror().texOffs(240, 88).addBox(-1, -1, -5, 2, 6, 3), PartPose.offsetAndRotation(5, 0, -12, 0.2f, -0.25f, -0.1f));
        cabeza.addOrReplaceChild("cuerno1_i", CubeListBuilder.create().mirror().texOffs(144, 69).addBox(-1.5f, -15, -1.5f, 3, 15, 3), PartPose.offsetAndRotation(8, -13, 3, -0.5f, 0, 0.55f));
        cabeza.addOrReplaceChild("cuerno2_i", CubeListBuilder.create().mirror().texOffs(168, 42).addBox(-1.5f, -19, -1.5f, 3, 19, 3), PartPose.offsetAndRotation(4, -14, 4, -0.35f, 0, 0.2f));
        PartDefinition brazo1_i = cuerpo.addOrReplaceChild("brazo1_i", CubeListBuilder.create().mirror().texOffs(156, 69).addBox(-2, -4, -4, 6, 8, 8).texOffs(230, 0).addBox(-2, 0, -2, 4, 18, 4), PartPose.offsetAndRotation(10, -7, -6, -0.5f, 0, -0.6f));
        brazo1_i.addOrReplaceChild("hoja1_i", CubeListBuilder.create().mirror().texOffs(214, 0).addBox(-2, -1, -2, 4, 20, 4).texOffs(190, 0).addBox(-0.5f, 4, 2, 1, 24, 5), PartPose.offsetAndRotation(0, 17, 0, -1.5f, 0, 0.35f));
        PartDefinition brazo2_i = cuerpo.addOrReplaceChild("brazo2_i", CubeListBuilder.create().mirror().texOffs(184, 69).addBox(-1.5f, -1, -1.5f, 3, 13, 3), PartPose.offsetAndRotation(7, 2, -8, -0.6f, 0, -0.35f));
        brazo2_i.addOrReplaceChild("hoja2_i", CubeListBuilder.create().mirror().texOffs(238, 69).addBox(-1.5f, 0, -1.5f, 3, 11, 3).texOffs(246, 0).addBox(-0.5f, 3, 1, 1, 14, 3), PartPose.offsetAndRotation(0, 11, 0, -1.2f, 0, 0.2f));
        PartDefinition pata1_i = raiz.addOrReplaceChild("pata1_i", CubeListBuilder.create().mirror().texOffs(194, 88).addBox(-1, -2.5f, -2.5f, 18, 5, 5), PartPose.offsetAndRotation(8, -6, -5, 0, 0.55f, -0.62f));
        PartDefinition pata2_i = raiz.addOrReplaceChild("pata2_i", CubeListBuilder.create().mirror().texOffs(148, 88).addBox(-1, -2.5f, -2.5f, 18, 5, 5), PartPose.offsetAndRotation(8, -6, 1, 0, -0.05f, -0.62f));
        PartDefinition pata3_i = raiz.addOrReplaceChild("pata3_i", CubeListBuilder.create().mirror().texOffs(102, 88).addBox(-1, -2.5f, -2.5f, 18, 5, 5), PartPose.offsetAndRotation(8, -6, 6, 0, -0.6f, -0.62f));
        pata1_i.addOrReplaceChild("tibia1_i", CubeListBuilder.create().mirror().texOffs(44, 88).addBox(-2, -3, -3, 5, 6, 6).texOffs(112, 0).addBox(-1.5f, 2, -1.5f, 3, 39, 3), PartPose.offsetAndRotation(16, 0, 0, 0, 0, 0.42f));
        pata2_i.addOrReplaceChild("tibia2_i", CubeListBuilder.create().mirror().texOffs(22, 88).addBox(-2, -3, -3, 5, 6, 6).texOffs(100, 0).addBox(-1.5f, 2, -1.5f, 3, 39, 3), PartPose.offsetAndRotation(16, 0, 0, 0, 0, 0.42f));
        pata3_i.addOrReplaceChild("tibia3_i", CubeListBuilder.create().mirror().texOffs(0, 88).addBox(-2, -3, -3, 5, 6, 6).texOffs(88, 0).addBox(-1.5f, 2, -1.5f, 3, 39, 3), PartPose.offsetAndRotation(16, 0, 0, 0, 0, 0.42f));
        return LayerDefinition.create(malla, 256, 256);
    }
}
