import { useEffect, useState } from 'react';
import { api, hasToken, logout, SESSION_EXPIRED } from './api.js';
import InternshipList from './InternshipList.jsx';
import InternshipPage from './InternshipPage.jsx';
import LoginPage from './LoginPage.jsx';

// #/internships/5 -> "5" : le bouton Précédent et le rechargement fonctionnent
const selectedId = () => window.location.hash.match(/^#\/internships\/(\d+)$/)?.[1];

export default function App() {
  const [user, setUser] = useState(null);
  const [loading, setLoading] = useState(hasToken);
  const [loadError, setLoadError] = useState('');
  const [expired, setExpired] = useState(false);
  const [internshipId, setInternshipId] = useState(selectedId);

  useEffect(() => {
    const onHashChange = () => setInternshipId(selectedId());
    const onExpired = () => {
      logout();
      setUser(null);
      setExpired(true);
    };
    window.addEventListener('hashchange', onHashChange);
    window.addEventListener(SESSION_EXPIRED, onExpired);
    return () => {
      window.removeEventListener('hashchange', onHashChange);
      window.removeEventListener(SESSION_EXPIRED, onExpired);
    };
  }, []);

  // après un rechargement de la page, retrouver l'utilisateur à partir du jeton
  useEffect(() => {
    if (!hasToken()) return;
    api('/auth/me')
      .then(setUser)
      .catch((error) => {
        if (error.status !== 401) setLoadError(error.message);
      })
      .finally(() => setLoading(false));
  }, []);

  function handleLogin(newUser) {
    setExpired(false);
    setLoadError('');
    setUser(newUser);
  }

  function handleLogout() {
    logout();
    window.location.hash = '';
    setUser(null);
  }

  if (loading) return <p className="container">Loading…</p>;
  if (!user) {
    return <LoginPage onLogin={handleLogin} notice={expired ? 'Your session has ended. Sign in again.' : loadError} />;
  }

  const isTeacher = user.roles.includes('TEACHER');
  return (
    <>
      <nav className="navbar navbar-default">
        <div className="container top-bar">
          <span className="navbar-text">Signed in as {user.username}</span>
          <button className="btn btn-default navbar-btn" onClick={handleLogout}>Log out</button>
        </div>
      </nav>
      <main className="container">
        {isTeacher && !internshipId && <InternshipList />}
        {isTeacher && internshipId && (
          <>
            <p><a href="#/">Back to my students</a></p>
            <InternshipPage key={internshipId} path={`/internships/${internshipId}`} isTeacher />
          </>
        )}
        {!isTeacher && <InternshipPage path="/internships/me" isTeacher={false} />}
      </main>
    </>
  );
}
