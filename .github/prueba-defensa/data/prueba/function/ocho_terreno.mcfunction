$execute positioned $(x) $(y) $(z) if block ~ ~-3 ~ grass_block if block ~10 ~-3 ~10 grass_block if block ~ ~ ~ air if block ~-10 ~-1 ~-10 air if block ~8 ~6 ~8 air run say OK el terreno queda como estaba
$execute positioned $(x) $(y) $(z) unless block ~ ~-3 ~ grass_block run say FALLO el terreno queda como estaba
$execute positioned $(x) $(y) $(z) unless block ~8 ~6 ~8 air run say FALLO el terreno queda como estaba (la torre)
