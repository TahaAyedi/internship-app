import { INTERNSHIP_STATUS } from './format.js';
import { useLoad } from './useLoad.js';

// Page d'accueil de l'enseignant : étudiants affectés
export default function InternshipList() {
  const { data: internships, error } = useLoad('/internships');
  return (
    <>
      <h1>My students</h1>
      {error && <p className="text-danger" role="alert">{error.message}</p>}
      {!internships && !error && <p>Loading…</p>}
      {internships?.length === 0 && <p>No students are assigned to you yet.</p>}
      {internships?.length > 0 && (
        <div className="table-responsive">
          <table className="table table-striped">
            <thead>
              <tr><th>Student</th><th>Subject</th><th>Company</th><th>Status</th><th>Progress</th></tr>
            </thead>
            <tbody>
              {internships.map((i) => (
                <tr key={i.id}>
                  <td><a href={`#/internships/${i.id}`}>{i.studentName}</a></td>
                  <td>{i.subject}</td>
                  <td>{i.companyName}</td>
                  <td>{INTERNSHIP_STATUS[i.status]}</td>
                  <td>{i.progress} %</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </>
  );
}
