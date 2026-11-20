import { useState } from 'react'
import type { ChangeEvent, FormEvent } from 'react'
import { Link, useNavigate } from 'react-router'
import { signup } from '../api/auth'
import type { ApiError } from '../api/client'
import logo from '../assets/donelog-logo.svg'
import logoDark from '../assets/donelog-logo-dark.svg'
import './AuthPage.css'

function SignupPage() {
  const navigate = useNavigate()
  const [form, setForm] = useState({ email: '', password: '', name: '' })
  const [fieldErrors, setFieldErrors] = useState<Record<string, string>>({})
  const [formError, setFormError] = useState('')
  const [submitting, setSubmitting] = useState(false)

  // 입력칸에 글자를 칠 때마다 form 값 갱신
  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    setForm({ ...form, [e.target.name]: e.target.value })
  }

  const handleSubmit = async (e: FormEvent) => {
    e.preventDefault() // 페이지 새로고침 막기
    setFieldErrors({})
    setFormError('')
    setSubmitting(true)
    try {
      await signup(form)
      navigate('/login', { state: { signedUp: true } }) // "가입하고 왔어요" 쪽지 같이 보내기
    } catch (err) {
      const error = err as ApiError
      if (error.errors && error.errors.length > 0) {
        // 400: 칸별 에러를 { email: '...', password: '...' } 모양으로 바꾸기
        setFieldErrors(Object.fromEntries(error.errors.map((fe) => [fe.field, fe.message])))
      } else {
        // 409 중복 이메일, 서버 꺼짐 등
        setFormError(error.message)
      }
    } finally {
      setSubmitting(false)
    }
  }

  return (
    <div className="auth-page">
      <div className="auth-card">
        <div className="auth-logo">
          <img src={logo} alt="DoneLog" className="logo-light" />
          <img src={logoDark} alt="DoneLog" className="logo-dark" />
        </div>
        <h1 className="auth-title">회원가입</h1>
        <p className="auth-sub">프로젝트의 흐름을 기록해 보세요.</p>

        <form className="auth-form" onSubmit={handleSubmit} noValidate>
          {formError && <div className="form-error">{formError}</div>}

          <div className={`field ${fieldErrors.email ? 'has-error' : ''}`}>
            <label htmlFor="email">이메일</label>
            <input id="email" name="email" type="email" value={form.email}
                   onChange={handleChange} autoComplete="email" />
            {fieldErrors.email && <span className="field-error">{fieldErrors.email}</span>}
          </div>

          <div className={`field ${fieldErrors.password ? 'has-error' : ''}`}>
            <label htmlFor="password">비밀번호</label>
            <input id="password" name="password" type="password" value={form.password}
                   onChange={handleChange} autoComplete="new-password" placeholder="8~64자" />
            {fieldErrors.password && <span className="field-error">{fieldErrors.password}</span>}
          </div>

          <div className={`field ${fieldErrors.name ? 'has-error' : ''}`}>
            <label htmlFor="name">이름</label>
            <input id="name" name="name" value={form.name}
                   onChange={handleChange} autoComplete="name" />
            {fieldErrors.name && <span className="field-error">{fieldErrors.name}</span>}
          </div>

          <button className="btn-primary" type="submit" disabled={submitting}>
            {submitting ? '가입 중...' : '가입하기'}
          </button>
        </form>

        <p className="auth-footer">
          이미 계정이 있나요? <Link to="/login">로그인</Link>
        </p>
      </div>
    </div>
  )
}

export default SignupPage