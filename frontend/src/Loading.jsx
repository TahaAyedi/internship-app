import { t } from './i18n.js';

// Lignes grises pendant le chargement ; le texte est lu par les lecteurs d'écran
export default function Loading() {
  return (
    <div className="loading" role="status">
      <span className="sr-only">{t('Loading…')}</span>
      <i /><i /><i />
    </div>
  );
}
