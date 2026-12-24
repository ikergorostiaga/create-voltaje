execute if entity @e[tag=mdentro,nbt={Health:20.0f}] run say OK en una base de Marte se respira
execute unless entity @e[tag=mdentro,nbt={Health:20.0f}] run say FALLO en una base de Marte se respira
execute unless entity @e[tag=mvacio,nbt={Health:20.0f}] run say OK en Marte tampoco hay aire
execute if entity @e[tag=mvacio,nbt={Health:20.0f}] run say FALLO en Marte tampoco hay aire
execute store result score #a prueba run attribute @e[tag=mpesa,limit=1] minecraft:generic.gravity get 10000
execute if score #a prueba matches 300..308 run say OK en Marte se pesa la tercera parte
execute unless score #a prueba matches 300..308 run say FALLO en Marte se pesa la tercera parte
scoreboard players set #m prueba 0
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -64 -33 32 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -64 -33 64 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -64 -1 32 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -64 -1 64 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -32 -33 32 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -32 -33 64 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -32 -1 32 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -32 -1 64 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_hematites
scoreboard players operation #m prueba += #q prueba
execute if score #m prueba matches 3.. run say OK en la roca de Marte hay hierro
execute unless score #m prueba matches 3.. run say FALLO en la roca de Marte hay hierro
tellraw @a {"score":{"name":"#m","objective":"prueba"}}
scoreboard players set #m prueba 0
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -64 -33 32 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -64 -33 64 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -64 -1 32 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -64 -1 64 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -32 -33 32 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -32 -33 64 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -32 -1 32 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -32 -1 64 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_wolframio
scoreboard players operation #m prueba += #q prueba
execute if score #m prueba matches 3.. run say OK en la roca de Marte hay wolframio
execute unless score #m prueba matches 3.. run say FALLO en la roca de Marte hay wolframio
tellraw @a {"score":{"name":"#m","objective":"prueba"}}
scoreboard players set #m prueba 0
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -64 -33 32 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -64 -33 64 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -64 -1 32 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -64 -1 64 -33 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -32 -33 32 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -32 -33 64 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -32 -1 32 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -32 -1 64 -1 voltaje_espacio:roca_marciana replace voltaje_espacio:mena_olivino
scoreboard players operation #m prueba += #q prueba
execute if score #m prueba matches 3.. run say OK en la roca de Marte hay olivino
execute unless score #m prueba matches 3.. run say FALLO en la roca de Marte hay olivino
tellraw @a {"score":{"name":"#m","objective":"prueba"}}
scoreboard players set #m prueba 0
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -64 -33 32 -33 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -64 -33 64 -33 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -64 -1 32 -33 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -64 -1 64 -33 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 1 -32 -33 32 -1 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -64 33 -32 -33 64 -1 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 1 -32 -1 32 -1 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:marte run fill -32 33 -32 -1 64 -1 air replace minecraft:packed_ice
scoreboard players operation #m prueba += #q prueba
execute if score #m prueba matches 5.. run say OK y hielo enterrado
execute unless score #m prueba matches 5.. run say FALLO y hielo enterrado
execute in voltaje_espacio:marte run locate biome voltaje_espacio:dunas_marcianas
execute in voltaje_espacio:marte run locate biome voltaje_espacio:mesetas_marcianas
execute in voltaje_espacio:marte run locate biome voltaje_espacio:canon_marciano
execute in voltaje_espacio:marte run locate biome voltaje_espacio:volcan_marciano
execute in voltaje_espacio:marte run locate biome voltaje_espacio:hielos_marcianos
execute in voltaje_espacio:marte run locate structure voltaje_espacio:colonia_marciana
execute store success score #q prueba run execute in voltaje_espacio:marte run locate structure voltaje_espacio:colonia_marciana
execute if score #q prueba matches 1 run say OK cerca hay una colonia abandonada
execute unless score #q prueba matches 1 run say FALLO cerca hay una colonia abandonada
execute in voltaje_espacio:marte run locate structure voltaje_espacio:sonda_marciana
execute store success score #q prueba run execute in voltaje_espacio:marte run locate structure voltaje_espacio:sonda_marciana
execute if score #q prueba matches 1 run say OK cerca hay sondas estrelladas
execute unless score #q prueba matches 1 run say FALLO cerca hay sondas estrelladas
execute in voltaje_espacio:marte run voltaje_espacio tormenta 60
