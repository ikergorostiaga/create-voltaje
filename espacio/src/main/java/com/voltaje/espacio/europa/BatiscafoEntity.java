package com.voltaje.espacio.europa;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.EspacioBlocks;
import com.voltaje.espacio.EspacioItems;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.gravedad.Gravedad;
import com.voltaje.espacio.oxigeno.BombonaItem;
import com.voltaje.espacio.oxigeno.Oxigeno;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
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
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El batiscafo de Europa: una bola de cristal para dos con motores alrededor. Se abre paso por el hielo fundiéndolo, aguanta cualquier
 * presión, saca el aire del agua, tiene sónar y dispara arpones eléctricos. Lo mueve el juego del que conduce; la batería, el casco y lo
 * que funde los lleva el servidor.
 */
public class BatiscafoEntity extends Entity implements IEnergyStorage {

    public static final int CAPACIDAD = 800_000, CASCO = 100;
    /** Los segundos de aire que lleva para cuando se queda sin batería. */
    public static final int AIRE = 600;
    private static final int GASTO = 45, FUNDIR = 90, TIRO = 500, FUMAROLA = 600;
    private static final double RAPIDEZ = 0.34, SUBE = 0.24, SUELO = 0.09;
    /** Hasta dónde oye el sónar. */
    public static final double SONAR = 64;
    /** Lo que se le pide desde el juego del que conduce. */
    public static final int DISPARA = 0, FUNDE = 1;

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(BatiscafoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> VIDA = SynchedEntityData.defineId(BatiscafoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OXIGENO = SynchedEntityData.defineId(BatiscafoEntity.class, EntityDataSerializers.INT);
    /** Cambia con cada golpe que se lleva, para sacudirlo al dibujarlo. */
    private static final EntityDataAccessor<Integer> GOLPE = SynchedEntityData.defineId(BatiscafoEntity.class, EntityDataSerializers.INT);

    private double vx, vy, vz;
    private int espera = 0, lado = 1, pasosLerp = 0;
    private double lerpX, lerpY, lerpZ, lerpYaw;
    private double xAntes, yAntes, zAntes;

    // lo que se ve
    private double xVisto, yVisto, zVisto;
    private float yawVisto, helice, heliceAntes, cabeceo, cabeceoAntes, ladeo, ladeoAntes, rapidez;
    /** Lo que le queda del destello del cañón de calor. */
    public int calor = 0, sacude = 0;

    public BatiscafoEntity(EntityType<? extends BatiscafoEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder b) {
        b.define(ENERGIA, 0);
        b.define(VIDA, CASCO);
        b.define(OXIGENO, AIRE);
        b.define(GOLPE, 0);
    }

    // ------------------------------------------------------------------ batería, casco y aire

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, CAPACIDAD));
    }

    public int getVida() {
        return entityData.get(VIDA);
    }

    public void setVida(int v) {
        entityData.set(VIDA, Mth.clamp(v, 0, CASCO));
    }

    public int getAire() {
        return entityData.get(OXIGENO);
    }

    public void setAire(int s) {
        entityData.set(OXIGENO, Mth.clamp(s, 0, AIRE));
    }

    /** Con el casco roto entra agua: hay que arreglarlo con titanio. */
    public boolean roto() {
        return getVida() <= 0;
    }

    public boolean conAire() {
        return !roto() && (getEnergia() > 0 || getAire() > 0);
    }

    private boolean gastar(int fe) {
        if (getEnergia() < fe)
            return false;
        setEnergia(getEnergia() - fe);
        return true;
    }

    /** Un mordisco o un disparo: el casco lo aguanta por los de dentro. */
    public void golpear(float n) {
        if (level().isClientSide || roto())
            return;
        setVida(getVida() - Math.max(1, Math.round(n * 0.5f)));
        entityData.set(GOLPE, entityData.get(GOLPE) + 1);
        level().playSound(null, getX(), getY(), getZ(), roto() ? SoundEvents.GLASS_BREAK : SoundEvents.IRON_GOLEM_DAMAGE, SoundSource.NEUTRAL, 1.2f, 0.7f);
        if (roto())
            for (Entity e : getPassengers())
                if (e instanceof Player p)
                    p.displayClientMessage(Component.literal("¡El casco se ha roto y entra agua! Arréglalo con lingotes de titanio").withStyle(ChatFormatting.RED), true);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (GOLPE.equals(dato) && level().isClientSide)
            sacude = 10;
    }

    @Override
    public int receiveEnergy(int fe, boolean simular) {
        int entra = Math.max(0, Math.min(fe, CAPACIDAD - getEnergia()));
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
        return CAPACIDAD;
    }

    @Override
    public boolean canExtract() {
        return false;
    }

    @Override
    public boolean canReceive() {
        return true;
    }

    // ------------------------------------------------------------------ los de dentro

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
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean dismountsUnderwater() {
        return false;
    }

    @Override
    public boolean canBeRiddenUnderFluidType(net.neoforged.neoforge.fluids.FluidType type, Entity rider) {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public float maxUpStep() {
        return 1.1f;
    }

    @Override
    protected Vec3 getPassengerAttachmentPoint(Entity e, EntityDimensions d, float escala) {
        return new Vec3(getPassengers().size() < 2 ? 0 : getPassengers().indexOf(e) <= 0 ? 0.36 : -0.36, 0.5, 0.18).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction poner) {
        super.positionRider(e, poner);
        if (e instanceof LivingEntity v)
            v.setYBodyRot(getYRot());
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        for (Vec3 d : new Vec3[] { new Vec3(1.9, 0.2, 0), new Vec3(-1.9, 0.2, 0), new Vec3(0, 0.2, 1.9), new Vec3(0, getBbHeight() + 0.1, 0) }) {
            Vec3 p = position().add(d.yRot(-getYRot() * Mth.DEG_TO_RAD));
            if (level().noCollision(v, v.getDimensions(v.getPose()).makeBoundingBox(p)))
                return p;
        }
        return position().add(0, getBbHeight() + 0.1, 0);
    }

    @Override
    protected void removePassenger(Entity e) {
        super.removePassenger(e);
        // lo que da ir dentro (pero no las pociones que llevara)
        if (e instanceof LivingEntity v && !level().isClientSide) {
            MobEffectInstance i = v.getEffect(MobEffects.NIGHT_VISION);
            if (i != null && i.isAmbient() && !i.isVisible())
                v.removeEffect(MobEffects.NIGHT_VISION);
        }
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        boolean cliente = level().isClientSide;
        ItemStack s = p.getItemInHand(mano);
        if (s.is(EspacioItems.LINGOTE_TITANIO.get()) && getVida() < CASCO) {
            if (!cliente) {
                setVida(getVida() + 25);
                if (!p.isCreative())
                    s.shrink(1);
                level().playSound(null, getX(), getY(), getZ(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 0.6f, 1.4f);
                p.displayClientMessage(Component.literal("Casco: " + getVida() + "%").withStyle(ChatFormatting.GREEN), true);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (s.getItem() instanceof BombonaItem && Oxigeno.aire(s) > 0 && getAire() < AIRE) {
            if (!cliente) {
                int n = Math.min(Oxigeno.aire(s), AIRE - getAire());
                setAire(getAire() + n);
                if (!p.isCreative())
                    Oxigeno.poner(s, Oxigeno.aire(s) - n);
                level().playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_AIRE.get(), SoundSource.PLAYERS, 0.9f, 1.1f);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (p.isSecondaryUseActive() || !canAddPassenger(p) || hasPassenger(p))
            return InteractionResult.PASS;
        if (!cliente) {
            p.setYRot(getYRot());
            p.startRiding(this);
            level().playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_DOOR_CLOSE, SoundSource.NEUTRAL, 0.6f, 1.2f);
            if (getEnergia() <= 0)
                p.displayClientMessage(Component.literal("Sin batería: acércalo a un Poste de carga o ponlo encima de una fumarola").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    @Override
    public boolean hurt(DamageSource source, float n) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved())
            return false;
        if (source.getEntity() instanceof Player p) {
            if (isVehicle())
                return false;
            ItemStack s = objeto();
            if (!p.getInventory().add(s))
                spawnAtLocation(s);
            discard();
            return true;
        }
        if (source.getEntity() instanceof LivingEntity)
            golpear(n);
        return true;
    }

    private ItemStack objeto() {
        ItemStack s = EspacioItems.BATISCAFO.asStack();
        ObjetoConEnergia.setEnergia(s, getEnergia());
        s.set(EspacioRegistro.OXIGENO.get(), getAire());
        if (getVida() < CASCO)
            s.set(EspacioRegistro.CASCO_ROTO.get(), CASCO - getVida());
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return EspacioItems.BATISCAFO.asStack();
    }

    // ------------------------------------------------------------------ navegar

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance()) {
            pasosLerp = 0;
            conducir();
        } else if (!level().isClientSide) {
            if (!isVehicle())
                navegar(0, 0, 0);
        } else if (pasosLerp > 0)
            lerpPositionAndRotationStep(pasosLerp--, lerpX, lerpY, lerpZ, lerpYaw, 0);
        if (level() instanceof ServerLevel server)
            servidor(server);
        else
            ver();
    }

    private void conducir() {
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null)
            return;
        boolean anda = getEnergia() > 0 && !roto(), agua = isInWater();
        setYRot(getYRot() + Mth.clamp(Mth.wrapDegrees(piloto.getYRot() - getYRot()) * 0.2f, -5, 5) * (anda ? 1 : 0.2f));
        if (!anda) {
            navegar(0, 0, 0);
            return;
        }
        int sube = level().isClientSide ? com.voltaje.espacio.client.BatiscafoCliente.vertical(piloto) : 0;
        Vec3 d = new Vec3(piloto.xxa * 0.5, 0, piloto.zza < 0 ? piloto.zza * 0.6 : piloto.zza).scale(agua ? RAPIDEZ : SUELO).yRot(-getYRot() * Mth.DEG_TO_RAD);
        navegar(d.x, sube * SUBE, d.z);
        // si algo no le deja seguir por donde quiere ir, le pide al servidor que funda el hielo de ese lado
        boolean topa = horizontalCollision && d.lengthSqr() > 1e-4 || verticalCollision && sube != 0 || sube < 0 && onGround();
        if (level().isClientSide && topa && tickCount % 4 == 0)
            com.voltaje.espacio.client.BatiscafoCliente.fundir(this, horizontalCollision ? d.normalize() : Vec3.ZERO, sube);
    }

    private void navegar(double qx, double qy, double qz) {
        boolean agua = isInWater();
        double f = agua ? 0.09 : 0.3;
        vx += (qx - vx) * f;
        vz += (qz - vz) * f;
        if (!agua)
            vy = onGround() ? -0.04 : Math.max(-1.4, vy - 0.08 * Gravedad.en(level(), position()));
        else {
            // en la superficie flota con medio cristal fuera
            double h = getFluidHeight(FluidTags.WATER);
            if (h < getBbHeight() - 0.3 && qy >= 0)
                qy = (h - 1.35) * 0.08;
            vy += (qy - vy) * 0.12;
        }
        if (Math.abs(vx) + Math.abs(vz) < 0.002)
            vx = vz = 0;
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx *= 0.4;
            vz *= 0.4;
        }
        if (verticalCollision)
            vy = 0;
    }

    @Override
    public void push(double x, double y, double z) {
        // el remolino del leviatán y los géiseres
        vx += x;
        vy += y;
        vz += z;
    }

    @Override
    public boolean causeFallDamage(float altura, float cuanto, DamageSource por) {
        return false;
    }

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

    // ------------------------------------------------------------------ lo que lleva el servidor

    private void servidor(ServerLevel server) {
        if (espera > 0)
            espera--;
        double dx = getX() - xAntes, dy = getY() - yAntes, dz = getZ() - zAntes;
        xAntes = getX();
        yAntes = getY();
        zAntes = getZ();
        if (isVehicle() && dx * dx + dy * dy + dz * dz > 0.0004)
            setEnergia(getEnergia() - GASTO);
        if (tickCount % 10 == 0 && isInWater() && sobreFumarola())
            receiveEnergy(FUMAROLA * 10, false);
        if (tickCount % 20 != 0)
            return;
        // con batería saca el aire del agua; sin ella, tira del depósito
        if (!roto() && (getEnergia() > 0 && isInWater() || Oxigeno.hayAire(server, position().add(0, 1.4, 0)) && !isInWater()))
            setAire(getAire() + 10);
        int gente = 0;
        for (Entity e : getPassengers())
            if (e instanceof LivingEntity v) {
                if (conAire())
                    v.setAirSupply(v.getMaxAirSupply());
                if (getEnergia() > 0 && isInWater())
                    v.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
                if (!(e instanceof Player j && j.isCreative()))
                    gente++;
                if (e instanceof ServerPlayer p) {
                    if (Europa.es(server) && getY() < Europa.HIELO - 6)
                        Logro.dar(p, "batiscafo");
                    if (Europa.es(server) && getY() < 24)
                        Logro.dar(p, "fondo");
                }
            }
        if (gente > 0 && getEnergia() <= 0 && getAire() > 0)
            setAire(getAire() - gente);
        if (tickCount % 80 == 0 && !getPassengers().isEmpty() && isInWater() && gastar(150)) {
            // el sónar marca a los monstruos
            for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(SONAR), e -> e instanceof Enemy && e.isAlive() && e.isInWater()))
                e.addEffect(new MobEffectInstance(MobEffects.GLOWING, 60, 0, true, false));
            server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_SONAR.get(), SoundSource.PLAYERS, 0.45f, 1);
        }
    }

    /** Encima de una fumarola, el agua caliente mueve sus hélices y se carga. */
    public boolean sobreFumarola() {
        for (int y = 1; y <= 4; y++)
            for (int x = -1; x <= 1; x++)
                for (int z = -1; z <= 1; z++)
                    if (level().getBlockState(BlockPos.containing(getX() + x, getY() - y, getZ() + z)).is(EspacioBlocks.FUMAROLA.get()))
                        return true;
        return false;
    }

    /** Lo que pide el que conduce: disparar hacia donde mira, o fundir el hielo que le estorba. */
    public void pedir(ServerPlayer p, int que, Vec3 hacia) {
        if (getFirstPassenger() != p || roto() || !(level() instanceof ServerLevel server))
            return;
        if (que == FUNDE) {
            fundir(server, hacia);
            return;
        }
        if (espera > 0)
            return;
        espera = 18;
        if (!gastar(TIRO)) {
            p.displayClientMessage(Component.literal("Sin batería para el arpón").withStyle(ChatFormatting.RED), true);
            return;
        }
        lado = -lado;
        Vec3 mira = p.getLookAngle(), desde = position().add(new Vec3(1.2 * lado, 0.95, 1.4).yRot(-getYRot() * Mth.DEG_TO_RAD));
        // que se cruce con lo que mira, no que vaya en paralelo
        Vec3 fin = p.getEyePosition().add(mira.scale(40));
        ArponEntity a = new ArponEntity(EspacioRegistro.ARPON.get(), server);
        a.lanzar(p, desde, fin.subtract(desde).normalize(), 2.7f, 16, 6);
        server.addFreshEntity(a);
        server.sendParticles(ParticleTypes.BUBBLE, desde.x, desde.y, desde.z, 20, 0.15, 0.15, 0.15, 0.2);
        server.playSound(null, getX(), getY(), getZ(), EspacioRegistro.SON_ARPON.get(), SoundSource.PLAYERS, 1.2f, 0.8f);
    }

    /** Funde el hielo que hay por ese lado. Por debajo del nivel del mar queda agua; por encima, el hueco. */
    public int fundir(ServerLevel server, Vec3 hacia) {
        Vec3 d = hacia.lengthSqr() > 4 ? hacia.normalize() : hacia;
        AABB caja = getBoundingBox().move(d.x * 0.7, d.y * 0.7, d.z * 0.7).inflate(d.x == 0 && d.z == 0 ? 0.05 : 0.12, 0, d.x == 0 && d.z == 0 ? 0.05 : 0.12);
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(BlockPos.containing(caja.minX, caja.minY, caja.minZ), BlockPos.containing(caja.maxX, caja.maxY, caja.maxZ))) {
            BlockState st = server.getBlockState(q);
            if (!st.is(Europa.HIELOS) || getFirstPassenger() instanceof Player p && !server.mayInteract(p, q) || !gastar(FUNDIR))
                continue;
            boolean mojado = Europa.es(server) ? q.getY() < Europa.MAR : server.getFluidState(q.above()).is(FluidTags.WATER) || server.getFluidState(q.below()).is(FluidTags.WATER);
            server.setBlock(q, mojado ? Blocks.WATER.defaultBlockState() : Blocks.AIR.defaultBlockState(), 3);
            if (n++ % 3 == 0)
                server.sendParticles(mojado ? ParticleTypes.BUBBLE_POP : ParticleTypes.CLOUD, q.getX() + 0.5, q.getY() + 0.5, q.getZ() + 0.5, 3, 0.4, 0.4, 0.4, 0.03);
        }
        if (n > 0 && random.nextInt(2) == 0)
            server.playSound(null, getX(), getY(), getZ(), SoundEvents.FIRE_EXTINGUISH, SoundSource.NEUTRAL, 0.35f, 0.7f + random.nextFloat() * 0.3f);
        return n;
    }

    // ------------------------------------------------------------------ lo que se ve

    private void ver() {
        if (tickCount <= 1) {
            xVisto = getX();
            yVisto = getY();
            zVisto = getZ();
            yawVisto = getYRot();
        }
        double dx = getX() - xVisto, dy = getY() - yVisto, dz = getZ() - zVisto;
        float gira = Mth.wrapDegrees(getYRot() - yawVisto), rad = getYRot() * Mth.DEG_TO_RAD;
        xVisto = getX();
        yVisto = getY();
        zVisto = getZ();
        yawVisto = getYRot();
        heliceAntes = helice;
        cabeceoAntes = cabeceo;
        ladeoAntes = ladeo;
        if (sacude > 0)
            sacude--;
        if (calor > 0)
            calor--;
        double v = Math.sqrt(dx * dx + dy * dy + dz * dz);
        if (v > 4)
            return;
        rapidez = (float) v;
        double delante = -Mth.sin(rad) * dx + Mth.cos(rad) * dz;
        helice += (float) (v * 160 + (isVehicle() && getEnergia() > 0 ? 4 : 0));
        cabeceo += (Mth.clamp((float) (delante * 26 - dy * 30), -16, 16) - cabeceo) * 0.12f;
        ladeo += (Mth.clamp(gira * 2.2f, -12, 12) - ladeo) * 0.12f;
        com.voltaje.espacio.client.BatiscafoCliente.efectos(this, dx, dy, dz);
    }

    public float helice(float pt) {
        return Mth.lerp(pt, heliceAntes, helice);
    }

    public float cabeceo(float pt) {
        return Mth.lerp(pt, cabeceoAntes, cabeceo);
    }

    public float ladeo(float pt) {
        return Mth.lerp(pt, ladeoAntes, ladeo);
    }

    public float rapidez() {
        return rapidez;
    }

    public boolean faros() {
        return isVehicle() && getEnergia() > 0;
    }

    @Override
    public AABB getBoundingBoxForCulling() {
        return getBoundingBox().inflate(6, 2, 6);
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        tag.putInt("Casco", getVida());
        tag.putInt("Aire", getAire());
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setEnergia(tag.getInt("Energia"));
        setVida(tag.contains("Casco") ? tag.getInt("Casco") : CASCO);
        setAire(tag.contains("Aire") ? tag.getInt("Aire") : AIRE);
    }
}
