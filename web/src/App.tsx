import { BottomBar } from "./components/BottomBar";
import { FundaresProvider, useFundares } from "./FundaresContext";
import { DashboardPage } from "./pages/DashboardPage";
import { DetalleRecoleccionPage } from "./pages/DetalleRecoleccionPage";
import { EnRutaPage } from "./pages/EnRutaPage";
import { LogsPage } from "./pages/LogsPage";
import { ProfilePage } from "./pages/ProfilePage";
import { RegisterPage } from "./pages/RegisterPage";

function AppContent() {
  const { screen, tab, selectTab, toast, dismissToast } = useFundares();

  if (screen.type === "loading") {
    return (
      <div className="app-shell screen" style={{ alignItems: "center", justifyContent: "center" }}>
        <span className="spinner" aria-label="Cargando" />
      </div>
    );
  }

  if (screen.type === "register") {
    return (
      <div className="app-shell">
        <RegisterPage />
        {toast && <div className="toast" onClick={dismissToast}>{toast}</div>}
      </div>
    );
  }

  if (screen.type === "enRuta") {
    return (
      <div className="app-shell">
        <EnRutaPage routeId={screen.routeId} />
        {toast && <div className="toast" onClick={dismissToast}>{toast}</div>}
      </div>
    );
  }

  if (screen.type === "detalle") {
    return (
      <div className="app-shell">
        <DetalleRecoleccionPage routeId={screen.routeId} />
        {toast && <div className="toast" onClick={dismissToast}>{toast}</div>}
      </div>
    );
  }

  return (
    <div className="app-shell">
      {tab === "dashboard" && <DashboardPage />}
      {tab === "routes" && <EnRutaPage routeId={1} embedded />}
      {tab === "logs" && <LogsPage />}
      {tab === "profile" && <ProfilePage />}
      <BottomBar current={tab} onSelect={selectTab} />
      {toast && <div className="toast" onClick={dismissToast}>{toast}</div>}
    </div>
  );
}

export default function App() {
  return (
    <FundaresProvider>
      <AppContent />
    </FundaresProvider>
  );
}
