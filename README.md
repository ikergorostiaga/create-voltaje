# Create: Voltaje

Mod para Minecraft **1.21.1 (NeoForge)** que se conecta a **Create 6.0.10+**.
Añade un **Dínamo**, que convierte la rotación de Create en energía **FE** (la que usan mods como
Mekanism, Thermal o Applied Energistics), y un **Motor eléctrico**, que hace lo contrario.
Los dos están en su propia pestaña del modo creativo: **Create: Voltaje**.

## Descargar el .jar
Cada cambio se compila solo con GitHub Actions. El último .jar está en la release
[ultima-version](https://github.com/ikergorostiaga/create-voltaje/releases/tag/ultima-version).

## Cómo funciona el Dínamo
- Se conecta un eje por la cara gris (la de casing de andesita).
- Consume **8 SU por RPM** de la red de Create (a 64 RPM, 512 SU).
- Genera **1 FE por tick por RPM** (a 64 RPM, 64 FE/t) y guarda hasta 100.000 FE.
- Envía la energía sola a los bloques que tenga al lado (por cualquier cara menos la del eje).
- Si miras el dínamo con las **gafas del ingeniero** ves cuánto genera y cuánta energía tiene.
- Por el hueco de delante se ve el eje girando.
- Receta: 4 casings de latón en las esquinas, 4 redstone en los lados y un eje en el centro.

## Cómo funciona el Motor eléctrico
- Recibe FE por cualquier cara menos la del eje, y guarda hasta 50.000 FE.
- La velocidad se elige como en el motor creativo de Create: mira un lateral y usa la rueda del ratón
  (o haz clic) para elegir de 1 a 256 RPM y el sentido de giro.
- Gasta **2 FE por tick por RPM** (a 64 RPM, 128 FE/t) y aporta **8 SU por RPM** a la red.
- Si se queda sin energía se para, y vuelve a arrancar solo cuando le llega más.
- Con un dínamo y un motor juntos se pierde la mitad de la energía, así que no hay energía infinita.
- Receta: 4 casings de andesita en las esquinas, 3 lingotes de cobre, 1 redstone y un eje en el centro.

## Qué instalar (una sola vez)
1. **JDK 21**: https://adoptium.net (elige "Temurin 21 LTS").
2. **IntelliJ IDEA Community**: https://www.jetbrains.com/idea/download
3. En IntelliJ, el plugin **Minecraft Development** (Settings → Plugins).

## Abrir y probar el mod
1. Descomprime esta carpeta donde quieras.
2. En IntelliJ: **File → Open** y elige la carpeta `voltaje` (la que tiene `build.gradle`).
3. Espera a que Gradle termine de descargar todo (la primera vez tarda varios minutos).
4. En el panel de Gradle (derecha): **Tasks → mod development → runClient**.
   Se abre Minecraft con tu mod y Create ya cargados.
5. Crea un mundo en creativo, busca el Dínamo en la pestaña "Create: Voltaje",
   ponle un motor creativo de Create con un eje, y mira el dínamo con las gafas del ingeniero.

Para generar el `.jar` y jugarlo en tu Minecraft normal: tarea **build → build**.
El archivo sale en `build/libs/`.

## Dónde está cada cosa
| Archivo | Qué hace |
|---|---|
| `src/main/java/com/voltaje/Voltaje.java` | Clase principal: arranca el mod |
| `src/main/java/com/voltaje/VoltajeBlocks.java` | Registra el bloque y cuánto estrés consume |
| `src/main/java/com/voltaje/dinamo/DinamoBlock.java` | El bloque: por qué cara entra el eje |
| `src/main/java/com/voltaje/dinamo/DinamoBlockEntity.java` | La lógica: genera y reparte la energía |
| `src/main/java/com/voltaje/motor/` | El motor eléctrico: gasta FE y genera rotación |
| `src/main/java/com/voltaje/cable/` | Los cables y cómo reparten la energía |
| `src/main/java/com/voltaje/calentador/` | El calentador eléctrico para las cubetas |
| `src/main/java/com/voltaje/client/EjeGiratorioRenderer.java` | Dibuja el eje girando dentro de los bloques |
| `src/main/resources/assets/voltaje/` | Modelos, texturas e idiomas |
| `src/main/resources/data/voltaje/` | Receta y lo que suelta al romperlo |
| `gradle.properties` | Versiones de Minecraft, NeoForge y Create |

Para cambiar el equilibrio del mod, toca `DINAMO_STRESS_IMPACT` en `VoltajeBlocks.java`
y `FE_PER_RPM` en `DinamoBlockEntity.java` (y lo mismo en `MotorElectricoBlockEntity.java`).

## Cable de cobre
- Se conecta solo a otros cables y a cualquier bloque con energía FE (de este mod o de otros).
- No guarda energía: lo que mete un generador se reparte al momento, a partes iguales,
  entre todas las máquinas conectadas a la red. Pasa hasta 10.000 FE/t por cada entrada.
- Receta: 3 lingotes de cobre en el centro y 6 algas secas arriba y abajo → 6 cables.

## Calentador eléctrico
- Ponlo debajo de una **cubeta (basin)** de Create y la calienta como un quemador de blaze,
  para las recetas de mezclar y prensar que necesitan calor.
- Clic derecho con la mano vacía cambia el modo:
  **calentado** (30 FE/t) o **supercalentado** (120 FE/t, como el pastel de blaze).
- Se apaga si le falta energía, y para volver a encenderse espera a tener un segundo de reserva.
- No calienta calderas de motores de vapor (sería energía infinita con un dínamo).
- Receta: 3 lingotes de cobre arriba, redstone + quemador de blaze vacío + redstone en medio,
  3 aleaciones de andesita abajo.

## Siguientes pasos posibles
- Una batería para guardar energía.
- Que el dínamo o el motor salgan en el Ponder de Create (las escenas de ayuda con la W).
