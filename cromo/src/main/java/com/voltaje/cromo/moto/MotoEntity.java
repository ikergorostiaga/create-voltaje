package com.voltaje.cromo.moto;

import java.util.ArrayList;
import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.voltaje.accion.Acelerable;
import com.voltaje.vehiculo.Mejorable;
import com.voltaje.cromo.CromoItems;
import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;
import com.voltaje.cromo.cuerpo.Armas;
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
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * La moto de neón: dos plazas, se tumba en las curvas y, con el turbo, deja detrás un muro de luz que corta a los enemigos que lo cruzan.
 * La mueve el juego del que conduce; la batería, los atropellos y el muro los lleva el servidor. Los pandilleros también saben llevarla.
 */
public class MotoEntity extends Entity implements Acelerable, IEnergyStorage, Mejorable {

    public static final int CAPACIDAD = 300_000, GASTO = 20, GASTO_TURBO = 120;
    /** Lo más deprisa que va, en bloques por tick: sin turbo y con él. */
    public static final float VELOCIDAD = 1.0f, TURBO_VELOCIDAD = 1.6f;
    /** Los ticks que dura el muro de luz, y lo alto que es. */
    public static final int VIDA_ESTELA = 70;
    public static final float ALTO_ESTELA = 0.95f, RADIO_RUEDA = 0.44f, EJE_DELANTE = 0.92f, EJE_DETRAS = -0.8f;

    private static final EntityDataAccessor<Integer> ENERGIA = SynchedEntityData.defineId(MotoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> COLOR = SynchedEntityData.defineId(MotoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MEJORAS = SynchedEntityData.defineId(MotoEntity.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Boolean> TURBO = SynchedEntityData.defineId(MotoEntity.class, EntityDataSerializers.BOOLEAN);

    /** Un trozo del muro de luz: dónde, cuándo salió y si está unido al anterior. */
    public record Punto(double x, double y, double z, int nace, boolean unido) {
    }

    private final List<Punto> estela = new ArrayList<>();
    private boolean dejaba = false;
    private float velocidad = 0, giro = 0;
    private double vx = 0, vz = 0;
    private double xAntes, yAntes, zAntes;
    private int pasosLerp = 0;
    private double lerpX, lerpY, lerpZ, lerpYaw;
    /** De una banda: mientras nadie se la robe, desaparece con ellos. */
    private boolean deBanda = false;
    /** Aparcada en una guarida: no desaparece, pero sigue siendo robarla. */
    private boolean aparcada = false;
    private int pasada = 0, atasco = 0;
    @Nullable
    private LivingEntity ultimo;

    // lo que se ve
    private float rodado, rodadoAntes, tumbada, tumbadaAntes, manillar, manillarAntes, morro, morroAntes, bache, bacheAntes, rapidez, yawVisto;
    private double xVisto, yVisto, zVisto;

    public MotoEntity(EntityType<? extends MotoEntity> type, Level level) {
        super(type, level);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ENERGIA, 0);
        builder.define(COLOR, DyeColor.MAGENTA.getId());
        builder.define(TURBO, false);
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

    /** Lo más que corre con el turbo puesto. */
    public float turboMaximo() {
        return TURBO_VELOCIDAD * (1 + 0.06f * nivel(Mejora.MOTOR) + 0.07f * nivel(Mejora.TURBO));
    }

    // ------------------------------------------------------------------ batería y color

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, capacidad()));
    }

    public DyeColor getColor() {
        return DyeColor.byId(entityData.get(COLOR));
    }

    public void setColor(DyeColor c) {
        entityData.set(COLOR, c.getId());
    }

    /** El color de sus luces: el del tinte, pero de neón (muy vivo y nunca negro). */
    public int luces() {
        return neon(getColor());
    }

    public static int neon(DyeColor c) {
        return switch (c) {
            case WHITE -> 0xF2FAFF;
            case LIGHT_GRAY -> 0xB8D4E8;
            case GRAY -> 0x7F9DB8;
            case BLACK -> 0x6A4BFF;
            case BROWN -> 0xFFB060;
            case RED -> 0xFF2436;
            case ORANGE -> 0xFF7A14;
            case YELLOW -> 0xFFE81E;
            case LIME -> 0x8CFF1E;
            case GREEN -> 0x1EFF6E;
            case CYAN -> 0x1EF0FF;
            case LIGHT_BLUE -> 0x3CB4FF;
            case BLUE -> 0x2E5BFF;
            case PURPLE -> 0xA03CFF;
            case MAGENTA -> 0xFF32C8;
            case PINK -> 0xFF8CD2;
        };
    }

    /** La pintura: el mismo color, más oscuro, para que se vean los neones. */
    public static int pintura(DyeColor c) {
        int n = c.getTextureDiffuseColor(), r = 0;
        for (int i = 0; i <= 16; i += 8)
            r |= Math.round(16 + (n >> i & 255) * 0.52f) << i;
        return r;
    }

    public boolean turbo() {
        return entityData.get(TURBO);
    }

    /** Lo pide el juego del que conduce. */
    public void pedirTurbo(boolean si) {
        entityData.set(TURBO, si && getEnergia() >= GASTO_TURBO);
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

    // ------------------------------------------------------------------ subirse y recogerla

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return getFirstPassenger() instanceof LivingEntity e && (e instanceof Player || e instanceof Mob) ? e : null;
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
        boolean detras = getPassengers().indexOf(e) > 0;
        return new Vec3(0, detras ? 0.86 : 0.7, detras ? -0.78 : -0.2).yRot(-getYRot() * Mth.DEG_TO_RAD);
    }

    @Override
    protected void positionRider(Entity e, MoveFunction poner) {
        super.positionRider(e, poner);
        if (level().isClientSide && e instanceof Player) {
            e.setYRot(e.getYRot() + giro);
            e.setYHeadRot(e.getYHeadRot() + giro);
        }
        if (e instanceof LivingEntity l) {
            l.setYBodyRot(getYRot());
            // a los jugadores no: su cabeza es también su cámara, y tirar de ella cada tick la vuelve loca (el tope se lo pone MotoCliente, solo al dibujarlos)
            float d = Mth.wrapDegrees(l.getYHeadRot() - getYRot());
            if (!(e instanceof Player) && Math.abs(d) > 85)
                l.setYHeadRot(getYRot() + Mth.clamp(d, -85, 85));
        }
    }

    @Override
    public Vec3 getDismountLocationForPassenger(LivingEntity v) {
        for (int lado : new int[] { 1, -1 }) {
            Vec3 p = position().add(new Vec3(1.1 * lado, 0.1, 0).yRot(-getYRot() * Mth.DEG_TO_RAD));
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
        if (s.getItem() instanceof DyeItem t && t.getDyeColor() != getColor()) {
            if (!cliente) {
                setColor(t.getDyeColor());
                s.consume(1, p);
                level().playSound(null, blockPosition(), SoundEvents.DYE_USE, SoundSource.PLAYERS, 1, 1);
            }
            return InteractionResult.sidedSuccess(cliente);
        }
        if (getFirstPassenger() instanceof Mob || !canAddPassenger(p) || hasPassenger(p) || p.isSecondaryUseActive())
            return InteractionResult.PASS;
        if (!cliente) {
            boolean solo = !isVehicle();
            p.setYRot(getYRot());
            p.startRiding(this);
            LogrosCromo.dar(p, deBanda || aparcada ? "moto_robada" : "moto");
            deBanda = aparcada = false;
            level().playSound(null, blockPosition(), CromoRegistro.SON_MOTO_ARRANCA.get(), SoundSource.NEUTRAL, 0.8f, 1);
            if (getEnergia() <= 0 && solo)
                p.displayClientMessage(Component.literal("Sin batería: acércala a un Poste de carga").withStyle(ChatFormatting.GOLD), true);
        }
        return InteractionResult.sidedSuccess(cliente);
    }

    @Override
    public boolean hurt(DamageSource source, float cuanto) {
        if (isInvulnerableTo(source))
            return false;
        // con alguien encima, los golpes son para el que va montado
        if (!level().isClientSide && source.getEntity() instanceof Player p && !isVehicle() && !isRemoved()) {
            ItemStack s = objeto();
            if (!p.getInventory().add(s))
                spawnAtLocation(s);
            discard();
        }
        return true;
    }

    private ItemStack objeto() {
        ItemStack s = CromoItems.MOTO.asStack();
        ObjetoConEnergia.setEnergia(s, getEnergia());
        s.set(DataComponents.BASE_COLOR, getColor());
        Mejorable.guardar(s, mejoras());
        if (hasCustomName())
            s.set(DataComponents.CUSTOM_NAME, getCustomName());
        return s;
    }

    @Override
    public ItemStack getPickResult() {
        return CromoItems.MOTO.asStack();
    }

    /** Aparcada en una guarida, o con un pandillero encima. */
    public void deBanda(DyeColor color, boolean seVa) {
        setColor(color);
        setEnergia(CAPACIDAD / 4 + random.nextInt(CAPACIDAD / 2));
        deBanda = seVa;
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
                velocidad *= 0.9f;
                vx *= 0.8;
                vz *= 0.8;
                mover();
            }
        } else if (pasosLerp > 0) {
            lerpPositionAndRotationStep(pasosLerp--, lerpX, lerpY, lerpZ, lerpYaw, 0);
            giro = Mth.wrapDegrees(getYRot() - antes);
        }
        estela();
        if (level() instanceof ServerLevel server)
            servidor(server);
        else
            ver();
        xAntes = getX();
        yAntes = getY();
        zAntes = getZ();
    }

    /** Con el turbo va dejando el muro de luz, y el trozo más viejo se apaga. */
    private void estela() {
        int ahora = tickCount;
        estela.removeIf(p -> ahora - p.nace > VIDA_ESTELA);
        double dx = getX() - xAntes, dz = getZ() - zAntes, d = dx * dx + dz * dz;
        boolean deja = turbo() && isVehicle() && d > 0.09 && d < 25;
        if (deja) {
            float rad = getYRot() * Mth.DEG_TO_RAD;
            estela.add(new Punto(getX() + Mth.sin(rad) * 0.95, getY() + 0.04, getZ() - Mth.cos(rad) * 0.95, ahora, dejaba));
        }
        dejaba = deja;
    }

    public List<Punto> getEstela() {
        return estela;
    }

    private void servidor(ServerLevel server) {
        double dx = getX() - xAntes, dz = getZ() - zAntes, v = Math.sqrt(dx * dx + dz * dz);
        LivingEntity piloto = getControllingPassenger();
        if (piloto != null)
            ultimo = piloto;
        if (piloto != null && v > 0.02 && v < 5) {
            if (piloto instanceof Player)
                setEnergia(getEnergia() - (turbo() ? GASTO_TURBO : GASTO));
            if (v > 0.35)
                atropellar(server, piloto, new Vec3(dx, 0, dz), v);
        }
        if (turbo() && (piloto == null || getEnergia() <= 0))
            entityData.set(TURBO, false);
        if (tickCount % 2 == 0 && ultimo != null && estela.size() > 1)
            cortar(server);
        // la moto de una patrulla se va con ella
        if (deBanda && tickCount % 100 == 0 && !isVehicle() && server.getNearestPlayer(this, 96) == null)
            discard();
    }

    /** Lo que haya delante sale volando. */
    private void atropellar(ServerLevel server, LivingEntity piloto, Vec3 va, double v) {
        Vec3 u = va.scale(1 / v);
        AABB caja = getBoundingBox().inflate(0.35, 0, 0.35).expandTowards(u.scale(0.9));
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, caja, x -> !hasPassenger(x) && Armas.vale(piloto, x) && (piloto instanceof Player || x == ((Mob) piloto).getTarget()))) {
            if (x.invulnerableTime > 10 || !x.hurt(piloto instanceof Player p ? server.damageSources().playerAttack(p) : server.damageSources().mobAttack(piloto), (float) (3 + v * 13)))
                continue;
            double fuerza = (0.7 + v * 1.1) * (1 - x.getAttributeValue(net.minecraft.world.entity.ai.attributes.Attributes.KNOCKBACK_RESISTANCE));
            x.setDeltaMovement(u.x * fuerza, 0.35 + v * 0.35, u.z * fuerza);
            x.hurtMarked = true;
            server.playSound(null, x.blockPosition(), CromoRegistro.SON_GORILA.get(), SoundSource.NEUTRAL, 0.8f, 1.3f);
            server.sendParticles(ParticleTypes.CRIT, x.getX(), x.getY() + x.getBbHeight() * 0.5, x.getZ(), 12, 0.3, 0.3, 0.3, 0.3);
        }
    }

    /** El muro de luz corta a los enemigos del que lo dejó. */
    private void cortar(ServerLevel server) {
        AABB caja = null;
        for (Punto p : estela) {
            AABB a = new AABB(p.x, p.y, p.z, p.x, p.y + ALTO_ESTELA, p.z);
            caja = caja == null ? a : caja.minmax(a);
        }
        for (LivingEntity x : server.getEntitiesOfClass(LivingEntity.class, caja.inflate(0.6), x -> x.invulnerableTime <= 10 && !hasPassenger(x) && Armas.vale(ultimo, x)))
            for (int i = 1; i < estela.size(); i++) {
                Punto a = estela.get(i - 1), b = estela.get(i);
                if (!b.unido || tickCount - b.nace < 3 || x.getY() > b.y + ALTO_ESTELA || x.getY() + x.getBbHeight() < b.y)
                    continue;
                double ex = b.x - a.x, ez = b.z - a.z, l = ex * ex + ez * ez, t = l < 1e-6 ? 0 : Mth.clamp(((x.getX() - a.x) * ex + (x.getZ() - a.z) * ez) / l, 0, 1);
                double qx = a.x + ex * t - x.getX(), qz = a.z + ez * t - x.getZ(), r = 0.12 + x.getBbWidth() / 2;
                if (qx * qx + qz * qz > r * r)
                    continue;
                if (x.hurt(server.damageSources().indirectMagic(this, ultimo), 7)) {
                    x.igniteForTicks(40);
                    server.sendParticles(ParticleTypes.ELECTRIC_SPARK, x.getX(), x.getY() + 0.6, x.getZ(), 14, 0.25, 0.3, 0.25, 0.25);
                    server.playSound(null, x.blockPosition(), CromoRegistro.SON_LATIGO.get(), SoundSource.NEUTRAL, 0.6f, 1.4f);
                }
                break;
            }
    }

    private void conducir() {
        LivingEntity piloto = getControllingPassenger();
        if (piloto == null)
            return;
        float adelante, lado;
        boolean turbo;
        if (piloto instanceof Mob m) {
            float[] o = patrullar(m);
            adelante = o[0];
            lado = o[1];
            turbo = o[2] > 0;
            if (turbo != turbo())
                pedirTurbo(turbo);
        } else {
            adelante = getEnergia() > 0 ? piloto.zza : 0;
            lado = piloto.xxa;
            turbo = level().isClientSide && com.voltaje.cromo.client.MotoCliente.turbo(this, piloto) && adelante >= 0 && getEnergia() >= GASTO_TURBO;
        }
        float max = (turbo ? turboMaximo() : velocidadMaxima()) * (isInWater() ? 0.35f : 1);
        if (turbo)
            adelante = 1;
        if (adelante > 0)
            // sale fuerte y le cuesta más llegar arriba
            velocidad = velocidad > max ? Math.max(max, velocidad * 0.975f) : Math.min(max, velocidad + (turbo ? 0.05f : 0.03f) * motor() * (1.25f - velocidad / turboMaximo()));
        else if (adelante < 0)
            velocidad = Math.max(-0.2f, velocidad - (velocidad > 0 ? 0.05f : 0.012f));
        else
            velocidad *= 0.975f;
        if (Math.abs(velocidad) < 0.004f)
            velocidad = 0;
        float v = Math.abs(velocidad);
        // despacio gira en poco sitio; deprisa, más abierto. Frenando, derrapa
        boolean derrapa = adelante < 0 && velocidad > 0.35f && lado != 0;
        giro = -lado * Math.signum(velocidad) * Math.min(1, v / 0.12f) * Mth.lerp(Math.min(1, v / TURBO_VELOCIDAD), 5.6f, 3f) * ruedas() * (derrapa ? 1.7f : 1) * (onGround() ? 1 : 0.35f);
        setYRot(getYRot() + giro);
        float rad = getYRot() * Mth.DEG_TO_RAD;
        double agarre = !onGround() ? 0.06 : derrapa ? 0.09 : Math.min(0.9, 0.45 * ruedas());
        vx += (-Mth.sin(rad) * velocidad - vx) * agarre;
        vz += (Mth.cos(rad) * velocidad - vz) * agarre;
        mover();
    }

    /** Un pandillero: va a por su enemigo, pasa a su lado disparando y da la vuelta. Devuelve gas, giro y turbo. */
    private float[] patrullar(Mob m) {
        LivingEntity t = m.getTarget();
        if (t == null || !t.isAlive())
            return new float[] { 0, 0, 0 };
        Vec3 d = t.position().subtract(position());
        double lejos = d.horizontalDistance();
        float quiere = (float) Math.toDegrees(Math.atan2(-d.x, d.z)), falta = Mth.wrapDegrees(quiere - getYRot());
        if (pasada > 0) {
            pasada--;
            falta = 0;
        } else if (lejos < 4.5)
            pasada = 24;
        // contra una pared: marcha atrás un momento y a otro lado
        atasco = horizontalCollision ? Math.min(60, atasco + 3) : Math.max(0, atasco - 1);
        if (atasco > 30)
            return new float[] { -1, 1, 0 };
        return new float[] { velocidad > 0.62f && Math.abs(falta) > 40 ? 0 : 1, Mth.clamp(-falta / 12, -1, 1), lejos > 20 && Math.abs(falta) < 12 ? 1 : 0 };
    }

    private void mover() {
        double vy = onGround() ? -0.04 : Math.max(isInWater() ? -0.12 : -2, getDeltaMovement().y - 0.08);
        double x0 = getX(), z0 = getZ();
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision) {
            vx = getX() - x0;
            vz = getZ() - z0;
            velocidad *= 0.55f;
        }
    }

    @Override
    public void acelerar(double x, double z) {
        velocidad = Acelerable.empujada(velocidad, getYRot() * Mth.DEG_TO_RAD, x, z);
        vx += x * 0.12;
        vz += z * 0.12;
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

    // ------------------------------------------------------------------ lo que se ve

    private void ver() {
        if (tickCount <= 1) {
            xVisto = getX();
            yVisto = getY();
            zVisto = getZ();
            yawVisto = getYRot();
        }
        float rad = getYRot() * Mth.DEG_TO_RAD, gira = Mth.wrapDegrees(getYRot() - yawVisto), antes = rapidez;
        rapidez = (float) ((getX() - xVisto) * -Mth.sin(rad) + (getZ() - zVisto) * Mth.cos(rad));
        if (Math.abs(rapidez) > 4)
            rapidez = 0;
        double sube = getY() - yVisto;
        xVisto = getX();
        yVisto = getY();
        zVisto = getZ();
        yawVisto = getYRot();
        rodadoAntes = rodado;
        rodado += rapidez / RADIO_RUEDA * Mth.RAD_TO_DEG;
        manillarAntes = manillar;
        manillar += (Mth.clamp(-gira * 6, -30, 30) * (1 - Math.min(0.7f, Math.abs(rapidez))) - manillar) * 0.4f;
        // se tumba hacia dentro de la curva, más cuanto más corre
        tumbadaAntes = tumbada;
        tumbada += (Mth.clamp(gira * 13 * Math.min(1.2f, Math.abs(rapidez) * 1.4f), -46, 46) - tumbada) * 0.25f;
        // al acelerar fuerte levanta la rueda de delante, y al frenar se hunde
        morroAntes = morro;
        float quiere = Mth.clamp((rapidez - antes) * 260, -7, turbo() ? 24 : 12);
        if (!onGround())
            quiere = Mth.clamp((float) -sube * -14, -16, 14);
        morro += (quiere - morro) * (Math.abs(quiere) > Math.abs(morro) ? 0.3f : 0.12f);
        // los escalones se suben de golpe: aquí se suavizan
        bacheAntes = bache;
        if (onGround() && Math.abs(sube) > 0.2 && Math.abs(sube) < 1.3)
            bache -= (float) sube;
        if (Math.abs(bache) > 1.4f)
            bache = 0;
        bache *= 0.6f;
        com.voltaje.cromo.client.MotoCliente.efectos(this);
    }

    public float rodado(float pt) {
        return Mth.lerp(pt, rodadoAntes, rodado);
    }

    public float tumbada(float pt) {
        return Mth.lerp(pt, tumbadaAntes, tumbada);
    }

    public float manillar(float pt) {
        return Mth.lerp(pt, manillarAntes, manillar);
    }

    public float morro(float pt) {
        return Mth.lerp(pt, morroAntes, morro);
    }

    public float bache(float pt) {
        return Mth.lerp(pt, bacheAntes, bache);
    }

    public float rapidez() {
        return rapidez;
    }

    public boolean encendida() {
        return isVehicle() && getEnergia() > 0;
    }

    /** El muro de luz se ve aunque la moto ya esté lejos. */
    @Override
    public AABB getBoundingBoxForCulling() {
        AABB c = super.getBoundingBoxForCulling().inflate(1);
        for (Punto p : estela)
            c = c.minmax(new AABB(p.x, p.y, p.z, p.x, p.y + 1, p.z));
        return c;
    }

    @Override
    public boolean shouldRenderAtSqrDistance(double d) {
        return d < 128 * 128;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        tag.putInt("Color", entityData.get(COLOR));
        tag.putInt("Mejoras", mejoras());
        tag.putBoolean("DeBanda", deBanda);
        tag.putBoolean("Aparcada", aparcada);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        mejoras(tag.getInt("Mejoras"));
        setEnergia(tag.getInt("Energia"));
        if (tag.contains("Color"))
            setColor(DyeColor.byId(tag.getInt("Color")));
        deBanda = tag.getBoolean("DeBanda");
        aparcada = tag.getBoolean("Aparcada");
    }

    /** Un sitio donde dejarla: el bloque de encima del suelo. */
    public static MotoEntity poner(Level level, BlockPos p, float yaw) {
        MotoEntity m = CromoRegistro.MOTO.get().create(level);
        m.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, yaw, 0);
        m.xAntes = m.getX();
        m.zAntes = m.getZ();
        return m;
    }
}
