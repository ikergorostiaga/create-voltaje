ride @a[limit=1] dismount
clear @a
effect clear @a
effect give @a resistance infinite 4 true
execute as @a run voltaje_heroe traje @s nada
kill @e[tag=bicho]
kill @e[type=voltaje_heroe:centinela]
gamemode spectator @a
time set 4000
data merge block 0 -60 0 {Elegido:0,Acero:24,Traje0:{id:"voltaje_heroe:traje_clasico",count:1,components:{"voltaje:energia":1000000,"voltaje_heroe:chapa":260,"voltaje_heroe:modulos":15}},Traje1:{id:"voltaje_heroe:traje_chatarra",count:1,components:{"voltaje:energia":250000,"voltaje_heroe:chapa":60,"voltaje_heroe:modulos":1}}}
tp @a -9 -55.5 7 facing 1 -59 -2
schedule function escena:e735a 5s
