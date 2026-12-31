package com.voltaje.feria.carrera;

import org.jetbrains.annotations.Nullable;

import com.voltaje.accion.Acelerable;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.item.ObjetoConEnergia;
import com.voltaje.vehiculo.Mejorable;
import com.voltaje.vehiculo.Turbo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El bólido: un coche de carreras de una plaza, pegado al suelo y con alerones. Corre como ninguno sobre asfalto y se queda sin agarre en la hierba.
 * Detrás de otro coge su rebufo. El de un rival no lo conduce nadie de verdad: lo lleva la meta por la trazada.
 */
public class BolidoEntity extends Entity implements Acelerable, IEnergyStorage, Mejorable {

    public static final int CAPACIDAD = 350_000, GASTO = 45;
    /** Lo más deprisa que va, en bloques por tick, y lo que le queda en la hierba. */
    public static final float VELOCIDAD = 1.0f, HIERBA = 0.5f;

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(BolidoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(BolidoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> DORSAL = SynchedEntityData.defineId(BolidoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MEJORAS = SynchedEntityData.defineId(BolidoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> RIVAL = SynchedEntityData.defineId(BolidoEntity.class, EntityDataSerializers.BOOLEAN);

    private final Turbo turbo = new Turbo();
    private double vx, vz;
    private float giro = 0;
    private int sinMeta = 0;
    private double xAntes, zAntes;
    // para que se mueva suave en el juego de los demás
    private int pasos;
    private double lx, ly, lz;
    private float lyaw;

    // lo que se ve
    public float rodado, rodadoAntes, volante, volanteAntes, morro, morroAntes, ladeo, ladeoAntes, rapidez;
    /** Lo que patina de lado, de 0 a 1: humo y chirrido. */
    public float derrape;
    public boolean rebufo = false;
    private double xVisto, yVisto, zVisto;
    private float yawVisto;
    private boolean visto = false;

    public BolidoEntity(EntityType<? extends BolidoEntity> t, Level l) {
        super(t, l);
        blocksBuilding = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ENERGIA, 0);
        b.define(COLOR, DyeColor.RED.getId());
        b.define(DORSAL, 7);
        b.define(MEJORAS, 0);
        b.define(RIVAL, false);
    }

    // ------------------------------------------------------------------ batería, color y mejoras

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, capacidad()));
    }

    public int capacidad() {
        return Mejorable.conBateria(CAPACIDAD, mejoras());
    }

    @Override
    public int mejoras() {
        return entityData.get(MEJORAS);
    }

    @Override
    public void mejoras(int todas) {
        entityData.set(MEJORAS, todas);
    }

    @Override
    public float velocidadMaxima() {
        return VELOCIDAD * motor();
    }

    public int color() {
        return entityData.get(COLOR);
    }

    public void pintar(int c) {
        entityData.set(COLOR, Mth.clamp(c, 0, 15));
    }

    public int dorsal() {
        return entityData.get(DORSAL);
    }

    public void dorsal(int n) {
        entityData.set(DORSAL, Mth.clamp(n, 0, 99));
    }

    public boolean rival() {
        return entityData.get(RIVAL);
    }

    /** Se convierte en el coche de un rival: lo mueve la meta y no se guarda. */
    public void rival(boolean si) {
        entityData.set(RIVAL, si);
        noPhysics = si;
    }

    @Override
    public boolean shouldBeSaved() {
        return !rival() && super.shouldBeSaved();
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
        return !rival();
    }

    // ------------------------------------------------------------------ subirse y recogerlo

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return !rival() && getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    protected boolean canAddPassenger(Entity e) {
        return getPassengers().isEmpty();
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public float maxUpStep() {
        return 1;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        if (rival())
            return InteractionResult.PASS;
        ItemStack s = p.getItemInHand(mano);
        if (s.getItem() instanceof DyeItem d) {
            if (!level().isClientSide && color() != d.getDyeColor().getId()) {
                pintar(d.getDyeColor().getId());
                s.consume(1, p);
            }
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (p.isSecondaryUseActive()) {
            if (!level().isClientSide)
                dorsal((dorsal() + 1) % 100);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!canAddPassenger(p))
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            p.setYRot(getYRot());
            p.setXRot(8);
            p.startRiding(this);
            if (getEnergia() <= 0)
                p.displayClientMessage(Component.literal("El bólido no tiene batería: llévalo a un poste de carga").withStyle(ChatFormatting.RED), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    @Override
    public boolean hurt(DamageSource d, float n) {
        if (isInvulnerableTo(d) || rival())
            return false;
        if (!level().isClientSide && d.getEntity() instanceof Player p && !isVehicle() && !isRemoved()) {
            ItemStack s = objeto();
            if (!p.getInventory().add(s))
                spawnAtLocation(s);
            discard();
        }
        return true;
    }

    private ItemStack objeto() {
        ItemStack s = new ItemStack(FeriaItems.BOLIDO.get());
        ObjetoConEnergia.setEnergia(s, getEnergia());
        s.set(FeriaRegistro.COLOR.get(), color());
        s.set(FeriaRegistro.DORSAL.get(), dorsal());
        Mejorable.guardar(s, mejoras());
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return new ItemStack(FeriaItems.BOLIDO.get());
    }

    @Override
    protected void positionRider(Entity e, MoveFunction mueve) {
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        mueve.accept(e, getX() - f.x * 0.15, getY() - 0.32, getZ() - f.z * 0.15);
        if (e instanceof LivingEntity l && !(e instanceof Player)) {
            l.setYRot(getYRot());
            l.yBodyRot = l.yHeadRot = getYRot();
        } else {
            e.setYRot(e.getYRot() + giro);
            e.setYHeadRot(e.getYHeadRot() + giro);
        }
    }

    // ------------------------------------------------------------------ moverse

    @Override
    public void tick() {
        super.tick();
        giro = 0;
        if (rival()) {
            if (level().isClientSide)
                interpolar();
            else if (++sinMeta > 40)
                desaparecer();
        } else if (isControlledByLocalInstance() && getControllingPassenger() != null) {
            pasos = 0;
            conducir(getControllingPassenger());
        } else if (level().isClientSide)
            interpolar();
        else if (!isVehicle()) {
            vx *= 0.85;
            vz *= 0.85;
            mover();
        }
        if (level().isClientSide)
            mirar();
        else if (!rival() && isVehicle()) {
            double d = Mth.square(getX() - xAntes) + Mth.square(getZ() - zAntes);
            if (d > 0.0004 && !(getFirstPassenger() instanceof Player p && p.isCreative()))
                setEnergia(getEnergia() - GASTO);
        }
        xAntes = getX();
        zAntes = getZ();
    }

    /** Lo dice la meta cada tick: dónde está ahora ese rival. */
    void llevar(Vec3 donde, float yaw) {
        sinMeta = 0;
        setYRot(yaw);
        setPos(donde);
    }

    void desaparecer() {
        for (Entity e : getPassengers()) {
            e.stopRiding();
            if (!(e instanceof Player))
                e.discard();
        }
        if (level() instanceof net.minecraft.server.level.ServerLevel l)
            l.sendParticles(ParticleTypes.POOF, getX(), getY() + 0.4, getZ(), 16, 0.8, 0.3, 0.8, 0.02);
        discard();
    }

    private void interpolar() {
        if (pasos > 0) {
            lerpPositionAndRotationStep(pasos, lx, ly, lz, lyaw, 0);
            pasos--;
        }
    }

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int n) {
        lx = x;
        ly = y;
        lz = z;
        lyaw = yaw;
        pasos = 3;
    }

    /** El suelo que pisa: 1 en asfalto o en la pista, 0.75 en un camino o en algo duro, y poco en la hierba. */
    public static float firme(Level l, Vec3 p) {
        for (double y : new double[] { -0.1, -0.6 }) {
            BlockState st = l.getBlockState(BlockPos.containing(p.x, p.y + y, p.z));
            if (st.isAir())
                continue;
            if (st.is(FeriaRegistro.ASFALTO))
                return 1;
            return st.is(net.minecraft.tags.BlockTags.MINEABLE_WITH_PICKAXE) ? 0.8f : st.is(net.minecraft.world.level.block.Blocks.DIRT_PATH) ? 0.75f : HIERBA;
        }
        return 0.9f;
    }

    private void conducir(LivingEntity piloto) {
        boolean bateria = getEnergia() > 0;
        float gas = piloto.zza, lado = piloto.xxa, firme = firme(level(), position());
        rebufo = gas > 0 && rebufo();
        boolean corre = turbo.tick(piloto, nivel(Mejora.TURBO), bateria && gas >= 0);
        if (level().isClientSide)
            com.voltaje.client.TurboCliente.conducir(turbo, nivel(Mejora.TURBO));
        float max = velocidadMaxima() * firme * (corre ? 1.35f : 1) * (rebufo ? 1.08f : 1) * (isInWater() ? 0.3f : 1);
        if (corre)
            gas = 1;
        if (!bateria)
            gas = Math.min(0, gas);
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        double de = vx * f.x + vz * f.z, v = Math.abs(de);
        // cuanto más corre menos gira, pero siempre lo bastante para una curva
        giro = -lado * (float) (Math.min(1, v / 0.12) * Mth.lerp(Math.min(1, v / 1.2), 5.4, 2.5)) * (float) Math.signum(de) * ruedas() * (onGround() ? 1 : 0.35f) * (firme < 0.7f ? 0.8f : 1);
        setYRot(getYRot() + giro);
        f = Vec3.directionFromRotation(0, getYRot());
        de = vx * f.x + vz * f.z;
        double resbala = -vx * f.z + vz * f.x;
        if (gas > 0)
            de = de > max ? Math.max(max, de * (firme < 0.7f ? 0.93 : 0.985)) : Math.min(max, de + 0.03 * motor() * (corre ? 1.8 : 1) * (1.25 - Math.max(0, de) / max));
        else if (gas < 0)
            de = Math.max(-0.22, de - (de > 0 ? 0.062 * (0.4 + 0.6 * firme) : 0.014));
        else
            de *= 0.978;
        if (Math.abs(de) < 0.003)
            de = 0;
        // de lado se agarra más o menos según el suelo y las ruedas
        double agarre = onGround() ? Math.min(0.92, (firme >= 0.95f ? 0.42 : firme >= 0.7f ? 0.28 : 0.13) * ruedas()) : 0.02;
        resbala *= 1 - agarre;
        derrape = (float) Math.min(1, Math.abs(resbala) * 5);
        vx = f.x * de - f.z * resbala;
        vz = f.z * de + f.x * resbala;
        contraOtros();
        mover();
    }

    /** Si va pegado detrás de otro vehículo: el aire de delante ya está roto y se corre más. */
    private boolean rebufo() {
        if (vx * vx + vz * vz < 0.2)
            return false;
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        for (Entity e : level().getEntities(this, getBoundingBox().expandTowards(f.scale(11)).inflate(1), e -> e.isVehicle() && !hasPassenger(e))) {
            double dx = e.getX() - getX(), dz = e.getZ() - getZ(), de = dx * f.x + dz * f.z, lado = Math.abs(-dx * f.z + dz * f.x);
            if (de > 2.5 && de < 11 && lado < 1.4)
                return true;
        }
        return false;
    }

    /** Se da contra los otros coches: se aparta y pierde velocidad. */
    private void contraOtros() {
        for (Entity e : level().getEntities(this, getBoundingBox().inflate(0.9), e -> e.isVehicle() && !hasPassenger(e) || e instanceof BolidoEntity)) {
            double dx = getX() - e.getX(), dz = getZ() - e.getZ(), d = Math.hypot(dx, dz);
            if (d > 2.1 || d < 1e-3)
                continue;
            double sobra = (2.1 - d) * 0.22;
            vx += dx / d * sobra;
            vz += dz / d * sobra;
            if (sobra > 0.1) {
                vx *= 0.94;
                vz *= 0.94;
            }
        }
    }

    @Override
    public void acelerar(double x, double z) {
        vx += x;
        vz += z;
    }

    private void mover() {
        double vy = onGround() ? -0.06 : Math.max(-2, getDeltaMovement().y - 0.08);
        Vec3 quiere = new Vec3(vx, vy, vz);
        setDeltaMovement(quiere);
        double x = getX(), z = getZ();
        move(MoverType.SELF, quiere);
        if (horizontalCollision) {
            // contra un muro rebota un poco, y contra los neumáticos más
            boolean goma = level().getBlockState(BlockPos.containing(getX() + Math.signum(vx) * 1.4, getY() + 0.4, getZ())).is(FeriaBlocks.NEUMATICOS.get())
                    || level().getBlockState(BlockPos.containing(getX(), getY() + 0.4, getZ() + Math.signum(vz) * 1.4)).is(FeriaBlocks.NEUMATICOS.get());
            double bota = goma ? -0.65 : -0.25, golpe = 0;
            if (Math.abs(getX() - x - vx) > 0.01) {
                golpe = Math.abs(vx);
                vx *= bota;
                vz *= 0.75;
            }
            if (Math.abs(getZ() - z - vz) > 0.01) {
                golpe = Math.max(golpe, Math.abs(vz));
                vz *= bota;
                vx *= 0.75;
            }
            if (golpe > 0.25 && level().isClientSide)
                level().playLocalSound(getX(), getY(), getZ(), goma ? FeriaRegistro.SON_GOMA.get() : FeriaRegistro.SON_CHOQUE.get(), SoundSource.NEUTRAL, 0.6f + (float) golpe * 0.5f, 0.9f, false);
        }
    }

    // ------------------------------------------------------------------ lo que se ve

    private void mirar() {
        if (!visto) {
            visto = true;
            xVisto = getX();
            yVisto = getY();
            zVisto = getZ();
            yawVisto = getYRot();
        }
        double dx = getX() - xVisto, dy = getY() - yVisto, dz = getZ() - zVisto;
        float gira = Mth.wrapDegrees(getYRot() - yawVisto);
        xVisto = getX();
        yVisto = getY();
        zVisto = getZ();
        yawVisto = getYRot();
        Vec3 f = Vec3.directionFromRotation(0, getYRot());
        float de = (float) (dx * f.x + dz * f.z);
        if (Math.abs(de) > 6)
            de = 0;
        float antes = rapidez;
        rapidez += (de - rapidez) * 0.5f;
        rodadoAntes = rodado;
        rodado += de / 0.36f * Mth.RAD_TO_DEG;
        volanteAntes = volante;
        volante += (Mth.clamp(gira * 7, -28, 28) - volante) * 0.4f;
        morroAntes = morro;
        // al frenar hunde el morro, y en las cuestas sube o baja
        float cuesta = Math.abs(de) > 0.05f ? (float) Mth.clamp(Math.toDegrees(Math.atan2(dy, Math.abs(de))), -35, 35) : 0;
        morro += (cuesta * 0.6f + Mth.clamp((rapidez - antes) * 60, -4, 3) - morro) * 0.3f;
        ladeoAntes = ladeo;
        ladeo += (Mth.clamp(gira * rapidez * 1.3f, -5, 5) - ladeo) * 0.25f;
        if (!rival() && getControllingPassenger() != null && !isControlledByLocalInstance())
            derrape = Math.min(1, Math.abs(gira) * Math.abs(rapidez) * 0.12f);
        else if (rival())
            derrape = Math.min(1, Math.abs(gira) * Math.abs(rapidez) * 0.14f);
        if (onGround() || rival())
            huella(f);
        com.voltaje.feria.client.CarreraCliente.motor(this);
    }

    /** Humo si derrapa, y tierra si se sale. */
    private void huella(Vec3 f) {
        if (Math.abs(rapidez) < 0.2f)
            return;
        BlockPos p = BlockPos.containing(getX(), getY() - 0.3, getZ());
        BlockState st = level().getBlockState(p);
        boolean asfalto = st.is(FeriaRegistro.ASFALTO);
        if (asfalto && derrape < 0.35f || !asfalto && random.nextInt(2) == 0)
            return;
        for (int s = -1; s <= 1; s += 2) {
            double x = getX() - f.x * 1.2 - f.z * 0.75 * s, z = getZ() - f.z * 1.2 + f.x * 0.75 * s;
            if (asfalto)
                level().addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, x, getY() + 0.1, z, 0, 0.012, 0);
            else if (!st.isAir())
                level().addParticle(new BlockParticleOption(ParticleTypes.BLOCK, st), x, getY() + 0.15, z, -f.x * 0.1, 0.18, -f.z * 0.1);
        }
    }

    public boolean turbo() {
        return turbo.dando;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 160 * 160;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Mejoras", mejoras());
        tag.putInt("Energia", getEnergia());
        tag.putInt("Color", color());
        tag.putInt("Dorsal", dorsal());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        mejoras(tag.getInt("Mejoras"));
        setEnergia(tag.getInt("Energia"));
        if (tag.contains("Color"))
            pintar(tag.getInt("Color"));
        if (tag.contains("Dorsal"))
            dorsal(tag.getInt("Dorsal"));
    }
}
