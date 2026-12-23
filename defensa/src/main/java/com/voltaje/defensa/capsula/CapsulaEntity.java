package com.voltaje.defensa.capsula;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** La cápsula por el aire. Cuando se queda quieta pita, comprueba que cabe y monta el búnker de abajo arriba. */
public class CapsulaEntity extends ThrowableProjectile {

    /** Cuánto lleva pitando (0: todavía rueda) o montando. Para que se vea en el juego de cada uno. */
    private static final EntityDataAccessor<Integer> CUENTA = SynchedEntityData.defineId(CapsulaEntity.class, EntityDataSerializers.INT);
    private static final int PITA = 30, POR_TICK = 7;

    @Nullable
    private BlockPos centro;
    private Direction puerta = Direction.NORTH;
    private int paso = -1;
    private final List<BlockState> antes = new ArrayList<>();
    public float giro, giroAntes;

    public CapsulaEntity(EntityType<? extends CapsulaEntity> type, Level level) {
        super(type, level);
    }

    public CapsulaEntity(Level level, LivingEntity quien) {
        super(DefensaRegistro.CAPSULA.get(), quien, level);
        puerta = quien.getDirection().getOpposite();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(CUENTA, 0);
    }

    public int cuenta() {
        return entityData.get(CUENTA);
    }

    @Override
    protected double getDefaultGravity() {
        return cuenta() > 0 ? 0 : 0.05;
    }

    @Override
    public void tick() {
        if (cuenta() == 0)
            super.tick();
        else
            baseTick();
        if (!(level() instanceof ServerLevel server)) {
            giroAntes = giro;
            giro += cuenta() > 0 ? 0 : (float) Math.min(40, getDeltaMovement().length() * 55);
            return;
        }
        // sin suelo donde caer, o rodando sin parar: vuelve a ser un objeto
        if (cuenta() == 0 && tickCount > 200) {
            devolver(server, null);
            return;
        }
        if (cuenta() == 0)
            return;
        setDeltaMovement(Vec3.ZERO);
        entityData.set(CUENTA, cuenta() + 1);
        if (paso < 0) {
            if (cuenta() % 8 == 2)
                server.playSound(null, getX(), getY(), getZ(), SoundEvents.NOTE_BLOCK_BIT.value(), SoundSource.PLAYERS, 1f, 1.2f + cuenta() * 0.02f);
            if (cuenta() >= PITA)
                empezar(server);
            return;
        }
        montar(server);
    }

    @Override
    protected void onHitBlock(BlockHitResult hit) {
        super.onHitBlock(hit);
        Vec3 v = getDeltaMovement();
        if (hit.getDirection() == Direction.UP && v.lengthSqr() < 0.06) {
            setDeltaMovement(Vec3.ZERO);
            if (!level().isClientSide) {
                centro = hit.getBlockPos().immutable();
                setPos(centro.getX() + 0.5, hit.getLocation().y, centro.getZ() + 0.5);
                entityData.set(CUENTA, 1);
            }
            return;
        }
        setDeltaMovement(switch (hit.getDirection().getAxis()) {
            case X -> new Vec3(-v.x * 0.35, v.y * 0.6, v.z * 0.6);
            case Y -> new Vec3(v.x * 0.55, -v.y * 0.35, v.z * 0.55);
            case Z -> new Vec3(v.x * 0.6, v.y * 0.6, -v.z * 0.35);
        });
        if (!level().isClientSide)
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.25f, 1.7f);
    }

    /** Por qué no cabe, o null si cabe. */
    @Nullable
    private static String fallo(ServerLevel server, List<PlanoBunker.Casilla> l) {
        for (PlanoBunker.Casilla c : l) {
            if (server.isOutsideBuildHeight(c.pos()))
                return "Demasiado alto o demasiado bajo";
            BlockState st = server.getBlockState(c.pos());
            if (st.hasBlockEntity() || st.getDestroySpeed(server, c.pos()) < 0 || st.getBlock().getExplosionResistance() >= 1200)
                return "No cabe: estorba " + st.getBlock().getName().getString();
        }
        return null;
    }

    private void empezar(ServerLevel server) {
        if (centro == null) {
            devolver(server, null);
            return;
        }
        // si cae sobre hierba alta o nieve, el suelo es el de debajo
        for (int i = 0; i < 2 && server.getBlockState(centro).canBeReplaced(); i++)
            centro = centro.below();
        String f = fallo(server, PlanoBunker.casillas(centro, puerta));
        if (f != null) {
            devolver(server, f);
            return;
        }
        paso = 0;
        server.playSound(null, getX(), getY(), getZ(), DefensaRegistro.SON_CAPSULA.get(), SoundSource.PLAYERS, 2f, 1f);
        // los enemigos salen despedidos; los demás se quedan dentro
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, PlanoBunker.volumen(centro), LivingEntity::isAlive)) {
            Vec3 fuera = e.position().subtract(centro.getCenter()).multiply(1, 0, 1);
            fuera = fuera.lengthSqr() < 0.01 ? new Vec3(1, 0, 0) : fuera.normalize();
            if (e instanceof Enemy) {
                Danos.golpear(server, e, 6, null);
                e.teleportTo(centro.getX() + 0.5 + fuera.x * 5.5, centro.getY() + 1.2, centro.getZ() + 0.5 + fuera.z * 5.5);
                e.setDeltaMovement(fuera.x * 0.8, 0.4, fuera.z * 0.8);
                e.hurtMarked = true;
            } else if (Math.max(Math.abs(e.getX() - centro.getX() - 0.5), Math.abs(e.getZ() - centro.getZ() - 0.5)) > 1.6)
                e.teleportTo(centro.getX() + 0.5, centro.getY() + 1.05, centro.getZ() + 0.5);
        }
    }

    private void montar(ServerLevel server) {
        List<PlanoBunker.Casilla> l = PlanoBunker.casillas(centro, puerta);
        if (paso == 0) {
            // primero lo apunta todo tal como está y vacía el hueco: así nada se cae ni suelta objetos
            antes.clear();
            for (PlanoBunker.Casilla c : l)
                antes.add(server.getBlockState(c.pos()));
            for (PlanoBunker.Casilla c : l)
                if (c.pos().getY() > centro.getY() && !server.getBlockState(c.pos()).isAir())
                    server.setBlock(c.pos(), net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }
        BlockPos consola = PlanoBunker.consola(centro, puerta);
        for (int i = 0; i < POR_TICK && paso < l.size(); paso++) {
            PlanoBunker.Casilla c = l.get(paso);
            if (c.estado().isAir())
                continue;
            i++;
            server.setBlock(c.pos(), c.estado(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
            if (c.pos().equals(consola) && server.getBlockEntity(consola) instanceof ConsolaBunkerBlockEntity b)
                b.recordar(antes);
            if (i % 3 == 0)
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.pos().getX() + 0.5, c.pos().getY() + 1, c.pos().getZ() + 0.5, 3, 0.4, 0.2, 0.4, 0.05);
        }
        if (cuenta() % 5 == 0)
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.PISTON_EXTEND, SoundSource.PLAYERS, 0.7f, 0.7f + server.random.nextFloat() * 0.3f);
        if (paso < l.size())
            return;
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_LAND, SoundSource.PLAYERS, 0.8f, 0.6f);
        ConsolaBunkerBlockEntity.desatascar(server, centro);
        if (getOwner() instanceof ServerPlayer p)
            DefensaLogros.dar(p, "capsula");
        discard();
    }

    private void devolver(ServerLevel server, @Nullable String motivo) {
        ItemEntity it = new ItemEntity(server, getX(), getY() + 0.2, getZ(), new ItemStack(DefensaItems.CAPSULA_BUNKER.get()));
        server.addFreshEntity(it);
        if (motivo != null && getOwner() instanceof Player p)
            p.displayClientMessage(Component.literal(motivo).withStyle(ChatFormatting.RED), true);
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 1f, 0.8f);
        discard();
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        tag.putInt("Cuenta", cuenta());
        tag.putInt("Paso", paso);
        tag.putInt("Puerta", puerta.get2DDataValue());
        if (centro != null)
            tag.putLong("Centro", centro.asLong());
        tag.put("Antes", ConsolaBunkerBlockEntity.guardar(antes));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        entityData.set(CUENTA, tag.getInt("Cuenta"));
        paso = tag.contains("Paso") ? tag.getInt("Paso") : -1;
        puerta = tag.contains("Puerta") ? Direction.from2DDataValue(tag.getInt("Puerta")) : Direction.NORTH;
        centro = tag.contains("Centro") ? BlockPos.of(tag.getLong("Centro")) : null;
        ConsolaBunkerBlockEntity.cargar(antes, tag.getList("Antes", Tag.TAG_COMPOUND), registryAccess());
    }
}
