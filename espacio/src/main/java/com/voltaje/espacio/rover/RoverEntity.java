package com.voltaje.espacio.rover;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.clima.Ambiente;
import com.voltaje.accion.Acelerable;
import com.voltaje.vehiculo.Mejorable;
import com.voltaje.vehiculo.Turbo;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.gravedad.Gravedad;
import com.voltaje.espacio.luna.Luna;
import com.voltaje.espacio.oxigeno.BombonaItem;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El rover lunar: seis ruedas que se adaptan al terreno, dos plazas en una cabina con aire, maletero y un panel solar en el techo.
 * Lo mueve el juego del que conduce, y la batería y el aire los lleva el servidor.
 */
public class RoverEntity extends Entity implements Acelerable, IEnergyStorage, Mejorable {

    public static final int CAPACIDAD = 400_000;
    /** Los segundos de aire de una persona que caben. */
    public static final int AIRE = 1_800;
    private static final int GASTO = 40, SOL = 20;
    /** Lo más deprisa que va, en bloques por tick, y lo que salta. */
    private static final float VELOCIDAD = 0.4f, SALTO = 0.36f;
    /** Dónde toca el suelo cada rueda, desde el centro: de lado y hacia delante. */
    public static final float[][] RUEDAS = { { -1.075f, -1.06f }, { 1.075f, -1.06f }, { -1.075f, 0 }, { 1.075f, 0 }, { -1.075f, 1.06f }, { 1.075f, 1.06f } };

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(RoverEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MEJORAS = SynchedEntityData.defineId(RoverEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OXIGENO = SynchedEntityData.defineId(RoverEntity.class, EntityDataSerializers.INT);

    private final SimpleContainer maletero = new SimpleContainer(27);
    private final Turbo turbo = new Turbo();
    private float velocidad = 0;
    /** Lo que ha girado en este tick, para que giren con él los que van dentro. */
    private float giro = 0;
    private int descanso = 0;
    private double xAntes, zAntes;
    private int pasosLerp = 0;
    private double lerpX, lerpY, lerpZ, lerpYaw;

    // lo que se ve: el giro de las ruedas, la altura de cada una y lo inclinado que va
    private final float[] altura = new float[6], alturaAntes = new float[6];
    private float rodado, rodadoAntes, volante, volanteAntes, cabeceo, cabeceoAntes, ladeo, ladeoAntes, rapidez;
    private double xVisto, zVisto;
    private float yawVisto;

    public RoverEntity(EntityType<? extends RoverEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ENERGIA, 0);
        builder.define(OXIGENO, AIRE);
        builder.define(MEJORAS, 0);
    }

    // ------------------------------------------------------------------ las mejoras del taller

    @Override
    public int mejoras() {
        return entityData.get(MEJORAS);
    }

    @Override
    public void mejoras(int todas) {
        entityData.set(MEJORAS, todas);
    }

    public int capacidad() {
        return Mejorable.conBateria(CAPACIDAD, mejoras());
    }

    @Override
    public float velocidadMaxima() {
        return VELOCIDAD * motor();
    }

    // ------------------------------------------------------------------ batería, aire y maletero

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, capacidad()));
    }

    public int getAire() {
        return entityData.get(OXIGENO);
    }

    public void setAire(int segundos) {
        entityData.set(OXIGENO, Mth.clamp(segundos, 0, AIRE));
    }

    /** Los que van dentro respiran mientras quede. */
    public boolean conAire() {
        return getAire() > 0;
    }

    @Override
    public int receiveEnergy(int fe, boolean simular) {
        int entra = Math.max(0, Math.min(fe, capacidad() - getEnergia()));
        if (!simular && entra > 0)
            setEnergia(getEnergia() + entra);
        return entra;
    }

    @Override
    public int extractEnergy(int fe, boolean simular) {
        return 0;
    }

    @Override
    public int getEnergyStored() {
        return getEnergia();
    }

    @Override
    public int getMaxEnergyStored() {
        return capacidad();
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }

    public SimpleContainer maletero() {
        return maletero;
    }

    private NonNullList<ItemStack> cosas() {
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        for (int i = 0; i < 27; i++)
            l.set(i, maletero.getItem(i));
        return l;
    }

    /** Al ponerlo desde el objeto. */
    public void llenarMaletero(@Nullable ItemContainerContents c) {
        if (c == null)
            return;
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        c.copyInto(l);
        for (int i = 0; i < 27; i++)
            maletero.setItem(i, l.get(i));
    }

    // ------------------------------------------------------------------ subirse, abrirlo y recogerlo

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().size() < 2;
    }

    @Override
    public float maxUpStep() {
        return 1.1f;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        float lado = getPassengers().indexOf(e) <= 0 ? 0.4f : -0.4f;
        return new Vec3(lado, 0.82, 0.4).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction poner) {
        super.positionRider(e, poner);
        if (level().isClientSide) {
            e.setYRot(e.getYRot() + giro);
            e.setYHeadRot(e.getYHeadRot() + giro);
        }
    }

    /** Se baja uno por un lado, no por el techo. */
    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        for (int lado : getPassengers().isEmpty() ? new int[] { 1, -1 } : new int[] { -1, 1 }) {
            Vec3 p = position().add(new Vec3(1.9 * lado, 0.1, 0.4).yRot(-getYRot() * Mth.DEG_TO_RAD));
            for (int y = 0; y <= 1; y++)
                if (level().noCollision(v, v.getDimensions(v.getPose()).makeBoundingBox(p.add(0, y, 0))))
                    return p.add(0, y, 0);
        }
        return super.getDismountLocationForPassenger(v);
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        boolean cliente = level().isClientSide;
        ItemStack s = p.getItemInHand(mano);
        if (s.getItem() instanceof BombonaItem && Oxigeno.aire(s) > 0 && getAire() < AIRE) {
            if (!cliente) {
                int n = Math.min(Oxigeno.aire(s), AIRE - getAire());
                setAire(getAire() + n);
                if (!p.isCreative())
                    Oxigeno.poner(s, Oxigeno.aire(s) - n);
                level().playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_AIRE.get(), SoundSource.PLAYERS, 0.9f, 1.1f);
                p.displayClientMessage(Component.literal("Aire del rover: " + Oxigeno.reloj(getAire())).withStyle(ChatFormatting.AQUA), true);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.isSecondaryUseActive()) {
            if (!cliente)
                p.openMenu(new SimpleMenuProvider((id, inv, q) -> ChestMenu.threeRows(id, inv, maletero), Component.literal("Maletero del rover")));
            return InteractionResult.sidedSuccess(cliente);
        }
        if (!canAddPassenger(p) || hasPassenger(p))
            return InteractionResult.PASS;
        if (!cliente) {
            p.setYRot(getYRot());
            p.startRiding(this);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.6f, 1.4f);
            if (getEnergia() <= 0)
                p.displayClientMessage(Component.literal("Sin batería: déjalo al sol o acércalo a un Poste de carga").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source))
            return false;
        if (!level().isClientSide && source.getEntity() instanceof Player p && !isVehicle() && !isRemoved()) {
            ItemStack s = objeto();
            if (!p.getInventory().add(s))
                spawnAtLocation(s);
            discard();
        }
        return true;
    }

    /** Guardado, con todo lo que lleva. */
    private ItemStack objeto() {
        ItemStack s = EspacioItems.ROVER.asStack();
        ObjetoConEnergia.setEnergia(s, getEnergia());
        s.set(EspacioRegistro.OXIGENO.get(), getAire());
        Mejorable.guardar(s, mejoras());
        s.set(DataComponents.CONTAINER, ItemContainerContents.fromItems(cosas()));
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return EspacioItems.ROVER.asStack();
    }

    @Override
    public void remove(RemovalReason por) {
        if (!level().isClientSide && por == RemovalReason.KILLED)
            for (ItemStack s : List.copyOf(maletero.getItems()))
                if (!s.isEmpty())
                    spawnAtLocation(s);
        super.remove(por);
    }

    // ------------------------------------------------------------------ moverse

    @Override
    public void tick() {
        super.tick();
        float antes = getYRot();
        giro = 0;
        if (isControlledByLocalInstance()) {
            pasosLerp = 0;
            conducir();
        } else if (!level().isClientSide) {
            if (!isVehicle()) {
                velocidad *= 0.85f;
                mover(0, 0);
            }
        } else if (pasosLerp > 0) {
            lerpPositionAndRotationStep(pasosLerp--, lerpX, lerpY, lerpZ, lerpYaw, 0);
            giro = Mth.wrapDegrees(getYRot() - antes);
        }
        if (level() instanceof ServerLevel server)
            servidor(server);
        else
            ver();
    }

    private void servidor(ServerLevel server) {
        double dx = getX() - xAntes, dz = getZ() - zAntes;
        xAntes = getX();
        zAntes = getZ();
        if (isVehicle() && dx * dx + dz * dz > 0.0004)
            setEnergia(getEnergia() - GASTO);
        if (tickCount % 10 == 0 && alSol())
            receiveEnergy(Math.round(SOL * 10 * Ambiente.sol(level())), false);
        if (tickCount % 20 != 0)
            return;
        // fuera no hay aire: se gasta el del depósito, uno por persona
        boolean bajoAgua = isEyeInFluid(FluidTags.WATER);
        if (!bajoAgua && Oxigeno.hayAire(server, position().add(0, 1.5, 0))) {
            if (getAire() < AIRE)
                setAire(getAire() + 30);
            return;
        }
        int gente = 0;
        for (Entity e : getPassengers())
            if (e instanceof ServerPlayer p) {
                if (Luna.es(server))
                    Logro.dar(p, "rover");
                if (!p.isCreative())
                    gente++;
            }
        if (gente == 0 || getAire() == 0)
            return;
        int queda = getAire() - gente;
        for (int aviso : new int[] { 120, 60, 30, 0 })
            if (getAire() > aviso && queda <= aviso)
                for (Entity e : getPassengers())
                    if (e instanceof Player p) {
                        p.displayClientMessage(Component.literal(aviso == 0 ? "¡El rover se ha quedado sin aire!" : "Queda poco aire en el rover: " + aviso + " segundos")
                                .withStyle(aviso > 60 ? ChatFormatting.GOLD : ChatFormatting.RED), true);
                        server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_POCO_AIRE.get(), SoundSource.PLAYERS, 0.8f, 1);
                    }
        setAire(queda);
    }

    /** Si le da el sol al panel del techo. */
    public boolean alSol() {
        return Ambiente.sol(level()) > 0 && level().canSeeSky(BlockPos.containing(getX(), getY() + 2.6, getZ()));
    }

    private void conducir() {
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null)
            return;
        float adelante = getEnergia() > 0 ? piloto.zza : 0, lado = piloto.xxa, max = velocidadMaxima() * (isInWater() ? 0.5f : 1);
        boolean corre = turbo.tick(piloto, nivel(Mejora.TURBO), getEnergia() > 0 && adelante >= 0);
        if (level().isClientSide) {
            com.voltaje.client.TurboCliente.conducir(turbo, nivel(Mejora.TURBO));
            if (corre)
                com.voltaje.client.TurboCliente.llamas(this, 1.7, 0.5, 0.6);
        }
        if (corre) {
            max *= 1.45f;
            adelante = 1;
        }
        if (adelante > 0)
            velocidad = velocidad > max ? Math.max(max, velocidad * 0.985f) : Math.min(max, velocidad + 0.013f * motor() * (corre ? 2 : 1));
        else if (adelante < 0)
            velocidad = Math.max(-max * 0.45f, velocidad - (velocidad > 0 ? 0.04f : 0.012f));
        else
            velocidad *= onGround() ? 0.955f : 0.995f;
        if (Math.abs(velocidad) < 0.003f)
            velocidad = 0;
        giro = -lado * 3.6f * ruedas() * Math.min(1, Math.abs(velocidad) / 0.12f) * Math.signum(velocidad) * (onGround() ? 1 : 0.4f);
        setYRot(getYRot() + giro);
        if (descanso > 0)
            descanso--;
        double sube = 0;
        if (level().isClientSide && onGround() && descanso == 0 && getEnergia() > 0 && com.voltaje.espacio.client.RoverCliente.salta(piloto)) {
            sube = SALTO;
            descanso = 25;
            level().playLocalSound(getX(), getY(), getZ(), EspacioRegistro.SON_PROPULSOR.get(), SoundSource.NEUTRAL, 0.9f, 0.8f, false);
        }
        mover(-Mth.sin(getYRot() * Mth.DEG_TO_RAD) * velocidad, Mth.cos(getYRot() * Mth.DEG_TO_RAD) * velocidad, sube);
    }

    @Override
    public void acelerar(double x, double z) {
        velocidad = Acelerable.empujada(velocidad, getYRot() * Mth.DEG_TO_RAD, x, z);
    }

    private void mover(double vx, double vz) {
        mover(vx, vz, 0);
    }

    private void mover(double vx, double vz, double sube) {
        double g = 0.08 * Gravedad.en(level(), position());
        double vy = sube > 0 ? sube : onGround() ? -0.04 : Math.max(isInWater() ? -0.12 : -1.5, getDeltaMovement().y - g);
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision)
            velocidad *= 0.4f;
    }

    @Override
    public boolean causeFallDamage(float altura, float cuanto, DamageSource por) {
        return false;
    }

    /** En los demás juegos va de un sitio a otro sin dar saltos. */
    @Override
    public void lerpTo(double x, double y, double z, float yRot, float xRot, int pasos) {
        lerpX = x;
        lerpY = y;
        lerpZ = z;
        lerpYaw = yRot;
        pasosLerp = 4;
    }

    @Override
    public double lerpTargetX() {
        return pasosLerp > 0 ? lerpX : getX();
    }

    @Override
    public double lerpTargetY() {
        return pasosLerp > 0 ? lerpY : getY();
    }

    @Override
    public double lerpTargetZ() {
        return pasosLerp > 0 ? lerpZ : getZ();
    }

    @Override
    public float lerpTargetYRot() {
        return pasosLerp > 0 ? (float) lerpYaw : getYRot();
    }

    // ------------------------------------------------------------------ lo que se ve

    /** Cada rueda busca su suelo, y la carrocería se inclina según estén. */
    private void ver() {
        float rad = getYRot() * Mth.DEG_TO_RAD;
        Vec3 delante = new Vec3(-Mth.sin(rad), 0, Mth.cos(rad)), lado = new Vec3(Mth.cos(rad), 0, Mth.sin(rad));
        if (tickCount <= 1) {
            xVisto = getX();
            zVisto = getZ();
            yawVisto = getYRot();
        }
        rapidez = (float) ((getX() - xVisto) * delante.x + (getZ() - zVisto) * delante.z);
        float gira = Mth.wrapDegrees(getYRot() - yawVisto);
        xVisto = getX();
        zVisto = getZ();
        yawVisto = getYRot();
        rodadoAntes = rodado;
        rodado += rapidez / 0.41f * Mth.RAD_TO_DEG;
        volanteAntes = volante;
        volante += (Mth.clamp(-gira * 9 * Math.signum(rapidez == 0 ? 1 : rapidez), -28, 28) - volante) * 0.35f;
        float[] suelo = new float[6];
        for (int i = 0; i < 6; i++) {
            Vec3 p = position().add(lado.scale(RUEDAS[i][0])).add(delante.scale(RUEDAS[i][1]));
            HitResult toca = level().clip(new ClipContext(p.add(0, 1.1, 0), p.add(0, -0.6, 0), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, this));
            suelo[i] = toca.getType() == HitResult.Type.MISS ? -0.3f : (float) Mth.clamp(toca.getLocation().y - getY(), -0.3, 0.22);
            alturaAntes[i] = altura[i];
            altura[i] += (suelo[i] - altura[i]) * 0.45f;
        }
        cabeceoAntes = cabeceo;
        ladeoAntes = ladeo;
        float c = (suelo[0] + suelo[1] - suelo[4] - suelo[5]) / 2 / 2.12f, l = (suelo[1] + suelo[3] + suelo[5] - suelo[0] - suelo[2] - suelo[4]) / 3 / 2.12f;
        cabeceo += (Mth.clamp((float) Math.atan(c) * Mth.RAD_TO_DEG, -9, 9) - cabeceo) * 0.2f;
        ladeo += (Mth.clamp((float) Math.atan(l) * Mth.RAD_TO_DEG, -8, 8) - ladeo) * 0.2f;
        com.voltaje.espacio.client.RoverCliente.efectos(this);
    }

    public float altura(int rueda, float pt) {
        return Mth.lerp(pt, alturaAntes[rueda], altura[rueda]);
    }

    public float rodado(float pt) {
        return Mth.lerp(pt, rodadoAntes, rodado);
    }

    public float volante(float pt) {
        return Mth.lerp(pt, volanteAntes, volante);
    }

    public float cabeceo(float pt) {
        return Mth.lerp(pt, cabeceoAntes, cabeceo);
    }

    public float ladeo(float pt) {
        return Mth.lerp(pt, ladeoAntes, ladeo);
    }

    /** Los bloques por tick que se le ve avanzar (negativo, marcha atrás). */
    public float rapidez() {
        return rapidez;
    }

    /** Se encienden solos cuando está oscuro y va alguien dentro. */
    public boolean faros() {
        return isVehicle() && getEnergia() > 0 && (!Ambiente.deDia(level()) || level().getMaxLocalRawBrightness(blockPosition().above()) < 9);
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        tag.putInt("Aire", getAire());
        tag.putInt("Mejoras", mejoras());
        tag.put("Maletero", ContainerHelper.saveAllItems(new CompoundTag(), cosas(), registryAccess()));
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        mejoras(tag.getInt("Mejoras"));
        setEnergia(tag.getInt("Energia"));
        setAire(tag.contains("Aire") ? tag.getInt("Aire") : AIRE);
        NonNullList<ItemStack> l = NonNullList.withSize(27, ItemStack.EMPTY);
        ContainerHelper.loadAllItems(tag.getCompound("Maletero"), l, registryAccess());
        for (int i = 0; i < 27; i++)
            maletero.setItem(i, l.get(i));
    }
}
