# TaxiIA — Modelo básico en Java (arquitectura por capas)

Implementación **muy simple** del dominio de TaxiIA en **Java plano** (sin Spring
Boot ni JPA), organizada en capas para seguir buenas prácticas. Los módulos de
**Inteligencia Artificial quedan comentados** como trabajo futuro.

## Arquitectura por capas

```
presentacion  (Main)            ← interfaz de consola / arranque
      │  usa
negocio       (servicios)       ← reglas de negocio: tarifa, emparejamiento, viaje
      │  depende de abstracciones
persistencia  (repositorios)    ← acceso a datos (en memoria; futuro: MySQL/JPA)
      │  manipula
modelo        (dominio)         ← entidades y enums (Usuario, Viaje, ...)
```

Cada capa solo conoce la que está debajo. La capa de negocio depende de la
**interfaz** `Repositorio`, no de su implementación: por eso se puede cambiar el
almacenamiento en memoria por MySQL + Spring Data JPA (la versión final del
proyecto) sin tocar los servicios.

## Paquetes

| Paquete | Capa | Clases |
|---|---|---|
| `pe.taxiia.modelo` | Dominio | `Entidad`, `Usuario`, `Pasajero`, `Conductor`, `Vehiculo`, `Viaje`, enums (`Rol`, `MetodoPago`, `EstadoDisp`, `EstadoViaje`) |
| `pe.taxiia.persistencia` | Persistencia | `Repositorio<T>` (interfaz), `RepositorioMemoria<T>` (impl) |
| `pe.taxiia.negocio` | Negocio | `TarifaCalculadora`, `EmparejamientoServicio`, `ViajeServicio` |
| `pe.taxiia.presentacion` | Presentación | `Main` |

## Buenas prácticas aplicadas

- **Separación por capas** y por paquetes.
- **Patrón Repository** con interfaz genérica (`Repositorio<T extends Entidad>`).
- **Inyección de dependencias** por constructor (los servicios reciben sus
  colaboradores; `Main` los ensambla).
- **Programar contra interfaces**, no implementaciones.
- **Una sola responsabilidad** por clase (ej. `TarifaCalculadora`).
- **Encapsulamiento**: atributos privados, `final` donde no deben cambiar.
- **Herencia**: `Usuario` abstracta → `Pasajero` / `Conductor`.

## Compilar y ejecutar

```bash
javac -d out $(find src -name "*.java")
java -cp out pe.taxiia.presentacion.Main
```

## Trabajo futuro (IA)

Los 4 módulos de IA están comentados en
`src/pe/taxiia/negocio/EmparejamientoServicio.java`:
emparejamiento inteligente, predicción de demanda, segmentación publicitaria y
detección de fraude.
