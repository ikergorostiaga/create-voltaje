data get block 706 -60 706 Progreso
execute as @e[type=voltaje:quimera] run data get entity @s Health
execute if entity @e[type=voltaje:quimera,x=702,y=-61,z=707,dx=9,dy=4,dz=9,nbt={Cuerpo:"minecraft:horse",Gen:"minecraft:phantom",Montura:1b}] run say OK el laboratorio cría una quimera
execute unless entity @e[type=voltaje:quimera,x=702,y=-61,z=707,dx=9,dy=4,dz=9,nbt={Cuerpo:"minecraft:horse",Gen:"minecraft:phantom",Montura:1b}] run say FALLO el laboratorio cría una quimera
execute as @e[type=voltaje:quimera,x=702,y=-61,z=707,dx=9,dy=4,dz=9] store result score #q prueba run data get entity @s Health
execute if score #q prueba matches 44 run say OK una montura tiene más vida
execute unless score #q prueba matches 44 run say FALLO una montura tiene más vida
execute as @e[tag=gfuego] store result score #q prueba run data get entity @s Health
execute as @e[tag=gfuego] store result score #q2 prueba run attribute @s minecraft:generic.max_health get
execute if score #q prueba = #q2 prueba run tag @e[tag=gfuego] add gsana
execute if entity @e[tag=gfuego,x=718,y=-61,z=702,dx=8,dy=3,dz=8,tag=gsana] run say OK la de fuego pisa la lava sin quemarse
execute unless entity @e[tag=gfuego,x=718,y=-61,z=702,dx=8,dy=3,dz=8,tag=gsana] run say FALLO la de fuego pisa la lava sin quemarse
execute if entity @e[tag=gpelea] run say OK la explosiva no se hace daño a sí misma
execute unless entity @e[tag=gpelea] run say FALLO la explosiva no se hace daño a sí misma
execute store result score #q prueba run data get entity @e[tag=gmalo,limit=1] Health
execute unless entity @e[tag=gmalo] run scoreboard players set #q prueba 0
execute if score #q prueba matches ..15 run say OK y le da a quien la ataca
execute unless score #q prueba matches ..15 run say FALLO y le da a quien la ataca
execute if entity @e[type=item,x=727,y=-61,z=727,dx=7,dy=3,dz=7] run say OK la de granja deja algo
execute unless entity @e[type=item,x=727,y=-61,z=727,dx=7,dy=3,dz=7] run say FALLO la de granja deja algo
execute if data entity @e[tag=gbodega,limit=1] {Bodega:[{id:"minecraft:diamond"}]} run say OK la de bodega guarda sus cosas
execute unless data entity @e[tag=gbodega,limit=1] {Bodega:[{id:"minecraft:diamond"}]} run say FALLO la de bodega guarda sus cosas
setblock 707 -58 706 air
kill @e[type=voltaje:quimera]
schedule function prueba:genetica_fin 1s
