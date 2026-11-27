import { useCallback, useEffect, useState } from "react";
import { Link, NavLink, Outlet } from "react-router";
import { House, PanelLeftClose, PanelLeftOpen } from "lucide-react";
import { getMyProjects } from "../api/projects";
import type { Project } from "../api/projects";
import logoDark from "../assets/donelog-logo-dark.svg";
import symbolDark from "../assets/donelog-symbol-dark.svg";
import "./AppLayout.css";

import ProfileMenu from "./ProfileMenu";

// 안쪽 화면(홈, 프로젝트)들이 받아 쓸 값의 모양
export type LayoutContext = {
  projects: Project[];
  projectsLoaded: boolean; // ← 추가: 처음 불러오기가 끝났는지
  reloadProjects: () => void;
};

// 브라우저에 저장된 접힘 상태 읽기 (실패해도 기본값으로)
function loadCollapsed() {
  try {
    return localStorage.getItem("sidebar-collapsed") === "true";
  } catch {
    return false;
  }
}

function AppLayout() {
  const [collapsed, setCollapsed] = useState(loadCollapsed);
  const [projects, setProjects] = useState<Project[]>([]);
  const [projectsLoaded, setProjectsLoaded] = useState(false);

  // 목록 다시 불러오기 (프로젝트를 만들거나 지운 뒤에도 호출)
  const reloadProjects = useCallback(() => {
    getMyProjects()
      .then(setProjects)
      .catch(() => setProjects([]))
      .finally(() => setProjectsLoaded(true));
  }, []);

  // 처음 켜질 때 한 번 불러오기
  useEffect(() => {
    reloadProjects();
  }, [reloadProjects]);

  // 접힘 상태가 바뀔 때마다 브라우저에 저장 → 새로고침해도 유지
  useEffect(() => {
    try {
      localStorage.setItem("sidebar-collapsed", String(collapsed));
    } catch {
      // 저장 못 해도 화면은 정상 동작
    }
  }, [collapsed]);

  return (
    <div className={`app ${collapsed ? "is-collapsed" : ""}`}>
      <aside className="sidebar">
        <div className="sidebar-top">
          {collapsed ? (
            // 접힘: 심볼 하나. 마우스를 올리면 펼치기 아이콘으로 바뀜
            <button
              className="icon-btn brand-toggle"
              onClick={() => setCollapsed(false)}
              aria-label="사이드바 펼치기"
              title="사이드바 펼치기"
            >
              <img src={symbolDark} alt="" className="brand-symbol" />
              <PanelLeftOpen size={18} className="brand-open-icon" />
            </button>
          ) : (
            // 펼침: 로고 + 접기 버튼
            <>
              <Link to="/" className="sidebar-brand">
                <img src={logoDark} alt="DoneLog" />
              </Link>
              <button
                className="icon-btn"
                onClick={() => setCollapsed(true)}
                aria-label="사이드바 접기"
                title="사이드바 접기"
              >
                <PanelLeftClose size={18} />
              </button>
            </>
          )}
        </div>

        <nav className="sidebar-nav">
          <NavLink to="/" end className="nav-item" title="홈">
            <House size={18} />
            <span className="label">홈</span>
          </NavLink>
        </nav>

        <div className="sidebar-section">
          <div className="sidebar-label">프로젝트</div>

          {projectsLoaded && projects.length === 0 && (
            <p className="sidebar-empty">아직 프로젝트가 없어요</p>
          )}

          <ul className="project-list">
            {projects.map((p) => (
              <li key={p.id}>
                <NavLink
                  to={`/projects/${p.id}`}
                  className="nav-item"
                  title={p.name}
                >
                  <span
                    className={`project-badge ${p.status === "COMPLETED" ? "is-done" : ""}`}
                  >
                    {p.name.charAt(0)}
                  </span>
                  <span className="label">{p.name}</span>
                </NavLink>
              </li>
            ))}
          </ul>
        </div>

        <div className="sidebar-bottom">
          <ProfileMenu />
        </div>
      </aside>

      <main className="main">
        <Outlet
          context={
            { projects, projectsLoaded, reloadProjects } satisfies LayoutContext
          }
        />
      </main>
    </div>
  );
}

export default AppLayout;
