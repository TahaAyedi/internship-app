import { useState } from 'react';
import AddForm from './AddForm.jsx';
import { api } from './api.js';
import DeleteButton from './DeleteButton.jsx';
import EntityForm from './EntityForm.jsx';
import { formatDateTime, LOCALE } from './format.js';
import Section from './Section.jsx';
import { useLoad } from './useLoad.js';
import { t } from './i18n.js';

const FIELDS = [
  { name: 'dateTime', label: 'Date and time', type: 'datetime-local', required: true },
  { name: 'location', label: 'Location', maxLength: 200 },
  { name: 'notes', label: 'Notes', type: 'textarea', maxLength: 2000 },
];

export default function Meetings({ internshipId, isTeacher }) {
  const list = useLoad(`/internships/${internshipId}/meetings`);
  return (
    <Section id="meeting" title="Meetings" list={list} empty="No meetings yet."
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
  const date = new Date(meeting.dateTime);
  const name = t('meeting of {0}', when);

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
    <div className="item meeting">
      <div className="day" aria-hidden="true">
        <strong>{date.getDate()}</strong>
        {date.toLocaleDateString(LOCALE, { month: 'short' })}
      </div>
      <div>
        <p className="item-head"><strong>{when}</strong>{meeting.location && <span>{meeting.location}</span>}</p>
        {meeting.notes && <p className="user-text">{meeting.notes}</p>}
        {isTeacher && (
          <div className="actions">
            <button className="btn btn-default btn-sm" onClick={() => setEditing(true)}
              aria-label={t('Edit {0}', name)}>
              {t('Edit')}
            </button>
            <DeleteButton path={`/meetings/${meeting.id}`} name={name} onDeleted={onChange} />
          </div>
        )}
      </div>
    </div>
  );
}
