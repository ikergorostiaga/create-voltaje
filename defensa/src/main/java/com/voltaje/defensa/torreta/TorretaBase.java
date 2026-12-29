package com.voltaje.defensa.torreta;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeConfig;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.guerra.Guerras;
import com.voltaje.defensa.nucleo.GusanoEntity;
import com.voltaje.defensa.nucleo.Noche;
import com.voltaje.defensa.nucleo.NucleoBlockEntity;
import com.voltaje.defensa.nucleo.SaboteadorEntity;
import com.voltaje.granja.MaquinaGranja;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.NeutralMob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;

/**
 * Lo común a todas las torretas: buscar enemigos, apuntar, gastar energía y munición, las mejoras y los botones.
 * Cada torreta solo dice cómo dispara.
 */
public abstract class TorretaBase extends MaquinaGranja {

    /** A quién dispara. */
    public static final int MONSTRUOS = 0, EXTRANOS = 1;
    /** Estados que se enseñan en la pantalla, las gafas y el centro de mando. */
    public static final int REDSTONE = 0, APAGADA = 1, SIN_ENERGIA = 2, SIN_MUNICION = 3, DISPARANDO = 4, VIGILANDO = 5,
            SIN_BASE = 6, SIN_NADIE = 7, CON_ALGUIEN = 8, REPARANDO = 9, TODO_BIEN = 10, SABOTEADA = 11;
    public static final String[] ESTADOS = { "Apagada por redstone", "Apagada", "Sin energía", "Sin munición", "Disparando", "Vigilando",
            "Le falta la base de 3x3", "Nadie la maneja", "Alguien la maneja", "Reparando", "Todo en orden", "¡Saboteada!" };
    private static final ChatFormatting[] COLORES = { ChatFormatting.RED, ChatFormatting.RED, ChatFormatting.GOLD, ChatFormatting.GOLD,
            ChatFormatting.RED, ChatFormatting.GREEN, ChatFormatting.GOLD, ChatFormatting.GRAY, ChatFormatting.AQUA, ChatFormatting.AQUA,
            ChatFormatting.GREEN, ChatFormatting.RED };

    /** Botones de la pantalla. */
    public static final int BOTON_MODO = 0, BOTON_ENCENDER = 1;
    /** Cuánto sube el daño cada mejora de daño. */
    private static final float DANO_POR_MEJORA = 0.25f;

    private int objetivo = -1;
    /** Ticks que faltan para poder volver a disparar. */
    protected int espera = 0;
    private int estado = VIGILANDO;
    /** Ticks que le quedan apagada por un Saboteador. */
    private int sabotaje = 0;
    /** Si hay niebla de noche especial: alcanza menos. */
    private boolean niebla = false;
    private int modo = MONSTRUOS;
    private boolean encendida = true;
    private int mejDano = 0;
    @Nullable
    private UUID dueno;
    private String nombreDueno = "";

    /** Solo en el cliente: cuándo disparó por última vez y hacia dónde mira la cabeza (en radianes). */
    private int ultimoDisparo = -1000;
    /** Ticks de este bloque en el juego del jugador. La hora del mundo no vale: en Ponder está parada. */
    private int reloj = 0;
    private int municionCliente = 0;
    public float giro, giroAntes, inclinacion, inclinacionAntes;
    /** Solo en las escenas de Ponder: a dónde apunta (allí no hay enemigos de verdad). */
    @Nullable
    private Vec3 demo;

    protected TorretaBase(BlockEntityType<?> type, BlockPos pos, BlockState state, int capacidad, int huecosMunicion) {
        super(type, pos, state, capacidad, huecosMunicion, 0);
    }

    // ------------------------------------------------------------------ lo que cambia en cada torreta

    /** Ticks entre disparos (sin mejoras de velocidad). */
    protected abstract int cadencia();

    protected abstract int fePorDisparo();

    /** Daño de un disparo sin mejoras. */
    protected abstract float danoBase();

    /** Dispara al objetivo. */
    protected abstract void disparar(ServerLevel level, LivingEntity e);

    /** Cuántos disparos le quedan (o -1 si no usa munición). */
    public int disparos() {
        return -1;
    }

    /** Gasta la munición de un disparo. */
    protected void gastarMunicion() {
    }

    /** Si puede alcanzar a ese enemigo (además de estar cerca). Por defecto, si lo ve. */
    protected boolean alcanza(LivingEntity e) {
        return seVe(e);
    }

    /** A quién prefiere (el menor primero). Por defecto, al más cercano. */
    protected double preferencia(LivingEntity e) {
        return e.distanceToSqr(pivote());
    }

    /** Si busca otro objetivo aunque el que tiene siga siendo bueno. */
    protected boolean cambiaDeObjetivo() {
        return false;
    }

    /** Si tiene todo lo que necesita alrededor (el cañón pesado, su base). */
    protected boolean montada() {
        return true;
    }

    /** En qué está cuando no le falta nada. */
    protected int estadoListo() {
        return objetivo >= 0 ? DISPARANDO : VIGILANDO;
    }

    /** Entre cuántas cosas elige el botón de objetivo (sus nombres están en TipoDefensa). */
    protected int cuantosModos() {
        return 2;
    }

    /** Lo que dicen las gafas del botón de objetivo. */
    protected String textoModo() {
        return "Dispara a: " + (modo == EXTRANOS ? "monstruos y extraños" : "monstruos");
    }

    /** Altura a la que gira la cabeza, en bloques. */
    public double alturaPivote() {
        return 13 / 16.0;
    }

    /** Hacia dónde sube el cañón al apuntar (el mortero apunta siempre hacia arriba). */
    protected float inclinacionPara(Vec3 d) {
        return (float) Math.atan2(d.y, Math.sqrt(d.x * d.x + d.z * d.z));
    }

    // ------------------------------------------------------------------ disparar

    public Vec3 pivote() {
        return Vec3.atLowerCornerOf(worldPosition).add(0.5, alturaPivote(), 0.5);
    }

    /** La punta del cañón, mirando a ese enemigo. */
    protected Vec3 boca(LivingEntity e) {
        Vec3 p = pivote();
        return p.add(e.getBoundingBox().getCenter().subtract(p).normalize().scale(0.8));
    }

    @Nullable
    public Entity getObjetivo() {
        return level == null || objetivo < 0 ? null : level.getEntity(objetivo);
    }

    protected float dano() {
        return danoBase() * (1 + DANO_POR_MEJORA * mejDano);
    }

    public int getAlcance() {
        return radio();
    }

    @Nullable
    public UUID getDueno() {
        return dueno;
    }

    public void setDueno(Player p) {
        dueno = p.getUUID();
        nombreDueno = p.getGameProfile().getName();
        setChanged();
    }

    private boolean valido(LivingEntity e) {
        if (!e.isAlive() || e.isInvulnerable() || e.isSpectator() || e instanceof GusanoEntity g && g.enterrado())
            return false;
        // a los saboteadores no los detecta hasta que los tiene cerca
        if (e instanceof SaboteadorEntity && e.distanceToSqr(pivote()) > SaboteadorEntity.SIGILO * SaboteadorEntity.SIGILO)
            return false;
        if (e instanceof Player p) {
            // en plena guerra de bases dispara a los del otro equipo aunque esté puesta para monstruos, y nunca a los suyos
            if (p.isCreative() || p.getUUID().equals(dueno) || Guerras.companeros(level, dueno, p.getUUID())
                    || modo != EXTRANOS && !Guerras.rivales(level, dueno, p.getUUID()))
                return false;
            Player jefe = dueno == null || level == null ? null : level.getPlayerByUUID(dueno);
            if (jefe != null && jefe.isAlliedTo(p))
                return false;
        } else if (!(e instanceof Enemy) || e instanceof NeutralMob n && !n.isAngry()) {
            return false;
        }
        double r = radio();
        return e.distanceToSqr(pivote()) <= r * r && alcanza(e);
    }

    protected boolean seVe(LivingEntity e) {
        if (level == null)
            return false;
        Vec3 hasta = e.getBoundingBox().getCenter();
        // sin decir quién mira: así el muro de energía (que solo frena a los enemigos) no tapa a las torretas
        HitResult hit = level.clip(new ClipContext(boca(e), hasta, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, CollisionContext.empty()));
        return hit.getType() == HitResult.Type.MISS;
    }

    @Override
    public void tick() {
        if (level != null && !level.isClientSide) {
            if (sabotaje > 0 && --sabotaje % 6 == 0 && level instanceof ServerLevel server)
                server.sendParticles(ParticleTypes.ELECTRIC_SPARK, worldPosition.getX() + 0.5, worldPosition.getY() + 1, worldPosition.getZ() + 0.5, 2, 0.25, 0.2, 0.25, 0.05);
            if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 40) == 0 && niebla != (NucleoBlockEntity.nocheEn(level, worldPosition) == Noche.NIEBLA)) {
                niebla = !niebla;
                sendData();
            }
            buscar();
        }
        super.tick();
        if (level == null)
            return;
        if (level.isClientSide) {
            reloj++;
            apuntarCliente();
        } else
            calcularEstado();
    }

    /** Cada poco elige a qué enemigo apuntar. */
    protected void buscar() {
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 5) != 0)
            return;
        if (!encendida || sabotaje > 0 || !montada() || level.hasNeighborSignal(worldPosition)) {
            cambiarObjetivo(-1);
            return;
        }
        if (getObjetivo() instanceof LivingEntity e && valido(e) && !cambiaDeObjetivo())
            return;
        int r = radio();
        LivingEntity mejor = level.getEntitiesOfClass(LivingEntity.class, new AABB(worldPosition).inflate(r), this::valido).stream()
                .min(Comparator.comparingDouble(this::preferencia)).orElse(null);
        cambiarObjetivo(mejor == null ? -1 : mejor.getId());
    }

    protected void cambiarObjetivo(int id) {
        if (id != objetivo) {
            objetivo = id;
            sendData();
        }
    }

    /** Las mejoras de velocidad llaman a esto varias veces por tick: así dispara más seguido. */
    @Override
    protected void trabajar(ServerLevel server) {
        if (espera > 0)
            espera--;
        if (!encendida || sabotaje > 0 || !montada() || !(getObjetivo() instanceof LivingEntity e)) {
            trabajando = false;
            return;
        }
        if (!tieneEnergia(fePorDisparo()) || disparos() == 0) {
            trabajando = false;
            return;
        }
        trabajando = true;
        if (espera > 0)
            return;
        if (!valido(e)) {
            cambiarObjetivo(-1);
            trabajando = false;
            return;
        }
        gastar(fePorDisparo());
        gastarMunicion();
        espera = cadencia();
        disparar(server, e);
        avisarDisparo(server);
        setChanged();
    }

    /** Avisa a los jugadores cercanos para dibujar el fogonazo, sin mandar todos los datos del bloque. */
    protected void avisarDisparo(ServerLevel server) {
        server.blockEvent(worldPosition, getBlockState().getBlock(), 1, 0);
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != 1)
            return super.triggerEvent(id, param);
        if (level != null && level.isClientSide)
            ultimoDisparo = reloj;
        return true;
    }

    /** Para las escenas de Ponder: apunta a ese sitio (o vuelve a vigilar, con null). */
    public void demoApuntar(@Nullable Vec3 donde) {
        demo = donde;
        estado = donde == null ? VIGILANDO : DISPARANDO;
    }

    /** Para las escenas de Ponder: dibuja un disparo. */
    public void demoDisparar() {
        if (level != null)
            ultimoDisparo = reloj;
    }

    /** El sitio al que apunta, o null (para dibujar los rayos y las balas). */
    @Nullable
    public Vec3 puntoObjetivo(float pt) {
        Entity e = getObjetivo();
        return e != null ? e.getPosition(pt).add(0, e.getBbHeight() / 2, 0) : demo;
    }

    public float tiempo(float pt) {
        return reloj + pt;
    }

    /** Cuántos ticks hace del último disparo. */
    public float edadDisparo(float pt) {
        return reloj - ultimoDisparo + pt;
    }

    private void calcularEstado() {
        int e = !montada() ? SIN_BASE
                : level.hasNeighborSignal(worldPosition) ? REDSTONE
                : !encendida ? APAGADA
                : sabotaje > 0 ? SABOTEADA
                : !tieneEnergia(fePorDisparo()) ? SIN_ENERGIA
                : disparos() == 0 ? SIN_MUNICION
                : estadoListo();
        if (e != estado) {
            estado = e;
            sendData();
        }
    }

    /** La deja apagada un rato (lo hacen los Saboteadores). */
    public void sabotear(int ticks) {
        sabotaje = Math.max(sabotaje, ticks);
        cambiarObjetivo(-1);
        setChanged();
    }

    public boolean saboteada() {
        return sabotaje > 0;
    }

    /** Con niebla se ve menos. */
    @Override
    protected int radio() {
        return niebla ? Math.max(4, Math.round(super.radio() * Noche.ALCANCE_NIEBLA)) : super.radio();
    }

    public int getEstado() {
        return estado;
    }

    /** De qué color se escribe cada estado en las pantallas. */
    public static int color(int estado) {
        return switch (estado) {
            case VIGILANDO, TODO_BIEN -> 0xFF6CFF8C;
            case DISPARANDO -> 0xFFFF6A4A;
            case SIN_ENERGIA, SIN_MUNICION, SIN_BASE -> 0xFFFFC040;
            case CON_ALGUIEN, REPARANDO -> 0xFF60E0F0;
            case SIN_NADIE -> 0xFFA0A8B0;
            default -> 0xFFFF5050;
        };
    }

    /** Disparos que quedan, según lo último que mandó el servidor (para el centro de mando). */
    public int getMunicionCliente() {
        return municionCliente;
    }

    public int getModo() {
        return modo;
    }

    public boolean estaEncendida() {
        return encendida;
    }

    /** La cabeza gira poco a poco hacia el objetivo; sin objetivo da vueltas despacio, vigilando. */
    protected void apuntarCliente() {
        giroAntes = giro;
        inclinacionAntes = inclinacion;
        Vec3 punto = puntoObjetivo(1);
        float quiereGiro = giro, quiereIncl;
        if (estado <= SIN_MUNICION || estado == SIN_BASE || estado == SABOTEADA) {
            // sin funcionar, el cañón cae
            quiereIncl = -0.35f;
        } else if (punto != null) {
            Vec3 d = punto.subtract(pivote());
            quiereGiro = (float) Math.atan2(-d.x, -d.z);
            quiereIncl = inclinacionPara(d);
        } else {
            quiereGiro = giro + 0.03f;
            quiereIncl = inclinacionPara(new Vec3(1, 0, 0));
        }
        float dif = quiereGiro - giro;
        while (dif > Math.PI)
            dif -= (float) (2 * Math.PI);
        while (dif < -Math.PI)
            dif += (float) (2 * Math.PI);
        giro += Math.max(-0.4f, Math.min(0.4f, dif));
        inclinacion += Math.max(-0.2f, Math.min(0.2f, quiereIncl - inclinacion));
        if (giro > Math.PI) {
            giro -= (float) (2 * Math.PI);
            giroAntes -= (float) (2 * Math.PI);
        }
        if (giro < -Math.PI) {
            giro += (float) (2 * Math.PI);
            giroAntes += (float) (2 * Math.PI);
        }
    }

    // ------------------------------------------------------------------ mejoras y botones

    /** Pone una mejora de daño. Devuelve si la ha puesto. */
    public boolean instalarDano(Player player) {
        int max = VoltajeConfig.get(VoltajeConfig.MEJORAS_MAXIMO);
        if (mejDano >= max) {
            player.displayClientMessage(Component.literal("Ya tiene el máximo de mejoras de daño (" + max + ")")
                    .withStyle(ChatFormatting.RED), true);
            return false;
        }
        mejDano++;
        setChanged();
        sendData();
        player.displayClientMessage(Component.literal("Mejora de daño puesta (" + mejDano + "/" + max + ")")
                .withStyle(ChatFormatting.GREEN), true);
        return true;
    }

    @Override
    protected void soltarMejoras() {
        super.soltarMejoras();
        if (level != null && mejDano > 0)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    new ItemStack(DefensaItems.MEJORA_DANO.get(), mejDano));
        mejDano = 0;
    }

    public void encender(boolean si) {
        if (encendida == si)
            return;
        encendida = si;
        if (!si)
            objetivo = -1;
        setChanged();
        sendData();
    }

    public void siguienteModo() {
        modo = (modo + 1) % cuantosModos();
        objetivo = -1;
        setChanged();
        sendData();
    }

    @Override
    public void botonGui(Player player, int id) {
        if (id == BOTON_MODO)
            siguienteModo();
        else if (id == BOTON_ENCENDER)
            encender(!encendida);
    }

    @Override
    public int getExtraGui(int i) {
        return switch (i) {
            case 0 -> modo;
            case 1 -> encendida ? 1 : 0;
            case 2 -> radio();
            case 3 -> Math.round(dano() * 10);
            case 4 -> Math.min(30000, disparos());
            case 5 -> estado;
            case 6 -> Math.min(15, mejVelocidad) | Math.min(15, mejArea) << 4 | Math.min(15, mejEficiencia) << 8;
            case 7 -> mejDano;
            default -> 0;
        };
    }

    @Override
    protected abstract int radioBase();

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    " + nombre()).withStyle(ChatFormatting.WHITE));
        tooltip.add(Component.literal("    " + ESTADOS[estado]).withStyle(COLORES[estado]));
        tooltip.add(Component.literal("    " + textoModo()).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Alcance: " + radio() + " bloques").withStyle(ChatFormatting.GRAY));
        info(tooltip);
        if (municionCliente >= 0 && getItemsGui().getSlots() > 0)
            tooltip.add(Component.literal("    Munición: " + municionCliente + " disparos").withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + energy.getMaxEnergyStored() + " FE")
                .withStyle(ChatFormatting.GRAY));
        if (!nombreDueno.isEmpty())
            tooltip.add(Component.literal("    Dueño: " + nombreDueno).withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Modo", modo);
        tag.putBoolean("Encendida", encendida);
        tag.putInt("MejDano", mejDano);
        tag.putInt("Sabotaje", sabotaje);
        tag.putBoolean("Niebla", niebla);
        tag.putString("NombreDueno", nombreDueno);
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
        if (clientPacket) {
            tag.putInt("Objetivo", objetivo);
            tag.putInt("Estado", estado);
            tag.putInt("Disparos", disparos());
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        modo = tag.getInt("Modo");
        encendida = !tag.contains("Encendida") || tag.getBoolean("Encendida");
        mejDano = tag.getInt("MejDano");
        sabotaje = tag.getInt("Sabotaje");
        niebla = tag.getBoolean("Niebla");
        nombreDueno = tag.getString("NombreDueno");
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
        if (clientPacket) {
            objetivo = tag.getInt("Objetivo");
            estado = Math.floorMod(tag.getInt("Estado"), ESTADOS.length);
            municionCliente = tag.getInt("Disparos");
        }
    }

    /** Lo usan las torretas con munición en objetos: cuántos hay en el hueco 0. */
    protected int enHueco() {
        return items.getStackInSlot(0).getCount();
    }

    protected void quitarDelHueco() {
        ItemStack s = items.getStackInSlot(0);
        if (!s.isEmpty())
            items.extractItem(0, 1, false);
    }

    /** Mete munición con la mano (clic derecho con ella). Devuelve lo que sobra. */
    public ItemStack meterMunicion(ItemStack stack) {
        return entradas > 0 ? items.insertItem(0, stack, false) : stack;
    }
}
