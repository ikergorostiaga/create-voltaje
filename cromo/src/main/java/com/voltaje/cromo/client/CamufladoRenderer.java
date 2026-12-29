package com.voltaje.cromo.client;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Cuerpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** El jugador camuflado: solo un temblor de hexágonos donde está el cuerpo, sin armadura ni lo que lleva en la mano. */
class CamufladoRenderer extends PlayerRenderer {

    private static final ResourceLocation TRAMA = VoltajeCromo.rl("textures/entity/camuflaje.png"), TENUE = VoltajeCromo.rl("textures/entity/camuflaje_tenue.png");
    @Nullable
    private static CamufladoRenderer ancho, fino;

    private float reloj = 0;
    private boolean fuerte = false;

    private CamufladoRenderer(EntityRendererProvider.Context ctx, boolean fino) {
        super(ctx, fino);
        layers.clear();
        shadowRadius = 0;
    }

    static void crear(EntityRendererProvider.Context ctx) {
        ancho = new CamufladoRenderer(ctx, false);
        fino = new CamufladoRenderer(ctx, true);
    }

    static boolean puede(AbstractClientPlayer p) {
        return ancho != null && fino != null && !p.isSpectator();
    }

    static void dibujar(AbstractClientPlayer p, Cuerpo c, float pt, PoseStack ms, MultiBufferSource buffers, int luz) {
        CamufladoRenderer r = p.getSkin().model() == PlayerSkin.Model.SLIM ? fino : ancho;
        r.reloj = p.tickCount + pt;
        Cuerpo.Puesto x = c.puesto(com.voltaje.cromo.cuerpo.Implante.CAMUFLAJE);
        float dura = x == null ? 120 : x.valor(0) * 20;
        // al encenderse y al apagarse brilla más; a uno mismo se le ve siempre un poco
        r.fuerte = p == Minecraft.getInstance().player || c.camuflaje > dura - 12 || c.camuflaje < 12;
        r.render(p, Mth.lerp(pt, p.yRotO, p.getYRot()), pt, ms, buffers, luz);
    }

    @Override
    @Nullable
    protected RenderType getRenderType(AbstractClientPlayer p, boolean visible, boolean traslucido, boolean brilla) {
        return RenderType.energySwirl(fuerte ? TRAMA : TENUE, reloj * 0.004f % 1, reloj * 0.011f % 1);
    }

    /** Ni el nombre se ve. */
    @Override
    protected void renderNameTag(AbstractClientPlayer p, Component nombre, PoseStack ms, MultiBufferSource buffers, int luz, float pt) {
    }
}
