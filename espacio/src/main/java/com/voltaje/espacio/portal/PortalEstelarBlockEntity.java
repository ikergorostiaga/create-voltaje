package com.voltaje.espacio.portal;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.jetbrains.annotations.Nullable;

import com.voltaje.espacio.AparatoBlockEntity;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.Nombrable;
import com.voltaje.espacio.cohete.Logro;
import com.voltaje.espacio.gigante.GiganteBlock;
import com.voltaje.gigante.PiezaBlockEntity;
import com.voltaje.espacio.mundo.Astro;
import com.voltaje.sonido.VoltajeSonidos;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * El portal estelar: un aro de siete bloques que se une con otro, esté en el mundo que esté. Marca siete cierres dando vueltas al anillo,
 * revienta como una ola y se queda abierto por los dos lados. Lo paga todo el que llama: muchísima energía para abrir, y otra poca cada
 * tick. Lo que lo cruza sale por delante del otro, con la velocidad que llevaba.
 */
public class PortalEstelarBlockEntity extends AparatoBlockEntity implements PiezaBlockEntity.Entradas, Nombrable {

    public static final int CAPACIDAD = 10_000_000, ENTRA = 500_000, ABRIR = 5_000_000, MANTENER = 5_000, MAX_NOMBRE = 24;
    public static final int POR_CIERRE = 18, CIERRES = 7, MARCAR = CIERRES * POR_CIERRE + 10, OLA = 30, CERRAR = 30, SOLO = 20 * 45;
    /** El centro del aro está tres bloques por encima del que manda, y por el hueco cabe un círculo de este radio. */
    public static final double ALTO = 3.5, RADIO = 2.56;

    /** Dónde está cada cierre, en el orden en que encajan: 0 es el de arriba del todo, que va el último. */
    public static final int[] ANGULOS = { 40, 80, 120, 240, 280, 320, 0 };

    public enum Fase {
        CERRADO, MARCANDO, OLA, ABIERTO, CERRANDO
    }

    /** Uno al que se puede ir, para la pantalla. */
    public record Destino(UUID id, String nombre, String mundo) {
        /** Null si no es de los nuestros: el Nether, el End o el de otro mod. */
        @Nullable
        public Astro astro() {
            for (Astro a : Astro.values())
                if (a.mundo.location().toString().equals(mundo))
                    return a;
            return null;
        }

        public String donde() {
            Astro a = astro();
            if (a != null)
                return a.nombre.startsWith("la ") || a.nombre.startsWith("el ") ? Character.toUpperCase(a.nombre.charAt(0)) + a.nombre.substring(1) : a.nombre;
            return mundo.equals(Level.NETHER.location().toString()) ? "El Nether" : mundo.equals(Level.END.location().toString()) ? "El End" : mundo.substring(mundo.indexOf(':') + 1).replace('_', ' ');
        }

        /** El color de lo que se ve dentro. */
        public int color() {
            Astro a = astro();
            if (a == null)
                return mundo.equals(Level.NETHER.location().toString()) ? 0xFF5A2A : mundo.equals(Level.END.location().toString()) ? 0xB06CFF : 0x4FE0C0;
            return switch (a) {
                case TIERRA -> 0x3F9BFF;
                case LUNA -> 0xC4D2EA;
                case MARTE -> 0xFF7A45;
                case ORBITA -> 0x6F7DFF;
                case EUROPA -> 0x58E0F4;
                case ASTEROIDES -> 0xE8B860;
                case VENUS -> 0xFFC23A;
            };
        }
    }

    private UUID id = UUID.randomUUID();
    private String nombre = "";
    @Nullable
    private UUID destino;
    private boolean solo = true, senal = false;
    private Fase fase = Fase.CERRADO;
    /** Los ticks que lleva en esa fase. */
    private int paso = 0;
    /** Con quién está hablando, y si es este el que ha llamado (y el que paga). */
    @Nullable
    private UUID otro;
    private boolean llama = false;
    /** Lo que ha cargado al otro lado mientras llama: hay que soltarlo aunque el otro ya no exista. */
    @Nullable
    private ResourceKey<Level> mundoCargado;
    private BlockPos posCargada = BlockPos.ZERO;
    private String pega = "";
    private List<Destino> destinos = List.of();
    /** El mundo del otro lado mientras está abierto, para el color. */
    private String mundoOtro = "";
    /** Lo que ha girado el anillo de dentro, en grados (solo para dibujarlo). */
    public float giro = 0, giroAntes = 0;

    public PortalEstelarBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, CAPACIDAD, ENTRA);
    }

    // ------------------------------------------------------------------ para la pantalla y el dibujo

    @Override
    public String nombre() {
        return "Portal estelar";
    }

    public String suNombre() {
        return nombre;
    }

    public Fase fase() {
        return fase;
    }

    public int paso() {
        return paso;
    }

    public boolean llama() {
        return llama;
    }

    public boolean solo() {
        return solo;
    }

    public List<Destino> destinos() {
        return destinos;
    }

    @Nullable
    public Destino elegido() {
        return destino == null ? null : destinos.stream().filter(d -> d.id.equals(destino)).findFirst().orElse(null);
    }

    public int color() {
        return new Destino(id, "", mundoOtro).color();
    }

    /** Lo que se dice arriba: qué hace, o por qué no ha podido. */
    public String que() {
        return switch (fase) {
            case MARCANDO -> llama ? "Marcando..." : "Alguien llama";
            case OLA -> "¡Aparta!";
            case ABIERTO -> llama && solo ? "Abierto: " + Math.max(0, (SOLO - paso) / 20) + " s" : "Abierto";
            case CERRANDO -> pega.isEmpty() ? "Cerrando" : pega;
            case CERRADO -> pega.isEmpty() ? "Cerrado" : pega;
        };
    }

    public boolean mal() {
        return !pega.isEmpty() && (fase == Fase.CERRADO || fase == Fase.CERRANDO);
    }

    public Direction frente() {
        BlockState st = getBlockState();
        return st.hasProperty(GiganteBlock.FRENTE) ? st.getValue(GiganteBlock.FRENTE) : Direction.NORTH;
    }

    public Vec3 centro() {
        return worldPosition.getBottomCenter().add(0, ALTO, 0);
    }

    /** Las escenas de ayuda no tienen servidor: se le dice cómo ponerse, y hacia qué mundo. */
    public void demo(Fase f, String mundo) {
        fase = f;
        paso = 0;
        mundoOtro = mundo;
        demo(f != Fase.CERRADO);
    }

    // ------------------------------------------------------------------ ajustes

    /** La redstone no lo para: con cada pulso se abre o se cierra. */
    @Override
    public boolean parada() {
        return false;
    }

    @Override
    public void nombrar(String n) {
        if (!(level instanceof ServerLevel l))
            return;
        n = n.replaceAll("[\\p{Cntrl}§]", "").strip();
        nombre = n.isEmpty() ? porDefecto(l) : n.length() > MAX_NOMBRE ? n.substring(0, MAX_NOMBRE) : n;
        RegistroPortales.de(l.getServer()).apuntar(id, l, worldPosition, nombre);
        setChanged();
        sendData();
    }

    private String porDefecto(ServerLevel l) {
        Astro a = Astro.de(l);
        String base = "Portal " + (a == null ? l.dimension() == Level.NETHER ? "del Nether" : l.dimension() == Level.END ? "del End" : "lejano" : switch (a) {
            case TIERRA -> "terrestre";
            case LUNA -> "lunar";
            case MARTE -> "marciano";
            case ORBITA -> "orbital";
            case EUROPA -> "europeo";
            case ASTEROIDES -> "del cinturón";
            case VENUS -> "venusiano";
        });
        RegistroPortales r = RegistroPortales.de(l.getServer());
        String n = base;
        for (int i = 2; r.hay(n); i++)
            n = base + " " + i;
        return n;
    }

    @Override
    public void ajustar(Player p, int campo, int valor) {
        if (!(level instanceof ServerLevel l))
            return;
        switch (campo) {
            case 0 -> {
                if (valor >= 0 && valor < destinos.size())
                    destino = destinos.get(valor).id;
                pega = "";
            }
            case 1 -> pulsar(l);
            case 2 -> solo = valor != 0;
            default -> {
                return;
            }
        }
        setChanged();
        sendData();
    }

    /** Abrir o cerrar: el botón de la pantalla y la redstone hacen lo mismo. */
    private void pulsar(ServerLevel l) {
        if (fase == Fase.CERRADO) {
            pega = llamar(l);
            sendData();
        } else if (fase != Fase.CERRANDO)
            colgar(l, "");
    }

    // ------------------------------------------------------------------ abrir y cerrar

    /** Empieza a marcar. Dice por qué no puede, o nada. */
    private String llamar(ServerLevel l) {
        RegistroPortales.Portal d = RegistroPortales.de(l.getServer()).portal(destino);
        if (d == null)
            return destinos.isEmpty() ? "Hace falta otro portal" : "Elige adónde ir";
        ServerLevel alli = l.getServer().getLevel(d.mundo());
        if (alli == null)
            return "Ese mundo ya no existe";
        if (fe() < ABRIR)
            return "Le falta energía para abrir";
        otro = d.id();
        llama = true;
        mundoOtro = d.mundo().location().toString();
        cargar(l, worldPosition, true);
        cargar(alli, d.pos(), true);
        mundoCargado = d.mundo();
        posCargada = d.pos();
        poner(Fase.MARCANDO);
        return "";
    }

    /** Los chunks de alrededor de un portal: los del aro y los de lo que salga por delante. */
    private void cargar(ServerLevel l, BlockPos p, boolean si) {
        for (int x = p.getX() - 8 >> 4; x <= p.getX() + 8 >> 4; x++)
            for (int z = p.getZ() - 8 >> 4; z <= p.getZ() + 8 >> 4; z++)
                RegistroPortales.CONTROLADOR.forceChunk(l, worldPosition, x, z, si, true);
    }

    private void poner(Fase f) {
        poner(f, 0);
    }

    private void poner(Fase f, int en) {
        fase = f;
        paso = en;
        setChanged();
        sendData();
    }

    /** El de enfrente, si está cargado y sigue ahí. */
    @Nullable
    private PortalEstelarBlockEntity elOtro(ServerLevel l) {
        RegistroPortales.Portal d = RegistroPortales.de(l.getServer()).portal(otro);
        ServerLevel alli = d == null ? null : l.getServer().getLevel(d.mundo());
        return alli != null && alli.isLoaded(d.pos()) && alli.getBlockEntity(d.pos()) instanceof PortalEstelarBlockEntity p && p.id.equals(otro) ? p : null;
    }

    private boolean habla(PortalEstelarBlockEntity con) {
        return id.equals(con.otro) && con.fase != Fase.CERRADO && con.fase != Fase.CERRANDO;
    }

    /** Se acabó, por los dos lados. */
    private void colgar(ServerLevel l, String porque) {
        PortalEstelarBlockEntity o = elOtro(l);
        if (o != null && habla(o))
            o.apagar(porque);
        apagar(porque);
    }

    private void apagar(String porque) {
        if (fase == Fase.CERRADO || fase == Fase.CERRANDO)
            return;
        if (fase != Fase.MARCANDO || paso > 20)
            VoltajeSonidos.una(level, worldPosition.above(3), EspacioRegistro.SON_PORTAL_CERRAR, 2, 1);
        pega = porque;
        poner(Fase.CERRANDO);
    }

    private void soltar(ServerLevel l) {
        if (mundoCargado != null) {
            ServerLevel alli = l.getServer().getLevel(mundoCargado);
            if (alli != null)
                cargar(alli, posCargada, false);
            cargar(l, worldPosition, false);
            mundoCargado = null;
        }
        llama = false;
        otro = null;
    }

    // ------------------------------------------------------------------ cada tick

    @Override
    public void tick() {
        if (level instanceof ServerLevel l) {
            if (ticks % 40 == 0)
                apuntarse(l);
            if (ticks % 2 == 0 && getBlockState().getBlock() instanceof GiganteBlock<?> g) {
                boolean s = g.senal(l, worldPosition, getBlockState());
                if (s && !senal)
                    pulsar(l);
                senal = s;
            }
        }
        super.tick();
        if (level != null && level.isClientSide) {
            if (fase != Fase.CERRADO) {
                paso++;
                adornar();
            }
            giroAntes = giro;
            giro = fase == Fase.CERRADO || fase == Fase.CERRANDO ? giro * 0.88f : vuelta();
        }
    }

    /** Cuánto ha girado ya: una vuelta para cada lado, y se para en seco en cada cierre. */
    private float vuelta() {
        float g = 0;
        for (int i = 0; i < CIERRES; i++) {
            float k = fase != Fase.MARCANDO ? 1 : Mth.clamp((paso - i * POR_CIERRE) / (POR_CIERRE - 4f), 0, 1);
            g += (i % 2 == 0 ? 1 : -1) * (100 + 40 * (i * 3 % 5)) * k * k * (3 - 2 * k);
        }
        return g;
    }

    /** Los cierres que ya han encajado. */
    public int cierres() {
        return switch (fase) {
            case MARCANDO -> Math.min(CIERRES, (paso + 3) / POR_CIERRE);
            case OLA, ABIERTO -> CIERRES;
            default -> 0;
        };
    }

    private void apuntarse(ServerLevel l) {
        RegistroPortales r = RegistroPortales.de(l.getServer());
        RegistroPortales.Portal ya = r.portal(id);
        // si es una copia de otro (con los drones constructores, por ejemplo), se busca su propio número
        if (ya != null && (ya.mundo() != l.dimension() || !ya.pos().equals(worldPosition))) {
            ServerLevel alli = l.getServer().getLevel(ya.mundo());
            if (alli != null && alli.getBlockState(ya.pos()).getBlock() instanceof GiganteBlock<?>) {
                id = UUID.randomUUID();
                nombre = "";
            }
        }
        if (nombre.isEmpty())
            nombre = porDefecto(l);
        r.apuntar(id, l, worldPosition, nombre);
        List<Destino> d = r.destinos(id).stream().map(p -> new Destino(p.id(), p.nombre(), p.mundo().location().toString())).toList();
        if (destino == null && !d.isEmpty())
            destino = d.getLast().id;
        if (!d.equals(destinos)) {
            destinos = d;
            sendData();
        }
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (fase == Fase.CERRADO)
            return false;
        paso++;
        PortalEstelarBlockEntity o = elOtro(l);
        switch (fase) {
            case MARCANDO -> marcar(l, o);
            case OLA -> {
                reventar(l);
                if (paso >= OLA)
                    poner(Fase.ABIERTO);
            }
            case ABIERTO -> {
                VoltajeSonidos.cada(l, worldPosition.above(3), EspacioRegistro.SON_PORTAL, 80, 1.2f, 1);
                if (o == null || !habla(o))
                    colgar(l, "Se ha cortado");
                else if (llama && !gastar(MANTENER))
                    colgar(l, "Se ha quedado sin energía");
                else if (llama && solo && paso >= SOLO)
                    colgar(l, "");
                else
                    cruzar(l, o);
            }
            case CERRANDO -> {
                if (paso >= CERRAR) {
                    soltar(l);
                    poner(Fase.CERRADO);
                }
            }
            default -> {
            }
        }
        return fase != Fase.CERRADO;
    }

    private void marcar(ServerLevel l, @Nullable PortalEstelarBlockEntity o) {
        int k = paso - 1;
        if (k < CIERRES * POR_CIERRE) {
            if (k % 36 == 0)
                VoltajeSonidos.una(l, worldPosition.above(3), EspacioRegistro.SON_PORTAL_GIRO, 1.4f, 1);
            if (k % POR_CIERRE == POR_CIERRE - 3)
                VoltajeSonidos.una(l, worldPosition.above(5), EspacioRegistro.SON_PORTAL_CIERRE, 1.6f, 0.9f + 0.03f * (k / POR_CIERRE));
        }
        if (!llama) {
            // el que llama lleva la cuenta; si se cansa, este también
            if (paso > 20 && (o == null || !habla(o)))
                apagar("");
            return;
        }
        if (o != null && o != this && o.fase == Fase.CERRADO) {
            o.otro = id;
            o.llama = false;
            o.pega = "";
            o.mundoOtro = l.dimension().location().toString();
            o.poner(Fase.MARCANDO, paso);
        } else if (o != null && !habla(o) && paso > 40)
            colgar(l, "Está comunicando");
        if (fase == Fase.MARCANDO && paso >= MARCAR)
            if (o == null || !habla(o))
                colgar(l, "No contesta nadie");
            else if (!gastar(ABRIR))
                colgar(l, "Le falta energía para abrir");
            else {
                for (PortalEstelarBlockEntity p : List.of(this, o)) {
                    p.poner(Fase.OLA);
                    VoltajeSonidos.una(p.level, p.worldPosition.above(3), EspacioRegistro.SON_PORTAL_ABRIR, 3, 1);
                }
            }
    }

    /** La ola que sale al abrirse: lo que pille delante sale volando. */
    private void reventar(ServerLevel l) {
        if (paso < 3 || paso > 16)
            return;
        Vec3 c = centro(), f = Vec3.atLowerCornerOf(frente().getNormal());
        double llega = 4.6 * Math.sin(Math.PI * paso / 18.0);
        AABB caja = new AABB(c, c.add(f.scale(llega))).inflate(1.6);
        for (Entity e : l.getEntities((Entity) null, caja, e -> !e.isSpectator() && !(e instanceof Player p && p.isCreative()))) {
            if (e instanceof LivingEntity v)
                v.hurt(l.damageSources().magic(), 8);
            Vec3 lado = e.position().subtract(c).multiply(0.15, 0, 0.15);
            e.setDeltaMovement(f.scale(1.1).add(lado).add(0, 0.45, 0));
            e.hurtMarked = true;
        }
    }

    // ------------------------------------------------------------------ cruzar

    private void cruzar(ServerLevel l, PortalEstelarBlockEntity o) {
        if (!(o.level instanceof ServerLevel alli))
            return;
        Vec3 c = centro(), n = Vec3.atLowerCornerOf(frente().getNormal());
        Vec3 u = new Vec3(n.z, 0, -n.x);
        AABB plano = AABB.ofSize(c, 0.8 * Math.abs(n.x) + 5 * Math.abs(u.x), 5, 0.8 * Math.abs(n.z) + 5 * Math.abs(u.z));
        for (Entity e : new ArrayList<>(l.getEntities((Entity) null, plano, e -> e.canUsePortal(false) && !e.isOnPortalCooldown()))) {
            Vec3 d = e.position().subtract(c);
            // que esté dentro del aro, no rozándolo por fuera
            if (Math.abs(d.dot(u)) > RADIO || d.y < -RADIO - 0.2 || d.y > RADIO)
                continue;
            // de qué lado viene: del que estaba hace un momento
            double antes = new Vec3(e.xo, e.yo, e.zo).subtract(c).dot(n);
            Direction va = (Math.abs(antes) > 0.02 ? antes : d.dot(n)) >= 0 ? frente().getOpposite() : frente();
            float gira = o.frente().toYRot() - va.toYRot();
            Vec3 v = e.getDeltaMovement().yRot(-gira * Mth.DEG_TO_RAD), n2 = Vec3.atLowerCornerOf(o.frente().getNormal());
            // sale por delante del otro, a la misma altura y con el mismo lado
            Vec3 lado = d.subtract(n.scale(d.dot(n))).multiply(1, 0, 1).yRot(-gira * Mth.DEG_TO_RAD);
            Vec3 sale = o.centro().add(n2.scale(0.75 + e.getBbWidth() / 2)).add(lado).add(0, Math.max(d.y, 1 - ALTO), 0);
            v = v.subtract(n2.scale(v.dot(n2))).add(n2.scale(Math.max(v.dot(n2), 0.12)));
            boolean lejos = alli != l;
            sonar(l, e.position());
            Entity nuevo = e.changeDimension(new DimensionTransition(alli, sale, v, e.getYRot() + gira, e.getXRot(), DimensionTransition.DO_NOTHING));
            if (nuevo == null)
                continue;
            nuevo.setPortalCooldown(30);
            nuevo.getIndirectPassengers().forEach(p -> p.setPortalCooldown(30));
            nuevo.resetFallDistance();
            sonar(alli, sale);
            if (lejos) {
                List<Entity> todos = new ArrayList<>(nuevo.getPassengers());
                todos.add(nuevo);
                for (Entity x : todos)
                    if (x instanceof ServerPlayer p)
                        Logro.dar(p, "portal_estelar");
            }
        }
    }

    private static void sonar(ServerLevel l, Vec3 p) {
        l.playSound(null, p.x, p.y, p.z, EspacioRegistro.SON_PORTAL_PASAR.get(), SoundSource.BLOCKS, 1.3f, 0.95f + l.random.nextFloat() * 0.1f);
        l.sendParticles(ParticleTypes.END_ROD, p.x, p.y + 1, p.z, 14, 0.3, 0.6, 0.3, 0.06);
    }

    /** Chispas alrededor del aro mientras marca, y gotas de luz cuando está abierto. */
    private void adornar() {
        var r = level.random;
        Direction f = frente(), u = f.getCounterClockWise();
        Vec3 c = centro();
        if (fase == Fase.MARCANDO && paso % POR_CIERRE == POR_CIERRE - 2 && paso < CIERRES * POR_CIERRE) {
            double a = Math.toRadians(ANGULOS[paso / POR_CIERRE]);
            Vec3 q = c.add(u.getStepX() * Math.sin(a) * 3.3, Math.cos(a) * 3.3, u.getStepZ() * Math.sin(a) * 3.3);
            for (int i = 0; i < 10; i++)
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, true, q.x, q.y, q.z, r.nextGaussian() * 0.12, r.nextGaussian() * 0.12, r.nextGaussian() * 0.12);
        } else if (fase == Fase.OLA && paso < 18) {
            double llega = 4.6 * Math.sin(Math.PI * paso / 18.0);
            for (int i = 0; i < 14; i++) {
                double a = r.nextDouble() * Math.PI * 2, d = r.nextDouble() * 1.6, h = r.nextDouble() * llega;
                level.addParticle(i % 3 == 0 ? ParticleTypes.END_ROD : ParticleTypes.SPLASH, true, c.x + u.getStepX() * Math.cos(a) * d + f.getStepX() * h, c.y + Math.sin(a) * d,
                        c.z + u.getStepZ() * Math.cos(a) * d + f.getStepZ() * h, f.getStepX() * 0.2, 0.02, f.getStepZ() * 0.2);
            }
        } else if (fase == Fase.ABIERTO && r.nextInt(3) == 0) {
            double a = r.nextDouble() * Math.PI * 2, d = Math.sqrt(r.nextDouble()) * 2.3;
            level.addParticle(ParticleTypes.END_ROD, c.x + u.getStepX() * Math.cos(a) * d, c.y + Math.sin(a) * d, c.z + u.getStepZ() * Math.cos(a) * d, f.getStepX() * 0.04, 0.01, f.getStepZ() * 0.04);
        }
    }

    // ------------------------------------------------------------------ lo demás

    @Override
    public boolean darle(Player p, InteractionHand mano, ItemStack s) {
        return false;
    }

    @Override
    public void alRomper() {
        if (!(level instanceof ServerLevel l))
            return;
        if (fase != Fase.CERRADO) {
            colgar(l, "Se ha cortado");
            soltar(l);
        }
        RegistroPortales.de(l.getServer()).borrar(id);
    }

    @Override
    protected int cadaCuanto() {
        return 20;
    }

    @Override
    protected void info(List<Component> t) {
        Destino d = elegido();
        t.add(Component.literal("    " + nombre).withStyle(ChatFormatting.WHITE));
        t.add(Component.literal("    " + que()).withStyle(mal() ? ChatFormatting.GOLD : ChatFormatting.GREEN));
        t.add(Component.literal("    Destino: " + (d == null ? "ninguno" : d.nombre + " (" + d.donde() + ")")).withStyle(ChatFormatting.GRAY));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(tag, registries, clientPacket);
        tag.putUUID("Id", id);
        tag.putString("Nombre", nombre);
        if (destino != null)
            tag.putUUID("Destino", destino);
        tag.putBoolean("Solo", solo);
        tag.putBoolean("Senal", senal);
        // al cargar la partida no se mira: ahí siempre están cerrados
        tag.putInt("Fase", fase.ordinal());
        if (!clientPacket)
            return;
        tag.putInt("Paso", paso);
        tag.putBoolean("Llama", llama);
        tag.putString("Pega", pega);
        tag.putString("MundoOtro", mundoOtro);
        ListTag l = new ListTag();
        for (Destino d : destinos) {
            CompoundTag c = new CompoundTag();
            c.putUUID("Id", d.id);
            c.putString("Nombre", d.nombre);
            c.putString("Mundo", d.mundo);
            l.add(c);
        }
        tag.put("Destinos", l);
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(tag, registries, clientPacket);
        if (tag.hasUUID("Id"))
            id = tag.getUUID("Id");
        nombre = tag.getString("Nombre");
        destino = tag.hasUUID("Destino") ? tag.getUUID("Destino") : null;
        solo = !tag.contains("Solo") || tag.getBoolean("Solo");
        senal = tag.getBoolean("Senal");
        if (!clientPacket)
            return;
        Fase f = Fase.values()[Math.floorMod(tag.getInt("Fase"), Fase.values().length)];
        int p = tag.getInt("Paso");
        // la cuenta de aquí va sola: solo se corrige si se ha ido de verdad, para que el anillo no dé tirones
        if (f != fase || Math.abs(p - paso) > 5)
            paso = p;
        fase = f;
        llama = tag.getBoolean("Llama");
        pega = tag.getString("Pega");
        mundoOtro = tag.getString("MundoOtro");
        List<Destino> l = new ArrayList<>();
        for (Tag x : tag.getList("Destinos", Tag.TAG_COMPOUND)) {
            CompoundTag c = (CompoundTag) x;
            l.add(new Destino(c.getUUID("Id"), c.getString("Nombre"), c.getString("Mundo")));
        }
        destinos = l;
    }
}
