package com.voltaje.defensa.puente;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaBlocks;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;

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
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** Solo trabaja el de la esquina de la bisagra: mide el rectángulo y lo levanta o lo baja. */
public class PuenteBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    public static final int ANCHO = 5, LARGO = 8;
    /** Ticks que tarda en subir o bajar. */
    private static final int TARDA = 34;

    private int ancho = 0, largo = 0;
    private boolean subiendo = false;
    private int avance = 0, avanceAntes = 0;
    private boolean conRedstone = false;

    public PuenteBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    /** Si se está moviendo o está levantado (y hay que dibujarlo aparte). */
    public boolean dibujar() {
        return largo > 1 && (avance > 0 || subiendo);
    }

    public int getAncho() {
        return ancho;
    }

    public int getLargo() {
        return largo;
    }

    /** De 0 (tumbado) a 1 (de pie): arranca y frena con suavidad. */
    public float alzado(float pt) {
        float x = Mth.clamp((avanceAntes + (avance - avanceAntes) * pt) / TARDA, 0, 1);
        return x * x * (3 - 2 * x);
    }

    /** Si es el que manda en un puente que está bajado del todo o bajando. */
    public boolean bajado() {
        return !subiendo && manda() && medir() == null;
    }

    private Direction frente() {
        return getBlockState().getValue(PuenteBlock.FACING);
    }

    private BlockPos celda(int columna, int fila) {
        return worldPosition.relative(frente().getClockWise(), columna).relative(frente(), fila);
    }

    private boolean esMio(BlockPos p) {
        return getBlockState().getBlock() instanceof PuenteBlock b && b.mismo(getBlockState(), level.getBlockState(p));
    }

    private boolean manda() {
        return !esMio(celda(-1, 0)) && !esMio(celda(0, -1));
    }

    @Nullable
    private String medir() {
        int w = 1, l = 1;
        while (w <= ANCHO && esMio(celda(w, 0)))
            w++;
        while (l <= LARGO && esMio(celda(0, l)))
            l++;
        if (w > ANCHO || l > LARGO)
            return "El puente es demasiado grande: como mucho, " + ANCHO + " de ancho y " + LARGO + " de largo";
        if (l < 2)
            return "El puente tiene que tener al menos 2 bloques de largo";
        for (int x = -1; x <= w; x++)
            for (int z = -1; z <= l; z++) {
                boolean dentro = x >= 0 && x < w && z >= 0 && z < l;
                if (esMio(celda(x, z)) != dentro)
                    return "El puente tiene que ser un rectángulo completo";
            }
        ancho = w;
        largo = l;
        return null;
    }

    void usar(Player p) {
        String fallo = mover(!subiendo);
        if (fallo != null)
            p.displayClientMessage(Component.literal(fallo).withStyle(ChatFormatting.RED), true);
        else if (p instanceof ServerPlayer sp && subiendo && largo >= 4)
            DefensaLogros.dar(sp, "puente");
    }

    /** Lo levanta o lo baja desde fuera (botón del pánico). Devuelve si se ha podido. */
    public boolean alzar(boolean subir) {
        return level != null && !level.isClientSide && mover(subir) == null;
    }

    @Nullable
    private String mover(boolean subir) {
        if (subir == subiendo)
            return null;
        String fallo = medir();
        if (fallo != null)
            return fallo;
        // encima de la bisagra tiene que caber la hoja puesta de pie
        if (subir)
            for (int x = 0; x < ancho; x++)
                for (int y = 1; y < largo; y++) {
                    BlockState st = level.getBlockState(celda(x, 0).above(y));
                    if (!st.canBeReplaced() && !(st.getBlock() instanceof HojaPuenteBlock))
                        return "No cabe: encima de la primera fila tiene que haber " + (largo - 1) + " bloques de alto libres";
                }
        subiendo = subir;
        avanceAntes = avance;
        level.playSound(null, celda(ancho / 2, largo / 2), DefensaRegistro.SON_PUENTE.get(), SoundSource.BLOCKS, 1.6f, subir ? 1f : 0.88f);
        if (subir) {
            lanzar();
            for (int x = 0; x < ancho; x++)
                for (int z = 0; z < largo; z++)
                    alzada(celda(x, z), true);
        } else
            hojas(false);
        setChanged();
        sendData();
        return null;
    }

    private void alzada(BlockPos p, boolean si) {
        BlockState st = level.getBlockState(p);
        if (st.getBlock() instanceof PuenteBlock && st.getValue(PuenteBlock.ALZADO) != si)
            level.setBlock(p, st.setValue(PuenteBlock.ALZADO, si), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
    }

    /** Pone o quita la pared invisible de la hoja levantada. */
    private void hojas(boolean poner) {
        BlockState hoja = DefensaBlocks.HOJA_PUENTE.getDefaultState().setValue(PuenteBlock.FACING, frente());
        for (int x = 0; x < ancho; x++)
            for (int y = 1; y < largo; y++) {
                BlockPos p = celda(x, 0).above(y);
                BlockState st = level.getBlockState(p);
                if (poner && st.canBeReplaced())
                    level.setBlock(p, hoja, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
                else if (!poner && st.getBlock() instanceof HojaPuenteBlock)
                    level.setBlock(p, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            }
    }

    private AABB tablero() {
        return AABB.encapsulatingFullBlocks(celda(0, 0), celda(ancho - 1, largo - 1));
    }

    /** Al subir, los enemigos que estén encima salen volando hacia fuera y los demás resbalan hacia dentro. */
    private void lanzar() {
        if (!(level instanceof ServerLevel server))
            return;
        Vec3 d = Vec3.atLowerCornerOf(frente().getNormal());
        for (Entity e : server.getEntities((Entity) null, tablero().expandTowards(0, 1.5, 0), x -> x.isAlive() && !x.isSpectator() && !x.isPassenger())) {
            double lejos = e.position().subtract(worldPosition.getCenter()).dot(d) + 0.5;
            if (e instanceof Enemy && e instanceof LivingEntity l) {
                Danos.golpear(server, l, 4, null);
                e.setDeltaMovement(d.x * 0.9, 0.55 + lejos * 0.05, d.z * 0.9);
            } else {
                double v = 0.12 + lejos * 0.11;
                e.setDeltaMovement(-d.x * v, 0.42, -d.z * v);
            }
            e.hurtMarked = true;
        }
    }

    /** Al caer aplasta a los enemigos que pille debajo. */
    private void aplastar(ServerLevel server) {
        AABB t = tablero();
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, t.expandTowards(0, 0.8, 0), x -> x.isAlive() && !x.isSpectator())) {
            if (e instanceof Enemy)
                Danos.golpear(server, e, 14, null);
            // a los que pille en medio los deja encima
            if (e.getY() < worldPosition.getY() + 1 && e.getY() > worldPosition.getY() - 0.5 && server.noCollision(e, e.getBoundingBox().move(0, worldPosition.getY() + 1.02 - e.getY(), 0)))
                e.teleportTo(e.getX(), worldPosition.getY() + 1.02, e.getZ());
        }
        Vec3 c = celda(ancho / 2, largo - 1).getCenter();
        server.sendParticles(net.minecraft.core.particles.ParticleTypes.CLOUD, c.x, c.y + 0.3, c.z, 14, 0.8, 0.1, 0.8, 0.04);
    }

    /** Con señal de redstone en cualquiera de sus bloques se levanta; al quitarla, baja. */
    void mirarRedstone() {
        int w = 0;
        while (w < ANCHO && esMio(celda(w, 0)))
            w++;
        boolean ahora = false;
        for (int x = 0; x < w && !ahora; x++)
            for (int z = 0; z < LARGO && !ahora && esMio(celda(x, z)); z++)
                ahora = level.hasNeighborSignal(celda(x, z));
        if (ahora == conRedstone || mover(ahora) != null)
            return;
        conRedstone = ahora;
        setChanged();
    }

    void reiniciar() {
        subiendo = false;
        avance = avanceAntes = 0;
        ancho = largo = 0;
        setChanged();
        sendData();
    }

    @Override
    public void tick() {
        super.tick();
        avanceAntes = avance;
        if (level == null)
            return;
        if (!level.isClientSide && (level.getGameTime() + worldPosition.asLong()) % 20 == 0 && manda())
            mirarRedstone();
        if (largo < 2)
            return;
        int meta = subiendo ? TARDA : 0;
        if (avance == meta)
            return;
        avance += subiendo ? 1 : -1;
        if (!(level instanceof ServerLevel server))
            return;
        if (avance == TARDA * 2 / 3 && subiendo)
            hojas(true);
        if (avance == meta) {
            level.playSound(null, celda(ancho / 2, subiendo ? 0 : largo - 1), SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 0.7f, subiendo ? 0.8f : 0.55f);
            if (!subiendo) {
                aplastar(server);
                for (int x = 0; x < ancho; x++)
                    for (int z = 0; z < largo; z++)
                        alzada(celda(x, z), false);
            } else
                hojas(true);
            sendData();
        }
        setChanged();
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        PuenteBlockEntity m = level == null ? null : PuenteBlock.maestro(level, worldPosition);
        if (m == null)
            return false;
        tooltip.add(Component.literal("    Puente levadizo").withStyle(ChatFormatting.WHITE));
        boolean quieto = m.avance == (m.subiendo ? TARDA : 0);
        tooltip.add(Component.literal(!quieto ? m.subiendo ? "    Subiendo" : "    Bajando" : m.subiendo ? "    Levantado" : "    Bajado")
                .withStyle(m.subiendo ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Ancho", ancho);
        tag.putInt("Largo", largo);
        tag.putBoolean("Subiendo", subiendo);
        tag.putInt("Avance", avance);
        tag.putBoolean("Redstone", conRedstone);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        ancho = tag.getInt("Ancho");
        largo = tag.getInt("Largo");
        subiendo = tag.getBoolean("Subiendo");
        avance = tag.getInt("Avance");
        if (!clientPacket)
            avanceAntes = avance;
        conRedstone = tag.getBoolean("Redstone");
    }
}
