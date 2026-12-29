package com.voltaje.defensa.nucleo;

import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.VoltajeItems;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.Containers;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El núcleo de la base: lo que hay que defender. Con las oleadas activadas, cada noche llama a una oleada de enemigos
 * (también se puede empezar una con el botón o con un pulso de redstone). Si aguantas da botín y la siguiente es más dura.
 */
public class NucleoBlockEntity extends SmartBlockEntity
        implements IHaveGoggleInformation, TieneEnergia, BloqueDefensa.ConPantalla, BloqueDefensa.ConDueno, BloqueDefensa.AlRomper,
        BloqueDefensa.ConComparador, Asediable {

    public static final int VIDA_MAX = 200;
    public static final int CAPACIDAD = 100_000;
    /** A qué distancia tiene que haber un jugador, y hasta dónde se ve la barra de la oleada. */
    private static final int RADIO_JUGADORES = 96;
    private static final int CERCA = 24, LEJOS = 40;
    private static final int FE_POR_VIDA = 200;
    /** Una oleada dura como mucho 8 minutos: después los que queden se retiran. */
    private static final int DURACION = 20 * 60 * 8;
    /** Segundos sin encontrar a un enemigo para darlo por desaparecido. */
    private static final int DESAPARECIDO = 10;

    public static final int BOTON_AUTOMATICA = 0, BOTON_EMPEZAR = 1, BOTON_DIFICULTAD = 2;
    /** Desde este número, los botones de la tienda (uno por oferta). */
    public static final int BOTON_COMPRAR = 100;
    /** Cuánta vida da cada placa de refuerzo, y cuántas caben. */
    public static final int VIDA_POR_PLACA = 50, PLACAS_MAX = 4;

    /** Los núcleos cargados de cada mundo (para las explosiones y el radar). */
    private static final Map<Level, Set<BlockPos>> ACTIVOS = new WeakHashMap<>();

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 10_000);
    private int vida = VIDA_MAX;
    private boolean automatica = false;
    /** La oleada que toca (o la que está en marcha). */
    private int oleada = 1;
    private int superadas = 0;
    private boolean enCurso = false;
    private int porSalir = 0, total = 0, tiempo = 0, sinSitio = 0;
    /** Los jefes que aún no han salido (los bits de {@link Oleadas#COLOSO} y {@link Oleadas#DIRIGIBLE}). */
    private int faltanJefes = 0;
    /** Ticks de este bloque en el juego del jugador. */
    private int reloj = 0;
    private double rumbo = 0;
    private long ultimaNoche = -1;
    private Dificultad dificultad = Dificultad.NORMAL;
    /** Lo que trae la oleada que toca además de enemigos. */
    private Noche noche = Noche.NORMAL;
    /** La ha llamado alguien con el transmisor: entonces la nave nodriza viene seguro. */
    private boolean llamada = false;
    private int placas = 0;
    private boolean conRedstone = false;
    private final Map<UUID, Integer> enemigos = new HashMap<>();
    private String nombreDueno = "";
    @Nullable
    private UUID dueno;
    /** Solo para la pantalla: los que quedan. */
    private int quedan = 0;

    private final ServerBossEvent barra = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.RED, BossEvent.BossBarOverlay.PROGRESS);

    public NucleoBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    public static Set<BlockPos> activos(Level level) {
        Set<BlockPos> s = ACTIVOS.get(level);
        return s == null ? Collections.emptySet() : s;
    }

    /** Qué noche especial hay ahora mismo en ese sitio (solo con una oleada en marcha cerca). */
    public static Noche nocheEn(Level level, BlockPos pos) {
        NucleoBlockEntity n = cercano(level, pos, RADIO_JUGADORES);
        return n != null && n.enCurso ? n.noche : Noche.NORMAL;
    }

    /** El núcleo cargado más cercano a ese sitio, o null. */
    @Nullable
    public static NucleoBlockEntity cercano(Level level, BlockPos pos, int radio) {
        NucleoBlockEntity mejor = null;
        double d = (double) radio * radio;
        for (BlockPos p : activos(level))
            if (p.distSqr(pos) <= d && level.isLoaded(p) && level.getBlockEntity(p) instanceof NucleoBlockEntity n) {
                mejor = n;
                d = p.distSqr(pos);
            }
        return mejor;
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel server)) {
            // los juegos de los jugadores también los apuntan: la niebla y la luna roja se dibujan allí
            if (level != null && reloj++ % 20 == 0)
                ACTIVOS.computeIfAbsent(level, l -> new HashSet<>()).add(worldPosition);
            return;
        }
        if (enCurso) {
            tiempo++;
            if (noche == Noche.METEORITOS && tiempo % 60 == 30 && (porSalir > 0 || quedan > 0))
                meteorito(server);
        }
        if (Math.floorMod(level.getGameTime() + worldPosition.hashCode(), 20) == 0)
            segundo(server);
    }

    private void segundo(ServerLevel server) {
        ACTIVOS.computeIfAbsent(level, l -> new HashSet<>()).add(worldPosition);

        // se cura con energía (más despacio durante el ataque)
        int cura = Math.min(vidaMax() - vida, enCurso ? 1 : 4);
        cura = Math.min(cura, energy.getEnergyStored() / FE_POR_VIDA);
        if (cura > 0) {
            vida += cura;
            energy.consume(cura * FE_POR_VIDA);
        }

        long hora = level.getDayTime() % 24000, dia = level.getDayTime() / 24000;
        if (automatica && !enCurso && hora >= 13000 && hora < 22000 && dia != ultimaNoche && !jugadores(server).isEmpty()) {
            ultimaNoche = dia;
            empezar(null);
        }
        if (enCurso)
            llevarOleada(server);
        BloqueConBE.activa(level, worldPosition, enCurso || automatica);
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    private List<ServerPlayer> jugadores(ServerLevel server) {
        return server.getPlayers(p -> !p.isSpectator() && p.distanceToSqr(worldPosition.getCenter()) < RADIO_JUGADORES * RADIO_JUGADORES);
    }

    private void decir(ServerLevel server, Component c) {
        for (ServerPlayer p : jugadores(server))
            p.sendSystemMessage(c);
    }

    // ------------------------------------------------------------------ la oleada

    /** Empieza la oleada que toca. {@code quien} recibe el aviso si no se puede (puede ser null). */
    public void empezar(@Nullable Player quien) {
        if (enCurso || !(level instanceof ServerLevel server))
            return;
        if (level.getDifficulty() == Difficulty.PEACEFUL) {
            avisar(quien, "En dificultad pacífica no vienen oleadas");
            return;
        }
        rumbo = level.random.nextDouble() * Math.PI * 2;
        // los piratas llegan por el mar: si ya no lo hay, es una noche normal
        if (noche == Noche.PIRATAS) {
            Vec3 mar = Oleadas.mar(server, worldPosition);
            if (mar == null) {
                noche = Noche.NORMAL;
                llamada = false;
            } else
                rumbo = Math.atan2(mar.z - worldPosition.getZ(), mar.x - worldPosition.getX());
        }
        boolean haySitio = noche == Noche.PIRATAS;
        for (int i = 0; i < 8 && !haySitio; i++) {
            haySitio = sitio(server) != null;
            if (!haySitio)
                rumbo += Math.PI / 4;
        }
        if (!haySitio) {
            avisar(quien, "No hay sitio alrededor para que lleguen enemigos (hace falta terreno al aire libre)");
            return;
        }
        enCurso = true;
        tiempo = 0;
        sinSitio = 0;
        enemigos.clear();
        porSalir = total = Oleadas.cuantos(oleada, dificultad, noche);
        faltanJefes = jefes();
        total += Integer.bitCount(faltanJefes);
        quedan = total;
        level.playSound(null, worldPosition, DefensaRegistro.SON_CUERNO.get(), SoundSource.HOSTILE, 4f, 1f);
        decir(server, Component.literal("¡Oleada " + oleada + "! Llegan " + total + " enemigos por el " + punto(rumbo)
                + (oleada >= 6 && noche != Noche.PIRATAS ? " y el " + punto(rumbo + Math.PI) : "") + (faltanJefes != 0 ? ", y con ellos " + Oleadas.nombreJefes(faltanJefes) : "") + ".")
                .withStyle(ChatFormatting.RED, ChatFormatting.BOLD));
        if (noche != Noche.NORMAL)
            decir(server, Component.literal(noche.nombre + ": " + noche.que.substring(0, 1).toLowerCase(java.util.Locale.ROOT) + noche.que.substring(1) + ".")
                    .withStyle(s -> s.withColor(noche.color & 0xFFFFFF)));
        setChanged();
        sendData();
    }

    /** Uno cerca de los jugadores o del núcleo, pero no justo encima. */
    private void meteorito(ServerLevel server) {
        double a = level.random.nextDouble() * Math.PI * 2, d = 5 + level.random.nextDouble() * 24;
        double x = worldPosition.getX() + 0.5 + Math.cos(a) * d, z = worldPosition.getZ() + 0.5 + Math.sin(a) * d;
        if (server.isLoaded(BlockPos.containing(x, worldPosition.getY(), z)))
            MeteoritoEntity.lanzar(server, new Vec3(x, server.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)), z));
    }

    private static void avisar(@Nullable Player quien, String texto) {
        if (quien != null)
            quien.displayClientMessage(Component.literal(texto).withStyle(ChatFormatting.GOLD), true);
    }

    /** El punto cardinal de un ángulo (0 = este, 90 grados = sur). */
    private static String punto(double a) {
        String[] n = { "este", "sureste", "sur", "suroeste", "oeste", "noroeste", "norte", "noreste" };
        return n[Math.floorMod((int) Math.round(a / (Math.PI / 4)), 8)];
    }

    /** Un sitio al aire libre por donde llegan, o null si no lo encuentra. Desde la oleada 6 llegan por dos lados. */
    @Nullable
    private BlockPos sitio(ServerLevel server) {
        for (int i = 0; i < 12; i++) {
            double a = rumbo + (level.random.nextDouble() - 0.5) * 1.2 + (oleada >= 6 && level.random.nextBoolean() ? Math.PI : 0);
            double d = CERCA + level.random.nextDouble() * (LEJOS - CERCA);
            int x = worldPosition.getX() + (int) Math.round(Math.cos(a) * d), z = worldPosition.getZ() + (int) Math.round(Math.sin(a) * d);
            BlockPos p = new BlockPos(x, worldPosition.getY(), z);
            if (!server.isLoaded(p))
                continue;
            p = p.atY(server.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z));
            if (Math.abs(p.getY() - worldPosition.getY()) > 24 || !server.getFluidState(p.below()).isEmpty())
                continue;
            return p;
        }
        return null;
    }

    private void llevarOleada(ServerLevel server) {
        // van saliendo poco a poco
        for (int i = 0; i < 2 && (porSalir > 0 || faltanJefes != 0); i++) {
            BlockPos p = noche == Noche.PIRATAS ? worldPosition : sitio(server);
            int jefe = Integer.lowestOneBit(faltanJefes);
            Mob m = p == null ? null : jefe != 0 ? Oleadas.crearJefe(server, worldPosition, p, oleada, dificultad, jefe)
                    : Oleadas.crear(server, worldPosition, p, oleada, dificultad, noche);
            if (m == null) {
                // algo les impide aparecer (un escudo, terreno raro...): a los 30 segundos se da por perdido
                if (++sinSitio > 30) {
                    total -= porSalir + Integer.bitCount(faltanJefes);
                    porSalir = 0;
                    faltanJefes = 0;
                }
                break;
            }
            sinSitio = 0;
            enemigos.put(m.getUUID(), 0);
            if (jefe != 0)
                faltanJefes &= ~jefe;
            else
                porSalir--;
            server.sendParticles(ParticleTypes.LARGE_SMOKE, m.getX(), m.getY() + 1, m.getZ(), 10, 0.3, 0.6, 0.3, 0.02);
        }
        // si uno falta varios segundos seguidos (se ha ido a otro sitio o ha desaparecido), ya no cuenta
        enemigos.entrySet().removeIf(en -> {
            Entity e = server.getEntity(en.getKey());
            if (e != null && e.isAlive()) {
                en.setValue(0);
                return false;
            }
            en.setValue(en.getValue() + 1);
            return en.getValue() > DESAPARECIDO;
        });
        quedan = enemigos.size() + porSalir + Integer.bitCount(faltanJefes);

        barra.setName(Component.literal("Oleada " + oleada + ": quedan " + quedan + "  ·  Núcleo " + vida * 100 / vidaMax() + "%"));
        barra.setProgress(Math.max(0, Math.min(1, quedan / (float) Math.max(1, total))));
        List<ServerPlayer> cerca = jugadores(server);
        for (ServerPlayer p : List.copyOf(barra.getPlayers()))
            if (!cerca.contains(p))
                barra.removePlayer(p);
        cerca.forEach(barra::addPlayer);

        if (quedan == 0)
            victoria(server);
        else if (tiempo > DURACION)
            retirada(server);
    }

    /** Lo llama {@link NucleoEventos} cuando muere uno de sus enemigos. */
    void haCaido(Mob m) {
        enemigos.remove(m.getUUID());
    }

    /** Uno que llega a mitad de la oleada (los paracaidistas del Dirigible): también hay que acabar con él. */
    public void refuerzo(Mob m) {
        if (enCurso) {
            enemigos.put(m.getUUID(), 0);
            total++;
        }
    }

    private void victoria(ServerLevel server) {
        boolean jefe = jefes() != 0;
        decir(server, Component.literal("¡Oleada " + oleada + " superada! El botín está encima del núcleo.")
                .withStyle(ChatFormatting.GREEN, ChatFormatting.BOLD));
        float k = dificultad.botin * noche.botin;
        soltar(DefensaItems.CHATARRA_ASEDIO.get(), Math.round((2 + oleada) * k));
        soltar(Items.IRON_INGOT, Math.round((2 + level.random.nextInt(3 + oleada)) * k));
        soltar(VoltajeItems.CHATARRA.get(), 3 + level.random.nextInt(4));
        if (oleada >= 3)
            soltar(VoltajeItems.LINGOTE_ACERO.get(), 1 + level.random.nextInt(oleada));
        if (jefe) {
            soltar(DefensaItems.MEJORA_DANO.get(), 1);
            soltar(Items.DIAMOND, (oleada % 10 == 0 ? 3 : 1) + level.random.nextInt(3));
        }
        if (noche == Noche.OVNIS)
            soltar(DefensaItems.ALEACION.get(), Math.round((2 + oleada / 3f) * dificultad.botin));
        if (noche == Noche.PIRATAS) {
            soltar(DefensaItems.COFRE_PIRATA.get(), 1 + oleada / 8);
            soltar(Items.GOLD_INGOT, Math.round((3 + oleada / 2f) * dificultad.botin));
        }
        ExperienceOrb.award(server, arriba(), 20 + 15 * oleada);
        Vec3 c = arriba();
        server.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, c.x, c.y, c.z, 60, 0.4, 0.5, 0.4, 0.4);
        level.playSound(null, worldPosition, SoundEvents.UI_TOAST_CHALLENGE_COMPLETE, SoundSource.BLOCKS, 1f, 1f);
        superadas = Math.max(superadas, oleada);
        for (ServerPlayer p : jugadores(server)) {
            DefensaLogros.dar(p, "primera_oleada");
            if (oleada >= 10)
                DefensaLogros.dar(p, "oleada_10");
            if (noche != Noche.NORMAL)
                DefensaLogros.dar(p, "noche_especial");
            if (dificultad == Dificultad.PESADILLA)
                DefensaLogros.dar(p, "pesadilla");
            if (noche == Noche.OVNIS)
                DefensaLogros.dar(p, "invasion");
            if (noche == Noche.PIRATAS)
                DefensaLogros.dar(p, "noche_pirata");
        }
        oleada++;
        terminar();
    }

    /** Se acabó el tiempo: los que quedan se marchan. No hay botín, pero tampoco se pierde. */
    private void retirada(ServerLevel server) {
        decir(server, Component.literal("Los enemigos que quedaban se retiran. La oleada " + oleada + " volverá.")
                .withStyle(ChatFormatting.GOLD));
        echar(server);
        terminar();
    }

    private void derrota(ServerLevel server) {
        decir(server, Component.literal("El núcleo ha caído en la oleada " + oleada + ". Repáralo y prepárate mejor: la próxima será más fácil.")
                .withStyle(ChatFormatting.DARK_RED, ChatFormatting.BOLD));
        Vec3 c = worldPosition.getCenter();
        server.sendParticles(ParticleTypes.EXPLOSION_EMITTER, c.x, c.y, c.z, 1, 0, 0, 0, 0);
        level.playSound(null, worldPosition, SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 2f, 0.6f);
        level.playSound(null, worldPosition, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 2f, 0.7f);
        echar(server);
        oleada = Math.max(1, oleada - 1);
        vida = vidaMax() / 4;
        terminar();
    }

    private void echar(ServerLevel server) {
        for (UUID id : List.copyOf(enemigos.keySet())) {
            Entity e = server.getEntity(id);
            if (e == null)
                continue;
            server.sendParticles(ParticleTypes.POOF, e.getX(), e.getY() + 1, e.getZ(), 12, 0.3, 0.6, 0.3, 0.02);
            e.discard();
        }
    }

    private void terminar() {
        enCurso = false;
        porSalir = total = quedan = 0;
        faltanJefes = 0;
        enemigos.clear();
        llamada = false;
        // ya se sabe qué noche tocará la próxima vez
        noche = level instanceof ServerLevel server ? Noche.sortear(oleada, Oleadas.mar(server, worldPosition) != null, level.random) : Noche.NORMAL;
        barra.removeAllPlayers();
        setChanged();
        sendData();
    }

    private Vec3 arriba() {
        return Vec3.atLowerCornerOf(worldPosition).add(0.5, 1.2, 0.5);
    }

    private void soltar(Item item, int n) {
        while (n > 0 && level != null) {
            int k = Math.min(n, 64);
            Vec3 c = arriba();
            Containers.dropItemStack(level, c.x, c.y, c.z, new ItemStack(item, k));
            n -= k;
        }
    }

    /** Los jefes de la oleada que toca. */
    public int jefes() {
        return llamada ? noche == Noche.PIRATAS ? Oleadas.GALEON : Oleadas.NODRIZA : Oleadas.jefes(oleada, noche);
    }

    /** El transmisor: la oleada que toca empieza ya y es una invasión ovni con su nave nodriza. Devuelve si ha empezado. */
    public boolean llamarOvnis() {
        if (enCurso)
            return false;
        Noche antes = noche;
        noche = Noche.OVNIS;
        llamada = true;
        empezar(null);
        if (!enCurso) {
            noche = antes;
            llamada = false;
        }
        return enCurso;
    }

    /** La bandera pirata: la próxima oleada será una noche pirata, y con su galeón. Devuelve lo que ha pasado. */
    public boolean izarBandera(@Nullable Player quien) {
        if (!(level instanceof ServerLevel server))
            return false;
        if (enCurso || noche == Noche.PIRATAS && llamada) {
            avisar(quien, enCurso ? "Ahora no: hay una oleada en marcha" : "Ya hay una bandera pirata izada: vienen en la próxima oleada");
            return false;
        }
        if (Oleadas.mar(server, worldPosition) == null) {
            avisar(quien, "Los piratas no pueden llegar: hace falta mar o un lago grande a menos de " + (int) Oleadas.MAR_LEJOS + " bloques");
            return false;
        }
        noche = Noche.PIRATAS;
        llamada = true;
        level.playSound(null, worldPosition, DefensaRegistro.SON_CAMPANA.get(), SoundSource.BLOCKS, 3, 1);
        level.playSound(null, worldPosition, DefensaRegistro.SON_PIRATA.get(), SoundSource.BLOCKS, 2, 0.8f);
        decir(server, Component.literal("¡Has izado la bandera pirata! La próxima oleada llegará por el mar, y traerá su galeón.").withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD));
        setChanged();
        sendData();
        return true;
    }

    /** Un enemigo lo golpea, o algo estalla a su lado. */
    @Override
    public void danar(int cuanto) {
        if (!enCurso || !(level instanceof ServerLevel server))
            return;
        vida -= cuanto;
        Vec3 c = worldPosition.getCenter();
        server.sendParticles(ParticleTypes.ELECTRIC_SPARK, c.x, c.y + 0.3, c.z, 12, 0.5, 0.4, 0.5, 0.2);
        level.playSound(null, worldPosition, DefensaRegistro.SON_NUCLEO_GOLPE.get(), SoundSource.BLOCKS, 1.5f, 0.9f + level.random.nextFloat() * 0.2f);
        if (vida <= 0) {
            vida = 0;
            derrota(server);
        }
        setChanged();
        sendData();
    }

    // ------------------------------------------------------------------ mandos

    /** Un pulso de redstone empieza la oleada. */
    void redstone(boolean ahora) {
        if (ahora && !conRedstone)
            empezar(null);
        conRedstone = ahora;
    }

    /** Los botones de la pantalla (en el servidor). */
    public void boton(Player p, int id) {
        if (id == BOTON_AUTOMATICA) {
            automatica = !automatica;
            // si se activa de noche, no empieza de golpe: a la noche siguiente
            if (automatica && level.getDayTime() % 24000 >= 13000)
                ultimaNoche = level.getDayTime() / 24000;
            setChanged();
            sendData();
        } else if (id == BOTON_EMPEZAR) {
            empezar(p);
        } else if (id == BOTON_DIFICULTAD) {
            if (enCurso) {
                avisar(p, "La dificultad no se puede cambiar en mitad de una oleada");
                return;
            }
            dificultad = Dificultad.de(dificultad.ordinal() + 1);
            setChanged();
            sendData();
        } else if (id >= BOTON_COMPRAR && id < BOTON_COMPRAR + Oferta.values().length)
            comprar(p, Oferta.values()[id - BOTON_COMPRAR]);
    }

    /** La tienda: quita la chatarra del inventario y da lo comprado. */
    private void comprar(Player p, Oferta o) {
        Item moneda = DefensaItems.CHATARRA_ASEDIO.get();
        if (!p.isCreative()) {
            if (p.getInventory().countItem(moneda) < o.precio) {
                avisar(p, "Te falta chatarra de asedio: cuesta " + o.precio);
                return;
            }
            p.getInventory().clearOrCountMatchingItems(s -> s.is(moneda), o.precio, p.inventoryMenu.getCraftSlots());
        }
        ItemStack s = new ItemStack(o.objeto(), o.cuantos);
        if (!p.getInventory().add(s))
            p.drop(s, false);
        level.playSound(null, worldPosition, SoundEvents.EXPERIENCE_ORB_PICKUP, SoundSource.BLOCKS, 0.6f, 0.8f);
        if (o.exclusivo && p instanceof ServerPlayer sp)
            DefensaLogros.dar(sp, "tienda");
    }

    /** Pone una placa de refuerzo. Devuelve si la ha puesto. */
    boolean ponerPlaca(Player p) {
        if (placas >= PLACAS_MAX) {
            avisar(p, "El núcleo ya tiene las " + PLACAS_MAX + " placas de refuerzo que le caben");
            return false;
        }
        placas++;
        vida += VIDA_POR_PLACA;
        p.displayClientMessage(Component.literal("Placa puesta: el núcleo aguanta " + vidaMax() + " de vida (" + placas + "/" + PLACAS_MAX + ")")
                .withStyle(ChatFormatting.GREEN), true);
        level.playSound(null, worldPosition, SoundEvents.ANVIL_USE, SoundSource.BLOCKS, 0.7f, 1.2f);
        setChanged();
        sendData();
        return true;
    }

    @Override
    public void abrirPantalla() {
        com.voltaje.defensa.client.NucleoScreen.abrir(this);
    }

    @Override
    public void setDueno(Player p) {
        dueno = p.getUUID();
        nombreDueno = p.getGameProfile().getName();
        setChanged();
    }

    @Override
    public void alRomper() {
        if (level != null && placas > 0)
            Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(),
                    new ItemStack(DefensaItems.PLACA_NUCLEO.get(), placas));
        if (enCurso && level instanceof ServerLevel server) {
            echar(server);
            terminar();
        }
    }

    @Override
    public int comparador() {
        return vida * 15 / vidaMax();
    }

    @Override
    public void invalidate() {
        super.invalidate();
        barra.removeAllPlayers();
        Set<BlockPos> s = level == null ? null : ACTIVOS.get(level);
        if (s != null)
            s.remove(worldPosition);
    }

    // ------------------------------------------------------------------ datos

    @Override
    public boolean enCurso() {
        return enCurso;
    }

    public boolean esAutomatica() {
        return automatica;
    }

    public int getOleada() {
        return oleada;
    }

    public int getSuperadas() {
        return superadas;
    }

    /** Para las animaciones: la hora del mundo está parada en Ponder. */
    public float tiempo(float pt) {
        return reloj + pt;
    }

    public int getVida() {
        return vida;
    }

    public int vidaMax() {
        return VIDA_MAX + VIDA_POR_PLACA * placas;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public Noche getNoche() {
        return noche;
    }

    public int getQuedan() {
        return quedan;
    }

    public int getTotal() {
        return total;
    }

    public String getNombreDueno() {
        return nombreDueno;
    }

    /** Ticks que faltan para la próxima oleada automática, o -1 si no hay ninguna prevista. */
    public int faltan() {
        if (!automatica || enCurso || level == null)
            return -1;
        long hora = level.getDayTime() % 24000, dia = level.getDayTime() / 24000;
        if (hora < 13000)
            return (int) (13000 - hora);
        return dia == ultimaNoche || hora >= 22000 ? (int) (24000 - hora + 13000) : 0;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Núcleo de la base").withStyle(ChatFormatting.WHITE));
        if (enCurso)
            tooltip.add(Component.literal("    Oleada " + oleada + ": quedan " + quedan + " enemigos").withStyle(ChatFormatting.RED));
        else
            tooltip.add(Component.literal(automatica ? "    Oleada " + oleada + " al anochecer" : "    Oleadas desactivadas")
                    .withStyle(automatica ? ChatFormatting.GOLD : ChatFormatting.DARK_GRAY));
        tooltip.add(Component.literal("    Dificultad: " + dificultad.nombre.toLowerCase(java.util.Locale.ROOT)
                + (noche == Noche.NORMAL ? "" : "  ·  " + noche.nombre)).withStyle(ChatFormatting.GRAY));
        tooltip.add(Component.literal("    Vida: " + vida + " / " + vidaMax())
                .withStyle(vida > vidaMax() / 2 ? ChatFormatting.GREEN : vida > vidaMax() / 4 ? ChatFormatting.GOLD : ChatFormatting.RED));
        tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putInt("Vida", vida);
        tag.putInt("Placas", placas);
        tag.putInt("Dificultad", dificultad.ordinal());
        tag.putInt("Noche", noche.ordinal());
        tag.putBoolean("Llamada", llamada);
        tag.putBoolean("Automatica", automatica);
        tag.putInt("Oleada", oleada);
        tag.putInt("Superadas", superadas);
        tag.putBoolean("EnCurso", enCurso);
        tag.putInt("Total", total);
        tag.putInt("Quedan", quedan);
        tag.putString("NombreDueno", nombreDueno);
        tag.putLong("UltimaNoche", ultimaNoche);
        if (clientPacket)
            return;
        if (dueno != null)
            tag.putUUID("Dueno", dueno);
        tag.putInt("PorSalir", porSalir);
        tag.putInt("Tiempo", tiempo);
        tag.putInt("FaltanJefes", faltanJefes);
        tag.putDouble("Rumbo", rumbo);
        tag.putBoolean("Redstone", conRedstone);
        ListTag l = new ListTag();
        for (UUID id : enemigos.keySet())
            l.add(NbtUtils.createUUID(id));
        tag.put("Enemigos", l);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        placas = tag.getInt("Placas");
        dificultad = tag.contains("Dificultad") ? Dificultad.de(tag.getInt("Dificultad")) : Dificultad.NORMAL;
        noche = Noche.de(tag.getInt("Noche"));
        llamada = tag.getBoolean("Llamada");
        vida = tag.contains("Vida") ? tag.getInt("Vida") : VIDA_MAX;
        automatica = tag.getBoolean("Automatica");
        oleada = Math.max(1, tag.getInt("Oleada"));
        superadas = tag.getInt("Superadas");
        enCurso = tag.getBoolean("EnCurso");
        total = tag.getInt("Total");
        quedan = tag.getInt("Quedan");
        nombreDueno = tag.getString("NombreDueno");
        ultimaNoche = tag.contains("UltimaNoche") ? tag.getLong("UltimaNoche") : -1;
        if (clientPacket)
            return;
        dueno = tag.hasUUID("Dueno") ? tag.getUUID("Dueno") : null;
        porSalir = tag.getInt("PorSalir");
        tiempo = tag.getInt("Tiempo");
        // los mundos de la 0.1 lo guardaban como sí o no: entonces solo había Coloso
        faltanJefes = tag.contains("FaltanJefes") ? tag.getInt("FaltanJefes") : tag.getBoolean("FaltaJefe") ? Oleadas.COLOSO : 0;
        rumbo = tag.getDouble("Rumbo");
        conRedstone = tag.getBoolean("Redstone");
        enemigos.clear();
        for (Tag t : tag.getList("Enemigos", Tag.TAG_INT_ARRAY))
            enemigos.put(NbtUtils.loadUUID(t), 0);
    }
}
