package com.voltaje.jurasico;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.voltaje.jurasico.dino.DinoEntity;
import com.voltaje.jurasico.dino.Especie;
import com.voltaje.jurasico.item.AdnDinoItem;
import com.voltaje.jurasico.item.DardoEntity;
import com.voltaje.jurasico.item.HuevoItem;
import com.voltaje.jurasico.laboratorio.LimpiadoraBlockEntity;
import com.voltaje.jurasico.parque.PosteBlockEntity;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.coordinates.BlockPosArgument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

/** Para operadores: /voltaje_jurasico revisar (que los datos estén completos), probar (domar, ensillar, criar...) y arreglar poste. */
@EventBusSubscriber(modid = VoltajeJurasico.MOD_ID)
public final class ComandoJurasico {

    private ComandoJurasico() {
    }

    @SubscribeEvent
    public static void ordenes(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal(VoltajeJurasico.MOD_ID).requires(s -> s.hasPermission(2))
                .then(Commands.literal("revisar").executes(ComandoJurasico::revisar))
                .then(Commands.literal("probar").executes(ComandoJurasico::probar))
                .then(Commands.literal("domar").then(Commands.argument("quien", EntityArgument.entity()).then(Commands.argument("jugador", EntityArgument.player()).executes(c -> {
                    if (!(EntityArgument.getEntity(c, "quien") instanceof DinoEntity d))
                        return 0;
                    d.tame(EntityArgument.getPlayer(c, "jugador"));
                    return 1;
                }))))
                // 70 muerde, 71 ruge, 72 su poder, 73 come
                .then(Commands.literal("gesto").then(Commands.argument("quien", EntityArgument.entity()).then(Commands.argument("cual", IntegerArgumentType.integer(70, 74)).executes(c -> {
                    if (!(EntityArgument.getEntity(c, "quien") instanceof DinoEntity d))
                        return 0;
                    d.gestoATodos((byte) IntegerArgumentType.getInteger(c, "cual"));
                    return 1;
                }))))
                .then(Commands.literal("arreglar").then(Commands.argument("poste", BlockPosArgument.blockPos()).executes(c -> {
                    ServerLevel sl = c.getSource().getLevel();
                    if (!(sl.getBlockEntity(BlockPosArgument.getLoadedBlockPos(c, "poste")) instanceof PosteBlockEntity e))
                        return 0;
                    ItemStack s = new ItemStack(Items.CHAIN, 8);
                    e.arreglar(s, FakePlayerFactory.getMinecraft(sl));
                    return 8 - s.getCount();
                }))));
    }

    private static int decir(CommandContext<CommandSourceStack> c, List<String> fallos) {
        for (String f : fallos) {
            c.getSource().sendFailure(Component.literal(f));
            // desde una función no se ve la respuesta: que quede en el log
            com.mojang.logging.LogUtils.getLogger().warn("Jurásico: {}", f);
        }
        c.getSource().sendSuccess(() -> Component.literal(fallos.isEmpty() ? "Jurásico: todo bien" : "Jurásico: " + fallos.size() + " fallos"), false);
        return fallos.size();
    }

    private static int revisar(CommandContext<CommandSourceStack> c) {
        ServerLevel sl = c.getSource().getLevel();
        var reg = c.getSource().registryAccess();
        List<String> fallos = new ArrayList<>();
        for (Item i : new Item[] { JurasicoBlocks.LIMPIADORA.asItem(), JurasicoBlocks.SECUENCIADOR.asItem(), JurasicoBlocks.INCUBADORA.asItem(), JurasicoBlocks.POSTE.asItem(), JurasicoBlocks.PUERTA.asItem(),
                JurasicoBlocks.COMEDERO.asItem(), JurasicoItems.RIFLE.get(), JurasicoItems.DARDO.get(), JurasicoItems.SILLA.get(), JurasicoItems.CARNE_ASADA.get() })
            if (sl.getRecipeManager().getRecipes().stream().noneMatch(r -> r.value().getResultItem(reg).is(i)))
                fallos.add(BuiltInRegistries.ITEM.getKey(i) + " no se puede fabricar");
        for (String n : new String[] { "chests/coche", "chests/laboratorio", "chests/torre", "chests/yacimiento" }) {
            int hay = 0;
            for (int k = 0; k < 20; k++)
                hay += tabla(sl, n).getRandomItems(new LootParams.Builder(sl).withParameter(LootContextParams.ORIGIN, c.getSource().getPosition()).create(LootContextParamSets.CHEST)).size();
            if (hay < 40)
                fallos.add("el cofre " + n + " sale casi vacío: " + hay);
        }
        if (tabla(sl, "archaeology/yacimiento").equals(LootTable.EMPTY))
            fallos.add("la arena sospechosa no da nada");
        for (Especie e : Especie.values())
            if (tabla(sl, "entities/" + e.id).equals(LootTable.EMPTY))
                fallos.add(e.id + " no suelta nada");
        // las estructuras y los fósiles, con biomas donde salir
        for (String n : new String[] { "parque_abandonado", "yacimiento" }) {
            var e = reg.registryOrThrow(Registries.STRUCTURE).get(VoltajeJurasico.rl(n));
            if (e == null || e.biomes().size() < 5 || reg.registryOrThrow(Registries.STRUCTURE_SET).stream().noneMatch(q -> q.structures().stream().anyMatch(w -> w.structure().value() == e)))
                fallos.add("la estructura " + n + " no puede salir en el mundo");
        }
        for (var par : List.of(java.util.Map.entry(Biomes.PLAINS, "fosiles"), java.util.Map.entry(Biomes.DESERT, "fosiles_arena"), java.util.Map.entry(Biomes.COLD_OCEAN, "fosiles_mar"), java.util.Map.entry(Biomes.PLAINS, "ambar"),
                java.util.Map.entry(Biomes.JUNGLE, "ambar_selva"))) {
            var f = reg.registryOrThrow(Registries.PLACED_FEATURE).get(VoltajeJurasico.rl(par.getValue()));
            if (f == null || !reg.registryOrThrow(Registries.BIOME).getOrThrow(par.getKey()).getGenerationSettings().hasFeature(f))
                fallos.add(par.getValue() + " no sale en " + par.getKey().location());
        }
        return decir(c, fallos);
    }

    private static LootTable tabla(ServerLevel sl, String n) {
        return sl.getServer().reloadableRegistries().getLootTable(ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath(VoltajeJurasico.MOD_ID, n)));
    }

    private static DinoEntity uno(ServerLevel sl, Vec3 v, Especie e, int crecido) {
        DinoEntity d = e.tipo().create(sl);
        d.setPos(v);
        d.setNoAi(true);
        d.ponerCrecido(crecido);
        d.setHealth(d.getMaxHealth());
        sl.addFreshEntity(d);
        return d;
    }

    private static void dar(DinoEntity d, FakePlayer p, ItemStack s) {
        p.setItemInHand(InteractionHand.MAIN_HAND, s);
        d.mobInteract(p, InteractionHand.MAIN_HAND);
    }

    private static int probar(CommandContext<CommandSourceStack> c) {
        ServerLevel sl = c.getSource().getLevel();
        Vec3 v = c.getSource().getPosition();
        FakePlayer p = FakePlayerFactory.getMinecraft(sl);
        p.setPos(v.add(3, 0, 0));
        List<String> fallos = new ArrayList<>();
        // lo que sale de cada fósil
        Set<Especie> tierra = EnumSet.noneOf(Especie.class), mar = EnumSet.noneOf(Especie.class), ambar = EnumSet.noneOf(Especie.class);
        for (int n = 0; n < 400; n++)
            for (var par : List.of(java.util.Map.entry(JurasicoItems.FOSIL.asStack(), tierra), java.util.Map.entry(JurasicoItems.FOSIL_MARINO.asStack(), mar), java.util.Map.entry(JurasicoItems.AMBAR.asStack(), ambar)))
                for (ItemStack s : LimpiadoraBlockEntity.sacar(par.getKey(), sl.random))
                    if (AdnDinoItem.especie(s) != null)
                        par.getValue().add(AdnDinoItem.especie(s));
        if (tierra.size() != 7 || mar.size() != 2 || ambar.size() != 9 || tierra.stream().anyMatch(mar::contains))
            fallos.add("los fósiles dan " + tierra + ", " + mar + " y " + ambar);
        // dormirlo con dardos y ganárselo
        DinoEntity t = uno(sl, v, Especie.TRICERATOPS, 100);
        dar(t, p, new ItemStack(Items.WHEAT));
        if (t.isTame())
            fallos.add("se deja domar despierto");
        for (int n = 1; n <= Especie.TRICERATOPS.dardos; n++) {
            if (t.dormido())
                fallos.add("se duerme con " + (n - 1) + " dardos");
            t.dardo(p);
        }
        if (!t.dormido())
            fallos.add("no se duerme con " + Especie.TRICERATOPS.dardos + " dardos");
        int bocados = 0;
        while (!t.isTame() && bocados++ < 60)
            dar(t, p, new ItemStack(Items.WHEAT));
        if (!t.isOwnedBy(p) || bocados < 3)
            fallos.add("domado: " + t.isTame() + " con " + bocados + " bocados");
        t.despertar();
        dar(t, p, JurasicoItems.SILLA.asStack());
        if (!t.ensillado() || !p.getMainHandItem().isEmpty())
            fallos.add("no se le puede poner la silla");
        dar(t, p, new ItemStack(Items.SHEARS));
        if (t.ensillado())
            fallos.add("las tijeras no le quitan la silla");
        // una cría no lleva silla
        DinoEntity cria = uno(sl, v.add(0, 0, 6), Especie.RAPTOR, 20);
        cria.tame(p);
        dar(cria, p, JurasicoItems.SILLA.asStack());
        if (cria.ensillado() || !cria.isBaby())
            fallos.add("una cría se deja poner la silla");
        // dos adultos bien comidos ponen un huevo
        DinoEntity a = uno(sl, v.add(0, 0, 8), Especie.RAPTOR, 100), b = uno(sl, v.add(0, 0, 8), Especie.RAPTOR, 100);
        for (DinoEntity d : List.of(a, b)) {
            d.tame(p);
            d.ponerSaciado(100);
            dar(d, p, new ItemStack(Items.BEEF));
        }
        if (!a.canMate(b))
            fallos.add("dos raptores bien comidos no se gustan");
        a.spawnChildFromBreeding(sl, b);
        if (sl.getEntitiesOfClass(ItemEntity.class, new AABB(a.blockPosition()).inflate(4), i -> HuevoItem.especie(i.getItem()) == Especie.RAPTOR).size() != 1)
            fallos.add("no han puesto un huevo de raptor");
        // muerto de hambre no conoce ni a su dueño
        if (a.enemigo(p))
            fallos.add("un raptor comido ataca a su dueño");
        a.ponerSaciado(0);
        if (!a.enemigo(p))
            fallos.add("un raptor muerto de hambre no ataca a su dueño");
        // el rifle
        p.getInventory().clearContent();
        p.setItemInHand(InteractionHand.MAIN_HAND, JurasicoItems.rifleLleno());
        p.getInventory().setItem(9, JurasicoItems.DARDO.asStack(4));
        p.getMainHandItem().use(sl, p, InteractionHand.MAIN_HAND);
        if (sl.getEntitiesOfClass(DardoEntity.class, p.getBoundingBox().inflate(6)).isEmpty() || p.getInventory().getItem(9).getCount() != 3)
            fallos.add("el rifle no dispara, o no gasta el dardo");
        sl.getEntitiesOfClass(DardoEntity.class, p.getBoundingBox().inflate(6)).forEach(DardoEntity::discard);
        for (DinoEntity d : List.of(t, cria, a, b))
            d.discard();
        sl.getEntitiesOfClass(ItemEntity.class, new AABB(v, v).inflate(14)).forEach(ItemEntity::discard);
        p.getInventory().clearContent();
        return decir(c, fallos);
    }
}
