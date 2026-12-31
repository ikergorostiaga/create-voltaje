package com.voltaje.jurasico.client;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.dino.Especie;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;

/** Cómo se mueven los nueve. Las piezas se llaman igual en todos, y el que no tiene una se la salta. */
public class DinoModel extends EntityModel<DinoEntity> {

    /** Una pata: de la cadera a los dedos, y si es de las de delante y de la derecha. */
    private record Pata(@Nullable ModelPart a, @Nullable ModelPart b, @Nullable ModelPart c, @Nullable ModelPart d, boolean delante, boolean derecha) {
    }

    private final Especie especie;
    private final ModelPart raiz, cuerpo, cabeza;
    @Nullable
    private final ModelPart mandibula, silla, golaD, golaI, brazoD, brazoI, manoD, manoI, alaD, alaI, alabD, alabI;
    private final List<ModelPart> cuello = new ArrayList<>(), cola = new ArrayList<>(), aletas = new ArrayList<>();
    private final List<Pata> patas = new ArrayList<>();
    private final float paso;

    public DinoModel(ModelPart raiz, Especie e) {
        this.raiz = raiz;
        this.especie = e;
        cuerpo = raiz.getChild("cuerpo");
        ModelPart p = cuerpo;
        if (hijo(cuerpo, "cuello") != null)
            cuello.add(p = cuerpo.getChild("cuello"));
        for (int i = 1; hijo(p, "cuello" + i) != null; i++)
            cuello.add(p = p.getChild("cuello" + i));
        cabeza = p.getChild("cabeza");
        mandibula = hijo(cabeza, "mandibula");
        golaD = hijo(cabeza, "gola_d");
        golaI = hijo(cabeza, "gola_i");
        silla = hijo(cuerpo, "silla");
        p = cuerpo;
        for (int i = 1; hijo(p, "cola" + i) != null; i++)
            cola.add(p = p.getChild("cola" + i));
        brazoD = hijo(cuerpo, "brazo_d");
        brazoI = hijo(cuerpo, "brazo_i");
        manoD = hijo(brazoD, "mano_d");
        manoI = hijo(brazoI, "mano_i");
        alaD = hijo(cuerpo, "ala_d");
        alaI = hijo(cuerpo, "ala_i");
        alabD = hijo(alaD, "alab_d");
        alabI = hijo(alaI, "alab_i");
        for (String l : new String[] { "d", "i" }) {
            boolean der = l.equals("d");
            ModelPart de = e.vuela() ? cuerpo : raiz;
            pata(hijo(de, "muslo_" + l), "espinilla_" + l, "pata_" + l, "pie_" + l, false, der);
            pata(hijo(raiz, "delante_" + l), "delanteb_" + l, "delantec_" + l, "-", true, der);
            pata(hijo(raiz, "detras_" + l), "detrasb_" + l, "detrasc_" + l, "-", false, der);
            for (String n : new String[] { "aleta1_", "aleta2_" })
                if (hijo(cuerpo, n + l) != null)
                    aletas.add(cuerpo.getChild(n + l));
        }
        paso = switch (e) {
            case TREX -> 0.42f;
            case RAPTOR -> 0.8f;
            case DILOFOSAURIO -> 0.72f;
            case TRICERATOPS -> 0.6f;
            case ESTEGOSAURIO -> 0.52f;
            case ANQUILOSAURIO -> 0.75f;
            case BRAQUIOSAURIO -> 0.34f;
            default -> 0.8f;
        };
    }

    @Nullable
    private static ModelPart hijo(@Nullable ModelPart p, String n) {
        return p != null && p.hasChild(n) ? p.getChild(n) : null;
    }

    private void pata(@Nullable ModelPart a, String b, String c, String d, boolean delante, boolean derecha) {
        if (a == null)
            return;
        ModelPart pb = hijo(a, b), pc = hijo(pb, c), pd = hijo(pc, d);
        patas.add(new Pata(a, pb, pc, pd, delante, derecha));
    }

    private static void gira(@Nullable ModelPart p, float x, float y, float z) {
        if (p != null) {
            p.xRot += x;
            p.yRot += y;
            p.zRot += z;
        }
    }

    @Override
    public void setupAnim(DinoEntity e, float anda, float cuanto, float t, float yaw, float pitch) {
        raiz.getAllParts().forEach(ModelPart::resetPose);
        if (silla != null)
            silla.visible = e.ensillado();
        float pt = t - e.tickCount, giro = Mth.lerp(pt, e.giroAntes, e.giro) * Mth.DEG_TO_RAD, alas = Mth.lerp(pt, e.alasAntes, e.alas), duerme = Mth.lerp(pt, e.sueloAntes, e.suelo);
        cuanto = Math.min(1, cuanto) * (1 - duerme);
        float f = anda * paso / Mth.sqrt(Math.max(0.2f, e.getAgeScale()));

        // respirar, mover la cola y mirar
        float respira = Mth.sin(t * 0.06f);
        cuerpo.xRot += respira * 0.008f;
        int n = cola.size();
        for (int i = 0; i < n; i++) {
            float x = i + 1;
            cola.get(i).yRot += (Mth.sin(t * 0.045f - i * 0.55f) * 0.05f + Mth.cos(f + 0.6f - i * 0.4f) * 0.05f * cuanto) * (1 - duerme) - giro * 0.35f * x / n;
            cola.get(i).xRot += Mth.sin(t * 0.03f + i * 0.4f) * 0.012f;
        }
        float my = Mth.clamp(yaw, -70, 70) * Mth.DEG_TO_RAD * (1 - duerme), mx = Mth.clamp(pitch, -40, 40) * Mth.DEG_TO_RAD * (1 - duerme);
        for (ModelPart c : cuello) {
            c.yRot += my * 0.55f / cuello.size() + giro * 0.4f / cuello.size();
            c.xRot += mx * 0.4f / cuello.size() + Mth.sin(t * 0.05f + cuello.indexOf(c) * 0.5f) * 0.012f;
        }
        cabeza.yRot += my * 0.4f;
        cabeza.xRot += mx * 0.45f - respira * 0.015f;
        if (mandibula != null)
            mandibula.xRot += 0.03f + 0.03f * respira;

        if (especie.nada())
            nadar(t, cuanto);
        else if (especie.vuela())
            alas(t, f, cuanto, alas);
        if (!especie.nada())
            andar(f, cuanto, alas);

        if (golaD != null) {
            // recogida contra el cuello; la abre para escupir o cuando pelea
            float abre = e.isAggressive() ? 0.85f : 0;
            if (e.gesto == DinoEntity.ESPECIAL)
                abre = Math.max(abre, pico(e, t, 26));
            gira(golaD, 0, 1.25f * (1 - abre), 0);
            gira(golaI, 0, -1.25f * (1 - abre), 0);
        }
        gesto(e, t);
        if (DinoCliente.conSusOjos(e)) {
            // ni la cabeza ni el pomo de la silla le tapan la vista
            agachar();
            if (silla != null)
                silla.visible = false;
        }
    }

    /** Lo que baja el cuello y lo que levanta luego la cabeza para que su frente quede unos 20 grados por debajo de los ojos del jinete. */
    private void agachar() {
        float baja = 0, sube = 0;
        switch (especie) {
            case TREX -> {
                baja = 1.15f;
                sube = 0.65f;
            }
            case RAPTOR -> baja = 0.2f;
            case DILOFOSAURIO -> {
                baja = 1.15f;
                sube = 0.5f;
            }
            case TRICERATOPS -> {
                baja = 1;
                sube = 0.2f;
            }
            case BRAQUIOSAURIO -> {
                // el cuello, tendido hacia delante
                baja = 1.5f;
                sube = 0.8f;
                gira(cuello.get(1), 0.15f, 0, 0);
            }
            case MOSASAURIO -> baja = 0.25f;
            default -> {
            }
        }
        if (baja != 0 && !cuello.isEmpty())
            gira(cuello.get(0), baja, 0, 0);
        cabeza.xRot -= sube;
    }

    private void andar(float f, float cuanto, float aire) {
        boolean dos = especie == Especie.TREX || especie == Especie.RAPTOR || especie == Especie.DILOFOSAURIO || especie.vuela();
        float anda = cuanto * (1 - aire);
        for (Pata p : patas) {
            // los de cuatro patas, en diagonal
            float fase = f + (p.derecha ? 0 : Mth.PI) + (p.delante ? Mth.PI * 0.9f : 0), va = Mth.cos(fase), sube = Math.max(0, -Mth.sin(fase));
            float largo = dos ? 0.72f : 0.5f;
            gira(p.a, va * largo * anda, 0, 0);
            if (dos) {
                gira(p.b, sube * 0.75f * anda, 0, 0);
                gira(p.c, -sube * 0.55f * anda, 0, 0);
                gira(p.d, (sube * 0.7f - va * 0.35f) * anda, 0, 0);
            } else {
                gira(p.b, (p.delante ? -1 : 1) * sube * 0.6f * anda, 0, 0);
                gira(p.c, ((p.delante ? 1 : -1) * sube * 0.4f - va * 0.2f) * anda, 0, 0);
            }
        }
        cuerpo.y += Math.abs(Mth.sin(f)) * (especie.pesado() ? -1.1f : -0.8f) * anda;
        cuerpo.zRot += Mth.cos(f) * (dos ? 0.05f : 0.025f) * anda;
        if (!cuello.isEmpty())
            cuello.get(0).xRot += Mth.cos(f * 2) * 0.035f * anda;
        gira(brazoD, Mth.cos(f) * 0.25f * anda, 0, 0);
        gira(brazoI, -Mth.cos(f) * 0.25f * anda, 0, 0);
    }

    private void nadar(float t, float cuanto) {
        float v = 0.35f + cuanto, w = t * (0.09f + 0.12f * cuanto);
        for (int i = 0; i < cola.size(); i++)
            cola.get(i).yRot += Mth.sin(w - i * 0.65f) * 0.17f * v;
        cuerpo.yRot += Mth.sin(w + 0.8f) * 0.05f * v;
        if (!cuello.isEmpty())
            cuello.get(0).yRot -= Mth.sin(w + 0.8f) * 0.07f * v;
        for (int i = 0; i < aletas.size(); i++) {
            float s = i < aletas.size() / 2 ? 1 : -1;
            gira(aletas.get(i), 0, 0, Mth.sin(w * 0.8f + i * 0.7f) * 0.22f * s);
        }
    }

    /** En tierra anda a cuatro patas con las alas plegadas; en el aire aletea a ratos y planea. */
    private void alas(float t, float f, float cuanto, float aire) {
        float ritmo = Mth.clamp(0.55f + Mth.sin(t * 0.035f), 0.12f, 1), bate = Mth.sin(t * 0.42f) * ritmo;
        float en = 1 - aire;
        gira(alaD, 0, 0.75f * en, (0.95f * en + (bate * 0.55f - 0.08f) * aire));
        gira(alaI, 0, -0.75f * en, -(0.95f * en + (bate * 0.55f - 0.08f) * aire));
        gira(alabD, 0, 0, -2.1f * en + (Mth.sin(t * 0.42f - 0.9f) * ritmo * 0.4f + 0.05f) * aire);
        gira(alabI, 0, 0, 2.1f * en - (Mth.sin(t * 0.42f - 0.9f) * ritmo * 0.4f + 0.05f) * aire);
        cuerpo.y += -bate * 1.6f * aire;
        for (Pata p : patas)
            gira(p.a, 0.9f * aire, 0, 0);
        gira(alaD, Mth.cos(f + Mth.PI) * 0.3f * cuanto * en, 0, 0);
        gira(alaI, Mth.cos(f) * 0.3f * cuanto * en, 0, 0);
    }

    /** De 0 a 1 y de vuelta a 0, durante esos ticks desde que empezó el gesto. */
    private static float pico(DinoEntity e, float t, float dura) {
        float x = (t - e.gestoDesde) / dura;
        return x < 0 || x > 1 ? 0 : Mth.sin(x * Mth.PI);
    }

    private void cuello(float x, float y) {
        for (ModelPart c : cuello)
            gira(c, x / cuello.size(), y / cuello.size(), 0);
    }

    private void gesto(DinoEntity e, float t) {
        float boca = 0;
        switch (e.gesto) {
            case DinoEntity.MORDER -> {
                float x = pico(e, t, 11);
                boca = x * (t - e.gestoDesde < 6 ? 0.85f : 0.3f);
                if (especie == Especie.TRICERATOPS || especie == Especie.ANQUILOSAURIO || especie == Especie.ESTEGOSAURIO)
                    cuello(0.35f * x - 0.7f * pico(e, t - 4, 8), 0);
                else
                    cuello(0.3f * x, 0);
                cabeza.xRot -= 0.25f * x;
                gira(brazoD, -0.6f * x, 0, 0);
                gira(brazoI, -0.6f * x, 0, 0);
            }
            case DinoEntity.COMER -> {
                float x = pico(e, t, 24);
                cuello((especie == Especie.BRAQUIOSAURIO ? 1.5f : 0.75f) * x, 0);
                boca = x * 0.35f * (1 + Mth.sin(t * 1.1f));
            }
            case DinoEntity.RUGIR -> {
                float x = pico(e, t, 40);
                cuello(-0.3f * x, 0);
                boca = 0.7f * x;
            }
            case DinoEntity.ESPECIAL -> boca = especial(e, t);
            default -> {
            }
        }
        if (mandibula != null)
            mandibula.xRot += boca;
    }

    private float especial(DinoEntity e, float t) {
        float d = t - e.gestoDesde;
        switch (especie) {
            case TREX -> {
                float x = Math.min(1, pico(e, t, 46) * 1.6f);
                cuello(-0.38f * x + 0.03f * Mth.sin(t * 1.9f) * x, 0.12f * Mth.sin(t * 0.35f) * x);
                cuerpo.xRot -= 0.1f * x;
                cabeza.zRot += 0.05f * Mth.sin(t * 2.3f) * x;
                return (0.85f + 0.06f * Mth.sin(t * 2.7f)) * x;
            }
            case RAPTOR -> {
                float x = pico(e, t, 18);
                for (Pata p : patas) {
                    gira(p.a, -1.1f * x, 0, 0);
                    gira(p.c, 0.6f * x, 0, 0);
                }
                gira(brazoD, -1.2f * x, 0, 0.3f * x);
                gira(brazoI, -1.2f * x, 0, -0.3f * x);
                gira(manoD, 0.5f * x, 0, 0);
                gira(manoI, 0.5f * x, 0, 0);
                cuerpo.xRot -= 0.25f * x;
                return 0.8f * x;
            }
            case DILOFOSAURIO -> {
                float x = pico(e, t, 16);
                cuello(-0.25f * x, 0);
                return 0.75f * x;
            }
            case TRICERATOPS -> {
                float x = Math.min(1, pico(e, t, 34) * 2);
                cuello(0.45f * x, 0);
            }
            case ESTEGOSAURIO, ANQUILOSAURIO -> {
                float x = d < 0 || d > 20 ? 0 : d / 20, g = Mth.sin(x * Mth.TWO_PI) * (1 - x * 0.3f);
                cuerpo.yRot += g * 0.35f;
                for (ModelPart c : cola)
                    if (especie == Especie.ESTEGOSAURIO)
                        c.yRot += g * 0.42f;
                    else {
                        c.xRot += pico(e, t, 14) * 0.24f;
                        c.yRot += g * 0.28f;
                    }
            }
            case BRAQUIOSAURIO -> {
                float x = pico(e, t, 20);
                cuerpo.xRot -= 0.22f * x;
                cuello(0.25f * x, 0);
                for (Pata p : patas)
                    if (p.delante) {
                        gira(p.a, -0.9f * x, 0, 0);
                        gira(p.b, 0.8f * x, 0, 0);
                    }
            }
            case PTERANODON -> {
                return 0.4f * pico(e, t, 14);
            }
            case MOSASAURIO -> {
                return 0.8f * Math.min(1, pico(e, t, 26) * 1.5f);
            }
        }
        return 0;
    }

    @Override
    public void renderToBuffer(PoseStack ms, VertexConsumer v, int luz, int overlay, int color) {
        raiz.render(ms, v, luz, overlay, color);
    }
}
