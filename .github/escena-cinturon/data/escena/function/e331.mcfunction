effect give @a resistance infinite 3 true
execute at @e[tag=nave] run summon voltaje_espacio:dron_minero ^4 ^3 ^15 {Tags:["dron"],PersistenceRequired:1b}
execute at @e[tag=nave] run summon voltaje_espacio:dron_minero ^-6 ^1 ^17 {Tags:["dron"],PersistenceRequired:1b}
say ESCENA 331
schedule function escena:e332 26s
