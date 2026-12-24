# un segundo de caída: en la Luna baja mucho menos
execute store result score #luna prueba run data get entity @e[tag=cae,limit=1] Pos[1] 10
execute store result score #tierra prueba run data get entity @e[tag=caet,limit=1] Pos[1] 10
# (en la Luna empieza en 240 y en la Tierra en -40)
scoreboard players remove #luna prueba 2400
scoreboard players add #tierra prueba 400
execute store result storage prueba:luna l int 1 run scoreboard players get #luna prueba
execute store result storage prueba:luna t int 1 run scoreboard players get #tierra prueba
function prueba:luna_decir with storage prueba:luna
execute if score #luna prueba matches -30..-5 run say OK en la Luna las cosas caen despacio
execute unless score #luna prueba matches -30..-5 run say FALLO en la Luna las cosas caen despacio
execute if score #tierra prueba matches ..-55 run say OK y en la Tierra, como siempre
execute unless score #tierra prueba matches ..-55 run say FALLO y en la Tierra, como siempre
