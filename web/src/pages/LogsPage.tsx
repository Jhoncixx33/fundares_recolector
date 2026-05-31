import { Leaf, ScrollText } from "lucide-react";
import { useFundares } from "../FundaresContext";
import { TopBar } from "../components/TopBar";

export function LogsPage() {
  const { logs } = useFundares();

  return (
    <div className="logs screen screen--with-nav">
      <TopBar title="Historial de Recolecciones" />

      {logs.length === 0 ? (
        <div className="logs__empty">
          <ScrollText size={64} strokeWidth={1.25} />
          <h3>No has registrado recolecciones todavía</h3>
          <p>
            Las recolecciones confirmadas en tus rutas aparecerán listadas aquí con su respectivo peso e impacto ambiental.
          </p>
        </div>
      ) : (
        <ul className="logs__list">
          {logs.map((log) => (
            <li key={log.id} className="card logs__item">
              <div className="logs__item-header">
                <span className="logs__item-title">
                  <span className="logs__icon"><Leaf size={18} /></span>
                  {log.routeName}
                </span>
                <time>
                  {new Date(log.dateTimestamp).toLocaleString("es", {
                    day: "2-digit",
                    month: "2-digit",
                    year: "numeric",
                    hour: "numeric",
                    minute: "2-digit",
                    hour12: true,
                  })}
                </time>
              </div>
              <hr />
              <div className="logs__item-body">
                {log.photoUriString && (
                  <img src={log.photoUriString} alt="" className="logs__photo" />
                )}
                <div>
                  <p>Material: <strong>{log.materialType}</strong></p>
                  <p className="logs__weight">Peso Recogido: {log.weightKg} kg</p>
                  {log.notes && <p className="logs__notes">Notas: &quot;{log.notes}&quot;</p>}
                </div>
              </div>
            </li>
          ))}
        </ul>
      )}

      <style>{`
        .logs__empty, .logs__list { padding: 16px; }
        .logs__empty {
          flex: 1; display: flex; flex-direction: column;
          align-items: center; justify-content: center;
          text-align: center; gap: 12px; color: var(--outline);
          padding: 48px 24px;
        }
        .logs__empty h3 { color: var(--on-surface); margin: 0; }
        .logs__empty p { color: var(--on-surface-secondary); font-size: 0.8125rem; margin: 0; max-width: 320px; }
        .logs__list { list-style: none; margin: 0; padding-top: 0; display: flex; flex-direction: column; gap: 12px; }
        .logs__item { padding: 16px; }
        .logs__item-header { display: flex; justify-content: space-between; align-items: center; gap: 8px; }
        .logs__item-title { display: flex; align-items: center; gap: 8px; font-weight: 700; font-size: 0.9375rem; }
        .logs__icon {
          width: 32px; height: 32px; border-radius: 50%;
          background: var(--mint-light); color: var(--forest-green);
          display: flex; align-items: center; justify-content: center;
        }
        .logs__item-header time { font-size: 0.6875rem; color: var(--on-surface-secondary); white-space: nowrap; }
        .logs__item hr { border: none; border-top: 1px solid var(--surface-container); margin: 10px 0; }
        .logs__item-body { display: flex; gap: 16px; align-items: center; }
        .logs__photo { width: 72px; height: 72px; object-fit: cover; border-radius: 8px; flex-shrink: 0; }
        .logs__item-body p { margin: 2px 0; font-size: 0.875rem; }
        .logs__weight { font-weight: 700 !important; color: var(--forest-green) !important; }
        .logs__notes { color: var(--on-surface-secondary); font-size: 0.8125rem !important; }
      `}</style>
    </div>
  );
}
