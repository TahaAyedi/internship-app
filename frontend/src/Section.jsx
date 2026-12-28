import Icon from './Icon.jsx';
import Loading from './Loading.jsx';
import { t } from './i18n.js';

// Titre, chargement, erreur et liste vide : communs aux quatre parties du suivi
export default function Section({ id, title, list, empty, children, form }) {
  return (
    <section className="section sheet" id={id} tabIndex="-1">
      <div className="section-head">
        <h2><Icon name={id} />{t(title)}</h2>
        {form}
      </div>
      {list.error && <p className="text-danger" role="alert">{list.error.message}</p>}
      {!list.data && !list.error && <Loading />}
      {list.data?.length === 0 && <p className="text-muted">{t(empty)}</p>}
      {list.data?.map(children)}
    </section>
  );
}
