import { useState } from 'react';
import AddForm from './AddForm.jsx';
import { api } from './api.js';
import DeleteButton from './DeleteButton.jsx';
import EntityForm from './EntityForm.jsx';
import { formatDate, STEP_STATUS } from './format.js';
import Section from './Section.jsx';
import { useLoad } from './useLoad.js';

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
    <Section title="Steps" list={list}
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
  const status = STEP_STATUS[step.status];
  const canSubmit = !isTeacher && ['TODO', 'RETURNED'].includes(step.status);
  const canReview = isTeacher && step.status === 'SUBMITTED';

  async function send(path, body) {
    await api(`/steps/${step.id}${path}`, { method: 'PUT', body });
    setOpen(null);
    onChange();
  }

  return (
    <div className="item">
      <p>
        <strong>{step.title}</strong> <span className={`label ${status.className}`}>{status.label}</span>
      </p>
      {step.dueDate && <p>Due {formatDate(step.dueDate)}</p>}
      {step.studentComment && <p className="user-text">Student: {step.studentComment}</p>}
      {step.teacherComment && <p className="user-text">Teacher: {step.teacherComment}</p>}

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
              aria-label={`Mark ${step.title} as done`}>
              Mark as done
            </button>
          )}
          {canReview && (
            <button className="btn btn-primary btn-sm" onClick={() => setOpen('comment')}
              aria-label={`Review ${step.title}`}>
              Review
            </button>
          )}
          {isTeacher && (
            <>
              <button className="btn btn-default btn-sm" onClick={() => setOpen('edit')}
                aria-label={`Edit ${step.title}`}>
                Edit
              </button>
              <DeleteButton path={`/steps/${step.id}`} name={step.title} onDeleted={onChange} />
            </>
          )}
        </div>
      )}
    </div>
  );
}
