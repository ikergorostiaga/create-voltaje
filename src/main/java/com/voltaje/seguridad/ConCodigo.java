package com.voltaje.seguridad;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * Lo común de la caja fuerte y la puerta con código: tienen dueño (quien las pone) y un código opcional. El dueño
 * las abre siempre; los demás solo con el código. Agachado + clic derecho, el dueño cambia el código.
 */
public interface ConCodigo {

    /** Los datos del dueño y el código, guardados en el block entity. */
    final class Datos {
        @Nullable
        public UUID dueno;
        public String nombre = "";
        public String codigo = "";

        public boolean esDueno(Player p) {
            return dueno == null || dueno.equals(p.getUUID());
        }

        public void poner(Player p) {
            dueno = p.getUUID();
            nombre = p.getGameProfile().getName();
        }

        public void escribir(CompoundTag tag, boolean clientPacket) {
            if (dueno != null)
                tag.putUUID("Dueno", dueno);
            tag.putString("NombreDueno", nombre);
            if (!clientPacket)
                tag.putString("Codigo", codigo);
            else
                tag.putBoolean("TieneCodigo", !codigo.isEmpty());
        }

        public void leer(CompoundTag tag, boolean clientPacket) {
            dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
            nombre = tag.getString("NombreDueno");
            if (!clientPacket)
                codigo = tag.getString("Codigo");
            else
                codigo = tag.getBoolean("TieneCodigo") ? "?" : "";
        }
    }

    Datos datos();

    BlockPos posicion();

    /** Abre para ese jugador (ya ha puesto bien el código, o es el dueño). */
    void abrirPara(ServerPlayer player);

    void cambiado();

    /** Clic derecho de un jugador (en el servidor). */
    default void usar(ServerPlayer player) {
        Datos d = datos();
        if (d.esDueno(player) || player.isCreative()) {
            if (player.isShiftKeyDown() && d.esDueno(player)) {
                PacketDistributor.sendToPlayer(player, new CodigoPayload.Abrir(posicion(), CodigoPayload.NUEVO));
                return;
            }
            abrirPara(player);
            return;
        }
        if (d.codigo.isEmpty()) {
            player.displayClientMessage(Component.literal("Es de " + d.nombre + " y no tiene código").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, posicion(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.BLOCKS, 0.5f, 1.6f);
            return;
        }
        PacketDistributor.sendToPlayer(player, new CodigoPayload.Abrir(posicion(), CodigoPayload.ABRIR));
    }

    /** Llega un código desde el teclado. */
    default void codigo(ServerPlayer player, String codigo, int modo) {
        Datos d = datos();
        if (modo == CodigoPayload.NUEVO) {
            if (!d.esDueno(player))
                return;
            d.codigo = codigo;
            cambiado();
            player.displayClientMessage(Component.literal(codigo.isEmpty() ? "Código quitado: solo tú puedes abrir"
                    : "Código guardado (" + codigo.length() + " cifras)").withStyle(ChatFormatting.GREEN), true);
            player.level().playSound(null, posicion(), SoundEvents.NOTE_BLOCK_PLING.value(), SoundSource.BLOCKS, 0.5f, 1.6f);
            return;
        }
        if (!d.codigo.isEmpty() && d.codigo.equals(codigo)) {
            player.level().playSound(null, posicion(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.BLOCKS, 0.6f, 1.4f);
            abrirPara(player);
        } else {
            player.displayClientMessage(Component.literal("Código incorrecto").withStyle(ChatFormatting.RED), true);
            player.level().playSound(null, posicion(), SoundEvents.NOTE_BLOCK_BASS.value(), SoundSource.BLOCKS, 0.8f, 0.5f);
        }
    }
}
