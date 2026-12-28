import { useState } from 'react';
import { api } from './api.js';

export default function DeleteButton({ path, name, onDeleted }) {
  const [error, setError] = useState('');
  const [sending, setSending] = useState(false);

  async function handleClick() {
    if (!window.confirm(`Delete ${name}?`)) return;
    setError('');
    setSending(true);
    try {
      await api(path, { method: 'DELETE' });
      onDeleted();
    } catch (e) {
      setError(e.message);
      setSending(false);
    }
  }

  return (
    <>
      <button className="btn btn-danger btn-sm" onClick={handleClick} disabled={sending}
        aria-label={`Delete ${name}`}>
        Delete
      </button>
      {error && <span className="text-danger" role="alert">{error}</span>}
    </>
  );
}
