package com.voltaje.espacio.orbita;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;

import javax.annotation.Nullable;

import com.voltaje.VoltajeBlocks;
import com.voltaje.espacio.EspacioRegistro;
import com.voltaje.espacio.VoltajeEspacio;
import com.voltaje.solar.PanelGiganteBlock;
import com.voltaje.solar.PanelGigantePartBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.Vec3i;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate;
import net.minecraft.world.level.saveddata.SavedData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

/**
 * La estación: el núcleo que está ya en órbita la primera vez que alguien llega, y los módulos que se le van acoplando. Cada módulo
 * es una estructura (las hace herramientas/estructuras/estacion.py) que empieza en un Puerto de acoplamiento y se despliega hacia fuera.
 */
@EventBusSubscriber(modid = VoltajeEspacio.MOD_ID)
public final class Estacion {

    /** Lo que se quita al abrir el paso entre dos módulos: el puerto, los paneles y el cristal. */
    private static final TagKey<Block> PARED = BlockTags.create(VoltajeEspacio.rl("pared_estacion"));
    /** El centro de la boca de un módulo dentro de su estructura, que se despliega hacia el sur. */
    private static final BlockPos BOCA = new BlockPos(3, 3, 0);
    /** Ticks entre una rebanada y la siguiente. */
    private static final int PASO = 4;
    /** Los que se están desplegando ahora mismo. */
    private static final List<Despliegue> DESPLIEGUES = new ArrayList<>();

    private Estacion() {
    }

    /** Un módulo a medio desplegar. */
    private static final class Despliegue {
        final ServerLevel level;
        final StructureTemplate que;
        final StructurePlaceSettings ajustes;
        final BlockPos origen, puerto;
        final Direction hacia;
        final int largo;
        /** El número del que estaba guardado con sus cosas, o vacío si es nuevo. */
        final String guardado;
        int hechas = 0, espera = 0;

        Despliegue(ServerLevel level, StructureTemplate que, StructurePlaceSettings ajustes, BlockPos origen, BlockPos puerto, Direction hacia, int largo, String guardado) {
            this.guardado = guardado;
            this.level = level;
            this.que = que;
            this.ajustes = ajustes;
            this.origen = origen;
            this.puerto = puerto;
            this.hacia = hacia;
            this.largo = largo;
        }

        /** Pone la siguiente rebanada. Devuelve si era la última. */
        boolean avanzar() {
            BoundingBox toda = que.getBoundingBox(ajustes, origen);
            BlockPos c = puerto.relative(hacia, hechas + 1);
            boolean x = hacia.getAxis() == Direction.Axis.X;
            BoundingBox rebanada = new BoundingBox(x ? c.getX() : toda.minX(), toda.minY(), x ? toda.minZ() : c.getZ(), x ? c.getX() : toda.maxX(), toda.maxY(), x ? toda.maxZ() : c.getZ());
            que.placeInWorld(level, origen, origen, ajustes.copy().setBoundingBox(rebanada), level.random, Block.UPDATE_ALL);
            paneles(level, rebanada);
            double cx = c.getX() + 0.5, cy = c.getY() + 0.5, cz = c.getZ() + 0.5;
            level.playSound(null, cx, cy, cz, hechas % 2 == 0 ? SoundEvents.PISTON_EXTEND : SoundEvents.IRON_TRAPDOOR_CLOSE, SoundSource.BLOCKS, 1.4f, 0.6f + 0.6f * hechas / largo);
            for (int i = 0; i < 20; i++) {
                double a = i * Math.PI / 10, r = 3.9;
                level.sendParticles(i % 4 == 0 ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.CLOUD, cx + (x ? 0 : Math.cos(a) * r), cy + Math.sin(a) * r, cz + (x ? Math.cos(a) * r : 0), 0,
                        x ? 0 : Math.cos(a), Math.sin(a), x ? Math.cos(a) : 0, 0.08);
            }
            hechas++;
            if (hechas < largo)
                return false;
            camas();
            abrir();
            ModulosGuardados.de(level).quitar(guardado);
            return true;
        }

        /** Cada cama ocupa dos rebanadas, y media cama sola se rompe: se ponen al final, las dos mitades a la vez. */
        private void camas() {
            for (Block cama : BuiltInRegistries.BLOCK)
                if (cama instanceof BedBlock)
                    for (StructureTemplate.StructureBlockInfo b : que.filterBlocks(origen, ajustes, cama))
                        level.setBlock(b.pos(), b.state(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
        }

        /** Con todo puesto, el puerto y la pared de alrededor dejan paso: la compuerta del módulo cierra el hueco. */
        private void abrir() {
            Direction lado = hacia.getClockWise();
            for (int a = -1; a <= 1; a++)
                for (int b = -1; b <= 1; b++) {
                    BlockPos p = puerto.relative(lado, a).above(b);
                    if (pared(level, p))
                        level.setBlock(p, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
                }
            level.playSound(null, puerto, EspacioRegistro.SON_COMPUERTA.get(), SoundSource.BLOCKS, 1.6f, 0.8f);
            level.playSound(null, puerto, SoundEvents.BEACON_ACTIVATE, SoundSource.BLOCKS, 0.7f, 1.5f);
        }
    }

    /** Los paneles solares gigantes vienen en la estructura solo con su centro: aquí se les pone el resto. */
    private static void paneles(ServerLevel level, BoundingBox donde) {
        for (BlockPos p : BlockPos.betweenClosed(donde.minX(), donde.minY(), donde.minZ(), donde.maxX(), donde.maxY(), donde.maxZ()))
            if (level.getBlockState(p).getBlock() instanceof PanelGiganteBlock)
                for (int i = 0; i < 9; i++)
                    if (i != 4)
                        level.setBlock(PanelGiganteBlock.parte(p, i), VoltajeBlocks.PANEL_GIGANTE_PARTE.get().defaultBlockState().setValue(PanelGigantePartBlock.PARTE, i), Block.UPDATE_ALL);
    }

    /** Lo que se quita al abrir el paso: el puerto y las paredes de la base, nada más. */
    private static boolean pared(ServerLevel level, BlockPos p) {
        return level.getBlockState(p).is(PARED);
    }

    @Nullable
    static StructureTemplate plantilla(ServerLevel level, String nombre) {
        Optional<StructureTemplate> t = level.getStructureManager().get(VoltajeEspacio.rl(nombre));
        return t.orElse(null);
    }

    /**
     * Empieza a desplegar un módulo en ese puerto, que mira hacia fuera: uno nuevo, o el que se guardó con ese número. Devuelve lo que
     * lo impide, o null si todo va bien.
     */
    @Nullable
    public static String acoplar(ServerLevel level, BlockPos puerto, Direction hacia, String modulo, String guardado) {
        StructureTemplate t;
        Direction mira = Direction.SOUTH;
        BlockPos boca;
        if (guardado.isEmpty()) {
            t = plantilla(level, modulo);
            if (t == null)
                return "No existe ese módulo";
            boca = boca(t);
        } else {
            CompoundTag g = ModulosGuardados.de(level).leer(guardado);
            if (g == null)
                return "Este módulo ya se ha desplegado en otro sitio";
            t = new StructureTemplate();
            t.load(level.holderLookup(net.minecraft.core.registries.Registries.BLOCK), g.getCompound("Bloques"));
            mira = Direction.from2DDataValue(g.getInt("Mira"));
            boca = BlockPos.of(g.getLong("Boca"));
        }
        StructurePlaceSettings ajustes = new StructurePlaceSettings().setRotation(giro(mira, hacia)).setMirror(Mirror.NONE).setIgnoreEntities(guardado.isEmpty());
        Vec3i t0 = t.getSize();
        BlockPos origen = puerto.relative(hacia).subtract(StructureTemplate.calculateRelativePosition(ajustes, boca));
        BoundingBox caja = t.getBoundingBox(ajustes, origen);
        if (caja.minY() < level.getMinBuildHeight() || caja.maxY() >= level.getMaxBuildHeight())
            return "Ahí no cabe: se sale del mundo";
        if (ocupado(level, caja))
            return "Espera a que acabe el otro";
        for (BlockPos b : bloques(t)) {
            BlockPos p = StructureTemplate.calculateRelativePosition(ajustes, b).offset(origen);
            if (!level.isLoaded(p) || !level.getBlockState(p).canBeReplaced())
                return "No cabe: hay algo en " + p.toShortString();
        }
        DESPLIEGUES.add(new Despliegue(level, t, ajustes, origen, puerto.immutable(), hacia, mira.getAxis() == Direction.Axis.Z ? t0.getZ() : t0.getX(), guardado));
        return null;
    }

    /** El centro de la boca de un módulo de los que trae el mod. */
    static BlockPos boca(StructureTemplate t) {
        return BOCA.offset((t.getSize().getX() - 7) / 2, (t.getSize().getY() - 7) / 2, 0);
    }

    static Rotation giro(Direction de, Direction a) {
        for (Rotation r : Rotation.values())
            if (r.rotate(de) == a)
                return r;
        return Rotation.NONE;
    }

    /** Si ahí se está desplegando o plegando algo ahora mismo. */
    static boolean ocupado(ServerLevel level, BoundingBox caja) {
        for (Despliegue d : DESPLIEGUES)
            if (d.level == level && d.que.getBoundingBox(d.ajustes, d.origen).intersects(caja))
                return true;
        return Recogida.ocupado(level, caja);
    }

    /** Dónde tiene bloques de verdad una estructura, sin contar el aire. */
    private static List<BlockPos> bloques(StructureTemplate t) {
        CompoundTag tag = t.save(new CompoundTag());
        ListTag paleta = tag.getList("palette", Tag.TAG_COMPOUND);
        List<BlockPos> l = new ArrayList<>();
        for (Tag x : tag.getList("blocks", Tag.TAG_COMPOUND)) {
            CompoundTag b = (CompoundTag) x;
            String que = paleta.getCompound(b.getInt("state")).getString("Name");
            if (que.equals("minecraft:air"))
                continue;
            ListTag p = b.getList("pos", Tag.TAG_INT);
            BlockPos pos = new BlockPos(p.getInt(0), p.getInt(1), p.getInt(2));
            for (int i = 0; i < 9; i++)
                if (i == 4 || que.equals("voltaje:panel_solar_gigante"))
                    l.add(PanelGiganteBlock.parte(pos, i));
        }
        return l;
    }

    @SubscribeEvent
    public static void cadaTick(LevelTickEvent.Post event) {
        if (DESPLIEGUES.isEmpty() || event.getLevel().isClientSide)
            return;
        for (Iterator<Despliegue> it = DESPLIEGUES.iterator(); it.hasNext();) {
            Despliegue d = it.next();
            if (d.level == event.getLevel() && ++d.espera % PASO == 0 && d.avanzar())
                it.remove();
        }
    }

    /** Si se cierra el mundo a la mitad, se acaban de golpe. */
    @SubscribeEvent
    public static void alCerrar(ServerStoppingEvent event) {
        for (Despliegue d : DESPLIEGUES)
            while (!d.avanzar()) {
                // hasta la última rebanada
            }
        DESPLIEGUES.clear();
    }

    // ------------------------------------------------------------------ el núcleo

    /** Pone el núcleo de la estación, solo la primera vez. */
    public static void preparar(ServerLevel orbita) {
        Puesta p = orbita.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Puesta::new, Puesta::leer), "voltaje_espacio_estacion");
        if (p.puesta)
            return;
        StructureTemplate t = plantilla(orbita, "nucleo_estacion");
        if (t == null)
            return;
        p.puesta = true;
        p.setDirty();
        // el centro de la estructura, en el centro del núcleo; el atraque queda al norte
        BlockPos origen = Orbita.ATRAQUE.offset(-t.getSize().getX() / 2, -1, -4);
        StructurePlaceSettings ajustes = new StructurePlaceSettings().setIgnoreEntities(true);
        t.placeInWorld(orbita, origen, origen, ajustes, orbita.random, Block.UPDATE_ALL);
        paneles(orbita, t.getBoundingBox(ajustes, origen));
    }

    /** Pone una estructura en su sitio la primera vez que hace falta, y nunca más. */
    public static void unaVez(ServerLevel level, String cual, BlockPos origen) {
        Puesta p = level.getDataStorage().computeIfAbsent(new SavedData.Factory<>(Puesta::new, Puesta::leer), "voltaje_espacio_" + cual);
        StructureTemplate t = p.puesta ? null : plantilla(level, cual);
        if (t == null)
            return;
        p.puesta = true;
        p.setDirty();
        t.placeInWorld(level, origen, origen, new StructurePlaceSettings().setIgnoreEntities(true), level.random, Block.UPDATE_ALL);
    }

    /** Si el núcleo ya se ha puesto en este mundo: así, si alguien lo desmonta, no vuelve a salir. */
    private static class Puesta extends SavedData {
        boolean puesta = false;

        static Puesta leer(CompoundTag tag, HolderLookup.Provider registries) {
            Puesta p = new Puesta();
            p.puesta = tag.getBoolean("Puesta");
            return p;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            tag.putBoolean("Puesta", puesta);
            return tag;
        }
    }
}
