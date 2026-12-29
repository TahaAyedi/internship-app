import Avatar from './Avatar.jsx';
import Icon from './Icon.jsx';
import LanguageSwitch from './LanguageSwitch.jsx';
import { t } from './i18n.js';

// Langue, profil et déconnexion
export default function Topbar({ user, isTeacher, onLogout }) {
  return (
    <div className="topbar">
      <LanguageSwitch />
      <div className="person profile">
        <Avatar name={user.username} />
        <div><strong>{user.username}</strong> <small>{t(isTeacher ? 'Teacher' : 'Student')}</small></div>
      </div>
      <button className="btn btn-default btn-sm" type="button" onClick={onLogout}>
        <Icon name="logout" /><span>{t('Sign out')}</span>
      </button>
    </div>
  );
}
