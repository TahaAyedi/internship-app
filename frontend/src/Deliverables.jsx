import AddForm from './AddForm.jsx';
import { api } from './api.js';
import DeleteButton from './DeleteButton.jsx';
import { formatDateTime } from './format.js';
import Section from './Section.jsx';
import { useLoad } from './useLoad.js';

const FIELDS = [
  { name: 'title', label: 'Title', required: true, maxLength: 100 },
  { name: 'description', label: 'Description', type: 'textarea', maxLength: 1000 },
  { name: 'url', label: 'Link', type: 'url', maxLength: 500 },
];

export default function Deliverables({ internshipId, isTeacher }) {
  const path = `/internships/${internshipId}/deliverables`;
  const list = useLoad(path);
  return (
    <Section id="deliverable" title="Deliverables" list={list} empty="No deliverables yet."
      form={!isTeacher && (
        <AddForm label="Add a deliverable" fields={FIELDS}
          onAdd={async (values) => {
            await api(path, { method: 'POST', body: values });
            list.reload();
          }}
        />
      )}
    >
      {(d) => (
        <div className="item" key={d.id}>
          <p className="item-head"><strong>{d.title}</strong> <span className="text-muted">{formatDateTime(d.submittedAt)}</span></p>
          {d.description && <p className="user-text">{d.description}</p>}
          {/* l'API n'accepte que les liens http et https */}
          {d.url && <p><a href={d.url} target="_blank" rel="noreferrer">{d.url}</a></p>}
          {!isTeacher && (
            <div className="actions">
              <DeleteButton path={`/deliverables/${d.id}`} name={d.title} onDeleted={list.reload} />
            </div>
          )}
        </div>
      )}
    </Section>
  );
}
