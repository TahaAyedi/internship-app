import Avatar from './Avatar.jsx';
import { elapsedPercent, INTERNSHIP_STATUS } from './format.js';
import Loading from './Loading.jsx';
import Track from './Track.jsx';
import { useLoad } from './useLoad.js';
import { t } from './i18n.js';

// Page d'accueil de l'enseignant : étudiants affectés
export default function InternshipList() {
  const { data: internships, error } = useLoad('/internships');
  return (
    <>
      <h1>{t('My students')}</h1>
      {error && <p className="text-danger" role="alert">{error.message}</p>}
      {!internships && !error && <Loading />}
      {internships?.length === 0 && <p className="text-muted">{t('No students are assigned to you yet.')}</p>}
      {internships?.length > 0 && (
        <ul className="students">
          {internships.map((i) => {
            const time = elapsedPercent(i);
            return (
              <li key={i.id}>
                <a className="sheet" href={`#/internships/${i.id}`}>
                  <span className="top">
                    <span className="person">
                      <Avatar name={i.studentName} />
                      <span>{i.studentName}<small>{i.companyName}</small></span>
                    </span>
                    <span className={`status status-${i.status}`}>{INTERNSHIP_STATUS[i.status]}</span>
                  </span>
                  <span className="subject">{i.subject}</span>
                  <span>
                    <Track done={i.progress} time={time} />
                    <span className="track-text">
                      <span><strong>{i.progress} %</strong> {t('of steps validated')}</span>
                      <span><strong>{time} %</strong> {t('of time elapsed')}</span>
                    </span>
                  </span>
                </a>
              </li>
            );
          })}
        </ul>
      )}
    </>
  );
}
