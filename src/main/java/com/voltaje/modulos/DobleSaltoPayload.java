package com.voltaje.modulos;

import com.voltaje.Voltaje;
import com.voltaje.VoltajeComponents;
import com.voltaje.VoltajeConfig;
import com.voltaje.item.ObjetoConEnergia;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** Del jugador al servidor: "he dado un salto en el aire" (gasta energía de los pantalones y quita el daño de caída). */
public record DobleSaltoPayload() implements CustomPacketPayload {

    public static final Type<DobleSaltoPayload> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath(Voltaje.MOD_ID, "doble_salto"));
    public static final StreamCodec<ByteBuf, DobleSaltoPayload> STREAM_CODEC = StreamCodec.unit(new DobleSaltoPayload());

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void registrar(RegisterPayloadHandlersEvent event) {
        event.registrar("1").playToServer(TYPE, STREAM_CODEC, DobleSaltoPayload::manejar);
    }

    private static void manejar(DobleSaltoPayload msg, IPayloadContext context) {
        context.enqueueWork(() -> {
            Player p = context.player();
            int fe = VoltajeConfig.get(VoltajeConfig.DOBLE_SALTO_FE);
            if (!ModuloArmaduraItem.activo(p, ArmorItem.Type.LEGGINGS, VoltajeComponents.DOBLE_SALTO, fe))
                return;
            if (!p.isCreative()) {
                ItemStack s = p.getItemBySlot(EquipmentSlot.LEGS);
                ObjetoConEnergia.setEnergia(s, Math.max(0, ObjetoConEnergia.energia(s) - fe));
            }
            p.fallDistance = 0;
            if (p.level() instanceof ServerLevel sl) {
                sl.sendParticles(ParticleTypes.CLOUD, p.getX(), p.getY(), p.getZ(), 8, 0.3, 0.05, 0.3, 0.02);
                sl.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX(), p.getY(), p.getZ(), 6, 0.3, 0.05, 0.3, 0.1);
                sl.playSound(null, p.blockPosition(), SoundEvents.PHANTOM_FLAP, SoundSource.PLAYERS, 0.6f, 1.5f);
            }
        });
    }
}
