gamemode creative @a
summon voltaje_defensa:soldado_asalto 76 -60 -140 {NoAI:1b,Rotation:[0f,0f]}
summon voltaje_defensa:soldado_asalto 78 -60 -140 {NoAI:1b,Rotation:[150f,0f]}
summon voltaje_defensa:comandante 80.5 -60 -140 {NoAI:1b,Rotation:[0f,0f]}
summon voltaje_defensa:soldado_asalto 84 -52 -144 {Paracaidas:1b,Rotation:[20f,0f],PersistenceRequired:1b}
setblock 72 -60 -142 voltaje_defensa:torreta_enemiga
setblock 74 -60 -142 voltaje_defensa:nucleo_enemigo
tp @a 78 -60 -134 180 0
say ESCENA 96
schedule function escena:e97 9s
