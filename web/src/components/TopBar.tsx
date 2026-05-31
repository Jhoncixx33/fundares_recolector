import { ArrowLeft, Bell } from "lucide-react";
import type { ReactNode } from "react";

export function TopBar({
  title,
  onBack,
  left,
  children,
}: {
  title?: string;
  onBack?: () => void;
  left?: ReactNode;
  children?: ReactNode;
}) {
  return (
    <header className="top-bar">
      <div className="top-bar__left">
        {onBack && (
          <button type="button" className="icon-btn" onClick={onBack} aria-label="Volver">
            <ArrowLeft size={22} />
          </button>
        )}
        {left}
        {title && <span className="top-bar__title">{title}</span>}
      </div>
      <div style={{ display: "flex", alignItems: "center", gap: 4 }}>
        {children}
        <button type="button" className="icon-btn" aria-label="Notificaciones">
          <Bell size={22} />
        </button>
      </div>
    </header>
  );
}
