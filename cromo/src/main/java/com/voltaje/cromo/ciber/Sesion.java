package com.voltaje.cromo.ciber;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cromo.CromoRegistro;
import com.voltaje.cromo.LogrosCromo;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** Una partida en un servidor: qué salas se han abierto, quién queda vivo en ellas, el rastro que se va dejando y los datos que se llevan. */
public class Sesion {

    public static final int CERRADA = 0, ACTIVA = 1, LIMPIA = 2;

    public final ServerLevel level;
    public final Fortaleza plano;
    public final int nivel;
    public final UUID dueno;
    public final Set<UUID> jugadores = new LinkedHashSet<>();
    public final int[] estado, oleada;
    /** Los enemigos que hay que echar para que se abra la sala. */
    public final List<ProgramaMalo> vivos = new ArrayList<>();
    /** Los nodos ya abiertos, y los que está abriendo alguien: el número de su código y cuándo lo empezó. */
    public final Set<BlockPos> vacios = new java.util.HashSet<>();
    public final Map<UUID, Intento> intentos = new HashMap<>();

    public float rastro = 0;
    public int datos = 0, reloj = 0, perros = 0;
    public boolean ganada = false, cerrada = false;
    @Nullable
    public DaemonEntity jefe;

    /** Alguien delante de un nodo. */
    public record Intento(BlockPos nodo, long codigo, int dificultad, long desde) {
    }

    public Sesion(ServerLevel level, Fortaleza plano, UUID dueno) {
        this.level = level;
        this.plano = plano;
        this.nivel = plano.nivel;
        this.dueno = dueno;
        estado = new int[plano.salas.size()];
        oleada = new int[plano.salas.size()];
        estado[0] = LIMPIA;
    }

    public List<ServerPlayer> gente() {
        List<ServerPlayer> l = new ArrayList<>();
        for (UUID u : jugadores)
            if (level.getPlayerByUUID(u) instanceof ServerPlayer p)
                l.add(p);
        return l;
    }

    private void decir(String que, ChatFormatting color) {
        for (ServerPlayer p : gente())
            p.displayClientMessage(Component.literal(que).withStyle(color), true);
    }

    private void sonar(SoundEvent s, float volumen, float tono) {
        for (ServerPlayer p : gente())
            p.playNotifySound(s, SoundSource.PLAYERS, volumen, tono);
    }

    // ------------------------------------------------------------------ cada tick

    public void tick() {
        reloj++;
        vivos.removeIf(m -> !m.isAlive());
        List<ServerPlayer> l = gente();
        if (l.isEmpty())
            return;
        if (!ganada)
            subirRastro(0.0055f + nivel * 0.0016f);
        for (ServerPlayer p : l)
            mover(p);
        for (int i = 0; i < estado.length; i++)
            if (estado[i] == ACTIVA)
                sala(i);
        // con el rastro al tope, no dejan de venir a por ti
        if (rastro >= 100 && !ganada && --perros <= 0) {
            perros = 20 * (26 - nivel * 3);
            ServerPlayer p = l.get(level.random.nextInt(l.size()));
            int cuantos = 1 + (nivel >= 2 ? 1 : 0);
            for (int i = 0; i < cuantos && level.getEntitiesOfClass(RastreadorEntity.class, p.getBoundingBox().inflate(60)).size() < 5; i++)
                sacar(CromoRegistro.RASTREADOR.get(), cercaDe(p), false);
            sonar(CromoRegistro.SON_RASTREADOR.get(), 1, 0.8f);
        }
        if (reloj % 5 == 0)
            for (ServerPlayer p : l)
                CiberPayload.enviar(p, this);
    }

    public void subirRastro(float cuanto) {
        float antes = rastro;
        rastro = Mth.clamp(rastro + cuanto, 0, 100);
        if (antes < 60 && rastro >= 60)
            decir("Ya saben que hay alguien dentro. Date prisa", ChatFormatting.GOLD);
        if (antes < 100 && rastro >= 100) {
            decir("¡Te han localizado! Vienen los rastreadores", ChatFormatting.RED);
            sonar(CromoRegistro.SON_RASTRO.get(), 1, 1);
        }
    }

    private void mover(ServerPlayer p) {
        Conexion c = Conexion.de(p);
        c.memoria = Math.min(Conexion.MEMORIA, c.memoria + 0.45f);
        if (c.quemado > 0)
            c.quemado--;
        if (enSalida(p))
            Sesiones.saliendo(p);
        else if (c.saliendo > 0)
            c.saliendo--;
        int s = plano.sala(p.position());
        if (s >= 0) {
            Fortaleza.Sala x = plano.salas.get(s);
            boolean dentro = x.dentro(p.getX(), p.getY(), p.getZ(), -1.5) && p.getY() > x.y() + 0.5;
            if (dentro) {
                if (c.sala != s)
                    c.sala = s;
                if (estado[s] == CERRADA)
                    activar(s);
            }
            if (x.clase() == Fortaleza.Clase.LASERES && c.quemado == 0 && !p.isCreative())
                laser(p, c, x);
        }
        // se ha caído
        Fortaleza.Sala u = plano.salas.get(c.sala);
        if (p.getY() < u.y() - 14 && p.getY() < 72) {
            Vec3 v = plano.llegada(c.sala);
            p.teleportTo(v.x, v.y, v.z);
            p.setDeltaMovement(Vec3.ZERO);
            p.fallDistance = 0;
            level.playSound(null, p.blockPosition(), CromoRegistro.SON_GLITCH.get(), SoundSource.PLAYERS, 0.8f, 1.2f);
            if (!p.isCreative())
                p.hurt(level.damageSources().magic(), 4);
            return;
        }
    }

    private boolean enSalida(ServerPlayer p) {
        BlockPos a = plano.entrada().en(0, 1, -3), b = plano.salidaFinal();
        return p.position().distanceToSqr(Vec3.atBottomCenterOf(a)) < 1.7 || ganada && p.position().distanceToSqr(Vec3.atBottomCenterOf(b)) < 1.7;
    }

    private void laser(ServerPlayer p, Conexion c, Fortaleza.Sala x) {
        // cada fila está a 4 de la siguiente, a lo largo del camino por el que se entra
        double v = (p.getX() - x.x() - 0.5) * x.desde().getStepX() + (p.getZ() - x.z() - 0.5) * x.desde().getStepZ();
        if (p.getY() > x.y() + 4)
            return;
        for (int f = 0; f < 5; f++)
            if (Math.abs(v - (-8 + f * 4)) < 0.42 && Fortaleza.encendido(f, level.getGameTime())) {
                c.quemado = 14;
                p.hurt(level.damageSources().magic(), 5 + nivel);
                subirRastro(3);
                level.playSound(null, p.blockPosition(), CromoRegistro.SON_LASER.get(), SoundSource.PLAYERS, 0.8f, 1);
                return;
            }
    }

    // ------------------------------------------------------------------ las salas

    private Vec3 cercaDe(ServerPlayer p) {
        Fortaleza.Sala s = plano.salas.get(Conexion.de(p).sala);
        if (s.clase() == Fortaleza.Clase.SALTOS)
            return new Vec3(s.x() + 0.5, s.y() + 1, s.z() + 0.5);
        for (int i = 0; i < 12; i++) {
            Vec3 v = hueco(s);
            if (v.distanceToSqr(p.position()) > 25)
                return v;
        }
        return hueco(s);
    }

    /** Un sitio libre de esa sala. */
    private Vec3 hueco(Fortaleza.Sala s) {
        for (int i = 0; i < 30; i++) {
            double a = level.random.nextDouble() * Mth.TWO_PI, r = 2 + level.random.nextDouble() * (s.r() - 4);
            BlockPos b = BlockPos.containing(s.x() + 0.5 + Math.cos(a) * r, s.y() + 1, s.z() + 0.5 + Math.sin(a) * r);
            if (level.getBlockState(b).isAir() && level.getBlockState(b.above()).isAir() && !level.getBlockState(b.below()).isAir())
                return Vec3.atBottomCenterOf(b);
        }
        return s.centro();
    }

    @Nullable
    public ProgramaMalo sacar(EntityType<? extends ProgramaMalo> tipo, Vec3 v, boolean cuenta) {
        ProgramaMalo m = tipo.create(level);
        if (m == null)
            return null;
        m.preparar(this, nivel);
        m.moveTo(v.x, v.y + (tipo == CromoRegistro.CENTINELA.get() ? 3 : 0), v.z, level.random.nextFloat() * 360, 0);
        level.addFreshEntity(m);
        level.sendParticles(ProgramaMalo.polvo(m.color(), 1.3f), v.x, v.y + 0.6, v.z, 20, 0.3, 0.6, 0.3, 0.1);
        if (cuenta)
            vivos.add(m);
        return m;
    }

    private void activar(int n) {
        estado[n] = ACTIVA;
        Fortaleza.Sala s = plano.salas.get(n);
        switch (s.clase()) {
            case ENJAMBRE -> {
                oleada(s);
                decir("¡Virus! Límpialos todos para abrir el muro", ChatFormatting.RED);
            }
            case DATOS -> {
                List<BlockPos> nodos = plano.nodos(s);
                // en los servidores buenos, uno de los nodos puede ser un troyano
                if (nivel > 0 && plano.azar(n, 500) < 0.35f + nivel * 0.15f) {
                    BlockPos b = nodos.get(plano.azar(n, 501) < 0.5f ? 0 : 1);
                    level.setBlockAndUpdate(b, Blocks.AIR.defaultBlockState());
                    vacios.add(b);
                    sacar(CromoRegistro.TROYANO.get(), Vec3.atBottomCenterOf(b), true);
                }
                if (nivel > 0 || !s.principal())
                    for (int i = 0; i < 1 + nivel; i++)
                        sacar(CromoRegistro.VIRUS.get(), hueco(s), true);
                decir(s.principal() ? "Rompe el código de los nodos para abrir el muro" : "Aquí hay datos", ChatFormatting.AQUA);
            }
            case TESORO -> {
                for (int i = 0; i < 1 + nivel / 2; i++)
                    sacar((nivel == 0 ? CromoRegistro.CENTINELA : CromoRegistro.RASTREADOR).get(), hueco(s), true);
                decir("Una bóveda, y está vigilada", ChatFormatting.LIGHT_PURPLE);
            }
            case LASERES, SALTOS -> {
                if (nivel >= 2)
                    sacar(CromoRegistro.CENTINELA.get(), new Vec3(s.x() + 0.5, s.y() + 2, s.z() + 0.5), true);
                decir(s.clase() == Fortaleza.Clase.LASERES ? "Pasa cuando se apaguen los láseres" : "Salta de cubo en cubo. Si te caes, vuelves aquí", ChatFormatting.AQUA);
                estado[n] = LIMPIA;
            }
            case NUCLEO -> {
                jefe = CromoRegistro.DAEMON.get().create(level);
                if (jefe == null)
                    return;
                jefe.preparar(this, nivel);
                double mas = 1 + 0.4 * (jugadores.size() - 1);
                jefe.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH).setBaseValue(jefe.getMaxHealth() * mas);
                jefe.setHealth(jefe.getMaxHealth());
                jefe.colocar(s.centro());
                level.addFreshEntity(jefe);
                jefe.anclar(level, plano.anclas());
                sonar(CromoRegistro.SON_DAEMON.get(), 1, 0.9f);
                decir("El Daemon guarda el núcleo. Rompe sus anclas", ChatFormatting.RED);
            }
            default -> estado[n] = LIMPIA;
        }
    }

    private void oleada(Fortaleza.Sala s) {
        int k = ++oleada[s.n()], virus = Math.round((2 + nivel * 0.7f + k) * (1 + 0.5f * (jugadores.size() - 1)));
        for (int i = 0; i < virus; i++)
            sacar(CromoRegistro.VIRUS.get(), hueco(s), true);
        for (int i = 0; i < (k > 1 ? 1 + nivel / 2 : nivel / 2); i++)
            sacar(CromoRegistro.CENTINELA.get(), hueco(s), true);
        if (nivel >= 2 && k == 2)
            sacar(CromoRegistro.RASTREADOR.get(), hueco(s), true);
    }

    private boolean quedan(Fortaleza.Sala s) {
        for (ProgramaMalo m : vivos)
            if (!(m instanceof TroyanoEntity t && t.despierto() == 0 && s.clase() != Fortaleza.Clase.DATOS) && s.dentro(m.getX(), m.getY(), m.getZ(), 12))
                return true;
        return false;
    }

    private void sala(int n) {
        if (reloj % 10 != 0)
            return;
        Fortaleza.Sala s = plano.salas.get(n);
        // el que se cae al vacío, fuera
        for (ProgramaMalo m : vivos)
            if (m.getY() < 60)
                m.discard();
        if (quedan(s))
            return;
        switch (s.clase()) {
            case ENJAMBRE -> {
                if (oleada[n] < (nivel >= 2 ? 3 : 2)) {
                    oleada(s);
                    sonar(CromoRegistro.SON_VIRUS.get(), 1, 0.7f);
                } else
                    limpia(n);
            }
            case DATOS, TESORO -> {
                for (BlockPos b : plano.nodos(s))
                    if (!vacios.contains(b))
                        return;
                limpia(n);
            }
            case NUCLEO -> {
            }
            default -> limpia(n);
        }
    }

    private void limpia(int n) {
        estado[n] = LIMPIA;
        Fortaleza.Sala s = plano.salas.get(n);
        if (s.clase() == Fortaleza.Clase.ENJAMBRE)
            ganar(20 + nivel * 15);
        for (ServerPlayer p : gente())
            Conexion.de(p).memoria = Conexion.MEMORIA;
        if (!plano.cerrada(n))
            return;
        for (BlockPos b : plano.barrera(plano.salida(n))) {
            level.setBlock(b, Blocks.AIR.defaultBlockState(), 2 | 16);
            if (level.random.nextInt(2) == 0)
                level.sendParticles(ProgramaMalo.polvo(0xFF2A4A, 1.2f), b.getX() + 0.5, b.getY() + 0.5, b.getZ() + 0.5, 4, 0.3, 0.3, 0.3, 0.05);
        }
        sonar(CromoRegistro.SON_MURO.get(), 1, 1);
        decir("El muro ha caído. Sigue adelante", ChatFormatting.GREEN);
    }

    public void ganar(int d) {
        datos += d;
    }

    /** Lo llama cada enemigo al morir. */
    public void muerto(ProgramaMalo m) {
        ganar(m instanceof VirusEntity v ? v.pequeno() ? 2 : 3 : m instanceof AnclaEntity ? 5 : m instanceof TroyanoEntity ? 40 + nivel * 20 : 8);
        if (m != jefe)
            return;
        ganada = true;
        ganar(100 + nivel * 100);
        for (ProgramaMalo x : List.copyOf(vivos))
            x.discard();
        for (RastreadorEntity x : level.getEntitiesOfClass(RastreadorEntity.class, m.getBoundingBox().inflate(80)))
            x.discard();
        BlockPos b = plano.salidaFinal();
        level.setBlockAndUpdate(b, CiberBlocks.SALIDA.getDefaultState());
        level.sendParticles(ParticleTypes.END_ROD, b.getX() + 0.5, b.getY() + 1, b.getZ() + 0.5, 60, 0.5, 1.5, 0.5, 0.1);
        estado[plano.nucleo().n()] = LIMPIA;
        for (ServerPlayer p : gente()) {
            p.playNotifySound(CromoRegistro.SON_ENCARGO_HECHO.get(), SoundSource.PLAYERS, 1, 1);
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket(Component.literal("SERVIDOR ABIERTO").withStyle(ChatFormatting.AQUA)));
            p.connection.send(new net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket(Component.literal("Sal por el círculo de luz con todo").withStyle(ChatFormatting.WHITE)));
            LogrosCromo.dar(p, "daemon");
        }
    }

    // ------------------------------------------------------------------ los nodos

    public void abrir(ServerPlayer p, BlockPos b) {
        boolean boveda = level.getBlockState(b).getValue(NodoBlock.BOVEDA);
        for (Map.Entry<UUID, Intento> e : intentos.entrySet())
            if (e.getValue().nodo.equals(b) && !e.getKey().equals(p.getUUID()) && level.getPlayerByUUID(e.getKey()) != null && level.getGameTime() - e.getValue().desde < 1400) {
                p.displayClientMessage(Component.literal("Ya lo está abriendo otro").withStyle(ChatFormatting.GOLD), true);
                return;
            }
        Intento i = new Intento(b, level.random.nextLong(), nivel + (boveda ? 1 : 0), level.getGameTime());
        intentos.put(p.getUUID(), i);
        CodigoPayload.enviar(p, i);
    }

    /** Lo que ha metido en la pantalla. Se comprueba aquí: su juego solo dice qué casillas ha tocado. */
    public void resolver(ServerPlayer p, List<Integer> casillas) {
        Intento i = intentos.remove(p.getUUID());
        if (i == null || vacios.contains(i.nodo) || p.position().distanceToSqr(i.nodo.getCenter()) > 100)
            return;
        Brecha k = new Brecha(i.codigo, i.dificultad);
        // unos segundos de más, por si la conexión va lenta
        int m = level.getGameTime() - i.desde > (k.segundos + 12) * 20L ? 0 : Math.max(0, k.comprobar(casillas));
        if (m == 0) {
            subirRastro(9 + nivel * 2);
            level.playSound(null, i.nodo, CromoRegistro.SON_CODIGO_MAL.get(), SoundSource.BLOCKS, 1, 1);
            p.displayClientMessage(Component.literal("Código rechazado: sube el rastro y salen más virus").withStyle(ChatFormatting.RED), true);
            for (int n = 0; n < 1 + nivel / 2; n++)
                sacar(CromoRegistro.VIRUS.get(), hueco(plano.salas.get(Conexion.de(p).sala)), true);
            return;
        }
        boolean boveda = level.getBlockState(i.nodo).getValue(NodoBlock.BOVEDA);
        int gana = Integer.bitCount(m) * (25 + nivel * 20) * (boveda ? 2 : 1) + (k.todas(m) ? 20 + nivel * 15 : 0);
        ganar(gana);
        vacios.add(i.nodo);
        level.setBlockAndUpdate(i.nodo, level.getBlockState(i.nodo).setValue(NodoBlock.VACIO, true));
        level.playSound(null, i.nodo, CromoRegistro.SON_CODIGO_BIEN.get(), SoundSource.BLOCKS, 1, 1);
        level.sendParticles(ParticleTypes.END_ROD, i.nodo.getX() + 0.5, i.nodo.getY() + 1.4, i.nodo.getZ() + 0.5, 20, 0.2, 0.5, 0.2, 0.05);
        p.displayClientMessage(Component.literal("+" + gana + " datos" + (k.todas(m) ? ", código perfecto" : "")).withStyle(ChatFormatting.GREEN), true);
        LogrosCromo.dar(p, "primer_nodo");
        if (k.todas(m) && k.dificultad >= 3)
            LogrosCromo.dar(p, "codigo_perfecto");
    }

    /** Qué hay que hacer ahora, para la pantalla. */
    public String objetivo(int sala) {
        if (ganada)
            return "Sal por el círculo de luz";
        if (rastro >= 100)
            return "¡Te han localizado! Acaba ya o huye";
        Fortaleza.Sala s = plano.salas.get(sala);
        if (estado[sala] == LIMPIA)
            return s.principal() ? "Sigue el camino hasta el núcleo" : "Vuelve al camino";
        return switch (s.clase()) {
            case ENJAMBRE -> "Elimina los virus (" + vivos.size() + ")";
            case DATOS -> "Abre los nodos (" + plano.nodos(s).stream().filter(vacios::contains).count() + " de 2)";
            case TESORO -> "Abre la bóveda";
            case NUCLEO -> jefe != null && jefe.escudo() > 0 ? "Rompe las anclas (" + jefe.escudo() + ")" : "Destruye al Daemon";
            default -> "Sigue el camino hasta el núcleo";
        };
    }

    public void cerrar() {
        cerrada = true;
        for (ProgramaMalo m : List.copyOf(vivos))
            m.discard();
        if (jefe != null)
            jefe.discard();
    }
}
