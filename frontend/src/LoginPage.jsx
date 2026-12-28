import { useState } from 'react';
import LanguageSwitch from './LanguageSwitch.jsx';
import { login } from './api.js';
import { t } from './i18n.js';

export default function LoginPage({ onLogin, notice }) {
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    const form = new FormData(event.currentTarget);
    setError('');
    setSending(true);
    try {
      onLogin(await login(form.get('username'), form.get('password')));
    } catch (e) {
      setError(e.message);
      setSending(false);
    }
  }

  return (
    <div className="sign-in">
      <div className="sign-in-intro">
        <div>
          <p className="brand">{t('Internship follow-up')}</p>
          <p>{t('Steps, meetings, observations and deliverables, shared by the student and the supervising teacher.')}</p>
        </div>
        <div className="sign-in-art" />
      </div>
      <main>
        <LanguageSwitch />
        <h1>{t('Teacher and student sign in')}</h1>
        {notice && !error && <p className="alert alert-info" role="status">{notice}</p>}
        {error && <p className="alert alert-danger" role="alert">{error}</p>}
        <form onSubmit={handleSubmit}>
          <div className="form-group">
            <label htmlFor="username">{t('Username')}</label>
            <input className="form-control" id="username" name="username" autoComplete="username" required />
          </div>
          <div className="form-group">
            <label htmlFor="password">{t('Password')}</label>
            <input className="form-control" id="password" name="password" type="password"
              autoComplete="current-password" required />
          </div>
          <button className="btn btn-primary" disabled={sending}>{t('Sign in')}</button>
        </form>
      </main>
    </div>
  );
}
