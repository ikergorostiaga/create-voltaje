execute unless data storage escena:x luna5 run execute in voltaje_espacio:luna run function escena:luna5
data modify storage escena:x luna5 set value 1b
execute in voltaje_espacio:luna run fill 62 199 62 90 199 90 voltaje_espacio:regolito
execute in voltaje_espacio:luna run summon voltaje_espacio:selenita 74 200 74 {Tags:["pose"],NoAI:1b,Rotation:[200f,0f],PersistenceRequired:1b}
execute in voltaje_espacio:luna run summon voltaje_espacio:larva_selenita 77 200 74 {Tags:["pose"],NoAI:1b,Rotation:[200f,0f],PersistenceRequired:1b}
execute in voltaje_espacio:luna run summon voltaje_espacio:larva_selenita 78.4 200 75.3 {Tags:["pose"],NoAI:1b,Rotation:[150f,0f],PersistenceRequired:1b}
execute in voltaje_espacio:luna run summon voltaje_espacio:reina_selenita 70 200 80 {Tags:["pose"],NoAI:1b,Rotation:[205f,0f],PersistenceRequired:1b}
execute in voltaje_espacio:luna run setblock 80 200 74 voltaje_espacio:huevo_alienigena
execute in voltaje_espacio:luna run setblock 81 200 76 voltaje_espacio:huevo_alienigena
execute in voltaje_espacio:luna run setblock 82 200 73 voltaje_espacio:bioluz
execute in voltaje_espacio:luna run setblock 66 200 74 voltaje_espacio:bloque_quitina
execute in voltaje_espacio:luna run setblock 65 200 74 voltaje_espacio:resina_alienigena
