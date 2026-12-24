execute in voltaje_espacio:luna if block 5 221 5 voltaje_espacio:generador_oxigeno[activa=true] run say OK el generador de oxígeno está en marcha
execute in voltaje_espacio:luna unless block 5 221 5 voltaje_espacio:generador_oxigeno[activa=true] run say FALLO el generador de oxígeno está en marcha
execute if entity @e[tag=aire,nbt={Health:20.0f}] run say OK dentro de la burbuja se respira
execute unless entity @e[tag=aire,nbt={Health:20.0f}] run say FALLO dentro de la burbuja se respira
execute unless entity @e[tag=vacio,nbt={Health:20.0f}] run say OK fuera de la burbuja no hay aire
execute if entity @e[tag=vacio,nbt={Health:20.0f}] run say FALLO fuera de la burbuja no hay aire
execute if entity @e[tag=muerto,nbt={Health:20.0f}] run say OK a los muertos vivientes les da igual
execute unless entity @e[tag=muerto,nbt={Health:20.0f}] run say FALLO a los muertos vivientes les da igual
execute in voltaje_espacio:luna if block 24 221 5 voltaje_espacio:generador_helio[activa=true] run say OK el generador de helio-3 está en marcha
execute in voltaje_espacio:luna unless block 24 221 5 voltaje_espacio:generador_helio[activa=true] run say FALLO el generador de helio-3 está en marcha
execute in voltaje_espacio:luna if block 25 221 5 voltaje_espacio:generador_gravedad[activa=true] run say OK y da energía al de gravedad
execute in voltaje_espacio:luna unless block 25 221 5 voltaje_espacio:generador_gravedad[activa=true] run say FALLO y da energía al de gravedad
execute store result score #a prueba run attribute @e[tag=vacio,limit=1] minecraft:generic.gravity get 10000
execute unless entity @e[tag=vacio] store result score #a prueba run attribute @e[tag=muerto,limit=1] minecraft:generic.gravity get 10000
execute store result score #b prueba run attribute @e[tag=normal,limit=1] minecraft:generic.gravity get 10000
execute store result score #c prueba run attribute @e[tag=cero,limit=1] minecraft:generic.gravity get 10000
execute if score #a prueba matches 130..140 run say OK en la Luna la gravedad es la sexta parte
execute unless score #a prueba matches 130..140 run say FALLO en la Luna la gravedad es la sexta parte
execute if score #b prueba matches 795..805 run say OK junto al generador, la normal
execute unless score #b prueba matches 795..805 run say FALLO junto al generador, la normal
execute if score #c prueba matches -1..1 run say OK y en la Tierra, gravedad cero
execute unless score #c prueba matches -1..1 run say FALLO y en la Tierra, gravedad cero
execute store result score #r prueba run execute in voltaje_espacio:luna run fill -28 40 -28 -12 110 -12 gold_block replace voltaje_espacio:roca_meteorito
execute if score #r prueba matches 1.. run say OK el meteorito deja su roca en un cráter
execute unless score #r prueba matches 1.. run say FALLO el meteorito deja su roca en un cráter
execute store result score #n prueba run execute in voltaje_espacio:luna run fill 0 220 0 31 220 31 voltaje_espacio:regolito_oscuro replace voltaje_espacio:regolito
execute if score #n prueba matches 1024 run say OK la burbuja para los meteoritos
execute unless score #n prueba matches 1024 run say FALLO la burbuja para los meteoritos
execute in voltaje_espacio:luna if block 3 221 28 voltaje_espacio:bandera run say OK la bandera sigue en pie
execute in voltaje_espacio:luna unless block 3 221 28 voltaje_espacio:bandera run say FALLO la bandera sigue en pie
scoreboard players set #m prueba 0
execute store result score #q prueba run execute in voltaje_espacio:luna run fill -32 1 -32 -1 32 -1 voltaje_espacio:piedra_lunar replace voltaje_espacio:mena_titanio
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:luna run fill -32 33 -32 -1 64 -1 voltaje_espacio:piedra_lunar replace voltaje_espacio:mena_titanio
scoreboard players operation #m prueba += #q prueba
execute if score #m prueba matches 5.. run say OK en la roca hay titanio
execute unless score #m prueba matches 5.. run say FALLO en la roca hay titanio
scoreboard players set #m prueba 0
execute store result score #q prueba run execute in voltaje_espacio:luna run fill -32 1 -32 -1 32 -1 voltaje_espacio:piedra_lunar replace voltaje_espacio:mena_hierro_lunar
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:luna run fill -32 33 -32 -1 64 -1 voltaje_espacio:piedra_lunar replace voltaje_espacio:mena_hierro_lunar
scoreboard players operation #m prueba += #q prueba
execute if score #m prueba matches 5.. run say OK en la roca hay hierro
execute unless score #m prueba matches 5.. run say FALLO en la roca hay hierro
scoreboard players set #m prueba 0
execute store result score #q prueba run execute in voltaje_espacio:luna run fill -32 1 -32 -1 32 -1 voltaje_espacio:piedra_lunar replace voltaje_espacio:mena_litio_lunar
scoreboard players operation #m prueba += #q prueba
execute store result score #q prueba run execute in voltaje_espacio:luna run fill -32 33 -32 -1 64 -1 voltaje_espacio:piedra_lunar replace voltaje_espacio:mena_litio_lunar
scoreboard players operation #m prueba += #q prueba
execute if score #m prueba matches 5.. run say OK en la roca hay litio
execute unless score #m prueba matches 5.. run say FALLO en la roca hay litio
execute in voltaje_espacio:luna run place structure voltaje_espacio:base_lunar 16 0 48
execute store result score #q prueba run execute in voltaje_espacio:luna run fill -4 40 28 40 55 72 barrel replace gold_ore
execute in voltaje_espacio:luna run locate structure voltaje_espacio:base_lunar
execute in voltaje_espacio:luna run locate biome voltaje_espacio:mar_lunar
execute in voltaje_espacio:luna run locate biome voltaje_espacio:tierras_altas
execute in voltaje_espacio:luna store success score #q prueba run locate structure voltaje_espacio:base_lunar
execute if score #q prueba matches 1 run say OK hay bases abandonadas cerca
execute unless score #q prueba matches 1 run say FALLO hay bases abandonadas cerca
