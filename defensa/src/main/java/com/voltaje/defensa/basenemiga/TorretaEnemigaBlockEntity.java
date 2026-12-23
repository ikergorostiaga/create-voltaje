package com.voltaje.defensa.basenemiga;

import java.util.Comparator;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.camuflaje.Camuflaje;
import com.voltaje.defensa.cuartel.SoldadoEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/** Apunta un segundo (se ve el punto rojo) y dispara. Se rompe a tiros y con explosiones. No gasta energía: lleva su propia pila. */
public class TorretaEnemigaBlockEntity extends SmartBlockEntity {

    private static final double ALCANCE = 24;
    private static final float DANO = 5, VIDA = 60;
    private static final int APUNTA = 20, DESCANSA = 16;

    /** Las que están cargadas en el servidor, para encontrarlas sin recorrer bloques. */
    private static final Set<TorretaEnemigaBlockEntity> CARGADAS = ConcurrentHashMap.newKeySet();

    private float vida = VIDA;
    private int objetivo = -1, apuntando = 0, tiros = 0, reloj = 0;
    @Nullable
    private UUID dueno;
    /** Solo en el cliente: hacia dónde mira y cuándo ha disparado. */
    public float giro, giroAntes, sube, subeAntes;
    private int tiroEn = -100;

    public TorretaEnemigaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    public static List<TorretaEnemigaBlockEntity> cerca(Level level, Vec3 c, double radio) {
        return CARGADAS.stream().filter(t -> !t.isRemoved() && t.level == level && t.pivote().distanceToSqr(c) < radio * radio).toList();
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide)
            CARGADAS.add(this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        CARGADAS.remove(this);
    }

    public boolean tuya() {
        return getBlockState().getValue(BloqueConBE.ACTIVA);
    }

    void cambiarDeBando(@Nullable UUID quien) {
        dueno = quien;
        vida = VIDA;
        objetivo = -1;
        apuntando = 0;
        BloqueConBE.activa(level, worldPosition, true);
        setChanged();
        sendData();
    }

    /** De donde sale el láser. */
    public Vec3 pivote() {
        return Vec3.atLowerCornerOf(worldPosition).add(0.5, 0.95, 0.5);
    }

    @Nullable
    public Entity getObjetivo() {
        return objetivo < 0 || level == null ? null : level.getEntity(objetivo);
    }

    /** De 0 a 1: lo que le falta para disparar. */
    public float carga(float pt) {
        return objetivo < 0 ? 0 : Math.min(1, (apuntando + pt) / APUNTA);
    }

    public float edadTiro(float pt) {
        return reloj - tiroEn + pt;
    }

    private boolean vale(LivingEntity e) {
        if (!e.isAlive() || e.position().distanceToSqr(pivote()) > ALCANCE * ALCANCE)
            return false;
        if (tuya())
            return e instanceof Enemy && !(e instanceof NeutralMob n && !n.isAngry()) && seVe(e);
        return (e instanceof Player p ? !p.isCreative() && !p.isSpectator() && !Camuflaje.oculto(p) : e instanceof SoldadoEntity) && seVe(e);
    }

    private boolean seVe(LivingEntity e) {
        Vec3 a = pivote(), b = e.getBoundingBox().getCenter();
        // empieza fuera de su propio bloque
        a = a.add(b.subtract(a).normalize().scale(0.8));
        return level.clip(new ClipContext(a, b, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, e)).getType() == HitResult.Type.MISS;
    }

    @Override
    public void tick() {
        super.tick();
        reloj++;
        if (!(level instanceof ServerLevel server)) {
            girar();
            return;
        }
        LivingEntity e = getObjetivo() instanceof LivingEntity x && vale(x) ? x : null;
        if (e == null) {
            if (reloj % 10 != 0 && objetivo < 0)
                return;
            LivingEntity nuevo = server.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(ALCANCE), this::vale).stream()
                    .min(Comparator.comparingDouble(x -> x.distanceToSqr(pivote()))).orElse(null);
            int id = nuevo == null ? -1 : nuevo.getId();
            if (id != objetivo) {
                objetivo = id;
                apuntando = 0;
                sendData();
            }
            return;
        }
        if (++apuntando < APUNTA)
            return;
        apuntando = -DESCANSA;
        tiros++;
        if (tuya())
            Danos.golpear(server, e, DANO, dueno);
        else {
            e.invulnerableTime = 0;
            e.hurt(Danos.torreta(server), DANO);
        }
        Vec3 c = e.getBoundingBox().getCenter();
        server.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 6, 0.15, 0.2, 0.15, 0.2);
        server.playSound(null, worldPosition, DefensaRegistro.SON_TORRETA_ENEMIGA.get(), SoundSource.HOSTILE, 1f, 0.95f + server.random.nextFloat() * 0.1f);
        sendData();
    }

    /** Un balazo o una explosión. */
    public void golpe(ServerLevel server, float dano) {
        if (tuya())
            return;
        vida -= dano;
        Vec3 c = pivote();
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y, c.z, 8, 0.25, 0.2, 0.25, 0.2);
        server.playSound(null, worldPosition, SoundEvents.IRON_GOLEM_HURT, SoundSource.BLOCKS, 0.8f, 1.5f);
        setChanged();
        if (vida > 0)
            return;
        Danos.efectoExplosion(server, c, 1.3f);
        server.destroyBlock(worldPosition, false);
        net.minecraft.world.level.block.Block.popResource(server, worldPosition, new net.minecraft.world.item.ItemStack(com.voltaje.defensa.DefensaItems.CHATARRA_ASEDIO.get(), 2));
    }

    /** Lo que ve cada jugador: gira hacia su objetivo; sin nada, barre despacio de un lado a otro. */
    private void girar() {
        giroAntes = giro;
        subeAntes = sube;
        if (objetivo >= 0)
            apuntando++;
        float g, s = 0;
        if (getObjetivo() instanceof LivingEntity e) {
            Vec3 d = e.getBoundingBox().getCenter().subtract(pivote());
            g = (float) Math.toDegrees(Math.atan2(d.x, d.z));
            s = (float) Math.toDegrees(Math.atan2(d.y, d.horizontalDistance()));
        } else
            g = giro + 1.2f;
        giro = net.minecraft.util.Mth.approachDegrees(giro, g, 14);
        sube = net.minecraft.util.Mth.approach(sube, s, 8);
        // al dar la vuelta entera, que no se note el salto
        if (Math.abs(giro - giroAntes) > 180)
            giroAntes += giro > giroAntes ? 360 : -360;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putFloat("Vida", vida);
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
        if (clientPacket) {
            tag.putInt("Objetivo", objetivo);
            tag.putInt("Apuntando", apuntando);
            tag.putInt("Tiros", tiros);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        vida = tag.contains("Vida") ? tag.getFloat("Vida") : VIDA;
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
        if (!clientPacket)
            return;
        objetivo = tag.getInt("Objetivo");
        apuntando = tag.getInt("Apuntando");
        if (tag.getInt("Tiros") != tiros) {
            tiros = tag.getInt("Tiros");
            tiroEn = reloj;
        }
    }
}
