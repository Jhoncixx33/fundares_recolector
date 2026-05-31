# Fundares — Versión Web

Réplica web del portal de recolectores **Fundares** (app Android en `../app`).

## Funcionalidades

- Registro local del recolector (nombre, empresa, teléfono, código)
- Dashboard con estadísticas, impacto ambiental y rutas del día
- Mapa en ruta con GPS del navegador y tracking simulado del recolector
- Registro de recolección (foto, material, peso, notas)
- Historial y perfil con reinicio de datos

Los datos se guardan en **localStorage** (equivalente a Room en Android).

## Desarrollo

```bash
cd web
npm install
npm run dev
```

Abre http://localhost:5173

## Producción

```bash
npm run build
npm run preview
```
