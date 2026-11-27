import { BrowserRouter, Navigate, Route, Routes } from "react-router";
import AuthProvider from "./auth/AuthProvider";
import RequireAuth from "./auth/RequireAuth";
import GuestOnly from "./auth/GuestOnly";
import LoginPage from "./pages/LoginPage";
import SignupPage from "./pages/SignupPage";
import HomePage from "./pages/HomePage";
import ProjectPage from "./pages/ProjectPage";
import OverviewTab from "./pages/project/OverviewTab";
import TabPlaceholder from "./pages/project/TabPlaceholder";
import AppLayout from "./layouts/AppLayout";

function App() {
  return (
    <BrowserRouter>
      <AuthProvider>
        <Routes>
          {/* 로그인 안 한 사람만 */}
          <Route element={<GuestOnly />}>
            <Route path="/login" element={<LoginPage />} />
            <Route path="/signup" element={<SignupPage />} />
          </Route>

          {/* 로그인한 사람만 */}
          <Route element={<RequireAuth />}>
            <Route element={<AppLayout />}>
              <Route path="/" element={<HomePage />} />
              <Route path="/projects/:projectId" element={<ProjectPage />}>
                <Route index element={<Navigate to="overview" replace />} />
                <Route path="overview" element={<OverviewTab />} />
                <Route path="board" element={<TabPlaceholder title="보드" />} />
                <Route path="tasks" element={<TabPlaceholder title="작업" />} />
                <Route
                  path="schedule"
                  element={<TabPlaceholder title="일정" />}
                />
                <Route
                  path="planning"
                  element={<TabPlaceholder title="기획" />}
                />
                <Route
                  path="history"
                  element={<TabPlaceholder title="변경 기록" />}
                />
                <Route path="retro" element={<TabPlaceholder title="회고" />} />
              </Route>
            </Route>
          </Route>

          {/* 없는 주소 → 홈으로 */}
          <Route path="*" element={<Navigate to="/" replace />} />
        </Routes>
      </AuthProvider>
    </BrowserRouter>
  );
}

export default App;
