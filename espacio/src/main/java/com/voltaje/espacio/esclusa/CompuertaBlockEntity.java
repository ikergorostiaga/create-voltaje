package com.voltaje.espacio.esclusa;

import java.util.List;

import org.jetbrains.annotations.Nullable;

import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.voltaje.espacio.Ajustable;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.oxigeno.Sala;

import it.unimi.dsi.fastutil.longs.LongSet;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * Solo trabaja el de la esquina de abajo de cada compuerta. Busca otra enfrente y, de las dos, una dirige la esclusa: la que está
 * abierta se cierra del todo antes de que se abra la otra, y a quien entra en medio se le abre la del otro lado.
 */
public class CompuertaBlockEntity extends SmartBlockEntity implements IHaveGoggleInformation, Ajustable {

    public enum Modo {
        AUTOMATICA("Automática"), BOTON("Con botón"), CERRADA("Con llave"),
        /** Se abre sola y no hace esclusa con ninguna: para pasar entre dos habitaciones con aire. */
        INTERIOR("Interior");

        public final String nombre;

        Modo(String nombre) {
            this.nombre = nombre;
        }
    }

    /** El tamaño más grande, y lo más lejos que puede estar la otra. */
    public static final int MAXIMO = 5, LEJOS = 10;
    /** Los ticks que tarda en moverse, los que espera la esclusa entre una y otra, y lo menos que se queda abierta. */
    public static final int MOVER = 14;
    private static final int CICLO = 30, MINIMO = 20, PACIENCIA = 60;
    /** El piloto de encima. */
    public static final int LIBRE = 0, ESPERA = 1, OCUPADA = 2;

    private int ancho = 0, alto = 0;
    private Modo modo = Modo.AUTOMATICA;
    private boolean abriendo = false;
    private int avance = 0, avanceAntes = 0;
    private int luz = LIBRE;
    /** La esquina de la de enfrente, si hay. */
    @Nullable
    private BlockPos pareja;
    private boolean conRedstone = false;
    /** Los ticks que se recuerda un clic. */
    private int pedida = 0;
    /** Los ticks que lleva abierta, y si la han abierto para que salgan los de la cámara. */
    private int tiempo = 0;
    private boolean salida = false;

    // lo que solo lleva la que dirige
    private int pausa = 0;
    private boolean ultimaLaOtra = false;
    /** Los bloques de aire de entre las dos, si está cerrado. */
    @Nullable
    private LongSet camara;

    public CompuertaBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
    }

    // ------------------------------------------------------------------ lo que se sabe de ella

    /** 0 si no es la que manda en su compuerta, o si no está bien puesta. */
    public int ancho() {
        return ancho;
    }

    public int alto() {
        return alto;
    }

    public Modo modo() {
        return modo;
    }

    public int luz() {
        return luz;
    }

    @Nullable
    public BlockPos pareja() {
        return pareja;
    }

    public boolean abriendose() {
        return abriendo;
    }

    /** Lo abierta que está, de 0 a 1. */
    public float abierta(float pt) {
        float a = Mth.clamp(Mth.lerp(pt, avanceAntes, avance) / MOVER, 0, 1);
        return a * a * (3 - 2 * a);
    }

    private boolean cerrada() {
        return !abriendo && avance == 0;
    }

    private BlockPos celda(int columna, int fila) {
        return worldPosition.relative(CompuertaBlock.ancho(getBlockState()), columna).above(fila);
    }

    private boolean esMia(BlockPos p) {
        return getBlockState().getBlock() instanceof CompuertaBlock b && b.mismo(getBlockState(), level.getBlockState(p));
    }

    /** Hacia dónde se cruza: al sur o al este. */
    private Direction paso() {
        return CompuertaBlock.ancho(getBlockState()) == Direction.EAST ? Direction.SOUTH : Direction.EAST;
    }

    /** Hacia la de enfrente. */
    @Nullable
    private Direction haciaPareja() {
        if (pareja == null)
            return null;
        Direction d = paso();
        int n = d.getAxis().choose(pareja.getX() - worldPosition.getX(), 0, pareja.getZ() - worldPosition.getZ());
        return n > 0 ? d : d.getOpposite();
    }

    // ------------------------------------------------------------------ medirla y buscarle pareja

    private void medir() {
        int w = 0, h = 0;
        if (!esMia(celda(-1, 0)) && !esMia(worldPosition.below())) {
            w = h = 1;
            while (w <= MAXIMO && esMia(celda(w, 0)))
                w++;
            while (h <= MAXIMO && esMia(celda(0, h)))
                h++;
            boolean bien = w <= MAXIMO && h <= MAXIMO && h >= 2;
            for (int x = -1; x <= w && bien; x++)
                for (int y = -1; y <= h && bien; y++)
                    bien = esMia(celda(x, y)) == (x >= 0 && x < w && y >= 0 && y < h);
            if (!bien)
                w = h = 0;
        }
        BlockPos otra = w == 0 ? null : buscar(w, h);
        boolean r = false;
        for (int x = 0; x < w && !r; x++)
            for (int y = 0; y < h && !r; y++)
                r = level.hasNeighborSignal(celda(x, y));
        conRedstone = r;
        if (w == ancho && h == alto && java.util.Objects.equals(otra, pareja))
            return;
        ancho = w;
        alto = h;
        pareja = otra;
        camara = null;
        if (w == 0) {
            abriendo = false;
            avance = 0;
        }
        setChanged();
        sendData();
    }

    /** La más cercana que hay enfrente, sin paredes en medio. */
    @Nullable
    private BlockPos buscar(int w, int h) {
        if (modo == Modo.INTERIOR)
            return null;
        Direction d = paso();
        boolean[][] tapada = new boolean[2][w];
        for (int n = 1; n <= LEJOS; n++)
            for (int lado = 0; lado < 2; lado++)
                for (int x = 0; x < w; x++) {
                    BlockPos p = celda(x, 0).relative(lado == 0 ? d : d.getOpposite(), n);
                    if (tapada[lado][x] || !level.isLoaded(p))
                        continue;
                    if (esMia(p)) {
                        tapada[lado][x] = true;
                        CompuertaBlockEntity m = n < 2 ? null : CompuertaBlock.maestro(level, p);
                        if (m != null && m.modo != Modo.INTERIOR)
                            return m.worldPosition;
                    } else if (level.getBlockState(p).isCollisionShapeFullBlock(level, p))
                        tapada[lado][x] = true;
                }
        return null;
    }

    /** La de enfrente, si las dos se han elegido. */
    @Nullable
    private CompuertaBlockEntity otra() {
        return pareja != null && level.isLoaded(pareja) && level.getBlockEntity(pareja) instanceof CompuertaBlockEntity o && worldPosition.equals(o.pareja) && o.ancho > 0 ? o : null;
    }

    // ------------------------------------------------------------------ quién hay

    /** La caja que ocupa. */
    private AABB marco() {
        return new AABB(worldPosition).minmax(new AABB(celda(Math.max(0, ancho - 1), Math.max(0, alto - 1))));
    }

    /** Un jugador a menos de tres bloques por ese lado. */
    private boolean cerca(Direction lado) {
        AABB m = marco();
        AABB caja = m.move(Vec3.atLowerCornerOf(lado.getNormal()).scale(0.5)).expandTowards(Vec3.atLowerCornerOf(lado.getNormal()).scale(2.4));
        return !level.getEntitiesOfClass(Player.class, caja, p -> p.isAlive() && !p.isSpectator()).isEmpty();
    }

    /** Si hay alguien justo en medio y no se puede cerrar. */
    private boolean ocupada() {
        AABB m = marco();
        Direction d = paso();
        AABB hoja = m.deflate(d.getAxis() == Direction.Axis.X ? 0.15 : 0, 0, d.getAxis() == Direction.Axis.Z ? 0.15 : 0);
        return !level.getEntities((Entity) null, hoja, e -> e.isAlive() && !e.isSpectator() && (e instanceof LivingEntity || e.isPickable())).isEmpty();
    }

    private List<Player> enCamara(CompuertaBlockEntity otra) {
        AABB caja = marco().minmax(otra.marco());
        if (camara != null)
            return level.getEntitiesOfClass(Player.class, caja.inflate(8, 2, 8), p -> p.isAlive() && !p.isSpectator() && camara.contains(p.blockPosition().asLong()));
        // sin techo o sin paredes: lo que queda justo entre las dos
        Direction d = paso();
        AABB medio = caja.deflate(d.getAxis() == Direction.Axis.X ? 1 : 0, 0, d.getAxis() == Direction.Axis.Z ? 1 : 0);
        return level.getEntitiesOfClass(Player.class, medio, p -> p.isAlive() && !p.isSpectator() && medio.contains(p.position().add(0, 0.1, 0)));
    }

    private boolean aMano() {
        return modo != Modo.CERRADA && (conRedstone || pedida > 0);
    }

    /** Si alguien de fuera quiere que se abra. */
    private boolean pide() {
        if (aMano())
            return true;
        if (modo != Modo.AUTOMATICA && modo != Modo.INTERIOR)
            return false;
        Direction p = haciaPareja();
        return p == null ? cerca(paso()) || cerca(paso().getOpposite()) : cerca(p.getOpposite());
    }

    // ------------------------------------------------------------------ el trabajo

    @Override
    public void tick() {
        super.tick();
        avanceAntes = avance;
        if (level == null)
            return;
        if (level instanceof ServerLevel server) {
            if ((level.getGameTime() + worldPosition.asLong()) % 10 == 0)
                medir();
            if (ancho == 0)
                return;
            if (pedida > 0)
                pedida--;
            CompuertaBlockEntity otra = otra();
            if (otra == null)
                sola();
            else if (worldPosition.asLong() < otra.worldPosition.asLong())
                dirigir(server, otra);
        }
        int meta = abriendo ? MOVER : 0;
        if (avance == meta)
            return;
        avance += abriendo ? 1 : -1;
        if (level.isClientSide)
            return;
        if (avance == MOVER / 2)
            if (!abriendo && ocupada())
                mover(true, salida);
            else
                poner();
        if (avance == meta)
            setChanged();
    }

    /** Sin otra enfrente, es una puerta automática. */
    private void sola() {
        boolean quiere = pide();
        if (abriendo) {
            tiempo++;
            if (!quiere && tiempo > MINIMO && !ocupada())
                mover(false, false);
        } else if (quiere)
            mover(true, false);
        luz(modo == Modo.CERRADA ? OCUPADA : LIBRE);
    }

    private void dirigir(ServerLevel server, CompuertaBlockEntity otra) {
        if (camara == null && cerrada() && otra.cerrada() && (level.getGameTime() + worldPosition.asLong()) % 40 == 0)
            camara = Sala.hueco(level, celda(ancho / 2, 0).relative(haciaPareja()), 500);
        List<Player> dentro = enCamara(otra);
        CompuertaBlockEntity una = !cerrada() ? this : !otra.cerrada() ? otra : null;
        if (una != null) {
            CompuertaBlockEntity resto = una == this ? otra : this;
            una.luz(una.abriendo ? LIBRE : ESPERA);
            resto.luz(OCUPADA);
            if (!una.abriendo)
                return;
            una.tiempo++;
            boolean queda = una.pide() || !dentro.isEmpty() && una.salida, espera = resto.pide() || !dentro.isEmpty() && !una.salida;
            if ((!queda && una.tiempo > MINIMO || espera && una.tiempo > PACIENCIA) && !una.ocupada()) {
                una.mover(false, una.salida);
                una.pedida = 0;
                pausa = dentro.isEmpty() ? 6 : CICLO;
                if (una.salida && dentro.isEmpty())
                    camara = null;
            }
            return;
        }
        if (pausa > 0) {
            pausa--;
            luz(ESPERA);
            otra.luz(ESPERA);
            if (!dentro.isEmpty())
                vapor(server, dentro.getFirst(), otra);
            return;
        }
        luz(modo == Modo.CERRADA ? OCUPADA : LIBRE);
        otra.luz(otra.modo == Modo.CERRADA ? OCUPADA : LIBRE);
        CompuertaBlockEntity ultima = ultimaLaOtra ? otra : this, primera = ultimaLaOtra ? this : otra;
        CompuertaBlockEntity cual = null;
        if (primera.aMano())
            cual = primera;
        else if (ultima.aMano())
            cual = ultima;
        else if (!dentro.isEmpty())
            cual = primera.modo == Modo.AUTOMATICA ? primera : ultima.modo == Modo.AUTOMATICA ? ultima : null;
        else if (primera.pide())
            cual = primera;
        else if (ultima.pide())
            cual = ultima;
        if (cual == null)
            return;
        cual.mover(true, !dentro.isEmpty());
        if (cual == primera)
            for (Player p : dentro)
                if (p instanceof ServerPlayer sp)
                    Logro.dar(sp, "esclusa");
        ultimaLaOtra = cual == otra;
        setChanged();
    }

    /** El aire que entra o sale de la cámara. */
    private void vapor(ServerLevel server, Player p, CompuertaBlockEntity otra) {
        if (pausa == CICLO - 2)
            server.playSound(null, p.blockPosition(), EspacioRegistro.SON_AIRE.get(), SoundSource.BLOCKS, 0.7f, 0.75f);
        if (pausa % 2 != 0)
            return;
        for (CompuertaBlockEntity c : new CompuertaBlockEntity[] { this, otra }) {
            AABB m = c.marco();
            Direction d = c.haciaPareja();
            double x = m.getCenter().x, z = m.getCenter().z;
            for (int lado = -1; lado <= 1; lado += 2) {
                double a = lado * (c.ancho / 2.0 - 0.2);
                server.sendParticles(ParticleTypes.CLOUD, x + d.getStepX() * 0.6 + (d.getStepX() == 0 ? a : 0), m.maxY - 0.2, z + d.getStepZ() * 0.6 + (d.getStepZ() == 0 ? a : 0), 0,
                        d.getStepX() * 0.5, -1, d.getStepZ() * 0.5, 0.14);
            }
        }
    }

    private void luz(int cual) {
        if (cual == luz)
            return;
        luz = cual;
        sendData();
    }

    private void mover(boolean abrir, boolean salida) {
        this.salida = salida;
        tiempo = 0;
        if (abrir == abriendo)
            return;
        abriendo = abrir;
        level.playSound(null, celda(ancho / 2, alto / 2), EspacioRegistro.SON_COMPUERTA.get(), SoundSource.BLOCKS, 0.9f, abrir ? 1.05f : 0.92f);
        setChanged();
        sendData();
    }

    /** A mitad de camino, todos sus bloques cambian a la vez. */
    private void poner() {
        for (int x = 0; x < ancho; x++)
            for (int y = 0; y < alto; y++) {
                BlockState st = level.getBlockState(celda(x, y));
                if (st.hasProperty(CompuertaBlock.ABIERTA) && st.getValue(CompuertaBlock.ABIERTA) != abriendo)
                    level.setBlock(celda(x, y), st.setValue(CompuertaBlock.ABIERTA, abriendo), Block.UPDATE_ALL);
            }
    }

    void reiniciar() {
        abriendo = false;
        avance = avanceAntes = 0;
        ancho = alto = 0;
        setChanged();
        sendData();
    }

    /** En las escenas de ayuda no hay servidor que la mida ni que la mueva. */
    public void demo(int ancho, int alto, boolean abrir, int luz) {
        this.ancho = ancho;
        this.alto = alto;
        this.abriendo = abrir;
        this.luz = luz;
    }

    // ------------------------------------------------------------------ usarla

    /** Clic derecho, o el botón de su pantalla. */
    void pedir(Player p) {
        String pega = ancho == 0 ? "La compuerta tiene que ser un rectángulo de 2 a 5 bloques de alto y hasta 5 de ancho" : modo == Modo.CERRADA ? "Está cerrada con llave: agáchate y dale para cambiarlo" : null;
        if (pega != null) {
            p.displayClientMessage(Component.literal(pega).withStyle(ChatFormatting.GOLD), true);
            return;
        }
        CompuertaBlockEntity otra = otra();
        if (otra != null && !otra.cerrada() && !abriendo)
            p.displayClientMessage(Component.literal("Espera: se está cerrando la otra").withStyle(ChatFormatting.AQUA), true);
        pedida = 120;
        if (otra != null)
            otra.pedida = 0;
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (campo == 1)
            pedir(p);
        else {
            modo = Modo.values()[Mth.clamp(valor, 0, Modo.values().length - 1)];
            pedida = 0;
            setChanged();
            sendData();
        }
    }

    @Override
    public boolean addToGoggleTooltip(List<Component> t, boolean agachado) {
        CompuertaBlockEntity m = CompuertaBlock.maestro(level, worldPosition);
        if (m != null && m != this)
            return m.addToGoggleTooltip(t, agachado);
        t.add(Component.literal("    Compuerta de esclusa").withStyle(ChatFormatting.WHITE));
        if (ancho == 0)
            t.add(Component.literal("    Tiene que ser un rectángulo de 2 a 5 de alto").withStyle(ChatFormatting.RED));
        else {
            t.add(Component.literal("    " + (abriendo ? "Abierta" : "Cerrada") + "   Modo: " + modo.nombre).withStyle(abriendo ? ChatFormatting.GREEN : ChatFormatting.AQUA));
            if (modo != Modo.INTERIOR)
                t.add(Component.literal(pareja != null ? "    Hace esclusa con la de enfrente" : "    Pon otra enfrente para hacer una esclusa").withStyle(pareja != null ? ChatFormatting.GRAY : ChatFormatting.GOLD));
        }
        t.add(Component.literal("    Agachado y clic derecho: ajustes").withStyle(ChatFormatting.DARK_GRAY));
        return true;
    }

    // ------------------------------------------------------------------ guardar

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putInt("Ancho", ancho);
        tag.putInt("Alto", alto);
        tag.putInt("Modo", modo.ordinal());
        tag.putBoolean("Abriendo", abriendo);
        tag.putInt("Avance", avance);
        tag.putInt("Luz", luz);
        tag.putBoolean("UltimaLaOtra", ultimaLaOtra);
        if (pareja != null)
            tag.putLong("Pareja", pareja.asLong());
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        boolean nueva = ancho == 0;
        ancho = tag.getInt("Ancho");
        alto = tag.getInt("Alto");
        modo = Modo.values()[Mth.clamp(tag.getInt("Modo"), 0, Modo.values().length - 1)];
        abriendo = tag.getBoolean("Abriendo");
        // en el juego de cada jugador se mueve sola, y así no da tirones
        if (!clientPacket || nueva)
            avance = avanceAntes = tag.getInt("Avance");
        luz = tag.getInt("Luz");
        ultimaLaOtra = tag.getBoolean("UltimaLaOtra");
        pareja = tag.contains("Pareja") ? BlockPos.of(tag.getLong("Pareja")) : null;
    }

    @Override
    protected AABB createRenderBoundingBox() {
        return new AABB(worldPosition).inflate(MAXIMO + 1);
    }
}
