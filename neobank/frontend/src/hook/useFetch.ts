import { useEffect, useState } from "react";
import { apiFetch, getErrorMessage } from "../api/clients";

export function useFetch<T>(path: string | null) {
    const [data, setData] = useState<T | null>(null);
    const [loading, setLoading] = useState(path !== null);
    const [error, setError] = useState("");
    const [reloadKey, setReloadKey] = useState(0);

    useEffect(() => {
        if (path === null) return;
        const url = path;
        let cancelled = false;

        async function load() {
            setLoading(true);
            setError("");
            try {
                const result = await apiFetch<T>(url);
                if (!cancelled) setData(result);
            } catch (exception) {
                if (!cancelled) setError(getErrorMessage(exception));
            } finally {
                if (!cancelled) setLoading(false);
            }
        }

        load();
        return () => {
            cancelled = true;
        };
    }, [path, reloadKey]);

    return { data, setData, loading, error, reload: () => setReloadKey((k) => k + 1) };
}