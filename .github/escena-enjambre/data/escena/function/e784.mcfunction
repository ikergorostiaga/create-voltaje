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
setblock 70 -60 27 voltaje_enjambre:extractor{Crecido:200,Mineral:0}
setblock 78 -60 20 voltaje_enjambre:manantial{Crecido:200,Liquido:1}
setblock 86 -60 27 voltaje_enjambre:fabrica{Crecido:200,Encargos:[{Que:"create:precision_mechanism",N:16},{Que:"minecraft:beacon",N:1},{Que:"minecraft:torch",N:64,Mantiene:1b},{Que:"create:mechanical_press",N:2}]}
fill 65 -60 14 91 -58 14 voltaje_enjambre:muro_vivo
fill 65 -60 15 65 -58 26 voltaje_enjambre:muro_vivo
fill 91 -60 15 91 -58 26 voltaje_enjambre:muro_vivo
fill 77 -60 14 79 -58 14 voltaje_enjambre:puerta_viva[axis=z]
data modify block 77 -60 14 Dueno set from entity @p UUID
data modify block 77 -59 14 Dueno set from entity @p UUID
data modify block 77 -58 14 Dueno set from entity @p UUID
data modify block 78 -60 14 Dueno set from entity @p UUID
data modify block 78 -59 14 Dueno set from entity @p UUID
data modify block 78 -58 14 Dueno set from entity @p UUID
data modify block 79 -60 14 Dueno set from entity @p UUID
data modify block 79 -59 14 Dueno set from entity @p UUID
data modify block 79 -58 14 Dueno set from entity @p UUID
data merge block 78 -60 32 {Muros:[L;17867064012740L,17867064012741L,17867064012742L,18141941919684L,18141941919685L,18141941919686L,18416819826628L,18416819826629L,18416819826630L,18691697733572L,18691697733573L,18691697733574L,18966575640516L,18966575640517L,18966575640518L,19241453547460L,19241453547461L,19241453547462L,19516331454404L,19516331454405L,19516331454406L,19791209361348L,19791209361349L,19791209361350L,20066087268292L,20066087268293L,20066087268294L,20340965175236L,20340965175237L,20340965175238L,20615843082180L,20615843082181L,20615843082182L,20890720989124L,20890720989125L,20890720989126L,21990232616900L,21990232616901L,21990232616902L,22265110523844L,22265110523845L,22265110523846L,22539988430788L,22539988430789L,22539988430790L,22814866337732L,22814866337733L,22814866337734L,23089744244676L,23089744244677L,23089744244678L,23364622151620L,23364622151621L,23364622151622L,23639500058564L,23639500058565L,23639500058566L,23914377965508L,23914377965509L,23914377965510L,24189255872452L,24189255872453L,24189255872454L,24464133779396L,24464133779397L,24464133779398L,24739011686340L,24739011686341L,24739011686342L,25013889593284L,25013889593285L,25013889593286L,17867064016836L,17867064016837L,17867064016838L,17867064020932L,17867064020933L,17867064020934L,17867064025028L,17867064025029L,17867064025030L,17867064029124L,17867064029125L,17867064029126L,17867064033220L,17867064033221L,17867064033222L,17867064037316L,17867064037317L,17867064037318L,17867064041412L,17867064041413L,17867064041414L,17867064045508L,17867064045509L,17867064045510L,17867064049604L,17867064049605L,17867064049606L,17867064053700L,17867064053701L,17867064053702L,17867064057796L,17867064057797L,17867064057798L,17867064061892L,17867064061893L,17867064061894L,25013889597380L,25013889597381L,25013889597382L,25013889601476L,25013889601477L,25013889601478L,25013889605572L,25013889605573L,25013889605574L,25013889609668L,25013889609669L,25013889609670L,25013889613764L,25013889613765L,25013889613766L,25013889617860L,25013889617861L,25013889617862L,25013889621956L,25013889621957L,25013889621958L,25013889626052L,25013889626053L,25013889626054L,25013889630148L,25013889630149L,25013889630150L,25013889634244L,25013889634245L,25013889634246L,25013889638340L,25013889638341L,25013889638342L,25013889642436L,25013889642437L,25013889642438L,21165598896068L,21165598896069L,21165598896070L,21440476803012L,21440476803013L,21440476803014L,21715354709956L,21715354709957L,21715354709958L],MurosQue:[B;0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,0b,2b,2b,2b,2b,2b,2b,2b,2b,2b]}
setblock 74 -60 26 voltaje_enjambre:estomago{Crecido:200}
setblock 74 -60 19 voltaje_enjambre:tentaculo{Crecido:200}
setblock 82 -60 19 voltaje_enjambre:escupidor{Crecido:200}
setblock 74 -60 41 chest{Items:[{Slot:0b,id:"raw_iron",count:64},{Slot:1b,id:"raw_copper",count:64},{Slot:2b,id:"coal",count:64},{Slot:3b,id:"raw_gold",count:64}]}
setblock 80 -53 47 chest{Items:[]}
setblock 89 -60 20 chest{Items:[{Slot:0b,id:"oak_log",count:64},{Slot:1b,id:"cobblestone",count:64},{Slot:2b,id:"wheat",count:64}]}
setblock 89 -60 38 chest{Items:[]}
setblock 82 -60 26 voltaje_enjambre:hormiguero{Crecido:200,Filas:[{De:20340965285828L,A:21990232752075L,Cara:1b,CaraA:1b,MuestraDe:{id:"minecraft:chest",count:1},MuestraA:{id:"minecraft:chest",count:1},Activa:1b},{De:24464133803972L,A:24464133877700L,Cara:1b,CaraA:1b,MuestraDe:{id:"minecraft:chest",count:1},MuestraA:{id:"minecraft:chest",count:1},Activa:1b}]}
clear @a
execute as @a run voltaje_enjambre habilidad @s todas 9
execute as @a run voltaje_enjambre materia @s todas 90
execute as @a run voltaje_enjambre masa @s 300
summon husk 76.5 -60 10.5 {Tags:["bicho"],NoAI:1b,Health:20f,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.max_health",base:20}]}
summon husk 86.5 -60 8.5 {Tags:["bicho"],NoAI:1b,Health:20f,Rotation:[180f,0f],attributes:[{id:"minecraft:generic.max_health",base:20}]}
tp @a 78.5 -60 29 0 20
schedule function escena:e784a 7s
