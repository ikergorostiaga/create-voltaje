package com.voltaje.cocina;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import com.voltaje.cocina.carta.Corte;
import com.voltaje.cocina.carta.Ing;
import com.voltaje.cocina.carta.Plato;
import com.voltaje.cocina.carta.PlatoItem;
import com.voltaje.cocina.carta.Puesto;
import com.voltaje.cocina.carta.Receta;
import com.voltaje.cocina.efecto.ComidaLoca;
import com.voltaje.cocina.efecto.Efectos;
import com.voltaje.cocina.fogon.EncimeraBlockEntity;
import com.voltaje.cocina.fogon.FuegoBlockEntity;
import com.voltaje.cocina.robot.CamareroEntity;
import com.voltaje.cocina.robot.ChefBlockEntity;
import com.voltaje.cocina.robot.PaseBlockEntity;
import com.voltaje.cocina.sala.CajaBlockEntity;
import com.voltaje.cocina.sala.ClienteEntity;
import com.voltaje.cocina.sala.PantallaBlockEntity;
import com.voltaje.cocina.sala.SillaBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.entity.monster.Husk;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas de la cocina: cortar, cocinar y quemar, los efectos de los platos, y el restaurante entero con los dos robots. */
final class PruebaCocina {

    private static final int Y = -60;
    private static final BlockPos TABLA = new BlockPos(2210, Y, 1100), SARTEN = TABLA.east(2), OLLA = TABLA.east(4), FREIDORA = TABLA.east(6), HORNO = TABLA.east(8), SOLA = TABLA.east(10);
    /** El restaurante de los robots, y otro más allá para el crítico. */
    private static final BlockPos CAJA = new BlockPos(2230, Y, 1140), PASE = CAJA.offset(-6, 0, 4), CHEF = PASE.west(2), OTRA = new BlockPos(2300, Y, 1140);
    private static final BlockPos LOCOS = new BlockPos(2210, Y, 1170);
    private static Villager gigante, enano, trepa;
    private static Husk quemado, helado, tocado;
    private static Husk[] fila = new Husk[3];
    private static ClienteEntity pide, critico;
    private static CamareroEntity robot;
    private static boolean piensa, pidio, enPase, servido, pagado, limpio, sentado, pantalla, criticoPide, cae;
    private static double alto;
    private static int hielo;
    private static boolean tieso;

    private PruebaCocina() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static <T extends BlockEntity> T poner(ServerLevel l, BlockPos p, BlockState st, Class<T> c) {
        l.setBlockAndUpdate(p, st);
        T be = c.cast(l.getBlockEntity(p));
        if (be instanceof AparatoBlockEntity a)
            a.llenar();
        return be;
    }

    private static <T extends BlockEntity> T en(ServerLevel l, BlockPos p, Class<T> c) {
        BlockEntity be = l.getBlockEntity(p);
        return c.isInstance(be) ? c.cast(be) : null;
    }

    private static <T extends Mob> T bicho(ServerLevel l, EntityType<T> t, Vec3 p, boolean quieto) {
        T v = t.create(l);
        v.moveTo(p);
        v.setPersistenceRequired();
        v.setNoAi(quieto);
        v.addTag("luna");
        v.addTag("feria");
        l.addFreshEntity(v);
        return v;
    }

    /** Clic del jugador de mentira en un bloque, con eso en la mano. */
    private static void clic(ServerLevel l, FakePlayer p, BlockPos donde, ItemStack con) {
        p.setItemInHand(InteractionHand.MAIN_HAND, con);
        BlockHitResult h = new BlockHitResult(donde.getCenter().add(0, 0.5, 0), Direction.UP, donde, false);
        BlockState st = l.getBlockState(donde);
        if (con.isEmpty())
            st.useWithoutItem(l, p, h);
        else
            st.useItemOn(con, l, p, InteractionHand.MAIN_HAND, h);
    }

    private static ItemStack cosa(String id) {
        return new Ing(id).muestra();
    }

    private static BlockState norte(BlockState st) {
        return st.setValue(AparatoBlock.FRENTE, Direction.NORTH);
    }

    static int preparar(ServerLevel l) {
        piensa = pidio = enPase = servido = pagado = limpio = sentado = pantalla = criticoPide = cae = tieso = false;
        alto = hielo = 0;
        // las recetas: que exista todo y que no haya dos iguales en el mismo sitio
        List<String> mal = new ArrayList<>();
        Set<String> vistas = new HashSet<>();
        for (Receta r : Receta.TODAS) {
            for (Ing i : r.lleva())
                if (i.muestra().isEmpty() || i.muestra().is(Items.BARRIER))
                    mal.add(r.id() + ": " + i.id());
            if (r.salida(3).isEmpty() || !vistas.add(r.puesto() + r.lleva().stream().map(Ing::id).sorted().toList().toString()))
                mal.add(r.id());
        }
        for (Corte c : Corte.TODOS)
            if (c.entra().muestra().isEmpty() || c.salida().isEmpty())
                mal.add("corte de " + c.entra().id());
        decir(l, mal.isEmpty(), "las " + Receta.TODAS.size() + " recetas y los " + Corte.TODOS.size() + " cortes están completos " + mal);
        // la encimera
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        p.getInventory().clearContent();
        p.setPos(TABLA.getCenter().add(0, 0, -2));
        EncimeraBlockEntity e = poner(l, TABLA, CocinaBlocks.ENCIMERA.getDefaultState(), EncimeraBlockEntity.class);
        clic(l, p, TABLA, new ItemStack(CocinaItems.TOMATE.get()));
        ItemStack cuchillo = CocinaItems.CUCHILLO.asStack();
        for (int i = 0; i < 3; i++)
            clic(l, p, TABLA, cuchillo);
        decir(l, e.encima.isEmpty() && p.getInventory().countItem(CocinaItems.RODAJAS.get()) == 2, "tres golpes de cuchillo cortan el tomate en dos (" + p.getInventory().countItem(CocinaItems.RODAJAS.get()) + ")");
        for (Ing i : Plato.ENSALADA.lleva)
            clic(l, p, TABLA, i.muestra());
        boolean monta = e.receta() != null;
        clic(l, p, TABLA, new ItemStack(CocinaItems.PLATO.get()));
        ItemStack ens = buscar(p, Plato.ENSALADA);
        decir(l, monta && PlatoItem.estrellas(ens) == 3 && e.encima.isEmpty(), "se monta la ensalada y sale con tres estrellas");
        clic(l, p, TABLA, cosa("arroz"));
        clic(l, p, TABLA, cosa("minecraft:sugar"));
        decir(l, e.encima.size() == 1, "no deja echar lo que no pega (" + e.encima.size() + ")");
        clic(l, p, TABLA, ItemStack.EMPTY);
        decir(l, e.encima.isEmpty(), "con la mano vacía se recoge");
        // los fogones
        FuegoBlockEntity s = poner(l, SARTEN, norte(CocinaBlocks.COCINA.getDefaultState()), FuegoBlockEntity.class), o = poner(l, OLLA, norte(CocinaBlocks.COCINA.getDefaultState()), FuegoBlockEntity.class);
        poner(l, FREIDORA, norte(CocinaBlocks.FREIDORA.getDefaultState()), FuegoBlockEntity.class);
        poner(l, HORNO, norte(CocinaBlocks.HORNO.getDefaultState()), FuegoBlockEntity.class);
        clic(l, p, SARTEN, cosa("minecraft:egg"));
        decir(l, s.dentro.isEmpty(), "sin sartén no se puede cocinar");
        clic(l, p, SARTEN, CocinaItems.SARTEN.asStack());
        clic(l, p, OLLA, CocinaItems.OLLA.asStack());
        decir(l, s.puesto() == Puesto.SARTEN && o.puesto() == Puesto.OLLA, "la cocina lleva una sartén y la otra una olla");
        for (Ing i : Plato.TORTILLA.lleva)
            clic(l, p, SARTEN, i.muestra());
        p.getInventory().clearContent();
        clic(l, p, OLLA, new ItemStack(Items.MILK_BUCKET));
        for (Ing i : Plato.PATATAS.lleva)
            clic(l, p, FREIDORA, i.muestra());
        for (Ing i : Plato.MACARONS.lleva)
            clic(l, p, HORNO, i.muestra());
        decir(l, s.receta != null && s.receta.plato() == Plato.TORTILLA && o.receta != null && o.receta.id().equals("queso"), "al echar el último ingrediente empieza sola");
        decir(l, !l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(OLLA).inflate(2), x -> x.getItem().is(Items.BUCKET)).isEmpty(), "devuelve el cubo de la leche");
        l.setBlockAndUpdate(SOLA, norte(CocinaBlocks.FREIDORA.getDefaultState()));
        for (Ing i : Plato.PATATAS.lleva)
            clic(l, p, SOLA, i.muestra());
        p.getInventory().clearContent();
        restaurante(l, CAJA, true);
        restaurante(l, OTRA, false);
        return 1;
    }

    private static ItemStack buscar(FakePlayer p, Plato que) {
        for (ItemStack s : p.getInventory().items)
            if (s.getItem() instanceof PlatoItem i && i.plato == que)
                return s;
        return ItemStack.EMPTY;
    }

    private static void restaurante(ServerLevel l, BlockPos caja, boolean robots) {
        CajaBlockEntity c = poner(l, caja, norte(CocinaBlocks.CAJA.getDefaultState()), CajaBlockEntity.class);
        for (int i = 0; i < 2; i++) {
            BlockPos m = caja.offset(4, 0, 2 + i * 4);
            l.setBlockAndUpdate(m, CocinaBlocks.MESA.getDefaultState());
            for (Direction d : new Direction[] { Direction.EAST, Direction.WEST })
                l.setBlockAndUpdate(m.relative(d), CocinaBlocks.SILLA.getDefaultState().setValue(SillaBlock.MIRA, d.getOpposite()));
        }
        for (Plato p : Plato.TODOS)
            if (c.enCarta(p) != (robots ? p == Plato.HAMBURGUESA : p == Plato.PAELLA))
                c.ajustar(null, CajaBlockEntity.CARTA, p.ordinal());
        c.ajustar(null, CajaBlockEntity.ABRIR, 1);
        if (!robots)
            return;
        poner(l, PASE, norte(CocinaBlocks.PASE.getDefaultState()), PaseBlockEntity.class);
        ChefBlockEntity chef = poner(l, CHEF, norte(CocinaBlocks.CHEF.getDefaultState()), ChefBlockEntity.class);
        chef.ajustar(null, ChefBlockEntity.MODO, ChefBlockEntity.PEDIDOS);
        ChestBlockEntity cofre = poner(l, CHEF.west(), Blocks.CHEST.defaultBlockState(), ChestBlockEntity.class);
        // enteros: que los corte y los cocine él
        ItemStack[] hay = { new ItemStack(Items.BREAD, 3), new ItemStack(Items.BEEF, 3), new ItemStack(Items.MILK_BUCKET), cosa("lechuga").copyWithCount(4), cosa("tomate").copyWithCount(4), CocinaItems.PLATO.asStack(4) };
        for (int i = 0; i < hay.length; i++)
            cofre.setItem(i, hay[i]);
        l.setBlockAndUpdate(CHEF.offset(0, 1, 1), Blocks.STONE.defaultBlockState());
        l.setBlockAndUpdate(CHEF.offset(0, 1, 0), CocinaBlocks.PANTALLA.getDefaultState());
        robot = CocinaRegistro.CAMARERO.get().create(l);
        robot.moveTo(PASE.getX() + 0.5, Y, PASE.getZ() - 1.5);
        robot.cargar(40_000);
        robot.addTag("luna");
        robot.addTag("feria");
        l.addFreshEntity(robot);
    }

    /** A cada tick mira cómo va el restaurante: los clientes y los robots van a lo suyo. */
    static int seguir(ServerLevel l) {
        CajaBlockEntity c = en(l, CAJA, CajaBlockEntity.class), o = en(l, OTRA, CajaBlockEntity.class);
        PaseBlockEntity pase = en(l, PASE, PaseBlockEntity.class);
        if (c == null || o == null || pase == null)
            return 0;
        if (pide == null && c.sitios() > 0 && c.abierta()) {
            pide = c.traer(l, c.losSitios().get(0), false);
            if (pide != null) {
                pide.addTag("luna");
                pide.addTag("feria");
            }
        }
        if (critico == null && o.sitios() > 0 && o.abierta()) {
            critico = o.traer(l, o.losSitios().get(0), true);
            if (critico != null) {
                critico.addTag("luna");
                critico.addTag("feria");
            }
        }
        if (pide != null) {
            sentado |= pide.isPassenger();
            piensa |= pide.globo() == ClienteEntity.PENSANDO;
            pidio |= pide.esperando() && pide.pedido() == Plato.HAMBURGUESA;
            for (ItemStack s : pase.platos)
                enPase |= s.getItem() instanceof PlatoItem i && i.plato == Plato.HAMBURGUESA;
            servido |= pide.comiendo();
            pagado |= c.caja() > 0;
            limpio |= pase.limpios > 0;
            PantallaBlockEntity t = en(l, CHEF.above(), PantallaBlockEntity.class);
            pantalla |= t != null && t.caja() == c && !c.pedidos().isEmpty();
        }
        if (critico != null && critico.esperando() && !criticoPide) {
            criticoPide = true;
            critico.servir(critico.pedido().hecho(3), FakePlayerFactory.getMinecraft(l));
        }
        if (o != null && o.criticos() > 0 && !cae)
            cae = !l.getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class, new AABB(OTRA).inflate(4), x -> x.getItem().is(CocinaBlocks.ESTRELLA.get().asItem())).isEmpty();
        if (trepa != null) {
            trepa.setDeltaMovement(0, trepa.getDeltaMovement().y, 0.12);
            alto = Math.max(alto, trepa.getY() - Y);
            int n = 0;
            for (BlockPos q : BlockPos.betweenClosed(LOCOS.offset(22, -1, -2), LOCOS.offset(26, -1, 2)))
                if (l.getBlockState(q).is(Blocks.FROSTED_ICE))
                    n++;
            hielo = Math.max(hielo, n);
            tieso |= helado.hasEffect(MobEffects.MOVEMENT_SLOWDOWN) || helado.getTicksFrozen() > 0;
        }
        return 1;
    }

    /** Lo que hacen los platos al comerlos. */
    static int platos(ServerLevel l) {
        gigante = bicho(l, EntityType.VILLAGER, LOCOS.getBottomCenter(), true);
        enano = bicho(l, EntityType.VILLAGER, LOCOS.offset(6, 0, 0).getBottomCenter(), true);
        Plato.HAMBURGUESA.hecho(3).getItem().finishUsingItem(Plato.HAMBURGUESA.hecho(3), l, gigante);
        Plato.MACARONS.hecho(3).getItem().finishUsingItem(Plato.MACARONS.hecho(3), l, enano);
        // el pulpo: contra una pared
        for (int i = 0; i < 6; i++)
            for (Direction d : Direction.Plane.HORIZONTAL)          // metido en un hueco, para que no se vaya de paseo
                l.setBlockAndUpdate(LOCOS.offset(12, i, 1).relative(d), Blocks.STONE.defaultBlockState());
        trepa = bicho(l, EntityType.VILLAGER, LOCOS.offset(12, 0, 1).getBottomCenter(), false);
        trepa.addEffect(new MobEffectInstance(Efectos.TREPA, 400));
        // el curry: el que lo tiene mira al sur, y a cinco bloques hay otro
        Husk fuego = bicho(l, EntityType.HUSK, LOCOS.offset(18, 0, 0).getBottomCenter(), true);
        fuego.addEffect(new MobEffectInstance(Efectos.ALIENTO, 200));
        fuego.setYRot(0);
        fuego.setYHeadRot(0);
        quemado = bicho(l, EntityType.HUSK, LOCOS.offset(18, 0, 4).getBottomCenter(), true);
        // el helado: agua alrededor
        for (BlockPos q : BlockPos.betweenClosed(LOCOS.offset(22, -1, -2), LOCOS.offset(26, -1, 2)))
            l.setBlockAndUpdate(q, Blocks.WATER.defaultBlockState());
        l.setBlockAndUpdate(LOCOS.offset(24, -1, 0), Blocks.STONE.defaultBlockState());
        Villager polo = bicho(l, EntityType.VILLAGER, LOCOS.offset(24, 0, 0).getBottomCenter(), false);
        polo.addEffect(new MobEffectInstance(Efectos.HELADOR, 400));
        helado = bicho(l, EntityType.HUSK, LOCOS.offset(24, 0, -4).getBottomCenter(), true);
        // la tarta: un golpe y el rayo salta por la fila
        Husk rayo = bicho(l, EntityType.HUSK, LOCOS.offset(30, 0, 0).getBottomCenter(), true);
        rayo.addEffect(new MobEffectInstance(Efectos.ELECTRICO, 400));
        for (int i = 0; i < 3; i++)
            fila[i] = bicho(l, EntityType.HUSK, LOCOS.offset(30, 0, 2 + i * 3).getBottomCenter(), true);
        tocado = fila[0];
        tocado.hurt(l.damageSources().mobAttack(rayo), 2);
        decir(l, fila[1].getHealth() < fila[1].getMaxHealth() && fila[2].getHealth() < fila[2].getMaxHealth(), "el rayo de la tarta salta de uno a otro (" + fila[1].getHealth() + ", " + fila[2].getHealth() + ")");
        // el cocido, por el camino del jugador
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        p.setPos(LOCOS.offset(36, 4, 0).getCenter());
        p.setOnGround(false);
        p.addEffect(new MobEffectInstance(Efectos.GASES, 200));
        Pig cerdo = bicho(l, EntityType.PIG, LOCOS.offset(36, 4, 1).getBottomCenter(), true);
        ComidaLoca.gas(p);
        decir(l, cerdo.hasEffect(MobEffects.CONFUSION), "los gases del cocido marean a los de al lado");
        p.removeAllEffects();
        // la sartén
        Husk cabeza = bicho(l, EntityType.HUSK, LOCOS.offset(42, 0, 0).getBottomCenter(), true);
        CocinaItems.SARTEN.get().hurtEnemy(CocinaItems.SARTEN.asStack(), cabeza, p);
        decir(l, cabeza.hasEffect(MobEffects.MOVEMENT_SLOWDOWN), "un sartenazo atonta");
        return 1;
    }

    static int mirar(ServerLevel l) {
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        p.getInventory().clearContent();
        p.setPos(TABLA.getCenter().add(0, 0, -2));
        FuegoBlockEntity s = en(l, SARTEN, FuegoBlockEntity.class), o = en(l, OLLA, FuegoBlockEntity.class), f = en(l, FREIDORA, FuegoBlockEntity.class), h = en(l, HORNO, FuegoBlockEntity.class), sola = en(l, SOLA, FuegoBlockEntity.class);
        decir(l, s.hecho() && !s.quemado(), "la tortilla está hecha (" + s.avance + ")");
        int n = s.estrellas();
        clic(l, p, SARTEN, new ItemStack(CocinaItems.PLATO.get()));
        ItemStack t = buscar(p, Plato.TORTILLA);
        decir(l, !t.isEmpty() && PlatoItem.estrellas(t) == n && s.receta == null, "se sirve en el plato, con " + n + " estrellas");
        clic(l, p, OLLA, ItemStack.EMPTY);
        decir(l, p.getInventory().countItem(CocinaItems.QUESO.get()) == 2, "de un cubo de leche salen dos quesos");
        decir(l, f.estrellas() < 3 || f.quemado(), "las patatas se van pasando (" + f.avance + ")");
        decir(l, h.hecho(), "los macarons están hechos");
        decir(l, sola.avance == 0 && sola.receta != null, "sin energía no cocina");
        decir(l, gigante.getScale() > 1.7f && gigante.getAttributeValue(Attributes.STEP_HEIGHT) > 0.9, "la hamburguesa te hace gigante (" + gigante.getScale() + ")");
        decir(l, enano.getScale() < 0.6f, "los macarons encogen (" + enano.getScale() + ")");
        decir(l, quemado.getHealth() < quemado.getMaxHealth(), "el aliento del curry quema (" + quemado.getHealth() + ")");
        decir(l, hielo > 5, "el helado congela el agua (" + hielo + ")");
        decir(l, tieso, "y deja tiesos a los monstruos");
        return 1;
    }

    static int fin(ServerLevel l) {
        CajaBlockEntity c = en(l, CAJA, CajaBlockEntity.class), o = en(l, OTRA, CajaBlockEntity.class);
        ChefBlockEntity chef = en(l, CHEF, ChefBlockEntity.class);
        FuegoBlockEntity f = en(l, FREIDORA, FuegoBlockEntity.class);
        decir(l, c.sitios() == 4 && c.mesas() == 2, "la caja cuenta 2 mesas y 4 sillas (" + c.mesas() + ", " + c.sitios() + ")");
        decir(l, sentado && piensa, "el cliente llega y se sienta (" + (pide == null ? "no vino" : pide.blockPosition().toShortString()) + ")");
        decir(l, pidio, "pide de la carta");
        decir(l, pantalla, "la pantalla de la cocina encuentra la caja y sus pedidos");
        decir(l, enPase, "el robot cocinero corta, cocina y deja el plato en el pase (" + chef.falta() + ")");
        decir(l, servido, "el robot camarero lo lleva a la mesa");
        decir(l, pagado, "el cliente come y paga (" + c.caja() + ")");
        decir(l, limpio, "el robot recoge el plato vacío");
        decir(l, criticoPide && o.criticos() == 1, "el crítico da una Estrella Voltaje (" + o.criticos() + ")");
        decir(l, cae, "la estrella sale encima de la caja");
        decir(l, alto > 2.5, "con el pulpo se trepa por la pared (" + String.format("%.1f", alto) + ")");
        decir(l, f.quemado(), "lo olvidado se quema");
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        p.getInventory().clearContent();
        clic(l, p, FREIDORA, ItemStack.EMPTY);
        decir(l, p.getInventory().countItem(CocinaItems.QUEMADO.get()) == 1 && f.receta == null, "y sale comida quemada");
        p.getInventory().clearContent();
        int e0 = c.caja();
        c.ajustar(p, CajaBlockEntity.RECOGER, 0);
        decir(l, e0 > 0 && p.getInventory().countItem(Items.EMERALD) == e0 && c.caja() == 0, "se recogen las esmeraldas de la caja (" + e0 + ")");
        p.getInventory().clearContent();
        for (var b : List.of(CAJA, OTRA, PASE, CHEF, CHEF.west(), CHEF.above(), SARTEN, OLLA, FREIDORA, HORNO, SOLA, TABLA))
            l.removeBlock(b, false);
        l.getEntitiesOfClass(net.minecraft.world.entity.Entity.class, new AABB(2192, Y - 4, 1072, 2352, Y + 40, 1216), x -> !(x instanceof net.minecraft.world.entity.player.Player)).forEach(net.minecraft.world.entity.Entity::discard);
        pide = critico = null;
        robot = null;
        trepa = null;
        return 1;
    }
}
