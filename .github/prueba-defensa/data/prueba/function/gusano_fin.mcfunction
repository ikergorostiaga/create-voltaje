execute store result score vida prueba run data get block -40 -60 0 Vida
execute if score vida prueba matches ..199 run say OK el Gusano ataca al núcleo
execute unless score vida prueba matches ..199 run say FALLO el Gusano ataca al núcleo
data get block -40 -60 0 Vida
kill @e[type=item]
kill @e[type=voltaje_defensa:gusano_acero]
# si el núcleo ya ha caído, el Gusano se ha ido con la oleada: el botín se mira con uno nuevo, y metido bajo tierra
setblock -40 -60 0 air
summon voltaje_defensa:gusano_acero 0 -64 -60 {Tags:["botin"]}
kill @e[tag=botin]
schedule function prueba:gusano_botin 2s
