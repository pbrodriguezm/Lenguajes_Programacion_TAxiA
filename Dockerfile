# ============================================================================
#  TaxiIA — Interfaz (demo)
#  Sirve SOLO la interfaz estatica (index.html) con Nginx.
#  Curso: Lenguajes de Programacion - UTP · Autor: Patrick Rodriguez Marquez
# ----------------------------------------------------------------------------
#  Construir y correr (solo la interfaz, sin base de datos):
#     docker build -t taxiia-web .
#     docker run --rm -p 8080:80 taxiia-web
#  Luego abrir:  http://localhost:8080
# ============================================================================
FROM nginx:1.27-alpine

LABEL project="TaxiIA" \
      course="Lenguajes de Programacion - UTP" \
      author="Patrick Rodriguez Marquez"

# Configuracion del servidor + la interfaz
COPY nginx.conf /etc/nginx/conf.d/default.conf
COPY index.html /usr/share/nginx/html/index.html

EXPOSE 80

# Healthcheck simple: la interfaz responde en /
HEALTHCHECK --interval=30s --timeout=3s \
  CMD wget -qO- http://localhost/ >/dev/null 2>&1 || exit 1
