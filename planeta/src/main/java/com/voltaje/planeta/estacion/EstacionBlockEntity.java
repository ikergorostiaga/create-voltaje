package com.voltaje.planeta.estacion;

import java.util.List;

import com.voltaje.alarma.SirenaBlockEntity;
import com.voltaje.planeta.AparatoBlockEntity;
import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.desastre.Desastre;
import com.voltaje.planeta.desastre.Desastres;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/**
 * La Estación de alertas: ve venir los desastres, avisa a los que están cerca, hace sonar las sirenas y da señal de redstone. Con un
 * sismógrafo al lado también ve venir los terremotos. Desde ella se decide si los hay naturales, y cuántos.
 */
public class EstacionBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 100_000, GASTO = 30;
    /** Hasta dónde vale un sismógrafo, y hasta dónde suenan las sirenas. */
    private static final int SISMOGRAFO = 24, SIRENAS = 64;

    private boolean sismografo = false, sirenas = true;
    private int alerta = 0, prueba = 0;
    /** Lo que enseña su pantalla del mundo. */
    private boolean naturales = true;
    private int ritmo = 1;

    public EstacionBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, 2000);
    }

    @Override
    public String nombre() {
        return "Estación de alertas";
    }

    public boolean sismografo() {
        return sismografo;
    }

    public boolean sirenas() {
        return sirenas;
    }

    public boolean naturales() {
        return naturales;
    }

    public int ritmo() {
        return ritmo;
    }

    /** Si hay algo que contar ahora mismo. */
    public boolean alerta() {
        return alerta > 0;
    }

    public void alertaDemo(boolean si) {
        alerta = si ? 1_000_000 : 0;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        boolean va = gastar(GASTO);
        Desastres.estacion(l, worldPosition, va);
        Desastres d = Desastres.de(l);
        if (l.getGameTime() % 20 == 0) {
            sismografo = SismografoBlockEntity.cerca(l, worldPosition, SISMOGRAFO);
            naturales = d.naturales();
            ritmo = d.ritmo();
        }
        boolean hay = false;
        if (va)
            for (Desastre x : d.todos)
                hay |= Desastres.sabe(this, x);
        alerta = hay ? alerta + 1 : 0;
        if (prueba > 0)
            prueba--;
        if ((hay && sirenas || prueba > 0) && l.getGameTime() % 20 == 0)
            sonar(l);
        BlockState st = getBlockState();
        if (st.getValue(EstacionBlock.ALERTA) != (hay || prueba > 0))
            l.setBlock(worldPosition, st.setValue(EstacionBlock.ALERTA, hay || prueba > 0), Block.UPDATE_ALL);
        return va;
    }

    /** Un pitido propio, y todas las sirenas de alrededor. */
    private void sonar(ServerLevel l) {
        l.playSound(null, worldPosition, PlanetaRegistro.SON_ALERTA.get(), SoundSource.BLOCKS, 1.6f, 1);
        int r = SIRENAS >> 4, cx = worldPosition.getX() >> 4, cz = worldPosition.getZ() >> 4;
        for (int i = cx - r; i <= cx + r; i++)
            for (int j = cz - r; j <= cz + r; j++)
                if (l.hasChunk(i, j))
                    for (BlockEntity b : l.getChunk(i, j).getBlockEntities().values())
                        if (b instanceof SirenaBlockEntity s && b.getBlockPos().distSqr(worldPosition) < SIRENAS * SIRENAS)
                            s.alarma(30);
    }

    /** Acaba de ver venir este: se lo dice a los que cubre. */
    public void alarmar(ServerLevel l, Desastre d) {
        int s = d.espera / 20;
        Component c = Component.literal("⚠ Estación de alertas: ").withStyle(ChatFormatting.GOLD)
                .append(Component.literal(d.tipo.nombre + " " + d.tipo.fuerza(d.fuerza)).withStyle(ChatFormatting.RED, ChatFormatting.BOLD))
                .append(Component.literal(s > 0 ? ". Llega en " + s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60 + "." : ". ¡Ya está aquí!").withStyle(ChatFormatting.GOLD));
        for (ServerPlayer p : l.players())
            if (p.distanceToSqr(worldPosition.getCenter()) < Desastres.CUBRE * Desastres.CUBRE) {
                p.sendSystemMessage(c);
                LogrosPlaneta.dar(p, "aviso");
            }
    }

    /** 0: naturales sí o no. 1: cuántos. 2: las sirenas. 3: probarlas. */
    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (!(level instanceof ServerLevel l))
            return;
        switch (campo) {
            case 0 -> Desastres.de(l).naturales(naturales = valor == 1);
            case 1 -> Desastres.de(l).ritmo(ritmo = Math.clamp(valor, 0, 2));
            case 2 -> sirenas = valor == 1;
            case 3 -> prueba = 60;
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal(alerta() ? "    ¡Hay una alerta!" : "    Todo tranquilo").withStyle(alerta() ? ChatFormatting.RED : ChatFormatting.GRAY));
        t.add(Component.literal(sismografo ? "    Con sismógrafo" : "    Sin sismógrafo cerca").withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(1);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null && !level.isClientSide)
            Desastres.estacion(level, worldPosition, false);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putBoolean("Sirenas", sirenas);
        if (clientPacket) {
            tag.putBoolean("Sismografo", sismografo);
            tag.putBoolean("Naturales", naturales);
            tag.putInt("Ritmo", ritmo);
            tag.putBoolean("Alerta", alerta > 0);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        sirenas = !tag.contains("Sirenas") || tag.getBoolean("Sirenas");
        if (clientPacket) {
            sismografo = tag.getBoolean("Sismografo");
            naturales = tag.getBoolean("Naturales");
            ritmo = tag.getInt("Ritmo");
            alerta = tag.getBoolean("Alerta") ? 1 : 0;
        }
    }
}
