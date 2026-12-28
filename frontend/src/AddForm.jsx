import { useState } from 'react';
import EntityForm from './EntityForm.jsx';
import { t } from './i18n.js';

// Bouton "Add..." qui ouvre le formulaire d'ajout
export default function AddForm({ label, fields, onAdd }) {
  const [open, setOpen] = useState(false);
  if (!open) return <button className="btn btn-default" onClick={() => setOpen(true)}>{t(label)}</button>;
  return (
    <EntityForm
      fields={fields}
      onCancel={() => setOpen(false)}
      onSubmit={async (values) => {
        await onAdd(values);
        setOpen(false);
      }}
    />
  );
}
