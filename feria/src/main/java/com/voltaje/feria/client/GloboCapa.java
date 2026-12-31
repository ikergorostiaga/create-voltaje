package com.voltaje.feria.client;

import org.joml.Matrix4f;
import org.joml.Vector3f;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.voltaje.feria.puesto.GloboItem;

import net.minecraft.client.model.ArmedModel;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

/** El globo de quien lo lleva en la mano: el hilo sale del puño, y el globo tira hacia arriba y se queda atrás al andar. */
public class GloboCapa<T extends LivingEntity, M extends EntityModel<T> & ArmedModel> extends RenderLayer<T, M> {

    public GloboCapa(RenderLayerParent<T, M> padre) {
        super(padre);
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource b, int luz, T e, float paso, float fuerza, float pt, float edad, float giro, float inclina) {
        if (e.isInvisible())
            return;
        boolean diestro = e.getMainArm() == HumanoidArm.RIGHT;
        uno(ms, b, luz, e, diestro ? e.getMainHandItem() : e.getOffhandItem(), HumanoidArm.RIGHT, pt, edad);
        uno(ms, b, luz, e, diestro ? e.getOffhandItem() : e.getMainHandItem(), HumanoidArm.LEFT, pt, edad);
    }

    private void uno(PoseStack ms, MultiBufferSource b, int luz, T e, ItemStack s, HumanoidArm brazo, float pt, float edad) {
        if (!(s.getItem() instanceof GloboItem))
            return;
        // dónde queda el puño, visto desde el cuerpo
        Matrix4f cuerpo = new Matrix4f(ms.last().pose());
        ms.pushPose();
        getParentModel().translateToHand(brazo, ms);
        Vector3f mano = new Matrix4f(cuerpo).invert().mul(ms.last().pose()).transformPosition(new Vector3f(0, 0.62f, -0.05f));
        ms.popPose();
        ms.pushPose();
        ms.translate(mano.x, mano.y, mano.z);
        // los modelos de los seres van boca abajo
        ms.mulPose(Axis.ZP.rotationDegrees(180));
        // se queda atrás según se mueve
        Vec3 v = e.isPassenger() ? Vec3.ZERO : new Vec3(e.getX() - e.xOld, 0, e.getZ() - e.zOld).yRot((float) Math.toRadians(Mth.lerp(pt, e.yBodyRotO, e.yBodyRot)));
        float atras = (float) Mth.clamp(v.z * 160, -40, 40), lado = (float) Mth.clamp(v.x * 160, -40, 40);
        ms.mulPose(Axis.XP.rotationDegrees(atras + 4 * Mth.sin(edad * 0.06f)));
        ms.mulPose(Axis.ZP.rotationDegrees((brazo == HumanoidArm.RIGHT ? 1 : -1) * 5 + lado + 4 * Mth.cos(edad * 0.05f)));
        MallaVia hilo = new MallaVia(b.getBuffer(RenderType.entityCutout(MontanaCliente.VIA)), ms.last().pose(), null, Vec3.ZERO, 1, true).con(0xF0F0F0, luz);
        hilo.viga(Vec3.ZERO, new Vec3(0, 1.25, 0), 0.008f, MallaVia.LISO);
        ms.translate(0, 1.22, 0);
        FeriaPartials.tinte(FeriaPartials.GLOBO, ms, b, luz, GloboItem.color(s) & 0xFFFFFF);
        ms.popPose();
    }
}
