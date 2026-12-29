package com.voltaje.cromo.client;

import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;

/** Las piezas de cromo que se ven en el cuerpo. Este archivo lo escribe herramientas/texturas/cromo_cuerpo.py: los cambios, allí. */
final class MallasCromo {

    /** El nombre de cada pieza y el miembro al que va pegada. */
    static final String[][] PIEZAS = {
            { "ojo_nocturno_d", "cabeza" },
            { "ojo_nocturno_i", "cabeza" },
            { "ojo_tactico_d", "cabeza" },
            { "ojo_tactico_i", "cabeza" },
            { "branquias", "cuerpo" },
            { "segundo_corazon", "cuerpo" },
            { "digestor", "cuerpo" },
            { "nanobots", "cuerpo" },
            { "nanobots_cara", "cabeza" },
            { "piel_blindada", "cuerpo" },
            { "piel_blindada_cara_d", "cabeza" },
            { "piel_blindada_cara_i", "cabeza" },
            { "piel_blindada_muslo_d", "pierna_d" },
            { "piel_blindada_muslo_i", "pierna_i" },
            { "camuflaje", "cuerpo" },
            { "columna_bateria", "cuerpo" },
            { "piernas_resorte_d", "pierna_d" },
            { "piernas_resorte_i", "pierna_i" },
            { "piernas_titanio_d", "pierna_d" },
            { "piernas_titanio_i", "pierna_i" },
            { "piel_blindada_hombro_d", "brazo_d" },
            { "piel_blindada_hombro_i", "brazo_i" },
            { "piel_blindada_antebrazo_d", "brazo_d" },
            { "piel_blindada_antebrazo_i", "brazo_i" },
            { "nanobots_brazo_d", "brazo_d" },
            { "nanobots_brazo_i", "brazo_i" },
            { "camuflaje_brazo_d", "brazo_d" },
            { "camuflaje_brazo_i", "brazo_i" },
            { "piel_blindada_hombro_fino_d", "brazo_d" },
            { "piel_blindada_hombro_fino_i", "brazo_i" },
            { "piel_blindada_antebrazo_fino_d", "brazo_d" },
            { "piel_blindada_antebrazo_fino_i", "brazo_i" },
            { "nanobots_brazo_fino_d", "brazo_d" },
            { "nanobots_brazo_fino_i", "brazo_i" },
            { "camuflaje_brazo_fino_d", "brazo_d" },
            { "camuflaje_brazo_fino_i", "brazo_i" },
    };

    private MallasCromo() {
    }

    static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("ojo_nocturno_d", CubeListBuilder.create()
                .texOffs(120, 32).addBox(-3.5f, -5, -4.5f, 3, 3, 0.5f, new CubeDeformation(0.05f))
                .texOffs(47, 41).addBox(-3.5f, -5.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.06f))
                .texOffs(24, 37).addBox(-4, -5, -4.5f, 0.5f, 2.5f, 1, new CubeDeformation(0.06f))
                .texOffs(0, 41).addBox(-3, -4.5f, -5, 2, 2, 0.5f, new CubeDeformation(0))
                .texOffs(78, 25).addBox(-4.5f, -5, -3.5f, 0.5f, 1.5f, 4, new CubeDeformation(0.1f))
                .texOffs(76, 41).addBox(-5, -4.5f, -1.5f, 0.5f, 0.5f, 1.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("ojo_nocturno_i", CubeListBuilder.create().mirror()
                .texOffs(120, 32).addBox(0.5f, -5, -4.5f, 3, 3, 0.5f, new CubeDeformation(0.05f))
                .texOffs(47, 41).addBox(0.5f, -5.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.06f))
                .texOffs(24, 37).addBox(3.5f, -5, -4.5f, 0.5f, 2.5f, 1, new CubeDeformation(0.06f))
                .texOffs(0, 41).addBox(1, -4.5f, -5, 2, 2, 0.5f, new CubeDeformation(0))
                .texOffs(78, 25).addBox(4, -5, -3.5f, 0.5f, 1.5f, 4, new CubeDeformation(0.1f))
                .texOffs(76, 41).addBox(4.5f, -4.5f, -1.5f, 0.5f, 0.5f, 1.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("ojo_tactico_d", CubeListBuilder.create()
                .texOffs(64, 32).addBox(-3.5f, -5, -5.5f, 3, 3, 1.5f, new CubeDeformation(0))
                .texOffs(119, 37).addBox(-3, -4.5f, -6, 2, 2, 0.5f, new CubeDeformation(0.1f))
                .texOffs(114, 37).addBox(-3, -4.5f, -6.5f, 2, 2, 0.5f, new CubeDeformation(-0.12f))
                .texOffs(106, 0).addBox(-4.5f, -6.5f, -4, 0.5f, 4, 5, new CubeDeformation(0.1f))
                .texOffs(12, 37).addBox(-4.5f, -6.5f, 1, 0.5f, 2, 1.5f, new CubeDeformation(0.08f))
                .texOffs(109, 37).addBox(-5, -5.5f, -2.5f, 0.5f, 1, 2, new CubeDeformation(0))
                .texOffs(90, 32).addBox(-5, -9.5f, 0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("ojo_tactico_i", CubeListBuilder.create().mirror()
                .texOffs(64, 32).addBox(0.5f, -5, -5.5f, 3, 3, 1.5f, new CubeDeformation(0))
                .texOffs(119, 37).addBox(1, -4.5f, -6, 2, 2, 0.5f, new CubeDeformation(0.1f))
                .texOffs(114, 37).addBox(1, -4.5f, -6.5f, 2, 2, 0.5f, new CubeDeformation(-0.12f))
                .texOffs(106, 0).addBox(4, -6.5f, -4, 0.5f, 4, 5, new CubeDeformation(0.1f))
                .texOffs(12, 37).addBox(4, -6.5f, 1, 0.5f, 2, 1.5f, new CubeDeformation(0.08f))
                .texOffs(109, 37).addBox(4.5f, -5.5f, -2.5f, 0.5f, 1, 2, new CubeDeformation(0))
                .texOffs(90, 32).addBox(4.5f, -9.5f, 0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("branquias", CubeListBuilder.create()
                .texOffs(79, 32).addBox(-4, 1, -2.5f, 2.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(73, 32).addBox(1.5f, 1, -2.5f, 2.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(20, 37).addBox(-3.5f, 1.5f, -3, 1.5f, 3, 0.5f, new CubeDeformation(0.1f))
                .texOffs(16, 37).addBox(2, 1.5f, -3, 1.5f, 3, 0.5f, new CubeDeformation(0.1f))
                .texOffs(20, 41).addBox(-3.5f, -0.5f, -3, 1, 2, 1, new CubeDeformation(0))
                .texOffs(124, 37).addBox(2.5f, -0.5f, -3, 1, 2, 1, new CubeDeformation(0))
                .texOffs(12, 25).addBox(-4.5f, -0.5f, -2.5f, 9, 1, 5, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("segundo_corazon", CubeListBuilder.create()
                .texOffs(113, 32).addBox(-1.5f, 2, -2.5f, 3, 3, 0.5f, new CubeDeformation(0.12f))
                .texOffs(97, 37).addBox(-1, 2.5f, -3.5f, 2, 2, 1, new CubeDeformation(-0.05f))
                .texOffs(72, 41).addBox(-2, 1.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(68, 41).addBox(1, 1.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(64, 41).addBox(-2, 4.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(60, 41).addBox(1, 4.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(88, 41).addBox(-0.5f, 5, -2.5f, 1, 1.5f, 0.5f, new CubeDeformation(0.08f)), PartPose.ZERO);
        raiz.addOrReplaceChild("digestor", CubeListBuilder.create()
                .texOffs(92, 32).addBox(-3, 7, -2.5f, 6, 3.5f, 0.5f, new CubeDeformation(0.12f))
                .texOffs(5, 41).addBox(-1, 7.5f, -3, 2, 2, 0.5f, new CubeDeformation(0.05f))
                .texOffs(100, 41).addBox(-2.5f, 8, -3, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(97, 41).addBox(1.5f, 8, -3, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(41, 44).addBox(-2.5f, 10, -3, 5, 0.5f, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4, 0, -2, 8, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_cara", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.08f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada", CubeListBuilder.create()
                .texOffs(103, 25).addBox(-4, 0.5f, -2.5f, 3.5f, 5.5f, 0.5f, new CubeDeformation(0.06f))
                .texOffs(95, 25).addBox(0.5f, 0.5f, -2.5f, 3.5f, 5.5f, 0.5f, new CubeDeformation(0.06f))
                .texOffs(101, 16).addBox(-4, 0.5f, 2, 8, 6, 0.5f, new CubeDeformation(0.06f))
                .texOffs(0, 44).addBox(-3.5f, 6.5f, -2.5f, 7, 0.5f, 0.5f, new CubeDeformation(0.05f))
                .texOffs(92, 16).addBox(-4.5f, 7, -2, 0.5f, 4, 4, new CubeDeformation(0.08f))
                .texOffs(83, 16).addBox(4, 7, -2, 0.5f, 4, 4, new CubeDeformation(0.08f))
                .texOffs(78, 44).addBox(-3.5f, 1.5f, -3, 1.5f, 0.5f, 0.5f, new CubeDeformation(-0.02f))
                .texOffs(74, 44).addBox(2, 1.5f, -3, 1.5f, 0.5f, 0.5f, new CubeDeformation(-0.02f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_cara_d", CubeListBuilder.create()
                .texOffs(0, 25).addBox(-4.5f, -2.5f, -4.5f, 1, 2, 5, new CubeDeformation(0.04f))
                .texOffs(39, 41).addBox(-4.5f, -0.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_cara_i", CubeListBuilder.create().mirror()
                .texOffs(0, 25).addBox(3.5f, -2.5f, -4.5f, 1, 2, 5, new CubeDeformation(0.04f))
                .texOffs(39, 41).addBox(1.5f, -0.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_muslo_d", CubeListBuilder.create()
                .texOffs(118, 16).addBox(-2.5f, 1, -2.5f, 3.5f, 4.5f, 1, new CubeDeformation(0.06f))
                .texOffs(30, 41).addBox(-2.5f, 5.5f, -2.5f, 3.5f, 0.5f, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_muslo_i", CubeListBuilder.create().mirror()
                .texOffs(118, 16).addBox(-1, 1, -2.5f, 3.5f, 4.5f, 1, new CubeDeformation(0.06f))
                .texOffs(30, 41).addBox(-1, 5.5f, -2.5f, 3.5f, 0.5f, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje", CubeListBuilder.create()
                .texOffs(84, 41).addBox(-3.5f, 10, -2.5f, 1.5f, 1.5f, 0.5f, new CubeDeformation(0.1f))
                .texOffs(80, 41).addBox(2, 10, -2.5f, 1.5f, 1.5f, 0.5f, new CubeDeformation(0.1f))
                .texOffs(99, 44).addBox(-3, 10.5f, -3, 0.5f, 0.5f, 0.5f, new CubeDeformation(0.05f))
                .texOffs(97, 44).addBox(2.5f, 10.5f, -3, 0.5f, 0.5f, 0.5f, new CubeDeformation(0.05f))
                .texOffs(15, 41).addBox(-3.5f, 1, 2, 2, 2, 0.5f, new CubeDeformation(0.12f))
                .texOffs(10, 41).addBox(1.5f, 1, 2, 2, 2, 0.5f, new CubeDeformation(0.12f))
                .texOffs(112, 41).addBox(-3, 1.5f, 2.5f, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(109, 41).addBox(2, 1.5f, 2.5f, 1, 1, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("columna_bateria", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.5f, 0, 2, 1, 11.5f, 1, new CubeDeformation(0))
                .texOffs(74, 37).addBox(-1.5f, 0.5f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(94, 44).addBox(-0.5f, 1, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(28, 44).addBox(-3, 0.8f, 2.1f, 6, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(65, 37).addBox(-1.5f, 2.7f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(91, 44).addBox(-0.5f, 3.2f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(15, 44).addBox(-3, 3, 2.1f, 6, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(56, 37).addBox(-1.5f, 4.9f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(88, 44).addBox(-0.5f, 5.4f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(115, 41).addBox(-3, 5.2f, 2.1f, 6, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(47, 37).addBox(-1.5f, 7.1f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(85, 44).addBox(-0.5f, 7.6f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(63, 44).addBox(-2.5f, 7.4f, 2.1f, 5, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(38, 37).addBox(-1.5f, 9.3f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(82, 44).addBox(-0.5f, 9.8f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(52, 44).addBox(-2.5f, 9.6f, 2.1f, 5, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(103, 37).addBox(-1, -1.5f, 2.1f, 2, 1.5f, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_resorte_d", CubeListBuilder.create()
                .texOffs(29, 37).addBox(-2, 4.5f, -2.5f, 4, 2.5f, 0.5f, new CubeDeformation(0.15f))
                .texOffs(55, 41).addBox(-1, 5, -3, 2, 1.5f, 0.5f, new CubeDeformation(0))
                .texOffs(0, 32).addBox(-2, 10, -2, 4, 1, 4, new CubeDeformation(0.35f))
                .texOffs(90, 37).addBox(-1, 4, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(124, 25).addBox(-0.5f, 5.5f, 2.5f, 1, 5, 1, new CubeDeformation(0))
                .texOffs(87, 25).addBox(-1, 6, 2, 2, 3.5f, 2, new CubeDeformation(0))
                .texOffs(83, 37).addBox(-1, 9.5f, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(94, 41).addBox(-2.5f, 5, -1, 0.5f, 1, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_resorte_i", CubeListBuilder.create().mirror()
                .texOffs(29, 37).addBox(-2, 4.5f, -2.5f, 4, 2.5f, 0.5f, new CubeDeformation(0.15f))
                .texOffs(55, 41).addBox(-1, 5, -3, 2, 1.5f, 0.5f, new CubeDeformation(0))
                .texOffs(0, 32).addBox(-2, 10, -2, 4, 1, 4, new CubeDeformation(0.35f))
                .texOffs(90, 37).addBox(-1, 4, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(124, 25).addBox(-0.5f, 5.5f, 2.5f, 1, 5, 1, new CubeDeformation(0))
                .texOffs(87, 25).addBox(-1, 6, 2, 2, 3.5f, 2, new CubeDeformation(0))
                .texOffs(83, 37).addBox(-1, 9.5f, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(94, 41).addBox(2, 5, -1, 0.5f, 1, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_titanio_d", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-2, 0, -2, 4, 6, 4, new CubeDeformation(0.33f))
                .texOffs(40, 25).addBox(-2, 5.5f, -2, 4, 2, 4, new CubeDeformation(0.2f))
                .texOffs(67, 16).addBox(-2, 7, -2, 4, 4, 4, new CubeDeformation(0.36f))
                .texOffs(105, 32).addBox(-1.5f, 4.5f, -3.5f, 3, 3, 1, new CubeDeformation(0))
                .texOffs(111, 25).addBox(-1, 7.5f, -4, 2, 4, 1.5f, new CubeDeformation(0))
                .texOffs(88, 32).addBox(-2.5f, 1, -0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(27, 37).addBox(-2.5f, 7.5f, -0.5f, 0.5f, 3, 0.5f, new CubeDeformation(0.12f))
                .texOffs(91, 41).addBox(-0.5f, 5.5f, -4, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(10, 16).addBox(-2, 11, -4, 4, 1, 6.5f, new CubeDeformation(0.36f))
                .texOffs(118, 25).addBox(-1, 6.5f, 2.5f, 2, 5, 1, new CubeDeformation(0))
                .texOffs(85, 32).addBox(-0.5f, 2.5f, 2.5f, 1, 4, 0.5f, new CubeDeformation(0.1f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_titanio_i", CubeListBuilder.create().mirror()
                .texOffs(90, 0).addBox(-2, 0, -2, 4, 6, 4, new CubeDeformation(0.33f))
                .texOffs(40, 25).addBox(-2, 5.5f, -2, 4, 2, 4, new CubeDeformation(0.2f))
                .texOffs(67, 16).addBox(-2, 7, -2, 4, 4, 4, new CubeDeformation(0.36f))
                .texOffs(105, 32).addBox(-1.5f, 4.5f, -3.5f, 3, 3, 1, new CubeDeformation(0))
                .texOffs(111, 25).addBox(-1, 7.5f, -4, 2, 4, 1.5f, new CubeDeformation(0))
                .texOffs(88, 32).addBox(2, 1, -0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(27, 37).addBox(2, 7.5f, -0.5f, 0.5f, 3, 0.5f, new CubeDeformation(0.12f))
                .texOffs(91, 41).addBox(-0.5f, 5.5f, -4, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(10, 16).addBox(-2, 11, -4, 4, 1, 6.5f, new CubeDeformation(0.36f))
                .texOffs(118, 25).addBox(-1, 6.5f, 2.5f, 2, 5, 1, new CubeDeformation(0))
                .texOffs(85, 32).addBox(-0.5f, 2.5f, 2.5f, 1, 4, 0.5f, new CubeDeformation(0.1f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_d", CubeListBuilder.create()
                .texOffs(31, 16).addBox(-3.5f, -2.5f, -2.5f, 4.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(55, 32).addBox(-4, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(67, 25).addBox(-3.5f, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_i", CubeListBuilder.create().mirror()
                .texOffs(31, 16).addBox(-1, -2.5f, -2.5f, 4.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(55, 32).addBox(3.5f, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(67, 25).addBox(3, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_d", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(27, 41).addBox(-3.5f, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(16, 32).addBox(-3, 4, -2, 4, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_i", CubeListBuilder.create().mirror()
                .texOffs(0, 16).addBox(2.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(27, 41).addBox(3, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(16, 32).addBox(-1, 4, -2, 4, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_d", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3, -2, -2, 4, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_i", CubeListBuilder.create().mirror()
                .texOffs(56, 0).addBox(-1, -2, -2, 4, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_d", CubeListBuilder.create()
                .texOffs(6, 37).addBox(-3.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(106, 41).addBox(-4, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_i", CubeListBuilder.create().mirror()
                .texOffs(6, 37).addBox(2.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(106, 41).addBox(3.5f, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_fino_d", CubeListBuilder.create()
                .texOffs(50, 16).addBox(-2.5f, -2.5f, -2.5f, 3.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(46, 32).addBox(-3, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(56, 25).addBox(-2.5f, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_fino_i", CubeListBuilder.create().mirror()
                .texOffs(50, 16).addBox(-1, -2.5f, -2.5f, 3.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(46, 32).addBox(2.5f, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(56, 25).addBox(2, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_fino_d", CubeListBuilder.create()
                .texOffs(117, 0).addBox(-2.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(24, 41).addBox(-2.5f, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(32, 32).addBox(-2, 4, -2, 3, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_fino_i", CubeListBuilder.create().mirror()
                .texOffs(117, 0).addBox(1.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(24, 41).addBox(2, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(32, 32).addBox(-1, 4, -2, 3, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_fino_d", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2, -2, -2, 3, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_fino_i", CubeListBuilder.create().mirror()
                .texOffs(72, 0).addBox(-1, -2, -2, 3, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_fino_d", CubeListBuilder.create()
                .texOffs(0, 37).addBox(-2.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(103, 41).addBox(-3, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_fino_i", CubeListBuilder.create().mirror()
                .texOffs(0, 37).addBox(1.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(103, 41).addBox(2.5f, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        return LayerDefinition.create(malla, 128, 128);
    }
}
