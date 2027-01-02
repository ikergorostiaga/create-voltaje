package com.voltaje.enjambre.client;

import java.lang.reflect.Field;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.logging.LogUtils;
import com.voltaje.enjambre.ser.Andar;
import com.voltaje.enjambre.ser.Cuerpo;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;

/**
 * No dibuja nada: coloca el cuerpo. Va antes que todas las demás capas, con el modelo ya puesto por el juego, para que la armadura y lo que lleva en la mano
 * le sigan.
 */
public class PosturaCapa<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    /** La vista que se ha preparado al colocarlo; la usa {@link CuerpoCapa} un momento después. */
    static CuerpoDibujo.Vista vista;
    static LivingEntity de;

    public PosturaCapa(RenderLayerParent<T, M> padre) {
        super(padre);
    }

    /** La pone la primera de todas. Las capas de un dibujante no se pueden tocar desde fuera más que así. */
    @SuppressWarnings("unchecked")
    static <T extends LivingEntity, M extends HumanoidModel<T>> void poner(LivingEntityRenderer<T, M> r) {
        try {
            Field f = LivingEntityRenderer.class.getDeclaredField("layers");
            f.setAccessible(true);
            ((List<RenderLayer<T, M>>) f.get(r)).add(0, new PosturaCapa<>(r));
        } catch (ReflectiveOperationException | RuntimeException e) {
            // se queda la última: solo se nota en la armadura
            LogUtils.getLogger().warn("Voltaje Enjambre: la postura va detrás de las demás capas", e);
            r.addLayer(new PosturaCapa<>(r));
        }
    }

    static boolean lleva(LivingEntity e, HumanoidArm brazo) {
        return !(e.getMainArm() == brazo ? e.getMainHandItem() : e.getOffhandItem()).isEmpty();
    }

    private static boolean armadura(LivingEntity e, EquipmentSlot s) {
        return e.getItemBySlot(s).getItem() instanceof ArmorItem;
    }

    static Postura.Datos datos(Cuerpo c, LivingEntity e, float tiempo, float pt) {
        Postura.Datos d = new Postura.Datos();
        Andar a = c.andar;
        d.tiempo = tiempo;
        d.paso = a.de(Andar.PASO, pt);
        d.ritmo = a.de(Andar.RITMO, pt);
        d.lado = a.de(Andar.LADO, pt);
        d.corre = a.de(Andar.CORRE, pt);
        d.aire = a.de(Andar.AIRE, pt);
        d.sube = a.de(Andar.SUBE, pt);
        d.planta = a.de(Andar.PLANTA, pt);
        d.agacha = a.de(Andar.AGACHA, pt);
        d.vuela = a.de(Andar.VUELA, pt);
        d.curva = a.de(Andar.CURVA, pt);
        d.absorbe = Mth.lerp(pt, c.brazoAntes, c.brazo);
        d.tira = Mth.lerp(pt, c.tiraAntes, c.tira);
        d.golpe = c.golpe > 0 ? c.golpe + pt : 0;
        d.pega = Cuerpo.PEGA;
        d.dura = Cuerpo.GOLPE;
        d.calambre = Mth.clamp((c.calambre - pt) / 3, 0, 1);
        d.titan = Mth.lerp(pt, c.giganteAntes, c.gigante);
        d.formado = c.formado(pt);
        d.tajo = e.getAttackAnim(pt);
        d.garra = e.getMainHandItem().isEmpty();
        d.llevaD = lleva(e, HumanoidArm.RIGHT) && c.golpe <= 0;
        d.llevaI = lleva(e, HumanoidArm.LEFT);
        d.brazosTiesos = armadura(e, EquipmentSlot.CHEST);
        d.piernasTiesas = armadura(e, EquipmentSlot.LEGS) || armadura(e, EquipmentSlot.FEET);
        return d;
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource b, int luz, T e, float anda, float cuanto, float pt, float edad, float giro, float cabeceo) {
        de = null;
        Cuerpo c = CuerpoCapa.cuerpo(e);
        if (c == null)
            return;
        M m = getParentModel();
        CuerpoDibujo.Vista v = CuerpoDibujo.Vista.de(c, e, pt);
        Postura.Datos d = datos(c, e, v.tiempo, pt);
        d.giro = giro * Mth.DEG_TO_RAD;
        d.cabeceo = cabeceo * Mth.DEG_TO_RAD;
        d.usa = e.isUsingItem() || m.rightArmPose != HumanoidModel.ArmPose.EMPTY && m.rightArmPose != HumanoidModel.ArmPose.ITEM || m.leftArmPose != HumanoidModel.ArmPose.EMPTY && m.leftArmPose != HumanoidModel.ArmPose.ITEM;
        d.monta = e.isPassenger() && e.getVehicle() != null && e.getVehicle().shouldRiderSit();
        d.juego = e.isFallFlying() || e.isSleeping() || e.isAutoSpinAttack() ? 1 : e.getSwimAmount(pt);
        // a los jugadores agachados el juego los baja enteros dos píxeles
        d.hunde = e instanceof Player && e.isCrouching() ? 2 / 0.9375f : 0;
        Postura.poner(m, v, d);
        vista = v;
        de = e;
    }

    /** Devuelve a su sitio lo que el juego no recoloca él solo: el modelo lo comparten todos los jugadores. */
    static void soltar(HumanoidModel<?> m) {
        m.head.resetPose();
        m.hat.resetPose();
        m.body.resetPose();
        m.rightArm.resetPose();
        m.leftArm.resetPose();
        m.rightLeg.resetPose();
        m.leftLeg.resetPose();
    }
}
