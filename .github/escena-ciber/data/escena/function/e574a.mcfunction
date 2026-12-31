say ESCENA 574
execute store result score a prueba run voltaje_cromo ciber vivos @a[limit=1]
execute if score a prueba matches 2.. run say OK en la primera sala salen virus
execute unless score a prueba matches 2.. run say FALLO en la primera sala salen virus
voltaje_cromo ciber estado @a[limit=1]
schedule function escena:e574b 9s
