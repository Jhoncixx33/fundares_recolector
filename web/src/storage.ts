import type { CollectionLog, CollectionRoute, CollectorProfile } from "./types";

const KEY = "fundares_web_v1";

export interface FundaresData {
  profile: CollectorProfile | null;
  routes: CollectionRoute[];
  logs: CollectionLog[];
  nextLogId: number;
}

export function defaultRoutes(): CollectionRoute[] {
  return [
    {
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
    },
    {
      id: 2,
      name: "Planta de Compostaje",
      destinationName: "Compostera Metropolitana",
      address: "Camino Rural Km 4.5",
      arrivalTimeEstMin: 22,
      distanceKm: 8.5,
      materialTypes: "Residuos Orgánicos",
      isPriority: false,
      status: "COMPLETADO",
      nextStopDesc: "Completado 08:45 AM",
      completedTimeDesc: "08:45 AM",
    },
    {
      id: 3,
      name: "Zona Industrial #4",
      destinationName: "Metalúrgica del Sur",
      address: "Av. de los Metales 789",
      arrivalTimeEstMin: 15,
      distanceKm: 4.3,
      materialTypes: "Metal & Vidrio",
      isPriority: false,
      status: "PENDIENTE",
      nextStopDesc: "Próxima parada: 12:00 PM",
      completedTimeDesc: "",
    },
  ];
}

export function loadData(): FundaresData {
  try {
    const raw = localStorage.getItem(KEY);
    if (!raw) {
      return {
        profile: null,
        routes: defaultRoutes(),
        logs: [],
        nextLogId: 1,
      };
    }
    const parsed = JSON.parse(raw) as FundaresData;
    if (!parsed.routes?.length) {
      parsed.routes = defaultRoutes();
    }
    return parsed;
  } catch {
    return {
      profile: null,
      routes: defaultRoutes(),
      logs: [],
      nextLogId: 1,
    };
  }
}

export function saveData(data: FundaresData): void {
  localStorage.setItem(KEY, JSON.stringify(data));
}

export function formatCompletedTime(): string {
  return new Date().toLocaleTimeString("es", {
    hour: "numeric",
    minute: "2-digit",
    hour12: true,
  });
}
