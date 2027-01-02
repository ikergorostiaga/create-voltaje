ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
kill @e[type=voltaje_enjambre:hija]
kill @e[type=voltaje_enjambre:rival]
kill @e[type=voltaje_enjambre:cria]
kill @e[type=voltaje_enjambre:base_andante]
fill 64 -60 10 92 -46 46 air
fill 64 -45 10 92 -40 46 air
fill 70 -60 24 86 -60 40 voltaje_enjambre:manto
fill 73 -60 21 83 -60 43 voltaje_enjambre:manto
setblock 78 -60 32 voltaje_enjambre:nido{Nivel:4,Masa:1200f,Energia:400000,Color:3991807,Ajustes:15,Despensa:[{Que:{id:"minecraft:iron_ingot",count:1},N:640},{Que:{id:"minecraft:gold_ingot",count:1},N:212},{Que:{id:"minecraft:copper_ingot",count:1},N:380},{Que:{id:"create:andesite_alloy",count:1},N:96},{Que:{id:"minecraft:oak_log",count:1},N:128},{Que:{id:"minecraft:raw_gold",count:1},N:64},{Que:{id:"minecraft:coal",count:1},N:300},{Que:{id:"minecraft:diamond",count:1},N:17},{Que:{id:"minecraft:redstone",count:1},N:1450},{Que:{id:"minecraft:cobblestone",count:1},N:2300},{Que:{id:"minecraft:lapis_lazuli",count:1},N:88},{Que:{id:"create:zinc_ingot",count:1},N:75},{Que:{id:"minecraft:andesite",count:1},N:200},{Que:{id:"voltaje:lingote_acero",count:1},N:48},{Que:{id:"minecraft:emerald",count:1},N:6},{Que:{id:"minecraft:glass",count:1},N:64}]}
data modify block 78 -60 32 Dueno set from entity @p UUID
setblock 72 -60 28 voltaje_enjambre:trono{Crecido:200,Quiere:[I;2,2,2]}
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre materia @s todas 900
execute as @a run voltaje_enjambre masa @s 300
setblock 70 -63 26 iron_ore
setblock 71 -63 26 gold_ore
setblock 72 -63 25 diamond_ore
setblock 73 -63 26 copper_ore
setblock 74 -63 27 iron_ore
gamemode spectator @a
tp @a 72.5 -58.4 22.4 0 4
schedule function escena:e786a 6s
