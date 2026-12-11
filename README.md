# TaxiIA — Documentación del proyecto

Plataforma de transporte por aplicación **sin comisión ni membresía para el conductor**,
financiada con **publicidad por horas** e impulsada por **módulos de inteligencia artificial**.

- **Curso:** Lenguajes de Programación — UTP
- **Autor:** Patrick Rodríguez Marquez
- **Stack:** Spring Boot 3 · Java 17 · MySQL 8.0 · JDBC + Spring Data JPA (HikariCP) · Seguridad JWT + BCrypt

> Esta carpeta contiene la **interfaz de demostración** (datos de ejemplo), el **esquema real de base de datos**,
> los **archivos Docker** y los **diagramas** del proyecto. El backend Spring Boot está descrito en el informe
> y modelado aquí a nivel de arquitectura, base de datos y despliegue.

---

## 1. Estructura de la carpeta

```
App_TaxiIA_Demo/
├── index.html              Interfaz web (demo de pantallas con datos dummy)
├── nginx.conf              Configuración del servidor web (contenedor)
├── Dockerfile              Imagen de la interfaz (Nginx)
├── docker-compose.yml      Orquestación: interfaz (+ MySQL opcional)
├── .dockerignore
├── Code/                   Modelo del dominio en Java (arquitectura por capas)
│   ├── README.md           Explicación de las capas y cómo compilar
│   └── src/pe/taxiia/
│       ├── modelo/         Dominio: entidades y enums
│       ├── persistencia/   Repositorios (interfaz + impl en memoria)
│       ├── negocio/        Servicios: tarifa, emparejamiento, viaje (IA comentada)
│       └── presentacion/   Main (arranque y demo de consola)
├── db/
│   └── schema.sql          Esquema MySQL: 10 tablas (3NF) + datos de ejemplo
└── docs/
    ├── arquitectura.svg/.png        Arquitectura monolítica en capas
    ├── er-diagram.svg/.png          Modelo entidad-relación (10 tablas)
    ├── casos-de-uso.svg/.png        Diagrama de casos de uso
    └── despliegue-docker.svg/.png   Diagrama de despliegue (Docker)
```

---

## 2. Cómo ejecutar

### Opción A — Solo la interfaz (lo más rápido, sin Docker)

```bash
cd App_TaxiIA_Demo
python3 -m http.server 8777
```
Abrir en el navegador: **http://localhost:8777/**

Deep-links útiles para la exposición / capturas:

| URL | Pantalla |
|-----|----------|
| `http://localhost:8777/?view=pas` | Pasajero — solicitar viaje |
| `http://localhost:8777/?view=pas&action=search` | Pasajero — **"Buscando viaje con IA…"** + anuncio |
| `http://localhost:8777/?view=con` | Conductor — ingresos y publicidad |
| `http://localhost:8777/?view=track` | Seguimiento en tiempo real |
| `http://localhost:8777/?view=admin` | Panel Admin / IA |

### Opción B — Con Docker (interfaz sola, o interfaz + MySQL)

Requiere Docker Desktop encendido.

```bash
cd App_TaxiIA_Demo

# Solo la interfaz (lo más simple):
docker build -t taxiia-web .
docker run --rm -p 8080:80 taxiia-web

# o con docker compose (por defecto: SOLO la interfaz):
docker compose up -d

# interfaz + base de datos MySQL 8 (perfil opcional):
docker compose --profile db up -d
```
- Interfaz:  **http://localhost:8080**
- MySQL (solo con `--profile db`):  `localhost:3306`  ·  base `taxiia`  ·  usuario `taxiia` / `taxiia`

El esquema `db/schema.sql` se carga **automáticamente** en el primer arranque de MySQL.

```bash
docker compose logs -f web      # ver logs
docker compose down             # detener (conserva datos)
docker compose down -v          # detener y borrar datos
```

Conectarse a la base para revisar las tablas:
```bash
docker exec -it taxiia_db mysql -utaxiia -ptaxiia taxiia
mysql> SHOW TABLES;
mysql> SELECT * FROM viaje;
```

### Opción C — Cargar solo la base de datos en tu MySQL local

```bash
mysql -u root -p < db/schema.sql
```

### Opción D — Modelo del dominio en Java (consola)

Modelo **muy simple** en Java plano, organizado en **capas** (dominio → persistencia →
negocio → presentación). Requiere solo el JDK (Java 17+). Los módulos de IA quedan
**comentados** como trabajo futuro.

```bash
cd Code
javac -d out $(find src -name "*.java")
java -cp out pe.taxiia.presentacion.Main
```

Detalle de las capas y buenas prácticas en [`Code/README.md`](Code/README.md).

---

## 3. Arquitectura

![Arquitectura](docs/arquitectura.png)

Arquitectura **monolítica organizada en capas** (patrón por capas):

1. **Controladores (REST):** reciben las peticiones HTTP y devuelven JSON.
2. **Servicios (lógica de negocio):** reglas del dominio; alojan los 4 módulos de IA.
3. **Acceso a datos (Spring Data JPA):** repositorios sobre JDBC (MySQL Connector/J) con pool **HikariCP**.
4. **MySQL 8.0:** persistencia (base `taxiia`, InnoDB, utf8mb4).

**Seguridad transversal:** autenticación con **JWT** (token por petición), contraseñas cifradas con **BCrypt**,
y filtros de **Spring Security**.

---

## 4. Base de datos

![ERD](docs/er-diagram.png)

**10 tablas en Tercera Forma Normal (3NF)**, motor InnoDB, codificación utf8mb4:

| # | Tabla | Rol |
|---|-------|-----|
| 1 | `usuario` | Entidad base: autenticación y datos comunes |
| 2 | `pasajero` | Extensión 1:1 de usuario (rol pasajero) |
| 3 | `conductor` | Extensión 1:1 de usuario (rol conductor) |
| 4 | `vehiculo` | Vehículos de cada conductor (N:1) |
| 5 | `viaje` | Núcleo operativo: solicitud → asignación → fin |
| 6 | `pago` | Pago del viaje (1:1) |
| 7 | `calificacion` | Calificaciones del viaje (N:1) |
| 8 | `anunciante` | Clientes que financian la plataforma |
| 9 | `anuncio` | Anuncios segmentados por franja horaria y zona |
| 10 | `impresion_anuncio` | Hecho: anuncio mostrado en un viaje (ingreso) |

El script `db/schema.sql` incluye llaves foráneas, índices, un `CHECK` de puntaje,
datos de ejemplo (seed) y consultas de demostración que alimentan los módulos de IA.

---

## 5. Módulos de Inteligencia Artificial

| Módulo | Qué hace | Se apoya en |
|--------|----------|-------------|
| **Emparejamiento** | Asigna el conductor óptimo por distancia, disponibilidad y calificación | `conductor`, `viaje` |
| **Segmentación publicitaria** | Elige el anuncio según hora, zona y perfil del viaje | `anuncio`, `impresion_anuncio` |
| **Predicción de demanda** | Anticipa zonas/horas con más solicitudes | `viaje` (agregado por hora) |
| **Detección de fraude** | Marca viajes y pagos con patrones sospechosos | `viaje`, `pago` |

---

## 6. Casos de uso y despliegue

![Casos de uso](docs/casos-de-uso.png)

![Despliegue Docker](docs/despliegue-docker.png)

---

## 7. Interfaz de demostración

`index.html` es una interfaz autocontenida (HTML + CSS + JS, sin dependencias) con **datos de ejemplo**,
que ilustra las pantallas del sistema: login, solicitud de viaje con **"Buscando viaje con IA…"**,
panel del conductor (ingreso completo, **publicidad por horas**), seguimiento en tiempo real y
panel de administración con métricas y los 4 módulos de IA.

> Nota: la interfaz no consume el backend real (es una demo visual); el backend Spring Boot/MySQL
> está documentado en los diagramas y en el esquema `db/schema.sql`.
