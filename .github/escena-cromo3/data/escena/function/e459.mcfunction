voltaje_cromo ritmo 12
kill @e[type=!player]
clear @a
voltaje_cromo quitar @a[limit=1]
effect clear @a
effect give @a regeneration infinite 4 true
gamemode creative @a
summon voltaje_cromo:ciberpsicopata 0.5 -60 4.5 {PersistenceRequired:1b,Piel:1}
summon voltaje_cromo:pandillero -4.5 -60 15.5 {PersistenceRequired:1b,Banda:1,Clase:0,Rotation:[180f,0f]}
summon voltaje_cromo:pandillero 0.5 -60 15.5 {PersistenceRequired:1b,Banda:1,Clase:1,Rotation:[180f,0f]}
summon voltaje_cromo:pandillero 5.5 -60 15.5 {PersistenceRequired:1b,Banda:1,Clase:2,Rotation:[180f,0f]}
gamemode spectator @a
tp @a -10 -56 -1 facing 1 -60.62 10
say ESCENA 459
schedule function escena:e460 18s
