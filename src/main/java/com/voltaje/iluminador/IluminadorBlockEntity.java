package com.voltaje.iluminador;

import java.util.List;

import com.voltaje.VoltajeConfig;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RedstoneTorchBlock;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Iluminador: busca alrededor los sitios oscuros donde podrían salir monstruos y pone una antorcha (o un farol) de
 * sus huecos en cada uno. Recorre poco a poco un cuadrado de 16 bloques a cada lado (8 arriba y 8 abajo).
 */
public class IluminadorBlockEntity extends MaquinaGranja {

    private static final int ALTO = 8, POR_TICK = 192;

    private int cursor = 0;
    /** Si en la última vuelta entera no encontró ningún sitio oscuro. */
    private boolean todoIluminado = false;
    private boolean puestoEstaVuelta = false;
    /** Para las gafas (en el juego del jugador no se ven los huecos). */
    private boolean sinLuces = true;

    public IluminadorBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, 50_000, 9, 0);
    }

    @Override
    protected int radioBase() {
        return VoltajeConfig.get(VoltajeConfig.ILUMINADOR_RADIO);
    }

    @Override
    protected boolean valeParaEntrada(ItemStack stack) {
        return luz(stack) != null;
    }

    /** El bloque que se pone con ese objeto (antorchas y faroles), o null. */
    private static Block luz(ItemStack stack) {
        if (!(stack.getItem() instanceof BlockItem bi))
            return null;
        Block b = bi.getBlock();
        if (b instanceof RedstoneTorchBlock)
            return null;
        return b instanceof TorchBlock || b instanceof LanternBlock ? b : null;
    }

    private int buscarLuz() {
        for (int i = 0; i < entradas; i++)
            if (luz(items.getStackInSlot(i)) != null)
                return i;
        return -1;
    }

    @Override
    protected void trabajar(ServerLevel level) {
        int hueco = buscarLuz();
        sinLuces = hueco < 0;
        int fe = VoltajeConfig.get(VoltajeConfig.ILUMINADOR_FE);
        trabajando = false;
        if (hueco < 0 || !tieneEnergia(fe))
            return;
        trabajando = !todoIluminado;
        int r = radio();
        int lado = 2 * r + 1, alto = 2 * ALTO + 1;
        int total = lado * lado * alto;
        int maxLuz = VoltajeConfig.get(VoltajeConfig.ILUMINADOR_LUZ);
        Block bloque = luz(items.getStackInSlot(hueco));
        BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int n = 0; n < POR_TICK; n++) {
            if (cursor >= total) {
                cursor = 0;
                todoIluminado = !puestoEstaVuelta;
                puestoEstaVuelta = false;
            }
            int c = cursor++;
            int dy = c / (lado * lado) - ALTO;
            int resto = c % (lado * lado);
            // Del centro hacia fuera no hace falta: recorre por capas, de abajo arriba
            int dx = resto % lado - r, dz = resto / lado - r;
            p.set(worldPosition.getX() + dx, worldPosition.getY() + dy, worldPosition.getZ() + dz);
            if (!sitioOscuro(level, p, maxLuz))
                continue;
            BlockState poner = bloque.defaultBlockState();
            if (!poner.canSurvive(level, p))
                continue;
            if (!gastar(fe))
                return;
            level.setBlock(p, poner, Block.UPDATE_ALL);
            items.extractItem(hueco, 1, false);
            level.playSound(null, p, poner.getSoundType().getPlaceSound(), SoundSource.BLOCKS, 0.6f, 1.2f);
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, p.getX() + 0.5, p.getY() + 0.5, p.getZ() + 0.5, 6, 0.2, 0.2, 0.2, 0.05);
            puestoEstaVuelta = true;
            todoIluminado = false;
            trabajando = true;
            return; // una por tick, para que la luz se actualice antes de seguir buscando
        }
    }

    /** Un hueco de aire con suelo firme debajo, sitio para que salga un monstruo y poca luz. */
    private static boolean sitioOscuro(ServerLevel level, BlockPos p, int maxLuz) {
        if (!level.isLoaded(p) || !level.getBlockState(p).isAir())
            return false;
        BlockPos abajo = p.below();
        BlockState suelo = level.getBlockState(abajo);
        if (!suelo.isFaceSturdy(level, abajo, Direction.UP) || !suelo.isValidSpawn(level, abajo, EntityType.ZOMBIE))
            return false;
        BlockPos encima = p.above();
        if (!level.getBlockState(encima).getCollisionShape(level, encima).isEmpty())
            return false;
        return level.getBrightness(LightLayer.BLOCK, p) <= maxLuz;
    }

    @Override
    protected String nombre() {
        return "Iluminador";
    }

    @Override
    protected void info(List<Component> tooltip) {
        if (sinLuces)
            tooltip.add(Component.literal("    Sin antorchas").withStyle(ChatFormatting.RED));
        else if (todoIluminado)
            tooltip.add(Component.literal("    Todo iluminado").withStyle(ChatFormatting.GREEN));
        else
            tooltip.add(Component.literal("    Buscando sitios oscuros").withStyle(ChatFormatting.YELLOW));
        tooltip.add(Component.literal("    Radio: " + radio() + " bloques").withStyle(ChatFormatting.GRAY));
    }

    @Override
    public boolean aceptaMejora(com.voltaje.item.MejoraItem.Tipo tipo) {
        return tipo != com.voltaje.item.MejoraItem.Tipo.EFICIENCIA;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Cursor", cursor);
        tag.putBoolean("TodoIluminado", todoIluminado);
        tag.putBoolean("SinLuces", sinLuces);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        cursor = tag.getInt("Cursor");
        todoIluminado = tag.getBoolean("TodoIluminado");
        sinLuces = tag.getBoolean("SinLuces");
    }
}
