package com.voltaje.feria.carrera;

import java.util.ArrayList;
import java.util.List;

import com.voltaje.feria.AparatoBlock;
import com.voltaje.feria.FeriaBlocks;
import com.voltaje.feria.FeriaItems;
import com.voltaje.feria.FeriaRegistro;
import com.voltaje.vehiculo.VehiculoRegistro;
import com.voltaje.vehiculo.CocheEntity;
import com.voltaje.vehiculo.Mejorable;
import com.voltaje.vehiculo.Mejorable.Mejora;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.ChestBlockEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;

/** Las pruebas de las carreras en un servidor sin jugadores, y los circuitos ya hechos que se usan en ellas y en las fotos. */
public final class PruebaCarreras {

    private static final int Y = -60;
    private static final BlockPos META = new BlockPos(2100, Y, 1120), TALLER = new BlockPos(2070, Y, 1104), GARAJE = new BlockPos(2085, Y, 1104);
    private static List<String> final_ = new ArrayList<>();
    private static boolean recogidos;
    private static double lejos;

    private PruebaCarreras() {
    }

    // ------------------------------------------------------------------ circuitos ya hechos

    /** Los puntos por donde pasa cada uno: a lo largo de la recta de meta y hacia dentro, desde el medio de la línea. */
    private static final double[][][] PUNTOS = {
            { { 0, 0 }, { 24, 0 }, { 38, 5 }, { 44, 19 }, { 38, 33 }, { 24, 38 }, { -24, 38 }, { -38, 33 }, { -44, 19 }, { -38, 5 }, { -24, 0 } },
            { { 0, 0 }, { 36, 0 }, { 62, 4 }, { 76, 20 }, { 72, 40 }, { 54, 46 }, { 40, 34 }, { 24, 32 }, { 14, 46 }, { 16, 66 }, { 2, 80 }, { -22, 76 }, { -30, 58 }, { -46, 50 }, { -62, 38 }, { -60, 14 }, { -40, 1 }, { -18, 0 } } };

    /** Uno de esos circuitos, para la torre que está ahí. */
    public static Trazada circuito(MetaBlockEntity m, int cual) {
        double[][] c = PUNTOS[Math.floorMod(cual, PUNTOS.length)];
        Direction d = m.haciaPista();
        Vec3 o = m.medio();
        List<Vec3> l = new ArrayList<>();
        int n = c.length;
        for (int i = 0; i < n; i++)
            for (int k = 0; k < 16; k++) {
                double t = k / 16.0, a = curva(c[(i + n - 1) % n][0], c[i][0], c[(i + 1) % n][0], c[(i + 2) % n][0], t), b = curva(c[(i + n - 1) % n][1], c[i][1], c[(i + 1) % n][1], c[(i + 2) % n][1], t);
                l.add(o.add(-d.getStepZ() * a + d.getStepX() * b, 0, d.getStepX() * a + d.getStepZ() * b));
            }
        return Trazada.de(l);
    }

    private static double curva(double p0, double p1, double p2, double p3, double t) {
        return 0.5 * (2 * p1 + (p2 - p0) * t + (2 * p0 - 5 * p1 + 4 * p2 - p3) * t * t + (3 * p1 - p0 - 3 * p2 + p3) * t * t * t);
    }

    /** Le pone a esa torre uno de los circuitos ya hechos, asfaltado de golpe. */
    public static int montar(ServerLevel l, BlockPos p, int cual) {
        if (!(l.getBlockEntity(p) instanceof MetaBlockEntity m))
            return 0;
        m.poner(circuito(m, cual));
        Asfaltado o = new Asfaltado(m.trazada(), m.ancho, true);
        for (int i = 0; i < 20_000 && !o.acabada(); i++) {
            m.llenar();
            o.trabajar(l, m);
        }
        m.llenar();
        m.sendData();
        return o.hecho();
    }

    // ------------------------------------------------------------------ las pruebas

    private static void decir(ServerLevel l, boolean bien, String que) {
        l.getServer().getCommands().performPrefixedCommand(l.getServer().createCommandSourceStack(), "say " + (bien ? "OK " : "FALLO ") + que);
    }

    private static MetaBlockEntity meta(ServerLevel l) {
        return l.getBlockEntity(META) instanceof MetaBlockEntity m ? m : null;
    }

    private static void cofre(ServerLevel l, BlockPos p, ItemStack que, int montones) {
        l.setBlockAndUpdate(p, Blocks.CHEST.defaultBlockState());
        if (l.getBlockEntity(p) instanceof ChestBlockEntity c)
            for (int i = 0; i < montones; i++)
                c.setItem(i, que.copyWithCount(64));
    }

    public static int preparar(ServerLevel l) {
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        l.setBlockAndUpdate(META, FeriaBlocks.META.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.SOUTH));
        MetaBlockEntity m = meta(l);
        m.llenar();
        decir(l, m.preparar() != null, "sin circuito no hay carrera (" + m.preparar() + ")");
        m.ajustar(p, MetaBlockEntity.ANCHO, 7);
        m.poner(circuito(m, 0));
        decir(l, m.trazada() != null && m.largo() > 180 && m.largo() < 260, "el circuito ovalado mide " + Math.round(m.largo()) + " bloques y tiene " + m.curvas() + " curvas");
        int[] n = Asfaltado.cuenta(m.trazada(), m.ancho);
        cofre(l, META.north(), FeriaBlocks.ASFALTO.asStack(), Math.min(27, n[0] / 64 + 1));
        cofre(l, META.west(), FeriaBlocks.PIANO.asStack(), Math.min(27, n[1] / 64 + 1));
        cofre(l, META.east(), FeriaBlocks.LINEA_META.asStack(), Math.min(27, n[2] / 64 + 1));
        // algo construido en medio de la pista: no lo tiene que tocar
        Vec3 e = m.trazada().en(60, 0);
        l.setBlockAndUpdate(BlockPos.containing(e.x, Y - 1, e.z), Blocks.OAK_PLANKS.defaultBlockState());
        m.ajustar(p, MetaBlockEntity.ASFALTAR, 0);
        decir(l, n[0] > 900 && n[1] > 60 && n[2] >= 7, "hacen falta " + n[0] + " de asfalto, " + n[1] + " pianos y " + n[2] + " de meta");
        // el taller, con un bólido aparcado
        l.setBlockAndUpdate(TALLER, FeriaBlocks.TALLER.getDefaultState().setValue(AparatoBlock.FRENTE, Direction.SOUTH));
        ((TallerBlockEntity) l.getBlockEntity(TALLER)).llenar();
        BolidoEntity b = FeriaRegistro.BOLIDO.get().create(l);
        b.moveTo(TALLER.getX() + 0.5, Y, TALLER.getZ() + 3.7, 90, 0);
        b.setEnergia(BolidoEntity.CAPACIDAD);
        b.addTag("luna");
        b.addTag("feria");
        l.addFreshEntity(b);
        return 1;
    }

    private static BolidoEntity aparcado(ServerLevel l) {
        return l.getEntitiesOfClass(BolidoEntity.class, new AABB(TALLER).inflate(6), x -> !x.rival()).stream().findFirst().orElse(null);
    }

    /** Un rato después: el taller ya ha visto el coche. */
    public static int taller(ServerLevel l) {
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        p.getInventory().clearContent();
        TallerBlockEntity t = (TallerBlockEntity) l.getBlockEntity(TALLER);
        decir(l, t.vehiculo() != null, "el taller ve el bólido que tiene delante");
        t.ajustar(p, TallerBlockEntity.INSTALAR, Mejora.MOTOR.ordinal());
        decir(l, t.pone() < 0, "sin materiales no pone nada");
        for (ItemStack s : TallerBlockEntity.precio(Mejora.MOTOR, 1))
            p.getInventory().add(s.copyWithCount(s.getCount() + 1));
        t.ajustar(p, TallerBlockEntity.INSTALAR, Mejora.MOTOR.ordinal());
        decir(l, t.pone() == 0 && TallerBlockEntity.precio(Mejora.MOTOR, 1).stream().allMatch(s -> TallerBlockEntity.tiene(p, s) == 1), "con ellos se pone a montar el motor, y cobra lo justo");
        t.ajustar(p, TallerBlockEntity.PINTAR, 4);
        t.ajustar(p, TallerBlockEntity.DORSAL, 24);
        return 1;
    }

    public static int correr(ServerLevel l) {
        MetaBlockEntity m = meta(l);
        FakePlayer p = FakePlayerFactory.getMinecraft(l);
        int bien = 0, mal = 0;
        for (double s = 3; s < m.trazada().largo() - 3; s += 1)
            for (int d = -3; d <= 3; d += 3) {
                Vec3 q = m.trazada().en(s, d);
                if (l.getBlockState(BlockPos.containing(q.x, Y - 1, q.z)).is(FeriaRegistro.ASFALTO))
                    bien++;
                else
                    mal++;
            }
        decir(l, bien > 500 && mal < 6, "la torre ha asfaltado la pista (" + bien + " sitios bien y " + mal + " mal; " + m.asfaltando() + " " + m.falta() + ")");
        Vec3 e = m.trazada().en(60, 0);
        decir(l, l.getBlockState(BlockPos.containing(e.x, Y - 1, e.z)).is(Blocks.OAK_PLANKS), "y no ha tocado lo que había construido en medio");
        decir(l, l.getBlockState(BlockPos.containing(m.medio()).below()).is(FeriaBlocks.LINEA_META.get()), "la línea de meta está en su sitio");
        BolidoEntity b = aparcado(l);
        decir(l, b != null && b.nivel(Mejora.MOTOR) == 1 && b.velocidadMaxima() > BolidoEntity.VELOCIDAD * 1.05, "el motor nuevo está puesto y corre más (" + (b == null ? "no hay bólido" : b.velocidadMaxima()) + ")");
        if (b != null) {
            decir(l, b.color() == 4 && b.dorsal() == 24, "pintado de amarillo y con el 24");
            b.nivel(Mejora.BATERIA, 2);
            decir(l, b.capacidad() == BolidoEntity.CAPACIDAD * 2, "con la batería de nivel dos le cabe el doble");
            p.getInventory().clearContent();
            b.hurt(l.damageSources().playerAttack(p), 1);
            ItemStack s = p.getInventory().items.stream().filter(x -> x.is(FeriaItems.BOLIDO.get())).findFirst().orElse(ItemStack.EMPTY);
            decir(l, b.isRemoved() && Mejorable.nivel(Mejorable.de(s), Mejora.MOTOR) == 1 && Mejorable.nivel(Mejorable.de(s), Mejora.BATERIA) == 2, "al recogerlo se lleva puestas las mejoras");
        }
        // el coche de Voltaje también guarda las suyas
        CocheEntity c = VehiculoRegistro.COCHE.get().create(l);
        c.moveTo(GARAJE.getX() + 0.5, Y, GARAJE.getZ() + 0.5, 0, 0);
        float antes = c.velocidadMaxima();
        c.nivel(Mejora.MOTOR, 3);
        c.nivel(Mejora.RUEDAS, 2);
        net.minecraft.nbt.CompoundTag tag = new net.minecraft.nbt.CompoundTag();
        c.saveWithoutId(tag);
        CocheEntity d = VehiculoRegistro.COCHE.get().create(l);
        d.load(tag);
        decir(l, c.velocidadMaxima() > antes * 1.3 && d.nivel(Mejora.MOTOR) == 3 && d.nivel(Mejora.RUEDAS) == 2 && d.nivel(Mejora.TURBO) == 0, "el coche eléctrico con el motor al tope corre más, y lo guarda");
        // y a correr: cinco rivales a una vuelta
        m.llenar();
        m.ajustar(p, MetaBlockEntity.CUANTOS, 5);
        m.ajustar(p, MetaBlockEntity.LAPS, 1);
        m.ajustar(p, MetaBlockEntity.NIVEL, 2);
        final_ = new ArrayList<>();
        recogidos = false;
        lejos = 0;
        String no = m.preparar();
        decir(l, no == null && m.fase() == MetaBlockEntity.Estado.PARRILLA && rivales(l).size() == 5 && rivales(l).stream().allMatch(Entity::isVehicle), "la parrilla tiene cinco rivales con su piloto (" + rivales(l).size() + ", " + no + ")");
        return 1;
    }

    private static List<BolidoEntity> rivales(ServerLevel l) {
        return l.getEntitiesOfClass(BolidoEntity.class, new AABB(META).inflate(90, 20, 90), x -> x.rival() && !x.isRemoved());
    }

    /** Cada segundo, mientras corren. */
    public static int seguir(ServerLevel l) {
        MetaBlockEntity m = meta(l);
        if (m == null)
            return 0;
        for (BolidoEntity b : rivales(l)) {
            lejos = Math.max(lejos, Math.sqrt(b.distanceToSqr(m.medio())));
            for (Entity e : b.getPassengers())
                e.addTag("feria");
            b.addTag("feria");
        }
        if (m.fase() == MetaBlockEntity.Estado.FIN)
            final_ = List.copyOf(m.tabla());
        recogidos |= !final_.isEmpty() && m.fase() == MetaBlockEntity.Estado.LIBRE && rivales(l).isEmpty();
        return 1;
    }

    /** En plena carrera. */
    public static int mirar(ServerLevel l) {
        MetaBlockEntity m = meta(l);
        List<Corredor> c = m.corredores();
        decir(l, m.fase() == MetaBlockEntity.Estado.CARRERA && c.size() == 5 && c.stream().allMatch(x -> x.s > 20), "se apagan las luces y corren los cinco (" + m.fase() + ", " + c.stream().map(x -> Math.round(x.s) + "").toList() + ")");
        double cerca = 99;
        for (Corredor a : c)
            for (Corredor b : c)
                if (a != b)
                    cerca = Math.min(cerca, Math.hypot(a.s - b.s, a.lado - b.lado));
        decir(l, cerca > 1.2, "ninguno va metido dentro de otro (el más cerca a " + String.format("%.1f", cerca) + ")");
        return 1;
    }

    public static int fin(ServerLevel l) {
        MetaBlockEntity m = meta(l);
        decir(l, lejos > 30, "han dado la vuelta por la otra punta (hasta " + Math.round(lejos) + " bloques)");
        decir(l, final_.size() == 5 && final_.stream().allMatch(s -> s.contains(":")), "llegan los cinco y quedan apuntados " + final_);
        decir(l, recogidos, "al acabar se recoge todo (" + m.fase() + ", " + rivales(l).size() + ")");
        l.destroyBlock(META, false);
        l.destroyBlock(TALLER, false);
        return 1;
    }
}
