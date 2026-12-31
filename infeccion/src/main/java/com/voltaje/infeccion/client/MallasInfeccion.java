package com.voltaje.infeccion.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Las formas de los infectados. Este archivo lo escribe herramientas/texturas/bichos_infeccion.py: los cambios, allí. */
final class MallasInfeccion {

    private MallasInfeccion() {
    }

    static LayerDefinition brote() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(0, 0).addBox(-4.7f, -8.7f, -2, 5, 6, 7).texOffs(54, 13).addBox(-5.7f, -6.5f, 0, 2, 3, 3).texOffs(26, 24).addBox(-3, -10, 1, 3, 2, 3).texOffs(46, 24).addBox(-4, -12, -1, 1, 4, 1).texOffs(58, 24).addBox(-1, -11, 4, 1, 3, 1), PartPose.offset(0, 0, 0));
        raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 13).addBox(-7, -1.4f, -3, 7, 5, 6).texOffs(0, 24).addBox(-6.4f, -3.6f, -1.5f, 3, 3, 3).texOffs(42, 24).addBox(-3, -4, 1, 1, 4, 1).texOffs(22, 24).addBox(-5, -5, 2, 1, 5, 1).texOffs(52, 0).addBox(-3, 4, 1.6f, 4, 6, 1).texOffs(50, 24).addBox(0.6f, 2, 1.8f, 3, 3, 1), PartPose.offset(0, 0, 0));
        PartDefinition brazo = raiz.addOrReplaceChild("brazo", CubeListBuilder.create().texOffs(24, 0).addBox(-4.3f, 2, -3, 6, 6, 6).texOffs(26, 13).addBox(-3.8f, 7.6f, -2.6f, 5, 5, 5).texOffs(12, 24).addBox(-5.2f, 3, -1.5f, 2, 3, 3).texOffs(6, 30).addBox(-5, 7, 0.5f, 2, 1, 1).texOffs(0, 30).addBox(-5.4f, 9, -1, 2, 1, 1), PartPose.offset(0, 0, 0));
        brazo.addOrReplaceChild("dedo1", CubeListBuilder.create().texOffs(50, 13).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(-3, 12.4f, -2, -0.22f, 0, 0.16f));
        brazo.addOrReplaceChild("dedo2", CubeListBuilder.create().texOffs(48, 0).addBox(-0.5f, 0, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(-1.3f, 12.4f, -2.2f, -0.25f, 0, 0));
        brazo.addOrReplaceChild("dedo3", CubeListBuilder.create().texOffs(46, 13).addBox(-0.5f, 0, -0.5f, 1, 6, 1), PartPose.offsetAndRotation(0.5f, 12.4f, -2, -0.22f, 0, -0.16f));
        brazo.addOrReplaceChild("dedo4", CubeListBuilder.create().texOffs(38, 24).addBox(-0.5f, 0, -0.5f, 1, 4, 1), PartPose.offsetAndRotation(-1.3f, 12.2f, 1.8f, 0.4f, 0, 0));
        return LayerDefinition.create(malla, 64, 64);
    }

    static LayerDefinition bestia() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0).addBox(-5, -4, -9, 10, 9, 17).texOffs(54, 0).addBox(-5.4f, -2, -5, 1, 6, 9).texOffs(124, 0).addBox(-5.9f, -3, -4, 1, 7, 1).texOffs(120, 0).addBox(-5.9f, -3, -1, 1, 7, 1).texOffs(62, 37).addBox(-5.9f, -3, 2, 1, 6, 1).texOffs(104, 37).addBox(-0.5f, -7, -7, 1, 3, 2).texOffs(98, 37).addBox(-0.5f, -6.5f, -3, 1, 3, 2).texOffs(110, 37).addBox(-0.5f, -6, 1, 1, 2, 2).texOffs(46, 37).addBox(1.5f, -5.6f, -1, 4, 3, 4).texOffs(66, 37).addBox(3, -5, 4, 3, 3, 3).texOffs(78, 37).addBox(4, 0, -7, 2, 3, 3), PartPose.offset(0, 12, 2));
        PartDefinition cuello = cuerpo.addOrReplaceChild("cuello", CubeListBuilder.create().texOffs(74, 0).addBox(-3, -3, -6, 6, 6, 7), PartPose.offsetAndRotation(0, -1, -8, -0.25f, 0, 0));
        PartDefinition cabeza = cuello.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(28, 26).addBox(-3.5f, -3.5f, -3, 7, 7, 4), PartPose.offsetAndRotation(0, 0, -5, 0.35f, 0, 0));
        cabeza.addOrReplaceChild("petalo_ar", CubeListBuilder.create().texOffs(0, 26).addBox(-2.5f, 0, -9, 5, 2, 9), PartPose.offset(0, -3.4f, -2.6f));
        cabeza.addOrReplaceChild("petalo_ab", CubeListBuilder.create().texOffs(68, 26).addBox(-2.5f, -2, -8, 5, 2, 8), PartPose.offset(0, 3.4f, -2.6f));
        cabeza.addOrReplaceChild("petalo_d", CubeListBuilder.create().texOffs(100, 0).addBox(0, -2.5f, -8, 2, 5, 8), PartPose.offset(-3.4f, 0, -2.6f));
        PartDefinition pata1_d = cuerpo.addOrReplaceChild("pata1_d", CubeListBuilder.create().texOffs(0, 37).addBox(-2, -1, -2, 4, 6, 4), PartPose.offset(-3.4f, 2, -6));
        pata1_d.addOrReplaceChild("pie1_d", CubeListBuilder.create().texOffs(34, 37).addBox(-1.5f, 0, -1.5f, 3, 5, 3).texOffs(6, 47).addBox(-1.5f, 4, -2.7f, 1, 1, 2).texOffs(0, 47).addBox(0.5f, 4, -2.7f, 1, 1, 2), PartPose.offset(0, 5, 0));
        PartDefinition pata2_d = cuerpo.addOrReplaceChild("pata2_d", CubeListBuilder.create().texOffs(50, 26).addBox(-2, -1, -2, 4, 6, 5), PartPose.offset(-3.4f, 2, 5));
        pata2_d.addOrReplaceChild("pie2_d", CubeListBuilder.create().texOffs(114, 26).addBox(-1.5f, 0, -1.5f, 3, 5, 3).texOffs(122, 37).addBox(-1.5f, 4, -2.7f, 1, 1, 2).texOffs(116, 37).addBox(0.5f, 4, -2.7f, 1, 1, 2), PartPose.offset(0, 5, 0.5f));
        PartDefinition cola1 = cuerpo.addOrReplaceChild("cola1", CubeListBuilder.create().texOffs(94, 26).addBox(-1.5f, -1.5f, -1, 3, 3, 7), PartPose.offsetAndRotation(0, -2, 8, 0.5f, 0, 0));
        cola1.addOrReplaceChild("cola2", CubeListBuilder.create().texOffs(16, 37).addBox(-1, -1, -1, 2, 2, 7).texOffs(88, 37).addBox(-0.5f, -0.5f, 5, 1, 1, 4), PartPose.offsetAndRotation(0, 0, 6, 0.35f, 0, 0));
        cabeza.addOrReplaceChild("petalo_i", CubeListBuilder.create().mirror().texOffs(100, 0).addBox(-2, -2.5f, -8, 2, 5, 8), PartPose.offset(3.4f, 0, -2.6f));
        PartDefinition pata1_i = cuerpo.addOrReplaceChild("pata1_i", CubeListBuilder.create().mirror().texOffs(0, 37).addBox(-2, -1, -2, 4, 6, 4), PartPose.offset(3.4f, 2, -6));
        pata1_i.addOrReplaceChild("pie1_i", CubeListBuilder.create().mirror().texOffs(34, 37).addBox(-1.5f, 0, -1.5f, 3, 5, 3).texOffs(6, 47).addBox(0.5f, 4, -2.7f, 1, 1, 2).texOffs(0, 47).addBox(-1.5f, 4, -2.7f, 1, 1, 2), PartPose.offset(0, 5, 0));
        PartDefinition pata2_i = cuerpo.addOrReplaceChild("pata2_i", CubeListBuilder.create().mirror().texOffs(50, 26).addBox(-2, -1, -2, 4, 6, 5), PartPose.offset(3.4f, 2, 5));
        pata2_i.addOrReplaceChild("pie2_i", CubeListBuilder.create().mirror().texOffs(114, 26).addBox(-1.5f, 0, -1.5f, 3, 5, 3).texOffs(122, 37).addBox(0.5f, 4, -2.7f, 1, 1, 2).texOffs(116, 37).addBox(-1.5f, 4, -2.7f, 1, 1, 2), PartPose.offset(0, 5, 0.5f));
        return LayerDefinition.create(malla, 128, 64);
    }

    static LayerDefinition trepador() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cuerpo = raiz.addOrReplaceChild("cuerpo", CubeListBuilder.create().texOffs(0, 0).addBox(-4, -2, -4, 8, 4, 8).texOffs(16, 12).addBox(-3, -3, -3, 6, 1, 6).texOffs(0, 20).addBox(-0.5f, -4, -2, 1, 1, 5).texOffs(8, 26).addBox(-3, -3.6f, 1, 2, 2, 2).texOffs(0, 26).addBox(1.4f, -3.4f, -1, 2, 2, 2), PartPose.offset(0, 20.5f, 0));
        PartDefinition cabeza = cuerpo.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(40, 12).addBox(-2.5f, -2, -4, 5, 3, 4).texOffs(20, 26).addBox(-2, -1.6f, -4.3f, 1, 1, 1).texOffs(16, 26).addBox(1, -1.6f, -4.3f, 1, 1, 1).texOffs(60, 20).addBox(-0.5f, -2.3f, -3.6f, 1, 1, 1), PartPose.offset(0, 0, -4));
        cabeza.addOrReplaceChild("colmillo_d", CubeListBuilder.create().texOffs(58, 12).addBox(-0.5f, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(-1.4f, 1, -3.4f, 0.3f, 0, 0));
        PartDefinition pata1_d = cuerpo.addOrReplaceChild("pata1_d", CubeListBuilder.create().texOffs(44, 20).addBox(-6, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(-3.6f, 0, -2.6f, 0, -0.5f, 0.5f));
        PartDefinition pata2_d = cuerpo.addOrReplaceChild("pata2_d", CubeListBuilder.create().texOffs(28, 20).addBox(-6, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(-3.6f, 0, 0, 0, 0, 0.5f));
        PartDefinition pata3_d = cuerpo.addOrReplaceChild("pata3_d", CubeListBuilder.create().texOffs(12, 20).addBox(-6, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(-3.6f, 0, 2.6f, 0, 0.5f, 0.5f));
        pata1_d.addOrReplaceChild("tibia1_d", CubeListBuilder.create().texOffs(58, 0).addBox(-0.5f, -0.6f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(-5.6f, 0, 0, 0, 0, -0.75f));
        pata2_d.addOrReplaceChild("tibia2_d", CubeListBuilder.create().texOffs(54, 0).addBox(-0.5f, -0.6f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(-5.6f, 0, 0, 0, 0, -0.75f));
        pata3_d.addOrReplaceChild("tibia3_d", CubeListBuilder.create().texOffs(50, 0).addBox(-0.5f, -0.6f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(-5.6f, 0, 0, 0, 0, -0.75f));
        PartDefinition cola1 = cuerpo.addOrReplaceChild("cola1", CubeListBuilder.create().texOffs(32, 0).addBox(-1, -1, -1, 2, 2, 7), PartPose.offsetAndRotation(0, -1, 4, 0.4f, 0, 0));
        cola1.addOrReplaceChild("cola2", CubeListBuilder.create().texOffs(0, 12).addBox(-0.5f, -0.5f, -1, 1, 1, 7), PartPose.offsetAndRotation(0, 0, 6, 0.5f, 0, 0));
        cabeza.addOrReplaceChild("colmillo_i", CubeListBuilder.create().mirror().texOffs(58, 12).addBox(-0.5f, 0, -0.5f, 1, 3, 1), PartPose.offsetAndRotation(1.4f, 1, -3.4f, 0.3f, 0, 0));
        PartDefinition pata1_i = cuerpo.addOrReplaceChild("pata1_i", CubeListBuilder.create().mirror().texOffs(44, 20).addBox(0, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(3.6f, 0, -2.6f, 0, 0.5f, -0.5f));
        PartDefinition pata2_i = cuerpo.addOrReplaceChild("pata2_i", CubeListBuilder.create().mirror().texOffs(28, 20).addBox(0, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(3.6f, 0, 0, 0, 0, -0.5f));
        PartDefinition pata3_i = cuerpo.addOrReplaceChild("pata3_i", CubeListBuilder.create().mirror().texOffs(12, 20).addBox(0, -1, -1, 6, 2, 2), PartPose.offsetAndRotation(3.6f, 0, 2.6f, 0, -0.5f, -0.5f));
        pata1_i.addOrReplaceChild("tibia1_i", CubeListBuilder.create().mirror().texOffs(58, 0).addBox(-0.5f, -0.6f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(5.6f, 0, 0, 0, 0, 0.75f));
        pata2_i.addOrReplaceChild("tibia2_i", CubeListBuilder.create().mirror().texOffs(54, 0).addBox(-0.5f, -0.6f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(5.6f, 0, 0, 0, 0, 0.75f));
        pata3_i.addOrReplaceChild("tibia3_i", CubeListBuilder.create().mirror().texOffs(50, 0).addBox(-0.5f, -0.6f, -0.5f, 1, 7, 1), PartPose.offsetAndRotation(5.6f, 0, 0, 0, 0, 0.75f));
        return LayerDefinition.create(malla, 64, 64);
    }

    static LayerDefinition hinchado() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("panza", CubeListBuilder.create().texOffs(0, 0).addBox(-8, -7, -7, 16, 14, 14).texOffs(60, 0).addBox(-6, -9, -6, 12, 2, 12).texOffs(66, 28).addBox(-9, -3, -3, 2, 5, 5).texOffs(36, 41).addBox(2, -4, -8.4f, 5, 5, 2).texOffs(62, 41).addBox(-6, 1, -8, 4, 4, 2).texOffs(52, 28).addBox(7.4f, -1, 0, 2, 5, 5).texOffs(0, 41).addBox(-5, -5, 6.4f, 5, 5, 3).texOffs(50, 41).addBox(2, 0, 6.4f, 4, 4, 2).texOffs(92, 28).addBox(-7, -10.4f, -1, 5, 4, 5).texOffs(112, 28).addBox(3, -11, 0, 4, 4, 4), PartPose.offset(0, 12, 0));
        PartDefinition cabeza = raiz.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(0, 28).addBox(-3.5f, -6, -4, 7, 6, 7).texOffs(74, 41).addBox(1.6f, -7, 0, 3, 3, 3).texOffs(102, 41).addBox(-2.6f, -4, -4.3f, 2, 1, 1).texOffs(108, 41).addBox(0.8f, -4, -4.3f, 1, 1, 1), PartPose.offset(0, 4, -4));
        cabeza.addOrReplaceChild("boca", CubeListBuilder.create().texOffs(16, 41).addBox(-3, 0, -2.4f, 6, 3, 4), PartPose.offsetAndRotation(0, -1, -2, 0.35f, 0, 0));
        PartDefinition brazo_d = raiz.addOrReplaceChild("brazo_d", CubeListBuilder.create().texOffs(108, 0).addBox(-4, -2, -2, 4, 9, 4), PartPose.offsetAndRotation(-8, 7, -1, 0.1f, 0, 0.35f));
        brazo_d.addOrReplaceChild("mano_d", CubeListBuilder.create().texOffs(80, 28).addBox(-1.5f, 0, -1.5f, 3, 7, 3).texOffs(86, 41).addBox(-1.5f, 6, -1.6f, 1, 3, 1).texOffs(124, 0).addBox(0.5f, 6, -1.6f, 1, 3, 1), PartPose.offsetAndRotation(-2, 7, 0, -0.4f, 0, -0.2f));
        raiz.addOrReplaceChild("pierna_d", CubeListBuilder.create().texOffs(28, 28).addBox(-3, -1, -3, 6, 7, 6).texOffs(96, 41).addBox(-2.5f, 5, -4, 2, 1, 1).texOffs(90, 41).addBox(0.5f, 5, -4, 2, 1, 1), PartPose.offset(-4, 18, 0));
        PartDefinition brazo_i = raiz.addOrReplaceChild("brazo_i", CubeListBuilder.create().mirror().texOffs(108, 0).addBox(0, -2, -2, 4, 9, 4), PartPose.offsetAndRotation(8, 7, -1, 0.1f, 0, -0.35f));
        brazo_i.addOrReplaceChild("mano_i", CubeListBuilder.create().mirror().texOffs(80, 28).addBox(-1.5f, 0, -1.5f, 3, 7, 3).texOffs(86, 41).addBox(0.5f, 6, -1.6f, 1, 3, 1).texOffs(124, 0).addBox(-1.5f, 6, -1.6f, 1, 3, 1), PartPose.offsetAndRotation(2, 7, 0, -0.4f, 0, 0.2f));
        raiz.addOrReplaceChild("pierna_i", CubeListBuilder.create().mirror().texOffs(28, 28).addBox(-3, -1, -3, 6, 7, 6).texOffs(96, 41).addBox(0.5f, 5, -4, 2, 1, 1).texOffs(90, 41).addBox(-2.5f, 5, -4, 2, 1, 1), PartPose.offset(4, 18, 0));
        return LayerDefinition.create(malla, 128, 128);
    }

    static LayerDefinition mutante() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition cintura = raiz.addOrReplaceChild("cintura", CubeListBuilder.create().texOffs(0, 28).addBox(-7, -10, -5, 14, 12, 9).texOffs(22, 49).addBox(-5, -9, -5.6f, 10, 10, 1), PartPose.offsetAndRotation(0, 8, 2, 0.3f, 0, 0));
        PartDefinition pecho = cintura.addOrReplaceChild("pecho", CubeListBuilder.create().texOffs(0, 0).addBox(-11, -13, -7, 22, 15, 13).texOffs(186, 28).addBox(-8, -9, -7.7f, 16, 10, 1).texOffs(186, 49).addBox(-1, -15, 3, 2, 5, 3).texOffs(164, 49).addBox(-1, -10, 5, 2, 4, 4).texOffs(238, 49).addBox(-1, -4, 5, 2, 4, 3).texOffs(60, 49).addBox(3, -15, -2, 6, 4, 6).texOffs(148, 49).addBox(-8, -11, 5, 5, 6, 3).texOffs(196, 49).addBox(5, -7, 5, 4, 5, 2), PartPose.offsetAndRotation(0, -9, 0, 0.22f, 0, 0));
        PartDefinition cabeza = pecho.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(134, 28).addBox(-3.5f, -5, -6, 7, 6, 7).texOffs(104, 49).addBox(-4, -6, -2, 5, 5, 5).texOffs(80, 60).addBox(-2.6f, -3, -6.3f, 2, 1, 1).texOffs(86, 60).addBox(1, -3, -6.3f, 1, 1, 1), PartPose.offsetAndRotation(0, -10, -7, -0.45f, 0, 0));
        cabeza.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(124, 49).addBox(-3, -0.4f, -5.4f, 6, 3, 6), PartPose.offsetAndRotation(0, 1, -1, 0.25f, 0, 0));
        PartDefinition brazo_g = pecho.addOrReplaceChild("brazo_g", CubeListBuilder.create().texOffs(118, 0).addBox(-8, -5, -5, 10, 14, 10).texOffs(44, 49).addBox(-9, -3, -3, 2, 5, 6).texOffs(248, 49).addBox(-6, -8, -1, 2, 4, 2).texOffs(52, 60).addBox(-3, -7, 1, 2, 3, 2), PartPose.offsetAndRotation(-12, -8, 0, -0.45f, 0, 0.12f));
        PartDefinition antebrazo_g = brazo_g.addOrReplaceChild("antebrazo_g", CubeListBuilder.create().texOffs(70, 0).addBox(-6, -1, -6, 12, 14, 12).texOffs(212, 0).addBox(-7, 1, -5, 2, 10, 10).texOffs(70, 60).addBox(-9, 2, -1, 3, 2, 2).texOffs(60, 60).addBox(-9, 7, 1, 3, 2, 2), PartPose.offsetAndRotation(-3, 8, 0, -0.3f, 0, -0.08f));
        antebrazo_g.addOrReplaceChild("puno", CubeListBuilder.create().texOffs(158, 0).addBox(-7, 0, -7, 14, 8, 13).texOffs(228, 49).addBox(-6, 7, -8, 2, 4, 3).texOffs(176, 49).addBox(-2, 7, -8.4f, 2, 5, 3).texOffs(218, 49).addBox(2, 7, -8, 2, 4, 3).texOffs(208, 49).addBox(5, 3, 3, 3, 5, 2), PartPose.offset(0, 12, 0));
        PartDefinition brazo_f = pecho.addOrReplaceChild("brazo_f", CubeListBuilder.create().texOffs(46, 28).addBox(-2, -2, -3, 6, 13, 6), PartPose.offsetAndRotation(11, -9, 0, -0.55f, 0, -0.18f));
        brazo_f.addOrReplaceChild("antebrazo_f", CubeListBuilder.create().texOffs(236, 0).addBox(-2.5f, -1, -2.5f, 5, 13, 5).texOffs(102, 28).addBox(-1, 11, -2, 1, 13, 3).texOffs(242, 28).addBox(1, 11, -1, 1, 9, 2).texOffs(248, 28).addBox(1.5f, 2, 1.6f, 1, 6, 3), PartPose.offsetAndRotation(1, 10, 0, -0.75f, 0, 0.1f));
        PartDefinition pierna_d = raiz.addOrReplaceChild("pierna_d", CubeListBuilder.create().texOffs(70, 28).addBox(-4, -2, -4, 8, 10, 8), PartPose.offsetAndRotation(-5, 8, 2, -0.35f, 0, 0.05f));
        pierna_d.addOrReplaceChild("pie_d", CubeListBuilder.create().texOffs(110, 28).addBox(-3, 0, -2.5f, 6, 9, 6).texOffs(22, 60).addBox(-3, 7, -5, 2, 2, 3).texOffs(0, 60).addBox(-0.8f, 7, -5.6f, 2, 2, 4).texOffs(12, 60).addBox(1.4f, 7, -5, 2, 2, 3), PartPose.offsetAndRotation(0, 7, 0, 0.35f, 0, -0.05f));
        PartDefinition lomo1 = pecho.addOrReplaceChild("lomo1", CubeListBuilder.create().texOffs(162, 28).addBox(-1.5f, -1.5f, 0, 3, 3, 9), PartPose.offsetAndRotation(-4, -11, 6, 0.9f, 0, -0.5f));
        lomo1.addOrReplaceChild("lomo1b", CubeListBuilder.create().texOffs(0, 49).addBox(-1, -1, 0, 2, 2, 9).texOffs(42, 60).addBox(-0.5f, -0.5f, 8, 1, 1, 4), PartPose.offsetAndRotation(0, 0, 8, 0.5f, 0, 0));
        PartDefinition lomo2 = pecho.addOrReplaceChild("lomo2", CubeListBuilder.create().texOffs(220, 28).addBox(-1.5f, -1.5f, 0, 3, 3, 8), PartPose.offsetAndRotation(5, -9, 6, 0.6f, 0, 0.6f));
        lomo2.addOrReplaceChild("lomo2b", CubeListBuilder.create().texOffs(84, 49).addBox(-1, -1, 0, 2, 2, 8).texOffs(32, 60).addBox(-0.5f, -0.5f, 7, 1, 1, 4), PartPose.offsetAndRotation(0, 0, 7, 0.6f, 0, 0));
        PartDefinition pierna_i = raiz.addOrReplaceChild("pierna_i", CubeListBuilder.create().mirror().texOffs(70, 28).addBox(-4, -2, -4, 8, 10, 8), PartPose.offsetAndRotation(5, 8, 2, -0.35f, 0, -0.05f));
        pierna_i.addOrReplaceChild("pie_i", CubeListBuilder.create().mirror().texOffs(110, 28).addBox(-3, 0, -2.5f, 6, 9, 6).texOffs(22, 60).addBox(1, 7, -5, 2, 2, 3).texOffs(0, 60).addBox(-1.2f, 7, -5.6f, 2, 2, 4).texOffs(12, 60).addBox(-3.4f, 7, -5, 2, 2, 3), PartPose.offsetAndRotation(0, 7, 0, 0.35f, 0, 0.05f));
        return LayerDefinition.create(malla, 256, 128);
    }

    static LayerDefinition cero() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("falda", CubeListBuilder.create().texOffs(0, 0).addBox(-11, -7, -11, 22, 7, 22).texOffs(130, 0).addBox(-8, -12, -8, 16, 6, 16).texOffs(68, 78).addBox(5, -9, -9, 5, 4, 5).texOffs(48, 78).addBox(-10, -9, 3, 5, 4, 5).texOffs(240, 78).addBox(-9, -10, -8, 4, 4, 4), PartPose.offset(0, 24, 0));
        raiz.addOrReplaceChild("raiz0", CubeListBuilder.create().texOffs(120, 49).addBox(-2, -2, -1, 4, 4, 11).texOffs(200, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(0, 21, 9, 0.12f, 0, 0));
        raiz.addOrReplaceChild("raiz1", CubeListBuilder.create().texOffs(90, 49).addBox(-2, -2, -1, 4, 4, 11).texOffs(184, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(6.36f, 21, 6.36f, 0.12f, 0.785f, 0));
        raiz.addOrReplaceChild("raiz2", CubeListBuilder.create().texOffs(60, 49).addBox(-2, -2, -1, 4, 4, 11).texOffs(168, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(9, 21, 0, 0.12f, 1.571f, 0));
        raiz.addOrReplaceChild("raiz3", CubeListBuilder.create().texOffs(30, 49).addBox(-2, -2, -1, 4, 4, 11).texOffs(152, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(6.36f, 21, -6.36f, 0.12f, 2.356f, 0));
        raiz.addOrReplaceChild("raiz4", CubeListBuilder.create().texOffs(0, 49).addBox(-2, -2, -1, 4, 4, 11).texOffs(136, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(0, 21, -9, 0.12f, 3.142f, 0));
        raiz.addOrReplaceChild("raiz5", CubeListBuilder.create().texOffs(220, 29).addBox(-2, -2, -1, 4, 4, 11).texOffs(120, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(-6.36f, 21, -6.36f, 0.12f, 3.927f, 0));
        raiz.addOrReplaceChild("raiz6", CubeListBuilder.create().texOffs(190, 29).addBox(-2, -2, -1, 4, 4, 11).texOffs(104, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(-9, 21, 0, 0.12f, 4.712f, 0));
        raiz.addOrReplaceChild("raiz7", CubeListBuilder.create().texOffs(160, 29).addBox(-2, -2, -1, 4, 4, 11).texOffs(88, 78).addBox(-1, -0.5f, 9, 2, 3, 6), PartPose.offsetAndRotation(-6.36f, 21, 6.36f, 0.12f, 5.498f, 0));
        PartDefinition tronco = raiz.addOrReplaceChild("tronco", CubeListBuilder.create().texOffs(88, 0).addBox(-6, -13, -4, 12, 14, 9).texOffs(246, 0).addBox(-1, -12, 4, 2, 12, 2), PartPose.offset(0, 13, 0));
        PartDefinition pecho = tronco.addOrReplaceChild("pecho", CubeListBuilder.create().texOffs(24, 29).addBox(-8, -13, 1, 16, 14, 4).texOffs(0, 64).addBox(-13, -17, -4, 26, 5, 9).texOffs(114, 64).addBox(-8, 0, -5, 16, 3, 9).texOffs(236, 0).addBox(-1, -16, 5, 2, 15, 3).texOffs(80, 90).addBox(-12, -21, -1, 2, 5, 2).texOffs(104, 90).addBox(-9, -20, 1, 2, 4, 2).texOffs(72, 90).addBox(10, -21, -1, 2, 5, 2).texOffs(96, 90).addBox(7, -20, 1, 2, 4, 2).texOffs(216, 78).addBox(-13.6f, -16, -3, 3, 4, 5).texOffs(56, 90).addBox(9, -18, -3, 4, 3, 4), PartPose.offset(0, -12, 0));
        pecho.addOrReplaceChild("costillar_d", CubeListBuilder.create().texOffs(194, 0).addBox(0, -7, -8, 1, 13, 9).texOffs(70, 64).addBox(0, -7, -8, 9, 13, 1), PartPose.offset(-8.6f, -6, 2));
        pecho.addOrReplaceChild("corazon", CubeListBuilder.create().texOffs(210, 49).addBox(-4, -4, -3, 8, 8, 6).texOffs(160, 90).addBox(-3, -7, -1, 2, 4, 2).texOffs(152, 90).addBox(1, -7, -1, 2, 4, 2).texOffs(144, 90).addBox(-1, 3, 0, 2, 4, 2), PartPose.offset(0, -6, -2));
        PartDefinition cuello = pecho.addOrReplaceChild("cuello", CubeListBuilder.create().texOffs(90, 64).addBox(-3, -5, -3, 6, 7, 6), PartPose.offsetAndRotation(0, -16, -1, 0.25f, 0, 0));
        PartDefinition cabeza = cuello.addOrReplaceChild("cabeza", CubeListBuilder.create().texOffs(128, 29).addBox(-4, -9, -5, 8, 8, 8).texOffs(0, 78).addBox(-4.6f, -9.6f, -2, 5, 6, 6).texOffs(174, 90).addBox(-3, -6, -5.3f, 2, 2, 1).texOffs(168, 90).addBox(1, -6, -5.3f, 2, 2, 1), PartPose.offsetAndRotation(0, -4, 0, -0.25f, 0, 0));
        cabeza.addOrReplaceChild("mandibula", CubeListBuilder.create().texOffs(22, 78).addBox(-3.5f, 0, -4, 7, 3, 6), PartPose.offsetAndRotation(0, -1.6f, -1, 0.2f, 0, 0));
        cabeza.addOrReplaceChild("cuerno1_d", CubeListBuilder.create().texOffs(248, 64).addBox(-1, -7, -1, 2, 8, 2), PartPose.offsetAndRotation(-3, -8, -1, -0.35f, 0, -0.55f));
        cabeza.addOrReplaceChild("cuerno2_d", CubeListBuilder.create().texOffs(232, 78).addBox(-1, -6, -1, 2, 7, 2), PartPose.offsetAndRotation(-4, -6, 1, 0.1f, 0, -1.05f));
        cabeza.addOrReplaceChild("cuerno3", CubeListBuilder.create().texOffs(240, 64).addBox(-1, -8, -1, 2, 9, 2), PartPose.offsetAndRotation(0, -9, 0, -0.2f, 0, 0));
        PartDefinition brazo_d = pecho.addOrReplaceChild("brazo_d", CubeListBuilder.create().texOffs(0, 29).addBox(-4, -2, -3, 6, 14, 6).texOffs(48, 90).addBox(-5, -1, -1, 2, 6, 2).texOffs(36, 90).addBox(-5, 6, -2, 2, 4, 4), PartPose.offsetAndRotation(-13, -13, 0, 0, 0, 0.3f));
        PartDefinition antebrazo_d = brazo_d.addOrReplaceChild("antebrazo_d", CubeListBuilder.create().texOffs(214, 0).addBox(-3, -1, -3, 5, 15, 6).texOffs(238, 49).addBox(-4, 2, -2, 2, 9, 4), PartPose.offsetAndRotation(-1, 11, 0, -0.55f, 0, -0.18f));
        PartDefinition mano_d = antebrazo_d.addOrReplaceChild("mano_d", CubeListBuilder.create().texOffs(164, 64).addBox(-4, 0, -4, 7, 5, 7), PartPose.offset(-0.5f, 13, 0));
        mano_d.addOrReplaceChild("dedo1_d", CubeListBuilder.create().texOffs(92, 90).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(136, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(-3, 4, -3, -0.3f, 0, 0.15f));
        mano_d.addOrReplaceChild("dedo2_d", CubeListBuilder.create().texOffs(88, 90).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(128, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(-0.5f, 4, -3.4f, -0.35f, 0, 0));
        mano_d.addOrReplaceChild("dedo3_d", CubeListBuilder.create().texOffs(250, 49).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(120, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(2, 4, -3, -0.3f, 0, -0.15f));
        mano_d.addOrReplaceChild("dedo4_d", CubeListBuilder.create().texOffs(250, 29).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(112, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(0, 4, 2, 0.45f, 0, 0));
        PartDefinition cinta1_d = pecho.addOrReplaceChild("cinta1_d", CubeListBuilder.create().texOffs(96, 29).addBox(-2, -2, 0, 4, 4, 12), PartPose.offsetAndRotation(-6, -13, 5, 0.75f, -0.6f, 0));
        PartDefinition cinta2_d = pecho.addOrReplaceChild("cinta2_d", CubeListBuilder.create().texOffs(64, 29).addBox(-2, -2, 0, 4, 4, 12), PartPose.offsetAndRotation(-7, -4, 5, 0.15f, -0.9f, 0));
        PartDefinition cinta1b_d = cinta1_d.addOrReplaceChild("cinta1b_d", CubeListBuilder.create().texOffs(180, 49).addBox(-1.5f, -1.5f, 0, 3, 3, 12), PartPose.offsetAndRotation(0, 0, 11, -0.7f, -0.2f, 0));
        PartDefinition cinta2b_d = cinta2_d.addOrReplaceChild("cinta2b_d", CubeListBuilder.create().texOffs(150, 49).addBox(-1.5f, -1.5f, 0, 3, 3, 12), PartPose.offsetAndRotation(0, 0, 11, -0.5f, -0.2f, 0));
        cinta1b_d.addOrReplaceChild("cinta1c_d", CubeListBuilder.create().texOffs(216, 64).addBox(-1, -1, 0, 2, 2, 10).texOffs(18, 90).addBox(-1, -0.5f, 9, 2, 1, 7), PartPose.offsetAndRotation(0, 0, 11, -0.8f, 0.3f, 0));
        cinta2b_d.addOrReplaceChild("cinta2c_d", CubeListBuilder.create().texOffs(192, 64).addBox(-1, -1, 0, 2, 2, 10).texOffs(0, 90).addBox(-1, -0.5f, 9, 2, 1, 7), PartPose.offsetAndRotation(0, 0, 11, -0.6f, 0.3f, 0));
        pecho.addOrReplaceChild("costillar_i", CubeListBuilder.create().mirror().texOffs(194, 0).addBox(-1, -7, -8, 1, 13, 9).texOffs(70, 64).addBox(-9, -7, -8, 9, 13, 1), PartPose.offset(8.6f, -6, 2));
        cabeza.addOrReplaceChild("cuerno1_i", CubeListBuilder.create().mirror().texOffs(248, 64).addBox(-1, -7, -1, 2, 8, 2), PartPose.offsetAndRotation(3, -8, -1, -0.35f, 0, 0.55f));
        cabeza.addOrReplaceChild("cuerno2_i", CubeListBuilder.create().mirror().texOffs(232, 78).addBox(-1, -6, -1, 2, 7, 2), PartPose.offsetAndRotation(4, -6, 1, 0.1f, 0, 1.05f));
        PartDefinition brazo_i = pecho.addOrReplaceChild("brazo_i", CubeListBuilder.create().mirror().texOffs(0, 29).addBox(-2, -2, -3, 6, 14, 6).texOffs(48, 90).addBox(3, -1, -1, 2, 6, 2).texOffs(36, 90).addBox(3, 6, -2, 2, 4, 4), PartPose.offsetAndRotation(13, -13, 0, 0, 0, -0.3f));
        PartDefinition antebrazo_i = brazo_i.addOrReplaceChild("antebrazo_i", CubeListBuilder.create().mirror().texOffs(214, 0).addBox(-2, -1, -3, 5, 15, 6).texOffs(238, 49).addBox(2, 2, -2, 2, 9, 4), PartPose.offsetAndRotation(1, 11, 0, -0.55f, 0, 0.18f));
        PartDefinition mano_i = antebrazo_i.addOrReplaceChild("mano_i", CubeListBuilder.create().mirror().texOffs(164, 64).addBox(-3, 0, -4, 7, 5, 7), PartPose.offset(0.5f, 13, 0));
        mano_i.addOrReplaceChild("dedo1_i", CubeListBuilder.create().mirror().texOffs(92, 90).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(136, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(3, 4, -3, -0.3f, 0, -0.15f));
        mano_i.addOrReplaceChild("dedo2_i", CubeListBuilder.create().mirror().texOffs(88, 90).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(128, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(0.5f, 4, -3.4f, -0.35f, 0, 0));
        mano_i.addOrReplaceChild("dedo3_i", CubeListBuilder.create().mirror().texOffs(250, 49).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(120, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(-2, 4, -3, -0.3f, 0, 0.15f));
        mano_i.addOrReplaceChild("dedo4_i", CubeListBuilder.create().mirror().texOffs(250, 29).addBox(-0.5f, 0, -0.5f, 1, 6, 1).texOffs(112, 90).addBox(-1, -1, -1, 2, 4, 2), PartPose.offsetAndRotation(0, 4, 2, 0.45f, 0, 0));
        PartDefinition cinta1_i = pecho.addOrReplaceChild("cinta1_i", CubeListBuilder.create().mirror().texOffs(96, 29).addBox(-2, -2, 0, 4, 4, 12), PartPose.offsetAndRotation(6, -13, 5, 0.75f, 0.6f, 0));
        PartDefinition cinta2_i = pecho.addOrReplaceChild("cinta2_i", CubeListBuilder.create().mirror().texOffs(64, 29).addBox(-2, -2, 0, 4, 4, 12), PartPose.offsetAndRotation(7, -4, 5, 0.15f, 0.9f, 0));
        PartDefinition cinta1b_i = cinta1_i.addOrReplaceChild("cinta1b_i", CubeListBuilder.create().mirror().texOffs(180, 49).addBox(-1.5f, -1.5f, 0, 3, 3, 12), PartPose.offsetAndRotation(0, 0, 11, -0.7f, 0.2f, 0));
        PartDefinition cinta2b_i = cinta2_i.addOrReplaceChild("cinta2b_i", CubeListBuilder.create().mirror().texOffs(150, 49).addBox(-1.5f, -1.5f, 0, 3, 3, 12), PartPose.offsetAndRotation(0, 0, 11, -0.5f, 0.2f, 0));
        cinta1b_i.addOrReplaceChild("cinta1c_i", CubeListBuilder.create().mirror().texOffs(216, 64).addBox(-1, -1, 0, 2, 2, 10).texOffs(18, 90).addBox(-1, -0.5f, 9, 2, 1, 7), PartPose.offsetAndRotation(0, 0, 11, -0.8f, -0.3f, 0));
        cinta2b_i.addOrReplaceChild("cinta2c_i", CubeListBuilder.create().mirror().texOffs(192, 64).addBox(-1, -1, 0, 2, 2, 10).texOffs(0, 90).addBox(-1, -0.5f, 9, 2, 1, 7), PartPose.offsetAndRotation(0, 0, 11, -0.6f, -0.3f, 0));
        return LayerDefinition.create(malla, 256, 256);
    }

    static LayerDefinition tentaculo() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition seg0 = raiz.addOrReplaceChild("seg0", CubeListBuilder.create().texOffs(0, 0).addBox(-3, -8, -3, 6, 9, 6), PartPose.offset(0, 24, 0));
        PartDefinition seg1 = seg0.addOrReplaceChild("seg1", CubeListBuilder.create().texOffs(24, 0).addBox(-2.5f, -7, -2.5f, 5, 8, 5).texOffs(40, 15).addBox(1.5f, -4, -0.5f, 2, 1, 1), PartPose.offset(0, -8, 0));
        PartDefinition seg2 = seg1.addOrReplaceChild("seg2", CubeListBuilder.create().texOffs(44, 0).addBox(-2, -7, -2, 4, 8, 4).texOffs(34, 15).addBox(1, -4, -0.5f, 2, 1, 1), PartPose.offset(0, -7, 0));
        PartDefinition seg3 = seg2.addOrReplaceChild("seg3", CubeListBuilder.create().texOffs(0, 15).addBox(-1.5f, -6, -1.5f, 3, 7, 3).texOffs(28, 15).addBox(0.5f, -3.5f, -0.5f, 2, 1, 1), PartPose.offset(0, -7, 0));
        PartDefinition seg4 = seg3.addOrReplaceChild("seg4", CubeListBuilder.create().texOffs(12, 15).addBox(-1, -6, -1, 2, 7, 2), PartPose.offset(0, -6, 0));
        seg4.addOrReplaceChild("punta", CubeListBuilder.create().texOffs(60, 0).addBox(-0.5f, -7, -0.5f, 1, 8, 1).texOffs(20, 15).addBox(-1, -3, -1, 2, 4, 2), PartPose.offset(0, -6, 0));
        return LayerDefinition.create(malla, 64, 64);
    }

    static LayerDefinition corazon() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        PartDefinition bulto = raiz.addOrReplaceChild("bulto", CubeListBuilder.create().texOffs(0, 0).addBox(-6, -6, -5, 12, 12, 11).texOffs(92, 0).addBox(-4, 5, -4, 8, 4, 8).texOffs(46, 0).addBox(-8, -5, -3, 3, 8, 8).texOffs(68, 0).addBox(5, -6, -4, 4, 7, 8).texOffs(28, 23).addBox(-5, -8, -3, 6, 3, 7).texOffs(98, 44).addBox(2, 1, -6.4f, 4, 4, 2).texOffs(90, 35).addBox(-8.6f, -1, 1, 2, 4, 4).texOffs(116, 35).addBox(-1, -3, 5.4f, 4, 4, 2), PartPose.offsetAndRotation(0, 15, 0, 0, 0, 0.12f));
        bulto.addOrReplaceChild("arteria1", CubeListBuilder.create().texOffs(0, 23).addBox(-2, -7, -2, 4, 8, 4), PartPose.offsetAndRotation(-2, -7, 1, 0.15f, 0, -0.3f));
        bulto.addOrReplaceChild("arteria2", CubeListBuilder.create().texOffs(16, 23).addBox(-1.5f, -7, -1.5f, 3, 8, 3), PartPose.offsetAndRotation(3, -5, -1, -0.2f, 0, 0.45f));
        bulto.addOrReplaceChild("arteria3", CubeListBuilder.create().texOffs(54, 23).addBox(-1.5f, -6, -1.5f, 3, 7, 3), PartPose.offsetAndRotation(1, -6, 4, 0.65f, 0, 0.1f));
        raiz.addOrReplaceChild("raiz0", CubeListBuilder.create().texOffs(72, 35).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(84, 44).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(0, 22.5f, 4, 0.1f, 0, 0));
        raiz.addOrReplaceChild("raiz1", CubeListBuilder.create().texOffs(54, 35).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(70, 44).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(2.83f, 22.5f, 2.83f, 0.1f, 0.785f, 0));
        raiz.addOrReplaceChild("raiz2", CubeListBuilder.create().texOffs(36, 35).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(56, 44).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(4, 22.5f, 0, 0.1f, 1.571f, 0));
        raiz.addOrReplaceChild("raiz3", CubeListBuilder.create().texOffs(18, 35).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(42, 44).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(2.83f, 22.5f, -2.83f, 0.1f, 2.356f, 0));
        raiz.addOrReplaceChild("raiz4", CubeListBuilder.create().texOffs(0, 35).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(28, 44).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(0, 22.5f, -4, 0.1f, 3.142f, 0));
        raiz.addOrReplaceChild("raiz5", CubeListBuilder.create().texOffs(102, 23).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(14, 44).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(-2.83f, 22.5f, -2.83f, 0.1f, 3.927f, 0));
        raiz.addOrReplaceChild("raiz6", CubeListBuilder.create().texOffs(84, 23).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(0, 44).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(-4, 22.5f, 0, 0.1f, 4.712f, 0));
        raiz.addOrReplaceChild("raiz7", CubeListBuilder.create().texOffs(66, 23).addBox(-1.5f, -1.5f, -1, 3, 3, 6).texOffs(102, 35).addBox(-1, -0.5f, 4, 2, 2, 5), PartPose.offsetAndRotation(-2.83f, 22.5f, 2.83f, 0.1f, 5.498f, 0));
        return LayerDefinition.create(malla, 128, 64);
    }
}
