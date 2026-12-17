package com.voltaje.presa;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.VoltajeBlocks;
import com.voltaje.VoltajeConfig;
import com.voltaje.generador.GeneradorSimple;
import com.voltaje.multibloque.Parte;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;

/** La presa: cada compuerta con agua embalsada detrás y sitio delante da energía según la altura del agua. */
public class PresaBlockEntity extends GeneradorSimple {

    private static final int MAX = 15;

    private boolean formado = false;
    private String motivo = "", tam = "";
    private int compuertas = 0, abiertas = 0;
    private int revisar = 0;
    private final List<BlockPos> muro = new ArrayList<>();
    private BlockPos min = BlockPos.ZERO, max = BlockPos.ZERO;

    public PresaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 500_000);
    }

    private Direction frente() {
        return getBlockState().getValue(PresaBlock.FACING);
    }

    private static boolean esMuro(BlockState st) {
        return st.is(VoltajeBlocks.MURO_PRESA.get()) || st.is(VoltajeBlocks.COMPUERTA_PRESA.get());
    }

    /** Busca el muro: un rectángulo plano alrededor del controlador. */
    public void comprobar() {
        if (level == null || level.isClientSide)
            return;
        Direction f = frente();
        Direction lado = f.getClockWise();
        int[] ext = new int[4];
        Direction[] dirs = { lado, lado.getOpposite(), Direction.UP, Direction.DOWN };
        for (int i = 0; i < 4; i++) {
            int j = 0;
            while (j < MAX && esMuro(level.getBlockState(worldPosition.relative(dirs[i], j + 1))))
                j++;
            ext[i] = j;
        }
        String error = "";
        int ancho = ext[0] + ext[1] + 1, alto = ext[2] + ext[3] + 1;
        if (ancho < 3 || alto < 3)
            error = "El muro tiene que ser de 3x3 como mínimo";
        else if (ancho > MAX || alto > MAX)
            error = "El muro es demasiado grande (como mucho " + MAX + "x" + MAX + ")";
        BlockPos a = worldPosition.relative(dirs[0], ext[0]).above(ext[2]);
        BlockPos b = worldPosition.relative(dirs[1], ext[1]).below(ext[3]);
        BlockPos nMin = new BlockPos(Math.min(a.getX(), b.getX()), Math.min(a.getY(), b.getY()), Math.min(a.getZ(), b.getZ()));
        BlockPos nMax = new BlockPos(Math.max(a.getX(), b.getX()), Math.max(a.getY(), b.getY()), Math.max(a.getZ(), b.getZ()));
        List<BlockPos> nuevo = new ArrayList<>();
        int nComp = 0;
        if (error.isEmpty())
            for (BlockPos p : BlockPos.betweenClosed(nMin, nMax)) {
                if (p.equals(worldPosition))
                    continue;
                BlockState st = level.getBlockState(p);
                if (!esMuro(st)) {
                    error = "Falta muro en " + p.getX() + " " + p.getY() + " " + p.getZ() + " (tiene que ser un rectángulo lleno)";
                    break;
                }
                if (st.is(VoltajeBlocks.COMPUERTA_PRESA.get()))
                    nComp++;
                nuevo.add(p.immutable());
            }
        if (error.isEmpty() && nComp == 0)
            error = "Pon al menos una compuerta en el muro";
        boolean ok = error.isEmpty();
        motivo = error;
        if (ok) {
            if (!formado || !nuevo.equals(muro) || !nMin.equals(min)) {
                List<BlockPos> sobran = new ArrayList<>(muro);
                sobran.removeAll(nuevo);
                Parte.soltar(level, sobran);
                muro.clear();
                muro.addAll(nuevo);
                min = nMin;
                max = nMax;
                Parte.marcar(level, muro, min, max);
            }
            compuertas = nComp;
            tam = ancho + "x" + alto;
        } else if (!muro.isEmpty()) {
            Parte.soltar(level, muro);
            muro.clear();
            compuertas = 0;
        }
        if (ok != formado) {
            formado = ok;
            BlockState st = getBlockState();
            level.setBlock(worldPosition, st.setValue(PresaBlock.FORMADO, ok), Block.UPDATE_ALL);
        }
    }

    public void deshacer() {
        if (level == null || level.isClientSide)
            return;
        Parte.soltar(level, muro);
        muro.clear();
        formado = false;
    }

    @Override
    protected int calcular() {
        if (--revisar <= 0) {
            revisar = 4;
            comprobar();
        }
        if (!formado)
            return 0;
        Direction f = frente(), atras = f.getOpposite();
        int fe = VoltajeConfig.get(VoltajeConfig.PRESA_FE_POR_BLOQUE);
        int total = 0;
        abiertas = 0;
        for (BlockPos p : muro) {
            if (!level.getBlockState(p).is(VoltajeBlocks.COMPUERTA_PRESA.get()))
                continue;
            // tiene que poder salir el agua por delante
            if (!level.getBlockState(p.relative(f)).getCollisionShape(level, p.relative(f)).isEmpty())
                continue;
            // agua embalsada detrás: cuántos bloques de agua quieta hay encima de la compuerta (hasta lo alto del muro)
            int altura = 0;
            for (int y = p.getY(); y <= max.getY() + 1; y++) {
                BlockPos q = new BlockPos(p.getX(), y, p.getZ()).relative(atras);
                if (level.getFluidState(q).is(Fluids.WATER) && level.getFluidState(q).isSource())
                    altura++;
                else
                    break;
            }
            if (altura > 0) {
                abiertas++;
                total += altura * fe;
            }
        }
        if (total == 0)
            motivo = "Necesita agua quieta (fuentes) detrás de las compuertas y sitio libre delante";
        return total;
    }

    @Override
    protected boolean saleHacia(Direction d) {
        return d == frente();
    }

    public String estadoTexto() {
        if (!formado)
            return "Presa sin montar: " + (motivo.isEmpty() ? "falta el muro" : motivo);
        return "Presa " + tam + ": " + abiertas + " de " + compuertas + " compuertas con agua, " + generando + " FE/t";
    }

    @Override
    protected String nombre() {
        return formado ? "Presa " + tam + " (" + abiertas + "/" + compuertas + " compuertas)" : "Presa sin montar";
    }

    @Override
    protected String motivoParado() {
        return motivo.isEmpty() ? "Parada" : motivo;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        if (clientPacket) {
            tag.putString("Motivo", motivo);
            tag.putString("Tam", tam);
            tag.putBoolean("Formado", formado);
            tag.putInt("Compuertas", compuertas);
            tag.putInt("Abiertas", abiertas);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (clientPacket) {
            motivo = tag.getString("Motivo");
            tam = tag.getString("Tam");
            formado = tag.getBoolean("Formado");
            compuertas = tag.getInt("Compuertas");
            abiertas = tag.getInt("Abiertas");
        }
    }
}
