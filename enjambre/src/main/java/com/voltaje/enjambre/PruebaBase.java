package com.voltaje.enjambre;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.authlib.GameProfile;
import com.voltaje.enjambre.base.Colonia;
import com.voltaje.enjambre.base.Edificio;
import com.voltaje.enjambre.base.EdificioBlockEntity;
import com.voltaje.enjambre.base.ExtractorBlockEntity;
import com.voltaje.enjambre.base.FabricaBlockEntity;
import com.voltaje.enjambre.base.ManantialBlockEntity;
import com.voltaje.enjambre.base.Mineral;
import com.voltaje.enjambre.base.Plan;
import com.voltaje.enjambre.base.Recetario;
import com.voltaje.enjambre.nido.NidoBlockEntity;
import com.voltaje.enjambre.ser.Cuerpo;
import com.voltaje.enjambre.ser.Evolucion;
import com.voltaje.enjambre.ser.Materia;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas de la base: el manto que se une, los edificios que crecen, el extractor, el manantial y la fábrica. Van a la vez que {@link PruebaColmena}, en otro sitio. */
final class PruebaBase {

    private static final BlockPos CASA = new BlockPos(2373, -60, 1326), VETA = CASA.offset(4, -2, 3);
    private static int reloj = -1;
    private static FakePlayer p;
    private static Cuerpo c;
    private static NidoBlockEntity nido;
    private static ExtractorBlockEntity extractor;
    private static ManantialBlockEntity manantial;
    private static FabricaBlockEntity fabrica;

    private PruebaBase() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        PruebaEnjambre.decir(l, bien, que);
    }

    private static Item de(String id) {
        return BuiltInRegistries.ITEM.get(ResourceLocation.parse(id));
    }

    private static int hay(Item i) {
        return nido.almacen.cuenta(i);
    }

    private static void mete(Item i, int n) {
        for (; n > 0; n -= 64)
            nido.almacen.mete(new ItemStack(i, Math.min(64, n)), false);
    }

    static void empezar(ServerLevel l) {
        p = FakePlayerFactory.get(l, new GameProfile(UUID.fromString("7d0e4c1a-5b6f-4f0a-8c1d-00000000a0e5"), "[Base]"));
        p.getInventory().clearContent();
        c = Cuerpo.de(p);
        c.leer(new Cuerpo().guardar(true));
        p.moveTo(CASA.getX() + 2.5, CASA.getY(), CASA.getZ() + 2.5, 0, 0);
        Evolucion.convertir(p, c);
        c.forma = Cuerpo.FORMAR;
        for (Materia m : Materia.TODAS)
            c.materias[m.ordinal()] = 200;
        c.masa = 50;
        for (BlockPos q : BlockPos.betweenClosed(CASA.offset(-12, 0, -12), CASA.offset(14, 6, 14)))
            if (!l.getBlockState(q).isAir())
                l.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
        for (BlockPos q : BlockPos.betweenClosed(CASA.offset(-12, -2, -12), CASA.offset(14, -1, 14)))
            l.setBlock(q, (q.getY() == -61 ? Blocks.GRASS_BLOCK : Blocks.DIRT).defaultBlockState(), 2);
        for (int i = 0; i < 3; i++)
            l.setBlock(VETA.offset(i, 0, 0), Blocks.IRON_ORE.defaultBlockState(), 2);
        l.setBlock(VETA.offset(0, 0, 2), Blocks.GOLD_ORE.defaultBlockState(), 2);
        l.setBlockAndUpdate(CASA, EnjambreBlocks.NIDO.getDefaultState());
        nido = (NidoBlockEntity) l.getBlockEntity(CASA);
        nido.usar(p, false);
        nido.nivel = 2;
        nido.masa = 400;
        reloj = 0;
    }

    private static UseOnContext en(ServerLevel l, ItemStack s, BlockPos q) {
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        return new UseOnContext(l, p, InteractionHand.MAIN_HAND, s, new BlockHitResult(q.getBottomCenter(), Direction.UP, q, false));
    }

    /** Lo compra en el nido y lo planta ahí. */
    private static EdificioBlockEntity plantar(ServerLevel l, Edificio e, BlockPos q) {
        p.getInventory().clearContent();
        nido.pedir(p, c, NidoBlockEntity.COMPRAR, e.ordinal(), ItemStack.EMPTY);
        for (ItemStack s : p.getInventory().items)
            if (s.is(e.bloque().asItem())) {
                s.useOn(en(l, s, q));
                break;
            }
        return l.getBlockEntity(q) instanceof EdificioBlockEntity b ? b : null;
    }

    static void tick(ServerLevel l) {
        if (reloj < 0)
            return;
        reloj++;
        for (int i = 0; i < 4; i++)
            nido.getEnergyStorage().receiveEnergy(8_000, false);
        switch (reloj) {
            case 110 -> manto(l);
            case 114 -> edificios(l);
            case 190 -> {
                decir(l, extractor.listo() && extractor.unido() && extractor.camino.length == 9 && manantial.unido() && fabrica.unido(), "los edificios crecen y se unen al nido por el manto (" + extractor.camino.length + ")");
                decir(l, nido.colonia.edificios.size() == 3, "y el nido los conoce a los tres (" + nido.colonia.edificios.size() + ")");
                encargos(l);
            }
            case 420 -> {
                boolean roca = true;
                for (int i = 0; i < 3; i++)
                    roca &= l.getBlockState(VETA.offset(i, 0, 0)).is(Blocks.STONE);
                decir(l, roca && l.getBlockState(VETA.offset(0, 0, 2)).is(Blocks.GOLD_ORE), "el extractor se lleva el hierro, deja roca y no toca el oro");
                decir(l, hay(Items.IRON_INGOT) + nido.entra.getStackInSlot(0).getCount() + nido.sale.getStackInSlot(0).getCount() > 0, "y el hierro acaba en el nido, refinado (" + hay(Items.IRON_INGOT) + ")");
                extractor.pedir(p, ExtractorBlockEntity.MINERAL, Mineral.DIAMANTE.ordinal(), ItemStack.EMPTY);
                liquido(l);
            }
            case 560 -> {
                decir(l, extractor.honda && extractor.trabaja && extractor.tarda() > 300, "si no hay vetas, tira de lo hondo, más despacio (" + extractor.tarda() + ")");
                extractor.avance = extractor.tarda() - 2;
                fabricado(l);
            }
            case 570 -> {
                int d = hay(Items.DIAMOND);
                for (int i = 0; i < NidoBlockEntity.HUECOS; i++)
                    d += nido.entra.getStackInSlot(i).is(Items.DIAMOND) || nido.sale.getStackInSlot(i).is(Items.DIAMOND) ? 1 : 0;
                decir(l, d >= 1, "y saca diamantes (" + d + ")");
            }
            case 760 -> {
                decir(l, hay(Items.TORCH) >= 16, "mantiene las antorchas que se le piden (" + hay(Items.TORCH) + ")");
                nido.almacen.saca(s -> s.is(Items.TORCH), 12, false);
            }
            case 900 -> {
                decir(l, hay(Items.TORCH) >= 16, "y si se gastan, hace más (" + hay(Items.TORCH) + ")");
                despensa(l);
                l.setBlockAndUpdate(CASA.offset(-3, 0, 0), Blocks.AIR.defaultBlockState());
                nido.ajustes &= ~NidoBlockEntity.CRECE;
                for (int z = -6; z <= 6; z++)
                    for (int x = -5; x <= -2; x++)
                        if (l.getBlockState(CASA.offset(x, 0, z)).is(EnjambreBlocks.MANTO.get()))
                            l.setBlockAndUpdate(CASA.offset(x, 0, z), Blocks.AIR.defaultBlockState());
            }
            case 970 -> {
                decir(l, !fabrica.unido() && extractor.unido(), "si se corta el manto, el edificio se queda suelto");
                l.setBlockAndUpdate(CASA, Blocks.AIR.defaultBlockState());
            }
            case 1030 -> {
                decir(l, !extractor.unido() && !extractor.trabaja, "y sin nido, todos paran");
                for (BlockPos q : BlockPos.betweenClosed(CASA.offset(-12, 0, -12), CASA.offset(14, 2, 14)))
                    if (!l.getBlockState(q).isAir())
                        l.setBlock(q, Blocks.AIR.defaultBlockState(), 2);
                reloj = -1;
                PruebaEnjambre.acaba(l);
            }
            default -> {
            }
        }
    }

    private static void manto(ServerLevel l) {
        int n = nido.colonia.baldosas();
        decir(l, n >= 6, "el manto se extiende solo desde el nido (" + n + ")");
        ItemStack s = Edificio.EXTRACTOR.pila();
        s.useOn(en(l, s, CASA.offset(11, -1, 11)));
        decir(l, !(l.getBlockEntity(CASA.offset(11, 0, 11)) instanceof EdificioBlockEntity), "fuera del manto no se puede plantar");
        for (int i = 1; i <= 8; i++) {
            Colonia.pon(l, CASA.offset(i, 0, 0));
            Colonia.pon(l, CASA.offset(0, 0, i));
            Colonia.pon(l, CASA.offset(-i, 0, 0));
        }
        nido.colonia.revisar(l);
        int antes = nido.colonia.baldosas();
        ItemStack k = new ItemStack(EnjambreItems.NANITES.get(), 3);
        k.useOn(en(l, k, CASA.offset(8, 0, 0)));
        nido.colonia.revisar(l);
        decir(l, nido.colonia.baldosas() > antes + 5 && k.getCount() == 2 && nido.colonia.tiene(CASA.offset(10, 0, 0)), "con nanites se alarga (" + antes + " a " + nido.colonia.baldosas() + ")");
    }

    private static void edificios(ServerLevel l) {
        float masa = nido.masa;
        int hierro = c.tiene(Materia.HIERRO);
        extractor = plantar(l, Edificio.EXTRACTOR, CASA.offset(8, 0, 0)) instanceof ExtractorBlockEntity e ? e : null;
        decir(l, extractor != null && nido.masa < masa - 50 && c.tiene(Materia.HIERRO) < hierro, "el extractor se compra en el nido y se planta en el manto (" + masa + " a " + nido.masa + ")");
        manantial = (ManantialBlockEntity) plantar(l, Edificio.MANANTIAL, CASA.offset(0, 0, 7));
        nido.masa = 400;
        fabrica = (FabricaBlockEntity) plantar(l, Edificio.FABRICA, CASA.offset(-8, 0, 0));
        decir(l, manantial != null && fabrica != null, "y el manantial y la fábrica, igual");
        p.getInventory().clearContent();
        extractor.crecido = manantial.crecido = fabrica.crecido = EdificioBlockEntity.CRECER - 10;
        extractor.pedir(p, ExtractorBlockEntity.MINERAL, Mineral.HIERRO.ordinal(), ItemStack.EMPTY);
        manantial.pedir(p, ManantialBlockEntity.LIQUIDO, ManantialBlockEntity.Liquido.LAVA.ordinal(), ItemStack.EMPTY);
        l.setBlockAndUpdate(CASA.offset(0, 0, 8), BuiltInRegistries.BLOCK.get(ResourceLocation.parse("create:fluid_tank")).defaultBlockState());
    }

    private static void encargos(ServerLevel l) {
        mete(Items.OAK_LOG, 8);
        mete(Items.ANDESITE, 8);
        mete(Items.IRON_INGOT, 6);
        mete(Items.COAL, 12);
        decir(l, fabrica.encargar(de("create:cogwheel"), 8, false) && fabrica.encargar(Items.BEACON, 1, false) && fabrica.encargar(Items.TORCH, 16, true) && !fabrica.encargar(Items.BEDROCK, 1, false), "la fábrica apunta los encargos, y la piedra base no");
        Recetario r = Recetario.de(l);
        decir(l, r.cuantas() > 1_500, "se sabe un montón de recetas (" + r.cuantas() + ")");
        // un mecanismo de precisión desde lo que da la mina
        Map<Item, Integer> hay = new HashMap<>();
        hay.put(Items.RAW_GOLD, 8);
        hay.put(Items.RAW_IRON, 16);
        hay.put(Items.ANDESITE, 32);
        hay.put(Items.OAK_LOG, 32);
        Plan q = Plan.para(r, hay, Set.of(), de("create:precision_mechanism"), 1);
        String que = "";
        for (Plan.Paso s : q.pasos)
            que += s.veces() + " " + BuiltInRegistries.ITEM.getKey(s.receta().sale().getItem()).getPath() + ", ";
        decir(l, q.sale && q.pasos.size() >= 8, "sabe llegar al mecanismo de precisión desde la mina: " + que.substring(0, Math.min(150, que.length())) + q.falta.size());
        q = Plan.para(r, Map.of(), Set.of(), Items.DIAMOND_PICKAXE, 1);
        decir(l, !q.sale && q.falta.getOrDefault(Items.DIAMOND, 0) == 3, "y si falta algo, dice qué (" + q.falta + ")");
    }

    private static void liquido(ServerLevel l) {
        var h = l.getCapability(Capabilities.FluidHandler.BLOCK, CASA.offset(0, 0, 8), Direction.NORTH);
        decir(l, h != null && h.getFluidInTank(0).is(Fluids.LAVA) && h.getFluidInTank(0).getAmount() > 1_000, "el manantial llena de lava el tanque de al lado (" + (h == null ? -1 : h.getFluidInTank(0).getAmount()) + ")");
        mete(Items.FLINT, 4);
        mete(Items.GRAVEL, 4);
        nido.almacen.saca(s -> s.is(Items.ANDESITE), 99, false);
        fabrica.encargar(Items.ANDESITE, 2, false);
    }

    private static void fabricado(ServerLevel l) {
        decir(l, hay(de("create:cogwheel")) >= 8, "hace ocho engranajes desde troncos, andesita y hierro (" + hay(de("create:cogwheel")) + ")");
        decir(l, hay(Items.ANDESITE) >= 2, "y andesita con la lava del manantial (" + hay(Items.ANDESITE) + ")");
        boolean falta = false;
        String dice = "";
        for (FabricaBlockEntity.Encargo e : fabrica.encargos) {
            dice += " " + e.que + " " + e.estado;
            if (e.que == Items.BEACON)
                falta = e.estado == FabricaBlockEntity.FALTA && e.falta.stream().anyMatch(s -> s.is(Items.NETHER_STAR));
        }
        decir(l, falta, "el faro se queda esperando la estrella que falta (" + dice + ")");
    }

    private static void despensa(ServerLevel l) {
        int n = nido.almacen.total(), t = nido.almacen.tipos();
        NidoBlockEntity otro = new NidoBlockEntity(EnjambreBlockEntities.NIDO.get(), CASA, EnjambreBlocks.NIDO.getDefaultState());
        otro.loadWithComponents(nido.saveWithoutMetadata(l.registryAccess()), l.registryAccess());
        decir(l, n > 0 && otro.almacen.total() == n && otro.almacen.tipos() == t, "la despensa se guarda entera (" + n + " de " + t + ")");
        mete(Items.EMERALD, 5);
        int sacadas = 0;
        for (int i = 0; i < nido.tubos.getSlots(); i++)
            if (nido.tubos.getStackInSlot(i).is(Items.EMERALD))
                sacadas = nido.tubos.extractItem(i, 64, true).getCount();
        nido.ajustes &= ~NidoBlockEntity.ABIERTO;
        boolean cierra = true;
        for (int i = 0; i < nido.tubos.getSlots(); i++)
            cierra &= !nido.tubos.getStackInSlot(i).is(Items.EMERALD);
        nido.ajustes |= NidoBlockEntity.ABIERTO;
        decir(l, sacadas == 5 && cierra, "los tubos sacan de la despensa si se les deja (" + sacadas + ")");
        p.getInventory().clearContent();
        nido.pedir(p, c, NidoBlockEntity.TOMAR, 3, new ItemStack(Items.EMERALD));
        p.getInventory().setItem(20, new ItemStack(Items.DIRT, 30));
        nido.pedir(p, c, NidoBlockEntity.GUARDAR, 20, ItemStack.EMPTY);
        decir(l, p.getInventory().countItem(Items.EMERALD) == 3 && hay(Items.EMERALD) == 2 && hay(Items.DIRT) == 30, "se coge y se guarda a mano");
    }
}
