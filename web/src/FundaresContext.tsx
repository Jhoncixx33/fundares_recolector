import {
  createContext,
  useCallback,
  useContext,
  useEffect,
  useMemo,
  useRef,
  useState,
  type ReactNode,
} from "react";
import {
  defaultRoutes,
  formatCompletedTime,
  loadData,
  saveData,
  type FundaresData,
} from "./storage";
import type {
  CollectionLog,
  CollectionRoute,
  CollectorProfile,
  CollectorStreamState,
  LocationState,
  Screen,
  Tab,
} from "./types";

interface FundaresContextValue {
  screen: Screen;
  tab: Tab;
  profile: CollectorProfile | null;
  routes: CollectionRoute[];
  logs: CollectionLog[];
  fullName: string;
  company: string;
  phoneNumber: string;
  validationCode: string;
  setFullName: (v: string) => void;
  setCompany: (v: string) => void;
  setPhoneNumber: (v: string) => void;
  setValidationCode: (v: string) => void;
  selectedMaterial: string;
  setSelectedMaterial: (v: string) => void;
  weightText: string;
  setWeightText: (v: string) => void;
  notesText: string;
  setNotesText: (v: string) => void;
  uploadedPhotoUrl: string | null;
  isUploadingPhoto: boolean;
  photoUploadError: string | null;
  showSuccessOverlay: boolean;
  toast: string | null;
  userLocation: LocationState;
  collectorStream: CollectorStreamState;
  navigateTo: (screen: Screen) => void;
  navigateBack: () => void;
  selectTab: (tab: Tab) => void;
  registerCollector: () => void;
  logout: () => void;
  onPhotoPicked: (file: File) => void;
  deletePhoto: () => void;
  finalizeAndRegister: (routeId: number) => void;
  fetchUserLocation: () => void;
  startCollectorTracking: (userLat: number, userLng: number) => void;
  stopCollectorTracking: () => void;
  showToast: (msg: string) => void;
  dismissToast: () => void;
}

const FundaresContext = createContext<FundaresContextValue | null>(null);

function adaptiveIntervalMs(speedKmh: number): number {
  if (speedKmh < 5) return 10_000;
  if (speedKmh > 30) return 2_000;
  return 5_000;
}

export function FundaresProvider({ children }: { children: ReactNode }) {
  const [data, setData] = useState<FundaresData>(() => loadData());
  const [screen, setScreen] = useState<Screen>({ type: "loading" });
  const [tab, setTab] = useState<Tab>("dashboard");
  const screenStack = useRef<Screen[]>([]);

  const [fullName, setFullName] = useState("");
  const [company, setCompany] = useState("");
  const [phoneNumber, setPhoneNumber] = useState("");
  const [validationCode, setValidationCode] = useState("");

  const [selectedMaterial, setSelectedMaterial] = useState("Plástico");
  const [weightText, setWeightText] = useState("");
  const [notesText, setNotesText] = useState("");
  const [uploadedPhotoUrl, setUploadedPhotoUrl] = useState<string | null>(null);
  const [isUploadingPhoto, setIsUploadingPhoto] = useState(false);
  const [photoUploadError, setPhotoUploadError] = useState<string | null>(null);
  const [showSuccessOverlay, setShowSuccessOverlay] = useState(false);
  const [toast, setToast] = useState<string | null>(null);

  const [userLocation, setUserLocation] = useState<LocationState>({ type: "idle" });
  const [collectorStream, setCollectorStream] = useState<CollectorStreamState>({
    type: "disconnected",
  });
  const trackingRef = useRef<ReturnType<typeof setInterval> | null>(null);
  const collectorPosRef = useRef({ lat: 0, lng: 0, speedKmh: 28 });

  const persist = useCallback((next: FundaresData) => {
    setData(next);
    saveData(next);
  }, []);

  useEffect(() => {
    const d = loadData();
    if (!d.routes.length) {
      d.routes = defaultRoutes();
      saveData(d);
    }
    setData(d);
    setScreen(d.profile ? { type: "dashboard" } : { type: "register" });
  }, []);

  const showToast = useCallback((msg: string) => {
    setToast(msg);
    setTimeout(() => setToast(null), 3000);
  }, []);

  const navigateTo = useCallback((next: Screen) => {
    setScreen((prev) => {
      screenStack.current.push(prev);
      return next;
    });
  }, []);

  const navigateBack = useCallback(() => {
    const prev = screenStack.current.pop();
    setScreen(prev ?? { type: "dashboard" });
  }, []);

  const registerCollector = useCallback(() => {
    if (
      !fullName.trim() ||
      !company.trim() ||
      !phoneNumber.trim() ||
      !validationCode.trim()
    ) {
      showToast("Por favor complete todos los campos");
      return;
    }
    const profile: CollectorProfile = {
      id: 1,
      fullName: fullName.trim(),
      company: company.trim(),
      phoneNumber: phoneNumber.trim(),
      validationCode: validationCode.trim(),
      registrationTime: Date.now(),
    };
    const next = { ...data, profile };
    persist(next);
    screenStack.current = [];
    setTab("dashboard");
    setScreen({ type: "dashboard" });
  }, [fullName, company, phoneNumber, validationCode, data, persist, showToast]);

  const logout = useCallback(() => {
    const next: FundaresData = {
      profile: null,
      routes: defaultRoutes(),
      logs: [],
      nextLogId: 1,
    };
    persist(next);
    setFullName("");
    setCompany("");
    setPhoneNumber("");
    setValidationCode("");
    screenStack.current = [];
    setScreen({ type: "register" });
  }, [persist]);

  const onPhotoPicked = useCallback(
    (file: File) => {
      setIsUploadingPhoto(true);
      setPhotoUploadError(null);
      if (file.size > 10 * 1024 * 1024) {
        setPhotoUploadError("La imagen supera el límite de 10 MB");
        setIsUploadingPhoto(false);
        return;
      }
      const reader = new FileReader();
      reader.onload = () => {
        setUploadedPhotoUrl(reader.result as string);
        setIsUploadingPhoto(false);
      };
      reader.onerror = () => {
        setPhotoUploadError("Error al cargar la imagen");
        setIsUploadingPhoto(false);
      };
      reader.readAsDataURL(file);
    },
    []
  );

  const deletePhoto = useCallback(() => {
    setUploadedPhotoUrl(null);
    setPhotoUploadError(null);
  }, []);

  const finalizeAndRegister = useCallback(
    (routeId: number) => {
      const weight = parseFloat(weightText);
      if (!weightText || Number.isNaN(weight) || weight <= 0) {
        showToast("Por favor ingrese un peso válido");
        return;
      }
      const route = data.routes.find((r) => r.id === routeId);
      if (!route) return;

      const log: CollectionLog = {
        id: data.nextLogId,
        routeId: route.id,
        routeName: route.name,
        destinationName: route.destinationName,
        materialType: selectedMaterial,
        weightKg: weight,
        notes: notesText.trim(),
        dateTimestamp: Date.now(),
        photoUriString: uploadedPhotoUrl,
      };

      const routes = data.routes.map((r) =>
        r.id === routeId
          ? {
              ...r,
              status: "COMPLETADO" as const,
              completedTimeDesc: formatCompletedTime(),
            }
          : r
      );

      const next: FundaresData = {
        ...data,
        routes,
        logs: [log, ...data.logs],
        nextLogId: data.nextLogId + 1,
      };
      persist(next);
      setShowSuccessOverlay(true);
      setTimeout(() => {
        setShowSuccessOverlay(false);
        setSelectedMaterial("Plástico");
        setWeightText("");
        setNotesText("");
        setUploadedPhotoUrl(null);
        screenStack.current = [];
        setTab("dashboard");
        setScreen({ type: "dashboard" });
      }, 2000);
    },
    [
      weightText,
      data,
      selectedMaterial,
      notesText,
      uploadedPhotoUrl,
      persist,
      showToast,
    ]
  );

  const stopCollectorTracking = useCallback(() => {
    if (trackingRef.current) {
      clearInterval(trackingRef.current);
      trackingRef.current = null;
    }
    setCollectorStream({ type: "disconnected" });
  }, []);

  const startCollectorTracking = useCallback(
    (userLat: number, userLng: number) => {
      if (trackingRef.current) return;
      setCollectorStream({ type: "connecting" });

      let collectorLat = userLat + 0.011;
      let collectorLng = userLng + 0.011;
      let speedKmh = 28;
      collectorPosRef.current = { lat: collectorLat, lng: collectorLng, speedKmh };

      setCollectorStream({
        type: "streaming",
        lat: collectorLat,
        lng: collectorLng,
        speedKmh,
      });

      const tick = () => {
        const dLat = userLat - collectorLat;
        const dLng = userLng - collectorLng;
        const distDeg = Math.sqrt(dLat * dLat + dLng * dLng);
        const intervalMs = adaptiveIntervalMs(speedKmh);

        if (distDeg > 0.0002) {
          const step = 0.0004;
          collectorLat += (dLat / distDeg) * step;
          collectorLng += (dLng / distDeg) * step;
          speedKmh = Math.min(
            70,
            Math.max(2, (distDeg * 111_000) / (intervalMs / 1000))
          );
        } else {
          speedKmh = 2;
        }

        collectorPosRef.current = { lat: collectorLat, lng: collectorLng, speedKmh };
        setCollectorStream({
          type: "streaming",
          lat: collectorLat,
          lng: collectorLng,
          speedKmh,
        });
      };

      trackingRef.current = setInterval(tick, 5000);
      tick();
    },
    []
  );

  const fetchUserLocation = useCallback(() => {
    if (userLocation.type === "loading") return;
    if (!navigator.geolocation) {
      setUserLocation({ type: "error" });
      return;
    }
    setUserLocation({ type: "loading" });
    const timeoutId = setTimeout(() => {
      setUserLocation((s) => (s.type === "loading" ? { type: "timeout" } : s));
    }, 15_000);

    navigator.geolocation.getCurrentPosition(
      (pos) => {
        clearTimeout(timeoutId);
        setUserLocation({
          type: "available",
          lat: pos.coords.latitude,
          lng: pos.coords.longitude,
        });
      },
      (err) => {
        clearTimeout(timeoutId);
        if (err.code === err.PERMISSION_DENIED) {
          setUserLocation({ type: "permissionDenied" });
        } else {
          setUserLocation({ type: "timeout" });
        }
      },
      { enableHighAccuracy: true, timeout: 14_000 }
    );
  }, [userLocation.type]);

  useEffect(() => {
    return () => {
      if (trackingRef.current) clearInterval(trackingRef.current);
    };
  }, []);

  const value = useMemo<FundaresContextValue>(
    () => ({
      screen,
      tab,
      profile: data.profile,
      routes: data.routes,
      logs: data.logs,
      fullName,
      company,
      phoneNumber,
      validationCode,
      setFullName,
      setCompany,
      setPhoneNumber,
      setValidationCode,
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
      toast,
      userLocation,
      collectorStream,
      navigateTo,
      navigateBack,
      selectTab: setTab,
      registerCollector,
      logout,
      onPhotoPicked,
      deletePhoto,
      finalizeAndRegister,
      fetchUserLocation,
      startCollectorTracking,
      stopCollectorTracking,
      showToast,
      dismissToast: () => setToast(null),
    }),
    [
      screen,
      tab,
      data,
      fullName,
      company,
      phoneNumber,
      validationCode,
      selectedMaterial,
      weightText,
      notesText,
      uploadedPhotoUrl,
      isUploadingPhoto,
      photoUploadError,
      showSuccessOverlay,
      toast,
      userLocation,
      collectorStream,
      navigateTo,
      navigateBack,
      registerCollector,
      logout,
      onPhotoPicked,
      deletePhoto,
      finalizeAndRegister,
      fetchUserLocation,
      startCollectorTracking,
      stopCollectorTracking,
      showToast,
    ]
  );

  return (
    <FundaresContext.Provider value={value}>{children}</FundaresContext.Provider>
  );
}

export function useFundares(): FundaresContextValue {
  const ctx = useContext(FundaresContext);
  if (!ctx) throw new Error("useFundares must be used within FundaresProvider");
  return ctx;
}
