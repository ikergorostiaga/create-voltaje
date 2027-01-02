package com.voltaje.enjambre.client;

import org.joml.Matrix3f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.enjambre.base.HormigueroBlockEntity;
import com.voltaje.enjambre.base.HormigueroBlockEntity.Hormiga;
import com.voltaje.enjambre.base.HormigueroBlockEntity.Ruta;
import com.voltaje.enjambre.base.Rastro;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Las filas del hormiguero: cada porteadora sigue su rastro pegada al suelo, a la pared o al techo, con lo que lleva a cuestas. */
final class Hormigas {

    private static final float LEJOS = 48, TALLA = 1.5f;

    private Hormigas() {
    }

    /** El punto que se pisa en ese sitio del camino, contado desde el hormiguero. */
    private static void punto(Ruta r, int i, BlockPos de, Vector3f s) {
        BlockPos q = BlockPos.of(r.camino[i]);
        Direction d = r.pisa[i];
        s.set(q.getX() - de.getX() + 0.48f * d.getStepX(), q.getY() - de.getY() + 0.5f + 0.48f * d.getStepY(), q.getZ() - de.getZ() + 0.48f * d.getStepZ());
    }

    static void dibujar(HormigueroBlockEntity h, Level l, float pt, float t, PoseStack ms, MultiBufferSource b) {
        BlockPos de = h.getBlockPos();
        for (Ruta r : h.rutas)
            if (r.pisa == null || r.pisa.length != r.camino.length || h.ticks % 60 == 0) {
                r.pisa = new Direction[r.camino.length];
                Direction antes = null;
                for (int i = 0; i < r.camino.length; i++)
                    r.pisa[i] = antes = Rastro.pisa(l, BlockPos.of(r.camino[i]), antes);
            }
        Vec3 ojo = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition().subtract(de.getX() + 0.5, de.getY(), de.getZ() + 0.5);
        // en las ayudas con dibujos el mundo está parado: dan vueltas con su propio reloj
        boolean ayuda = h.isVirtual();
        long ya = ayuda ? h.ticks : l.getGameTime();
        Vector3f a = new Vector3f(), c = new Vector3f(), va = new Vector3f(), arriba = new Vector3f(), lado = new Vector3f();
        for (int k = 0; k < h.hormigas.size(); k++) {
            Hormiga x = h.hormigas.get(k);
            Ruta r = x.ruta;
            int n = r.camino.length;
            if (n < 1)
                continue;
            float q = (ya - x.sale + pt) / h.tarda(r);
            if (ayuda) {
                if (q < 0)
                    continue;
                q %= 2;
                x.vuelve = q > 1;
                q -= x.vuelve ? 1 : 0;
            }
            q = Mth.clamp(q, 0, 1) * (n - 1);
            if (x.vuelve)
                q = n - 1 - q;
            int i = Mth.clamp((int) q, 0, Math.max(0, n - 2)), j = Math.min(n - 1, i + 1);
            float f = q - i;
            punto(r, i, de, a);
            punto(r, j, de, c);
            va.set(c).sub(a);
            if (x.vuelve)
                va.negate();
            if (!ayuda && ojo.distanceToSqr(a.x, a.y, a.z) > LEJOS * LEJOS)
                continue;
            a.lerp(c, f);
            // de un suelo a otro se va tumbando poco a poco
            float g = Mth.clamp((f - 0.25f) * 2, 0, 1);
            arriba.set(-Mth.lerp(g, r.pisa[i].getStepX(), r.pisa[j].getStepX()), -Mth.lerp(g, r.pisa[i].getStepY(), r.pisa[j].getStepY()), -Mth.lerp(g, r.pisa[i].getStepZ(), r.pisa[j].getStepZ()));
            if (arriba.lengthSquared() < 0.01f)
                arriba.set(0, 1, 0);
            arriba.normalize();
            if (va.lengthSquared() < 1e-4f)
                va.set(0, 0, 1);
            lado.set(arriba).cross(va);
            if (lado.lengthSquared() < 1e-4f)
                lado.set(arriba).cross(0.3f, 0.5f, 0.8f);
            lado.normalize();
            va.set(lado).cross(arriba).normalize();
            // van en dos hileras: las que van por un lado y las que vuelven por el otro
            float menea = 0.22f + 0.04f * Mth.sin(t * 0.11f + k * 2);
            a.add(lado.x * menea, lado.y * menea, lado.z * menea);
            BlockPos sitio = BlockPos.of(r.camino[f > 0.5f ? j : i]);
            int luz = h.isVirtual() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(l, sitio);
            ms.pushPose();
            ms.translate(a.x, a.y, a.z);
            ms.mulPose(new Quaternionf().setFromNormalized(new Matrix3f(lado, arriba, va)));
            Obras.hormiga(b.getBuffer(Celulas.tipo()), ms, luz, t + k * 11, h.color, TALLA, !x.lleva.isEmpty() && !(ayuda && x.vuelve));
            if (!x.lleva.isEmpty() && !(ayuda && x.vuelve)) {
                ms.translate(0, 0.42f * TALLA + 0.015f * Mth.sin(t * 0.65f + k), 0.1f * TALLA);
                ms.scale(0.5f, 0.5f, 0.5f);
                Minecraft.getInstance().getItemRenderer().renderStatic(x.lleva, ItemDisplayContext.FIXED, luz, OverlayTexture.NO_OVERLAY, ms, b, l, 0);
            }
            ms.popPose();
        }
        Anatomia.mira(ms.last());
    }
}
