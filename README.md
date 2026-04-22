# Motor de Juegos de Mesa Extensible (Extensible Board Game Engine)

Este proyecto es un motor de juegos de mesa altamente escalable y agnóstico, desarrollado con un fuerte enfoque en **Ingeniería de Software**, principios **SOLID** y **Patrones de Diseño**. 

El objetivo principal fue construir un sistema donde las reglas, los movimientos y los tableros no estuvieran acoplados (hardcodeados), permitiendo extender el motor para soportar múltiples juegos (como Ajedrez clásico, Ajedrez Capablanca o Damas) sin modificar el código base.

## Arquitectura General

El sistema está diseñado utilizando una **Arquitectura de Cebolla (por capas)**, garantizando que el dominio central sea completamente independiente de los detalles de implementación o de la interfaz de usuario.

* **`common` (Core/Dominio):** Es el corazón del sistema. Contiene las abstracciones puras que no dependen de ningún juego en particular: posiciones, piezas genéricas, tableros, lógica de turnos y validadores base.
* **`chess` / `checkers` (Implementaciones):** Capas externas donde se definen las reglas específicas del Ajedrez y las Damas. Estas capas dependen y reutilizan las abstracciones de `common`.
* **`ui` (Presentación):** Adaptadores que conectan la lógica de negocio con la interfaz gráfica.

## Componentes Principales (`Common`)

El estado del juego se maneja a través de estructuras inmutables para prevenir efectos colaterales y facilitar el seguimiento de la partida:

* **`Piece`:** Encapsula no solo la identidad de la pieza (`id`, `color`, `PieceType`), sino también su **lógica de movimiento**.
* **`Board`:** Implementado como un mapa inmutable (`Map<Position, Piece>`). Soporta tableros de dimensiones dinámicas (8x8, 10x10, etc.) validando los límites estructuralmente.
* **`Game`:** Mantiene el estado global, el historial de movimientos y el manejador de turnos.

## Patrones de Diseño Implementados

Para evitar condicionales anidados complejos y clases monolíticas, la lógica de movimiento se resolvió utilizando una combinación de patrones:

### 1. Strategy & Composite (Validadores de Movimiento)
En lugar de codificar los movimientos estáticamente, cada pieza utiliza **Validadores** inyectados.
* **Validadores Atómicos:** Clases de responsabilidad única (ej. `VerticalValidator`, `HorizontalValidator`, `EmptySquareValidator`, `DiagonalObstacleValidator`).
* **Composite:** Los validadores se combinan dinámicamente mediante `AndValidator` u `OrValidator`. Por ejemplo, el movimiento de una **Torre** es una composición de validaciones verticales u horizontales, encapsuladas dentro de validadores de obstáculos.

### 2. Factory Method (Configuración Dinámica)
Las reglas y posiciones iniciales no existen en el modelo de la pieza. Centralizamos esta responsabilidad en factorías (ej. `ClassicChessBoardFactory` y `ClassicGameFactory`).
* La factoría asocia cada `PieceType` con su conjunto específico de validadores (Strategy Pattern). Esto permite que, por ejemplo, el movimiento de un peón varíe dependiendo de su historial (primer movimiento vs. captura).

## Extensibilidad: El caso de uso "Checkers" (Damas)

La robustez de la arquitectura se demuestra en la implementación del juego de Damas (`Checkers`). Para agregarlo, **no fue necesario modificar una sola línea del motor central o del Ajedrez**. 

Simplemente se extendió el sistema:
1. Creando un `CheckersBoardFactory`.
2. Definiendo nuevos tipos de pieza (`PieceType.MAN` y `PieceType.KING`).
3. Reutilizando los componentes `Board`, `Position` y los validadores atómicos de la capa `common`.
