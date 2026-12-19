import { useEffect, useState } from "react";
import { ApiError, apiFetch } from "../api/clients";
import { useAuth } from "../auth/AuthContex";

type NotificationItem = {
    id: string;
    type: string;
    message: string;
    read: boolean;
    createdAt: string;
};

type NotificationPage = {
    items: NotificationItem[],
    page: number,
    size: number,
    totalElements: number
}

export default function Notifications() {
    const [notifications, setNotifications] = useState<NotificationItem[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState("");

    const { token } = useAuth();

    useEffect(() => {
        async function load() {
            setError("");
            try {
                const data = await apiFetch<NotificationPage>(
                    "/api/notifications"
                );
                setNotifications(data.items ?? []);
            } catch (exception) {
                if (exception instanceof ApiError) setError(exception.message);
                else setError("Can not connect to the server!");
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
            if (exception instanceof ApiError) setError(exception.message);
            else setError("Can not connect to the server!");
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
                            {new Date(n.createdAt).toLocaleString("pl-PL")}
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