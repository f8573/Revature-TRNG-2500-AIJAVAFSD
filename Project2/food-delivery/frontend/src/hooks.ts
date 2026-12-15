import { useEffect, useRef, useState } from "react";
import { errorMessage } from "./api";

export function useLoad<T>(load: () => Promise<T>, key: string) {
  const loader = useRef(load);
  loader.current = load;
  const [data, setData] = useState<T | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState("");

  useEffect(() => {
    let active = true;
    setLoading(true);
    setError("");
    setData(null);
    loader.current().then(value => {
      if (active) setData(value);
    }).catch(reason => {
      if (active) setError(errorMessage(reason));
    }).finally(() => {
      if (active) setLoading(false);
    });
    return () => { active = false; };
    // The key contains the request inputs; callers can pass an inline loader.
  }, [key]);

  return { data, loading, error };
}
