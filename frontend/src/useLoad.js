import { useEffect, useState } from 'react';
import { api } from './api.js';

// Charge une ressource de l'API ; reload() la relit après une modification
export function useLoad(path) {
  const [result, setResult] = useState({});
  const [version, setVersion] = useState(0);

  useEffect(() => {
    // ignorer la réponse si la page a changé entre-temps
    let active = true;
    api(path).then(
      (data) => active && setResult({ path, data }),
      (error) => active && setResult({ path, error }),
    );
    return () => {
      active = false;
    };
  }, [path, version]);

  const { data, error } = result.path === path ? result : {};
  return { data, error, reload: () => setVersion((v) => v + 1) };
}
