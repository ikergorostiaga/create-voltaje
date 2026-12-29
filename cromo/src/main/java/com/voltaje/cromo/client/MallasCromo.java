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
            { "acelerador", "cuerpo" },
            { "acelerador_nuca", "cabeza" },
            { "berserker", "cabeza" },
            { "cubierta_hackeo", "cabeza" },
            { "piel_blindada_hombro_d", "brazo_d" },
            { "piel_blindada_hombro_i", "brazo_i" },
            { "piel_blindada_antebrazo_d", "brazo_d" },
            { "piel_blindada_antebrazo_i", "brazo_i" },
            { "nanobots_brazo_d", "brazo_d" },
            { "nanobots_brazo_i", "brazo_i" },
            { "camuflaje_brazo_d", "brazo_d" },
            { "camuflaje_brazo_i", "brazo_i" },
            { "cuchillas_mantis_d", "brazo_d" },
            { "cuchillas_mantis_i", "brazo_i" },
            { "cuchillas_mantis_hoja_d", "brazo_d" },
            { "cuchillas_mantis_hoja_i", "brazo_i" },
            { "brazos_gorila_d", "brazo_d" },
            { "brazos_gorila_i", "brazo_i" },
            { "latigo_energia_d", "brazo_d" },
            { "latigo_energia_i", "brazo_i" },
            { "lanzamisiles", "brazo_i" },
            { "piel_blindada_hombro_fino_d", "brazo_d" },
            { "piel_blindada_hombro_fino_i", "brazo_i" },
            { "piel_blindada_antebrazo_fino_d", "brazo_d" },
            { "piel_blindada_antebrazo_fino_i", "brazo_i" },
            { "nanobots_brazo_fino_d", "brazo_d" },
            { "nanobots_brazo_fino_i", "brazo_i" },
            { "camuflaje_brazo_fino_d", "brazo_d" },
            { "camuflaje_brazo_fino_i", "brazo_i" },
            { "cuchillas_mantis_fino_d", "brazo_d" },
            { "cuchillas_mantis_fino_i", "brazo_i" },
            { "cuchillas_mantis_hoja_fino_d", "brazo_d" },
            { "cuchillas_mantis_hoja_fino_i", "brazo_i" },
            { "brazos_gorila_fino_d", "brazo_d" },
            { "brazos_gorila_fino_i", "brazo_i" },
            { "latigo_energia_fino_d", "brazo_d" },
            { "latigo_energia_fino_i", "brazo_i" },
            { "lanzamisiles_fino", "brazo_i" },
    };

    private MallasCromo() {
    }

    static LayerDefinition crear() {
        MeshDefinition malla = new MeshDefinition();
        PartDefinition raiz = malla.getRoot();
        raiz.addOrReplaceChild("ojo_nocturno_d", CubeListBuilder.create()
                .texOffs(45, 63).addBox(-3.5f, -5, -4.5f, 3, 3, 0.5f, new CubeDeformation(0.05f))
                .texOffs(93, 71).addBox(-3.5f, -5.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.06f))
                .texOffs(0, 67).addBox(-4, -5, -4.5f, 0.5f, 2.5f, 1, new CubeDeformation(0.06f))
                .texOffs(16, 71).addBox(-3, -4.5f, -5, 2, 2, 0.5f, new CubeDeformation(0))
                .texOffs(9, 47).addBox(-4.5f, -5, -3.5f, 0.5f, 1.5f, 4, new CubeDeformation(0.1f))
                .texOffs(16, 74).addBox(-5, -4.5f, -1.5f, 0.5f, 0.5f, 1.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("ojo_nocturno_i", CubeListBuilder.create().mirror()
                .texOffs(45, 63).addBox(0.5f, -5, -4.5f, 3, 3, 0.5f, new CubeDeformation(0.05f))
                .texOffs(93, 71).addBox(0.5f, -5.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.06f))
                .texOffs(0, 67).addBox(3.5f, -5, -4.5f, 0.5f, 2.5f, 1, new CubeDeformation(0.06f))
                .texOffs(16, 71).addBox(1, -4.5f, -5, 2, 2, 0.5f, new CubeDeformation(0))
                .texOffs(9, 47).addBox(4, -5, -3.5f, 0.5f, 1.5f, 4, new CubeDeformation(0.1f))
                .texOffs(16, 74).addBox(4.5f, -4.5f, -1.5f, 0.5f, 0.5f, 1.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("ojo_tactico_d", CubeListBuilder.create()
                .texOffs(88, 58).addBox(-3.5f, -5, -5.5f, 3, 3, 1.5f, new CubeDeformation(0))
                .texOffs(11, 71).addBox(-3, -4.5f, -6, 2, 2, 0.5f, new CubeDeformation(0.1f))
                .texOffs(6, 71).addBox(-3, -4.5f, -6.5f, 2, 2, 0.5f, new CubeDeformation(-0.12f))
                .texOffs(116, 0).addBox(-4.5f, -6.5f, -4, 0.5f, 4, 5, new CubeDeformation(0.1f))
                .texOffs(123, 58).addBox(-4.5f, -6.5f, 1, 0.5f, 2, 1.5f, new CubeDeformation(0.08f))
                .texOffs(123, 67).addBox(-5, -5.5f, -2.5f, 0.5f, 1, 2, new CubeDeformation(0))
                .texOffs(108, 58).addBox(-5, -9.5f, 0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("ojo_tactico_i", CubeListBuilder.create().mirror()
                .texOffs(88, 58).addBox(0.5f, -5, -5.5f, 3, 3, 1.5f, new CubeDeformation(0))
                .texOffs(11, 71).addBox(1, -4.5f, -6, 2, 2, 0.5f, new CubeDeformation(0.1f))
                .texOffs(6, 71).addBox(1, -4.5f, -6.5f, 2, 2, 0.5f, new CubeDeformation(-0.12f))
                .texOffs(116, 0).addBox(4, -6.5f, -4, 0.5f, 4, 5, new CubeDeformation(0.1f))
                .texOffs(123, 58).addBox(4, -6.5f, 1, 0.5f, 2, 1.5f, new CubeDeformation(0.08f))
                .texOffs(123, 67).addBox(4.5f, -5.5f, -2.5f, 0.5f, 1, 2, new CubeDeformation(0))
                .texOffs(108, 58).addBox(4.5f, -9.5f, 0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("branquias", CubeListBuilder.create()
                .texOffs(97, 58).addBox(-4, 1, -2.5f, 2.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(122, 53).addBox(1.5f, 1, -2.5f, 2.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(124, 63).addBox(-3.5f, 1.5f, -3, 1.5f, 3, 0.5f, new CubeDeformation(0.1f))
                .texOffs(120, 63).addBox(2, 1.5f, -3, 1.5f, 3, 0.5f, new CubeDeformation(0.1f))
                .texOffs(45, 71).addBox(-3.5f, -0.5f, -3, 1, 2, 1, new CubeDeformation(0))
                .texOffs(41, 71).addBox(2.5f, -0.5f, -3, 1, 2, 1, new CubeDeformation(0))
                .texOffs(94, 34).addBox(-4.5f, -0.5f, -2.5f, 9, 1, 5, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("segundo_corazon", CubeListBuilder.create()
                .texOffs(38, 63).addBox(-1.5f, 2, -2.5f, 3, 3, 0.5f, new CubeDeformation(0.12f))
                .texOffs(105, 67).addBox(-1, 2.5f, -3.5f, 2, 2, 1, new CubeDeformation(-0.05f))
                .texOffs(12, 74).addBox(-2, 1.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(8, 74).addBox(1, 1.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(4, 74).addBox(-2, 4.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(0, 74).addBox(1, 4.5f, -3, 1, 1, 1, new CubeDeformation(0))
                .texOffs(28, 74).addBox(-0.5f, 5, -2.5f, 1, 1.5f, 0.5f, new CubeDeformation(0.08f)), PartPose.ZERO);
        raiz.addOrReplaceChild("digestor", CubeListBuilder.create()
                .texOffs(110, 58).addBox(-3, 7, -2.5f, 6, 3.5f, 0.5f, new CubeDeformation(0.12f))
                .texOffs(21, 71).addBox(-1, 7.5f, -3, 2, 2, 0.5f, new CubeDeformation(0.05f))
                .texOffs(76, 74).addBox(-2.5f, 8, -3, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(73, 74).addBox(1.5f, 8, -3, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(26, 76).addBox(-2.5f, 10, -3, 5, 0.5f, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots", CubeListBuilder.create()
                .texOffs(32, 0).addBox(-4, 0, -2, 8, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_cara", CubeListBuilder.create()
                .texOffs(0, 0).addBox(-4, -8, -4, 8, 8, 8, new CubeDeformation(0.08f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada", CubeListBuilder.create()
                .texOffs(34, 47).addBox(-4, 0.5f, -2.5f, 3.5f, 5.5f, 0.5f, new CubeDeformation(0.06f))
                .texOffs(26, 47).addBox(0.5f, 0.5f, -2.5f, 3.5f, 5.5f, 0.5f, new CubeDeformation(0.06f))
                .texOffs(92, 26).addBox(-4, 0.5f, 2, 8, 6, 0.5f, new CubeDeformation(0.06f))
                .texOffs(100, 74).addBox(-3.5f, 6.5f, -2.5f, 7, 0.5f, 0.5f, new CubeDeformation(0.05f))
                .texOffs(52, 26).addBox(-4.5f, 7, -2, 0.5f, 4, 4, new CubeDeformation(0.08f))
                .texOffs(43, 26).addBox(4, 7, -2, 0.5f, 4, 4, new CubeDeformation(0.08f))
                .texOffs(91, 76).addBox(-3.5f, 1.5f, -3, 1.5f, 0.5f, 0.5f, new CubeDeformation(-0.02f))
                .texOffs(87, 76).addBox(2, 1.5f, -3, 1.5f, 0.5f, 0.5f, new CubeDeformation(-0.02f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_cara_d", CubeListBuilder.create()
                .texOffs(14, 34).addBox(-4.5f, -2.5f, -4.5f, 1, 2, 5, new CubeDeformation(0.04f))
                .texOffs(85, 71).addBox(-4.5f, -0.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_cara_i", CubeListBuilder.create().mirror()
                .texOffs(14, 34).addBox(3.5f, -2.5f, -4.5f, 1, 2, 5, new CubeDeformation(0.04f))
                .texOffs(85, 71).addBox(1.5f, -0.5f, -4.5f, 3, 0.5f, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_muslo_d", CubeListBuilder.create()
                .texOffs(0, 47).addBox(-2.5f, 1, -2.5f, 3.5f, 4.5f, 1, new CubeDeformation(0.06f))
                .texOffs(67, 71).addBox(-2.5f, 5.5f, -2.5f, 3.5f, 0.5f, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_muslo_i", CubeListBuilder.create().mirror()
                .texOffs(0, 47).addBox(-1, 1, -2.5f, 3.5f, 4.5f, 1, new CubeDeformation(0.06f))
                .texOffs(67, 71).addBox(-1, 5.5f, -2.5f, 3.5f, 0.5f, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje", CubeListBuilder.create()
                .texOffs(24, 74).addBox(-3.5f, 10, -2.5f, 1.5f, 1.5f, 0.5f, new CubeDeformation(0.1f))
                .texOffs(20, 74).addBox(2, 10, -2.5f, 1.5f, 1.5f, 0.5f, new CubeDeformation(0.1f))
                .texOffs(110, 76).addBox(-3, 10.5f, -3, 0.5f, 0.5f, 0.5f, new CubeDeformation(0.05f))
                .texOffs(126, 71).addBox(2.5f, 10.5f, -3, 0.5f, 0.5f, 0.5f, new CubeDeformation(0.05f))
                .texOffs(36, 71).addBox(-3.5f, 1, 2, 2, 2, 0.5f, new CubeDeformation(0.12f))
                .texOffs(31, 71).addBox(1.5f, 1, 2, 2, 2, 0.5f, new CubeDeformation(0.12f))
                .texOffs(91, 74).addBox(-3, 1.5f, 2.5f, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(88, 74).addBox(2, 1.5f, 2.5f, 1, 1, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("columna_bateria", CubeListBuilder.create()
                .texOffs(86, 0).addBox(-0.5f, 0, 2, 1, 11.5f, 1, new CubeDeformation(0))
                .texOffs(82, 67).addBox(-1.5f, 0.5f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(107, 76).addBox(-0.5f, 1, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(13, 76).addBox(-3, 0.8f, 2.1f, 6, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(73, 67).addBox(-1.5f, 2.7f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(104, 76).addBox(-0.5f, 3.2f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(0, 76).addBox(-3, 3, 2.1f, 6, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(64, 67).addBox(-1.5f, 4.9f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(101, 76).addBox(-0.5f, 5.4f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(115, 74).addBox(-3, 5.2f, 2.1f, 6, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(55, 67).addBox(-1.5f, 7.1f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(98, 76).addBox(-0.5f, 7.6f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(48, 76).addBox(-2.5f, 7.4f, 2.1f, 5, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(46, 67).addBox(-1.5f, 9.3f, 2.2f, 3, 1.5f, 1.2f, new CubeDeformation(0))
                .texOffs(95, 76).addBox(-0.5f, 9.8f, 3.4f, 1, 0.5f, 0.5f, new CubeDeformation(0))
                .texOffs(37, 76).addBox(-2.5f, 9.6f, 2.1f, 5, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(0, 71).addBox(-1, -1.5f, 2.1f, 2, 1.5f, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_resorte_d", CubeListBuilder.create()
                .texOffs(37, 67).addBox(-2, 4.5f, -2.5f, 4, 2.5f, 0.5f, new CubeDeformation(0.15f))
                .texOffs(101, 71).addBox(-1, 5, -3, 2, 1.5f, 0.5f, new CubeDeformation(0))
                .texOffs(77, 47).addBox(-2, 10, -2, 4, 1, 4, new CubeDeformation(0.35f))
                .texOffs(98, 67).addBox(-1, 4, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(49, 47).addBox(-0.5f, 5.5f, 2.5f, 1, 5, 1, new CubeDeformation(0))
                .texOffs(18, 47).addBox(-1, 6, 2, 2, 3.5f, 2, new CubeDeformation(0))
                .texOffs(91, 67).addBox(-1, 9.5f, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(34, 74).addBox(-2.5f, 5, -1, 0.5f, 1, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_resorte_i", CubeListBuilder.create().mirror()
                .texOffs(37, 67).addBox(-2, 4.5f, -2.5f, 4, 2.5f, 0.5f, new CubeDeformation(0.15f))
                .texOffs(101, 71).addBox(-1, 5, -3, 2, 1.5f, 0.5f, new CubeDeformation(0))
                .texOffs(77, 47).addBox(-2, 10, -2, 4, 1, 4, new CubeDeformation(0.35f))
                .texOffs(98, 67).addBox(-1, 4, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(49, 47).addBox(-0.5f, 5.5f, 2.5f, 1, 5, 1, new CubeDeformation(0))
                .texOffs(18, 47).addBox(-1, 6, 2, 2, 3.5f, 2, new CubeDeformation(0))
                .texOffs(91, 67).addBox(-1, 9.5f, 2, 2, 1.5f, 1.5f, new CubeDeformation(0))
                .texOffs(34, 74).addBox(2, 5, -1, 0.5f, 1, 1, new CubeDeformation(0.05f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_titanio_d", CubeListBuilder.create()
                .texOffs(100, 0).addBox(-2, 0, -2, 4, 6, 4, new CubeDeformation(0.33f))
                .texOffs(0, 41).addBox(-2, 5.5f, -2, 4, 2, 4, new CubeDeformation(0.2f))
                .texOffs(17, 26).addBox(-2, 7, -2, 4, 4, 4, new CubeDeformation(0.36f))
                .texOffs(30, 63).addBox(-1.5f, 4.5f, -3.5f, 3, 3, 1, new CubeDeformation(0))
                .texOffs(42, 47).addBox(-1, 7.5f, -4, 2, 4, 1.5f, new CubeDeformation(0))
                .texOffs(106, 58).addBox(-2.5f, 1, -0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(15, 67).addBox(-2.5f, 7.5f, -0.5f, 0.5f, 3, 0.5f, new CubeDeformation(0.12f))
                .texOffs(31, 74).addBox(-0.5f, 5.5f, -4, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(80, 16).addBox(-2, 11, -4, 4, 1, 6.5f, new CubeDeformation(0.36f))
                .texOffs(122, 34).addBox(-1, 6.5f, 2.5f, 2, 5, 1, new CubeDeformation(0))
                .texOffs(125, 47).addBox(-0.5f, 2.5f, 2.5f, 1, 4, 0.5f, new CubeDeformation(0.1f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piernas_titanio_i", CubeListBuilder.create().mirror()
                .texOffs(100, 0).addBox(-2, 0, -2, 4, 6, 4, new CubeDeformation(0.33f))
                .texOffs(0, 41).addBox(-2, 5.5f, -2, 4, 2, 4, new CubeDeformation(0.2f))
                .texOffs(17, 26).addBox(-2, 7, -2, 4, 4, 4, new CubeDeformation(0.36f))
                .texOffs(30, 63).addBox(-1.5f, 4.5f, -3.5f, 3, 3, 1, new CubeDeformation(0))
                .texOffs(42, 47).addBox(-1, 7.5f, -4, 2, 4, 1.5f, new CubeDeformation(0))
                .texOffs(106, 58).addBox(2, 1, -0.5f, 0.5f, 4, 0.5f, new CubeDeformation(0.1f))
                .texOffs(15, 67).addBox(2, 7.5f, -0.5f, 0.5f, 3, 0.5f, new CubeDeformation(0.12f))
                .texOffs(31, 74).addBox(-0.5f, 5.5f, -4, 1, 1, 0.5f, new CubeDeformation(0))
                .texOffs(80, 16).addBox(-2, 11, -4, 4, 1, 6.5f, new CubeDeformation(0.36f))
                .texOffs(122, 34).addBox(-1, 6.5f, 2.5f, 2, 5, 1, new CubeDeformation(0))
                .texOffs(125, 47).addBox(-0.5f, 2.5f, 2.5f, 1, 4, 0.5f, new CubeDeformation(0.1f)), PartPose.ZERO);
        raiz.addOrReplaceChild("acelerador", CubeListBuilder.create()
                .texOffs(56, 58).addBox(-2.5f, -1, 2.1f, 5, 2.5f, 1.6f, new CubeDeformation(0.1f))
                .texOffs(97, 74).addBox(-2, -0.5f, 3.7f, 1, 1.5f, 0.4f, new CubeDeformation(0))
                .texOffs(94, 74).addBox(1, -0.5f, 3.7f, 1, 1.5f, 0.4f, new CubeDeformation(0))
                .texOffs(121, 71).addBox(-4, -0.6f, 2.4f, 1.4f, 0.4f, 1, new CubeDeformation(0))
                .texOffs(116, 71).addBox(2.6f, -0.6f, 2.4f, 1.4f, 0.4f, 1, new CubeDeformation(0))
                .texOffs(111, 71).addBox(-4, 0.6f, 2.4f, 1.4f, 0.4f, 1, new CubeDeformation(0))
                .texOffs(106, 71).addBox(2.6f, 0.6f, 2.4f, 1.4f, 0.4f, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("acelerador_nuca", CubeListBuilder.create()
                .texOffs(20, 63).addBox(-2, -4, 4, 4, 3, 0.6f, new CubeDeformation(0.05f))
                .texOffs(65, 71).addBox(-1.5f, -3.5f, 4.6f, 0.6f, 2, 0.3f, new CubeDeformation(0))
                .texOffs(63, 71).addBox(-0.3f, -3.5f, 4.6f, 0.6f, 2, 0.3f, new CubeDeformation(0))
                .texOffs(61, 71).addBox(0.9f, -3.5f, 4.6f, 0.6f, 2, 0.3f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("berserker", CubeListBuilder.create()
                .texOffs(66, 26).addBox(-4, -8, -4, 8, 1.6f, 5, new CubeDeformation(0.35f))
                .texOffs(101, 63).addBox(-1, -9.2f, -4.6f, 2, 2.4f, 1.4f, new CubeDeformation(0))
                .texOffs(81, 76).addBox(-3.5f, -7.6f, -4.7f, 2.2f, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(75, 76).addBox(1.3f, -7.6f, -4.7f, 2.2f, 0.5f, 0.4f, new CubeDeformation(0))
                .texOffs(25, 67).addBox(-2.5f, -1.4f, -4.7f, 5, 1.4f, 0.8f, new CubeDeformation(0.05f))
                .texOffs(76, 71).addBox(-2, -2, -4.6f, 4, 0.7f, 0.5f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("cubierta_hackeo", CubeListBuilder.create()
                .texOffs(33, 26).addBox(4, -5, -1.5f, 0.8f, 3.5f, 4, new CubeDeformation(0.05f))
                .texOffs(66, 63).addBox(4.8f, -4.5f, -1, 0.3f, 0.5f, 3, new CubeDeformation(0))
                .texOffs(26, 71).addBox(4.8f, -3.3f, -1, 0.3f, 0.5f, 2, new CubeDeformation(0))
                .texOffs(103, 58).addBox(4.2f, -8.5f, 1, 0.6f, 3.6f, 0.6f, new CubeDeformation(0))
                .texOffs(79, 74).addBox(4.2f, -9.1f, 1, 0.6f, 0.6f, 0.6f, new CubeDeformation(0.02f))
                .texOffs(58, 71).addBox(4, -1.8f, 0, 0.7f, 2.2f, 0.7f, new CubeDeformation(0))
                .texOffs(55, 71).addBox(4, -1.8f, 1.4f, 0.7f, 2.2f, 0.7f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_d", CubeListBuilder.create()
                .texOffs(101, 16).addBox(-3.5f, -2.5f, -2.5f, 4.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(79, 58).addBox(-4, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(117, 41).addBox(-3.5f, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_i", CubeListBuilder.create().mirror()
                .texOffs(101, 16).addBox(-1, -2.5f, -2.5f, 4.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(79, 58).addBox(3.5f, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(117, 41).addBox(3, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_d", CubeListBuilder.create()
                .texOffs(66, 16).addBox(-3.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(52, 71).addBox(-3.5f, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(93, 47).addBox(-3, 4, -2, 4, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_i", CubeListBuilder.create().mirror()
                .texOffs(66, 16).addBox(2.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(52, 71).addBox(3, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(93, 47).addBox(-1, 4, -2, 4, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_d", CubeListBuilder.create()
                .texOffs(56, 0).addBox(-3, -2, -2, 4, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_i", CubeListBuilder.create().mirror()
                .texOffs(56, 0).addBox(-1, -2, -2, 4, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_d", CubeListBuilder.create()
                .texOffs(114, 63).addBox(-3.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(85, 74).addBox(-4, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_i", CubeListBuilder.create().mirror()
                .texOffs(114, 63).addBox(2.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(85, 74).addBox(3.5f, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("cuchillas_mantis_d", CubeListBuilder.create()
                .texOffs(64, 53).addBox(-3, 3.5f, -2, 4, 1, 4, new CubeDeformation(0.36f))
                .texOffs(80, 34).addBox(-3.5f, 4, -2, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(74, 34).addBox(-3.5f, 4, 0.5f, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(57, 47).addBox(-3.5f, 4, -0.5f, 1, 5, 1, new CubeDeformation(0.1f))
                .texOffs(59, 63).addBox(-4, 3, -1, 1.5f, 1.5f, 2, new CubeDeformation(0.1f))
                .texOffs(12, 67).addBox(-3.5f, 5, -2.5f, 1, 3, 0.5f, new CubeDeformation(0))
                .texOffs(48, 53).addBox(-3, 9, -2, 4, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("cuchillas_mantis_i", CubeListBuilder.create().mirror()
                .texOffs(64, 53).addBox(-1, 3.5f, -2, 4, 1, 4, new CubeDeformation(0.36f))
                .texOffs(80, 34).addBox(2, 4, -2, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(74, 34).addBox(2, 4, 0.5f, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(57, 47).addBox(2.5f, 4, -0.5f, 1, 5, 1, new CubeDeformation(0.1f))
                .texOffs(59, 63).addBox(2.5f, 3, -1, 1.5f, 1.5f, 2, new CubeDeformation(0.1f))
                .texOffs(12, 67).addBox(2.5f, 5, -2.5f, 1, 3, 0.5f, new CubeDeformation(0))
                .texOffs(48, 53).addBox(-1, 9, -2, 4, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("cuchillas_mantis_hoja_d", CubeListBuilder.create()
                .texOffs(95, 0).addBox(-0.35f, 0, -0.8f, 0.7f, 9, 1.6f, new CubeDeformation(0))
                .texOffs(61, 26).addBox(-0.25f, 8.6f, -1.6f, 0.5f, 6, 1.8f, new CubeDeformation(0))
                .texOffs(90, 34).addBox(-0.2f, 14, -2.6f, 0.4f, 5, 1.6f, new CubeDeformation(0))
                .texOffs(78, 16).addBox(-0.12f, 1, -1.2f, 0.24f, 8, 0.4f, new CubeDeformation(0))
                .texOffs(125, 26).addBox(-0.12f, 8.6f, -2, 0.24f, 6, 0.4f, new CubeDeformation(0))
                .texOffs(75, 47).addBox(-0.12f, 14, -3, 0.24f, 5.4f, 0.4f, new CubeDeformation(0)), PartPose.offsetAndRotation(-3.8f, 4, 0, 0, 0, 0));
        raiz.addOrReplaceChild("cuchillas_mantis_hoja_i", CubeListBuilder.create().mirror()
                .texOffs(95, 0).addBox(-0.35f, 0, -0.8f, 0.7f, 9, 1.6f, new CubeDeformation(0))
                .texOffs(61, 26).addBox(-0.25f, 8.6f, -1.6f, 0.5f, 6, 1.8f, new CubeDeformation(0))
                .texOffs(90, 34).addBox(-0.2f, 14, -2.6f, 0.4f, 5, 1.6f, new CubeDeformation(0))
                .texOffs(78, 16).addBox(-0.12f, 1, -1.2f, 0.24f, 8, 0.4f, new CubeDeformation(0))
                .texOffs(125, 26).addBox(-0.12f, 8.6f, -2, 0.24f, 6, 0.4f, new CubeDeformation(0))
                .texOffs(75, 47).addBox(-0.12f, 14, -3, 0.24f, 5.4f, 0.4f, new CubeDeformation(0)), PartPose.offsetAndRotation(3.8f, 4, 0, 0, 0, 0));
        raiz.addOrReplaceChild("brazos_gorila_d", CubeListBuilder.create()
                .texOffs(0, 16).addBox(-3, 5, -2, 4, 5.5f, 4, new CubeDeformation(0.75f))
                .texOffs(48, 41).addBox(-3, 9, -2, 4, 2, 4, new CubeDeformation(1))
                .texOffs(94, 63).addBox(-3.5f, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(87, 63).addBox(0, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(32, 41).addBox(-3, 2.5f, -2, 4, 2, 4, new CubeDeformation(0.3f))
                .texOffs(70, 47).addBox(-4, 0, -1.5f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(67, 47).addBox(-4, 0, 0.8f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(38, 34).addBox(-3.5f, -2.5f, -2, 2, 3, 4, new CubeDeformation(0.55f))
                .texOffs(59, 76).addBox(-3, 7, -3, 4, 0.6f, 0.4f, new CubeDeformation(0.1f))
                .texOffs(23, 67).addBox(-4, 6, -1.5f, 0.4f, 3, 0.6f, new CubeDeformation(0))
                .texOffs(21, 67).addBox(-4, 6, 0.9f, 0.4f, 3, 0.6f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("brazos_gorila_i", CubeListBuilder.create().mirror()
                .texOffs(0, 16).addBox(-1, 5, -2, 4, 5.5f, 4, new CubeDeformation(0.75f))
                .texOffs(48, 41).addBox(-1, 9, -2, 4, 2, 4, new CubeDeformation(1))
                .texOffs(94, 63).addBox(2.1f, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(87, 63).addBox(-1.4f, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(32, 41).addBox(-1, 2.5f, -2, 4, 2, 4, new CubeDeformation(0.3f))
                .texOffs(70, 47).addBox(3.3f, 0, -1.5f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(67, 47).addBox(3.3f, 0, 0.8f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(38, 34).addBox(1.5f, -2.5f, -2, 2, 3, 4, new CubeDeformation(0.55f))
                .texOffs(59, 76).addBox(-1, 7, -3, 4, 0.6f, 0.4f, new CubeDeformation(0.1f))
                .texOffs(23, 67).addBox(3.6f, 6, -1.5f, 0.4f, 3, 0.6f, new CubeDeformation(0))
                .texOffs(21, 67).addBox(3.6f, 6, 0.9f, 0.4f, 3, 0.6f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("latigo_energia_d", CubeListBuilder.create()
                .texOffs(16, 41).addBox(-3, 7.5f, -2, 4, 1.5f, 4, new CubeDeformation(0.4f))
                .texOffs(109, 26).addBox(-3, 4, -2, 4, 3, 4, new CubeDeformation(0.3f))
                .texOffs(0, 53).addBox(-3, 3, -2, 4, 1, 4, new CubeDeformation(0.38f))
                .texOffs(56, 34).addBox(-4, 5, -1, 1, 4.5f, 2, new CubeDeformation(0))
                .texOffs(117, 67).addBox(-4, 9.5f, -1, 1, 1, 2, new CubeDeformation(0.05f))
                .texOffs(109, 47).addBox(-3, 9, -2, 4, 0.4f, 4, new CubeDeformation(0.36f)), PartPose.ZERO);
        raiz.addOrReplaceChild("latigo_energia_i", CubeListBuilder.create().mirror()
                .texOffs(16, 41).addBox(-1, 7.5f, -2, 4, 1.5f, 4, new CubeDeformation(0.4f))
                .texOffs(109, 26).addBox(-1, 4, -2, 4, 3, 4, new CubeDeformation(0.3f))
                .texOffs(0, 53).addBox(-1, 3, -2, 4, 1, 4, new CubeDeformation(0.38f))
                .texOffs(56, 34).addBox(3, 5, -1, 1, 4.5f, 2, new CubeDeformation(0))
                .texOffs(117, 67).addBox(3, 9.5f, -1, 1, 1, 2, new CubeDeformation(0.05f))
                .texOffs(109, 47).addBox(-1, 9, -2, 4, 0.4f, 4, new CubeDeformation(0.36f)), PartPose.ZERO);
        raiz.addOrReplaceChild("lanzamisiles", CubeListBuilder.create()
                .texOffs(43, 16).addBox(2, 2, -2, 2.2f, 6, 4, new CubeDeformation(0.1f))
                .texOffs(32, 53).addBox(-1, 3, -2, 4, 1, 4, new CubeDeformation(0.3f))
                .texOffs(16, 53).addBox(-1, 6.5f, -2, 4, 1, 4, new CubeDeformation(0.3f))
                .texOffs(10, 63).addBox(2, 1.5f, -1.5f, 2, 0.5f, 3, new CubeDeformation(0.1f))
                .texOffs(70, 74).addBox(2.2f, 8, -1.7f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(67, 74).addBox(2.2f, 8, -0.45f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(64, 74).addBox(2.2f, 8, 0.8f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(61, 74).addBox(3.1f, 8, -1.7f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(58, 74).addBox(3.1f, 8, -0.45f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(55, 74).addBox(3.1f, 8, 0.8f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(6, 67).addBox(4.2f, 3, -0.5f, 0.3f, 3, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_fino_d", CubeListBuilder.create()
                .texOffs(0, 26).addBox(-2.5f, -2.5f, -2.5f, 3.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(70, 58).addBox(-3, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(106, 41).addBox(-2.5f, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_hombro_fino_i", CubeListBuilder.create().mirror()
                .texOffs(0, 26).addBox(-1, -2.5f, -2.5f, 3.5f, 3, 5, new CubeDeformation(0.12f))
                .texOffs(70, 58).addBox(2.5f, 0.5f, -2, 0.5f, 1, 4, new CubeDeformation(0))
                .texOffs(106, 41).addBox(2, -1, -2.5f, 0.5f, 0.5f, 5, new CubeDeformation(0.16f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_fino_d", CubeListBuilder.create()
                .texOffs(56, 16).addBox(-2.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(49, 71).addBox(-2.5f, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(80, 53).addBox(-2, 4, -2, 3, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("piel_blindada_antebrazo_fino_i", CubeListBuilder.create().mirror()
                .texOffs(56, 16).addBox(1.5f, 4.5f, -2, 1, 4.5f, 4, new CubeDeformation(0.2f))
                .texOffs(49, 71).addBox(2, 6, -0.5f, 0.5f, 1.5f, 1, new CubeDeformation(0.24f))
                .texOffs(80, 53).addBox(-1, 4, -2, 3, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_fino_d", CubeListBuilder.create()
                .texOffs(72, 0).addBox(-2, -2, -2, 3, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("nanobots_brazo_fino_i", CubeListBuilder.create().mirror()
                .texOffs(72, 0).addBox(-1, -2, -2, 3, 12, 4, new CubeDeformation(0.31f)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_fino_d", CubeListBuilder.create()
                .texOffs(108, 63).addBox(-2.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(82, 74).addBox(-3, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("camuflaje_brazo_fino_i", CubeListBuilder.create().mirror()
                .texOffs(108, 63).addBox(1.5f, 1.5f, -1, 1, 2, 2, new CubeDeformation(0.1f))
                .texOffs(82, 74).addBox(2.5f, 2, -0.5f, 0.5f, 1, 1, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("cuchillas_mantis_fino_d", CubeListBuilder.create()
                .texOffs(42, 58).addBox(-2, 3.5f, -2, 3, 1, 4, new CubeDeformation(0.36f))
                .texOffs(68, 34).addBox(-2.5f, 4, -2, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(62, 34).addBox(-2.5f, 4, 0.5f, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(53, 47).addBox(-2.5f, 4, -0.5f, 1, 5, 1, new CubeDeformation(0.1f))
                .texOffs(52, 63).addBox(-3, 3, -1, 1.5f, 1.5f, 2, new CubeDeformation(0.1f))
                .texOffs(9, 67).addBox(-2.5f, 5, -2.5f, 1, 3, 0.5f, new CubeDeformation(0))
                .texOffs(28, 58).addBox(-2, 9, -2, 3, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("cuchillas_mantis_fino_i", CubeListBuilder.create().mirror()
                .texOffs(42, 58).addBox(-1, 3.5f, -2, 3, 1, 4, new CubeDeformation(0.36f))
                .texOffs(68, 34).addBox(1, 4, -2, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(62, 34).addBox(1, 4, 0.5f, 1.5f, 5, 1.5f, new CubeDeformation(0.22f))
                .texOffs(53, 47).addBox(1.5f, 4, -0.5f, 1, 5, 1, new CubeDeformation(0.1f))
                .texOffs(52, 63).addBox(1.5f, 3, -1, 1.5f, 1.5f, 2, new CubeDeformation(0.1f))
                .texOffs(9, 67).addBox(1.5f, 5, -2.5f, 1, 3, 0.5f, new CubeDeformation(0))
                .texOffs(28, 58).addBox(-1, 9, -2, 3, 0.5f, 4, new CubeDeformation(0.34f)), PartPose.ZERO);
        raiz.addOrReplaceChild("cuchillas_mantis_hoja_fino_d", CubeListBuilder.create()
                .texOffs(90, 0).addBox(-0.35f, 0, -0.8f, 0.7f, 9, 1.6f, new CubeDeformation(0))
                .texOffs(120, 16).addBox(-0.25f, 8.6f, -1.6f, 0.5f, 6, 1.8f, new CubeDeformation(0))
                .texOffs(86, 34).addBox(-0.2f, 14, -2.6f, 0.4f, 5, 1.6f, new CubeDeformation(0))
                .texOffs(76, 16).addBox(-0.12f, 1, -1.2f, 0.24f, 8, 0.4f, new CubeDeformation(0))
                .texOffs(125, 16).addBox(-0.12f, 8.6f, -2, 0.24f, 6, 0.4f, new CubeDeformation(0))
                .texOffs(73, 47).addBox(-0.12f, 14, -3, 0.24f, 5.4f, 0.4f, new CubeDeformation(0)), PartPose.offsetAndRotation(-2.8f, 4, 0, 0, 0, 0));
        raiz.addOrReplaceChild("cuchillas_mantis_hoja_fino_i", CubeListBuilder.create().mirror()
                .texOffs(90, 0).addBox(-0.35f, 0, -0.8f, 0.7f, 9, 1.6f, new CubeDeformation(0))
                .texOffs(120, 16).addBox(-0.25f, 8.6f, -1.6f, 0.5f, 6, 1.8f, new CubeDeformation(0))
                .texOffs(86, 34).addBox(-0.2f, 14, -2.6f, 0.4f, 5, 1.6f, new CubeDeformation(0))
                .texOffs(76, 16).addBox(-0.12f, 1, -1.2f, 0.24f, 8, 0.4f, new CubeDeformation(0))
                .texOffs(125, 16).addBox(-0.12f, 8.6f, -2, 0.24f, 6, 0.4f, new CubeDeformation(0))
                .texOffs(73, 47).addBox(-0.12f, 14, -3, 0.24f, 5.4f, 0.4f, new CubeDeformation(0)), PartPose.offsetAndRotation(2.8f, 4, 0, 0, 0, 0));
        raiz.addOrReplaceChild("brazos_gorila_fino_d", CubeListBuilder.create()
                .texOffs(16, 16).addBox(-2, 5, -2, 3, 5.5f, 4, new CubeDeformation(0.75f))
                .texOffs(92, 41).addBox(-2, 9, -2, 3, 2, 4, new CubeDeformation(1))
                .texOffs(80, 63).addBox(-2.5f, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(73, 63).addBox(0, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(78, 41).addBox(-2, 2.5f, -2, 3, 2, 4, new CubeDeformation(0.3f))
                .texOffs(64, 47).addBox(-3, 0, -1.5f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(61, 47).addBox(-3, 0, 0.8f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(26, 34).addBox(-2.5f, -2.5f, -2, 2, 3, 4, new CubeDeformation(0.55f))
                .texOffs(68, 76).addBox(-2, 7, -3, 3, 0.6f, 0.4f, new CubeDeformation(0.1f))
                .texOffs(19, 67).addBox(-3, 6, -1.5f, 0.4f, 3, 0.6f, new CubeDeformation(0))
                .texOffs(17, 67).addBox(-3, 6, 0.9f, 0.4f, 3, 0.6f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("brazos_gorila_fino_i", CubeListBuilder.create().mirror()
                .texOffs(16, 16).addBox(-1, 5, -2, 3, 5.5f, 4, new CubeDeformation(0.75f))
                .texOffs(92, 41).addBox(-1, 9, -2, 3, 2, 4, new CubeDeformation(1))
                .texOffs(80, 63).addBox(1.1f, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(73, 63).addBox(-1.4f, 10.5f, -2.5f, 1.4f, 1.6f, 2, new CubeDeformation(0.2f))
                .texOffs(78, 41).addBox(-1, 2.5f, -2, 3, 2, 4, new CubeDeformation(0.3f))
                .texOffs(64, 47).addBox(2.3f, 0, -1.5f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(61, 47).addBox(2.3f, 0, 0.8f, 0.7f, 5, 0.7f, new CubeDeformation(0))
                .texOffs(26, 34).addBox(0.5f, -2.5f, -2, 2, 3, 4, new CubeDeformation(0.55f))
                .texOffs(68, 76).addBox(-1, 7, -3, 3, 0.6f, 0.4f, new CubeDeformation(0.1f))
                .texOffs(19, 67).addBox(2.6f, 6, -1.5f, 0.4f, 3, 0.6f, new CubeDeformation(0))
                .texOffs(17, 67).addBox(2.6f, 6, 0.9f, 0.4f, 3, 0.6f, new CubeDeformation(0)), PartPose.ZERO);
        raiz.addOrReplaceChild("latigo_energia_fino_d", CubeListBuilder.create()
                .texOffs(64, 41).addBox(-2, 7.5f, -2, 3, 1.5f, 4, new CubeDeformation(0.4f))
                .texOffs(0, 34).addBox(-2, 4, -2, 3, 3, 4, new CubeDeformation(0.3f))
                .texOffs(108, 53).addBox(-2, 3, -2, 3, 1, 4, new CubeDeformation(0.38f))
                .texOffs(50, 34).addBox(-3, 5, -1, 1, 4.5f, 2, new CubeDeformation(0))
                .texOffs(111, 67).addBox(-3, 9.5f, -1, 1, 1, 2, new CubeDeformation(0.05f))
                .texOffs(94, 53).addBox(-2, 9, -2, 3, 0.4f, 4, new CubeDeformation(0.36f)), PartPose.ZERO);
        raiz.addOrReplaceChild("latigo_energia_fino_i", CubeListBuilder.create().mirror()
                .texOffs(64, 41).addBox(-1, 7.5f, -2, 3, 1.5f, 4, new CubeDeformation(0.4f))
                .texOffs(0, 34).addBox(-1, 4, -2, 3, 3, 4, new CubeDeformation(0.3f))
                .texOffs(108, 53).addBox(-1, 3, -2, 3, 1, 4, new CubeDeformation(0.38f))
                .texOffs(50, 34).addBox(2, 5, -1, 1, 4.5f, 2, new CubeDeformation(0))
                .texOffs(111, 67).addBox(2, 9.5f, -1, 1, 1, 2, new CubeDeformation(0.05f))
                .texOffs(94, 53).addBox(-1, 9, -2, 3, 0.4f, 4, new CubeDeformation(0.36f)), PartPose.ZERO);
        raiz.addOrReplaceChild("lanzamisiles_fino", CubeListBuilder.create()
                .texOffs(30, 16).addBox(1, 2, -2, 2.2f, 6, 4, new CubeDeformation(0.1f))
                .texOffs(14, 58).addBox(-1, 3, -2, 3, 1, 4, new CubeDeformation(0.3f))
                .texOffs(0, 58).addBox(-1, 6.5f, -2, 3, 1, 4, new CubeDeformation(0.3f))
                .texOffs(0, 63).addBox(1, 1.5f, -1.5f, 2, 0.5f, 3, new CubeDeformation(0.1f))
                .texOffs(52, 74).addBox(1.2f, 8, -1.7f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(49, 74).addBox(1.2f, 8, -0.45f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(46, 74).addBox(1.2f, 8, 0.8f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(43, 74).addBox(2.1f, 8, -1.7f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(40, 74).addBox(2.1f, 8, -0.45f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(37, 74).addBox(2.1f, 8, 0.8f, 0.7f, 0.5f, 0.8f, new CubeDeformation(0))
                .texOffs(3, 67).addBox(3.2f, 3, -0.5f, 0.3f, 3, 1, new CubeDeformation(0)), PartPose.ZERO);
        return LayerDefinition.create(malla, 128, 128);
    }
}
