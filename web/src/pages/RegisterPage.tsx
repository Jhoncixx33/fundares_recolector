import {
  ArrowRight,
  Leaf,
  Package,
  Recycle,
  ShieldCheck,
  Truck,
} from "lucide-react";
import { useFundares } from "../FundaresContext";
import { FUNDARES_LOGO } from "../types";

export function RegisterPage() {
  const {
    fullName,
    company,
    phoneNumber,
    validationCode,
    setFullName,
    setCompany,
    setPhoneNumber,
    setValidationCode,
    registerCollector,
    showToast,
  } = useFundares();

  const handleSubmit = () => {
    if (!fullName || !company || !phoneNumber || !validationCode) {
      showToast("Por favor complete todos los campos");
      return;
    }
    registerCollector();
  };

  return (
    <div className="register-page screen">
      <div className="register-page__inner">
        <div className="register-page__logo-wrap">
          <img src={FUNDARES_LOGO} alt="Fundares" className="register-page__logo" />
        </div>
        <h1 className="register-page__brand">Fundares</h1>
        <p className="register-page__subtitle">Portal de Recolectores</p>

        <div className="card register-page__card">
          <div className="field">
            <label htmlFor="fullName">Nombre completo</label>
            <input
              id="fullName"
              value={fullName}
              onChange={(e) => setFullName(e.target.value)}
              placeholder="juanio"
            />
          </div>
          <div className="field">
            <label htmlFor="company">Empresa</label>
            <input
              id="company"
              value={company}
              onChange={(e) => setCompany(e.target.value)}
              placeholder="hipermaxo"
            />
          </div>
          <div className="field">
            <label htmlFor="phone">Número de teléfono</label>
            <input
              id="phone"
              type="tel"
              value={phoneNumber}
              onChange={(e) => setPhoneNumber(e.target.value)}
              placeholder="3525235235"
            />
          </div>

          <hr className="register-page__divider" />

          <div className="register-page__code-header">
            <label htmlFor="code">Código de Validación Fundares</label>
            <ShieldCheck size={20} color="var(--forest-green)" />
          </div>
          <input
            id="code"
            className="register-page__code-input"
            value={validationCode}
            onChange={(e) => setValidationCode(e.target.value)}
            placeholder="3333-55555"
          />

          <button type="button" className="btn-primary" onClick={handleSubmit}>
            Validar y Comenzar
            <ArrowRight size={20} />
          </button>

          <p className="register-page__help">
            ¿No tienes un código?{" "}
            <button
              type="button"
              className="register-page__link"
              onClick={() =>
                showToast("Contactando al supervisor de Fundares...")
              }
            >
              Contacta a tu supervisor
            </button>
          </p>
        </div>

        <div className="register-page__footer-icons">
          <Recycle size={36} strokeWidth={1.25} />
          <Truck size={36} strokeWidth={1.25} />
          <Leaf size={36} strokeWidth={1.25} />
          <Package size={36} strokeWidth={1.25} />
        </div>
      </div>

      <style>{`
        .register-page { background: var(--bg); }
        .register-page__inner {
          max-width: var(--max-width);
          margin: 0 auto;
          padding: 24px 20px 40px;
          display: flex;
          flex-direction: column;
          align-items: center;
        }
        .register-page__logo-wrap {
          width: 96px; height: 96px;
          border-radius: 50%;
          background: var(--forest-green);
          display: flex; align-items: center; justify-content: center;
        }
        .register-page__logo { width: 64px; height: 64px; object-fit: contain; }
        .register-page__brand {
          margin: 12px 0 2px;
          font-size: 1.75rem;
          font-weight: 700;
          color: var(--forest-green);
        }
        .register-page__subtitle {
          margin: 0 0 24px;
          color: var(--on-surface-secondary);
          font-weight: 500;
        }
        .register-page__card {
          width: 100%;
          padding: 20px;
          display: flex;
          flex-direction: column;
          gap: 16px;
        }
        .register-page__divider {
          border: none;
          border-top: 1px solid var(--outline-var);
          opacity: 0.5;
          margin: 4px 0;
        }
        .register-page__code-header {
          display: flex;
          justify-content: space-between;
          align-items: center;
        }
        .register-page__code-header label {
          font-weight: 700;
          color: var(--forest-green);
          font-size: 0.875rem;
        }
        .register-page__code-input {
          width: 100%;
          padding: 14px;
          text-align: center;
          font-weight: 700;
          letter-spacing: 0.15em;
          border: 1px solid var(--forest-green);
          border-radius: var(--radius-sm);
          background: var(--bg);
        }
        .register-page__help {
          text-align: center;
          font-size: 0.8125rem;
          color: var(--on-surface-secondary);
          margin: 0;
        }
        .register-page__link {
          color: var(--forest-green);
          font-weight: 700;
          text-decoration: underline;
        }
        .register-page__footer-icons {
          display: flex;
          gap: 16px;
          margin-top: 30px;
          color: var(--outline);
          opacity: 0.4;
        }
      `}</style>
    </div>
  );
}
