package com.voltaje.defensa.porton;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.porton.PortonBlock.Fase;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Solo trabaja el de la esquina de abajo de cada portón: mide el rectángulo y lo sube o lo baja fila a fila. */
public class PortonBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int MAXIMO = 5;
    /** Ticks que tarda en subir cada fila. */
    private static final int POR_FILA = 8;

    /** El tamaño que tenía al empezar a moverse. */
    private int ancho = 0, alto = 0;
    /** Hacia dónde va, y por dónde va (0 cerrado; {@link #total()}, abierto del todo). */
    private boolean abriendo = false;
    private int avance = 0, avanceAntes = 0;
    private boolean conRedstone = false;

    public PortonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    private int total() {
        return Math.max(0, alto - 1) * POR_FILA;
    }

    /** Si se está moviendo o está abierto (y hay que dibujarlo aparte). */
    public boolean dibujar() {
        return alto > 1 && (avance > 0 || abriendo);
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    /** Cuántos bloques ha subido el borde de abajo. */
    public float subido(float pt) {
        float a = (avanceAntes + (avance - avanceAntes) * pt) / POR_FILA;
        return Math.max(0, Math.min(alto - 1, a));
    }

    private BlockPos celda(int columna, int fila) {
        return worldPosition.relative(PortonBlock.ancho(getBlockState()), columna).above(fila);
    }

    private boolean esMio(BlockPos p) {
        return getBlockState().getBlock() instanceof PortonBlock b && b.mismo(getBlockState(), level.getBlockState(p));
    }

    /** Mide el portón. Devuelve qué está mal, o null si se puede mover. */
    @Nullable
    private String medir() {
        int w = 1, h = 1;
        while (w <= MAXIMO && esMio(celda(w, 0)))
            w++;
        while (h <= MAXIMO && esMio(celda(0, h)))
            h++;
        if (w > MAXIMO || h > MAXIMO)
            return "El portón es demasiado grande: como mucho, " + MAXIMO + "x" + MAXIMO;
        if (h < 2)
            return "El portón tiene que tener al menos 2 bloques de alto";
        for (int x = -1; x <= w; x++)
            for (int y = -1; y <= h; y++) {
                boolean dentro = x >= 0 && x < w && y >= 0 && y < h;
                if (esMio(celda(x, y)) != dentro)
                    return "El portón tiene que ser un rectángulo completo";
            }
        ancho = w;
        alto = h;
        return null;
    }

    /** Clic derecho: lo abre o lo cierra. */
    void usar(Player p) {
        String fallo = mover(!abriendo);
        if (fallo != null)
            p.displayClientMessage(Component.literal(fallo).withStyle(ChatFormatting.RED), true);
        else if (p instanceof ServerPlayer sp && ancho >= 3 && alto >= 3)
            DefensaLogros.dar(sp, "porton");
    }

    /** Si es el que manda en un portón que está abierto o abriéndose. */
    public boolean abierto() {
        return abriendo && alto > 1;
    }

    /** Lo abre o lo cierra desde fuera (botón del pánico). Devuelve si se ha podido. */
    public boolean abrir(boolean abrir) {
        return level != null && !level.isClientSide && mover(abrir) == null;
    }

    @Nullable
    private String mover(boolean abrir) {
        if (abrir == abriendo)
            return null;
        String fallo = medir();
        if (fallo != null)
            return fallo;
        abriendo = abrir;
        avanceAntes = avance;
        level.playSound(null, celda(ancho / 2, alto / 2), DefensaRegistro.SON_PORTON.get(), SoundSource.BLOCKS, 1.5f, abrir ? 1f : 0.9f);
        poner();
        setChanged();
        sendData();
        return null;
    }

    /** Con señal de redstone en cualquiera de sus bloques se abre; al quitarla, se cierra. */
    void mirarRedstone() {
        boolean ahora = false;
        int w = 0;
        while (w < MAXIMO && esMio(celda(w, 0)))
            w++;
        for (int x = 0; x < w && !ahora; x++)
            for (int y = 0; y < MAXIMO && !ahora && esMio(celda(x, y)); y++)
                ahora = level.hasNeighborSignal(celda(x, y));
        // si todavía no está completo, lo vuelve a intentar cuando lo esté
        if (ahora == conRedstone || mover(ahora) != null)
            return;
        conRedstone = ahora;
        setChanged();
    }

    private boolean manda() {
        return !esMio(celda(-1, 0)) && !esMio(worldPosition.below());
    }

    void reiniciar() {
        abriendo = false;
        avance = avanceAntes = 0;
        ancho = alto = 0;
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        avanceAntes = avance;
        if (level == null)
            return;
        // de vez en cuando repasa la señal, por si el portón se ha terminado con ella ya puesta
        boolean repaso = !level.isClientSide && (level.getGameTime() + worldPosition.asLong()) % 20 == 0 && manda();
        if (repaso)
            mirarRedstone();
        if (alto < 2)
            return;
        int meta = abriendo ? total() : 0;
        if (avance == meta) {
            if (repaso)
                poner();
            return;
        }
        avance += abriendo ? 1 : -1;
        if (level.isClientSide)
            return;
        if (!abriendo)
            apartar();
        poner();
        if (avance == meta) {
            level.playSound(null, celda(ancho / 2, abriendo ? alto - 1 : 0), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.5f, abriendo ? 0.8f : 0.6f);
            sendData();
        }
        setChanged();
    }

    /** Pone cada fila como toca según por dónde va: las que ya están libres se pueden cruzar. */
    private void poner() {
        for (int y = 0; y < alto; y++) {
            // la fila de arriba no se mueve: las demás se guardan detrás
            Fase f = !abriendo && avance == 0 || y == alto - 1 ? Fase.CERRADO : avance >= (y + 0.7) * POR_FILA ? Fase.ABIERTO : Fase.MUEVE;
            for (int x = 0; x < ancho; x++) {
                BlockPos p = celda(x, y);
                BlockState st = level.getBlockState(p);
                if (st.getBlock() instanceof PortonBlock && st.getValue(PortonBlock.FASE) != f)
                    level.setBlock(p, st.setValue(PortonBlock.FASE, f), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
        }
    }

    /** Al bajar empuja a un lado a los que pille debajo, y a los monstruos además les hace daño. */
    private void apartar() {
        if (!(level instanceof ServerLevel server))
            return;
        Direction d = PortonBlock.ancho(getBlockState());
        double abajo = worldPosition.getY() + avance / (double) POR_FILA;
        BlockPos fin = celda(ancho - 1, 0);
        AABB hoja = new AABB(worldPosition.getX() + (d == Direction.SOUTH ? 0.25 : 0), abajo - 0.1, worldPosition.getZ() + (d == Direction.EAST ? 0.25 : 0),
                fin.getX() + (d == Direction.SOUTH ? 0.75 : 1), worldPosition.getY() + alto - 1, fin.getZ() + (d == Direction.EAST ? 0.75 : 1));
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, hoja, x -> x.isAlive() && !x.isSpectator())) {
            Vec3 c = worldPosition.getCenter(), v;
            if (d == Direction.EAST)
                v = new Vec3(0, 0, e.getZ() >= c.z ? 1 : -1);
            else
                v = new Vec3(e.getX() >= c.x ? 1 : -1, 0, 0);
            // lo saca del hueco de una vez: así nadie se queda atrapado dentro
            double sale = 0.27 + e.getBbWidth() / 2;
            double x = v.x != 0 ? c.x + v.x * sale : e.getX(), z = v.z != 0 ? c.z + v.z * sale : e.getZ();
            if (server.noCollision(e, e.getBoundingBox().move(x - e.getX(), 0, z - e.getZ())))
                e.teleportTo(x, e.getY(), z);
            if (e instanceof Enemy)
                Danos.golpear(server, e, 6, null);
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        PortonBlockEntity m = level == null ? null : PortonBlock.maestro(level, worldPosition);
        if (m == null)
            return false;
        tooltip.add(Component.literal("    Portón blindado").withStyle(ChatFormatting.WHITE));
        boolean quieto = m.avance == (m.abriendo ? m.total() : 0);
        tooltip.add(Component.literal(!quieto ? m.abriendo ? "    Abriéndose" : "    Cerrándose" : m.abriendo ? "    Abierto" : "    Cerrado")
                .withStyle(m.abriendo ? ChatFormatting.GREEN : ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Ancho", ancho);
        tag.putInt("Alto", alto);
        tag.putBoolean("Abriendo", abriendo);
        tag.putInt("Avance", avance);
        tag.putBoolean("Redstone", conRedstone);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        ancho = tag.getInt("Ancho");
        alto = tag.getInt("Alto");
        abriendo = tag.getBoolean("Abriendo");
        avance = tag.getInt("Avance");
        if (!clientPacket)
            avanceAntes = avance;
        conRedstone = tag.getBoolean("Redstone");
    }
}
