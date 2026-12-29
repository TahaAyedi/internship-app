// Étapes validées (barre jaune) et temps écoulé (trait blanc)
export default function Track({ done, time }) {
  return <span className="track" style={{ display: 'block', '--done': `${done}%`, '--time': `${time}%` }} aria-hidden="true" />;
}
