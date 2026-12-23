setblock 0 -56 -108 barrier
tp @a 0.5 -55 -107.5 180 8
summon voltaje_defensa:explosion_misil 0 -60 -135 {Tipo:0,Rompe:1b}
say ESCENA 54
schedule function escena:e55 10s
