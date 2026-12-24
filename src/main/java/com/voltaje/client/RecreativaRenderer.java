package com.voltaje.client;

import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.Map;

import org.joml.Matrix4f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.voltaje.client.juegos.Juego;
import com.voltaje.client.juegos.Juegos;
import com.voltaje.client.juegos.Lienzo;
import com.voltaje.client.juegos.Mandos;
import com.voltaje.recreativa.RecreativaBlock;
import com.voltaje.recreativa.RecreativaBlockEntity;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;

/**
 * La pantalla y la palanca de la máquina recreativa. Si alguien juega se ve su partida; si no, la máquina juega sola y va
 * enseñando un juego tras otro.
 */
public class RecreativaRenderer implements BlockEntityRenderer<RecreativaBlockEntity> {

    /** Cuántas máquinas tienen su propia pantalla a la vez, y cada cuántos ticks cambia de juego la muestra. */
    private static final int MAXIMO = 12, CAMBIO = 400;
    /** La pantalla, en píxeles del modelo (arte_v21.py): está inclinada desde este punto. */
    private static final float ANCHO = 11.66f, ALTO = 10.2f, BASE_Y = 16.6f, BASE_Z = 6.4f;
    /** Las que más se han mirado últimamente, al final. */
    private static final Map<RecreativaBlockEntity, Pantalla> PANTALLAS = new LinkedHashMap<>(16, 0.75f, true);

    private static final class Pantalla {
        final Lienzo lienzo = new Lienzo();
        final Mandos mandos = new Mandos();
        final DynamicTexture textura = new DynamicTexture(Lienzo.ANCHO, Lienzo.ALTO, false);
        final RenderType tipo;
        Juego muestra;
        int cual = -1, tick = -1;
        byte[] foto;
        float palancaX = 0, palancaY = 0;

        Pantalla() {
            ResourceLocation id = Minecraft.getInstance().getTextureManager().register("voltaje_recreativa", textura);
            tipo = RenderType.text(id);
            this.id = id;
        }

        final ResourceLocation id;

        /** Como mucho una vez por tick: la foto de la partida de otro, o dos pasos de la muestra. */
        void poner(RecreativaBlockEntity be) {
            if (tick == be.reloj)
                return;
            tick = be.reloj;
            if (!be.jugador().isEmpty() && be.foto != null && be.edadFoto < 60) {
                palanca((be.reloj * 7919 >> 3) % 3 - 1, 0);
                if (be.foto == foto)
                    return;
                foto = be.foto;
                lienzo.soltar(foto);
            } else {
                int semilla = Math.floorMod(be.getBlockPos().hashCode(), 997);
                int toca = Math.floorMod((be.reloj + semilla * 53) / CAMBIO + semilla, Juegos.values().length);
                if (muestra == null || cual != toca || muestra.fin && muestra.acabado > 80) {
                    cual = toca;
                    muestra = Juegos.values()[toca].nuevo();
                    muestra.muestra = true;
                    mandos.soltarTodo();
                }
                for (int i = 0; i < 2; i++) {
                    muestra.sola(mandos);
                    muestra.avanzar(mandos);
                    palanca(mandos.der ? 1 : mandos.izq ? -1 : 0, mandos.arriba ? 1 : mandos.abajo ? -1 : 0);
                    mandos.gastar();
                }
                muestra.pintar(lienzo);
                if (be.reloj / 12 % 2 == 0)
                    lienzo.rotulo("PULSA PARA JUGAR", Lienzo.ALTO / 2 - 4, Lienzo.AMARILLO);
            }
            RecreativaScreen.subir(textura, lienzo);
        }

        private void palanca(int x, int y) {
            palancaX += (x - palancaX) * 0.5f;
            palancaY += (y - palancaY) * 0.5f;
        }

        void cerrar() {
            Minecraft.getInstance().getTextureManager().release(id);
        }
    }

    public RecreativaRenderer(BlockEntityRendererProvider.Context context) {
    }

    private static Pantalla pantalla(RecreativaBlockEntity be) {
        Pantalla p = PANTALLAS.get(be);
        if (p == null) {
            for (Iterator<Map.Entry<RecreativaBlockEntity, Pantalla>> it = PANTALLAS.entrySet().iterator(); it.hasNext();) {
                var e = it.next();
                if (e.getKey().isRemoved() || e.getKey().getLevel() != be.getLevel() || PANTALLAS.size() >= MAXIMO) {
                    e.getValue().cerrar();
                    it.remove();
                }
            }
            PANTALLAS.put(be, p = new Pantalla());
        }
        return p;
    }

    @Override
    public void render(RecreativaBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null || !(be.getBlockState().getBlock() instanceof RecreativaBlock))
            return;
        Direction f = be.getBlockState().getValue(RecreativaBlock.FACING);
        Pantalla p = be.encendida() ? pantalla(be) : null;
        if (p != null)
            p.poner(be);
        ms.pushPose();
        EstacionRenderer.girar(ms, f);
        // la palanca, que se tumba hacia donde va el juego (el que juega mira hacia +z, así que su derecha es -x)
        ms.pushPose();
        ms.translate(11.5 / 16, 15.4 / 16, 4.5 / 16);
        if (p != null) {
            ms.mulPose(Axis.ZP.rotationDegrees(p.palancaX * 20));
            ms.mulPose(Axis.XP.rotationDegrees(p.palancaY * 20));
        }
        ms.translate(-0.5, -0.5, -0.5);
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, VoltajePartials.RECREATIVA_PALANCA.get(), 1, 1, 1,
                LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(f)), OverlayTexture.NO_OVERLAY);
        ms.popPose();
        if (p != null) {
            // de arriba a la izquierda (vista de frente) hacia abajo y a la derecha
            ms.translate(0, BASE_Y / 16, BASE_Z / 16);
            ms.mulPose(Axis.XP.rotationDegrees(22.5f));
            ms.translate((8 + ANCHO / 2) / 16, 11.5 / 16, -0.004);
            ms.scale(-1 / 16f, -1 / 16f, 1);
            // un parpadeo muy leve, como los tubos de antes
            int v = 255 - (int) (10 * (1 + Mth.sin((be.reloj + pt) * 2.7f)) / 2);
            cuadro(buffer.getBuffer(p.tipo), ms.last().pose(), ANCHO, ALTO, 0xFF000000 | v << 16 | v << 8 | v);
        }
        ms.popPose();
    }

    private static void cuadro(VertexConsumer vc, Matrix4f m, float w, float h, int color) {
        vc.addVertex(m, 0, 0, 0).setColor(color).setUv(0, 0).setLight(LightTexture.FULL_BRIGHT);
        vc.addVertex(m, 0, h, 0).setColor(color).setUv(0, 1).setLight(LightTexture.FULL_BRIGHT);
        vc.addVertex(m, w, h, 0).setColor(color).setUv(1, 1).setLight(LightTexture.FULL_BRIGHT);
        vc.addVertex(m, w, 0, 0).setColor(color).setUv(1, 0).setLight(LightTexture.FULL_BRIGHT);
    }

    @Override
    public int getViewDistance() {
        return 40;
    }

    @Override
    public AABB getRenderBoundingBox(RecreativaBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 1, 0).inflate(0.5);
    }
}
