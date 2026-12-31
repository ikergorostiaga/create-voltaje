package com.voltaje.planeta.refugio;

import java.util.List;

import com.voltaje.planeta.AparatoBlockEntity;
import com.voltaje.planeta.LogrosPlaneta;
import com.voltaje.planeta.PlanetaRegistro;
import com.voltaje.planeta.desastre.Desastre;
import com.voltaje.planeta.desastre.Desastres;
import com.voltaje.planeta.desastre.Proteccion;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** El Estabilizador: mientras tiene energía, ningún desastre puede con lo que hay en su zona. Cuando le pasa uno por encima gasta mucho más. */
public class EstabilizadorBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 2_000_000, MINIMO = 8, MAXIMO = 48;

    private int radio = 16;
    private boolean visible = false, aguanta = false;
    /** Lo que se ve de la zona, de 0 a 1. */
    public float zona = 0, zonaAntes = 0;

    public EstabilizadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, 20_000);
    }

    @Override
    public String nombre() {
        return "Estabilizador";
    }

    public int radio() {
        return radio;
    }

    public boolean visible() {
        return visible;
    }

    /** Si ahora mismo está parando un desastre. */
    public boolean aguanta() {
        return aguanta;
    }

    public void demo(boolean encendida, boolean aguanta, int r) {
        marcha = encendida;
        this.aguanta = aguanta;
        radio = r;
        visible = true;
    }

    public static int gasto(int radio, boolean aguanta) {
        return (20 + radio * radio / 4) * (aguanta ? 6 : 1);
    }

    public int gasto() {
        return gasto(radio, aguanta);
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        boolean hay = false;
        for (Desastre d : Desastres.de(l).todos)
            hay |= d.empezado() && d.sitio.subtract(worldPosition.getCenter()).horizontalDistance() < d.alcance() + radio + 8;
        boolean va = !l.hasNeighborSignal(worldPosition) && gastar(gasto(radio, hay));
        if (hay && va && l.getGameTime() % 30 == 0) {
            l.playSound(null, worldPosition, PlanetaRegistro.SON_ESTABILIZA.get(), SoundSource.BLOCKS, 2, 1);
            for (ServerPlayer p : l.players())
                if (p.blockPosition().closerThan(worldPosition, radio))
                    LogrosPlaneta.dar(p, "estabilizador");
        }
        if (aguanta != (hay && va)) {
            aguanta = hay && va;
            sendData();
        }
        Proteccion.zona(l, worldPosition, va ? radio : 0);
        return va;
    }

    @Override
    public void tick() {
        super.tick();
        zonaAntes = zona;
        zona = Math.clamp(zona + (marcha && (visible || aguanta) ? 0.05f : -0.05f), 0, 1);
    }

    /** 0: el radio. 1: si se ve la zona. */
    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 0)
            radio = Math.clamp(valor, MINIMO, MAXIMO);
        else if (campo == 1)
            visible = valor == 1;
        setChanged();
        sendData();
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Protege " + radio + " bloques alrededor, por " + gasto() + " FE/t").withStyle(ChatFormatting.GRAY));
        if (aguanta)
            t.add(Component.literal("    ¡Está parando un desastre!").withStyle(ChatFormatting.RED));
    }

    @Override
    public void invalidate() {
        super.invalidate();
        if (level != null && !level.isClientSide)
            Proteccion.zona(level, worldPosition, 0);
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(visible || aguanta ? radio + 2 : 2);
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Radio", radio);
        tag.putBoolean("Visible", visible);
        tag.putBoolean("Aguanta", aguanta);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.contains("Radio"))
            radio = Math.clamp(tag.getInt("Radio"), MINIMO, MAXIMO);
        visible = tag.getBoolean("Visible");
        aguanta = tag.getBoolean("Aguanta");
        if (clientPacket)
            invalidateRenderBoundingBox();
    }
}
