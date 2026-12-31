package com.voltaje.feria.gente;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.feria.choque.AutoChoqueEntity;
import com.voltaje.feria.choque.ChoqueBlockEntity;
import com.voltaje.feria.noria.CabinaEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.FloatGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;

/**
 * Un visitante del parque: llega a la taquilla, paga su entrada, va de una atracción a otra, y se marcha más o menos contento. Los pilotos de la
 * feria, que llenan los coches de choque, son lo mismo pero solo están mientras dura la ronda.
 */
public class VisitanteEntity extends PathfinderMob {

    public static final int CARAS = 10;
    /** Lo que va haciendo. */
    private static final int LLEGA = 0, ELIGE = 1, VA = 2, ESPERA = 3, MONTA = 4, SE_VA = 5, PILOTO = 6;
    /** El bocadillo que lleva encima de la cabeza. */
    public static final int NADA = 0, CONTENTO = 1, ENCANTADO = 2, MAREADO = 3, CARO = 4, ABURRIDO = 5, HAMBRE = 6;

    private static final EntityDataAccessor<Integer> CARA = SynchedEntityData.defineId(VisitanteEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> HUMOR = SynchedEntityData.defineId(VisitanteEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> PEQUE = SynchedEntityData.defineId(VisitanteEntity.class, EntityDataSerializers.BOOLEAN);

    private static final String[] FRASES = { "¿Dónde está la montaña rusa?", "¡Otra vez, otra vez!", "Huele a algodón de azúcar", "Me he gastado las esmeraldas de la semana", "Desde la noria se ve mi casa",
            "Yo no me mareo nunca. Casi nunca", "El del coche rojo va a por mí", "¡Este sitio es una pasada!" };

    @Nullable
    private BlockPos taquilla, meta;
    private int hace = LLEGA, tiempo = 0, humorQueda = 0, vistas = 0, quiere = 3;
    private float nota = 5;
    private final List<Atraccion.Clase> probadas = new ArrayList<>();
    private boolean pagado = false;

    public VisitanteEntity(EntityType<? extends VisitanteEntity> t, Level l) {
        super(t, l);
        setPathfindingMalus(PathType.DANGER_OTHER, 8);
        if (!l.isClientSide) {
            entityData.set(CARA, random.nextInt(CARAS));
            entityData.set(PEQUE, random.nextInt(3) == 0);
            quiere = 2 + random.nextInt(4);
        }
    }

    public static AttributeSupplier.Builder atributos() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, 0.32).add(Attributes.FOLLOW_RANGE, 72).add(Attributes.STEP_HEIGHT, 1);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        super.defineSynchedData(b);
        b.define(CARA, 0);
        b.define(HUMOR, 0);
        b.define(PEQUE, false);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(0, new FloatGoal(this));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 6, 0.01f));
        goalSelector.addGoal(8, new RandomLookAroundGoal(this));
    }

    public int cara() {
        return entityData.get(CARA);
    }

    public int humor() {
        return entityData.get(HUMOR);
    }

    /** Los niños miden menos. */
    public boolean peque() {
        return entityData.get(PEQUE);
    }

    @Override
    public float getAgeScale() {
        return peque() ? 0.72f : 1;
    }

    public void de(BlockPos taquilla) {
        this.taquilla = taquilla;
    }

    /** Uno de los que llenan los coches de choque. */
    public void piloto() {
        hace = PILOTO;
        tiempo = 0;
    }

    private void poner(int humor, int ticks) {
        entityData.set(HUMOR, humor);
        humorQueda = ticks;
    }

    @Nullable
    private TaquillaBlockEntity taquilla() {
        return taquilla != null && level().isLoaded(taquilla) && level().getBlockEntity(taquilla) instanceof TaquillaBlockEntity t ? t : null;
    }

    @Nullable
    private Atraccion meta() {
        return meta != null && level().isLoaded(meta) && level().getBlockEntity(meta) instanceof Atraccion a ? a : null;
    }

    // ------------------------------------------------------------------ el día en el parque

    @Override
    protected void customServerAiStep() {
        super.customServerAiStep();
        if (humorQueda > 0 && --humorQueda == 0)
            entityData.set(HUMOR, NADA);
        tiempo++;
        if (humor() == MAREADO && tickCount % 6 == 0 && level() instanceof ServerLevel l)
            l.sendParticles(ParticleTypes.ITEM_SLIME, getX() + getLookAngle().x * 0.4, getEyeY() - 0.2, getZ() + getLookAngle().z * 0.4, 1, 0.05, 0.05, 0.05, 0.02);
        switch (hace) {
            case LLEGA -> {
                TaquillaBlockEntity t = taquilla();
                if (t == null || !t.abierta() && tiempo > 60 || tiempo > 1200) {
                    irse();
                    return;
                }
                if (andar(t.cola(), 2.2) && t.abierta()) {
                    pagado = t.cobrar(this);
                    if (!pagado) {
                        poner(CARO, 100);
                        t.opinar(1.5f, "«¡Qué caro! Me voy»");
                        irse();
                        return;
                    }
                    pasar(ELIGE);
                }
            }
            case ELIGE -> {
                if (tiempo < 20 || tiempo % 20 != 0)
                    return;
                TaquillaBlockEntity t = taquilla();
                if (t == null || vistas >= quiere) {
                    acabar();
                    return;
                }
                Atraccion a = elegir(t);
                if (a == null) {
                    if (tiempo > 300) {
                        if (vistas == 0) {
                            nota = 1;
                            poner(ABURRIDO, 100);
                        }
                        acabar();
                    }
                    return;
                }
                meta = ((BlockEntity) a).getBlockPos();
                pasar(VA);
            }
            case VA -> {
                Atraccion a = meta();
                if (a == null || !a.funciona() || tiempo > 1200)
                    pasar(ELIGE);
                else if (andar(a.cola(), 2.4))
                    pasar(ESPERA);
            }
            case ESPERA -> {
                Atraccion a = meta();
                if (a == null || !a.funciona() || tiempo > 1600) {
                    if (tiempo > 1600) {
                        nota -= 1;
                        poner(ABURRIDO, 80);
                    }
                    pasar(ELIGE);
                    return;
                }
                if (tiempo % 10 == 0 && a.subir(this)) {
                    getNavigation().stop();
                    pasar(MONTA);
                }
            }
            case MONTA -> montado();
            case SE_VA -> {
                if (tiempo % 40 == 1) {
                    Vec3 d = position().subtract(taquilla == null ? position().add(1, 0, 0) : taquilla.getCenter()).multiply(1, 0, 1).normalize().scale(18);
                    getNavigation().moveTo(getX() + d.x, getY(), getZ() + d.z, 1);
                }
                if (tiempo > 400 || tiempo > 160 && level().getNearestPlayer(this, 14) == null)
                    discard();
            }
            case PILOTO -> {
                if (!isPassenger() && tiempo > 10 || getVehicle() instanceof AutoChoqueEntity a && a.queda() <= 0 && tiempo > 30) {
                    stopRiding();
                    poof();
                }
            }
            default -> {
            }
        }
    }

    private void montado() {
        Atraccion a = meta();
        if (getVehicle() instanceof CabinaEntity c) {
            // una vuelta entera, y abajo se baja
            if (tiempo > 500 && c.abajo()) {
                stopRiding();
                probada(a, a == null ? 5 : a.gusta(), 0);
            }
        } else if (getVehicle() instanceof AutoChoqueEntity) {
            if (a instanceof ChoqueBlockEntity ch && tiempo % 10 == 0)
                ch.esperando();
            if (tiempo > 5000)
                stopRiding();
        } else if (!isPassenger()) {
            if (a == null || tiempo > a.dura())
                probada(a, a == null ? 4 : a.gusta(), 0);
        } else if (tiempo > 5000) {
            stopRiding();
            pasar(ELIGE);
        }
    }

    /** Ha acabado de probar una atracción: esto es lo que le ha parecido. */
    public void probada(@Nullable Atraccion a, float gusta, float mareo) {
        if (hace == PILOTO)
            return;
        stopRiding();
        vistas++;
        if (a != null) {
            if (probadas.contains(a.clase()))
                gusta *= 0.75f;
            probadas.add(a.clase());
        }
        boolean mal = mareo > 4 && random.nextFloat() * 10 < mareo;
        if (mal)
            gusta -= 2;
        nota = vistas == 1 ? gusta : nota * 0.6f + gusta * 0.4f;
        poner(mal ? MAREADO : gusta > 7 ? ENCANTADO : gusta > 4 ? CONTENTO : ABURRIDO, mal ? 160 : 100);
        TaquillaBlockEntity t = taquilla();
        if (t != null && a != null)
            t.opinar(gusta / 2, mal ? "«Creo que voy a vomitar» (" + a.clase().nombre + ")" : gusta > 7 ? "«¡Qué pasada!» (" + a.clase().nombre + ")" : gusta > 4 ? "«Está bien» (" + a.clase().nombre + ")" : "«Un poco sosa» (" + a.clase().nombre + ")");
        if (a != null && a.clase() == Atraccion.Clase.PUESTO) {
            setItemSlot(EquipmentSlot.MAINHAND, new ItemStack(FeriaItems.ALGODON.get()));
            if (t != null)
                t.vender(1);
        }
        else if (random.nextInt(5) == 0) {
            ItemStack g = new ItemStack(FeriaItems.GLOBO.get());
            g.set(FeriaRegistro.COLOR.get(), random.nextInt(16));
            setItemSlot(EquipmentSlot.OFFHAND, g);
        }
        pasar(ELIGE);
    }

    public void finRonda(ChoqueBlockEntity a, int puntos) {
        if (hace == PILOTO)
            return;
        probada(a, Math.min(10, a.gusta() + puntos * 0.15f), 0);
    }

    @Nullable
    private Atraccion elegir(TaquillaBlockEntity t) {
        List<Atraccion> hay = new ArrayList<>(t.atracciones());
        hay.removeIf(a -> !a.funciona());
        if (hay.isEmpty())
            return null;
        // lo que más gusta, y mejor si todavía no lo ha probado
        Atraccion mejor = null;
        float vale = -1;
        for (Atraccion a : hay) {
            float v = a.gusta() * (0.4f + random.nextFloat()) * (probadas.contains(a.clase()) ? 0.25f : 1);
            if (v > vale) {
                vale = v;
                mejor = a;
            }
        }
        return mejor;
    }

    private void acabar() {
        TaquillaBlockEntity t = taquilla();
        if (t != null && pagado)
            t.despedir(nota);
        if (nota > 6)
            poner(ENCANTADO, 100);
        irse();
    }

    private void irse() {
        pasar(SE_VA);
    }

    private void pasar(int que) {
        hace = que;
        tiempo = 0;
    }

    /** Camina hasta ahí. Dice si ya ha llegado. */
    private boolean andar(Vec3 a, double cerca) {
        if (distanceToSqr(a) < cerca * cerca) {
            getNavigation().stop();
            return true;
        }
        if (tiempo % 20 == 1 || getNavigation().isDone() && tiempo % 5 == 0)
            getNavigation().moveTo(a.x, a.y, a.z, 1);
        // si no encuentra por dónde, no se queda ahí para siempre
        if (tiempo > 500 && getNavigation().isDone()) {
            BlockPos p = BlockPos.containing(a);
            teleportTo(a.x, level().getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ()) <= p.getY() + 1 ? a.y : getY(), a.z);
        }
        return false;
    }

    private void poof() {
        if (level() instanceof ServerLevel l)
            l.sendParticles(ParticleTypes.POOF, getX(), getY(0.5), getZ(), 12, 0.3, 0.5, 0.3, 0.02);
        discard();
    }

    // ------------------------------------------------------------------ lo demás

    @Override
    protected InteractionResult mobInteract(Player p, InteractionHand mano) {
        if (mano != InteractionHand.MAIN_HAND)
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            String s = switch (humor()) {
                case MAREADO -> "Creo que me voy a sentar un rato...";
                case CARO -> "¡Con lo que cuesta la entrada me compro una mina!";
                case ABURRIDO -> "Aquí falta algo que dé más miedo";
                default -> FRASES[Mth.abs(getUUID().hashCode() + tickCount / 100) % FRASES.length];
            };
            p.displayClientMessage(Component.literal("«" + s + "»"), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    protected Component getTypeName() {
        return Component.literal(hace == PILOTO ? "Piloto de la feria" : "Visitante");
    }

    @Override
    public boolean hurt(DamageSource d, float n) {
        boolean si = super.hurt(d, n);
        if (si && isAlive() && hace != PILOTO && d.getEntity() instanceof Player) {
            stopRiding();
            nota = 0;
            irse();
        }
        return si;
    }

    @Override
    @Nullable
    protected SoundEvent getHurtSound(DamageSource d) {
        return SoundEvents.VILLAGER_HURT;
    }

    @Override
    @Nullable
    protected SoundEvent getDeathSound() {
        return SoundEvents.VILLAGER_DEATH;
    }

    @Override
    public boolean removeWhenFarAway(double d) {
        return true;
    }

    @Override
    protected boolean shouldDropLoot() {
        return false;
    }
}
