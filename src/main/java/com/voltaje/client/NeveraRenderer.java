package com.voltaje.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.mueble.NeveraBlock;
import com.voltaje.mueble.NeveraBlockEntity;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

/** La puerta de la nevera (dos piezas, una encima de otra) y, al abrirla, lo que hay en los estantes. */
public class NeveraRenderer implements BlockEntityRenderer<NeveraBlockEntity> {

    /** Dónde apoyan las cosas, en píxeles desde el suelo: los cuatro estantes. */
    private static final float[] ESTANTES = { 23.6f, 16.6f, 9.6f, 2.6f };

    public NeveraRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(NeveraBlockEntity be, float pt, PoseStack ms, MultiBufferSource buffer, int light, int overlay) {
        if (be.getLevel() == null || !(be.getBlockState().getBlock() instanceof NeveraBlock))
            return;
        Direction f = be.getBlockState().getValue(NeveraBlock.FACING);
        int luz = LevelRenderer.getLightColor(be.getLevel(), be.getBlockPos().relative(f));
        float a = be.puerta(pt);
        a = a * a * (3 - 2 * a);
        ms.pushPose();
        EstacionRenderer.girar(ms, f);
        ms.pushPose();
        // la bisagra, a la derecha
        ms.translate(15.5 / 16, 0, 4 / 16.0);
        ms.mulPose(Axis.YP.rotationDegrees(-105 * a));
        ms.translate(-15.5 / 16, 0, -4 / 16.0);
        poner(VoltajePartials.NEVERA_PUERTA, ms, buffer, luz);
        ms.translate(0, 1, 0);
        poner(VoltajePartials.NEVERA_PUERTA_ARRIBA, ms, buffer, luz);
        ms.popPose();
        if (a > 0.02f) {
            // dentro hay una bombilla
            int dentro = be.fria() ? LightTexture.pack(13, LightTexture.sky(luz)) : luz;
            int n = 0;
            for (int i = 0; i < NeveraBlockEntity.HUECOS && n < 12; i++) {
                ItemStack s = be.items().getStackInSlot(i);
                if (s.isEmpty())
                    continue;
                ms.pushPose();
                ms.translate((4.4 + 3.6 * (n % 3)) / 16, (ESTANTES[n / 3] + 2.3) / 16, (8 + (n % 2) * 1.6) / 16);
                ms.mulPose(Axis.YP.rotationDegrees(180 + (i * 37 % 30 - 15)));
                ms.scale(0.29f, 0.29f, 0.29f);
                Minecraft.getInstance().getItemRenderer().renderStatic(s, ItemDisplayContext.FIXED, dentro, OverlayTexture.NO_OVERLAY, ms, buffer, be.getLevel(), i);
                ms.popPose();
                n++;
            }
        }
        ms.popPose();
    }

    private static void poner(PartialModel m, PoseStack ms, MultiBufferSource buffer, int luz) {
        Minecraft.getInstance().getBlockRenderer().getModelRenderer().renderModel(ms.last(), buffer.getBuffer(RenderType.cutout()), null, m.get(), 1, 1, 1, luz, OverlayTexture.NO_OVERLAY);
    }

    @Override
    public AABB getRenderBoundingBox(NeveraBlockEntity be) {
        return new AABB(be.getBlockPos()).expandTowards(0, 1, 0).inflate(1);
    }
}
