import Icon from './Icon.jsx';
import { t } from './i18n.js';

const SECTIONS = [
  { id: 'steps', label: 'Steps' },
  { id: 'meeting', label: 'Meetings' },
  { id: 'observation', label: 'Observations' },
  { id: 'deliverable', label: 'Deliverables' },
];

// l'adresse après # sert déjà à choisir le stage : on défile sans la changer
function showSection(id) {
  const section = document.getElementById(id);
  section?.scrollIntoView();
  section?.focus({ preventScroll: true });
}

export default function Sidebar({ isTeacher, showSections }) {
  // sur téléphone, le menu est un popover à refermer après un choix
  function closeMenu(event) {
    if (event.currentTarget.matches(':popover-open')) event.currentTarget.hidePopover();
  }

  return (
    <header className="side">
      <a className="brand" href="#/"><Icon name="brand" /><span>{t('Internship follow-up')}</span></a>
      <button className="menu-button" type="button" popoverTarget="menu">{t('Menu')}</button>
      <div className="menu" id="menu" popover="auto" onClickCapture={closeMenu}>
        <nav aria-label={t('Main')}>
          {isTeacher && (
            <a className="menu-item" href="#/" aria-current={showSections ? undefined : 'page'}>
              <Icon name="student" />{t('My students')}
            </a>
          )}
          {showSections && SECTIONS.map((s) => (
            <button className="menu-item" type="button" key={s.id} onClick={() => showSection(s.id)}>
              <Icon name={s.id} />{t(s.label)}
            </button>
          ))}
        </nav>
      </div>
    </header>
  );
}
