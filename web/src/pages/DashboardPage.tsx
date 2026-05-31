import {
  ArrowRight,
  CheckCircle,
  ChevronRight,
  Cloud,
  Droplets,
  Map as MapIcon,
  MapPin,
  Recycle,
  TreePine,
} from "lucide-react";
import { useState, type ReactNode } from "react";
import { useFundares } from "../FundaresContext";
import { TopBar } from "../components/TopBar";
import type { CollectionRoute } from "../types";
import { AVATAR_URL } from "../types";

export function DashboardPage() {
  const {
    profile,
    routes,
    logs,
    navigateTo,
    selectTab,
    logout,
  } = useFundares();
  const [showLogout, setShowLogout] = useState(false);

  const completedRoutes = routes.filter((r) => r.status === "COMPLETADO");
  const completedCount = completedRoutes.length;
  const extraWeight = logs.reduce((s, l) => s + l.weightKg, 0);
  const totalWeightKg = 450 + extraWeight;
  const totalKm = 12.4 + Math.max(0, completedCount - 1) * 4.2;
  const treesSaved = 12 + Math.floor(extraWeight * 0.02);
  const co2Avoided = 85 + Math.floor(extraWeight * 0.15);
  const waterSaved = 1200 + Math.floor(extraWeight * 2.5);

  const startRoute = () => {
    const pending = routes.find((r) => r.status === "PENDIENTE");
    navigateTo({ type: "enRuta", routeId: pending?.id ?? 1 });
  };

  return (
    <div className="dashboard screen screen--with-nav">
      <TopBar
        left={
          <button
            type="button"
            className="dashboard__avatar-btn"
            onClick={() => setShowLogout(true)}
            aria-label="Cerrar sesión"
          >
            <img src={AVATAR_URL} alt="" className="dashboard__avatar" />
          </button>
        }
        title="Fundares"
      />

      <main className="dashboard__main">
        <section className="dashboard__welcome">
          <h2>Hola, {profile?.fullName ?? "Juan"}</h2>
          <span className="dashboard__badge">
            <CheckCircle size={16} />
            {completedCount} Recolecciones completadas hoy
          </span>
        </section>

        <section
          className="dashboard__cta card"
          role="button"
          tabIndex={0}
          onClick={startRoute}
          onKeyDown={(e) => e.key === "Enter" && startRoute()}
        >
          <Recycle className="dashboard__cta-bg" size={140} />
          <p className="dashboard__cta-label">ACCIÓN RÁPIDA</p>
          <h3>INICIAR NUEVA RECOLECCIÓN</h3>
          <button type="button" className="dashboard__cta-btn" onClick={(e) => { e.stopPropagation(); startRoute(); }}>
            COMENZAR RUTA
            <ArrowRight size={16} />
          </button>
        </section>

        <div className="dashboard__stats">
          <div className="card dashboard__stat">
            <MapPin size={24} color="#055f18" />
            <div>
              <span className="dashboard__stat-label">Km Recorridos</span>
              <strong>{totalKm.toFixed(1)} km</strong>
            </div>
          </div>
          <div className="card dashboard__stat">
            <TreePine size={24} color="#055f18" />
            <div>
              <span className="dashboard__stat-label">Peso Total</span>
              <strong>{Math.round(totalWeightKg)} kg</strong>
            </div>
          </div>
        </div>

        <section>
          <h3 className="dashboard__section-title">Tu Impacto Ambiental</h3>
          <div className="dashboard__impact-scroll">
            <ImpactCard icon={<TreePine size={24} />} label="Árboles Salvados" value={`${treesSaved} árboles`} />
            <ImpactCard icon={<Cloud size={24} />} label="CO2 Evitado" value={`${co2Avoided} kg`} />
            <ImpactCard icon={<Droplets size={24} />} label="Agua Ahorrada" value={`${waterSaved.toLocaleString("es")} L`} />
          </div>
        </section>

        <section className="dashboard__routes-header">
          <h3>Rutas de Hoy</h3>
          <button type="button" className="dashboard__link" onClick={() => selectTab("routes")}>
            Ver todo
          </button>
        </section>

        {routes.map((route) => (
          <RouteItem
            key={route.id}
            route={route}
            onClick={() => {
              if (route.status === "PENDIENTE" || route.status === "EN_PROGRESO") {
                navigateTo({ type: "enRuta", routeId: route.id });
              }
            }}
          />
        ))}
      </main>

      {showLogout && (
        <div className="modal-overlay" role="dialog">
          <div className="modal card">
            <h3>Cerrar Sesión</h3>
            <p>¿Deseas reiniciar la aplicación y borrar todos los datos locales?</p>
            <div className="modal__actions">
              <button type="button" onClick={() => setShowLogout(false)}>Cancelar</button>
              <button type="button" className="modal__danger" onClick={() => { setShowLogout(false); logout(); }}>
                Reiniciar
              </button>
            </div>
          </div>
        </div>
      )}

      <style>{dashboardStyles}</style>
    </div>
  );
}

function ImpactCard({ icon, label, value }: { icon: ReactNode; label: string; value: string }) {
  return (
    <div className="dashboard__impact card">
      <span className="dashboard__impact-icon">{icon}</span>
      <div>
        <small>{label}</small>
        <strong>{value}</strong>
      </div>
    </div>
  );
}

function RouteItem({ route, onClick }: { route: CollectionRoute; onClick: () => void }) {
  const done = route.status === "COMPLETADO";
  return (
    <button type="button" className={`route-item card${done ? " route-item--done" : ""}`} onClick={onClick}>
      <div className="route-item__left">
        <span className={`route-item__icon${done ? " route-item__icon--done" : ""}`}>
          {done ? <CheckCircle size={24} /> : route.name.includes("Compostaje") ? <Recycle size={24} /> : <MapIcon size={24} />}
        </span>
        <div>
          <strong>{route.name}</strong>
          <span>{done ? `Completado ${route.completedTimeDesc}` : route.nextStopDesc}</span>
        </div>
      </div>
      <div className="route-item__right">
        <span className={`route-item__pill${done ? " route-item__pill--done" : ""}`}>
          {done ? "Completado" : "Pendiente"}
        </span>
        <ChevronRight size={20} />
      </div>
    </button>
  );
}

const dashboardStyles = `
  .dashboard__avatar-btn {
    width: 36px; height: 36px;
    border-radius: 50%;
    overflow: hidden;
    border: 1px solid var(--outline-var);
    padding: 0;
  }
  .dashboard__avatar { width: 100%; height: 100%; object-fit: cover; }
  .dashboard__main { padding: 10px 16px 24px; display: flex; flex-direction: column; gap: 20px; }
  .dashboard__welcome h2 { margin: 0; font-size: 1.5rem; }
  .dashboard__badge {
    display: inline-flex; align-items: center; gap: 6px;
    background: var(--mint-light); color: var(--mint-dark);
    padding: 6px 12px; border-radius: 20px; font-size: 0.8125rem; font-weight: 500; margin-top: 8px;
  }
  .dashboard__cta {
    position: relative; overflow: hidden;
    background: var(--forest-green-container) !important;
    border-color: var(--outline) !important;
    min-height: 180px; padding: 20px;
    cursor: pointer;
  }
  .dashboard__cta-bg {
    position: absolute; right: -8px; bottom: -8px;
    color: rgba(255,255,255,0.08); pointer-events: none;
  }
  .dashboard__cta-label { color: rgba(255,255,255,0.9); font-size: 0.75rem; letter-spacing: 0.05em; margin: 0; }
  .dashboard__cta h3 { color: white; margin: 4px 0 0; font-size: 1.125rem; }
  .dashboard__cta-btn {
    margin-top: auto; align-self: flex-end;
    background: white; color: var(--forest-green);
    font-weight: 700; padding: 10px 16px; border-radius: 8px;
    display: inline-flex; align-items: center; gap: 6px;
  }
  .dashboard__stats { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
  .dashboard__stat { padding: 16px; display: flex; flex-direction: column; gap: 8px; }
  .dashboard__stat-label { font-size: 0.75rem; color: var(--on-surface-secondary); }
  .dashboard__stat strong { font-size: 1.125rem; }
  .dashboard__section-title { margin: 0 0 12px; font-size: 1.125rem; }
  .dashboard__impact-scroll {
    display: flex; gap: 16px; overflow-x: auto; padding-bottom: 4px;
    -webkit-overflow-scrolling: touch;
  }
  .dashboard__impact {
    min-width: 140px; height: 110px; padding: 12px;
    background: var(--mint-light) !important; border: none !important;
    display: flex; flex-direction: column; justify-content: space-between;
    flex-shrink: 0;
  }
  .dashboard__impact-icon { color: var(--forest-green); }
  .dashboard__impact small { font-size: 0.6875rem; color: var(--mint-dark); opacity: 0.8; }
  .dashboard__impact strong { font-size: 1rem; color: var(--mint-dark); }
  .dashboard__routes-header { display: flex; justify-content: space-between; align-items: center; }
  .dashboard__routes-header h3 { margin: 0; font-size: 1.125rem; }
  .dashboard__link { color: var(--forest-green); font-weight: 600; font-size: 0.875rem; }
  .route-item {
    width: 100%; text-align: left; padding: 12px;
    display: flex; justify-content: space-between; align-items: center;
    margin-bottom: 0;
  }
  .route-item--done { background: rgba(189,239,190,0.2) !important; }
  .route-item__left { display: flex; align-items: center; gap: 12px; flex: 1; min-width: 0; }
  .route-item__icon {
    width: 44px; height: 44px; border-radius: 8px;
    background: var(--surface-container); color: var(--forest-green);
    display: flex; align-items: center; justify-content: center; flex-shrink: 0;
  }
  .route-item__icon--done { background: var(--mint-light); }
  .route-item__left strong { display: block; font-size: 0.875rem; }
  .route-item__left span { font-size: 0.75rem; color: var(--on-surface-secondary); }
  .route-item__right { display: flex; flex-direction: column; align-items: flex-end; gap: 4px; color: var(--on-surface-secondary); }
  .route-item__pill {
    font-size: 0.6875rem; font-weight: 600; padding: 2px 8px; border-radius: 12px;
    background: var(--surface-highest);
  }
  .route-item__pill--done { background: var(--mint-light); color: #426e47; }
  .modal-overlay {
    position: fixed; inset: 0; background: rgba(0,0,0,0.4);
    display: flex; align-items: center; justify-content: center; z-index: 50; padding: 24px;
  }
  .modal { padding: 24px; max-width: 360px; width: 100%; }
  .modal h3 { margin: 0 0 8px; }
  .modal p { color: var(--on-surface-secondary); margin: 0 0 20px; }
  .modal__actions { display: flex; justify-content: flex-end; gap: 12px; }
  .modal__danger { color: var(--error); font-weight: 700; }
`;
