# Diplomacy for Dukes 👑

[Read in English](README_en.md)

## 📜 ¿Qué es este juego?

**Diplomacy for Dukes** es una adaptación digital (API Backend) basada en el clásico juego de mesa de estrategia y negociación, _Diplomacy_.

A diferencia de otros juegos de conquista, aquí **no hay dados ni factor suerte**. La victoria depende puramente de la estrategia táctica, la capacidad de negociación con otros jugadores, las alianzas y, por supuesto, las traiciones. Cada jugador asume el control de un gran imperio y debe expandir su territorio conquistando "Centros de Suministro" (Supply Centers) mediante órdenes que todos los jugadores ejecutan de manera **simultánea y secreta**.

---

## ⚔️ Instrucciones del Juego

### 🎯 Objetivo Principal

El objetivo del juego es dominar el mapa controlando la mayoría de los Centros de Suministro. Por defecto, un jugador gana automáticamente cuando su imperio alcanza los **18 Centros de Suministro** al final de un año.

### 🛡️ Tipos de Tropas

Existen solo dos tipos de unidades militares en el juego. Ambas tienen exactamente la misma fuerza (fuerza base de 1):

- 💂 **Soldado (Army):** Solo puede moverse por zonas de tierra (LAND) o costas (COAST).
- ⚓ **Flota (Ship):** Solo puede moverse por zonas marítimas (SEA) o costas (COAST). _Nota: En las costas, las flotas pueden estar restringidas a costas específicas (Norte o Sur) dependiendo de la geografía de la zona._

### 🗓️ Fases del Juego (El Ciclo Anual)

El juego se divide en años (empezando tradicionalmente en 1901). Cada año está compuesto por fases o turnos específicos. Todos los jugadores envían sus órdenes y estas se resuelven al mismo tiempo.

1.  **Movimiento de Primavera (Spring Movement):** Los jugadores ordenan a sus tropas moverse, atacar, apoyar o defender.
2.  **Retirada de Primavera (Spring Retreat):** _Solo ocurre si alguna tropa fue expulsada._ Las tropas derrotadas deben retirarse a una zona adyacente vacía o ser destruidas.
3.  **Movimiento de Otoño (Autumn Movement):** Igual que la Primavera, pero con un factor crucial: **al finalizar el Otoño, se calculan las conquistas.** Si una tropa termina el Otoño sobre un Centro de Suministro enemigo o neutral, ese centro pasa a pertenecer a su imperio.
4.  **Retirada de Otoño (Autumn Retreat):** Igual que la retirada de Primavera.
5.  **Ajuste de Invierno (Winter Adjustment):** Fase de gestión.
    - Si tienes **más** Centros de Suministro que tropas, puedes **Crear** nuevas tropas en tus territorios originales.
    - Si tienes **menos** Centros de Suministro que tropas, debes **Eliminar** tropas hasta igualar el número.

### 📝 Tipos de Órdenes

Durante las fases de movimiento, cada tropa puede recibir **una** de las siguientes órdenes:

- 🛑 **Stay (Mantener):** La tropa se queda en su zona actual defendiéndola.
- ➡️ **Move (Mover / Atacar):** La tropa intenta moverse a una zona adyacente. Si la zona está ocupada por un rival o dos tropas intentan entrar a la misma zona, se produce un conflicto.
- 🤝 **Support (Apoyar):** La mecánica más importante del juego. Una tropa puede apoyar a otra (suya o de un aliado) para que mantenga su posición o para que ataque una zona. El apoyo suma +1 a la fuerza de la tropa apoyada. _Regla de oro: Si la tropa que está dando apoyo es atacada, su apoyo se "corta" y se cancela (salvo que sea atacada por la misma tropa a la que intenta expulsar)._
- 🚢 **Convoy (Transportar):** Exclusivo de las Flotas (Ships) en zonas de mar (SEA). Permite transportar a un Soldado (Army) desde una costa a otra a través del mar, encadenando múltiples flotas si es necesario.

### 💥 Resolución de Conflictos (Batallas)

Como no hay dados, las batallas se resuelven mediante matemáticas simples y fuerza bruta:

1.  **Fuerza Base:** Toda tropa tiene fuerza 1.
2.  **Suma de Apoyos:** Cada orden de `Support` exitosa suma +1 a la fuerza del atacante o del defensor.
3.  **El Mayor Número Gana:**
    - Si el Atacante tiene estrictamente **mayor** fuerza que el Defensor, el Defensor es expulsado (Dislodged) y debe retirarse, y el Atacante ocupa la zona.
    - Si hay un **empate** (incluyendo 1 contra 1 sin apoyos), ocurre un _Stand-off_ (bloqueo). Nadie se mueve y todos se quedan donde estaban.

---

### 🚢 ¿Cómo funciona el Convoy?

El **Convoy** es probablemente la mecánica más difícil de entender al principio, pero es vital para cruzar los océanos. Permite que un Soldado (Army) viaje de una zona costera a otra cruzando una o varias zonas de mar (SEA), utilizando Flotas (Ships) como si fueran un puente de barcos.

Para que un Convoy funcione, **ambas unidades deben recibir órdenes coordinadas de manera exacta**:

1. **La orden del Soldado (El viajero):**
   Al soldado se le da una orden de **Movimiento (MOVE)** normal. Como zona de destino, se debe poner la costa final a la que desea llegar (como si el mar no existiera).
   - _Ejemplo:_ Soldado en _Londres_ -> `MOVE` a _Bélgica_.

2. **La orden de la Flota (El puente):**
   A la flota (que debe estar obligatoriamente en el mar) se le da la orden de **Transportar (CONVOY)**. En esta orden se debe especificar exactamente a qué soldado está ayudando y cuál es el destino final de ese soldado.
   - _Ejemplo:_ Flota en el _Canal de la Mancha_ -> `CONVOY` al _Soldado de Londres_ hacia _Bélgica_.

**Reglas clave del Convoy:**

- **Cadenas de barcos:** Puedes usar varias flotas en diferentes zonas marítimas adyacentes para hacer un puente más largo. Todas las flotas implicadas deben tener la orden de `CONVOY` apuntando al mismo soldado y al mismo destino.
- **El puente se puede romper:** Si una flota que forma parte del convoy es atacada y **expulsada (Dislodged)** por un enemigo durante ese turno, el puente se rompe. El soldado no se ahoga, simplemente su movimiento falla y se queda en su zona de origen.
- **Ataques sin expulsión:** Si la flota es atacada pero logra defenderse (ocurre un empate/Stand-off y no es expulsada), el puente se mantiene firme y el convoy se realiza con éxito.

### Anexo

En este repositorio se encuentra un manual en pdf del juego con las reglas a detalle, para mas informacion.

### Tecnologias usadas

- SpringBoot
- Swagger
- Base de datos SQlite

Desarrollado con ❤️ por Lotoz
