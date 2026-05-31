import {
  Bike,
  Building2,
  CheckCircle,
  Flag,
  Layers,
  LocateFixed,
  MapPin,
  AlertTriangle,
  Clock,
  Package,
  Truck,
} from "lucide-react";
import { useEffect, useMemo, useState } from "react";
import { useFundares } from "../FundaresContext";
import { TopBar } from "../components/TopBar";
import type { CollectionRoute } from "../types";
import { MAP_IMAGE_URL } from "../types";

const FALLBACK_ROUTE: CollectionRoute = {
  id: 1,
  name: "Sector Norte - Bloque B",
  destinationName: "TechCorp",
  address: "Av. Industrial #405, Sector 7",
  arrivalTimeEstMin: 8,
  distanceKm: 1.2,
  materialTypes: "Plástico & Papel",
  isPriority: true,
  status: "PENDIENTE",
  nextStopDesc: "Próxima parada: 10:30 AM",
  completedTimeDesc: "",
};

function mapCoordToFraction(
  lat: number,
  lng: number,
  userLat: number,
  userLng: number
): { x: number; y: number } {
  const latRange = 0.022;
  const lngRange = 0.022;
  const x = Math.min(0.95, Math.max(0.05, (lng - (userLng - lngRange / 2)) / lngRange));
  const y = Math.min(
    0.95,
    Math.max(0.05, 1 - (lat - (userLat - latRange / 2)) / latRange)
  );
  return { x, y };
}

export function EnRutaPage({ routeId, embedded }: { routeId: number; embedded?: boolean }) {
  const {
    routes,
    navigateTo,
    navigateBack,
    userLocation,
    collectorStream,
    fetchUserLocation,
    startCollectorTracking,
    stopCollectorTracking,
    showToast,
  } = useFundares();

  const route = routes.find((r) => r.id === routeId) ?? routes[0] ?? FALLBACK_ROUTE;

  const [collectorPos, setCollectorPos] = useState({ x: 0.75, y: 0.22 });

  useEffect(() => {
    fetchUserLocation();
    return () => stopCollectorTracking();
  }, [fetchUserLocation, stopCollectorTracking]);

  useEffect(() => {
    if (userLocation.type === "available") {
      startCollectorTracking(userLocation.lat, userLocation.lng);
    }
  }, [userLocation, startCollectorTracking]);

  useEffect(() => {
    if (
      collectorStream.type === "streaming" &&
      userLocation.type === "available"
    ) {
      const { x, y } = mapCoordToFraction(
        collectorStream.lat,
        collectorStream.lng,
        userLocation.lat,
        userLocation.lng
      );
      setCollectorPos({ x, y });
    }
  }, [collectorStream, userLocation]);

  const banner = useMemo(() => {
    switch (collectorStream.type) {
      case "disconnected":
        return { text: "GPS DESCONECTADO", color: "#fff3cd" };
      case "connecting":
        return { text: "CONECTANDO...", color: "#fff3cd" };
      case "reconnecting":
        return { text: "ACTUALIZANDO...", color: "#fff3cd" };
      case "streaming":
        return {
          text: `RUTA EN PROGRESO · ${Math.round(collectorStream.speedKmh)} km/h`,
          color: "var(--mint-light)",
        };
    }
  }, [collectorStream]);

  const gpsMsg =
    userLocation.type === "loading"
      ? "Obteniendo GPS..."
      : userLocation.type === "timeout"
        ? "GPS sin señal"
        : userLocation.type === "permissionDenied"
          ? "GPS denegado"
          : "";

  const pathD = `M 30% 65% Q 45% 55% ${collectorPos.x * 100}% ${collectorPos.y * 100}%`;

  return (
    <div className={`en-ruta screen${embedded ? " en-ruta--embedded" : ""}`}>
      {!embedded && (
        <TopBar title="Fundares" onBack={navigateBack} />
      )}

      <div className="en-ruta__map-wrap">
        <img src={MAP_IMAGE_URL} alt="Mapa" className="en-ruta__map" />
        <svg className="en-ruta__path" viewBox="0 0 100 100" preserveAspectRatio="none">
          <path d={pathD} fill="none" stroke="rgba(0,69,13,0.2)" strokeWidth="3" strokeDasharray="4 4" />
          <path d={pathD} fill="none" stroke="#acf4a4" strokeWidth="1.5" />
        </svg>

        <div className="en-ruta__banner" style={{ background: banner.color }}>
          <span className="en-ruta__banner-dot" />
          {banner.text}
        </div>

        {gpsMsg && (
          <div className="en-ruta__gps-hint">{gpsMsg}</div>
        )}

        <div className="en-ruta__controls">
          <button type="button" className="en-ruta__ctrl-btn" onClick={fetchUserLocation} aria-label="Mi ubicación">
            <LocateFixed size={22} />
          </button>
          <button type="button" className="en-ruta__ctrl-btn" onClick={() => showToast("Cambiando capas...")}>
            <Layers size={22} />
          </button>
        </div>

        <div className="en-ruta__user-marker">
          <span className="en-ruta__pulse" />
          <span className="en-ruta__marker-icon en-ruta__marker-icon--user">
            <Truck size={20} color="white" />
          </span>
          <span className="en-ruta__marker-label">
            {userLocation.type === "available" ? "Tú" : "···"}
          </span>
        </div>

        {collectorStream.type === "streaming" && (
          <button
            type="button"
            className="en-ruta__collector-marker"
            style={{ left: `${collectorPos.x * 100}%`, top: `${collectorPos.y * 100}%` }}
            onClick={() =>
              showToast(`Recolector: ${collectorStream.speedKmh.toFixed(1)} km/h`)
            }
          >
            <span className="en-ruta__marker-icon en-ruta__marker-icon--collector">
              <Bike size={22} color="white" />
            </span>
            <span className="en-ruta__marker-label">Recolector</span>
          </button>
        )}

        <button
          type="button"
          className="en-ruta__dest-marker"
          onClick={() => showToast(`Entidad: ${route.destinationName}`)}
        >
          <span className="en-ruta__marker-icon en-ruta__marker-icon--collector">
            <Building2 size={24} color="white" />
          </span>
          <span className="en-ruta__marker-label en-ruta__marker-label--dest">
            <Flag size={14} /> {route.destinationName}
          </span>
        </button>

        <div className="en-ruta__sheet card">
          <div className="en-ruta__handle" />
          <p className="en-ruta__sheet-label">PROXIMA PARADA</p>
          <div className="en-ruta__sheet-row">
            <div className="en-ruta__sheet-info">
              <p className="en-ruta__empresa">
                <Building2 size={16} /> Empresa: {route.destinationName}
              </p>
              <p className="en-ruta__addr">
                <MapPin size={16} /> {route.address}
              </p>
              {userLocation.type === "available" && (
                <p className="en-ruta__gps-coords">
                  <LocateFixed size={14} /> GPS: {userLocation.lat.toFixed(4)}, {userLocation.lng.toFixed(4)}
                </p>
              )}
              <p className="en-ruta__eta">
                <Clock size={16} /> Llegada estimada: {route.arrivalTimeEstMin} min
              </p>
            </div>
            <div className="en-ruta__distance card">
              <small>DISTANCIA</small>
              <strong>{route.distanceKm.toFixed(1)} km</strong>
            </div>
          </div>
          <div className="en-ruta__chips">
            <span className="en-ruta__chip">
              <Package size={14} /> {route.materialTypes}
            </span>
            {route.isPriority && (
              <span className="en-ruta__chip en-ruta__chip--gray">
                <AlertTriangle size={14} color="var(--error)" /> Recolección Prioritaria
              </span>
            )}
          </div>
          <button
            type="button"
            className="btn-primary en-ruta__arrive-btn"
            onClick={() => navigateTo({ type: "detalle", routeId: route.id })}
          >
            <CheckCircle size={20} />
            LLEGUÉ AL PUNTO DE RECOLECCIÓN
          </button>
        </div>
      </div>

      <style>{enRutaStyles}</style>
    </div>
  );
}

const enRutaStyles = `
  .en-ruta { background: var(--surface-high); }
  .en-ruta--embedded .en-ruta__map-wrap { min-height: calc(100dvh - var(--nav-height) - 56px); }
  .en-ruta__map-wrap {
    position: relative;
    flex: 1;
    min-height: calc(100dvh - 56px);
    overflow: hidden;
  }
  .en-ruta__map {
    width: 100%; height: 100%;
    object-fit: cover;
    opacity: 0.85;
    position: absolute; inset: 0;
  }
  .en-ruta__path {
    position: absolute; inset: 0;
    width: 100%; height: 100%;
    pointer-events: none;
  }
  .en-ruta__banner {
    position: absolute; top: 16px; left: 50%; transform: translateX(-50%);
    padding: 8px 16px; border-radius: 24px;
    font-size: 0.75rem; font-weight: 700; letter-spacing: 0.05em;
    display: flex; align-items: center; gap: 8px; z-index: 5;
    white-space: nowrap;
  }
  .en-ruta__banner-dot {
    width: 10px; height: 10px; border-radius: 50%;
    background: var(--forest-green);
  }
  .en-ruta__gps-hint {
    position: absolute; top: 16px; left: 16px;
    background: rgba(255,255,255,0.92); padding: 6px 10px;
    border-radius: 12px; font-size: 0.6875rem; z-index: 5;
  }
  .en-ruta__controls {
    position: absolute; top: 16px; right: 16px;
    display: flex; flex-direction: column; gap: 10px; z-index: 5;
  }
  .en-ruta__ctrl-btn {
    width: 48px; height: 48px; background: white;
    border: 1px solid var(--outline-var); border-radius: 12px;
    display: flex; align-items: center; justify-content: center;
    color: var(--on-surface-secondary);
  }
  .en-ruta__user-marker {
    position: absolute; left: 28%; bottom: 38%;
    display: flex; flex-direction: column; align-items: center; z-index: 4;
  }
  .en-ruta__pulse {
    position: absolute; width: 48px; height: 48px; border-radius: 50%;
    background: var(--forest-green);
    animation: pulse-ring 1.2s linear infinite;
  }
  .en-ruta__marker-icon {
    width: 40px; height: 40px; border-radius: 50%;
    display: flex; align-items: center; justify-content: center;
    border: 2px solid white; position: relative; z-index: 1;
  }
  .en-ruta__marker-icon--user { background: var(--forest-green); }
  .en-ruta__marker-icon--collector { background: #055f18; width: 44px; height: 44px; }
  .en-ruta__marker-label {
    margin-top: 4px; font-size: 0.6875rem; font-weight: 700;
    background: rgba(255,255,255,0.9); padding: 2px 8px;
    border-radius: 10px; border: 1px solid var(--outline-var);
    color: var(--forest-green);
  }
  .en-ruta__collector-marker {
    position: absolute; transform: translate(-50%, -50%);
    display: flex; flex-direction: column; align-items: center;
    z-index: 4; padding: 0;
  }
  .en-ruta__dest-marker {
    position: absolute; right: 18%; top: 22%;
    display: flex; flex-direction: column; align-items: center;
    z-index: 4; padding: 0;
  }
  .en-ruta__marker-label--dest {
    display: flex; align-items: center; gap: 4px;
    color: var(--on-surface); font-weight: 700;
  }
  .en-ruta__sheet {
    position: absolute; bottom: 0; left: 0; right: 0;
    border-radius: 16px 16px 0 0 !important;
    border-bottom: none !important;
    padding: 12px 20px 24px;
    z-index: 10;
    box-shadow: 0 -8px 24px rgba(0,0,0,0.1);
  }
  .en-ruta__handle {
    width: 48px; height: 4px; background: var(--outline-var);
    border-radius: 2px; margin: 0 auto 12px;
  }
  .en-ruta__sheet-label {
    font-size: 0.6875rem; font-weight: 600; color: var(--forest-green);
    letter-spacing: 0.08em; margin: 0 0 8px;
  }
  .en-ruta__sheet-row { display: flex; gap: 12px; margin-bottom: 12px; }
  .en-ruta__sheet-info { flex: 1.3; min-width: 0; }
  .en-ruta__empresa, .en-ruta__addr, .en-ruta__gps-coords, .en-ruta__eta {
    display: flex; align-items: flex-start; gap: 6px;
    font-size: 0.8125rem; margin: 4px 0; color: var(--on-surface-secondary);
  }
  .en-ruta__empresa { font-size: 1rem; font-weight: 700; color: var(--on-surface); }
  .en-ruta__gps-coords, .en-ruta__eta { color: var(--forest-green); font-weight: 600; }
  .en-ruta__distance {
    flex: 0.7; text-align: center; padding: 10px 12px !important;
    background: var(--surface-container) !important;
  }
  .en-ruta__distance small { font-size: 0.625rem; font-weight: 600; color: var(--on-surface-secondary); }
  .en-ruta__distance strong { font-size: 1.25rem; color: var(--forest-green); display: block; }
  .en-ruta__chips { display: flex; flex-wrap: wrap; gap: 8px; margin-bottom: 16px; }
  .en-ruta__chip {
    display: inline-flex; align-items: center; gap: 4px;
    background: var(--mint-light); padding: 6px 12px; border-radius: 16px;
    font-size: 0.75rem; font-weight: 700; color: var(--mint-dark);
  }
  .en-ruta__chip--gray { background: var(--surface-container); color: var(--on-surface); }
  .en-ruta__arrive-btn { border-radius: 12px; height: 52px; }
`;
