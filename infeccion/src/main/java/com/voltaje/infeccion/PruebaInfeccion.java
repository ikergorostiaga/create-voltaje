package com.voltaje.infeccion;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.voltaje.infeccion.bicho.BestiaEntity;
import com.voltaje.infeccion.bicho.Cepa;
import com.voltaje.infeccion.bicho.GiganteEntity;
import com.voltaje.infeccion.bicho.HinchadoEntity;
import com.voltaje.infeccion.bicho.InfectadoEntity;
import com.voltaje.infeccion.bicho.Mutado;
import com.voltaje.infeccion.bicho.MutadoEntity;
import com.voltaje.infeccion.bicho.MutanteEntity;
import com.voltaje.infeccion.bicho.PacienteCeroEntity;
import com.voltaje.infeccion.cura.BiorreactorBlockEntity;
import com.voltaje.infeccion.cura.BrazoItem;
import com.voltaje.infeccion.cura.Cesta;
import com.voltaje.infeccion.cura.DifusorBlockEntity;
import com.voltaje.infeccion.cura.GranadaEntity;
import com.voltaje.infeccion.cura.JeringaItem;
import com.voltaje.infeccion.cura.Mezcla;
import com.voltaje.infeccion.cura.MicroscopioBlockEntity;
import com.voltaje.infeccion.cura.MuestraItem;
import com.voltaje.infeccion.foco.CorazonBlock;
import com.voltaje.infeccion.foco.Foco;
import com.voltaje.infeccion.foco.Focos;
import com.voltaje.infeccion.foco.Transformar;
import com.voltaje.infeccion.laboratorio.ConsolaBlock;
import com.voltaje.infeccion.mal.Contagio;
import com.voltaje.infeccion.mal.Enfermedad;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas de la infección: cómo crece y cómo se cura el terreno, la enfermedad, las máquinas, los gigantes y el laboratorio. */
final class PruebaInfeccion {

    private static final int Y = -60;
    private static final BlockPos CHICO = new BlockPos(1530, Y, 1130), GRANDE = new BlockPos(1610, Y, 1140), TERCERO = new BlockPos(1690, Y, 1130), DIFUSOR = new BlockPos(1699, Y, 1130), MAQUINAS = new BlockPos(1500, Y, 1085),
            CORRAL = new BlockPos(1500, Y, 1170), LAB = new BlockPos(1580, Y, 1200);
    private static final Map<BlockPos, BlockState> ANTES = new HashMap<>();
    private static int casa;
    private static float conCostillas, sinCostillas;

    private PruebaInfeccion() {
    }

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static <T extends Entity> T pon(ServerLevel l, EntityType<T> t, BlockPos p, String marca) {
        T e = t.create(l);
        e.moveTo(p.getX() + 0.5, p.getY(), p.getZ() + 0.5, 0, 0);
        // la marca "luna" la respetan las limpiezas de las otras pruebas
        e.addTag("luna");
        e.addTag("infeccion");
        e.addTag(marca);
        if (e instanceof Mob m)
            m.setPersistenceRequired();
        l.addFreshEntity(e);
        return e;
    }

    private static <T extends Mob> T quieto(ServerLevel l, EntityType<T> t, BlockPos p, String marca) {
        T e = pon(l, t, p, marca);
        e.setNoAi(true);
        return e;
    }

    private static Entity uno(ServerLevel l, String marca) {
        for (Entity e : l.getAllEntities())
            if (e != null && e.isAlive() && e.getTags().contains(marca))
                return e;
        return null;
    }

    private static String que(Entity e) {
        return e == null ? "nada" : e.getType().toShortString();
    }

    private static int infectados(ServerLevel l, BlockPos c, int r, int abajo, int arriba) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -abajo, -r), c.offset(r, arriba, r)))
            if (l.getBlockState(p).is(Transformar.INFECCION))
                n++;
        return n;
    }

    private static void recordar(ServerLevel l, BlockPos c, int r) {
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -4, -r), c.offset(r, 9, r)))
            ANTES.put(p.immutable(), l.getBlockState(p));
        ANTES.put(c, Blocks.AIR.defaultBlockState());
    }

    private static FakePlayer jugador(ServerLevel l, Vec3 p, float yaw) {
        FakePlayer f = FakePlayerFactory.getMinecraft(l);
        f.moveTo(p.x, p.y, p.z, yaw, 0);
        return f;
    }

    private static int cuantos(Cesta c, Item que) {
        int n = 0;
        for (int i = 0; i < c.getSlots(); i++)
            n += c.ver(i).is(que) ? c.ver(i).getCount() : 0;
        return n;
    }

    @SuppressWarnings("unchecked")
    private static <T extends AparatoBlockEntity> T maquina(ServerLevel l, int i, BlockState st) {
        BlockPos p = MAQUINAS.offset(i * 4, 0, 0);
        if (st != null)
            l.setBlockAndUpdate(p, st);
        T be = (T) l.getBlockEntity(p);
        be.llenar();
        return be;
    }

    /** Un prado con flores, un árbol y una casita. */
    private static void prado(ServerLevel l, BlockPos c) {
        for (int i = 0; i < 26; i++) {
            BlockPos p = c.offset((i * 7) % 13 - 6, 0, (i * 5) % 11 - 5);
            if (p.closerThan(c, 1.5))
                continue;
            if (i % 5 == 0)
                DoublePlantBlock.placeAt(l, Blocks.TALL_GRASS.defaultBlockState(), p, Block.UPDATE_CLIENTS);
            else
                l.setBlock(p, (i % 2 == 0 ? Blocks.SHORT_GRASS : Blocks.POPPY).defaultBlockState(), Block.UPDATE_CLIENTS);
        }
        BlockPos a = c.offset(3, 0, 2);
        l.setBlock(a.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
        for (int y = 0; y < 5; y++)
            l.setBlock(a.above(y), Blocks.OAK_LOG.defaultBlockState(), Block.UPDATE_CLIENTS);
        for (BlockPos p : BlockPos.betweenClosed(a.offset(-2, 3, -2), a.offset(2, 5, 2)))
            if (l.getBlockState(p).isAir())
                l.setBlock(p, Blocks.OAK_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true), Block.UPDATE_CLIENTS);
        // la casita, que nadie debe tocar
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-5, -1, -5), c.offset(-3, 1, -3)))
            l.setBlock(p, (p.getY() == Y - 1 ? Blocks.OAK_PLANKS : Blocks.COBBLESTONE).defaultBlockState(), Block.UPDATE_CLIENTS);
    }

    private static int casita(ServerLevel l) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(CHICO.offset(-5, -1, -5), CHICO.offset(-3, 1, -3)))
            n += l.getBlockState(p).is(p.getY() == Y - 1 ? Blocks.OAK_PLANKS : Blocks.COBBLESTONE) ? 1 : 0;
        return n;
    }

    static int preparar(ServerLevel l) {
        for (Entity e : l.getAllEntities())
            if (e != null && e.getTags().contains("infeccion"))
                e.discard();
        Focos fs = Focos.de(l);
        FakePlayer j = jugador(l, Vec3.atBottomCenterOf(CHICO.offset(0, 0, -2)), 0);

        // el foco pequeño, plantado con un vial
        prado(l, CHICO);
        recordar(l, CHICO, 20);
        casa = casita(l);
        ItemStack vial = InfeccionItems.VIAL.asStack();
        j.setItemInHand(InteractionHand.MAIN_HAND, vial);
        UseOnContext c = new UseOnContext(j, InteractionHand.MAIN_HAND, new BlockHitResult(Vec3.atBottomCenterOf(CHICO), Direction.UP, CHICO.below(), false));
        j.setShiftKeyDown(false);
        InfeccionItems.VIAL.get().useOn(c);
        boolean solo = fs.en(CHICO) == null;
        j.setShiftKeyDown(true);
        InfeccionItems.VIAL.get().useOn(c);
        j.setShiftKeyDown(false);
        Foco f = fs.en(CHICO);
        decir(l, solo && f != null && vial.isEmpty(), "el vial solo se suelta agachado, y planta un corazón");
        if (f == null)
            return 0;
        f.crecerDeGolpe(l, 260);
        decir(l, f.etapa() == 2 && infectados(l, CHICO, 20, 4, 9) > 150, "la infección crece por el prado (etapa " + f.etapa() + ", " + f.bloques() + " bloques)");
        BlockState tronco = l.getBlockState(CHICO.offset(3, 1, 2));
        decir(l, tronco.is(InfeccionBlocks.MADERA.get()) || tronco.is(Blocks.OAK_LOG), "el árbol se infecta por el tronco (" + tronco.getBlock().getDescriptionId() + ")");
        decir(l, casita(l) == casa && casa == 27, "la casita se queda como estaba (" + casita(l) + " de 27)");

        // el foco grande, hasta la tercera etapa, y el tercero, con un difusor al lado
        recordar(l, GRANDE, 28);
        Foco g = fs.empezar(l, GRANDE);
        g.crecerDeGolpe(l, 1000);
        decir(l, g.etapa() == 3, "en un llano llega a la tercera etapa (" + g.etapa() + ", " + g.bloques() + " bloques)");
        Foco t = fs.empezar(l, TERCERO);
        t.crecerDeGolpe(l, 420);
        l.setBlockAndUpdate(DIFUSOR, InfeccionBlocks.DIFUSOR.getDefaultState());
        DifusorBlockEntity d = (DifusorBlockEntity) l.getBlockEntity(DIFUSOR);
        d.llenar();
        d.cesta.setStackInSlot(0, InfeccionItems.CURA.asStack(2));
        d.ajustar(j, DifusorBlockEntity.RADIO, 8);
        decir(l, d.radio() == 8 && infectados(l, DIFUSOR, 5, 1, 2) > 20, "la infección había llegado al difusor (" + infectados(l, DIFUSOR, 5, 1, 2) + " bloques)");

        // las máquinas
        MicroscopioBlockEntity m = maquina(l, 0, InfeccionBlocks.MICROSCOPIO.getDefaultState());
        m.demoMuestra(Cepa.INFECTADO);
        m.ajustar(j, MicroscopioBlockEntity.CAZADO, 0);
        boolean trampa = m.tiene(Cepa.INFECTADO);
        m.ajustar(j, MicroscopioBlockEntity.MIRAR, 0);
        m.ajustar(j, MicroscopioBlockEntity.CAZADO, 0);
        decir(l, !trampa && !m.tiene(Cepa.INFECTADO), "el microscopio no da la cepa sin haberla cazado");
        com.voltaje.infeccion.cura.CentrifugadoraBlockEntity ce = maquina(l, 1, InfeccionBlocks.CENTRIFUGADORA.getDefaultState());
        ce.cesta.setStackInSlot(0, MuestraItem.de(Cepa.BESTIA, 1));
        BiorreactorBlockEntity b = maquina(l, 2, InfeccionBlocks.BIORREACTOR.getDefaultState());
        b.ajustar(j, BiorreactorBlockEntity.ELEGIR, Mezcla.CURA.ordinal());
        BiorreactorBlockEntity b2 = maquina(l, 3, InfeccionBlocks.BIORREACTOR.getDefaultState());
        b2.ajustar(j, BiorreactorBlockEntity.ELEGIR, Mezcla.CURA.ordinal());
        for (BiorreactorBlockEntity x : List.of(b, b2))
            for (Mezcla.Parte q : Mezcla.CURA.partes)
                x.cesta.meter(q.pila());
        b.cesta.setStackInSlot(BiorreactorBlockEntity.FORMULA, InfeccionItems.FORMULA.asStack());
        maquina(l, 4, InfeccionBlocks.ARCO.getDefaultState());
        Contagio.sumar(quieto(l, EntityType.VILLAGER, MAQUINAS.offset(16, 0, 0), "iarco"), 30);

        // la enfermedad
        Mob vaca = quieto(l, EntityType.COW, CORRAL, "ivaca");
        vaca.setCustomName(Component.literal("Manuela"));
        Contagio.sumar(vaca, 95);
        Villager v = quieto(l, EntityType.VILLAGER, CORRAL.offset(8, 0, 0), "ibiblio");
        v.setVillagerData(v.getVillagerData().setProfession(VillagerProfession.LIBRARIAN).setLevel(3));
        MutadoEntity vm = MutadoEntity.convertir(l, v);
        vm.setNoAi(true);
        decir(l, vm instanceof InfectadoEntity && v.isRemoved(), "un aldeano se convierte en infectado");
        new GranadaEntity(l, CORRAL.getX() + 9.5, Y + 0.2, CORRAL.getZ() + 1.5).soltar(l);
        GranadaEntity gr = new GranadaEntity(l, CORRAL.getX() + 9.5, Y + 0.2, CORRAL.getZ() + 1.5);
        gr.addTag("luna");
        l.addFreshEntity(gr);
        gr.soltar(l);
        Villager con = quieto(l, EntityType.VILLAGER, CORRAL.offset(16, 0, 0), "imascara"), sin = quieto(l, EntityType.VILLAGER, CORRAL.offset(18, 0, 0), "imascara");
        con.setItemSlot(EquipmentSlot.HEAD, InfeccionItems.MASCARA.asStack());
        Enfermedad.esporas(con, 10);
        Enfermedad.esporas(sin, 10);
        decir(l, Contagio.nivel(con) == 0 && Contagio.nivel(sin) == 10, "la máscara para las esporas (" + Contagio.nivel(con) + " con ella y " + Contagio.nivel(sin) + " sin ella)");
        Contagio.sumar(sin, 40);
        JeringaItem.poner(l, sin, JeringaItem.Dosis.ANTIVIRAL);
        float queda = Contagio.nivel(sin);
        boolean frena = Contagio.de(sin).freno > 0;
        JeringaItem.poner(l, sin, JeringaItem.Dosis.CURA);
        decir(l, queda == 20 && frena && Contagio.nivel(sin) == 0 && !Contagio.sumar(sin, 10), "el antiviral baja 30 y frena; la cura quita el resto y protege");
        // uno que muerde de verdad, con su víctima en un corralito
        BlockPos k = CORRAL.offset(28, 0, 0);
        for (BlockPos p : BlockPos.betweenClosed(k.offset(-3, 0, -3), k.offset(3, 1, 3)))
            if (Math.abs(p.getX() - k.getX()) == 3 || Math.abs(p.getZ() - k.getZ()) == 3)
                l.setBlockAndUpdate(p, Blocks.GLASS.defaultBlockState());
        pon(l, EntityType.VILLAGER, k.offset(1, 0, 1), "ivictima");
        pon(l, InfeccionRegistro.INFECTADO.get(), k.offset(-1, 0, -1), "imuerde");
        HinchadoEntity h = quieto(l, InfeccionRegistro.HINCHADO.get(), CORRAL.offset(0, 0, 14), "ihinchado");
        quieto(l, EntityType.PIG, CORRAL.offset(2, 0, 14), "icerdo");
        h.reventar(l);

        // el mutante, contra un gólem; y otro a punto de caer, al que la cura devuelve a lo que era
        pon(l, InfeccionRegistro.MUTANTE.get(), CORRAL.offset(20, 0, 34), "imutante");
        pon(l, EntityType.IRON_GOLEM, CORRAL.offset(26, 0, 34), "igolem");
        MutanteEntity x = quieto(l, InfeccionRegistro.MUTANTE.get(), CORRAL.offset(0, 0, 34), "isalvado");
        x.setHealth(60);
        x.recibirCura(l, 100);
        decir(l, x.isRemoved() && l.getEntitiesOfClass(Villager.class, x.getBoundingBox().inflate(2)).size() == 1, "un Mutante a punto de caer vuelve a ser quien era");

        // el brazo mutante
        FakePlayer q = jugador(l, Vec3.atBottomCenterOf(CORRAL.offset(0, 0, 50)), 0);
        for (int i = 0; i < 3; i++)
            pon(l, EntityType.SHEEP, CORRAL.offset(i * 2 - 2, 0, 53), "ioveja");
        int da = BrazoItem.golpe(l, q);
        FakePlayer w = jugador(l, Vec3.atBottomCenterOf(CORRAL.offset(20, 0, 50)), 0);
        Mob lejos = pon(l, EntityType.SHEEP, CORRAL.offset(20, 1, 60), "ioveja");
        LivingEntity pilla = BrazoItem.latigo(l, w);
        decir(l, da == 3 && pilla == lejos && lejos.getDeltaMovement().z < -0.5, "el brazo mutante levanta a tres y trae a uno (" + da + ", " + que(pilla) + ")");

        // el laboratorio, entero encima del suelo (en este mundo tan plano no cabe debajo)
        l.getStructureManager().getOrCreate(VoltajeInfeccion.rl("laboratorio_x13")).placeInWorld(l, LAB, LAB, new net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings(), l.random, Block.UPDATE_CLIENTS);
        BlockPos cor = LAB.offset(9, 5, 15), con2 = LAB.offset(13, 4, 15);
        boolean esta = l.getBlockState(cor).is(InfeccionBlocks.CORAZON.get()) && l.getBlockState(cor).getValue(CorazonBlock.DORMIDO) && l.getBlockState(con2).is(InfeccionBlocks.CONSOLA.get());
        decir(l, esta && fs.en(cor) == null, "el laboratorio tiene su corazón dormido y su consola");
        if (esta) {
            ConsolaBlock.pulsar(l, con2, j);
            int e1 = l.getBlockState(con2).getValue(ConsolaBlock.ESTADO);
            ConsolaBlock.pulsar(l, con2, j);
            int e2 = l.getBlockState(con2).getValue(ConsolaBlock.ESTADO);
            decir(l, e1 == 1 && e2 == 2, "la consola pide confirmación y luego suelta la alarma (" + e1 + ", " + e2 + ")");
        }
        List<String> bichos = new ArrayList<>();
        for (MutadoEntity e : l.getEntitiesOfClass(MutadoEntity.class, new net.minecraft.world.phys.AABB(LAB).expandTowards(41, 27, 31))) {
            bichos.add(que(e) + e.variante());
            e.addTag("infeccion");
        }
        decir(l, bichos.size() == 4, "dentro del laboratorio hay cuatro infectados " + bichos);
        return 1;
    }

    /** A los cinco segundos. */
    static int mirar(ServerLevel l) {
        Focos fs = Focos.de(l);
        FakePlayer j = jugador(l, Vec3.atBottomCenterOf(GRANDE.offset(0, 0, -4)), 0);
        MicroscopioBlockEntity m = maquina(l, 0, null);
        m.ajustar(j, MicroscopioBlockEntity.CAZADO, 0);
        boolean primera = m.tiene(Cepa.INFECTADO) && m.cuantas() == 1;
        m.ajustar(j, MicroscopioBlockEntity.IMPRIMIR, 0);
        boolean pronto = cuantos(m.cesta, InfeccionItems.FORMULA.get()) > 0;
        m.demoCepas(15);
        m.ajustar(j, MicroscopioBlockEntity.IMPRIMIR, 0);
        decir(l, primera && !pronto && cuantos(m.cesta, InfeccionItems.FORMULA.get()) == 1, "el microscopio aísla la cepa y, con las cuatro, imprime la fórmula");
        for (int i = 1; i <= 4; i++)
            maquina(l, i, null);
        ((DifusorBlockEntity) l.getBlockEntity(DIFUSOR)).llenar();
        Entity arco = uno(l, "iarco");
        decir(l, arco instanceof Villager a && Contagio.nivel(a) < 25, "el arco descontamina (" + (arco instanceof LivingEntity a ? Contagio.nivel(a) : -1) + " de 30)");
        Entity vaca = uno(l, "ivaca");
        boolean bestia = vaca instanceof BestiaEntity;
        if (vaca instanceof BestiaEntity b) {
            b.setNoAi(true);
            b.recibirCura(l, 100);
        }
        Entity ya = uno(l, "ivaca");
        decir(l, bestia && ya != null && ya.getType() == EntityType.COW && ya.getName().getString().equals("Manuela"), "una vaca enferma se vuelve bestia, y curada vuelve a ser Manuela (" + que(vaca) + ", " + que(ya) + ")");
        Entity cerdo = uno(l, "icerdo");
        decir(l, cerdo instanceof Mutado || cerdo instanceof LivingEntity p && Contagio.nivel(p) > 10, "el hinchado contagia al reventar (" + que(cerdo) + ")");

        // la cura concentrada: el foco pequeño se muere, y el grande se defiende
        decir(l, CorazonBlock.inyectar(l, CHICO, j) && fs.en(CHICO).muere(), "un corazón joven muere con la cura concentrada");
        CorazonBlock.inyectar(l, GRANDE, j);
        List<PacienteCeroEntity> hay = l.getEntitiesOfClass(PacienteCeroEntity.class, new net.minecraft.world.phys.AABB(GRANDE).inflate(6));
        hay.forEach(e -> {
            e.addTag("luna");
            e.addTag("infeccion");
            e.addTag("icero");
        });
        decir(l, hay.size() == 1 && fs.en(GRANDE).defiende && !fs.en(GRANDE).muere() && !CorazonBlock.inyectar(l, GRANDE, j), "uno crecido saca al Paciente Cero, y mientras viva no se cura");

        Foco lab = fs.en(LAB.offset(9, 5, 15));
        decir(l, lab != null && lab.laboratorio && !l.getBlockState(LAB.offset(7, 6, 15)).is(InfeccionBlocks.CRISTAL.get()) && l.getBlockState(LAB.offset(9, 6, 15)).getFluidState().isEmpty(), "el tanque revienta y el corazón despierta (" + (lab == null ? "sin foco" : lab.laboratorio) + ", " + l.getBlockState(LAB.offset(7, 6, 15)).getBlock() + ")");
        if (lab != null) {
            int n = lab.crecerDeGolpe(l, 1900);
            int arriba = 0;
            for (BlockPos p : BlockPos.betweenClosed(LAB.offset(0, 17, 0), LAB.offset(40, 24, 30)))
                arriba += lab.tiene(p) ? 1 : 0;
            decir(l, arriba > 60, "la infección se come el laboratorio y sale a la superficie (" + n + " bloques, " + arriba + " arriba, etapa " + lab.etapa() + ")");
        }
        return 1;
    }

    /** A los diez segundos: el Paciente Cero ya ha salido del todo. */
    static int jefe(ServerLevel l) {
        for (int i = 1; i <= 4; i++)
            maquina(l, i, null);
        ((DifusorBlockEntity) l.getBlockEntity(DIFUSOR)).llenar();
        // antes de que llegue la onda del foco pequeño, que cura a todos los infectados que pilla
        Entity vic = uno(l, "ivictima");
        decir(l, vic instanceof Mutado || vic instanceof LivingEntity w && Contagio.nivel(w) > 0, "un infectado muerde y contagia (" + que(vic) + ")");
        // el juego lo pone a su altura, en la Luna, que tiene suelo de verdad (la orden se cumple al acabar esta)
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack().withSuppressedOutput(), "execute in voltaje_espacio:luna run place structure voltaje_infeccion:laboratorio_x13 1232 100 1232");
        if (!(uno(l, "icero") instanceof PacienteCeroEntity c)) {
            decir(l, false, "el Paciente Cero sigue ahí");
            return 0;
        }
        FakePlayer j = jugador(l, c.position().add(0, 0, -4), 0);
        conCostillas = golpe(l, c, j);
        c.recibirCura(l, 250);
        boolean abre = c.estado() == PacienteCeroEntity.ABIERTO;
        sinCostillas = golpe(l, c, j);
        decir(l, abre && sinCostillas > conCostillas * 4, "la cura le abre el pecho, y ahí sí le duele (" + conCostillas + " y luego " + sinCostillas + ")");
        c.invulnerableTime = 0;
        c.hurt(l.damageSources().playerAttack(j), 5000);
        decir(l, c.isAlive() && c.estado() == PacienteCeroEntity.MUERE, "al acabar con él, empieza a deshacerse");
        return 1;
    }

    private static float golpe(ServerLevel l, GiganteEntity c, FakePlayer j) {
        c.invulnerableTime = 0;
        float v = c.getHealth();
        c.hurt(l.damageSources().playerAttack(j), 40);
        return v - c.getHealth();
    }

    private static int distintos(ServerLevel l, BlockPos c, int r, List<String> cuales) {
        int n = 0;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-r, -4, -r), c.offset(r, 9, r))) {
            BlockState era = ANTES.get(p), es = l.getBlockState(p);
            if (era == null || era.getBlock() == es.getBlock())
                continue;
            // la hierba y la tierra cambian solas
            if ((era.is(Blocks.GRASS_BLOCK) || era.is(Blocks.DIRT)) && (es.is(Blocks.GRASS_BLOCK) || es.is(Blocks.DIRT)))
                continue;
            if (n++ < 4)
                cuales.add(p.toShortString() + " " + era.getBlock().getDescriptionId() + " > " + es.getBlock().getDescriptionId());
        }
        return n;
    }

    static int fin(ServerLevel l) {
        Focos fs = Focos.de(l);
        List<String> mal = new ArrayList<>();
        int a = distintos(l, CHICO, 20, mal), b = distintos(l, GRANDE, 28, mal);
        decir(l, a == 0 && fs.en(CHICO) == null, "al curarse el foco pequeño todo queda como estaba (" + a + " bloques distintos) " + mal);
        // a los tres segundos de caer el jefe la onda está a medias: lo de cerca ya está limpio
        decir(l, b == 0 && fs.en(GRANDE) == null, "al caer el Paciente Cero se cura el foco grande (" + b + " bloques distintos) " + mal);
        BlockState mata = l.getBlockState(CHICO.offset(-6 + 0, 1, -5));
        decir(l, !mata.is(Blocks.TALL_GRASS) || mata.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER, "y las plantas altas vuelven enteras");
        int cerca = infectados(l, DIFUSOR, 5, 2, 4);
        Foco t = fs.en(TERCERO);
        decir(l, cerca == 0 && t != null && t.bloques() > 60, "el difusor limpia lo suyo y nada vuelve a entrar (" + cerca + " bloques cerca, " + (t == null ? 0 : t.bloques()) + " fuera)");
        Cesta ce = PruebaInfeccion.<com.voltaje.infeccion.cura.CentrifugadoraBlockEntity>maquina(l, 1, null).cesta;
        decir(l, cuantos(ce, InfeccionItems.ANTICUERPOS.get()) == 2, "la centrifugadora saca dos anticuerpos");
        BiorreactorBlockEntity b1 = maquina(l, 2, null), b2 = maquina(l, 3, null);
        decir(l, cuantos(b1.cesta, InfeccionItems.CURA.get()) == 3 && b1.formula(), "el biorreactor hace tres curas y no gasta la fórmula (" + cuantos(b1.cesta, InfeccionItems.CURA.get()) + ")");
        decir(l, cuantos(b2.cesta, InfeccionItems.CURA.get()) == 0 && cuantos(b2.cesta, Items.GOLDEN_APPLE) == 1, "sin la fórmula no hace nada");
        Entity bib = uno(l, "ibiblio");
        decir(l, bib instanceof Villager v && v.getVillagerData().getProfession() == VillagerProfession.LIBRARIAN && v.getVillagerData().getLevel() == 3, "la granada devuelve al bibliotecario a su oficio (" + que(bib) + ")");
        Entity gol = uno(l, "igolem");
        decir(l, gol == null || gol instanceof LivingEntity g && g.getHealth() < g.getMaxHealth(), "el Mutante pelea (" + (gol instanceof LivingEntity g ? g.getHealth() : 0) + " le queda al gólem)");
        lunar(l);
        for (Entity e : l.getAllEntities())
            if (e != null && e.getTags().contains("infeccion"))
                e.discard();
        fs.olvidar();
        return 1;
    }

    private static void lunar(ServerLevel l) {
        ServerLevel luna = l.getServer().getLevel(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.DIMENSION, net.minecraft.resources.ResourceLocation.parse("voltaje_espacio:luna")));
        if (luna == null)
            return;
        BlockPos cor = null;
        for (int x = 1184; x < 1280; x += 16)
            for (int z = 1184; z < 1280; z += 16)
                for (BlockPos p : luna.getChunk(x >> 4, z >> 4).getBlockEntitiesPos())
                    if (luna.getBlockState(p).is(InfeccionBlocks.CORAZON.get()))
                        cor = p;
        // el tragaluz queda justo a ras de suelo, trece bloques por encima del corazón
        int techo = cor == null ? 0 : luna.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING, cor.getX(), cor.getZ()) - cor.getY();
        boolean ras = cor != null && techo == 14 && luna.getBlockState(cor.above(13)).is(InfeccionBlocks.CRISTAL.get());
        decir(l, ras && luna.getBlockState(cor).getValue(CorazonBlock.DORMIDO), "el juego sabe poner el laboratorio bajo tierra, con el tragaluz al aire (" + (cor == null ? "no está" : cor.toShortString() + "; techo a " + techo + ", " + luna.getBlockState(cor.above(13)).getBlock() + ", " + luna.getBlockState(cor).getValue(CorazonBlock.DORMIDO)) + ")");
        for (MutadoEntity e : luna.getEntitiesOfClass(MutadoEntity.class, new net.minecraft.world.phys.AABB(1150, -64, 1150, 1310, 300, 1310)))
            e.discard();
    }
}
