import { useEffect, useRef, useState } from "react";
import type { CSSProperties } from "react";
import { useNavigate } from "react-router";
import { LogOut, Moon, Sun } from "lucide-react";
import { useAuth } from "../auth/AuthContext";
import { useTheme } from "../theme/useTheme";

function ProfileMenu() {
  const { member, logout } = useAuth();
  const navigate = useNavigate();
  const { theme, toggleTheme } = useTheme();
  const [open, setOpen] = useState(false);
  const [position, setPosition] = useState<CSSProperties>({});
  const buttonRef = useRef<HTMLButtonElement>(null);
  const menuRef = useRef<HTMLDivElement>(null);

  // 열 때 버튼 위치를 재서, 메뉴를 버튼 바로 위에 띄움
  const toggle = () => {
    if (!open && buttonRef.current) {
      const rect = buttonRef.current.getBoundingClientRect();
      setPosition({ left: rect.left, bottom: window.innerHeight - rect.top + 8 });
    }
    setOpen(!open);
  };

  // 열려 있을 때만: 바깥 클릭이나 Esc로 닫기
  useEffect(() => {
    if (!open) return;
    const onMouseDown = (e: MouseEvent) => {
      const target = e.target as Node;
      if (!menuRef.current?.contains(target) && !buttonRef.current?.contains(target)) {
        setOpen(false);
      }
    };
    const onKeyDown = (e: KeyboardEvent) => {
      if (e.key === "Escape") setOpen(false);
    };
    document.addEventListener("mousedown", onMouseDown);
    document.addEventListener("keydown", onKeyDown);
    return () => {
      document.removeEventListener("mousedown", onMouseDown);
      document.removeEventListener("keydown", onKeyDown);
    };
  }, [open]);

  const handleLogout = async () => {
    setOpen(false);
    await logout();
    navigate("/login", { replace: true });
  };

  if (!member) return null;

  return (
    <>
      <button
        ref={buttonRef}
        className={`profile-btn ${open ? "is-open" : ""}`}
        onClick={toggle}
        aria-haspopup="menu"
        aria-expanded={open}
        title={member.name}
      >
        <span className="avatar">{member.name.charAt(0)}</span>
        <span className="label profile-text">
          <span className="profile-name">{member.name}</span>
          <span className="profile-email">{member.email}</span>
        </span>
      </button>

      {open && (
        <div ref={menuRef} className="profile-menu" role="menu" style={position}>
          <div className="profile-menu-head">{member.email}</div>

          <button
            className="menu-item"
            role="menuitemcheckbox"
            aria-checked={theme === "dark"}
            onClick={toggleTheme}
          >
            {theme === "dark" ? <Moon size={16} /> : <Sun size={16} />}
            <span className="menu-item-text">다크 모드</span>
            <span className={`switch ${theme === "dark" ? "is-on" : ""}`} aria-hidden="true">
              <span className="switch-knob" />
            </span>
          </button>

          <div className="menu-divider" />

          <button className="menu-item" role="menuitem" onClick={handleLogout}>
            <LogOut size={16} />
            로그아웃
          </button>
        </div>
      )}
    </>
  );
}

export default ProfileMenu;