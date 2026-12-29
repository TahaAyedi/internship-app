// Initiales d'une personne : "Sarra Ben Ali" -> "SB"
export default function Avatar({ name }) {
  const initials = name.split(' ').slice(0, 2).map((word) => word[0]).join('');
  return <span className={`avatar avatar-${name.length % 5}`} aria-hidden="true">{initials}</span>;
}
