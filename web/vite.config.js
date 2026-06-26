import { defineConfig } from "vite";
import react from "@vitejs/plugin-react";
export default defineConfig({
    plugins: [react()],
    server: {
        port: 5173,
        proxy: {
            "/api/payments": {
                target: "http://localhost:8082",
                changeOrigin: true
            },
            "/api": {
                target: "http://localhost:8081",
                changeOrigin: true
            },
            "/ws": {
                target: "ws://localhost:8081",
                ws: true
            }
        }
    }
});
