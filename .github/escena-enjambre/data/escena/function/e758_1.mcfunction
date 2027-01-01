kill @e[tag=bicho]
execute as @a run voltaje_enjambre orden @s 6 1
summon husk 78.5 -60 27 {Tags:["bicho"]}
effect give @e[tag=bicho] slowness 60 9 true
