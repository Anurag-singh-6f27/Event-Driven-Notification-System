import axios from "axios";

const API = axios.create({
    baseURL: "http://localhost:8080"
});

export const publishNotification = (data) =>
    API.post("/notifications", data);

export const getUserNotifications = (userId) =>
    API.get(`/notifications/${userId}`);

export const getAllNotifications = () =>
    API.get("/notifications");

export const getRedisCache = (userId) =>
    API.get(`/notifications/redis/${userId}`);

export const getRedisKeys = () =>
    API.get("/notifications/redis/keys");