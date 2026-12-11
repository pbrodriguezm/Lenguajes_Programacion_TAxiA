# Guía de presentación — TaxiIA

Guion paso a paso para exponer la demo en vivo. Tiempo total sugerido: **6–8 min**.

---

## 0. Antes de empezar (1 vez)

Levanta la app:
```bash
cd "App_TaxiIA_Demo"
python3 -m http.server 8777
```
Abre en el navegador: **http://localhost:8777/** y ponlo en pantalla completa (F11).

> Consejo: ten a la mano los deep-links de abajo en pestañas separadas por si quieres saltar directo a una pantalla.

---

## 1. Login (15 seg)

**Pantalla:** `http://localhost:8777/`

> "Esta es TaxiIA. Puedes entrar como **pasajero** o **conductor**. La idea central: la app es **gratis para ambos**; no cobramos comisión — nos financiamos con publicidad."

Deja el rol en *Soy pasajero* y haz clic en **Ingresar**.

---

## 2. Pasajero — solicitar viaje (1 min)

**Pantalla:** vista *Pasajero* (`?view=pas`)

> "El pasajero ingresa origen y destino, elige el tipo de servicio y ve la tarifa. Abajo aparece **publicidad segmentada**: eso es lo que hace que el viaje no pague comisión de app."

Señala el **banner de publicidad** y el texto *"gratis para pasajeros y conductores"*.
Luego haz clic en **Buscar conductor**.

---

## 3. "Buscando viaje con IA…" (30 seg)

> "Aquí entra el **módulo de emparejamiento con IA**: analiza los conductores cercanos por distancia, disponibilidad y calificación. Fíjense que incluso mientras busca, seguimos mostrando publicidad al pasajero."

Espera a que termine el contador → aparece el **conductor asignado** (Carlos Mendoza, placa, ⭐, ETA y tarifa).
Haz clic en **Ver seguimiento →**.

> Atajo directo: `http://localhost:8777/?view=pas&action=search`

---

## 4. Seguimiento en tiempo real (45 seg)

**Pantalla:** vista *Seguimiento* (`?view=track`)

> "El pasajero sigue el viaje en vivo: el vehículo avanza por la ruta y el tiempo estimado baja. Y nuevamente, durante el viaje, también se muestra publicidad al pasajero."

Señala el carrito moviéndose y el **banner de publicidad**. Usa *Reiniciar simulación* si quieres repetirlo.

---

## 5. Conductor — ingreso completo (1 min)

**Pantalla:** vista *Conductor* (`?view=con`)

> "Del lado del conductor lo más importante: **comisión descontada S/ 0.00**. Su ganancia es completa. La plataforma gana por la **publicidad por horas** que ven a la derecha, segmentada por franja y zona."

Señala el KPI **S/ 0.00 de comisión** y el banner de publicidad que rota.

---

## 6. Admin / IA — métricas y módulos (1.5 min)

**Pantalla:** vista *Admin / IA* (`?view=admin`)

> "Este es el panel de administración. Arriba, las métricas del día: viajes, **ingresos por publicidad**, conductores activos y fraudes bloqueados."
> "El gráfico muestra la **predicción de demanda por hora**. Y abajo están los **cuatro módulos de IA**: emparejamiento, segmentación publicitaria, predicción de demanda y detección de fraude."

---

## 7. Cómo está construido (1 min) — respaldo técnico

Apóyate en los diagramas de la carpeta `docs/`:

- **`arquitectura.png`** → "Monolito en capas: controladores, servicios (con la IA), acceso a datos con JPA, y MySQL. Seguridad con JWT y BCrypt."
- **`er-diagram.png`** → "La base de datos tiene **10 tablas en 3NF**."
- **`despliegue-docker.png`** → "Se despliega con Docker: un contenedor para la web y otro para MySQL."

> "El stack es **Java 17 + Spring Boot 3** y **MySQL 8**. Todo esto está en el informe y el esquema `db/schema.sql`."

---

## 8. Cierre (15 seg)

> "En resumen: TaxiIA elimina el costo para el conductor, lo reemplaza con **publicidad mostrada a pasajero y conductor**, y usa **IA** para emparejar, segmentar la publicidad, predecir la demanda y detectar fraude. Gracias."

---

## Respuestas rápidas a posibles preguntas

- **¿Cómo ganan dinero?** Con publicidad por horas (tablas `anuncio` / `impresion_anuncio`); cada impresión genera un ingreso.
- **¿Es gratis para el conductor?** Sí, 0% de comisión y sin membresía; también gratis para el pasajero.
- **¿Qué hace la IA?** Emparejamiento, segmentación publicitaria, predicción de demanda y detección de fraude.
- **¿La demo usa el backend real?** Es una **demo de interfaz** con datos de ejemplo; el backend Spring Boot + MySQL está documentado en los diagramas y el esquema SQL.
