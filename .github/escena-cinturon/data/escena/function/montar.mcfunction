# al abrir el mundo para las fotos se vuelve a cargar todo: que no lo monte otra vez encima
execute if data storage escena:estado montado run return 0
data modify storage escena:estado montado set value 1b
execute in overworld positioned 20 0 20 positioned over motion_blocking run summon marker ~ ~ ~ {Tags:["portal","casa"]}
execute at @e[tag=casa] run fill ~-6 ~-3 ~-6 ~6 ~-1 ~6 minecraft:smooth_stone
execute at @e[tag=casa] run fill ~-6 ~ ~-6 ~6 ~11 ~6 air
execute at @e[tag=casa] run setblock ~ ~ ~ voltaje_espacio:portal_estelar[facing=north]
execute at @e[tag=casa] run data merge block ~ ~ ~ {Energia:10000000}
execute in voltaje_espacio:luna positioned 8 0 8 positioned over motion_blocking run summon marker ~ ~ ~ {Tags:["portal","plunar"]}
execute at @e[tag=plunar] run fill ~-6 ~-3 ~-6 ~6 ~-1 ~6 voltaje_espacio:ladrillos_lunares
execute at @e[tag=plunar] run fill ~-6 ~ ~-6 ~6 ~11 ~6 air
execute at @e[tag=plunar] run setblock ~ ~ ~ voltaje_espacio:portal_estelar[facing=south]
execute at @e[tag=plunar] run data merge block ~ ~ ~ {Energia:10000000}
execute in voltaje_espacio:marte positioned 0 0 0 positioned over motion_blocking run summon marker ~ ~ ~ {Tags:["torre","t1"]}
execute at @e[tag=t1] run fill ~-3 ~-2 ~-3 ~3 ~-1 ~3 voltaje_espacio:arena_marciana
execute at @e[tag=t1] run fill ~-3 ~ ~-3 ~3 ~12 ~3 air
execute at @e[tag=t1] run setblock ~ ~ ~ voltaje_espacio:terraformador[facing=south]
execute in voltaje_espacio:marte positioned -144 0 0 positioned over motion_blocking run summon marker ~ ~ ~ {Tags:["torre","t2"]}
execute at @e[tag=t2] run fill ~-3 ~-2 ~-3 ~3 ~-1 ~3 voltaje_espacio:arena_marciana
execute at @e[tag=t2] run fill ~-3 ~ ~-3 ~3 ~12 ~3 air
execute at @e[tag=t2] run setblock ~ ~ ~ voltaje_espacio:terraformador[facing=south]
execute at @e[tag=t2] run data merge block ~ ~ ~ {Avance:260}
execute in voltaje_espacio:marte positioned 26 0 -30 positioned over motion_blocking run summon marker ~ ~ ~ {Tags:["portal","pmarte"]}
execute at @e[tag=pmarte] run fill ~-6 ~-3 ~-6 ~6 ~-1 ~6 voltaje_espacio:ladrillos_marcianos
execute at @e[tag=pmarte] run fill ~-6 ~ ~-6 ~6 ~11 ~6 air
execute at @e[tag=pmarte] run setblock ~ ~ ~ voltaje_espacio:portal_estelar[facing=south]
execute at @e[tag=pmarte] run data merge block ~ ~ ~ {Energia:10000000}
execute in voltaje_espacio:asteroides positioned -224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 0 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 0 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 0 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 0 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 0 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned 224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_hielo unless entity @e[tag=hielo] run summon marker ~ ~ ~ {Tags:["hielo"]}
execute in voltaje_espacio:asteroides positioned -224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 0 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 0 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 0 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 0 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 0 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned 224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_carbono unless entity @e[tag=carbono] run summon marker ~ ~ ~ {Tags:["carbono"]}
execute in voltaje_espacio:asteroides positioned -224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned -112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 0 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 0 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 0 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 0 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 0 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 112 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 112 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 112 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 112 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 112 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 224 160 -224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 224 160 -112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 224 160 0 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 224 160 112 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides positioned 224 160 224 if loaded ~ ~ ~ if biome ~ ~ ~ voltaje_espacio:asteroides_metal unless entity @e[tag=metal] run summon marker ~ ~ ~ {Tags:["metal"]}
execute in voltaje_espacio:asteroides run place template voltaje_espacio:pecio_minero -90 150 -60
function escena:llenar
tick sprint 28000t
schedule function escena:montado 28200t
