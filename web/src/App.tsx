import { AuthProvider } from "./context/AuthContext";
import { WorkspaceRouter } from "./routes/WorkspaceRouter";

export function App() {
  return (
    <AuthProvider>
      <WorkspaceRouter />
    </AuthProvider>
  );
}
