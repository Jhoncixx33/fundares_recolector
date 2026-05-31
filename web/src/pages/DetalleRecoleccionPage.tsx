import {
  BadgeCheck,
  Camera,
  CheckCircle,
  Construction,
  FileText,
  GlassWater,
  Layers,
  Send,
  Trash2,
} from "lucide-react";
import { useRef } from "react";
import { useFundares } from "../FundaresContext";
import { TopBar } from "../components/TopBar";
import type { CollectionRoute } from "../types";

const MATERIALS = [
  { id: "Plástico", icon: Layers },
  { id: "Papel", icon: FileText },
  { id: "Vidrio", icon: GlassWater },
  { id: "Metal", icon: Construction },
] as const;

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

export function DetalleRecoleccionPage({ routeId }: { routeId: number }) {
  const {
    routes,
    navigateBack,
    selectedMaterial,
    setSelectedMaterial,
    weightText,
    setWeightText,
    notesText,
    setNotesText,
    uploadedPhotoUrl,
    isUploadingPhoto,
    photoUploadError,
    showSuccessOverlay,
    onPhotoPicked,
    deletePhoto,
    finalizeAndRegister,
    showToast,
  } = useFundares();

  const fileRef = useRef<HTMLInputElement>(null);
  const route = routes.find((r) => r.id === routeId) ?? routes[0] ?? FALLBACK_ROUTE;

  return (
    <div className="detalle screen">
      <TopBar
        title={`Detalle de Recolección - ${route.destinationName}`}
        onBack={navigateBack}
      />

      <main className="detalle__main">
        <div
          className="detalle__photo"
          role="button"
          tabIndex={0}
          onClick={() => !uploadedPhotoUrl && !isUploadingPhoto && fileRef.current?.click()}
          onKeyDown={(e) => e.key === "Enter" && fileRef.current?.click()}
        >
          <input
            ref={fileRef}
            type="file"
            accept="image/jpeg,image/png,image/webp"
            hidden
            onChange={(e) => {
              const f = e.target.files?.[0];
              if (f) onPhotoPicked(f);
              e.target.value = "";
            }}
          />
          {isUploadingPhoto && (
            <div className="detalle__photo-placeholder">
              <span className="spinner" />
              <p>Procesando imagen...</p>
            </div>
          )}
          {!isUploadingPhoto && uploadedPhotoUrl && (
            <>
              <img src={uploadedPhotoUrl} alt="Material" />
              <button
                type="button"
                className="detalle__photo-delete"
                onClick={(e) => { e.stopPropagation(); deletePhoto(); }}
                aria-label="Borrar foto"
              >
                <Trash2 size={18} />
              </button>
            </>
          )}
          {!isUploadingPhoto && !uploadedPhotoUrl && (
            <div className="detalle__photo-placeholder">
              <span className="detalle__photo-icon"><Camera size={24} /></span>
              <strong>Añadir Foto del Material</strong>
              <span>Toca para abrir la galería (JPG, PNG)</span>
            </div>
          )}
        </div>
        {photoUploadError && <p className="detalle__error">{photoUploadError}</p>}

        <section>
          <h4 className="detalle__label">TIPO DE MATERIAL</h4>
          <div className="detalle__materials">
            {MATERIALS.slice(0, 2).map(({ id, icon: Icon }) => (
              <MaterialBtn key={id} label={id} Icon={Icon} selected={selectedMaterial === id} onSelect={() => setSelectedMaterial(id)} />
            ))}
          </div>
          <div className="detalle__materials">
            {MATERIALS.slice(2).map(({ id, icon: Icon }) => (
              <MaterialBtn key={id} label={id} Icon={Icon} selected={selectedMaterial === id} onSelect={() => setSelectedMaterial(id)} />
            ))}
          </div>
        </section>

        <div className="detalle__inputs">
          <div className="field">
            <label htmlFor="weight">PESO ESTIMADO (KG)</label>
            <div className="detalle__weight-wrap">
              <input
                id="weight"
                type="number"
                step="0.01"
                min="0"
                value={weightText}
                onChange={(e) => setWeightText(e.target.value)}
                placeholder="0.00"
              />
              <span>kg</span>
            </div>
          </div>
          <div className="field">
            <label htmlFor="notes">NOTAS ADICIONALES</label>
            <input
              id="notes"
              value={notesText}
              onChange={(e) => setNotesText(e.target.value)}
              placeholder="Ej: Material pre-lavado..."
            />
          </div>
        </div>

        <div className="detalle__info card">
          <BadgeCheck size={24} color="var(--forest-green)" />
          <div>
            <strong>Información validada</strong>
            <p>
              Al registrar, los datos serán enviados automáticamente a la central de Fundares para su procesamiento logístico.
            </p>
          </div>
        </div>
      </main>

      <footer className="detalle__footer">
        <button
          type="button"
          className="btn-primary detalle__submit"
          onClick={() => {
            const w = parseFloat(weightText);
            if (!weightText || Number.isNaN(w)) {
              showToast("Por favor ingrese un peso válido");
              return;
            }
            finalizeAndRegister(route.id);
          }}
        >
          <Send size={20} />
          FINALIZAR Y REGISTRAR
        </button>
      </footer>

      {showSuccessOverlay && (
        <div className="detalle__success">
          <CheckCircle size={96} strokeWidth={1.5} />
          <h2>Registro Exitoso</h2>
          <p>Los datos han sido sincronizados con Fundares.</p>
        </div>
      )}

      <style>{detalleStyles}</style>
    </div>
  );
}

function MaterialBtn({
  label,
  Icon,
  selected,
  onSelect,
}: {
  label: string;
  Icon: typeof Layers;
  selected: boolean;
  onSelect: () => void;
}) {
  return (
    <button
      type="button"
      className={`detalle__mat-btn${selected ? " detalle__mat-btn--selected" : ""}`}
      onClick={onSelect}
    >
      <Icon size={20} />
      {label}
    </button>
  );
}

const detalleStyles = `
  .detalle__main {
    flex: 1; overflow-y: auto;
    padding: 20px; display: flex; flex-direction: column; gap: 20px;
    padding-bottom: 100px;
  }
  .detalle__photo {
    aspect-ratio: 1.77;
    border-radius: var(--radius-md);
    border: 2px solid var(--outline-var);
    background: var(--surface-low);
    overflow: hidden;
    position: relative;
    cursor: pointer;
  }
  .detalle__photo img { width: 100%; height: 100%; object-fit: cover; }
  .detalle__photo-delete {
    position: absolute; top: 10px; right: 10px;
    width: 36px; height: 36px; border-radius: 50%;
    background: rgba(0,0,0,0.6); color: white;
    display: flex; align-items: center; justify-content: center;
  }
  .detalle__photo-placeholder {
    height: 100%; display: flex; flex-direction: column;
    align-items: center; justify-content: center; gap: 8px;
    color: var(--forest-green);
  }
  .detalle__photo-icon {
    width: 56px; height: 56px; border-radius: 50%;
    background: rgba(27,94,32,0.12);
    display: flex; align-items: center; justify-content: center;
  }
  .detalle__photo-placeholder span { font-size: 0.75rem; color: var(--on-surface-secondary); }
  .detalle__error { color: var(--error); font-size: 0.875rem; margin: -12px 0 0; }
  .detalle__label {
    font-size: 0.6875rem; letter-spacing: 0.08em;
    color: var(--on-surface-secondary); margin: 0 0 8px;
  }
  .detalle__materials { display: flex; gap: 10px; margin-bottom: 10px; }
  .detalle__mat-btn {
    flex: 1; height: 52px; border-radius: var(--radius-md);
    border: 1px solid var(--outline-var);
    display: flex; align-items: center; justify-content: center; gap: 8px;
    font-weight: 700; color: var(--forest-green); background: white;
  }
  .detalle__mat-btn--selected {
    background: var(--forest-green-container); color: white; border-color: var(--forest-green-container);
  }
  .detalle__inputs { display: grid; grid-template-columns: 1fr 1fr; gap: 16px; }
  .detalle__weight-wrap { position: relative; }
  .detalle__weight-wrap span {
    position: absolute; right: 12px; top: 50%; transform: translateY(-50%);
    font-weight: 500;
  }
  .detalle__info {
    display: flex; gap: 12px; padding: 16px !important;
    background: rgba(189,239,190,0.25) !important;
    border-color: var(--mint-light) !important;
  }
  .detalle__info strong { display: block; font-size: 0.8125rem; margin-bottom: 2px; }
  .detalle__info p { margin: 0; font-size: 0.75rem; color: var(--on-surface-secondary); }
  .detalle__footer {
    position: fixed; bottom: 0; left: 50%; transform: translateX(-50%);
    width: 100%; max-width: var(--max-width);
    background: white; border-top: 1px solid var(--surface-highest);
    padding: 16px;
  }
  .detalle__submit { border-radius: 28px; height: 56px; }
  .detalle__success {
    position: fixed; inset: 0; z-index: 60;
    background: var(--forest-green);
    display: flex; flex-direction: column;
    align-items: center; justify-content: center;
    color: white; text-align: center; padding: 24px;
    animation: fade-in 0.5s ease;
  }
  .detalle__success h2 { font-size: 1.75rem; margin: 16px 0 8px; }
  .detalle__success p { opacity: 0.85; margin: 0; }
`;
