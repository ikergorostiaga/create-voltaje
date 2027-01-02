ride @a[limit=1] dismount
clear @a
effect clear @a
kill @e[tag=bicho]
kill @e[type=item]
gamemode survival @a
execute as @a run voltaje_enjambre ser @s nuevo
execute as @a run voltaje_enjambre ser @s alien ya
time set 4000
fill 64 -60 10 92 -54 46 air
fill 69 -60 22 88 -60 38 voltaje_enjambre:manto
fill 72 -60 18 85 -60 21 voltaje_enjambre:manto
fill 69 -60 34 70 -60 38 air
fill 86 -60 35 88 -60 38 air
fill 69 -60 37 72 -60 38 air
fill 72 -60 18 73 -60 18 air
fill 84 -60 18 85 -60 19 air
setblock 78 -60 32 voltaje_enjambre:nido{Nivel:3,Masa:760f,Energia:200000,Color:3991807,Ajustes:15,Despensa:[{Que:{id:"minecraft:iron_ingot",count:1},N:640},{Que:{id:"minecraft:gold_ingot",count:1},N:212},{Que:{id:"minecraft:copper_ingot",count:1},N:380},{Que:{id:"create:andesite_alloy",count:1},N:96},{Que:{id:"minecraft:oak_log",count:1},N:128},{Que:{id:"minecraft:raw_gold",count:1},N:64},{Que:{id:"minecraft:coal",count:1},N:300},{Que:{id:"minecraft:diamond",count:1},N:17},{Que:{id:"minecraft:redstone",count:1},N:1450},{Que:{id:"minecraft:cobblestone",count:1},N:2300},{Que:{id:"minecraft:lapis_lazuli",count:1},N:88},{Que:{id:"create:zinc_ingot",count:1},N:75},{Que:{id:"minecraft:andesite",count:1},N:200},{Que:{id:"voltaje:lingote_acero",count:1},N:48},{Que:{id:"minecraft:emerald",count:1},N:6},{Que:{id:"minecraft:glass",count:1},N:64}]}
data modify block 78 -60 32 Dueno set from entity @p UUID
setblock 78 -60 19 create:fluid_tank
setblock 70 -60 27 voltaje_enjambre:extractor{Crecido:120,Mineral:0}
setblock 78 -60 20 voltaje_enjambre:manantial{Crecido:120,Liquido:1}
setblock 86 -60 27 voltaje_enjambre:fabrica{Crecido:120,Encargos:[{Que:"create:precision_mechanism",N:16},{Que:"minecraft:beacon",N:1},{Que:"minecraft:torch",N:64,Mantiene:1b},{Que:"create:mechanical_press",N:2}]}
item replace entity @a hotbar.0 with voltaje_enjambre:extractor
item replace entity @a hotbar.1 with air
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre materia @s todas 90
execute as @a run voltaje_enjambre masa @s 300
tp @a 78.5 -60 23 0 32
schedule function escena:e781a 6s
