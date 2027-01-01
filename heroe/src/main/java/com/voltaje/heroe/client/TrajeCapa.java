package com.voltaje.heroe.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.heroe.traje.EnTrajeEntity;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Pieza;
import com.voltaje.heroe.traje.Puesto;
import com.voltaje.heroe.villano.VillanoEntity;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

/** El traje encima del cuerpo de quien lo lleva, con las piezas que aún vienen de camino. */
public class TrajeCapa<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    public TrajeCapa(RenderLayerParent<T, M> padre) {
        super(padre);
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource b, int luz, T e, float anda, float cuanto, float pt, float edad, float giro, float cabeceo) {
        TrajeDibujo.Vista v = vista(e, pt);
        if (v == null || e.isInvisible())
            return;
        TrajeDibujo.dibujar(ms, b, luz, LivingEntityRenderer.getOverlayCoords(e, 0), getParentModel(), v);
        TrajeDibujo.luces(ms, b, getParentModel(), v);
    }

    /** Lo que se ve del traje de alguien ahora mismo; nada si no lleva. */
    public static TrajeDibujo.Vista vista(LivingEntity e, float pt) {
        Poses.Postura p = Poses.de(e, pt);
        if (e instanceof EnTrajeEntity t) {
            if (t.traje().isEmpty())
                return null;
            TrajeDibujo.Vista v = TrajeDibujo.Vista.de(t.traje());
            v.brillo = t.esta(EnTrajeEntity.APAGADO) ? 0.1f : 1;
            if (e instanceof VillanoEntity w)
                // al Doctor le gusta que se le vea la cara, y los ladrones no han encontrado todas las piezas
                v.sin = w.tipo() == VillanoEntity.DOCTOR ? 1 << Pieza.ANTIFAZ.ordinal() | 1 << Pieza.CASCO.ordinal() : 1 << Pieza.ANTIFAZ.ordinal();
            luz(v, p);
            return v;
        }
        Puesto x = Puesto.si(e);
        if (x == null || !x.lleva())
            return null;
        TrajeDibujo.Vista v = TrajeDibujo.Vista.de(x.traje());
        v.montaje = x.montaje(pt);
        v.como = x.quitando ? x.como == Puesto.PLATAFORMA ? Puesto.PLATAFORMA : Puesto.MALETA : x.como;
        v.visera = Mth.lerp(pt, x.viseraAntes, x.visera);
        v.alfa = 1 - 0.8f * Mth.lerp(pt, x.ocultoAntes, x.oculto);
        if (v.montaje < 1 && v.como >= Puesto.VOLANDO)
            v.origen = enElModelo(e, x.origen, pt);
        luz(v, p);
        return v;
    }

    private static void luz(TrajeDibujo.Vista v, Poses.Postura p) {
        v.tiempo = p.edad;
        v.propulsor = Math.max(p.sujeta, p.vuelo * (0.45f + 0.55f * p.tumba));
        boolean fuego = v.modelo == Modelo.CHATARRA;
        v.manoD = fuego ? p.brazoD * 0.4f : p.brazoD;
        v.manoI = fuego ? 0 : p.brazoI;
        v.pecho = p.pecho;
    }

    /** Un punto del mundo, visto desde el cuerpo (que mira al norte y cuelga hacia abajo). */
    static Vec3 enElModelo(LivingEntity e, Vec3 a, float pt) {
        Vec3 d = a.subtract(e.getPosition(pt)).scale(1 / e.getScale());
        double g = Math.toRadians(180 - Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot));
        double c = Math.cos(-g), s = Math.sin(-g);
        return new Vec3(-(d.x * c + d.z * s), 1.3 - d.y, -d.x * s + d.z * c);
    }

    /** Lo inclina entero para volar tumbado. Se llama con el origen en los pies y antes de que el juego lo gire. */
    static void inclinar(PoseStack ms, LivingEntity e, Poses.Postura p, float pt) {
        float t = e.getScale();
        if (p.aterriza > 0)
            ms.translate(0, -Poses.baja(p) * t, 0);
        if (p.tumba <= 0.001f)
            return;
        float giro = 180 - Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot);
        ms.translate(0, 0.95 * t, 0);
        ms.mulPose(Axis.YP.rotationDegrees(giro));
        ms.mulPose(Axis.XP.rotationDegrees(p.tumba * (-90 - p.cabeceo)));
        ms.mulPose(Axis.YP.rotationDegrees(p.tumba * p.ladeo));
        ms.mulPose(Axis.YP.rotationDegrees(-giro));
        ms.translate(0, -0.95 * t, 0);
    }
}
