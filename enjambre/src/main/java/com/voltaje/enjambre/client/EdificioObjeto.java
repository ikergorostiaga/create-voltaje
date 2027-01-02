package com.voltaje.enjambre.client;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.EdificioItem;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;

/** Un edificio en el inventario o en la mano: el de verdad, en pequeño. */
public class EdificioObjeto extends BlockEntityWithoutLevelRenderer {

    private static EdificioObjeto uno;

    public static final IClientItemExtensions EXTENSION = new IClientItemExtensions() {
        @Override
        public BlockEntityWithoutLevelRenderer getCustomRenderer() {
            if (uno == null)
                uno = new EdificioObjeto();
            return uno;
        }
    };

    private EdificioObjeto() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    /** Lo que mide de alto cada uno, para que quepa en la casilla. */
    static float alto(Edificio e) {
        return switch (e) {
            case EXTRACTOR -> 3.5f;
            case MANANTIAL -> 2.3f;
            case FABRICA -> 3.3f;
            case ESTOMAGO -> 2.5f;
            case HORMIGUERO -> 2.7f;
            case TENTACULO -> 3.6f;
            case ESCUPIDOR -> 2.6f;
            case MURO, MEMBRANA -> 2.4f;
            case TRONO -> 3.9f;
            case MURALLA -> 2.4f;
            case CUPULA -> 3.1f;
            case PUERTA -> 1.3f;
        };
    }

    /** El color del que mira, si es de los nuestros. */
    static int color() {
        Minecraft mc = Minecraft.getInstance();
        Cuerpo c = mc.player == null ? null : Cuerpo.alien(mc.player);
        return c == null ? Cuerpo.COLORES[0] : c.color;
    }

    static void tinte(Edificio e, Obras.Obra o) {
        o.tinta = e == Edificio.MANANTIAL ? 0x3F76E4 : 0xE8A27C;
    }

    private static void brote(boolean gui, PoseStack ms, MultiBufferSource b, int luz) {
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        if (gui) {
            Lighting.setupForFlatItems();
            ms.mulPose(Axis.XP.rotationDegrees(18));
        }
        ms.scale(0.4f, 0.4f, 0.4f);
        Obras.Obra o = EdificioRenderer.obra(gui || Minecraft.getInstance().level == null ? 30 : Minecraft.getInstance().level.getGameTime() % 24000, 1, com.voltaje.enjambre.colmena.RivalEntity.ROJO);
        Corte.brote(b.getBuffer(Celulas.tipo()), ms, gui ? LightTexture.FULL_BRIGHT : luz, o);
        if (!gui)
            EdificioRenderer.luces(ms, b, o);
        ms.popPose();
    }

    @Override
    public void renderByItem(ItemStack s, ItemDisplayContext donde, PoseStack ms, MultiBufferSource b, int luz, int tapa) {
        if (s.is(com.voltaje.enjambre.EnjambreBlocks.BROTE.get().asItem())) {
            brote(donde == ItemDisplayContext.GUI, ms, b, luz);
            return;
        }
        Edificio e = s.getItem() instanceof EdificioItem i ? i.que() : s.is(com.voltaje.enjambre.EnjambreBlocks.PUERTA.get().asItem()) ? Edificio.PUERTA : null;
        if (e == null)
            return;
        boolean gui = donde == ItemDisplayContext.GUI;
        float t = gui ? 30 : Minecraft.getInstance().level == null ? 0 : Minecraft.getInstance().level.getGameTime() % 24000, k = 1 / alto(e);
        ms.pushPose();
        ms.translate(0.5, 0, 0.5);
        if (gui) {
            Lighting.setupForFlatItems();
            ms.translate(0, 0.1, 0);
            ms.mulPose(Axis.XP.rotationDegrees(22));
            ms.mulPose(Axis.YP.rotationDegrees(28));
        }
        ms.scale(k, k, k);
        Obras.Obra o = EdificioRenderer.obra(t, 1, color());
        tinte(e, o);
        o.trabaja = 0.5f;
        EdificioRenderer.cuerpo(e, b.getBuffer(Celulas.tipo()), ms, gui ? LightTexture.FULL_BRIGHT : luz, o);
        if (!gui)
            EdificioRenderer.luces(ms, b, o);
        ms.popPose();
    }
}
