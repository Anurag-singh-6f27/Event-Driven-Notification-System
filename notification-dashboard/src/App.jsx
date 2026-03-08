import { useState } from "react";
import {
    publishNotification,
    getUserNotifications,
    getAllNotifications,
    getRedisCache,
    getRedisKeys
} from "./services/api";

function App() {

    const [publishUserId, setPublishUserId] = useState("");
    const [type, setType] = useState("EMAIL");
    const [message, setMessage] = useState("");

    const [searchUserId, setSearchUserId] = useState("");

    const [dbNotifications, setDbNotifications] = useState([]);
    const [redisNotifications, setRedisNotifications] = useState([]);
    const [redisKeys, setRedisKeys] = useState([]);

    const sendNotification = async () => {
        await publishNotification({
            userId: publishUserId,
            type,
            message
        });

        alert("Notification sent");

        setPublishUserId("");
        setMessage("");
    };

    const searchNotifications = async () => {
        const res = await getUserNotifications(searchUserId);
        setDbNotifications(res.data);
    };

    const loadAllNotifications = async () => {
        const res = await getAllNotifications();
        setDbNotifications(res.data);
    };

    const viewRedisCache = async () => {
        const res = await getRedisCache(searchUserId);
        setRedisNotifications(res.data);
    };

    const viewRedisKeys = async () => {
        const res = await getRedisKeys();
        setRedisKeys(res.data);
    };

    const section = {
        background: "#1f2937",
        padding: "30px",
        borderRadius: "10px",
        marginBottom: "40px"
    };

    const button = {
        padding: "8px 18px",
        borderRadius: "6px",
        border: "none",
        marginLeft: "10px",
        cursor: "pointer",
        color: "white",
        fontWeight: "500"
    };

    const th = {
        border: "1px solid #374151",
        padding: "10px",
        textAlign: "left",
        background: "#111827"
    };

    const td = {
        border: "1px solid #374151",
        padding: "10px"
    };

    return (
        <div
            style={{
                width: "100vw",
                minHeight: "100vh",
                background: "#111827",
                padding: "60px",
                color: "white",
                fontFamily: "Arial"
            }}
        >

            <h1 style={{ fontSize: "40px", marginBottom: "50px" }}>
                Notification Dashboard
            </h1>

            {/* Publish Notification */}

            <div style={section}>

                <h2>Publish Notification</h2>

                <input
                    placeholder="User ID"
                    value={publishUserId}
                    onChange={(e) => setPublishUserId(e.target.value)}
                />

                <select
                    value={type}
                    onChange={(e) => setType(e.target.value)}
                    style={{ marginLeft: "10px" }}
                >
                    <option>EMAIL</option>
                    <option>SMS</option>
                    <option>PUSH</option>
                </select>

                <input
                    placeholder="Message"
                    value={message}
                    onChange={(e) => setMessage(e.target.value)}
                    style={{ marginLeft: "10px", width: "260px" }}
                />

                <button
                    style={{ ...button, background: "#3b82f6" }}
                    onClick={sendNotification}
                >
                    Send
                </button>

            </div>

            {/* Database Notifications */}

            <div style={section}>

                <h2>Database Notifications</h2>

                <input
                    placeholder="User ID"
                    value={searchUserId}
                    onChange={(e) => setSearchUserId(e.target.value)}
                />

                <button
                    style={{ ...button, background: "#10b981" }}
                    onClick={searchNotifications}
                >
                    Search
                </button>

                <button
                    style={{ ...button, background: "#6366f1" }}
                    onClick={loadAllNotifications}
                >
                    Load All
                </button>

                <table
                    style={{
                        width: "100%",
                        marginTop: "25px",
                        borderCollapse: "collapse",
                        tableLayout: "fixed"
                    }}
                >

                    <thead>
                    <tr>
                        <th style={th}>User</th>
                        <th style={th}>Type</th>
                        <th style={th}>Message</th>
                    </tr>
                    </thead>

                    <tbody>

                    {dbNotifications.map((n) => (
                        <tr key={n.id}>
                            <td style={td}>{n.userId}</td>
                            <td style={td}>{n.type}</td>
                            <td style={td}>{n.message}</td>
                        </tr>
                    ))}

                    </tbody>

                </table>

            </div>

            {/* Redis Section */}

            <div style={section}>

                <h2>Redis Cache</h2>

                <button
                    style={{ ...button, background: "#f59e0b", marginLeft: 0 }}
                    onClick={viewRedisCache}
                >
                    View Cached Notifications
                </button>

                <button
                    style={{ ...button, background: "#ef4444" }}
                    onClick={viewRedisKeys}
                >
                    View Redis Keys
                </button>

                <h3 style={{ marginTop: "25px" }}>Cached Notifications</h3>

                <table
                    style={{
                        width: "100%",
                        marginTop: "10px",
                        borderCollapse: "collapse",
                        tableLayout: "fixed"
                    }}
                >

                    <thead>
                    <tr>
                        <th style={th}>User</th>
                        <th style={th}>Type</th>
                        <th style={th}>Message</th>
                    </tr>
                    </thead>

                    <tbody>

                    {redisNotifications.map((n, i) => (
                        <tr key={i}>
                            <td style={td}>{n.userId}</td>
                            <td style={td}>{n.type}</td>
                            <td style={td}>{n.message}</td>
                        </tr>
                    ))}

                    </tbody>

                </table>

                <h3 style={{ marginTop: "30px" }}>Redis Keys</h3>

                <ul>
                    {redisKeys.map((key, i) => (
                        <li key={i}>{key}</li>
                    ))}
                </ul>

            </div>

        </div>
    );
}

export default App;