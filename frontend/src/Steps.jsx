import { useState } from 'react';
import AddForm from './AddForm.jsx';
import { api } from './api.js';
import DeleteButton from './DeleteButton.jsx';
import EntityForm from './EntityForm.jsx';
import { formatDate, STEP_STATUS } from './format.js';
import Section from './Section.jsx';
import { useLoad } from './useLoad.js';
import { t } from './i18n.js';

const STEP_FIELDS = [
  { name: 'title', label: 'Title', required: true, maxLength: 100 },
  { name: 'dueDate', label: 'Due date', type: 'date' },
];
const COMMENT_FIELDS = [{ name: 'comment', label: 'Comment', type: 'textarea', maxLength: 1000 }];
const SUBMIT_ACTIONS = [{ value: 'submit', label: 'Submit for validation', className: 'btn-primary' }];
const REVIEW_ACTIONS = [
  { value: 'validate', label: 'Validate', className: 'btn-success' },
  { value: 'return', label: 'Return to student', className: 'btn-warning' },
];

// onChange : l'avancement du stage doit être relu
export default function Steps({ internshipId, isTeacher, onChange }) {
  const list = useLoad(`/internships/${internshipId}/steps`);

  function refresh() {
    list.reload();
    onChange();
  }

  return (
    <Section id="steps" title="Steps" list={list}
      empty={isTeacher ? 'No steps yet. Add the first one.' : 'Your teacher has not added any steps yet.'}
      form={isTeacher && (
        <AddForm label="Add a step" fields={STEP_FIELDS}
          onAdd={async (values) => {
            await api(`/internships/${internshipId}/steps`, { method: 'POST', body: values });
            refresh();
          }}
        />
      )}
    >
      {(step) => <Step key={step.id} step={step} isTeacher={isTeacher} onChange={refresh} />}
    </Section>
  );
}

function Step({ step, isTeacher, onChange }) {
  // formulaire ouvert : 'edit', 'comment' ou null
  const [open, setOpen] = useState(null);
  const canSubmit = !isTeacher && ['TODO', 'RETURNED'].includes(step.status);
  const canReview = isTeacher && step.status === 'SUBMITTED';

  async function send(path, body) {
    await api(`/steps/${step.id}${path}`, { method: 'PUT', body });
    setOpen(null);
    onChange();
  }

  return (
    <div className="item step">
      <StepIcon status={step.status} />
      <div>
        <p className="item-head">
          <strong>{step.title}</strong>
          <span className={`status status-${step.status}`}>{STEP_STATUS[step.status]}</span>
        </p>
        {step.dueDate && <p className="text-muted">{t('Due {0}', formatDate(step.dueDate))}</p>}
        {step.studentComment && <p className="comment user-text"><strong>{t('Student')}</strong>{step.studentComment}</p>}
        {step.teacherComment && <p className="comment user-text"><strong>{t('Teacher')}</strong>{step.teacherComment}</p>}

        {open === 'edit' && (
          <EntityForm fields={STEP_FIELDS} initial={step} onCancel={() => setOpen(null)}
            onSubmit={(values) => send('', values)} />
        )}
        {open === 'comment' && (
          <EntityForm fields={COMMENT_FIELDS} actions={isTeacher ? REVIEW_ACTIONS : SUBMIT_ACTIONS}
            onCancel={() => setOpen(null)} onSubmit={(values, action) => send(`/${action}`, values)} />
        )}
        {!open && (
          <div className="actions">
            {canSubmit && (
              <button className="btn btn-primary btn-sm" onClick={() => setOpen('comment')}
                aria-label={t('Mark {0} as done', step.title)}>
                {t('Mark as done')}
              </button>
            )}
            {canReview && (
              <button className="btn btn-primary btn-sm" onClick={() => setOpen('comment')}
                aria-label={t('Review {0}', step.title)}>
                {t('Review')}
              </button>
            )}
            {isTeacher && (
              <>
                <button className="btn btn-default btn-sm" onClick={() => setOpen('edit')}
                  aria-label={t('Edit {0}', step.title)}>
                  {t('Edit')}
                </button>
                <DeleteButton path={`/steps/${step.id}`} name={step.title} onDeleted={onChange} />
              </>
            )}
          </div>
        )}
      </div>
    </div>
  );
}

// Le statut est aussi écrit en toutes lettres : l'icône est décorative
const STEP_ICONS = {
  TODO: null,
  SUBMITTED: 'M12 7v5l3 2',
  VALIDATED: 'M8 12.5l2.7 2.7L16 9.5',
  RETURNED: 'M8 11h6a2.5 2.5 0 0 1 0 5h-3M10.5 8.5L8 11l2.5 2.5',
};

function StepIcon({ status }) {
  return (
    <svg className={`step-icon step-icon-${status}`} viewBox="0 0 24 24" fill="none" stroke="currentColor"
      strokeWidth="2" strokeLinecap="round" strokeLinejoin="round" aria-hidden="true">
      <circle cx="12" cy="12" r="10" />
      {STEP_ICONS[status] && <path d={STEP_ICONS[status]} />}
    </svg>
  );
}
