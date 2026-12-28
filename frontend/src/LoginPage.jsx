import { useState } from 'react';
import { login } from './api.js';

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
    <div className="container" style={{ marginTop: 40 }}>
      <div className="col-md-6 col-md-offset-3">
        <div className="panel panel-default">
          <div className="panel-heading">
            <h1 className="panel-title">Teacher and student sign in</h1>
          </div>
          <div className="panel-body">
            {notice && !error && <p role="status">{notice}</p>}
            {error && <p className="text-danger" role="alert">{error}</p>}
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label htmlFor="username">Username</label>
                <input className="form-control" id="username" name="username" autoComplete="username" required />
              </div>
              <div className="form-group">
                <label htmlFor="password">Password</label>
                <input className="form-control" id="password" name="password" type="password"
                  autoComplete="current-password" required />
              </div>
              <button className="btn btn-primary" disabled={sending}>Sign in</button>
            </form>
          </div>
        </div>
      </div>
    </div>
  );
}
