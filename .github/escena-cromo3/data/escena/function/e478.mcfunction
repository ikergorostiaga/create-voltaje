ride @a[limit=1] dismount
kill @e[type=!player]
effect clear @a
gamemode survival @a
clear @a
effect give @a resistance infinite 5 true
effect give @a night_vision infinite 0 true
forceload add -80 -80 -40 -40
tp @a -52.8 -60 -53.5 90 -14
schedule function escena:e478b 3s
