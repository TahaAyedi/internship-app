import { useState } from 'react';
import AddForm from './AddForm.jsx';
import { api } from './api.js';
import DeleteButton from './DeleteButton.jsx';
import EntityForm from './EntityForm.jsx';
import { formatDateTime } from './format.js';
import Section from './Section.jsx';
import { useLoad } from './useLoad.js';

const FIELDS = [
  { name: 'dateTime', label: 'Date and time', type: 'datetime-local', required: true },
  { name: 'location', label: 'Location', maxLength: 200 },
  { name: 'notes', label: 'Notes', type: 'textarea', maxLength: 2000 },
];

export default function Meetings({ internshipId, isTeacher }) {
  const list = useLoad(`/internships/${internshipId}/meetings`);
  return (
    <Section title="Meetings" list={list} empty="No meetings yet."
      form={isTeacher && (
        <AddForm label="Add a meeting" fields={FIELDS}
          onAdd={async (values) => {
            await api(`/internships/${internshipId}/meetings`, { method: 'POST', body: values });
            list.reload();
          }}
        />
      )}
    >
      {(meeting) => <Meeting key={meeting.id} meeting={meeting} isTeacher={isTeacher} onChange={list.reload} />}
    </Section>
  );
}

function Meeting({ meeting, isTeacher, onChange }) {
  const [editing, setEditing] = useState(false);
  const when = formatDateTime(meeting.dateTime);

  if (editing) {
    return (
      <div className="item">
        {/* datetime-local n'accepte pas les secondes ici : 2027-01-15T10:30 */}
        <EntityForm fields={FIELDS} initial={{ ...meeting, dateTime: meeting.dateTime.slice(0, 16) }}
          onCancel={() => setEditing(false)}
          onSubmit={async (values) => {
            await api(`/meetings/${meeting.id}`, { method: 'PUT', body: values });
            setEditing(false);
            onChange();
          }}
        />
      </div>
    );
  }
  return (
    <div className="item">
      <p><strong>{when}</strong>{meeting.location && `, ${meeting.location}`}</p>
      {meeting.notes && <p className="user-text">{meeting.notes}</p>}
      {isTeacher && (
        <div className="actions">
          <button className="btn btn-default btn-sm" onClick={() => setEditing(true)}
            aria-label={`Edit meeting of ${when}`}>
            Edit
          </button>
          <DeleteButton path={`/meetings/${meeting.id}`} name={`meeting of ${when}`} onDeleted={onChange} />
        </div>
      )}
    </div>
  );
}
