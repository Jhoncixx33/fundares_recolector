export type RouteStatus = "PENDIENTE" | "EN_PROGRESO" | "COMPLETADO";

export interface CollectorProfile {
  id: number;
  fullName: string;
  company: string;
  phoneNumber: string;
  validationCode: string;
  registrationTime: number;
}

export interface CollectionRoute {
  id: number;
  name: string;
  destinationName: string;
  address: string;
  arrivalTimeEstMin: number;
  distanceKm: number;
  materialTypes: string;
  isPriority: boolean;
  status: RouteStatus;
  nextStopDesc: string;
  completedTimeDesc: string;
}

export interface CollectionLog {
  id: number;
  routeId: number;
  routeName: string;
  destinationName: string;
  materialType: string;
  weightKg: number;
  notes: string;
  dateTimestamp: number;
  photoUriString: string | null;
}

export type Screen =
  | { type: "loading" }
  | { type: "register" }
  | { type: "dashboard" }
  | { type: "enRuta"; routeId: number }
  | { type: "detalle"; routeId: number };

export type Tab = "dashboard" | "routes" | "logs" | "profile";

export type LocationState =
  | { type: "idle" }
  | { type: "loading" }
  | { type: "available"; lat: number; lng: number }
  | { type: "timeout" }
  | { type: "error" }
  | { type: "permissionDenied" };

export type CollectorStreamState =
  | { type: "disconnected" }
  | { type: "connecting" }
  | { type: "reconnecting" }
  | { type: "streaming"; lat: number; lng: number; speedKmh: number };

export const FUNDARES_LOGO =
  "https://lh3.googleusercontent.com/aida-public/AB6AXuCBm2u0_ophwr-QTsWsg8MG0fS7LkwisKwcBroBFtk08qKeMncaBSX0jQQA7pt20EBKpfmMXU6PDj72f2bI5IFV9XWiGJvnnyydDsGYXixCns-7FpBqtUD0tX4kWNhNJxVBke3CGtplnGPcMc3aFplFDQNkxuxcuMGimcMDQxgML4HvxtWvq3i5NZvhP-MlFV9a5RFm4HXdtM9nXiu8w1jZlBWHFFER_2IhW8bIkubXsxOG6GtP0jXmNg5py6nDzrpxIT5ATog--bs";

export const AVATAR_URL =
  "https://lh3.googleusercontent.com/aida-public/AB6AXuBsK-xG2w4IVhSFaR-_a4Tw2N7x6qpLclnGUuogn05RiA-1IXS6OwyYtUupoPithkbgKlu1rrNMhXK0cTWsDHf5Entk9M1-6o7ULcSJIV0IYcAxjxufI-92x9WZR-_eotMonBkLZKgrR5Y-trOmYdfxhOnmRRtb5qub4jJjJonp7G_QKM3rZVSzmAXvrkXHTzdj39txfgyxWJXsa4vrO6mjby0hMO3XWiDNbIkntw2RVx7dLvr1G-U2Yv8HrpjD8g0_jJUBYFSwipY";

export const MAP_IMAGE_URL =
  "https://lh3.googleusercontent.com/aida-public/AB6AXuDciFenlWSgrFg-viSz5ZPpw8c40UNM6SpCo_GfhKxhvhgFxuCgdTEhkjJETjrhO3kshc7FVXHgdZ2TneO9I-dRd_wLqv63hNYuoQsVosqighC57ejsznqQpqQ7sKK0Id5HJBEDZIl-cQYmeyTE87lxGGlZ6DvLBxNQbvhR54WbHtrZAuc0M_7hFWP9JuAuH-zKXTdVjoA71HYT1jtoJd1DwFjQt1jFnvXsy1WFjerhtEZpU0tVrSc1naiHPWoV5K8IlKNGUI5pC4s";
