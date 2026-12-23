execute if entity @e[type=voltaje_defensa:bomba_dirigible] run scoreboard players set bomba prueba 1
# el núcleo se cura todo el rato: si cae antes de mirar, la oleada se acaba y el Dirigible se va
execute store result score vida prueba run data get block 0 -60 0 Vida
scoreboard players add dano prueba 200
scoreboard players operation dano prueba -= vida prueba
data merge block 0 -60 0 {Vida:200}
schedule function prueba:dirigible_bomba 5t
