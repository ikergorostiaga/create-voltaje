package com.voltaje.defensa.guerra;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.TieneEnergia;
import com.voltaje.defensa.BloqueDefensa;
import com.voltaje.defensa.Danos;
import com.voltaje.defensa.DefensaRegistro;
import com.voltaje.defensa.nucleo.Asediable;
import com.voltaje.defensa.nucleo.Dificultad;
import com.voltaje.generador.BloqueConBE;
import com.voltaje.motor.MotorElectricoBlockEntity.MotorEnergyStorage;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.energy.IEnergyStorage;

/**
 * El corazón de una base en la guerra de bases. Tiene dueño, equipo y color; en su pantalla se reta a los otros núcleos o a la
 * Máquina. En la batalla gana el que deja sin vida el núcleo del otro. La energía le recarga un escudo.
 */
public class NucleoGuerraBlockEntity extends SmartBlockEntity
        implements IHaveGoggleInformation, TieneEnergia, Asediable, BloqueDefensa.ConPantalla, BloqueDefensa.ConDueno, BloqueDefensa.AlRomper,
        BloqueDefensa.ConComparador {

    public static final int CAPACIDAD = 200_000, VIDA_MAX = 400, ESCUDO_MAX = 200;
    /** El escudo se recarga si lleva un rato sin que le den: puntos por segundo, y lo que cuesta cada uno. */
    private static final int FE_POR_ESCUDO = 500, RECARGA = 5, TRANQUILO = 20 * 6;
    /** Lo más que quita un solo golpe: ni un misil lo tira de una vez. */
    private static final float TOPE = 40;

    public static final int UNIR = 0, COLOR = 1, ABIERTO = 2, RETAR = 3, ACEPTAR = 4, RECHAZAR = 5, NIVEL = 6, MAQUINA = 7, RENDIRSE = 8;

    /** Los cargados en el servidor. */
    private static final Set<NucleoGuerraBlockEntity> CARGADOS = ConcurrentHashMap.newKeySet();

    /** Uno de los otros núcleos, como sale en la pantalla. */
    public record Rival(BlockPos pos, String nombre, int color, int lejos, int estado) {
        /** Se le puede retar; ya le has retado; te ha retado él; está luchando con otro; está demasiado cerca. */
        public static final int LIBRE = 0, RETADO = 1, TE_RETA = 2, OCUPADO = 3, PEGADO = 4;
    }

    private final MotorEnergyStorage energy = new MotorEnergyStorage(CAPACIDAD, 10_000);
    private float vida = VIDA_MAX, escudo = 0;
    private int fase = Guerra.PAZ, queda = 0, reloj = 0, golpeEn = -1000;
    private boolean maquina = false, conRedstone = false;
    /** Solo para las pruebas: que la guerra se prepare enseguida. */
    boolean prisa = false;
    private Dificultad dificultad = Dificultad.NORMAL;
    private boolean cambiado = false;

    // lo que sabe el cliente
    private int color = 0;
    private String nombre = "", nombreRival = "", retador = "";
    private boolean abierto = true;
    @Nullable
    private UUID jefe;
    private final List<UUID> ids = new ArrayList<>();
    private final List<String> miembros = new ArrayList<>();
    private final List<Rival> rivales = new ArrayList<>();
    private int colorRival = 1;
    private float parteRival = 1, escudoRival = 0;
    private BlockPos sitioRival = BlockPos.ZERO;
    /** Solo en el cliente: cuándo le han dado por última vez, si ha parado el escudo, y lo que se ve de la vida, que baja poco a poco. */
    public int dadoEn = -1000;
    public boolean enEscudo;
    public float vista = 1, vistaAntes = 1;

    public NucleoGuerraBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    @Override
    public IEnergyStorage getEnergyStorage() {
        return energy;
    }

    public static List<NucleoGuerraBlockEntity> cerca(Level level, Vec3 c, double radio) {
        return CARGADOS.stream().filter(n -> !n.isRemoved() && n.level == level && n.worldPosition.getCenter().distanceToSqr(c) < radio * radio).toList();
    }

    @Override
    public void initialize() {
        super.initialize();
        if (level != null && !level.isClientSide)
            CARGADOS.add(this);
    }

    @Override
    public void invalidate() {
        super.invalidate();
        CARGADOS.remove(this);
    }

    private GlobalPos yo() {
        return GlobalPos.of(level.dimension(), worldPosition);
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        super.tick();
        reloj++;
        if (!(level instanceof ServerLevel server)) {
            vistaAntes = vista;
            vista += (parte() - vista) * 0.12f;
            return;
        }
        if (reloj % 20 == 0)
            recargar();
        if (reloj % 20 == 0 || cambiado)
            enterarse(server);
    }

    private void recargar() {
        if (escudo >= escudoMax() || reloj - golpeEn < TRANQUILO)
            return;
        int n = Math.min(RECARGA, (int) Math.ceil(escudoMax() - escudo));
        if (!maquina) {
            n = Math.min(n, energy.getEnergyStored() / FE_POR_ESCUDO);
            energy.consume(n * FE_POR_ESCUDO);
        }
        escudo = Math.min(escudoMax(), escudo + n);
    }

    /** Pregunta a {@link Guerras} cómo va todo y se lo cuenta a los que miran. */
    private void enterarse(ServerLevel server) {
        cambiado = false;
        Guerras gs = Guerras.get(server.getServer());
        Equipo e = gs.apuntar(yo());
        if (maquina && !e.maquina)
            e.maquina = true;
        Guerra g = gs.de(yo());
        fase = g == null ? Guerra.PAZ : g.fase();
        queda = g == null ? 0 : g.queda();
        nombre = e.nombre();
        color = e.color.ordinal();
        abierto = e.abierto;
        jefe = e.jefe;
        ids.clear();
        miembros.clear();
        e.miembros.forEach((id, n) -> {
            ids.add(id);
            miembros.add(n);
        });
        Equipo r = gs.equipo(e.retador);
        retador = r == null ? "" : r.nombre();
        nombreRival = "";
        rivales.clear();
        if (g != null) {
            Equipo o = gs.apuntar(g.otro(yo()));
            nombreRival = o.nombre();
            colorRival = o.color.ordinal();
            sitioRival = o.sitio.pos();
            NucleoGuerraBlockEntity n = server.isLoaded(sitioRival) && server.getBlockEntity(sitioRival) instanceof NucleoGuerraBlockEntity x ? x : null;
            parteRival = n == null ? 1 : n.parte();
            escudoRival = n == null ? 0 : n.escudoParte();
        } else
            for (Equipo o : gs.rivales(yo())) {
                int lejos = (int) Math.round(Math.sqrt(o.sitio.pos().distSqr(worldPosition)));
                rivales.add(new Rival(o.sitio.pos(), o.nombre(), o.color.ordinal(), lejos, gs.de(o.sitio) != null ? Rival.OCUPADO
                        : o.sitio.equals(e.retador) ? Rival.TE_RETA : yo().equals(o.retador) ? Rival.RETADO : lejos < Guerras.MINIMO ? Rival.PEGADO : Rival.LIBRE));
            }
        BloqueConBE.activa(level, worldPosition, fase == Guerra.PREPARA || fase == Guerra.BATALLA);
        level.updateNeighbourForOutputSignal(worldPosition, getBlockState().getBlock());
        setChanged();
        sendData();
    }

    // ------------------------------------------------------------------ la batalla

    void hacerMaquina(Dificultad d) {
        maquina = true;
        dificultad = d;
        vida = vidaMax();
        escudo = escudoMax();
        cambiado = true;
        setChanged();
    }

    /** Empieza la batalla, con el núcleo entero. */
    void aLaGuerra() {
        vida = vidaMax();
        cambiado = true;
    }

    void enPaz() {
        vida = vidaMax();
        cambiado = true;
    }

    public int vidaMax() {
        return maquina ? new int[] { 250, 350, 500, 700 }[dificultad.ordinal()] : VIDA_MAX;
    }

    public int escudoMax() {
        return maquina ? new int[] { 80, 140, 200, 300 }[dificultad.ordinal()] : ESCUDO_MAX;
    }

    @Override
    public boolean enCurso() {
        return fase == Guerra.BATALLA;
    }

    /** Los enemigos que manda la Máquina: le hacen menos que al núcleo de la base, para que dé tiempo a ir a por su fuerte. */
    @Override
    public void danar(int cuanto) {
        if (level instanceof ServerLevel server)
            golpe(server, cuanto * 0.4f, null);
    }

    /** Le dan: primero para el escudo. Los de su equipo no le hacen nada. */
    public void golpe(ServerLevel server, float dano, @Nullable UUID quien) {
        if (dano <= 0 || fase != Guerra.BATALLA)
            return;
        Guerras gs = Guerras.get(server.getServer());
        if (quien != null && gs.apuntar(yo()).es(quien))
            return;
        dano = Math.min(dano, TOPE);
        golpeEn = reloj;
        Vec3 c = worldPosition.getCenter().add(0, 0.4, 0);
        boolean paraba = escudo > 0;
        float q = Math.min(escudo, dano);
        escudo -= q;
        vida -= dano - q;
        server.blockEvent(worldPosition, getBlockState().getBlock(), 1, paraba ? 1 : 0);
        if (paraba) {
            level.playSound(null, worldPosition, DefensaRegistro.SON_ESCUDO_GUERRA.get(), SoundSource.BLOCKS, 1.6f, 0.9f + level.random.nextFloat() * 0.2f);
            if (escudo <= 0) {
                level.playSound(null, worldPosition, SoundEvents.GLASS_BREAK, SoundSource.BLOCKS, 3f, 0.5f);
                Danos.particulas(server, ParticleTypes.END_ROD, c, 50, 0.8, 0.15);
            }
        } else {
            level.playSound(null, worldPosition, DefensaRegistro.SON_NUCLEO_GOLPE.get(), SoundSource.BLOCKS, 2f, 0.8f + level.random.nextFloat() * 0.2f);
            Danos.particulas(server, ParticleTypes.ELECTRIC_SPARK, c, 10, 0.4, 0.2);
        }
        cambiado = true;
        setChanged();
        if (vida <= 0) {
            vida = 0;
            Guerra g = gs.de(yo());
            if (g != null)
                g.caido(server.getServer(), yo());
        }
    }

    @Override
    public boolean triggerEvent(int id, int param) {
        if (id != 1)
            return super.triggerEvent(id, param);
        if (level != null && level.isClientSide) {
            dadoEn = reloj;
            enEscudo = param == 1;
        }
        return true;
    }

    // ------------------------------------------------------------------ mandos

    @Override
    public void setDueno(Player p) {
        if (!(level instanceof ServerLevel server))
            return;
        Guerras gs = Guerras.get(server.getServer());
        Equipo e = gs.apuntar(yo());
        e.jefe = p.getUUID();
        e.nombreJefe = p.getGameProfile().getName();
        // en plena guerra no se cambia de bando poniendo otro núcleo
        if (gs.de(p.getUUID()) == null || gs.de(gs.de(p.getUUID()).sitio) == null)
            gs.unir(e, p);
        gs.setDirty();
        cambiado = true;
    }

    /** Si ese jugador lo puede picar: nadie en guerra, y en paz solo su equipo. */
    boolean puedeQuitar(Player p) {
        return !maquina && fase == Guerra.PAZ && (ids.isEmpty() || ids.contains(p.getUUID()) || p.getUUID().equals(jefe));
    }

    @Override
    public void alRomper() {
        if (level instanceof ServerLevel server)
            Guerras.get(server.getServer()).quitar(server.getServer(), yo());
    }

    void mirarRedstone() {
        boolean ahora = level.hasNeighborSignal(worldPosition);
        if (ahora && !conRedstone && !maquina && level instanceof ServerLevel server)
            Guerras.get(server.getServer()).contraMaquina(server, worldPosition, dificultad, true);
        conRedstone = ahora;
    }

    public void boton(Player p, BlockPos otro, int accion) {
        if (!(level instanceof ServerLevel server) || maquina)
            return;
        Guerras gs = Guerras.get(server.getServer());
        Equipo e = gs.apuntar(yo());
        boolean dentro = e.es(p.getUUID()), guerra = gs.de(yo()) != null;
        String no = null;
        if (accion == UNIR) {
            Equipo suyo = gs.de(p.getUUID());
            if (guerra || suyo != null && gs.de(suyo.sitio) != null)
                no = "En plena guerra no se cambia de equipo";
            else if (dentro) {
                e.miembros.remove(p.getUUID());
                gs.setDirty();
            } else if (!e.abierto && !p.getUUID().equals(e.jefe))
                no = "Este equipo está cerrado: que lo abra su jefe";
            else
                gs.unir(e, p);
        } else if (!dentro)
            no = "Primero únete a este equipo";
        else
            switch (accion) {
                case COLOR -> e.color = gs.libre(e, e.color.ordinal() + 1);
                case ABIERTO -> e.abierto = !e.abierto;
                case RETAR -> no = gs.retar(server.getServer(), yo(), GlobalPos.of(level.dimension(), otro));
                case ACEPTAR -> no = gs.aceptar(server.getServer(), yo());
                case RECHAZAR -> gs.rechazar(server.getServer(), yo());
                case NIVEL -> dificultad = Dificultad.de(dificultad.ordinal() + 1);
                case MAQUINA -> no = gs.contraMaquina(server, worldPosition, dificultad, false);
                case RENDIRSE -> {
                    Guerra g = gs.de(yo());
                    if (g != null)
                        g.caido(server.getServer(), yo());
                }
                default -> {
                }
            }
        gs.setDirty();
        cambiado = true;
        if (no != null)
            p.displayClientMessage(Component.literal(no).withStyle(ChatFormatting.GOLD), true);
    }

    @Override
    public void abrirPantalla() {
        if (!maquina)
            com.voltaje.defensa.client.NucleoGuerraScreen.abrir(this);
    }

    /** En plena batalla, para Ponder. */
    public void demo(int fase, float parte, int color) {
        this.fase = fase;
        vida = vidaMax() * parte;
        escudo = parte >= 1 ? escudoMax() : 0;
        this.color = color;
        energy.setEnergy(CAPACIDAD);
    }

    /** Un golpe de mentira, para Ponder. */
    public void demoGolpe(boolean enEscudo) {
        dadoEn = reloj;
        this.enEscudo = enEscudo;
    }

    // ------------------------------------------------------------------ datos

    public int getFase() {
        return fase;
    }

    public int getQueda() {
        return queda;
    }

    /** La vida que le queda, de 0 a 1. */
    public float parte() {
        return vida / vidaMax();
    }

    public float escudoParte() {
        return escudo / escudoMax();
    }

    public float getVida() {
        return vida;
    }

    public float getEscudo() {
        return escudo;
    }

    public ColorEquipo getColor() {
        return ColorEquipo.de(color);
    }

    public String getNombre() {
        return nombre;
    }

    public boolean esAbierto() {
        return abierto;
    }

    public boolean esMiembro(Player p) {
        return ids.contains(p.getUUID());
    }

    public List<String> getMiembros() {
        return miembros;
    }

    public List<Rival> getRivales() {
        return rivales;
    }

    /** El que te ha retado y espera que contestes, o vacío. */
    public String getRetador() {
        return retador;
    }

    public String getNombreRival() {
        return nombreRival;
    }

    public ColorEquipo getColorRival() {
        return ColorEquipo.de(colorRival);
    }

    public float getParteRival() {
        return parteRival;
    }

    public float getEscudoRival() {
        return escudoRival;
    }

    public BlockPos getSitioRival() {
        return sitioRival;
    }

    public Dificultad getDificultad() {
        return dificultad;
    }

    public float tiempo(float pt) {
        return reloj + pt;
    }

    @Override
    public int comparador() {
        return fase == Guerra.BATALLA ? Math.max(1, Math.round(parte() * 15)) : 0;
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> tooltip, boolean agachado) {
        tooltip.add(Component.literal("    Núcleo de guerra: ").withStyle(ChatFormatting.WHITE).append(Component.literal(nombre).withStyle(s -> s.withColor(getColor().color))));
        tooltip.add(Component.literal("    " + Guerra.FASES[Math.floorMod(fase, 4)] + (nombreRival.isEmpty() ? "" : " contra " + nombreRival))
                .withStyle(fase == Guerra.PAZ ? ChatFormatting.GREEN : ChatFormatting.RED));
        tooltip.add(Component.literal("    Vida: " + (int) Math.ceil(vida) + " / " + vidaMax() + "   Escudo: " + (int) Math.ceil(escudo) + " / " + escudoMax()).withStyle(ChatFormatting.GRAY));
        if (!maquina)
            tooltip.add(Component.literal("    Energía: " + energy.getEnergyStored() + " / " + CAPACIDAD + " FE").withStyle(ChatFormatting.GRAY));
        return true;
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Energy", energy.getEnergyStored());
        tag.putFloat("Vida", vida);
        tag.putFloat("Escudo", escudo);
        tag.putInt("Dificultad", dificultad.ordinal());
        tag.putBoolean("Maquina", maquina);
        tag.putInt("Fase", fase);
        tag.putInt("Color", color);
        tag.putString("Nombre", nombre);
        tag.putString("NombreRival", nombreRival);
        tag.putInt("RivalX", sitioRival.getX());
        tag.putInt("RivalY", sitioRival.getY());
        tag.putInt("RivalZ", sitioRival.getZ());
        if (!clientPacket) {
            tag.putBoolean("Redstone", conRedstone);
            tag.putBoolean("Prisa", prisa);
            return;
        }
        tag.putInt("Queda", queda);
        tag.putBoolean("Abierto", abierto);
        tag.putString("Retador", retador);
        tag.putInt("ColorRival", colorRival);
        tag.putFloat("ParteRival", parteRival);
        tag.putFloat("EscudoRival", escudoRival);
        if (jefe != null)
            tag.putUUID("Jefe", jefe);
        ListTag l = new ListTag(), m = new ListTag();
        for (int i = 0; i < ids.size(); i++) {
            CompoundTag t = new CompoundTag();
            t.putUUID("Id", ids.get(i));
            l.add(t);
            m.add(StringTag.valueOf(miembros.get(i)));
        }
        tag.put("Ids", l);
        tag.put("Miembros", m);
        ListTag r = new ListTag();
        for (Rival x : rivales) {
            CompoundTag t = new CompoundTag();
            t.putLong("Pos", x.pos.asLong());
            t.putString("Nombre", x.nombre);
            t.putInt("Color", x.color);
            t.putInt("Lejos", x.lejos);
            t.putInt("Estado", x.estado);
            r.add(t);
        }
        tag.put("Rivales", r);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        energy.setEnergy(tag.getInt("Energy"));
        maquina = tag.getBoolean("Maquina");
        dificultad = tag.contains("Dificultad") ? Dificultad.de(tag.getInt("Dificultad")) : Dificultad.NORMAL;
        vida = tag.contains("Vida") ? tag.getFloat("Vida") : vidaMax();
        escudo = tag.getFloat("Escudo");
        fase = tag.getInt("Fase");
        color = tag.getInt("Color");
        nombre = tag.getString("Nombre");
        nombreRival = tag.getString("NombreRival");
        sitioRival = new BlockPos(tag.getInt("RivalX"), tag.getInt("RivalY"), tag.getInt("RivalZ"));
        if (!clientPacket) {
            conRedstone = tag.getBoolean("Redstone");
            prisa = tag.getBoolean("Prisa");
            // para las pruebas: retar a otro núcleo o aceptar su reto sin nadie delante
            if (tag.contains("Reta") && level instanceof ServerLevel server) {
                int[] p = tag.getIntArray("Reta");
                if (p.length == 3)
                    Guerras.get(server.getServer()).retar(server.getServer(), yo(), GlobalPos.of(level.dimension(), new BlockPos(p[0], p[1], p[2])));
            }
            return;
        }
        queda = tag.getInt("Queda");
        abierto = tag.getBoolean("Abierto");
        retador = tag.getString("Retador");
        colorRival = tag.getInt("ColorRival");
        parteRival = tag.getFloat("ParteRival");
        escudoRival = tag.getFloat("EscudoRival");
        jefe = tag.hasUUID("Jefe") ? tag.getUUID("Jefe") : null;
        ids.clear();
        miembros.clear();
        rivales.clear();
        ListTag l = tag.getList("Ids", Tag.TAG_COMPOUND), m = tag.getList("Miembros", Tag.TAG_STRING), r = tag.getList("Rivales", Tag.TAG_COMPOUND);
        for (int i = 0; i < l.size(); i++)
            ids.add(l.getCompound(i).getUUID("Id"));
        for (int i = 0; i < m.size(); i++)
            miembros.add(m.getString(i));
        for (int i = 0; i < r.size(); i++) {
            CompoundTag t = r.getCompound(i);
            rivales.add(new Rival(BlockPos.of(t.getLong("Pos")), t.getString("Nombre"), t.getInt("Color"), t.getInt("Lejos"), t.getInt("Estado")));
        }
    }
}
