import { language, setLanguage } from './i18n.js';

const LANGUAGES = [{ value: 'en', name: 'English' }, { value: 'fr', name: 'Français' }];

export default function LanguageSwitch() {
  return (
    <div className="lang" role="group" aria-label="Language / Langue">
      {LANGUAGES.map((l) => (
        <button type="button" key={l.value} lang={l.value} aria-pressed={language === l.value}
          onClick={() => setLanguage(l.value)}>
          {l.name}
        </button>
      ))}
    </div>
  );
}
