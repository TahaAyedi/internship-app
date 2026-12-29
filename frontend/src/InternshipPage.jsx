import Avatar from './Avatar.jsx';
import Deliverables from './Deliverables.jsx';
import { elapsedPercent, formatDate, INTERNSHIP_STATUS } from './format.js';
import Loading from './Loading.jsx';
import Meetings from './Meetings.jsx';
import Observations from './Observations.jsx';
import Steps from './Steps.jsx';
import Track from './Track.jsx';
import { useLoad } from './useLoad.js';
import { t } from './i18n.js';

// Page du stage, commune à l'enseignant et à l'étudiant
export default function InternshipPage({ path, isTeacher }) {
  const { data: internship, error, reload } = useLoad(path);

  if (error) {
    // 404 pour l'étudiant sans stage : ce n'est pas une panne
    return (
      <>
        <h1>{t(isTeacher ? 'Internship' : 'My internship')}</h1>
        <p role="alert">{error.message}</p>
      </>
    );
  }
  if (!internship) return <Loading />;

  const person = isTeacher
    ? { label: 'Student', name: internship.studentName, email: internship.studentEmail }
    : { label: 'Supervising teacher', name: internship.teacherName, email: internship.teacherEmail };

  const time = elapsedPercent(internship);

  return (
    <>
      <header className="overview sheet">
        <div>
          <h1>{internship.subject}</h1>
          <span className={`status status-${internship.status}`}>{INTERNSHIP_STATUS[internship.status]}</span>
        </div>
        <p className="percent"><strong>{internship.progress} %</strong> {t('of steps validated')}</p>
        <div className="timeline">
          <Track done={internship.progress} time={time} />
          <p className="track-text">
            <span>{formatDate(internship.startDate)}</span>
            <span><strong>{time} %</strong> {t('of time elapsed (orange mark)')}</span>
            <span>{formatDate(internship.endDate)}</span>
          </p>
        </div>
        <div className="facts">
          <div className="person">
            <Avatar name={person.name} />
            <div>
              <small>{t(person.label)}</small>
              <strong>{person.name}</strong>
              <a href={`mailto:${person.email}`}>{person.email}</a>
            </div>
          </div>
          <div className="person">
            <div>
              <small>{t('Company')}</small>
              <strong>{internship.companyName}</strong>
              {internship.companyAddress}
            </div>
          </div>
        </div>
      </header>
      <div className="follow-up">
        <Steps internshipId={internship.id} isTeacher={isTeacher} onChange={reload} />
        <div className="rest">
          <Meetings internshipId={internship.id} isTeacher={isTeacher} />
          <Observations internshipId={internship.id} isTeacher={isTeacher} />
          <Deliverables internshipId={internship.id} isTeacher={isTeacher} />
        </div>
      </div>
    </>
  );
}
