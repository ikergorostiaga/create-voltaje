package com.voltaje.defensa.vehiculo;

import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeItems;
import com.voltaje.defensa.Danos;
import com.voltaje.item.ObjetoConEnergia;

import net.minecraft.ChatFormatting;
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
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.entity.PartEntity;

/**
 * Lo común a los vehículos (mecha, tanque, helicóptero, submarino, platillo y barco): batería, blindaje, dos armas con su munición, y que protegen al que va dentro. Si se
 * quedan sin blindaje no desaparecen: se averían, y hay que repararlos con acero o en la estación.
 */
public abstract class VehiculoBlindado extends Entity {

    private static final EntityDataAccessor<Integer> ENERGIA = dato();
    private static final EntityDataAccessor<Integer> VIDA = dato();
    private static final EntityDataAccessor<Integer> BALAS = dato();
    private static final EntityDataAccessor<Integer> PESADA = dato();
    /** Suben con cada disparo, para que el juego de cada jugador dibuje el fogonazo. */
    private static final EntityDataAccessor<Integer> TIROS = dato();
    private static final EntityDataAccessor<Integer> TIROS_PESADA = dato();

    /** Balas que da cada caja, y lo que arregla cada lingote de acero. */
    private static final int POR_CAJA = 10, POR_LINGOTE = 30;

    /** Los de la estación de carga, en el orden de sus nombres. */
    public static final int MECHA = 1, TANQUE = 2, HELICOPTERO = 3, SUBMARINO = 4, PLATILLO = 5, BARCO = 6;

    protected float velocidad = 0;
    /** 1 si el que conduce quiere subir, -1 si quiere bajar (solo en su juego). */
    public int subir = 0;
    private int gatillo = 0, gatilloPesada = 0;
    protected int espera = 0, esperaPesada = 0;
    @Nullable
    private Player quienDispara, quienPesada;
    private double xAntes, zAntes;

    /** Solo en el cliente. */
    private int tiroEn = -1000, tiroPesadaEn = -1000;
    private int pasos = 0;
    private double metaX, metaY, metaZ;
    private float metaGiro;
    /** Lo que ha andado (en bloques, hacia delante): mueve las patas y las orugas. */
    public float andado, andadoAntes;
    /** De 0 (parado) a 1 (andando). */
    public float marcha, marchaAntes;

    protected VehiculoBlindado(EntityType<? extends VehiculoBlindado> type, Level level) {
        super(type, level);
    }

    private static EntityDataAccessor<Integer> dato() {
        return SynchedEntityData.defineId(VehiculoBlindado.class, EntityDataSerializers.INT);
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ENERGIA, 0).define(VIDA, vidaMaxima()).define(BALAS, 0).define(PESADA, 0).define(TIROS, 0).define(TIROS_PESADA, 0);
    }

    // ------------------------------------------------------------------ lo que cambia en cada uno

    public abstract int vidaMaxima();

    public abstract int capacidad();

    /** Lo que gasta cada tick al moverse. */
    protected abstract int feAlMoverse();

    public abstract int balasMaximas();

    public abstract int pesadaMaxima();

    /** La munición del arma pesada: misiles u obuses. */
    public abstract Item municionPesada();

    public abstract String nombrePesada();

    protected abstract Item objeto();

    /** Qué vehículo es ({@link #MECHA}...). */
    public abstract int tipo();

    /** Lo que se dice al subir. El %s es la tecla de bajar. */
    protected String consejo() {
        return "Clic izquierdo y clic derecho para disparar. Agáchate para salir";
    }

    /** Si gasta aunque no se mueva. */
    protected boolean gastaQuieto() {
        return false;
    }

    protected abstract void conducir(LivingEntity piloto);

    protected abstract void dispararBalas(ServerLevel server, Player p);

    protected abstract void dispararPesada(ServerLevel server, Player p);

    /** Quién maneja cada arma: las órdenes de los demás no cuentan. */
    protected abstract boolean manejaBalas(Player p);

    protected abstract boolean manejaPesada(Player p);

    /** Si a ese jugador los clics le disparan las armas del vehículo (los pasajeros usan las suyas). */
    public boolean lleva(Player p) {
        return manejaBalas(p) || manejaPesada(p);
    }

    // ------------------------------------------------------------------ datos

    public int getEnergia() {
        return entityData.get(ENERGIA);
    }

    public void setEnergia(int fe) {
        entityData.set(ENERGIA, Mth.clamp(fe, 0, capacidad()));
    }

    protected boolean gastar(int fe) {
        if (getEnergia() < fe)
            return false;
        setEnergia(getEnergia() - fe);
        return true;
    }

    /** Devuelve cuánto ha entrado. */
    public int cargar(int fe) {
        int entra = Math.max(0, Math.min(fe, capacidad() - getEnergia()));
        setEnergia(getEnergia() + entra);
        return entra;
    }

    public int getVida() {
        return entityData.get(VIDA);
    }

    public void setVida(int v) {
        entityData.set(VIDA, Mth.clamp(v, 0, vidaMaxima()));
    }

    public boolean averiado() {
        return getVida() <= 0;
    }

    public int getBalas() {
        return entityData.get(BALAS);
    }

    protected void setBalas(int n) {
        entityData.set(BALAS, Mth.clamp(n, 0, balasMaximas()));
    }

    public int getPesada() {
        return entityData.get(PESADA);
    }

    protected void setPesada(int n) {
        entityData.set(PESADA, Mth.clamp(n, 0, pesadaMaxima()));
    }

    /** Cuántos ticks hace del último disparo (para dibujarlo). */
    public float edadTiro(float pt) {
        return tickCount - tiroEn + pt;
    }

    public float edadPesada(float pt) {
        return tickCount - tiroPesadaEn + pt;
    }

    protected void avisarTiro() {
        entityData.set(TIROS, entityData.get(TIROS) + 1);
    }

    protected void avisarPesada() {
        entityData.set(TIROS_PESADA, entityData.get(TIROS_PESADA) + 1);
    }

    @Override
    public void onSyncedDataUpdated(EntityDataAccessor<?> dato) {
        super.onSyncedDataUpdated(dato);
        if (!level().isClientSide || firstTick)
            return;
        if (dato == TIROS)
            tiroEn = tickCount;
        else if (dato == TIROS_PESADA)
            tiroPesadaEn = tickCount;
    }

    // ------------------------------------------------------------------ subir, cargar y recoger

    @Override
    @Nullable
    public LivingEntity getControllingPassenger() {
        return !averiado() && getFirstPassenger() instanceof Player p ? p : null;
    }

    @Override
    public boolean isPickable() {
        return !isRemoved();
    }

    @Override
    public boolean canBeCollidedWith() {
        return false;
    }

    @Override
    public InteractionResult interact(Player p, InteractionHand mano) {
        ItemStack s = p.getItemInHand(mano);
        boolean balas = s.is(com.voltaje.defensa.DefensaItems.BALAS.get()), pesada = s.is(municionPesada()), acero = s.is(VoltajeItems.LINGOTE_ACERO.get());
        if (balas || pesada || acero) {
            if (!level().isClientSide)
                meter(p, s, balas, pesada);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (p.isSecondaryUseActive()) {
            if (isVehicle())
                return InteractionResult.PASS;
            if (!level().isClientSide)
                recoger(p);
            return InteractionResult.sidedSuccess(level().isClientSide);
        }
        if (!canAddPassenger(p) || hasPassenger(p))
            return InteractionResult.PASS;
        if (!level().isClientSide) {
            if (averiado()) {
                avisar(p, "Está averiado: repáralo con lingotes de acero o llévalo a su estación", ChatFormatting.RED);
                return InteractionResult.CONSUME;
            }
            if (getPassengers().isEmpty())
                p.setYRot(getYRot());
            String consejo = consejo();
            p.startRiding(this);
            if (getEnergia() <= 0)
                avisar(p, "No tiene batería: llévalo a su estación de carga", ChatFormatting.RED);
            else
                p.displayClientMessage(Component.literal(consejo.contains("%s") ? consejo.substring(0, consejo.indexOf("%s")) : consejo).withStyle(ChatFormatting.AQUA)
                        .append(consejo.contains("%s") ? Component.keybind("key.voltaje_defensa.bajar") : Component.empty())
                        .append(consejo.contains("%s") ? consejo.substring(consejo.indexOf("%s") + 2) : ""), true);
        }
        return InteractionResult.sidedSuccess(level().isClientSide);
    }

    protected static void avisar(Player p, String texto, ChatFormatting color) {
        p.displayClientMessage(Component.literal(texto).withStyle(color), true);
    }

    private void meter(Player p, ItemStack s, boolean balas, boolean pesada) {
        int hueco = balas ? (balasMaximas() - getBalas()) / POR_CAJA : pesada ? pesadaMaxima() - getPesada()
                : (vidaMaxima() - getVida() + POR_LINGOTE - 1) / POR_LINGOTE;
        // los lingotes, de uno en uno
        int n = Math.min(balas || pesada ? s.getCount() : 1, hueco);
        if ((balas || pesada) && balasMaximas() == 0) {
            avisar(p, "No usa munición: dispara con su batería", ChatFormatting.GOLD);
            return;
        }
        if (n <= 0) {
            avisar(p, balas || pesada ? "Ya va lleno de munición" : "El blindaje está entero", ChatFormatting.GOLD);
            return;
        }
        if (balas)
            setBalas(getBalas() + n * POR_CAJA);
        else if (pesada)
            setPesada(getPesada() + n);
        else
            setVida(getVida() + POR_LINGOTE);
        s.consume(n, p);
        level().playSound(null, getX(), getY(), getZ(), balas || pesada ? SoundEvents.ARMOR_EQUIP_IRON.value() : SoundEvents.ANVIL_USE,
                SoundSource.PLAYERS, 0.8f, 1.1f);
        avisar(p, balas ? "Balas: " + getBalas() + " / " + balasMaximas() : pesada ? nombrePesada() + ": " + getPesada() + " / " + pesadaMaxima()
                : "Blindaje: " + getVida() + " / " + vidaMaxima(), ChatFormatting.GREEN);
    }

    /** Vuelve a ser un objeto, con su energía, su munición y su blindaje. */
    private void recoger(Player p) {
        if (isRemoved())
            return;
        ItemStack s = new ItemStack(objeto());
        ObjetoConEnergia.setEnergia(s, getEnergia());
        CompoundTag t = new CompoundTag();
        guardar(t);
        s.set(DataComponents.CUSTOM_DATA, CustomData.of(t));
        if (!p.getInventory().add(s))
            spawnAtLocation(s);
        discard();
    }

    /** Si cabe donde lo han puesto (o un poco más arriba, por si hay hierba o un escalón al lado). */
    public boolean acomodar(@Nullable Player p) {
        if (level().noCollision(this))
            return true;
        setPos(getX(), getY() + 1, getZ());
        return level().noCollision(this);
    }

    /** Al ponerlo desde el objeto. */
    void desdeObjeto(ItemStack s) {
        setEnergia(ObjetoConEnergia.energia(s));
        CustomData d = s.get(DataComponents.CUSTOM_DATA);
        if (d != null)
            leer(d.copyTag());
    }

    // ------------------------------------------------------------------ daño

    @Override
    public boolean hurt(DamageSource source, float amount) {
        if (isInvulnerableTo(source) || level().isClientSide || isRemoved())
            return false;
        // los jugadores no lo estropean: para recogerlo, agachado y clic derecho
        if (source.getEntity() instanceof Player || source.is(DamageTypes.IN_WALL) || source.is(DamageTypes.CRAMMING) || source.is(DamageTypes.FALL))
            return false;
        danar(amount);
        return true;
    }

    /** El blindaje se come el golpe, también los que iban para el que va dentro. */
    public void danar(float cuanto) {
        if (averiado() || !(level() instanceof ServerLevel server))
            return;
        setVida(getVida() - Math.max(1, Math.round(cuanto * 0.6f)));
        server.sendParticles(ParticleTypes.CRIT, getX(), getY() + getBbHeight() * 0.6, getZ(), 8, getBbWidth() / 3, 0.4, getBbWidth() / 3, 0.2);
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.IRON_GOLEM_HURT, SoundSource.PLAYERS, 0.8f, 0.7f);
        if (averiado()) {
            velocidad = 0;
            Danos.efectoExplosion(server, position().add(0, getBbHeight() * 0.6, 0), 1.3f);
            for (Entity e : getPassengers())
                if (e instanceof Player p)
                    avisar(p, "¡Se ha averiado! Repáralo con lingotes de acero o en su estación", ChatFormatting.RED);
            ejectPassengers();
        }
    }

    @Override
    public boolean fireImmune() {
        return true;
    }

    // ------------------------------------------------------------------ cada tick

    /** El jugador tiene apretado un botón (llega de su juego cada tick). */
    public void apretar(Player p, boolean pesada) {
        if (pesada && manejaPesada(p)) {
            gatilloPesada = 4;
            quienPesada = p;
        } else if (!pesada && manejaBalas(p)) {
            gatillo = 4;
            quienDispara = p;
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (isControlledByLocalInstance() && getControllingPassenger() != null) {
            pasos = 0;
            conducir(getControllingPassenger());
        } else if (!level().isClientSide && getControllingPassenger() == null) {
            velocidad *= 0.8f;
            mover(0, 0);
        } else if (level().isClientSide)
            suave();
        double dx = getX() - xAntes, dz = getZ() - zAntes;
        xAntes = getX();
        zAntes = getZ();
        if (level() instanceof ServerLevel server)
            servidor(server, dx, dz);
        else {
            andadoAntes = andado;
            float yaw = getYRot() * Mth.DEG_TO_RAD;
            if (tickCount > 2 && dx * dx + dz * dz < 9)
                andado += avance(dx, dz, yaw);
            marchaAntes = marcha;
            marcha += (Math.min(1, Math.abs(andado - andadoAntes) / 0.12f) - marcha) * 0.25f;
            if (getVida() < vidaMaxima() / 3 && random.nextInt(averiado() ? 2 : 6) == 0)
                level().addParticle(ParticleTypes.LARGE_SMOKE, getX() + (random.nextDouble() - 0.5) * getBbWidth() * 0.6, getY() + getBbHeight() * 0.8,
                        getZ() + (random.nextDouble() - 0.5) * getBbWidth() * 0.6, 0, 0.06, 0);
        }
    }

    /** Cuánto mueve las patas o las orugas ese desplazamiento. */
    protected float avance(double dx, double dz, float yaw) {
        return (float) (-Mth.sin(yaw) * dx + Mth.cos(yaw) * dz);
    }

    private void servidor(ServerLevel server, double dx, double dz) {
        double v2 = dx * dx + dz * dz;
        boolean seMueve = isVehicle() && v2 > 0.0004 && v2 < 9;
        if (!seMueve && isVehicle() && gastaQuieto())
            setEnergia(getEnergia() - feAlMoverse());
        if (seMueve) {
            setEnergia(getEnergia() - feAlMoverse());
            atropellar(server, Math.sqrt(v2));
            sonar(server);
        }
        if (espera > 0)
            espera--;
        if (esperaPesada > 0)
            esperaPesada--;
        if (gatillo > 0 && --gatillo >= 0 && espera <= 0 && quienDispara != null && hasPassenger(quienDispara) && !averiado()) {
            if (getBalas() <= 0)
                recargar(quienDispara, false);
            if (getBalas() > 0)
                dispararBalas(server, quienDispara);
            else
                seco(server);
        }
        if (gatilloPesada > 0 && --gatilloPesada >= 0 && esperaPesada <= 0 && quienPesada != null && hasPassenger(quienPesada) && !averiado()) {
            if (getPesada() <= 0)
                recargar(quienPesada, true);
            if (getPesada() > 0)
                dispararPesada(server, quienPesada);
            else {
                esperaPesada = 15;
                seco(server);
            }
        }
    }

    protected abstract void sonar(ServerLevel server);

    private void seco(ServerLevel server) {
        espera = 10;
        server.playSound(null, getX(), getY(), getZ(), SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.6f, 1.4f);
    }

    /** Sin munición, coge la que lleve encima el que dispara. */
    private void recargar(Player p, boolean pesada) {
        Item item = pesada ? municionPesada() : com.voltaje.defensa.DefensaItems.BALAS.get();
        for (int i = 0; i < p.getInventory().getContainerSize(); i++) {
            ItemStack s = p.getInventory().getItem(i);
            if (!s.is(item))
                continue;
            int n = Math.min(s.getCount(), pesada ? pesadaMaxima() : balasMaximas() / POR_CAJA);
            if (pesada)
                setPesada(n);
            else
                setBalas(n * POR_CAJA);
            s.shrink(n);
            return;
        }
    }

    /** Pisa o embiste a los enemigos que pilla. */
    private void atropellar(ServerLevel server, double rapidez) {
        if (tickCount % 8 != 0 || rapidez < 0.08)
            return;
        for (LivingEntity e : server.getEntitiesOfClass(LivingEntity.class, getBoundingBox().inflate(0.25, 0, 0.25), x -> x instanceof Enemy && x.isAlive())) {
            Danos.golpear(server, e, (float) Math.min(12, 25 * rapidez), getFirstPassenger() instanceof Player p ? p.getUUID() : null);
            e.knockback(0.7, getX() - e.getX(), getZ() - e.getZ());
        }
    }

    protected void mover(double vx, double vz) {
        double vy = onGround() ? -0.04 : isInWater() ? -0.12 : Math.max(-2.0, getDeltaMovement().y - 0.08);
        setDeltaMovement(vx, vy, vz);
        move(MoverType.SELF, getDeltaMovement());
        if (horizontalCollision)
            velocidad *= 0.5f;
    }

    // ------------------------------------------------------------------ ayudas para disparar

    /** A dónde apunta ese jugador: hasta el primer bloque, o hasta el final. */
    protected Vec3 mira(Player p, double alcance) {
        Vec3 ojo = p.getEyePosition(), fin = ojo.add(p.getViewVector(1).scale(alcance));
        BlockHitResult b = level().clip(new ClipContext(ojo, fin, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, p));
        return b.getType() == HitResult.Type.MISS ? fin : b.getLocation();
    }

    /** Lo primero vivo que hay entre el ojo y ese punto. */
    @Nullable
    protected LivingEntity enLaMira(Player p, Vec3 fin) {
        Vec3 ojo = p.getEyePosition();
        EntityHitResult dado = ProjectileUtil.getEntityHitResult(level(), p, ojo, fin, new AABB(ojo, fin).inflate(1),
                e -> (e instanceof LivingEntity || e instanceof PartEntity<?>) && e.isAlive() && e != p && e.isPickable() && !hasPassenger(e)
                        && !(e instanceof PartEntity<?> trozo && trozo.getParent() == this)
                        && !(e instanceof Player o && !p.canHarmPlayer(o)), 0.35f);
        // de los que tienen varias partes (el Gusano, el Titán, el dragón), el entero
        Entity e = dado == null ? null : dado.getEntity() instanceof PartEntity<?> parte ? parte.getParent() : dado.getEntity();
        return e instanceof LivingEntity vivo ? vivo : null;
    }

    /** Una bala: da a lo primero vivo que haya en la mira. */
    protected void bala(ServerLevel server, Player p, double alcance, float dano) {
        Vec3 fin = mira(p, alcance);
        LivingEntity e = enLaMira(p, fin);
        if (e != null) {
            Danos.golpear(server, e, dano, p.getUUID());
            Vec3 c = e.getBoundingBox().getCenter();
            server.sendParticles(ParticleTypes.CRIT, c.x, c.y, c.z, 4, 0.15, 0.2, 0.15, 0.1);
        } else {
            server.sendParticles(ParticleTypes.SMOKE, fin.x, fin.y, fin.z, 2, 0.05, 0.05, 0.05, 0.01);
            Danos.enBloque(server, fin, p.getViewVector(1), dano, p.getUUID());
        }
    }

    @Nullable
    protected static UUID id(@Nullable Player p) {
        return p == null ? null : p.getUUID();
    }

    // ------------------------------------------------------------------ movimiento suave en los juegos de los demás

    @Override
    public void lerpTo(double x, double y, double z, float yaw, float pitch, int n) {
        metaX = x;
        metaY = y;
        metaZ = z;
        metaGiro = yaw;
        pasos = 3;
    }

    private void suave() {
        if (pasos <= 0)
            return;
        double f = 1.0 / pasos;
        setPos(getX() + (metaX - getX()) * f, getY() + (metaY - getY()) * f, getZ() + (metaZ - getZ()) * f);
        setYRot(getYRot() + Mth.wrapDegrees(metaGiro - getYRot()) * (float) f);
        pasos--;
    }

    // ------------------------------------------------------------------ guardar

    private void guardar(CompoundTag t) {
        t.putInt("Vida", getVida());
        t.putInt("Balas", getBalas());
        t.putInt("Pesada", getPesada());
    }

    private void leer(CompoundTag t) {
        if (t.contains("Vida"))
            setVida(t.getInt("Vida"));
        setBalas(t.getInt("Balas"));
        setPesada(t.getInt("Pesada"));
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("Energia", getEnergia());
        guardar(tag);
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        setEnergia(tag.getInt("Energia"));
        leer(tag);
    }
}
