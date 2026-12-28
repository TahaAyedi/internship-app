import Deliverables from './Deliverables.jsx';
import { formatDate, INTERNSHIP_STATUS } from './format.js';
import Meetings from './Meetings.jsx';
import Observations from './Observations.jsx';
import Steps from './Steps.jsx';
import { useLoad } from './useLoad.js';

// Page du stage, commune à l'enseignant et à l'étudiant
export default function InternshipPage({ path, isTeacher }) {
  const { data: internship, error, reload } = useLoad(path);

  if (error) {
    // 404 pour l'étudiant sans stage : ce n'est pas une panne
    return (
      <>
        <h1>{isTeacher ? 'Internship' : 'My internship'}</h1>
        <p role="alert">{error.message}</p>
      </>
    );
  }
  if (!internship) return <p>Loading…</p>;

  const person = isTeacher
    ? { label: 'Student', name: internship.studentName, email: internship.studentEmail }
    : { label: 'Supervising teacher', name: internship.teacherName, email: internship.teacherEmail };

  return (
    <>
      <h1>{internship.subject}</h1>
      <dl className="dl-horizontal">
        <dt>{person.label}</dt>
        <dd>{person.name}, <a href={`mailto:${person.email}`}>{person.email}</a></dd>
        <dt>Company</dt>
        <dd>{[internship.companyName, internship.companyAddress].filter(Boolean).join(', ')}</dd>
        <dt>Dates</dt>
        <dd>{formatDate(internship.startDate)} to {formatDate(internship.endDate)}</dd>
        <dt>Status</dt>
        <dd>{INTERNSHIP_STATUS[internship.status]}</dd>
      </dl>
      <p>Progress: <strong>{internship.progress} %</strong> of steps validated</p>
      <div className="progress" aria-hidden="true">
        <div className="progress-bar" style={{ width: `${internship.progress}%` }} />
      </div>

      <Steps internshipId={internship.id} isTeacher={isTeacher} onChange={reload} />
      <Meetings internshipId={internship.id} isTeacher={isTeacher} />
      <Observations internshipId={internship.id} isTeacher={isTeacher} />
      <Deliverables internshipId={internship.id} isTeacher={isTeacher} />
    </>
  );
}
