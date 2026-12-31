# el sillón: dos bloques que se cargan, se conectan a un cable y se recogen de una vez
setblock 2000 -60 2000 voltaje_cromo:sillon_inmersion[facing=north,parte=pies]{Energia:500000}
setblock 2000 -60 1999 voltaje_cromo:sillon_inmersion[facing=north,parte=cabecera]
setblock 2001 -60 1999 voltaje:cable
setblock 2004 -60 2000 voltaje_cromo:muro_fuego
summon voltaje_cromo:virus 2006 -60 2000 {NoAI:1b,Tags:["cib"]}
summon voltaje_cromo:rastreador 2008 -60 2000 {NoAI:1b,Tags:["cib"]}
summon voltaje_cromo:centinela 2010 -58 2000 {NoAI:1b,Tags:["cib"]}
summon voltaje_cromo:troyano 2012 -60 2000 {NoAI:1b,Tags:["cib"]}
summon voltaje_cromo:daemon 2008 -52 2008 {NoAI:1b,Tags:["cib"]}
schedule function prueba:ciber_fin 3s
