import fr from './fr.js';

// Même cookie que les pages de l'administrateur ; le backend l'utilise pour ses messages d'erreur
export const language = /(?:^|; )lang=fr(?:;|$)/.test(document.cookie) ? 'fr' : 'en';

document.documentElement.lang = language;
document.title = t('Internship follow-up');

// t('Delete {0}?', 'Report') ; un texte sans traduction reste en anglais
export function t(text, value) {
  const translated = language === 'fr' ? fr[text] ?? text : text;
  return translated.replace('{0}', () => value);
}

// recharger : tous les textes, même ceux du serveur, changent en une fois
export function setLanguage(value) {
  document.cookie = `lang=${value};path=/;max-age=31536000;samesite=lax`;
  window.location.reload();
}
