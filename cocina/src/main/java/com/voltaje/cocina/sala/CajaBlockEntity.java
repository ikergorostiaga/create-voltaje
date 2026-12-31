package com.voltaje.cocina.sala;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

import org.jetbrains.annotations.Nullable;

import com.voltaje.cocina.AparatoBlock;
import com.voltaje.cocina.AparatoBlockEntity;
import com.voltaje.cocina.CocinaBlocks;
import com.voltaje.cocina.CocinaRegistro;
import com.voltaje.cocina.LogrosCocina;
import com.voltaje.cocina.carta.Plato;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetSubtitleTextPacket;
import net.minecraft.network.protocol.game.ClientboundSetTitleTextPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/** La caja registradora: abre y cierra el restaurante, numera las mesas, lleva la carta y las opiniones, y guarda el dinero. */
public class CajaBlockEntity extends AparatoBlockEntity {

    public static final int CAPACIDAD = 50_000, ENTRA = 1_000, GASTO = 10, RADIO = 20, ALTO = 4, MAXIMO = 12, CAJA = 2_000, CADA_CRITICO = 10;

    /** Una silla que mira a una mesa. */
    public record Sitio(BlockPos silla, BlockPos mesa) {
    }

    /** Lo que alguien está esperando, para las pantallas: qué, en qué mesa, cuánta paciencia le queda y si es el crítico. */
    public record Pedido(Plato plato, int mesa, int paciencia, boolean critico) {
    }

    private boolean quiero = false;
    public int carta = 1 << Plato.ENSALADA.ordinal() | 1 << Plato.PATATAS.ordinal() | 1 << Plato.HAMBURGUESA.ordinal();
    /** 0 barato, 1 normal y 2 caro. */
    public int precios = 1;
    private int caja = 0, servidos = 0, criticos = 0, desdeCritico = 0;
    private float opina = 3, estrellas = 0;
    private int sitiosHay = 0, mesasHay = 0, adornos = 0;
    private final List<String> dicen = new ArrayList<>();
    private List<Pedido> pedidos = new ArrayList<>();
    private List<Sitio> sitios = new ArrayList<>();
    private boolean contado = false;

    public CajaBlockEntity(BlockEntityType<?> t, BlockPos p, BlockState s) {
        super(t, p, s, CAPACIDAD, ENTRA);
    }

    public boolean abierta() {
        return marcha;
    }

    public boolean quiero() {
        return quiero;
    }

    public int caja() {
        return caja;
    }

    public int servidos() {
        return servidos;
    }

    /** Las Estrellas Voltaje que ha dado el crítico, de 0 a 3. */
    public int criticos() {
        return criticos;
    }

    public float estrellas() {
        return estrellas;
    }

    public int sitios() {
        return sitiosHay;
    }

    public int mesas() {
        return mesasHay;
    }

    public int adornos() {
        return adornos;
    }

    public List<String> dicen() {
        return dicen;
    }

    public List<Pedido> pedidos() {
        return pedidos;
    }

    public boolean enCarta(Plato p) {
        return (carta & 1 << p.ordinal()) != 0;
    }

    public List<Plato> platos() {
        List<Plato> l = new ArrayList<>();
        for (Plato p : Plato.TODOS)
            if (enCarta(p))
                l.add(p);
        return l;
    }

    /** A mediodía y a la hora de cenar viene más gente. */
    public boolean horaPunta() {
        long h = level == null ? 0 : level.getDayTime() % 24000;
        return h > 5000 && h < 7500 || h > 12500 && h < 15000;
    }

    /** Con precios baratos la gente espera más. */
    float calma() {
        return precios == 0 ? 1.25f : precios == 2 ? 0.85f : 1;
    }

    /** Para las escenas de ayuda. */
    public void demo(float estrellas, List<Pedido> p) {
        demo(true);
        this.estrellas = estrellas;
        pedidos = p;
    }

    // ------------------------------------------------------------------ los ajustes

    public static final int ABRIR = 0, CARTA = 1, PRECIOS = 2, RECOGER = 3;

    @Override
    public void ajustar(Player p, int campo, int valor) {
        switch (campo) {
            case ABRIR -> quiero = valor != 0;
            case CARTA -> carta ^= 1 << Mth.clamp(valor, 0, Plato.TODOS.length - 1);
            case PRECIOS -> precios = Mth.clamp(valor, 0, 2);
            case RECOGER -> {
                if (p instanceof ServerPlayer s && caja >= 50)
                    LogrosCocina.dar(s, "negocio");
                while (caja > 0) {
                    int n = Math.min(64, caja);
                    p.getInventory().placeItemBackInInventory(new ItemStack(Items.EMERALD, n));
                    caja -= n;
                }
                level.playSound(null, worldPosition, CocinaRegistro.SON_CAJA.get(), SoundSource.BLOCKS, 1, 1);
            }
            default -> {
            }
        }
        setChanged();
        sendData();
    }

    // ------------------------------------------------------------------ los clientes

    /** Lo que se le antoja a uno; el crítico pide lo más complicado de la carta. */
    @Nullable
    Plato elegir(RandomSource r, boolean critico) {
        List<Plato> l = platos();
        if (l.isEmpty())
            return null;
        if (critico)
            return l.stream().max(Comparator.comparingInt(p -> p.precio * 10 + r.nextInt(25))).orElse(null);
        return l.get(r.nextInt(l.size()));
    }

    void opinar(float estrella, String que) {
        dicen.add(0, que);
        while (dicen.size() > 4)
            dicen.remove(dicen.size() - 1);
        opina += (Mth.clamp(estrella, 0, 5) - opina) * 0.16f;
        setChanged();
        sendData();
    }

    /** Se va sin comer. */
    void plantado(ClienteEntity c) {
        opinar(0.5f, "«Una hora esperando " + c.pedido().nombre.toLowerCase(java.util.Locale.ROOT) + "»");
        if (c.critico())
            avisar("El crítico se ha marchado", "Ni siquiera ha probado la comida", ChatFormatting.RED);
    }

    void pagar(ClienteEntity c, Plato p, int est, float paciencia, @Nullable ServerPlayer quien) {
        float nota = est * 1.2f + paciencia * 1.6f + (precios == 0 ? 0.5f : precios == 2 ? -0.8f : 0);
        int paga = Math.max(1, Math.round(p.vale(est) * (precios == 0 ? 0.7f : precios == 2 ? 1.5f : 1))), propina = est >= 2 && paciencia > 0.55f ? 1 + level.random.nextInt(1 + p.precio / 3) : 0;
        caja = Math.min(CAJA, caja + paga + propina);
        servidos++;
        if (c.critico())
            critica(c, est, paciencia);
        else {
            desdeCritico++;
            opinar(nota, est >= 3 ? "«¡" + p.nombre + " de diez!»" : nota > 3 ? "«Muy rico: " + p.nombre.toLowerCase(java.util.Locale.ROOT) + "»" : nota > 1.8f ? "«No está mal»" : "«He comido cosas mejores»");
        }
        level.playSound(null, worldPosition, CocinaRegistro.SON_CAJA.get(), SoundSource.BLOCKS, 0.8f, 1.1f);
        if (level instanceof ServerLevel l) {
            l.sendParticles(ParticleTypes.HAPPY_VILLAGER, c.getX(), c.getY(1.1), c.getZ(), 6, 0.3, 0.3, 0.3, 0);
            com.voltaje.cocina.red.Red.esmeraldas(l, c.position().add(0, 1.2, 0), worldPosition.getCenter().add(0, 0.6, 0), Math.min(8, paga + propina));
        }
        if (quien != null) {
            quien.giveExperiencePoints(2 + est * 2);
            if (servidos >= 25)
                LogrosCocina.dar(quien, "lleno");
        }
    }

    private void critica(ClienteEntity c, int est, float paciencia) {
        desdeCritico = 0;
        if (est >= 3 && paciencia > 0.3f) {
            criticos++;
            opinar(5, "«Sublime.» (el crítico)");
            opina = Math.max(opina, 4);
            Block.popResource(level, worldPosition.above(), CocinaBlocks.ESTRELLA.asStack());
            avisar("★ ¡Una Estrella Voltaje! ★", "El crítico sale llorando de la emoción", ChatFormatting.GOLD);
            level.playSound(null, worldPosition, CocinaRegistro.SON_ESTRELLA.get(), SoundSource.BLOCKS, 1.5f, 1);
            if (level instanceof ServerLevel l) {
                l.sendParticles(ParticleTypes.FIREWORK, c.getX(), c.getY(1.5), c.getZ(), 60, 0.4, 0.6, 0.4, 0.18);
                l.sendParticles(ParticleTypes.TOTEM_OF_UNDYING, worldPosition.getX() + 0.5, worldPosition.getY() + 1.4, worldPosition.getZ() + 0.5, 40, 0.3, 0.3, 0.3, 0.35);
            }
            for (ServerPlayer p : cerca()) {
                LogrosCocina.dar(p, "critico");
                if (criticos >= 3)
                    LogrosCocina.dar(p, "tres_estrellas");
            }
            criticos = Math.min(3, criticos);
        } else {
            opinar(est >= 2 ? 3 : 1.5f, est >= 2 ? "«Correcto. Volveré.» (el crítico)" : "«Mejorable.» (el crítico)");
            avisar("El crítico no está convencido", "Quiere el plato perfecto (tres estrellas) y a tiempo. Volverá", ChatFormatting.YELLOW);
        }
    }

    private List<ServerPlayer> cerca() {
        return level instanceof ServerLevel l ? l.getPlayers(q -> q.blockPosition().distSqr(worldPosition) < 32 * 32) : List.of();
    }

    private void avisar(String titulo, String abajo, ChatFormatting color) {
        for (ServerPlayer p : cerca()) {
            p.connection.send(new ClientboundSetSubtitleTextPacket(Component.literal(abajo).withStyle(ChatFormatting.WHITE)));
            p.connection.send(new ClientboundSetTitleTextPacket(Component.literal(titulo).withStyle(color)));
        }
    }

    public List<ClienteEntity> clientes() {
        return level.getEntitiesOfClass(ClienteEntity.class, new AABB(worldPosition).inflate(RADIO + 30), c -> c.isAlive() && c.de(worldPosition));
    }

    private List<Sitio> libres(List<ClienteEntity> hay) {
        List<BlockPos> cogidas = hay.stream().filter(c -> !c.yendose()).map(ClienteEntity::silla).toList();
        List<Sitio> l = new ArrayList<>(sitios);
        l.removeIf(s -> cogidas.contains(s.silla) || SillaBlock.ocupada(level, s.silla) || !(level.getBlockEntity(s.mesa) instanceof MesaBlockEntity m) || !m.libre(MesaBlockEntity.lado(s.mesa, s.silla)));
        return l;
    }

    boolean recolocar(ClienteEntity c) {
        List<Sitio> l = libres(clientes());
        if (l.isEmpty())
            return false;
        Sitio s = l.get(level.random.nextInt(l.size()));
        c.entra(worldPosition, s.silla, s.mesa);
        return true;
    }

    /** Busca las mesas con sillas y los adornos, y pone los números. */
    public void contar() {
        List<Sitio> l = new ArrayList<>();
        List<BlockPos> mesas = new ArrayList<>();
        int bonito = 0;
        for (BlockPos p : BlockPos.betweenClosed(worldPosition.offset(-RADIO, -ALTO, -RADIO), worldPosition.offset(RADIO, ALTO, RADIO))) {
            BlockState st = level.getBlockState(p);
            if (st.isAir())
                continue;
            if (st.getBlock() instanceof SillaBlock) {
                BlockPos m = p.relative(st.getValue(SillaBlock.MIRA));
                if (level.getBlockState(m).getBlock() instanceof MesaBlock) {
                    l.add(new Sitio(p.immutable(), m));
                    if (!mesas.contains(m))
                        mesas.add(m);
                }
            } else if (st.getBlock() instanceof FlowerPotBlock || st.is(CocinaBlocks.LAMPARA.get()) || st.is(CocinaBlocks.ESTRELLA.get()) || st.is(net.minecraft.tags.BlockTags.FLOWERS) || st.is(net.minecraft.tags.BlockTags.WOOL_CARPETS))
                bonito++;
        }
        for (int i = 0; i < mesas.size(); i++)
            if (level.getBlockEntity(mesas.get(i)) instanceof MesaBlockEntity m)
                m.numerar(i + 1);
        sitios = l;
        sitiosHay = l.size();
        mesasHay = mesas.size();
        adornos = bonito;
        contado = true;
        estrellas = l.isEmpty() || carta == 0 ? 0 : Mth.clamp(opina * 0.55f + Math.min(0.8f, Integer.bitCount(carta) * 0.08f) + Math.min(0.5f, l.size() * 0.05f) + Math.min(0.45f, bonito * 0.05f) + criticos * 0.3f, 0, 5);
        if (estrellas >= 4.5f)
            cerca().forEach(p -> LogrosCocina.dar(p, "cinco"));
    }

    private void traer(ServerLevel l) {
        if (sitios.isEmpty() || carta == 0 || l.getNearestPlayer(worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), 60, false) == null)
            return;
        List<ClienteEntity> hay = clientes();
        int quieren = Math.min(MAXIMO, Math.round((1 + estrellas * 1.3f) * (horaPunta() ? 1.6f : 1)));
        if (hay.stream().filter(c -> !c.yendose()).count() >= quieren || l.random.nextInt(3) == 0)
            return;
        List<Sitio> libres = libres(hay);
        if (!libres.isEmpty())
            traer(l, libres.get(l.random.nextInt(libres.size())), desdeCritico >= CADA_CRITICO && criticos < 3 && hay.stream().noneMatch(ClienteEntity::critico));
    }

    /** Trae a uno para ese sitio: llega por la calle, por delante de la caja si puede. */
    @Nullable
    public ClienteEntity traer(ServerLevel l, Sitio s, boolean critico) {
        Direction d = getBlockState().getValue(AparatoBlock.FRENTE);
        for (int i = 0; i < 24; i++) {
            float g = d.toYRot() + (l.random.nextFloat() - 0.5f) * (120 + i * 10);
            Vec3 v = Vec3.directionFromRotation(0, g).scale(12 + l.random.nextInt(8)).add(worldPosition.getCenter());
            BlockPos p = BlockPos.containing(v.x, 0, v.z);
            if (!l.isLoaded(p))
                continue;
            p = l.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p);
            if (Math.abs(p.getY() - worldPosition.getY()) > 5 || !l.getFluidState(p.below()).isEmpty() || !l.getBlockState(p).getCollisionShape(l, p).isEmpty())
                continue;
            ClienteEntity e = CocinaRegistro.CLIENTE.get().create(l);
            e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, g + 180, 0);
            e.entra(worldPosition, s.silla, s.mesa);
            e.salida(e.position());
            if (critico) {
                e.cara(ClienteEntity.CRITICO);
                desdeCritico = 0;
                avisar("Ha llegado un crítico", "Va de traje. Si lo suyo está perfecto, te dará una estrella", ChatFormatting.LIGHT_PURPLE);
            }
            l.addFreshEntity(e);
            return e;
        }
        return null;
    }

    public List<Sitio> losSitios() {
        return sitios;
    }

    public int queCritico() {
        return Math.max(0, CADA_CRITICO - desdeCritico);
    }

    @Override
    protected boolean trabajar(ServerLevel l) {
        if (ticks % 40 == 1)
            Restaurantes.apuntar(this);
        if (!contado || ticks % 100 == 1)
            contar();
        boolean va = quiero && gastar(GASTO);
        if (va && ticks % 80 == 5)
            traer(l);
        if (ticks % 10 == 0) {
            List<Pedido> n = clientes().stream().filter(ClienteEntity::esperando)
                    .map(c -> new Pedido(c.pedido(), l.getBlockEntity(c.mesa()) instanceof MesaBlockEntity m ? m.numero : 0, Math.round(c.paciencia() * 100), c.critico()))
                    .sorted(Comparator.comparingInt(Pedido::paciencia)).collect(Collectors.toList());
            pedidos = n;
        }
        return va;
    }

    public void alRomper() {
        while (caja > 0) {
            int n = Math.min(64, caja);
            Block.popResource(level, worldPosition, new ItemStack(Items.EMERALD, n));
            caja -= n;
        }
    }

    // ------------------------------------------------------------------ guardar

    @Override
    public String nombre() {
        return "Caja registradora";
    }

    @Override
    protected String estado() {
        return !quiero ? "Cerrado" : marcha ? "Abierto" : "Sin energía";
    }

    @Override
    protected void info(List<Component> t) {
        t.add(Component.literal("    " + "★".repeat(Math.round(estrellas)) + "☆".repeat(5 - Math.round(estrellas))).withStyle(ChatFormatting.GOLD));
        t.add(Component.literal("    Mesas: " + mesasHay + " · Sillas: " + sitiosHay).withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("    Esperan su plato: " + pedidos.size()).withStyle(ChatFormatting.GRAY));
        t.add(Component.literal("    En la caja: " + caja + " esmeraldas").withStyle(ChatFormatting.GREEN));
    }

    @Override
    protected void write(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.write(tag, r, cliente);
        tag.putBoolean("Quiero", quiero);
        tag.putInt("Carta", carta);
        tag.putInt("Precios", precios);
        tag.putInt("Caja", caja);
        tag.putInt("Servidos", servidos);
        tag.putInt("Criticos", criticos);
        tag.putInt("DesdeCritico", desdeCritico);
        tag.putFloat("Opina", opina);
        tag.putFloat("Estrellas", estrellas);
        ListTag d = new ListTag();
        dicen.forEach(s -> d.add(StringTag.valueOf(s)));
        tag.put("Dicen", d);
        if (cliente) {
            tag.putIntArray("Hay", new int[] { sitiosHay, mesasHay, adornos });
            int[] p = new int[pedidos.size() * 4];
            for (int i = 0; i < pedidos.size(); i++) {
                Pedido q = pedidos.get(i);
                p[i * 4] = q.plato.ordinal();
                p[i * 4 + 1] = q.mesa;
                p[i * 4 + 2] = q.paciencia;
                p[i * 4 + 3] = q.critico ? 1 : 0;
            }
            tag.putIntArray("Pedidos", p);
        }
    }

    @Override
    protected void read(CompoundTag tag, HolderLookup.Provider r, boolean cliente) {
        super.read(tag, r, cliente);
        quiero = tag.getBoolean("Quiero");
        if (tag.contains("Carta")) {
            carta = tag.getInt("Carta");
            precios = Mth.clamp(tag.getInt("Precios"), 0, 2);
            opina = tag.contains("Opina") ? tag.getFloat("Opina") : 3;
        }
        caja = tag.getInt("Caja");
        servidos = tag.getInt("Servidos");
        criticos = tag.getInt("Criticos");
        desdeCritico = tag.getInt("DesdeCritico");
        estrellas = tag.getFloat("Estrellas");
        dicen.clear();
        for (Tag t : tag.getList("Dicen", Tag.TAG_STRING))
            dicen.add(t.getAsString());
        if (cliente) {
            int[] h = tag.getIntArray("Hay");
            if (h.length == 3) {
                sitiosHay = h[0];
                mesasHay = h[1];
                adornos = h[2];
            }
            int[] p = tag.getIntArray("Pedidos");
            List<Pedido> l = new ArrayList<>();
            for (int i = 0; i + 3 < p.length; i += 4)
                l.add(new Pedido(Plato.num(p[i]), p[i + 1], p[i + 2], p[i + 3] != 0));
            pedidos = l;
        }
    }
}
