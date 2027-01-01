package com.voltaje.heroe.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.heroe.traje.Modelo;
import com.voltaje.heroe.traje.Pieza;
import com.voltaje.heroe.traje.TrajeItem;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Cómo se ve un traje guardado: en el inventario, su casco; en la mano, la maleta, de sus colores. */
public class TrajeObjeto extends BlockEntityWithoutLevelRenderer {

    private static TrajeObjeto uno;

    public static final IClientItemExtensions EXTENSION = new IClientItemExtensions() {
        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (uno == null)
                uno = new TrajeObjeto();
            return uno;
        }
    };

    private TrajeObjeto() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack s, ItemDisplayContext donde, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        Modelo m = TrajeItem.modelo(s);
        if (m == null)
            return;
        TrajeDibujo.Vista v = Maniqui.vista(s, 0);
        ms.pushPose();
        ms.translate(0.5, 0.5, 0.5);
        if (donde == ItemDisplayContext.GUI || donde == ItemDisplayContext.FIXED || donde == ItemDisplayContext.HEAD) {
            boolean gui = donde == ItemDisplayContext.GUI;
            if (gui)
                Lighting.setupForFlatItems();
            float t = gui ? 1.32f : 0.95f;
            ms.mulPose(Axis.XP.rotationDegrees(gui ? 12 : 0));
            ms.mulPose(Axis.YP.rotationDegrees(gui ? 180 + 28 : donde == ItemDisplayContext.FIXED ? 0 : 180));
            ms.scale(-t, -t, t);
            // el centro del casco está a unos cuatro puntos y medio del cuello
            ms.translate(0, 0.27, 0.01);
            var vc = b.getBuffer(RenderType.entityCutoutNoCull(TrajeDibujo.textura(m)));
            for (Pieza p : new Pieza[] { Pieza.CASCO, Pieza.ANTIFAZ })
                TrajeDibujo.pieza(ms, vc, gui ? LightTexture.FULL_BRIGHT : luz, OverlayTexture.NO_OVERLAY, v, p);
        } else {
            if (donde == ItemDisplayContext.GROUND)
                ms.scale(0.6f, 0.6f, 0.6f);
            else if (donde.firstPerson())
                ms.scale(0.75f, 0.75f, 0.75f);
            HeroePartials.centrado(HeroePartials.MALETA, ms, b, luz, v.a);
        }
        ms.popPose();
    }
}
