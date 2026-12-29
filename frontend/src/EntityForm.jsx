import { useId, useState } from 'react';
import { t } from './i18n.js';

const DEFAULT_ACTIONS = [{ value: 'save', label: 'Save', className: 'btn-primary' }];

// Formulaire commun à toutes les pages.
// fields : { name, label, type, required, maxLength, options }
// onSubmit(values, action) : les erreurs de l'API sont affichées dans le formulaire
export default function EntityForm({ fields, initial = {}, actions = DEFAULT_ACTIONS, onSubmit, onCancel }) {
  const id = useId();
  const [error, setError] = useState(null);
  const [sending, setSending] = useState(false);

  async function handleSubmit(event) {
    event.preventDefault();
    const action = event.nativeEvent.submitter?.value ?? actions[0].value;
    // un champ vide est envoyé comme null
    const values = Object.fromEntries(
      [...new FormData(event.currentTarget)].map(([name, value]) => [name, value.trim() || null]),
    );
    setError(null);
    setSending(true);
    try {
      await onSubmit(values, action);
    } catch (e) {
      setError(e);
    }
    setSending(false);
  }

  return (
    <form className="entity-form" onSubmit={handleSubmit}>
      {error && <p className="text-danger" role="alert">{error.message}</p>}
      {fields.map(({ name, label, type = 'text', options, required, maxLength }) => {
        const props = {
          id: `${id}-${name}`,
          name,
          required,
          maxLength,
          className: 'form-control',
          defaultValue: initial[name] ?? '',
        };
        return (
          <div className="form-group" key={name}>
            <label htmlFor={props.id}>{required ? t(label) : t('{0} (optional)', t(label))}</label>
            {type === 'textarea' && <textarea rows="3" {...props} />}
            {type === 'select' && (
              <select {...props}>
                {options.map((o) => <option key={o.value} value={o.value}>{t(o.label)}</option>)}
              </select>
            )}
            {type !== 'textarea' && type !== 'select' && <input type={type} {...props} />}
            {error?.fields?.[name] && <span className="text-danger">{error.fields[name]}</span>}
          </div>
        );
      })}
      <div className="actions">
        {actions.map((a) => (
          <button key={a.value} value={a.value} className={`btn ${a.className}`} disabled={sending}>{t(a.label)}</button>
        ))}
        <button type="button" className="btn btn-default" onClick={onCancel} disabled={sending}>{t('Cancel')}</button>
      </div>
    </form>
  );
}
