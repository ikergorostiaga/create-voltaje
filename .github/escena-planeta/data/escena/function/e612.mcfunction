ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
effect give @a regeneration infinite 4 true
execute as @a at @s run voltaje_planeta parar
weather clear
gamemode survival @a
tp @a 240 -60 160 facing 200 -55 160
setblock 244 -60 164 voltaje_planeta:estacion_alertas[facing=south]{Energia:100000}
setblock 242 -60 164 voltaje:sirena
schedule function escena:e612a 5s
