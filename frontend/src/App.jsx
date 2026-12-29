import { useEffect, useState } from 'react';
import { api, hasToken, logout, SESSION_EXPIRED } from './api.js';
import InternshipList from './InternshipList.jsx';
import InternshipPage from './InternshipPage.jsx';
import Loading from './Loading.jsx';
import LoginPage from './LoginPage.jsx';
import Sidebar from './Sidebar.jsx';
import Topbar from './Topbar.jsx';
import { t } from './i18n.js';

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

  if (loading) return <main className="page"><Loading /></main>;
  if (!user) {
    return <LoginPage onLogin={handleLogin} notice={expired ? t('Your session has ended. Sign in again.') : loadError} />;
  }

  const isTeacher = user.roles.includes('TEACHER');
  return (
    <div className="shell">
      <Sidebar isTeacher={isTeacher} showSections={!isTeacher || Boolean(internshipId)} />
      <div className="content">
        <Topbar user={user} isTeacher={isTeacher} onLogout={handleLogout} />
        <main className="page">
          {isTeacher && !internshipId && <InternshipList />}
          {isTeacher && internshipId && (
            <>
              <p className="back"><a href="#/">{t('Back to my students')}</a></p>
              <InternshipPage key={internshipId} path={`/internships/${internshipId}`} isTeacher />
            </>
          )}
          {!isTeacher && <InternshipPage path="/internships/me" isTeacher={false} />}
        </main>
      </div>
    </div>
  );
}
