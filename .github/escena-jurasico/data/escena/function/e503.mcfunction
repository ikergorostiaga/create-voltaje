kill @e[type=!player]
tp @a 0.5 -60 0.5 0 5
summon voltaje_jurasico:dilofosaurio 0.5 -60 0.5 {Tags:["f"],PersistenceRequired:1b,Crecido:100,Tono:0,Saciado:90,Rotation:[0f,0f],Silla:1b}
execute as @e[tag=f,limit=1] run voltaje_jurasico domar @s @a[limit=1]
execute as @a run ride @s mount @e[tag=f,limit=1]
say ESCENA 503
schedule function escena:e504 9s
