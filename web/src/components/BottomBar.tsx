import {
  LayoutDashboard,
  Map,
  ScrollText,
  User,
} from "lucide-react";
import type { Tab } from "../types";

const tabs: { id: Tab; label: string; Icon: typeof LayoutDashboard }[] = [
  { id: "dashboard", label: "Dashboard", Icon: LayoutDashboard },
  { id: "routes", label: "Routes", Icon: Map },
  { id: "logs", label: "Logs", Icon: ScrollText },
  { id: "profile", label: "Profile", Icon: User },
];

export function BottomBar({
  current,
  onSelect,
}: {
  current: Tab;
  onSelect: (tab: Tab) => void;
}) {
  return (
    <nav className="bottom-bar" role="navigation">
      {tabs.map(({ id, label, Icon }) => {
        const selected = current === id;
        return (
          <button
            key={id}
            type="button"
            className={`bottom-bar__item${selected ? " bottom-bar__item--selected" : ""}`}
            onClick={() => onSelect(id)}
            aria-current={selected ? "page" : undefined}
          >
            <span className="bottom-bar__indicator">
              <Icon size={22} strokeWidth={selected ? 2.5 : 1.75} />
            </span>
            <span className="bottom-bar__label">{label}</span>
          </button>
        );
      })}
      <style>{`
        .bottom-bar {
          position: fixed;
          bottom: 0;
          left: 50%;
          transform: translateX(-50%);
          width: 100%;
          max-width: var(--max-width);
          height: var(--nav-height);
          display: flex;
          background: var(--surface);
          border-top: 1px solid var(--surface-highest);
          border-radius: 16px 16px 0 0;
          box-shadow: 0 -4px 16px rgba(0,0,0,0.06);
          z-index: 30;
          padding-bottom: env(safe-area-inset-bottom, 0);
        }
        .bottom-bar__item {
          flex: 1;
          display: flex;
          flex-direction: column;
          align-items: center;
          justify-content: center;
          gap: 2px;
          color: var(--on-surface-secondary);
          font-size: 11px;
          font-weight: 600;
        }
        .bottom-bar__item--selected {
          color: var(--forest-green);
        }
        .bottom-bar__indicator {
          padding: 4px 16px;
          border-radius: 20px;
        }
        .bottom-bar__item--selected .bottom-bar__indicator {
          background: var(--mint-light);
          color: var(--mint-dark);
        }
        .bottom-bar__label { line-height: 1.2; }
      `}</style>
    </nav>
  );
}
