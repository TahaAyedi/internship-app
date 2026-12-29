import AddForm from './AddForm.jsx';
import { api } from './api.js';
import { formatDateTime } from './format.js';
import Section from './Section.jsx';
import { useLoad } from './useLoad.js';
import { t } from './i18n.js';

const TYPES = [
  { value: 'OBSERVATION', label: 'Observation' },
  { value: 'RECOMMENDATION', label: 'Recommendation' },
];
const FIELDS = [
  { name: 'type', label: 'Type', type: 'select', options: TYPES, required: true },
  { name: 'content', label: 'Text', type: 'textarea', required: true, maxLength: 2000 },
];

export default function Observations({ internshipId, isTeacher }) {
  const path = `/internships/${internshipId}/observations`;
  const list = useLoad(path);
  return (
    <Section id="observation" title="Observations and recommendations" list={list} empty="No observations yet."
      form={isTeacher && (
        <AddForm label="Add an observation" fields={FIELDS}
          onAdd={async (values) => {
            await api(path, { method: 'POST', body: values });
            list.reload();
          }}
        />
      )}
    >
      {(o) => (
        <div className="item" key={o.id}>
          <p className="item-head">
            <strong>{t(TYPES.find((type) => type.value === o.type).label)}</strong>{' '}
            <span className="text-muted">{formatDateTime(o.createdAt)}</span>
          </p>
          <p className="user-text">{o.content}</p>
        </div>
      )}
    </Section>
  );
}
