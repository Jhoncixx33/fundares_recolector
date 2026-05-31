import { Building2, LogOut, Map, Phone, Scale } from "lucide-react";
import { useFundares } from "../FundaresContext";
import { TopBar } from "../components/TopBar";
import { AVATAR_URL } from "../types";

export function ProfilePage() {
  const { profile, routes, logs, logout } = useFundares();
  const completedRoutes = routes.filter((r) => r.status === "COMPLETADO");
  const totalWeight = logs.reduce((s, l) => s + l.weightKg, 0);

  return (
    <div className="profile screen screen--with-nav">
      <TopBar title="Mi Cuenta" />

      <div className="profile__content">
        <img src={AVATAR_URL} alt="" className="profile__avatar" />
        <h2>{profile?.fullName ?? "Juan"}</h2>
        <p className="profile__id">
          ID Validator: {profile?.validationCode ?? "3333-55555"}
        </p>

        <div className="card profile__card">
          <ProfileRow icon={Building2} label="Empresa" value={profile?.company ?? "S/D"} />
          <hr />
          <ProfileRow icon={Phone} label="Teléfono" value={profile?.phoneNumber ?? "S/D"} />
          <hr />
          <ProfileRow icon={Map} label="Estaciones Hoy" value={`${completedRoutes.length} completadas`} />
          <hr />
          <ProfileRow icon={Scale} label="Peso Total Registrado" value={`${Math.round(totalWeight)} kg`} />
        </div>

        <button type="button" className="profile__logout" onClick={logout}>
          <LogOut size={20} />
          Reiniciar Cuenta y Datos
        </button>
      </div>

      <style>{`
        .profile__content {
          padding: 10px 20px 24px;
          display: flex; flex-direction: column; align-items: center;
          gap: 16px; flex: 1;
        }
        .profile__avatar {
          width: 96px; height: 96px; border-radius: 50%;
          object-fit: cover; border: 2px solid var(--forest-green);
        }
        .profile h2 { margin: 0; font-size: 1.375rem; }
        .profile__id { margin: 0; font-size: 0.8125rem; color: var(--on-surface-secondary); font-weight: 500; }
        .profile__card { width: 100%; padding: 16px; }
        .profile__card hr { border: none; border-top: 1px solid var(--surface-container); margin: 0; }
        .profile__row {
          display: flex; justify-content: space-between; align-items: center;
          padding: 4px 0;
        }
        .profile__row-left {
          display: flex; align-items: center; gap: 10px;
          color: var(--on-surface-secondary); font-size: 0.875rem; font-weight: 500;
        }
        .profile__row-left svg { color: var(--forest-green); }
        .profile__row strong { font-size: 0.875rem; }
        .profile__logout {
          margin-top: auto; width: 100%; height: 52px;
          background: var(--error-container); color: var(--on-error-container);
          border-radius: var(--radius-md); font-weight: 700;
          display: flex; align-items: center; justify-content: center; gap: 8px;
        }
      `}</style>
    </div>
  );
}

function ProfileRow({
  icon: Icon,
  label,
  value,
}: {
  icon: typeof Building2;
  label: string;
  value: string;
}) {
  return (
    <div className="profile__row">
      <span className="profile__row-left">
        <Icon size={20} />
        {label}
      </span>
      <strong>{value}</strong>
    </div>
  );
}
