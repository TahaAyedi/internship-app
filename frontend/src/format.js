import { language, t } from './i18n.js';

export const LOCALE = language === 'fr' ? 'fr-FR' : 'en-GB';
const DATE = { day: 'numeric', month: 'short', year: 'numeric' };

// "2027-03-01" ; T00:00 = heure locale, sinon la date peut reculer d'un jour
export const formatDate = (date) => new Date(`${date}T00:00`).toLocaleDateString(LOCALE, DATE);

export const formatDateTime = (dateTime) =>
  new Date(dateTime).toLocaleString(LOCALE, { ...DATE, hour: '2-digit', minute: '2-digit' });

export const INTERNSHIP_STATUS = { PLANNED: t('Planned'), IN_PROGRESS: t('In progress'), COMPLETED: t('Completed') };

export const STEP_STATUS = {
  TODO: t('To do'),
  SUBMITTED: t('Waiting for validation'),
  VALIDATED: t('Validated'),
  RETURNED: t('Returned'),
};

// part du temps écoulé entre le début et la fin, de 0 à 100 %
export function elapsedPercent({ startDate, endDate }) {
  const start = new Date(`${startDate}T00:00`);
  const end = new Date(`${endDate}T00:00`);
  return Math.floor(Math.max(0, Math.min(100, ((Date.now() - start) / (end - start)) * 100)));
}
