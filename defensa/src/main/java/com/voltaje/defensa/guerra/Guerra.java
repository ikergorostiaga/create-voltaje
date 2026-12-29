package com.voltaje.defensa.guerra;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import org.jetbrains.annotations.Nullable;

import com.voltaje.VoltajeItems;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaItems;
import com.voltaje.defensa.DefensaLogros;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.nucleo.Dificultad;
import com.voltaje.defensa.nucleo.Noche;
import com.voltaje.defensa.nucleo.Oleadas;

import it.unimi.dsi.fastutil.ints.IntList;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitlesAnimationPacket;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.BossEvent;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.FireworkRocketEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.item.component.Fireworks;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Una guerra entre dos núcleos: un rato para prepararse, la batalla (gana el que tira el núcleo del otro) y el final. */
public class Guerra {

    /** Marca de los enemigos que manda la Máquina: el sitio de su núcleo. */
    static final String ETIQUETA = "GuerraMaquina";

    public static final int PAZ = 0, PREPARA = 1, BATALLA = 2, FIN = 3;
    public static final String[] FASES = { "En paz", "Preparación", "¡En guerra!", "Fin de la guerra" };

    private static final int PREPARA_MAQUINA = 20 * 60, PREPARA_RIVAL = 20 * 120, DURA = 20 * 60 * 10;
    /** Cuando hay prisa (los núcleos con esa marca, para probarlos), todo va más rápido. */
    private static final int PREPARA_PRISA = 20 * 12;
    /** Segundos sin nadie de un equipo para darlo por retirado, y a qué distancia cuenta que está. */
    private static final int SIN_NADIE = 60, LEJOS = 140;
    private static final int CADA_TANDA = 20 * 35, CADA_REFUERZO = 20 * 80;
    /** Cada cuántos ticks sube un piso del fuerte, y cada cuántos se quita una capa. */
    private static final int CADA_PISO = 12, CADA_CAPA = 3, REVIENTA = 100;
    /** Con qué oleada se comparan los enemigos de cada nivel. */
    private static final int[] NIVEL = { 2, 5, 9, 13 };

    /** El 0 es el que reta (o el que se enfrenta a la Máquina); el 1, el otro. */
    final GlobalPos[] bandos = new GlobalPos[2];
    @Nullable
    Fuerte fuerte;
    Dificultad dificultad = Dificultad.NORMAL;
    /** La ha empezado un pulso de redstone: sigue aunque no haya nadie. */
    boolean sola = false;
    int fase = PREPARA;
    /** Ticks que le quedan a la fase, y los que lleva. */
    int queda = 0, lleva = 0;
    private int tandas = 0, ganador = -1;
    private final int[] ausente = new int[2];
    /** Los trozos de mundo que ha dejado cargados. */
    private final Set<Long> cargados = new LinkedHashSet<>();
    private final ServerBossEvent[] barras = new ServerBossEvent[2];

    Guerra(GlobalPos a, GlobalPos b) {
        bandos[0] = a;
        bandos[1] = b;
        for (int i = 0; i < 2; i++)
            barras[i] = new ServerBossEvent(Component.empty(), BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.NOTCHED_10);
    }

    /** 0 o 1 si ese núcleo está en esta guerra; -1 si no. */
    int lado(@Nullable GlobalPos p) {
        return bandos[0].equals(p) ? 0 : bandos[1].equals(p) ? 1 : -1;
    }

    public GlobalPos otro(GlobalPos p) {
        return bandos[lado(p) == 0 ? 1 : 0];
    }

    public int fase() {
        return fase;
    }

    public int queda() {
        return queda;
    }

    private ServerLevel mundo(MinecraftServer server) {
        ServerLevel l = server.getLevel(bandos[0].dimension());
        return l == null ? server.overworld() : l;
    }

    @Nullable
    private NucleoGuerraBlockEntity nucleo(ServerLevel level, int lado) {
        return level.getBlockEntity(bandos[lado].pos()) instanceof NucleoGuerraBlockEntity n ? n : null;
    }

    private static Equipo equipo(MinecraftServer server, GlobalPos p) {
        return Guerras.get(server).apuntar(p);
    }

    /** Los que están jugando de ese equipo. */
    private List<ServerPlayer> gente(MinecraftServer server, int lado) {
        List<ServerPlayer> l = new ArrayList<>();
        for (java.util.UUID id : equipo(server, bandos[lado]).miembros.keySet()) {
            ServerPlayer p = server.getPlayerList().getPlayer(id);
            if (p != null)
                l.add(p);
        }
        return l;
    }

    /** Los que ven las barras: los dos equipos y los que miran de cerca. */
    private Set<ServerPlayer> publico(MinecraftServer server) {
        Set<ServerPlayer> s = new LinkedHashSet<>(gente(server, 0));
        s.addAll(gente(server, 1));
        for (ServerPlayer p : mundo(server).players())
            for (GlobalPos b : bandos)
                if (p.distanceToSqr(b.pos().getCenter()) < 80 * 80)
                    s.add(p);
        return s;
    }

    // ------------------------------------------------------------------ las fases

    void empezar(MinecraftServer server) {
        ServerLevel level = mundo(server);
        NucleoGuerraBlockEntity a = nucleo(level, 0);
        boolean prisa = a != null && a.prisa;
        queda = fuerte == null ? PREPARA_RIVAL : PREPARA_MAQUINA;
        if (prisa)
            queda = PREPARA_PRISA;
        for (int i = 0; i < 2; i++) {
            ChunkPos c = new ChunkPos(bandos[i].pos());
            for (int dx = -1; dx <= 1; dx++)
                for (int dz = -1; dz <= 1; dz++)
                    cargar(level, new ChunkPos(c.x + dx, c.z + dz));
        }
        if (fuerte != null) {
            fuerte.trozos().forEach(c -> cargar(level, c));
            BlockPos f = fuerte.centro, n = bandos[0].pos();
            int lejos = (int) Math.round(Math.sqrt(f.distSqr(n)));
            anuncia(server, 0, "La Máquina llega", "Su fuerte se levanta a " + lejos + " bloques, al " + punto(f, n), ChatFormatting.RED);
            decir(server, Component.literal("La Máquina levanta un fuerte a " + lejos + " bloques al " + punto(f, n)
                    + ". Cuando acabe la cuenta atrás, defiende tu núcleo y destruye el suyo.").withStyle(ChatFormatting.GOLD));
        } else {
            for (int i = 0; i < 2; i++)
                anuncia(server, i, "¡Guerra!", "Contra " + equipo(server, bandos[1 - i]).nombre() + ", en 2 minutos", ChatFormatting.GOLD);
        }
        sonido(server, SoundEvents.RAID_HORN.value(), 0.8f);
    }

    private void cargar(ServerLevel level, ChunkPos c) {
        if (level.setChunkForced(c.x, c.z, true))
            cargados.add(c.toLong());
    }

    /** Cada tick. Devuelve si ya se ha acabado del todo. */
    boolean tick(MinecraftServer server) {
        ServerLevel level = mundo(server);
        lleva++;
        queda--;
        if (fase == FIN)
            return fin(server, level);
        if (fase == PREPARA) {
            if (fuerte != null)
                desplegar(level);
            if (queda == 20 * 10 || queda < 20 * 6 && queda > 0 && queda % 20 == 0)
                sonido(server, SoundEvents.NOTE_BLOCK_PLING.value(), queda <= 20 ? 1.4f : 1f);
            if (queda <= 0)
                batalla(server, level);
        } else
            batallar(server, level);
        if (lleva % 20 == 0 && fase != FIN)
            segundo(server, level);
        return false;
    }

    private void desplegar(ServerLevel level) {
        if (lleva == 20)
            fuerte.preparar(level);
        int t = lleva - 30;
        if (t >= 0 && t % CADA_PISO == 0 && t / CADA_PISO < Fuerte.PISOS)
            fuerte.piso(level, t / CADA_PISO);
        if (t == CADA_PISO * Fuerte.PISOS)
            fuerte.rematar(level, dificultad);
    }

    private void batalla(MinecraftServer server, ServerLevel level) {
        fase = BATALLA;
        queda = DURA;
        lleva = 0;
        for (int i = 0; i < 2; i++) {
            NucleoGuerraBlockEntity n = nucleo(level, i);
            if (n != null)
                n.aLaGuerra();
            anuncia(server, i, "¡A la guerra!", "Destruye su núcleo y que no caiga el tuyo", ChatFormatting.RED);
        }
        sonido(server, DefensaRegistro.SON_GUERRA.get(), 1);
        for (GlobalPos b : bandos)
            level.playSound(null, b.pos(), DefensaRegistro.SON_GUERRA.get(), SoundSource.BLOCKS, 6f, 1f);
    }

    private void batallar(MinecraftServer server, ServerLevel level) {
        for (int i = 0; i < 2; i++)
            if (nucleo(level, i) == null) {
                acabar(server, 1 - i, "Se ha quedado sin núcleo");
                return;
            }
        if (fuerte != null) {
            if (lleva % CADA_TANDA == 40)
                tanda(level);
            if (lleva % CADA_REFUERZO == 0 && suyos(level, true) < 2 + dificultad.ordinal())
                for (int i = 0; i < 2; i++)
                    fuerte.guardia(level, DefensaRegistro.ASALTO.get(), level.random.nextInt(9), true);
        }
        if (queda == 20 * 60)
            decir(server, Component.literal("¡Queda un minuto!").withStyle(ChatFormatting.GOLD));
        if (queda <= 0) {
            float a = nucleo(level, 0).parte(), b = nucleo(level, 1).parte();
            acabar(server, Math.abs(a - b) < 0.005f ? -1 : a > b ? 0 : 1, "Se acabó el tiempo");
        }
    }

    private int suyos(ServerLevel level, boolean guardias) {
        long yo = bandos[1].pos().asLong();
        int n = 0;
        for (var e : level.getAllEntities())
            if (e instanceof Mob m && m.isAlive() && m.getPersistentData().getLong(ETIQUETA) == yo && guardias != m.getPersistentData().contains(Oleadas.ETIQUETA))
                n++;
        return n;
    }

    /** Un grupo que sale del fuerte hacia tu núcleo. Cada vez son más duros; en los niveles altos, a mitad de la batalla sale un jefe. */
    private void tanda(ServerLevel level) {
        BlockPos nucleo = bandos[0].pos();
        int nivel = NIVEL[dificultad.ordinal()] + tandas / 2, cuantos = 2 + dificultad.ordinal() + Math.min(4, tandas / 3), max = 10 + 4 * dificultad.ordinal();
        cuantos = Math.min(cuantos, max - suyos(level, false));
        if (tandas == 8 && dificultad.ordinal() >= Dificultad.DIFICIL.ordinal())
            marcar(Oleadas.crearJefe(level, nucleo, fuerte.puerta(level, nucleo), nivel, dificultad, Oleadas.COLOSO));
        for (int i = 0; i < cuantos; i++)
            marcar(Oleadas.crear(level, nucleo, fuerte.puerta(level, nucleo), nivel, dificultad, Noche.NORMAL));
        if (cuantos > 0)
            level.playSound(null, fuerte.puerta(level, nucleo), DefensaRegistro.SON_CUERNO.get(), SoundSource.HOSTILE, 4f, 1.15f);
        tandas++;
    }

    private void marcar(@Nullable Mob m) {
        if (m != null)
            m.getPersistentData().putLong(ETIQUETA, bandos[1].pos().asLong());
    }

    private void segundo(MinecraftServer server, ServerLevel level) {
        Set<ServerPlayer> ven = publico(server);
        for (int i = 0; i < 2; i++) {
            NucleoGuerraBlockEntity n = nucleo(level, i);
            Equipo e = equipo(server, bandos[i]);
            float parte = n == null ? 1 : n.parte(), escudo = n == null ? 0 : n.escudoParte();
            barras[i].setColor(e.color.barra);
            barras[i].setProgress(Math.max(0, Math.min(1, parte)));
            barras[i].setName(Component.literal(e.nombre() + "  ·  " + (fase == PREPARA ? "empieza en " + reloj(queda)
                    : "Núcleo " + (int) Math.ceil(parte * 100) + "%" + (escudo > 0 ? " + escudo" : "") + (i == 0 ? "  ·  " + reloj(queda) : ""))));
            for (ServerPlayer p : List.copyOf(barras[i].getPlayers()))
                if (!ven.contains(p))
                    barras[i].removePlayer(p);
            ven.forEach(barras[i]::addPlayer);
        }
        if (sola || fase != BATALLA)
            return;
        for (int i = 0; i < (fuerte == null ? 2 : 1); i++) {
            boolean hay = false;
            for (ServerPlayer p : gente(server, i))
                hay |= fuerte == null || p.level() == level && (cerca(p, 0) || cerca(p, 1));
            ausente[i] = hay ? 0 : ausente[i] + 1;
            if (ausente[i] > SIN_NADIE) {
                acabar(server, 1 - i, "No queda nadie para luchar");
                return;
            }
        }
    }

    private boolean cerca(ServerPlayer p, int lado) {
        return p.distanceToSqr(bandos[lado].pos().getCenter()) < LEJOS * LEJOS;
    }

    private static String reloj(int ticks) {
        int s = Math.max(0, (ticks + 19) / 20);
        return s / 60 + ":" + (s % 60 < 10 ? "0" : "") + s % 60;
    }

    /** El punto cardinal en el que está a, visto desde b. */
    private static String punto(BlockPos a, BlockPos b) {
        String[] n = { "este", "sureste", "sur", "suroeste", "oeste", "noroeste", "norte", "noreste" };
        return n[Math.floorMod((int) Math.round(Math.atan2(a.getZ() - b.getZ(), a.getX() - b.getX()) / (Math.PI / 4)), 8)];
    }

    // ------------------------------------------------------------------ el final

    /** Ese núcleo se ha quedado sin vida, lo han quitado o su equipo se rinde. */
    void caido(MinecraftServer server, GlobalPos p) {
        int l = lado(p);
        if (l < 0 || fase == FIN)
            return;
        ServerLevel level = mundo(server);
        Vec3 c = p.pos().getCenter();
        Danos.efectoExplosion(level, c, 0.5f);
        Danos.particulas(level, ParticleTypes.FLASH, c, 3, 0.5, 0);
        Danos.particulas(level, ParticleTypes.END_ROD, c, 120, 0.3, 0.5);
        level.playSound(null, p.pos(), SoundEvents.BEACON_DEACTIVATE, SoundSource.BLOCKS, 5f, 0.5f);
        acabar(server, 1 - l, "El núcleo de " + equipo(server, p).nombre() + " ha caído");
    }

    private void acabar(MinecraftServer server, int gana, String porque) {
        ServerLevel level = mundo(server);
        fase = FIN;
        lleva = 0;
        ganador = gana;
        queda = fuerte == null ? 20 * 10 : REVIENTA + CADA_CAPA * fuerte.alto() + 20;
        for (int i = 0; i < 2; i++) {
            barras[i].removeAllPlayers();
            NucleoGuerraBlockEntity n = nucleo(level, i);
            if (n != null)
                n.enPaz();
            anuncia(server, i, gana < 0 ? "Empate" : gana == i ? "¡VICTORIA!" : "Derrota", porque, gana < 0 ? ChatFormatting.YELLOW : gana == i ? ChatFormatting.GREEN : ChatFormatting.RED);
            for (ServerPlayer p : gente(server, i))
                suena(p, gana == i ? SoundEvents.UI_TOAST_CHALLENGE_COMPLETE : SoundEvents.WITHER_DEATH, gana == i ? 1 : 0.6f);
        }
        if (fuerte != null) {
            long yo = bandos[1].pos().asLong();
            List<Mob> fuera = new ArrayList<>();
            for (var e : level.getAllEntities())
                if (e instanceof Mob m && m.getPersistentData().getLong(ETIQUETA) == yo)
                    fuera.add(m);
            for (Mob m : fuera) {
                level.sendParticles(ParticleTypes.POOF, m.getX(), m.getY() + 1, m.getZ(), 12, 0.3, 0.6, 0.3, 0.03);
                m.discard();
            }
        }
        if (gana >= 0 && !equipo(server, bandos[gana]).maquina)
            premio(server, level, gana);
    }

    private void premio(MinecraftServer server, ServerLevel level, int gana) {
        BlockPos n = bandos[gana].pos();
        if (fuerte != null) {
            int k = dificultad.ordinal() + 1;
            soltar(level, n, DefensaItems.CHATARRA_ASEDIO.get(), 8 * k);
            soltar(level, n, Items.IRON_INGOT, 10 * k);
            soltar(level, n, VoltajeItems.LINGOTE_ACERO.get(), 6 * k);
            soltar(level, n, Items.DIAMOND, 2 * k);
            soltar(level, n, DefensaItems.MEJORA_DANO.get(), (k + 1) / 2);
            ExperienceOrb.award(level, n.above().getCenter(), 150 * k);
        }
        for (ServerPlayer p : gente(server, gana)) {
            DefensaLogros.dar(p, fuerte != null ? "guerra_maquina" : "guerra_rival");
            if (fuerte != null && dificultad.ordinal() >= Dificultad.DIFICIL.ordinal())
                DefensaLogros.dar(p, "guerra_dificil");
        }
    }

    private static void soltar(ServerLevel level, BlockPos n, Item item, int cuantos) {
        while (cuantos > 0) {
            ItemStack s = new ItemStack(item, Math.min(cuantos, item.getDefaultMaxStackSize()));
            cuantos -= s.getCount();
            ItemEntity e = new ItemEntity(level, n.getX() + 0.5, n.getY() + 1.4, n.getZ() + 0.5, s, level.random.nextGaussian() * 0.06, 0.3, level.random.nextGaussian() * 0.06);
            e.setDefaultPickUpDelay();
            level.addFreshEntity(e);
        }
    }

    private boolean fin(MinecraftServer server, ServerLevel level) {
        Equipo g = ganador < 0 ? null : Guerras.get(server).equipo(bandos[ganador]);
        if (g != null && !g.maquina && lleva % 12 == 0 && lleva < 160)
            cohete(level, bandos[ganador].pos(), g.color.color);
        if (fuerte != null) {
            if (lleva < REVIENTA && ganador == 0 && lleva % 5 == 0)
                fuerte.reventar(level);
            int t = lleva - REVIENTA;
            if (t >= 0 && t % CADA_CAPA == 0 && t / CADA_CAPA < fuerte.alto())
                fuerte.devolver(level, t / CADA_CAPA);
        }
        if (queda > 0)
            return false;
        for (long c : cargados)
            level.setChunkForced(ChunkPos.getX(c), ChunkPos.getZ(c), false);
        return true;
    }

    private static void cohete(ServerLevel level, BlockPos n, int color) {
        ItemStack s = new ItemStack(Items.FIREWORK_ROCKET);
        FireworkExplosion.Shape[] f = FireworkExplosion.Shape.values();
        s.set(DataComponents.FIREWORKS, new Fireworks(1, List.of(new FireworkExplosion(f[level.random.nextInt(f.length)], IntList.of(color, 0xFFFFFF), IntList.of(color), true, true))));
        double x = n.getX() + 0.5 + level.random.nextGaussian() * 5, z = n.getZ() + 0.5 + level.random.nextGaussian() * 5;
        level.addFreshEntity(new FireworkRocketEntity(level, x, level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)) + 1, z, s));
    }

    // ------------------------------------------------------------------ avisos

    private void anuncia(MinecraftServer server, int lado, String titulo, String abajo, ChatFormatting color) {
        for (ServerPlayer p : gente(server, lado)) {
            p.connection.send(new ClientboundSetTitlesAnimationPacket(6, 60, 16));
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(abajo).withStyle(ChatFormatting.GRAY)));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(titulo).withStyle(color, ChatFormatting.BOLD)));
        }
    }

    private void decir(MinecraftServer server, Component c) {
        for (GlobalPos b : bandos)
            Guerras.decir(server, equipo(server, b), c);
    }

    private void sonido(MinecraftServer server, SoundEvent s, float tono) {
        for (int i = 0; i < 2; i++)
            for (ServerPlayer p : gente(server, i))
                suena(p, s, tono);
    }

    private static void suena(ServerPlayer p, SoundEvent s, float tono) {
        p.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(s), SoundSource.MASTER, p.getX(), p.getY(), p.getZ(), 1f, tono, 0));
    }

    // ------------------------------------------------------------------ guardar

    CompoundTag guardar() {
        CompoundTag t = new CompoundTag();
        t.put("A", Equipo.escribir(bandos[0]));
        t.put("B", Equipo.escribir(bandos[1]));
        if (fuerte != null)
            t.put("Fuerte", fuerte.guardar());
        t.putInt("Dificultad", dificultad.ordinal());
        t.putBoolean("Sola", sola);
        t.putInt("Fase", fase);
        t.putInt("Queda", queda);
        t.putInt("Lleva", lleva);
        t.putInt("Tandas", tandas);
        t.putInt("Ganador", ganador);
        t.putLongArray("Cargados", cargados.stream().mapToLong(Long::longValue).toArray());
        return t;
    }

    static Guerra cargar(CompoundTag t) {
        Guerra g = new Guerra(Equipo.leer(t.getCompound("A")), Equipo.leer(t.getCompound("B")));
        if (t.contains("Fuerte"))
            g.fuerte = Fuerte.cargar(t.getCompound("Fuerte"));
        g.dificultad = Dificultad.de(t.getInt("Dificultad"));
        g.sola = t.getBoolean("Sola");
        g.fase = t.getInt("Fase");
        g.queda = t.getInt("Queda");
        g.lleva = t.getInt("Lleva");
        g.tandas = t.getInt("Tandas");
        g.ganador = t.getInt("Ganador");
        for (long c : t.getLongArray("Cargados"))
            g.cargados.add(c);
        return g;
    }
}
