package com.voltaje.feria.choque;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.AparatoBlockEntity;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.gente.Atraccion;
import com.voltaje.feria.gente.VisitanteEntity;

import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La cabina de los coches de choque: encuentra la pista que tiene al lado, y da corriente a los coches mientras dura la ronda. */
public class ChoqueBlockEntity extends AparatoBlockEntity implements Atraccion {

    public static final int CAPACIDAD = 200_000, ENTRA = 4_000, GASTO = 20, GASTO_COCHE = 30, MAXIMO = 1200, MINIMO = 25;

    private final LongOpenHashSet pista = new LongOpenHashSet();
    private AABB caja = null;
    private int mira = 0, queda = 0, cuantos = 0, vale = 0;
    /** Los segundos de cada ronda, y si se llenan los coches vacíos con pilotos de la feria. */
    public int dura = 60;
    public boolean pilotos = true, solo = false;
    private int losetas = 0;
    private String gana = "";

    public ChoqueBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    // ------------------------------------------------------------------ la pista

    private void buscar() {
        pista.clear();
        caja = null;
        BlockPos primera = null;
        double cerca = 1e9;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-5, -2, -5), worldPosition.offset(5, 1, 5)))
            if (level.isLoaded(p) && level.getBlockState(p).is(FeriaBlocks.PISTA.get()) && p.distSqr(worldPosition) < cerca) {
                cerca = p.distSqr(worldPosition);
                primera = p.immutable();
            }
        if (primera != null) {
            ArrayDeque<BlockPos> cola = new ArrayDeque<>();
            cola.add(primera);
            pista.add(primera.asLong());
            int x0 = primera.getX(), x1 = x0, z0 = primera.getZ(), z1 = z0;
            while (!cola.isEmpty() && pista.size() < MAXIMO) {
                BlockPos p = cola.poll();
                x0 = Math.min(x0, p.getX());
                x1 = Math.max(x1, p.getX());
                z0 = Math.min(z0, p.getZ());
                z1 = Math.max(z1, p.getZ());
                for (Direction d : Direction.Plane.HORIZONTAL) {
                    BlockPos q = p.relative(d);
                    if (level.isLoaded(q) && level.getBlockState(q).is(FeriaBlocks.PISTA.get()) && pista.add(q.asLong()))
                        cola.add(q);
                }
            }
            caja = new AABB(x0, primera.getY(), z0, x1 + 1, primera.getY() + 3, z1 + 1);
        }
        if (losetas != pista.size()) {
            losetas = pista.size();
            sendData();
        }
    }

    public int losetas() {
        return losetas;
    }

    public List<AutoChoqueEntity> coches() {
        return caja == null ? List.of() : level.getEntitiesOfClass(AutoChoqueEntity.class, caja, a -> !a.isRemoved());
    }

    public int queda() {
        return queda;
    }

    public int cuantos() {
        return cuantos;
    }

    public String gana() {
        return gana;
    }

    /** Un sitio libre de la pista para poner un coche. */
    public Vec3 hueco() {
        long[] l = pista.toLongArray();
        for (int i = 0; i < 40 && l.length > 0; i++) {
            BlockPos p = BlockPos.of(l[level.random.nextInt(l.length)]);
            boolean dentro = true;
            for (int k = 0; k < 9 && dentro; k++)
                dentro = pista.contains(p.offset(k % 3 - 1, 0, k / 3 - 1).asLong());
            if (dentro && level.getEntitiesOfClass(AutoChoqueEntity.class, new AABB(p.above()).inflate(1)).isEmpty())
                return new Vec3(p.getX() + 0.5, p.getY() + 1, p.getZ() + 0.5);
        }
        return null;
    }

    // ------------------------------------------------------------------ las rondas

    public static final int RONDA = 0, DURA = 1, PILOTOS = 2, SOLO = 3;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case RONDA -> {
                if (valor != 0) {
                    String no = empezar();
                    if (no != null)
                        p.displayClientMessage(Component.literal(no).withStyle(ChatFormatting.RED), true);
                } else if (queda > 0)
                    queda = 1;
            }
            case DURA -> dura = Mth.clamp(valor, 30, 180);
            case PILOTOS -> pilotos = valor != 0;
            case SOLO -> solo = valor != 0;
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    /** Empieza una ronda. Si no puede, dice por qué. */
    public String empezar() {
        if (queda > 0)
            return "Ya hay una ronda en marcha";
        buscar();
        if (losetas < MINIMO)
            return "Hace falta una pista de al menos " + MINIMO + " bloques, pegada a la cabina";
        List<AutoChoqueEntity> l = coches();
        if (l.isEmpty())
            return "No hay coches en la pista";
        if (fe() < 4000)
            return "La cabina no tiene energía";
        queda = dura * 20;
        gana = "";
        for (AutoChoqueEntity a : l) {
            if (pilotos && a.conductor() == null) {
                VisitanteEntity v = FeriaRegistro.VISITANTE.get().create(level);
                v.setPos(a.position());
                v.piloto();
                level.addFreshEntity(v);
                v.startRiding(a, true);
            }
            a.ronda(queda, true);
        }
        level.playSound(null, worldPosition, FeriaRegistro.SON_BOCINA.get(), SoundSource.BLOCKS, 2, 1);
        return null;
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (mira-- <= 0) {
            mira = 60;
            buscar();
            cuantos = coches().size();
        }
        if (queda <= 0) {
            // sola: en cuanto se sienta alguien, a los cinco segundos empieza
            if (solo && ticks % 20 == 0) {
                vale = coches().stream().anyMatch(a -> a.conductor() != null) ? vale + 1 : 0;
                if (vale >= 5) {
                    vale = 0;
                    empezar();
                }
            }
            return false;
        }
        List<AutoChoqueEntity> hay = coches();
        cuantos = hay.size();
        if (!gastar(Math.min(fe(), GASTO)) || fe() < GASTO_COCHE * hay.size())
            queda = 1;
        else
            gastar(GASTO_COCHE * (int) hay.stream().filter(a -> a.conductor() != null).count());
        queda--;
        for (AutoChoqueEntity a : hay)
            a.ronda(queda, false);
        if (queda == 100 || queda == 60 || queda == 40 || queda == 20)
            l.playSound(null, worldPosition, FeriaRegistro.SON_PITIDO.get(), SoundSource.BLOCKS, 1.4f, 1);
        if (queda <= 0)
            acabar(l, hay);
        return queda > 0;
    }

    private void acabar(ServerLevel l, List<AutoChoqueEntity> hay) {
        l.playSound(null, worldPosition, FeriaRegistro.SON_BOCINA.get(), SoundSource.BLOCKS, 2, 0.8f);
        AutoChoqueEntity mejor = null;
        for (AutoChoqueEntity a : hay)
            if (a.conductor() != null && a.puntos() > 0 && (mejor == null || a.puntos() > mejor.puntos()))
                mejor = a;
        gana = mejor == null ? "" : mejor.conductor().getName().getString() + ", con " + mejor.puntos() + " puntos";
        for (AutoChoqueEntity a : hay) {
            Entity c = a.conductor();
            if (c instanceof ServerPlayer p) {
                p.displayClientMessage(Component.literal(mejor == a ? "¡Has ganado con " + a.puntos() + " puntos!" : mejor == null ? "Fin de la ronda" : "Fin de la ronda: gana " + gana)
                        .withStyle(mejor == a ? ChatFormatting.GOLD : ChatFormatting.YELLOW), true);
                if (mejor == a && hay.stream().filter(x -> x.conductor() != null).count() >= 3)
                    com.voltaje.feria.LogrosFeria.dar(p, "campeon");
            } else if (c instanceof VisitanteEntity v)
                v.finRonda(this, a.puntos());
        }
        sendData();
    }

    // ------------------------------------------------------------------ para los visitantes

    @Override
    public Clase clase() {
        return Clase.CHOQUE;
    }

    @Override
    public boolean funciona() {
        return losetas >= MINIMO && cuantos > 0 && fe() > 4000;
    }

    @Override
    public float gusta() {
        return Math.min(9, 4 + cuantos * 0.5f + losetas / 200f);
    }

    @Override
    public Vec3 cola() {
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        return new Vec3(worldPosition.getX() + 0.5 + d.getStepX() * 1.4, worldPosition.getY(), worldPosition.getZ() + 0.5 + d.getStepZ() * 1.4);
    }

    @Override
    public boolean subir(Entity e) {
        if (queda > 0)
            return false;
        for (AutoChoqueEntity a : coches())
            if (a.conductor() == null)
                return e.startRiding(a, true);
        return false;
    }

    /** Un visitante sentado, esperando: la ronda empieza sola aunque no se haya encendido la opción. */
    public void esperando() {
        if (queda <= 0 && !solo && ++vale > 30) {
            vale = 0;
            empezar();
        }
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public void tick() {
        super.tick();
        if (level != null && level.isClientSide && queda > 0)
            queda--;
    }

    @Override
    public String nombre() {
        return "Coches de choque";
    }

    @Override
    protected String estado() {
        return losetas < MINIMO ? "Sin pista" : queda > 0 ? "En ronda" : fe() < 4000 ? "Sin energía" : "Lista";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    Pista de " + losetas + " bloques, con " + cuantos + (cuantos == 1 ? " coche" : " coches")).withStyle(ChatFormatting.GRAY));
        if (queda > 0)
            t.add(Component.literal("    Quedan " + queda / 20 + " s").withStyle(ChatFormatting.YELLOW));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.write(tag, r, clientPacket);
        tag.putInt("Dura", dura);
        tag.putBoolean("Pilotos", pilotos);
        tag.putBoolean("Solo", solo);
        tag.putString("Gana", gana);
        if (clientPacket) {
            tag.putInt("Queda", queda);
            tag.putInt("Losetas", losetas);
            tag.putInt("Cuantos", cuantos);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean clientPacket) {
        super.read(tag, r, clientPacket);
        if (tag.contains("Dura")) {
            dura = Mth.clamp(tag.getInt("Dura"), 30, 180);
            pilotos = tag.getBoolean("Pilotos");
            solo = tag.getBoolean("Solo");
        }
        gana = tag.getString("Gana");
        if (clientPacket) {
            queda = tag.getInt("Queda");
            losetas = tag.getInt("Losetas");
            cuantos = tag.getInt("Cuantos");
        }
    }
}
