package com.voltaje.enjambre;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.enjambre.base.Colonia;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.EscupidorBlockEntity;
import com.voltaje.enjambre.base.EstomagoBlockEntity;
import com.voltaje.enjambre.base.HormigueroBlockEntity;
import com.voltaje.enjambre.base.MuroBlock;
import com.voltaje.enjambre.base.PuertaBlock;
import com.voltaje.enjambre.base.PuertaBlockEntity;
import com.voltaje.enjambre.base.TentaculoBlockEntity;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.CriaEntity;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas de la segunda parte de la base: el estómago, las hormigas, las defensas, los muros que se curan, las puertas y el mapa. */
final class PruebaVida {

    private static final BlockPos CASA = new BlockPos(2420, -60, 1374), COFRE_A = CASA.offset(-9, 0, 6), COFRE_B = CASA.offset(-9, 0, -6), MUROS = CASA.offset(16, 0, 10), PORTON = CASA.offset(14, 0, -10);
    private static int reloj = -1;
    private static FakePlayer p;
    private static Cuerpo c;
    private static NidoBlockEntity nido;
    private static EstomagoBlockEntity estomago;
    private static HormigueroBlockEntity hormiguero;
    private static TentaculoBlockEntity tentaculo;
    private static EscupidorBlockEntity escupidor;
    private static Husk malo;
    private static CriaEntity cria;
    private static float masa;

    private PruebaVida() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        PruebaEnjambre.decir(l, bien, que);
    }

    static void empezar(ServerLevel l) {
        p = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("7d0e4c1a-5b6f-4f0a-8c1d-00000000a0e6"), "[Vida]"));
        p.getInventory().clearContent();
        c = Cuerpo.de(p);
        c.leer(new Cuerpo().guardar(true));
        p.moveTo(CASA.getX() + 2.5, CASA.getY(), CASA.getZ() + 2.5, 0, 0);
        Evolucion.convertir(p, c);
        c.forma = Cuerpo.FORMAR;
        for (Materia m : Materia.TODAS)
            c.materias[m.ordinal()] = 400;
        c.masa = 50;
        for (BlockPos q : BlockPos.betweenClosed(CASA.offset(-16, 0, -16), CASA.offset(28, 8, 18)))
            if (!l.getBlockState(q).isAir())
                l.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos q : BlockPos.betweenClosed(CASA.offset(-16, -1, -16), CASA.offset(28, -1, 18)))
            l.setBlock(q, Blocks.GRASS_BLOCK.defaultBlockState(), 2);
        l.setBlockAndUpdate(CASA, EnjambreBlocks.NIDO.getDefaultState());
        nido = (NidoBlockEntity) l.getBlockEntity(CASA);
        nido.usar(p, false);
        nido.nivel = 2;
        nido.ajustes &= ~NidoBlockEntity.PUAS;
        reloj = 0;
    }

    private static ItemStack comprar(Edificio e) {
        p.getInventory().clearContent();
        nido.masa = 400;
        nido.pedir(p, c, NidoBlockEntity.COMPRAR, e.ordinal(), ItemStack.EMPTY);
        for (ItemStack s : p.getInventory().items)
            if (s.is(e.bloque().asItem()))
                return s.copy();
        return ItemStack.EMPTY;
    }

    private static UseOnContext en(ServerLevel l, ItemStack s, BlockPos q, Direction cara) {
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        return new UseOnContext(l, p, InteractionHand.MAIN_HAND, s, new BlockHitResult(q.getBottomCenter(), cara, q, false));
    }

    private static EdificioBlockEntity plantar(ServerLevel l, Edificio e, BlockPos q) {
        ItemStack s = comprar(e);
        if (!s.isEmpty())
            s.useOn(en(l, s, q, Direction.UP));
        if (!(l.getBlockEntity(q) instanceof EdificioBlockEntity b))
            return null;
        b.crecido = EdificioBlockEntity.CRECER - 10;
        return b;
    }

    private static boolean poner(ServerLevel l, ItemStack s, BlockPos q) {
        return s.getItem() instanceof BlockItem b && b.place(new BlockPlaceContext(en(l, s, q, Direction.UP))).consumesAction();
    }

    private static Husk bicho(ServerLevel l, Vec3 d) {
        return PruebaEnjambre.bicho(l, EntityType.HUSK, d);
    }

    private static int enCofre(ServerLevel l, BlockPos q) {
        return l.getBlockEntity(q) instanceof ChestBlockEntity k ? k.countItem(Items.COBBLESTONE) : -1;
    }

    private static int muros(ServerLevel l) {
        int n = 0;
        for (int i = 0; i < 20; i++)
            if (l.getBlockState(MUROS.offset(0, i / 10, -i % 10)).getBlock() instanceof MuroBlock)
                n++;
        return n;
    }

    private static int abiertas(ServerLevel l) {
        int n = 0;
        for (int i = 0; i < 4; i++) {
            BlockState st = l.getBlockState(PORTON.offset(i % 2, i / 2, 0));
            n += !(st.getBlock() instanceof PuertaBlock) ? -10 : st.getValue(PuertaBlock.ABIERTA) ? 1 : 0;
        }
        return n;
    }

    static void tick(ServerLevel l) {
        if (reloj < 0)
            return;
        reloj++;
        nido.getEnergyStorage().receiveEnergy(8_000, false);
        nido.getEnergyStorage().receiveEnergy(8_000, false);
        switch (reloj) {
            case 5 -> montar(l);
            case 60 -> {
                decir(l, estomago.listo() && estomago.unido() && hormiguero.unido() && tentaculo.unido() && escupidor.unido(), "el estómago, el hormiguero y las dos defensas crecen y se unen al nido");
                var t = nido.resumen();
                long[] donde = t.getLongArray("Sitios");
                decir(l, donde.length == 4 && t.getIntArray("Edificios").length == 4 && List.of(donde[0], donde[1], donde[2], donde[3]).contains(tentaculo.getBlockPos().asLong()) && t.getInt("Muros") == 24,
                        "el mapa sabe dónde está cada uno y cuántos muros hay (" + donde.length + ", " + t.getInt("Muros") + ")");
                // desde el nido se manda en los que están lejos
                boolean lejos = p.distanceToSqr(escupidor.getBlockPos().getCenter()) > 100 && escupidor.alcance(p);
                escupidor.parar();
                decir(l, lejos && escupidor.parado && escupidor.pega() != null, "desde el nido se puede parar uno que está lejos");
                comida(l);
                hormigas(l);
                malo = bicho(l, tentaculo.getBlockPos().getBottomCenter().add(0.5, 0, 5));
                masa = nido.masa;
            }
            case 130 -> {
                decir(l, !malo.isAlive() || malo.getHealth() < 10, "el tentáculo aplasta al que se acerca (" + malo.getHealth() + ")");
                malo.discard();
                tentaculo.parar();
                escupidor.parar();
                malo = bicho(l, escupidor.getBlockPos().getBottomCenter().add(3, 0, -5));
                mirarPorton(l, true);
            }
            case 150 -> {
                decir(l, abiertas(l) == 0, "la puerta viva no se abre a los monstruos (" + abiertas(l) + ")");
                mirarPorton(l, false);
            }
            case 165 -> {
                decir(l, abiertas(l) == 4, "pero a los tuyos se les abre entera (" + abiertas(l) + ")");
                cria.discard();
            }
            case 200 -> {
                decir(l, abiertas(l) == 0, "y luego se cierra sola (" + abiertas(l) + ")");
                decir(l, !malo.isAlive() || malo.getHealth() < 12, "el escupidor acierta desde lejos (" + malo.getHealth() + ")");
                malo.discard();
                escupidor.parar();
                romper(l);
            }
            case 205 -> decir(l, muros(l) < 19, "una bomba abre un agujero en el muro (" + muros(l) + " de 20)");
            case 320 -> {
                boolean enteros = true;
                for (int i = 0; i < 20; i++) {
                    BlockState st = l.getBlockState(MUROS.offset(0, i / 10, -i % 10));
                    enteros &= i == 19 || st.getBlock() instanceof MuroBlock && st.getValue(MuroBlock.BROTE) == 3;
                }
                decir(l, enteros && muros(l) == 19, "y el muro vuelve a crecer entero, menos el trozo que quitó su dueño (" + muros(l) + ")");
                boolean mias = true;
                for (int i = 0; i < 4; i++)
                    mias &= l.getBlockEntity(PORTON.offset(i % 2, i / 2, 0)) instanceof PuertaBlockEntity e && p.getUUID().equals(e.dueno);
                decir(l, mias && abiertas(l) == 0, "la puerta rota también vuelve, y sigue siendo tuya");
                digerido(l);
                malo = bicho(l, estomago.getBlockPos().getBottomCenter().add(0.9, 0, 0.3));
            }
            case 420 -> {
                decir(l, !malo.isAlive() || malo.getHealth() < 14, "el estómago muerde al que se le arrima (" + malo.getHealth() + ")");
                malo.discard();
                HormigueroBlockEntity.Ruta r = hormiguero.rutas.get(0);
                decir(l, enCofre(l, COFRE_B) >= 32, "las hormigas llevan la piedra de un cofre al otro (" + enCofre(l, COFRE_B) + ", camino de " + r.camino.length + ")");
                hormiguero.pedir(p, HormigueroBlockEntity.FILTRO, 0, new ItemStack(Items.DIAMOND));
            }
            case 560 -> {
                int lleva = hormiguero.hormigas.stream().mapToInt(h -> h.lleva.getCount()).sum();
                decir(l, enCofre(l, COFRE_A) + enCofre(l, COFRE_B) + lleva == 128 && hormiguero.rutas.get(0).estado == HormigueroBlockEntity.VACIO, "no se pierde ni una, y con el filtro solo llevan eso (" + enCofre(l, COFRE_A) + " + " + enCofre(l, COFRE_B) + " + " + lleva + ")");
                hormiguero.pedir(p, HormigueroBlockEntity.VUELTA, 0, ItemStack.EMPTY);
                hormiguero.pedir(p, HormigueroBlockEntity.FILTRO, 0, ItemStack.EMPTY);
                masa = enCofre(l, COFRE_A);
                // un muro en medio del camino: que den un rodeo
                long[] k = hormiguero.rutas.get(0).camino;
                // (no en la mitad: ahí está el manto que une el hormiguero con el nido)
                l.setBlockAndUpdate(BlockPos.of(k[k.length - 3]), Blocks.STONE.defaultBlockState());
                nido.masa = Math.max(nido.masa, 200);
                nido.ajustes |= NidoBlockEntity.PUAS;
                malo = bicho(l, CASA.offset(0, 0, -7).getBottomCenter());
            }
            case 800 -> {
                decir(l, enCofre(l, COFRE_A) > masa, "se les da la vuelta y, si les tapan el camino, lo rodean (" + (int) masa + " a " + enCofre(l, COFRE_A) + ")");
                decir(l, !malo.isAlive() || malo.getHealth() < 15, "el manto pincha a quien lo pisa (" + malo.getHealth() + ")");
                malo.discard();
                l.setBlockAndUpdate(COFRE_A, Blocks.AIR.defaultBlockState());
            }
            case 900 -> {
                decir(l, hormiguero.rutas.get(0).estado != HormigueroBlockEntity.ANDA, "y si falta el cofre, lo dicen (" + hormiguero.rutas.get(0).estado + ")");
                guardado(l);
                l.setBlockAndUpdate(CASA, Blocks.AIR.defaultBlockState());
                for (BlockPos q : BlockPos.betweenClosed(CASA.offset(-16, 0, -16), CASA.offset(28, 8, 18)))
                    if (!l.getBlockState(q).isAir())
                        l.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
                l.getEntitiesOfClass(ItemEntity.class, new AABB(CASA).inflate(40)).forEach(ItemEntity::discard);
                reloj = -1;
                PruebaEnjambre.acaba(l);
            }
            default -> {
            }
        }
    }

    private static void montar(ServerLevel l) {
        for (int i = 1; i <= 10; i++)
            for (Direction d : Direction.Plane.HORIZONTAL)
                Colonia.pon(l, CASA.relative(d, i));
        nido.colonia.revisar(l);
        estomago = (EstomagoBlockEntity) plantar(l, Edificio.ESTOMAGO, CASA.offset(9, 0, 0));
        hormiguero = (HormigueroBlockEntity) plantar(l, Edificio.HORMIGUERO, CASA.offset(-9, 0, 0));
        tentaculo = (TentaculoBlockEntity) plantar(l, Edificio.TENTACULO, CASA.offset(0, 0, 9));
        escupidor = (EscupidorBlockEntity) plantar(l, Edificio.ESCUPIDOR, CASA.offset(0, 0, -9));
        ItemStack s = comprar(Edificio.MURO), d;
        int n = s.getCount(), bien = 0;
        s.setCount(64);
        for (int i = 0; i < 20; i++)
            if (poner(l, s, MUROS.offset(0, i / 10, -i % 10)))
                bien++;
        decir(l, n == 16 && bien == 20 && nido.muros() == 20, "los muros vivos se compran de dieciséis en dieciséis y el nido se acuerda de ellos (" + n + ", " + bien + ", " + nido.muros() + ")");
        d = comprar(Edificio.PUERTA);
        for (int i = 0; i < 4; i++)
            poner(l, d, PORTON.offset(i % 2, i / 2, 0));
        decir(l, l.getBlockEntity(PORTON) instanceof PuertaBlockEntity e && e.todas().size() == 4 && nido.muros() == 24, "cuatro puertas vivas hacen una grande");
        p.getInventory().clearContent();
        nido.masa = 400;
    }

    private static void comida(ServerLevel l) {
        for (ItemStack s : List.of(new ItemStack(Items.COBBLESTONE, 32), new ItemStack(Items.ROTTEN_FLESH, 8), new ItemStack(Items.IRON_INGOT, 4), new ItemStack(Items.LAVA_BUCKET))) {
            ItemEntity x = new ItemEntity(l, estomago.getBlockPos().getX() + 2.5, CASA.getY() + 0.5, estomago.getBlockPos().getZ() + 1.5, s);
            x.setDeltaMovement(Vec3.ZERO);
            l.addFreshEntity(x);
        }
    }

    private static void digerido(ServerLevel l) {
        int[] g = estomago.saveWithoutMetadata(l.registryAccess()).getIntArray("Guardadas");
        // (la tierra que ha saltado con la bomba no cuenta: cae más lejos)
        int quedan = l.getEntitiesOfClass(ItemEntity.class, new AABB(estomago.getBlockPos()).inflate(5), e -> e.getItem().is(Items.COBBLESTONE) || e.getItem().is(Items.ROTTEN_FLESH) || e.getItem().is(Items.IRON_INGOT) || e.getItem().is(Items.LAVA_BUCKET)).size();
        decir(l, quedan == 0 && estomago.ahora().isEmpty(), "el estómago se traga todo lo que cae cerca (" + quedan + ", alrededor " + l.getEntitiesOfClass(ItemEntity.class, new AABB(estomago.getBlockPos()).inflate(5)).stream().map(e -> e.getItem().getItem() + "").toList() + ")");
        decir(l, g.length == Materia.TODAS.length && g[Materia.PIEDRA.ordinal()] >= 16 && g[Materia.HIERRO.ordinal()] >= 4, "y saca materias para su dueño (" + java.util.Arrays.toString(g) + ")");
        decir(l, nido.almacen.cuenta(Items.BUCKET) == 1, "el cubo vacío vuelve a la despensa (" + nido.almacen.cuenta(Items.BUCKET) + ")");
    }

    private static void hormigas(ServerLevel l) {
        for (BlockPos q : List.of(COFRE_A, COFRE_B))
            l.setBlockAndUpdate(q, Blocks.CHEST.defaultBlockState());
        ChestBlockEntity k = (ChestBlockEntity) l.getBlockEntity(COFRE_A);
        k.setItem(0, new ItemStack(Items.COBBLESTONE, 64));
        k.setItem(5, new ItemStack(Items.COBBLESTONE, 64));
        ItemStack f = new ItemStack(EnjambreItems.FEROMONA.get());
        f.onItemUseFirst(en(l, f, CASA.offset(-9, -1, 2), Direction.UP));
        boolean nada = !f.hasFoil();
        f.onItemUseFirst(en(l, f, COFRE_A, Direction.UP));
        f.onItemUseFirst(en(l, f, COFRE_B, Direction.UP));
        decir(l, nada && f.isEmpty() && hormiguero.rutas.size() == 1, "con la feromona se marca de dónde a dónde van las hormigas (" + hormiguero.rutas.size() + ")");
    }

    private static void mirarPorton(ServerLevel l, boolean enemigo) {
        Vec3 d = PORTON.getBottomCenter().add(0.5, 0, 1.5);
        if (enemigo) {
            cria = null;
            bicho(l, d).addTag("porton");
            return;
        }
        l.getEntitiesOfClass(Husk.class, new AABB(PORTON).inflate(6), h -> h.getTags().contains("porton")).forEach(Husk::discard);
        cria = new CriaEntity(EnjambreRegistro.CRIA.get(), l);
        cria.moveTo(d);
        cria.nace(p, c);
        cria.setNoAi(true);
        l.addFreshEntity(cria);
    }

    private static void romper(ServerLevel l) {
        nido.masa = 400;
        // el último lo quita su dueño: ese no tiene que volver
        p.moveTo(MUROS.getX() - 2.5, MUROS.getY(), MUROS.getZ() - 8.5, 0, 0);
        p.gameMode.destroyBlock(MUROS.offset(0, 1, -9));
        Vec3 b = MUROS.getCenter().add(-1, 0.5, -3);
        l.explode(null, b.x, b.y, b.z, 5, Level.ExplosionInteraction.TNT);
        for (int i = 0; i < 4; i++)
            l.setBlockAndUpdate(PORTON.offset(i % 2, i / 2, 0), Blocks.AIR.defaultBlockState());
    }

    private static void guardado(ServerLevel l) {
        List<String> mal = new ArrayList<>();
        HormigueroBlockEntity h = new HormigueroBlockEntity(EnjambreBlockEntities.HORMIGUERO.get(), hormiguero.getBlockPos(), hormiguero.getBlockState());
        h.loadWithComponents(hormiguero.saveWithoutMetadata(l.registryAccess()), l.registryAccess());
        if (h.rutas.size() != 1 || !h.rutas.get(0).de.equals(hormiguero.rutas.get(0).de))
            mal.add("hormiguero");
        NidoBlockEntity n = new NidoBlockEntity(EnjambreBlockEntities.NIDO.get(), CASA, EnjambreBlocks.NIDO.getDefaultState());
        n.loadWithComponents(nido.saveWithoutMetadata(l.registryAccess()), l.registryAccess());
        if (n.muros() != nido.muros() || n.muros() != 23)
            mal.add("muros " + n.muros());
        EstomagoBlockEntity e = new EstomagoBlockEntity(EnjambreBlockEntities.ESTOMAGO.get(), estomago.getBlockPos(), estomago.getBlockState());
        estomago.pedir(p, EstomagoBlockEntity.AJUSTE, EstomagoBlockEntity.TRAGA, ItemStack.EMPTY);
        e.loadWithComponents(estomago.saveWithoutMetadata(l.registryAccess()), l.registryAccess());
        if (e.ajuste(EstomagoBlockEntity.TRAGA) || !e.ajuste(EstomagoBlockEntity.MUERDE))
            mal.add("estómago");
        decir(l, mal.isEmpty(), "todo se guarda con el mundo " + mal);
    }
}
