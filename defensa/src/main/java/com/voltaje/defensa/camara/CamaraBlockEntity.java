package com.voltaje.defensa.camara;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.generador.BloqueConBE;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/** Una cámara: mueve la cabeza de lado a lado, y se le enciende la luz roja si ve a un enemigo. */
public class CamaraBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation {

    /** Hasta dónde detecta enemigos. */
    public static final int VISTA = 20;
    /** Las cámaras cargadas de cada mundo (también las del juego de cada jugador). */
    private static final Map<Level, Set<BlockPos>> CARGADAS = new WeakHashMap<>();

    private String nombre = "";
    private boolean alarma = false;
    private int reloj = 0;
    private float yaw, yawAntes, pitch, pitchAntes;
    private boolean colocada = false;
    /** Solo en el juego de quien la está mirando: hacia dónde la ha girado a mano (y hasta cuándo). */
    private float manoYaw, manoPitch;
    private int mano = 0;

    public CamaraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    /** Las cámaras a menos de {@code radio} bloques, las más cercanas primero. */
    public static List<CamaraBlockEntity> cerca(Level level, BlockPos pos, int radio) {
        List<CamaraBlockEntity> l = new ArrayList<>();
        for (BlockPos p : CARGADAS.getOrDefault(level, Collections.emptySet()))
            if (p.distSqr(pos) <= (double) radio * radio && level.isLoaded(p) && level.getBlockEntity(p) instanceof CamaraBlockEntity c)
                l.add(c);
        l.sort(java.util.Comparator.<CamaraBlockEntity>comparingDouble(c -> c.worldPosition.distSqr(pos)).thenComparingLong(c -> c.worldPosition.asLong()));
        return l;
    }

    @Override
    public void tick() {
        super.tick();
        if (level == null)
            return;
        if (reloj % 20 == 0)
            CARGADAS.computeIfAbsent(level, l -> new HashSet<>()).add(worldPosition);
        reloj++;
        if (level.isClientSide) {
            girar();
            return;
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 10) != 0)
            return;
        boolean ve = !level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(VISTA), e -> e instanceof Enemy && e.isAlive() && ve(e)).isEmpty();
        if (ve != alarma) {
            alarma = ve;
            BloqueConBE.activa(level, worldPosition, ve);
            sendData();
        }
    }

    private boolean ve(LivingEntity e) {
        Vec3 c = e.getBoundingBox().getCenter(), o = objetivo();
        return o.distanceToSqr(c) < VISTA * VISTA && c.subtract(o).normalize().dot(Vec3.atLowerCornerOf(cara().getNormal())) > -0.15
                && level.clip(new ClipContext(o, c, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, CollisionContext.empty())).getType() == HitResult.Type.MISS;
    }

    // ------------------------------------------------------------------ hacia dónde mira

    private Direction cara() {
        return getBlockState().getValue(CamaraBlock.FACING);
    }

    /** El eje sobre el que gira la cabeza. */
    public Vec3 eje() {
        Direction d = cara();
        Vec3 c = Vec3.atLowerCornerOf(worldPosition).add(0.5, 0.5, 0.5);
        return d.getAxis().isVertical() ? c.add(0, d == Direction.DOWN ? -0.02 : 0.1, 0) : c;
    }

    /** El centro de la lente, sin contar el giro (para saber qué ve). */
    private Vec3 objetivo() {
        Direction d = cara();
        return eje().add(d.getStepX() * 0.45, d.getStepY() * 0.2, d.getStepZ() * 0.45);
    }

    /** Hacia dónde miraría sin moverla. */
    public float baseYaw() {
        return cara().getAxis().isVertical() ? 0 : cara().toYRot();
    }

    public float basePitch() {
        return cara() == Direction.UP ? 5 : 22;
    }

    /** Cuánto se puede girar hacia cada lado: en el techo y en el suelo, todo. */
    public float maxGiro() {
        return cara().getAxis().isVertical() ? 100_000 : 80;
    }

    private void girar() {
        float quiereYaw, quierePitch;
        if (mano > 0) {
            mano--;
            quiereYaw = manoYaw;
            quierePitch = manoPitch;
        } else {
            quiereYaw = baseYaw() + (cara().getAxis().isVertical() ? reloj * 0.6f % 360 : 38 * Mth.clamp(Mth.sin(reloj * 0.02f) * 1.4f, -1, 1));
            quierePitch = basePitch();
        }
        if (!colocada) {
            colocada = true;
            yaw = yawAntes = quiereYaw;
            pitch = pitchAntes = quierePitch;
        }
        yawAntes = yaw;
        pitchAntes = pitch;
        yaw += Mth.clamp(Mth.wrapDegrees(quiereYaw - yaw), -14, 14);
        pitch += Mth.clamp(quierePitch - pitch, -10, 10);
    }

    /** Quien la mira desde el monitor la gira a mano. */
    public void aMano(float y, float p) {
        manoYaw = baseYaw() + Mth.clamp(cara().getAxis().isVertical() ? y - baseYaw() : Mth.wrapDegrees(y - baseYaw()), -maxGiro(), maxGiro());
        manoPitch = Mth.clamp(p, -40, 80);
        mano = 40;
    }

    public float getYaw(float pt) {
        return Mth.rotLerp(pt, yawAntes, yaw);
    }

    public float getPitch(float pt) {
        return Mth.lerp(pt, pitchAntes, pitch);
    }

    // ------------------------------------------------------------------ datos

    public String getNombre() {
        return nombre.isEmpty() ? "Cámara (" + worldPosition.getX() + ", " + worldPosition.getZ() + ")" : nombre;
    }

    public void setNombre(String n) {
        nombre = n;
        setChanged();
        sendData();
    }

    public boolean enAlarma() {
        return alarma;
    }

    @Override
    public void invalidate() {
        super.invalidate();
        Set<BlockPos> s = level == null ? null : CARGADAS.get(level);
        if (s != null)
            s.remove(worldPosition);
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    " + getNombre()).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal(alarma ? "    ¡Ve a un enemigo!" : "    Todo tranquilo").withStyle(alarma ? ChatFormatting.RED : ChatFormatting.GREEN));
        tooltip.add(Component.literal("    Se mira desde un monitor a menos de " + MonitorBlockEntity.RADIO + " bloques").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putString("Nombre", nombre);
        if (clientPacket)
            tag.putBoolean("Alarma", alarma);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        nombre = tag.getString("Nombre");
        if (clientPacket)
            alarma = tag.getBoolean("Alarma");
    }
}
