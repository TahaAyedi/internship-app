import { useState } from 'react';
import EntityForm from './EntityForm.jsx';

// Bouton "Add..." qui ouvre le formulaire d'ajout
export default function AddForm({ label, fields, onAdd }) {
  const [open, setOpen] = useState(false);
  if (!open) return <button className="btn btn-primary" onClick={() => setOpen(true)}>{label}</button>;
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
