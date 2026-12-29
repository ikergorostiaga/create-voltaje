package com.voltaje.cromo.client;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import org.jetbrains.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.voltaje.client.Reloj;
import com.voltaje.cromo.VoltajeCromo;
import com.voltaje.cromo.cuerpo.Calidad;
import com.voltaje.cromo.cuerpo.Cuerpo;
import com.voltaje.cromo.cuerpo.Hueco;
import com.voltaje.cromo.cuerpo.Implante;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ArmorItem;

/** El cromo por fuera: encima del cuerpo se dibujan en 3D los implantes que lleva, cada uno del color de su calidad. */
public class CromoCapa<T extends LivingEntity, M extends HumanoidModel<T>> extends RenderLayer<T, M> {

    public static final ModelLayerLocation CAPA = new ModelLayerLocation(VoltajeCromo.rl("cromo"), "main");

    private enum Miembro {
        CABEZA(EquipmentSlot.HEAD), CUERPO(EquipmentSlot.CHEST), BRAZO_D(EquipmentSlot.CHEST), BRAZO_I(EquipmentSlot.CHEST), PIERNA_D(EquipmentSlot.LEGS), PIERNA_I(EquipmentSlot.LEGS);

        /** La armadura que lo tapa. */
        final EquipmentSlot tapa;

        Miembro(EquipmentSlot tapa) {
            this.tapa = tapa;
        }

        ModelPart de(HumanoidModel<?> m) {
            return switch (this) {
                case CABEZA -> m.head;
                case CUERPO -> m.body;
                case BRAZO_D -> m.rightArm;
                case BRAZO_I -> m.leftArm;
                case PIERNA_D -> m.rightLeg;
                case PIERNA_I -> m.leftLeg;
            };
        }
    }

    /** Una pieza: de quién cuelga, y si es solo para el ojo o el modelo de un lado. */
    private record Pieza(ModelPart parte, Miembro miembro, String nombre) {
    }

    private static final ResourceLocation LUZ = VoltajeCromo.rl("textures/entity/cromo_luz.png");
    private static final ResourceLocation[] TEXTURAS = new ResourceLocation[Calidad.values().length];
    @Nullable
    private static Map<Implante, List<Pieza>> anchas, finas;

    static {
        for (Calidad c : Calidad.values())
            TEXTURAS[c.ordinal()] = VoltajeCromo.rl("textures/entity/cromo_" + c.id + ".png");
    }

    private final boolean fino;

    public CromoCapa(RenderLayerParent<T, M> padre, boolean fino) {
        super(padre);
        this.fino = fino;
    }

    /** Al recargar los modelos se hacen otra vez. */
    static void olvidar() {
        anchas = finas = null;
    }

    private static Map<Implante, List<Pieza>> piezas(boolean finos) {
        if (anchas == null || finas == null) {
            anchas = repartir(false);
            finas = repartir(true);
        }
        return finos ? finas : anchas;
    }

    private static Map<Implante, List<Pieza>> repartir(boolean finos) {
        ModelPart raiz = Minecraft.getInstance().getEntityModels().bakeLayer(CAPA);
        Map<Implante, List<Pieza>> r = new EnumMap<>(Implante.class);
        for (Implante i : Implante.values()) {
            List<Pieza> l = new ArrayList<>();
            for (String[] p : MallasCromo.PIEZAS) {
                boolean brazo = p[1].startsWith("brazo");
                if (p[0].startsWith(i.id) && (!brazo || p[0].contains("_fino") == finos))
                    l.add(new Pieza(raiz.getChild(p[0]), Miembro.valueOf(p[1].toUpperCase(java.util.Locale.ROOT)), p[0]));
            }
            r.put(i, l);
        }
        return r;
    }

    @Override
    public void render(PoseStack ms, MultiBufferSource buffers, int luz, T e, float anda, float cuanto, float pt, float edad, float giro, float cabeceo) {
        Cuerpo c = Cuerpo.si(e);
        if (c == null || c.vacio() || e.isInvisible())
            return;
        int tinte = LivingEntityRenderer.getOverlayCoords(e, 0);
        for (var x : c.puestos().entrySet())
            dibujar(ms, buffers, luz, tinte, e, getParentModel(), x.getKey(), x.getValue(), fino, null, pt);
    }

    /** Un implante. Con {@code solo}, nada más que lo de ese brazo (para la primera persona). */
    private static void dibujar(PoseStack ms, MultiBufferSource buffers, int luz, int tinte, LivingEntity e, HumanoidModel<?> m, Hueco h, Cuerpo.Puesto p, boolean finos,
            @Nullable HumanoidArm solo, float pt) {
        List<Pieza> l = piezas(finos).get(p.implante);
        float brillo = brillo(e, p, pt);
        for (int capa = 0; capa < 2; capa++) {
            if (capa == 1 && brillo <= 0.02f)
                break;
            VertexConsumer vc = buffers.getBuffer(capa == 0 ? RenderType.entityCutoutNoCull(TEXTURAS[p.calidad.ordinal()]) : RenderType.eyes(LUZ));
            int b = (int) (255 * Mth.clamp(brillo, 0, 1)), color = capa == 0 ? -1 : 0xFF000000 | b << 16 | b << 8 | b;
            for (Pieza x : l) {
                // cada ojo, en su lado
                if (h == Hueco.OJO_DERECHO && x.nombre.endsWith("_i") || h == Hueco.OJO_IZQUIERDO && x.nombre.endsWith("_d"))
                    continue;
                if (solo != null && x.miembro != (solo == HumanoidArm.RIGHT ? Miembro.BRAZO_D : Miembro.BRAZO_I))
                    continue;
                // debajo de la armadura no asoma, menos los ojos
                if (solo == null && h.tipo != com.voltaje.cromo.cuerpo.Tipo.OJOS && e.getItemBySlot(x.miembro.tapa).getItem() instanceof ArmorItem)
                    continue;
                boolean hoja = x.nombre.contains("_hoja");
                if (hoja) {
                    // las cuchillas salen de su funda: se estiran y se enderezan
                    float k = ArmasCliente.fuera(e, pt);
                    if (k <= 0.02f)
                        continue;
                    x.parte.yScale = k;
                    x.parte.xRot = (1 - k) * -0.7f;
                }
                ms.pushPose();
                x.miembro.de(m).translateAndRotate(ms);
                x.parte.render(ms, vc, capa == 0 ? luz : 0xF000F0, capa == 0 ? tinte : OverlayTexture.NO_OVERLAY, color);
                ms.popPose();
            }
        }
    }

    /** Lo que le brilla ahora: el corazón late, la batería se apaga al gastarse y lo que está apagado no luce. */
    private static float brillo(LivingEntity e, Cuerpo.Puesto p, float pt) {
        float t = Reloj.de(e.level()) + pt;
        Cuerpo c = Cuerpo.si(e);
        if (!p.encendido)
            return 0;
        // hackeado, todo parpadea
        if (c != null && c.frito > 0)
            return c.frito / 3 % 4 == 0 ? 0.7f : 0;
        return switch (p.implante) {
            case SEGUNDO_CORAZON -> p.recarga > 0 ? 0.12f : 0.45f + 0.55f * (float) Math.pow(Math.max(0, Mth.sin(t * 0.32f)), 6);
            case CAMUFLAJE -> p.recarga > 0 ? 0.2f : 0.7f + 0.2f * Mth.sin(t * 0.1f);
            case ACELERADOR, BERSERKER -> p.recarga > 0 && !usando(e, p.implante) ? 0.25f : usando(e, p.implante) ? 0.75f + 0.25f * Mth.sin(t * 0.9f) : 0.8f;
            case LANZAMISILES, CUBIERTA_HACKEO -> p.recarga > 0 ? 0.25f : 1;
            case NANOBOTS -> 0.65f + 0.35f * Mth.sin(t * 0.17f);
            default -> 1;
        };
    }

    private static boolean usando(LivingEntity e, Implante i) {
        Cuerpo c = Cuerpo.si(e);
        return c != null && (i == Implante.ACELERADOR ? c.lento : c.furia) > 0;
    }

    /** El brazo de la primera persona: su modelo ya viene colocado. */
    static void brazo(PoseStack ms, MultiBufferSource buffers, int luz, LivingEntity e, HumanoidModel<?> m, boolean finos, HumanoidArm brazo, float pt) {
        Cuerpo c = Cuerpo.si(e);
        if (c != null)
            for (var x : c.puestos().entrySet())
                dibujar(ms, buffers, luz, OverlayTexture.NO_OVERLAY, e, m, x.getKey(), x.getValue(), finos, brazo, pt);
    }
}
