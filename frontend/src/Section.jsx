// Titre, chargement, erreur et liste vide : communs aux quatre parties du suivi
export default function Section({ title, list, empty, children, form }) {
  return (
    <section className="section">
      <h2>{title}</h2>
      {list.error && <p className="text-danger" role="alert">{list.error.message}</p>}
      {!list.data && !list.error && <p>Loading…</p>}
      {list.data?.length === 0 && <p className="text-muted">{empty}</p>}
      {list.data?.map(children)}
      {form}
    </section>
  );
}
