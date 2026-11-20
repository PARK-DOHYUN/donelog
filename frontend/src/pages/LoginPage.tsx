import { useState } from "react";
import type { ChangeEvent, FormEvent } from "react";
import { Link, useLocation, useNavigate } from "react-router";
import { login } from "../api/auth";
import type { ApiError } from "../api/client";
import logo from "../assets/donelog-logo.svg";
import logoDark from "../assets/donelog-logo-dark.svg";
import "./AuthPage.css";
import { useAuth } from "../auth/AuthContext";
function LoginPage() {
  const navigate = useNavigate();

  const location = useLocation();

  const { setMember } = useAuth();
  const from = location.state?.from ?? "/"; // 원래 가려던 곳 (없으면 홈)

  const signedUp = location.state?.signedUp === true; // 회원가입하고 넘어왔는지

  const [form, setForm] = useState({
    email: "",
    password: "",
    rememberMe: false,
  });
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({});
  const [formError, setFormError] = useState("");
  const [submitting, setSubmitting] = useState(false);

  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    const { name, type, value, checked } = e.target;
    // 체크박스는 checked(true/false), 나머지는 value(글자)
    setForm({ ...form, [name]: type === "checkbox" ? checked : value });
  };

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault();
    setFieldErrors({});
    setFormError("");
    setSubmitting(true);
    try {
            const member = await login(form)
      setMember(member)                     // 게시판에 "로그인 중" 적기
      navigate(from, { replace: true })     // 원래 가려던 곳으로
    } catch (err) {
      const error = err as ApiError;
      if (error.errors && error.errors.length > 0) {
        setFieldErrors(
          Object.fromEntries(error.errors.map((fe) => [fe.field, fe.message])),
        );
      } else {
        setFormError(error.message); // 401: 이메일 또는 비밀번호가 올바르지 않습니다.
      }
    } finally {
      setSubmitting(false);
    }
  };

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-logo">
          <img src={logo} alt="DoneLog" className="logo-light" />
          <img src={logoDark} alt="DoneLog" className="logo-dark" />
        </div>
        <h1 className="auth-title">로그인</h1>
        <p className="auth-sub">다시 오신 걸 환영해요.</p>

        <form className="auth-form" onSubmit={handleSubmit} noValidate>
          {signedUp && !formError && (
            <div className="form-notice">
              가입이 완료됐어요. 로그인해 주세요.
            </div>
          )}
          {formError && <div className="form-error">{formError}</div>}

          <div className={`field ${fieldErrors.email ? "has-error" : ""}`}>
            <label htmlFor="email">이메일</label>
            <input
              id="email"
              name="email"
              type="email"
              value={form.email}
              onChange={handleChange}
              autoComplete="email"
            />
            {fieldErrors.email && (
              <span className="field-error">{fieldErrors.email}</span>
            )}
          </div>

          <div className={`field ${fieldErrors.password ? "has-error" : ""}`}>
            <label htmlFor="password">비밀번호</label>
            <input
              id="password"
              name="password"
              type="password"
              value={form.password}
              onChange={handleChange}
              autoComplete="current-password"
            />
            {fieldErrors.password && (
              <span className="field-error">{fieldErrors.password}</span>
            )}
          </div>

          <label className="check">
            <input
              type="checkbox"
              name="rememberMe"
              checked={form.rememberMe}
              onChange={handleChange}
            />
            로그인 상태 유지
          </label>

          <button className="btn-primary" type="submit" disabled={submitting}>
            {submitting ? "로그인 중..." : "로그인"}
          </button>
        </form>

        <p className="auth-footer">
          아직 계정이 없나요? <Link to="/signup">회원가입</Link>
        </p>
      </div>
    </div>
  );
}

export default LoginPage;
