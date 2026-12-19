import { useEffect, useState } from "react";
import {apiFetch, getErrorMessage} from "../api/clients";
import { useAuth } from "../auth/AuthContext.tsx";
import type { NotificationItem, Page } from "../types.ts"
import {formatDate} from "../utils/format.ts";

export default function Notifications() {

    const [notifications, setNotifications] = useState<NotificationItem[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const { token } = useAuth();

    useEffect(() => {
        async function load() {
            setError("");
            try {
                const data = await apiFetch<Page<NotificationItem>>(
                    "/api/notifications"
                );
                setNotifications(data.items ?? []);
            } catch (exception) {
                setError(getErrorMessage(exception))
            } finally {
                setLoading(false);
            }
        }

        load();

    }, []);

    useEffect(() => {
        if (!token) return;

        let active = true;

        const protocol = window.location.protocol === "https:" ? "wss" : "ws";
        const socket = new WebSocket(
            `${protocol}://${window.location.host}/ws/notifications?token=${token}`
        );

        socket.onmessage = (event) => {
            const incoming: NotificationItem = JSON.parse(event.data);
            setNotifications((prev) =>
                prev.some((n) => n.id === incoming.id) ? prev : [incoming, ...prev]
            );
        };

        socket.onerror = () => {
            if (active) setError("Live connection broken");
        };

        return () => {
            active = false;
            socket.close();
        };

    }, [token]);


    async function markAsRead(id: string) {
        try {
            await apiFetch<unknown>(`/api/notifications/${id}/read`, { method: "POST" });
            setNotifications((prev) =>
                prev.map((n) => (n.id === id ? { ...n, read: true } : n))
            );
        } catch (exception) {
            setError(getErrorMessage(exception))
        }
    }

    return (
        <div>
            {error && <p>{error}</p>}
            {loading && <p>Loading…</p>}

            {!loading && notifications.length === 0 && <p>You do not have any notifications.</p>}

            {notifications.length > 0 && (
                <ul>
                    {notifications.map((n) => (
                        <li key={n.id}>
                            [{n.type}] {n.message} –{" "}
                            {formatDate(n.createdAt)}
                            {!n.read && (
                                <button onClick={() => markAsRead(n.id)}>
                                    Mark as read
                                </button>
                            )}
                        </li>
                    ))}
                </ul>
            )}
        </div>
    );
}