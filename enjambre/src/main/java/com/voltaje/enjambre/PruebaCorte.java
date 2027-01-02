package com.voltaje.enjambre;

import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.enjambre.base.Colonia;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.MuroBlock;
import com.voltaje.enjambre.base.PuertaBlock;
import com.voltaje.enjambre.base.TronoBlockEntity;
import com.voltaje.enjambre.colmena.Colmena;
import com.voltaje.enjambre.colmena.CorazonBlock;
import com.voltaje.enjambre.colmena.CorazonBlockEntity;
import com.voltaje.enjambre.colmena.Guerra;
import com.voltaje.enjambre.colmena.RivalEntity;
import com.voltaje.enjambre.nido.AndanteEntity;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.nido.Plano;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.HijaEntity;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas de la tercera parte de la base: la reina propia y sus hijas, la muralla, la colmena gigante, la guerra con la otra colmena y la base andante. */
final class PruebaCorte {

    private static final BlockPos CASA = new BlockPos(2576, -60, 1330), TRONO = CASA.offset(6, 0, 0), ELLA = new BlockPos(2660, -60, 1305);
    private static final int RADIO = 14;
    private static int reloj = -1, paso = 0, desde = 0;
    private static FakePlayer p;
    private static Cuerpo c;
    private static NidoBlockEntity nido;
    private static TronoBlockEntity trono;
    private static Husk malo;
    private static BlockPos corazon, brote;
    private static AndanteEntity base;
    private static Vec3 salida;
    private static boolean soldaron, peleado;
    private static float masa;
    private static int fe;

    private PruebaCorte() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        PruebaEnjambre.decir(l, bien, que);
    }

    static void empezar(ServerLevel l) {
        p = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("7d0e4c1a-5b6f-4f0a-8c1d-00000000a0e7"), "[Corte]"));
        p.getInventory().clearContent();
        c = Cuerpo.de(p);
        c.leer(new Cuerpo().guardar(true));
        p.moveTo(CASA.getX() + 2.5, CASA.getY(), CASA.getZ() + 2.5, 0, 0);
        Evolucion.convertir(p, c);
        c.forma = Cuerpo.FORMAR;
        for (Materia m : Materia.TODAS)
            c.materias[m.ordinal()] = 2_000;
        c.masa = 50;
        Guerra.ensayo = p;
        l.setBlockAndUpdate(CASA, EnjambreBlocks.NIDO.getDefaultState());
        nido = (NidoBlockEntity) l.getBlockEntity(CASA);
        nido.usar(p, false);
        nido.nivel = NidoBlockEntity.NIVELES;
        nido.ajustes &= ~NidoBlockEntity.PUAS;
        corazon = Colmena.plantar(l, ELLA);
        c.colmena = corazon;
        reloj = paso = desde = 0;
        soldaron = peleado = false;
    }

    private static void sigue() {
        paso++;
        desde = reloj;
    }

    private static boolean tarda(int n) {
        return reloj - desde >= n;
    }

    private static ItemStack comprar(Edificio e, int extra) {
        nido.masa = nido.cabe();
        p.moveTo(CASA.getX() + 2.5, CASA.getY(), CASA.getZ() + 2.5, 0, 0);
        nido.pedir(p, c, NidoBlockEntity.COMPRAR, e.ordinal() + extra, ItemStack.EMPTY);
        for (ItemStack s : p.getInventory().items)
            if (!e.obra() && s.is(e.bloque().asItem()))
                return s.copy();
        return ItemStack.EMPTY;
    }

    private static int cuenta(ServerLevel l, BlockPos en, int r, int alto, Block b) {
        int n = 0;
        for (BlockPos q : BlockPos.betweenClosed(en.offset(-r, -1, -r), en.offset(r, alto, r)))
            if (l.getBlockState(q).is(b))
                n++;
        return n;
    }

    private static int hierro(NidoBlockEntity n) {
        int s = n.almacen.cuenta(Items.RAW_IRON) + n.almacen.cuenta(Items.IRON_INGOT);
        for (var h : List.of(n.entra, n.sale))
            for (int i = 0; i < h.getSlots(); i++)
                if (h.getStackInSlot(i).is(Items.RAW_IRON) || h.getStackInSlot(i).is(Items.IRON_INGOT))
                    s += h.getStackInSlot(i).getCount();
        return s;
    }

    private static int todo() {
        int s = nido.almacen.total();
        for (int i = 0; i < nido.entra.getSlots(); i++)
            s += nido.entra.getStackInSlot(i).getCount();
        return s;
    }

    private static List<RivalEntity> ellas(ServerLevel l) {
        return l.getEntitiesOfClass(RivalEntity.class, new AABB(CASA).inflate(64), RivalEntity::isAlive);
    }

    private static List<HijaEntity> hijas(ServerLevel l, BlockPos en) {
        return l.getEntitiesOfClass(HijaEntity.class, new AABB(en).inflate(60), HijaEntity::isAlive);
    }

    static void tick(ServerLevel l) {
        if (reloj < 0)
            return;
        reloj++;
        if (paso < 12 && !nido.isRemoved()) {
            for (int i = 0; i < 8; i++)
                nido.getEnergyStorage().receiveEnergy(8_000, false);
            if (nido.plano != Plano.NADA) {
                soldaron |= nido.plano == Plano.CUPULA && hijas(l, CASA).stream().anyMatch(h -> h.casta() == HijaEntity.CONSTRUCTORA && h.trabaja());
                // la cúpula, al principio, despacio: para que les dé tiempo a llegar
                for (int i = nido.plano == Plano.CUPULA && !tarda(120) ? 6 : 0; i < 6; i++)
                    nido.ayudar();
                nido.masa = Math.max(nido.masa, 300);
            }
        }
        switch (paso) {
            case 0 -> {
                if (reloj == 5)
                    montar(l);
                if (reloj == 65) {
                    decir(l, trono.listo() && trono.unido(), "el trono crece y se une al nido");
                    comprar(Edificio.MURALLA, RADIO * 100);
                    decir(l, nido.plano == Plano.MURALLA && nido.radioMuralla == RADIO, "el nido empieza la muralla del radio que se le pide (" + nido.radioMuralla + ")");
                    sigue();
                }
            }
            case 1 -> {
                if ((nido.plano != Plano.NADA || trono.total() == 0) && !tarda(1_200))
                    return;
                int puertas = cuenta(l, CASA, RADIO + 3, 8, EnjambreBlocks.PUERTA.get()), muros = cuenta(l, CASA, RADIO + 3, 8, EnjambreBlocks.MURO.get());
                decir(l, nido.muralla == RADIO && muros > 250 && puertas >= 16 && nido.muros() >= muros, "y la cierra entera, con sus puertas (" + muros + " muros, " + puertas + " puertas, " + (reloj - desde) + " ticks)");
                int huecos = 0;
                for (int i = 0; i < 360; i++) {
                    boolean tapa = false;
                    for (double r = RADIO - 2; r <= RADIO + 2 && !tapa; r += 0.5) {
                        var b = l.getBlockState(CASA.offset((int) Math.round(Math.cos(Math.toRadians(i)) * r), 1, (int) Math.round(Math.sin(Math.toRadians(i)) * r))).getBlock();
                        tapa = b instanceof MuroBlock || b instanceof PuertaBlock;
                    }
                    huecos += tapa ? 0 : 1;
                }
                decir(l, huecos == 0, "sin un solo hueco (" + huecos + ")");
                comprar(Edificio.CUPULA, 0);
                sigue();
            }
            case 2 -> {
                if (nido.plano != Plano.NADA && !tarda(1_600))
                    return;
                int membrana = cuenta(l, CASA, Plano.RADIO + 1, Plano.ALTO + 1, EnjambreBlocks.MEMBRANA.get());
                boolean vacia = true;
                for (Direction d : Direction.Plane.HORIZONTAL)
                    vacia &= l.getBlockState(CASA.relative(d, 4).above()).isAir();
                decir(l, nido.cupula && membrana > 200 && vacia && trono.listo() && !trono.isRemoved(), "la colmena gigante se levanta alrededor, hueca por dentro (" + membrana + " membranas, " + (reloj - desde) + " ticks)");
                decir(l, soldaron, "y las constructoras arriman el hombro (" + trono.hay[1] + ")");
                trono.quiere[0] = trono.quiere[2] = 2;
                decir(l, "cupula".equals(AndanteEntity.pega(l, nido)), "con ella puesta, la base no se puede levantar (" + AndanteEntity.pega(l, nido) + ")");
                comprar(Edificio.CUPULA, 0);
                sigue();
            }
            case 3 -> {
                if (nido.plano != Plano.NADA && !tarda(1_600))
                    return;
                decir(l, !nido.cupula && cuenta(l, CASA, Plano.RADIO + 1, Plano.ALTO + 1, EnjambreBlocks.MEMBRANA.get()) == 0 && nido.muralla == RADIO, "se recoge igual que se puso, y la muralla sigue en su sitio");
                sigue();
            }
            case 4 -> {
                if (trono.total() < trono.pedidas() && !tarda(600))
                    return;
                decir(l, trono.hay[0] == 2 && trono.hay[1] == 1 && trono.hay[2] == 2 && hijas(l, CASA).size() == 5, "la reina pone las hijas que se le piden (" + java.util.Arrays.toString(trono.hay) + ", " + hijas(l, CASA).size() + ")");
                malo = PruebaEnjambre.bicho(l, EntityType.HUSK, CASA.offset(-6, 0, 6).getBottomCenter());
                sigue();
            }
            case 5 -> {
                if (!tarda(1_000) && (malo.isAlive() && malo.getHealth() > 10 || hierro(nido) == 0))
                    return;
                decir(l, !malo.isAlive() || malo.getHealth() < 15, "las soldados van a por el que se cuela (" + malo.getHealth() + ")");
                malo.discard();
                int quedan = 0;
                for (int i = 0; i < 6; i++)
                    quedan += l.getBlockState(CASA.offset(8, -3, i)).is(Blocks.IRON_ORE) ? 1 : 0;
                decir(l, hierro(nido) > 0 && quedan < 6, "las mineras sacan el hierro de debajo y lo traen al nido (" + hierro(nido) + ", quedan " + quedan + ", a los " + (reloj - desde) + ")" + (hierro(nido) > 0 ? "" : hijas(l, CASA).stream().filter(x -> x.casta() == HijaEntity.MINERA).map(HijaEntity::cuenta).toList()));
                // la guerra: sin las soldados por medio, para ver qué hacen ellas
                for (HijaEntity h : hijas(l, CASA))
                    if (h.casta() == HijaEntity.SOLDADO)
                        h.setNoAi(true);
                nido.masa = 500;
                int n = nido.guerra.empezar(l, p);
                decir(l, n >= 5 && nido.guerra.ataca && ellas(l).stream().noneMatch(RivalEntity::bruta), "la otra colmena manda su primera tropa (" + n + ")");
                masa = nido.masa;
                sigue();
            }
            case 6 -> {
                nido.ajustes &= ~NidoBlockEntity.PUAS;
                double cerca = ellas(l).stream().mapToDouble(e -> e.distanceToSqr(CASA.getCenter())).min().orElse(9e9);
                peleado |= cerca < 4 * 4;
                if (!peleado && !tarda(700))
                    return;
                decir(l, peleado, "y se meten hasta el nido, muralla incluida (" + String.format("%.1f", Math.sqrt(cerca)) + ", " + (reloj - desde) + " ticks)");
                ellas(l).forEach(RivalEntity::kill);
                sigue();
            }
            case 7 -> {
                if (!tarda(50))
                    return;
                decir(l, !nido.guerra.ataca && nido.guerra.van == 1 && nido.guerra.falta > 10_000, "al acabar con ellas se gana, y tardan en volver (" + nido.guerra.van + ", " + nido.guerra.falta + ")");
                brote = nido.guerra.brotes.isEmpty() ? null : nido.guerra.brotes.get(0);
                decir(l, brote != null && l.getBlockState(brote).is(EnjambreBlocks.BROTE.get()), "pero dejan un brote plantado cerca (" + brote + ")");
                int n = nido.guerra.empezar(l, p);
                decir(l, n > 5 && ellas(l).stream().anyMatch(RivalEntity::bruta), "el segundo ataque es más grande y trae brutas (" + n + ")");
                sigue();
            }
            case 8 -> {
                if (tarda(100)) {
                    ellas(l).forEach(RivalEntity::kill);
                    conquista(l);
                    sigue();
                }
            }
            case 9 -> {
                if (!tarda(140))
                    return;
                int rojo = brote == null ? 0 : cuenta(l, brote, 9, 4, EnjambreBlocks.MANTO_RIVAL.get());
                decir(l, rojo > 4, "el brote va tiñendo el suelo de rojo (" + rojo + ")");
                decir(l, nido.guerra.van == 2 && !nido.guerra.ataca, "y también se aguanta el segundo (" + nido.guerra.van + ")");
                int costra = cuenta(l, corazon, Colmena.RADIO + 1, 18, EnjambreBlocks.COSTRA.get()), muros = cuenta(l, corazon, Colmena.RADIO + 1, 18, EnjambreBlocks.MURO.get());
                decir(l, costra < 30 && muros > 500, "la colmena conquistada se va volviendo de los nuestros (" + costra + " de ellas, " + muros + " nuestros)");
                for (BlockPos q : List.copyOf(nido.guerra.brotes))
                    l.destroyBlock(q, true);
                int antes = todo();
                for (int i = 0; i < 61; i++)
                    nido.guerra.tick(l);
                decir(l, nido.guerra.brotes.isEmpty() && todo() > antes, "arrancados los brotes, y llega el tributo de la que es nuestra (" + antes + " a " + todo() + ")");
                ellas(l).forEach(RivalEntity::discard);
                sigue();
            }
            case 10 -> {
                if (!tarda(20))
                    return;
                nido.masa = 900;
                masa = nido.masa;
                fe = nido.fe();
                p.moveTo(CASA.getX() + 2.5, CASA.getY(), CASA.getZ() + 2.5, -90, 20);
                base = AndanteEntity.levantar(l, nido, p);
                decir(l, base != null && l.getBlockState(CASA).isAir() && l.getBlockState(TRONO).isAir() && hijas(l, CASA).isEmpty() && base.edificios().length == 1, "la base se levanta con todo dentro (" + (base == null ? AndanteEntity.pega(l, nido) : base.edificios().length) + ")");
                if (base == null) {
                    limpiar(l);
                    return;
                }
                decir(l, l.getEntitiesOfClass(ItemEntity.class, new AABB(CASA).inflate(10)).stream().noneMatch(e -> e.getItem().is(EnjambreBlocks.TRONO.asItem())), "y sin tirar nada por el suelo");
                salida = base.position();
                sigue();
            }
            case 11 -> {
                if (reloj - desde == 80) {
                    decir(l, base.dePie() && base.alto(1) > AndanteEntity.ALTO - 0.3f, "se pone de pie sobre sus patas (" + String.format("%.1f", base.alto(1)) + ")");
                    p.zza = 1;
                }
                if (reloj - desde == 200) {
                    p.zza = 0;
                    Vec3 d = base.position().subtract(salida);
                    decir(l, d.x > 15 && Math.abs(d.y) < 9, "y anda hacia donde mira, por encima de la muralla (" + String.format("%.1f, %.1f, %.1f", d.x, d.y, d.z) + ")");
                }
                if (reloj - desde == 240) {
                    malo = PruebaEnjambre.bicho(l, EntityType.HUSK, base.position().add(9, 0, 0));
                    malo.moveTo(malo.getX(), base.suelo(malo.getX(), malo.getZ()), malo.getZ());
                    p.moveTo(base.getX() + 3, base.getY() + 6, base.getZ(), -90, 35);
                    base.pisar(p);
                }
                if (reloj - desde == 260) {
                    decir(l, !malo.isAlive() || malo.getHealth() < 8, "el pisotón aplasta al de abajo (" + malo.getHealth() + ")");
                    malo.discard();
                    CompoundTag t = new CompoundTag();
                    base.saveWithoutId(t);
                    AndanteEntity otra = new AndanteEntity(EnjambreRegistro.ANDANTE.get(), l);
                    otra.load(t);
                    decir(l, otra.edificios().length == 1 && otra.nivel() == NidoBlockEntity.NIVELES && Math.abs(otra.masa() - base.masa()) < 2 && otra.es(p), "andando también se guarda con el mundo (" + otra.edificios().length + ", " + otra.nivel() + ", " + otra.masa() + ")");
                    BlockPos cae = base.blockPosition();
                    boolean bien = base.plantar(p);
                    NidoBlockEntity n = null;
                    for (BlockPos q : BlockPos.betweenClosed(cae.offset(-9, -6, -9), cae.offset(9, 9, 9)))
                        if (l.getBlockEntity(q) instanceof NidoBlockEntity k)
                            n = k;
                    TronoBlockEntity s = n == null || n.colonia.edificios.isEmpty() || !(n.colonia.edificios.iterator().next() instanceof TronoBlockEntity x) ? null : x;
                    decir(l, bien && n != null && n.nivel == NidoBlockEntity.NIVELES && n.masa > masa - 60 && n.fe() > fe - 60_000 && p.getUUID().equals(n.dueno), "se planta en el sitio nuevo con su masa y su energía (" + (n == null ? "no está" : n.masa + ", " + n.fe()) + ")");
                    decir(l, s != null && s.total() == 5 && hijas(l, s.getBlockPos()).size() == 5, "y vuelven a salir el trono y sus hijas (" + (s == null ? "no está" : s.total()) + ")");
                    decir(l, n != null && hierro(n) > 0, "con la despensa llena (" + (n == null ? 0 : hierro(n)) + ")");
                    decir(l, base.isRemoved() && p.getVehicle() == null, "y la base andante ya no está");
                    if (n != null)
                        nido = n;
                    limpiar(l);
                }
            }
            default -> {
            }
        }
    }

    private static void montar(ServerLevel l) {
        for (int i = 1; i <= 8; i++)
            for (Direction d : Direction.Plane.HORIZONTAL)
                Colonia.pon(l, CASA.relative(d, i));
        nido.colonia.revisar(l);
        for (int i = 0; i < 6; i++)
            l.setBlockAndUpdate(CASA.offset(8, -3, i), Blocks.IRON_ORE.defaultBlockState());
        boolean sin = comprar(Edificio.TRONO, 0).isEmpty();
        p.getInventory().add(new ItemStack(EnjambreItems.NUCLEO_REINA.get()));
        ItemStack s = comprar(Edificio.TRONO, 0);
        decir(l, sin && !s.isEmpty() && !NidoBlockEntity.lleva(p), "el trono pide el núcleo de una reina");
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        s.useOn(new UseOnContext(l, p, InteractionHand.MAIN_HAND, s, new BlockHitResult(TRONO.getBottomCenter(), Direction.UP, TRONO, false)));
        p.getInventory().clearContent();
        trono = (TronoBlockEntity) l.getBlockEntity(TRONO);
        trono.crecido = TronoBlockEntity.CRECER - 10;
        trono.quiere[0] = trono.quiere[2] = 0;
        trono.quiere[1] = 1;
    }

    private static void conquista(ServerLevel l) {
        CorazonBlockEntity k = (CorazonBlockEntity) l.getBlockEntity(corazon);
        boolean antes = Colmena.enemiga(l, corazon) && !k.tomar(p);
        Colmena.muere(l, corazon);
        boolean libre = Colmena.libre(l, corazon), mia = k.tomar(p);
        decir(l, antes && libre && mia && Colmena.nuestras(p) == 1 && !Colmena.enemiga(l, corazon) && l.getBlockState(corazon).getValue(CorazonBlock.NUESTRO), "una colmena sin reina se puede conquistar, y con ella no (" + antes + ", " + libre + ", " + mia + ")");
    }

    private static void limpiar(ServerLevel l) {
        p.stopRiding();
        if (base != null)
            base.discard();
        hijas(l, CASA).forEach(HijaEntity::discard);
        ellas(l).forEach(RivalEntity::discard);
        Guerra.ensayo = null;
        if (!nido.isRemoved())
            l.setBlockAndUpdate(nido.getBlockPos(), Blocks.AIR.defaultBlockState());
        reloj = -1;
        PruebaEnjambre.acaba(l);
    }
}
