import Squirrel from '../components/Squirrel.jsx'

// 아직 만들지 않은 화면 자리. 기능을 만들 때 하나씩 바꿈
export default function Placeholder({ code, title, pose = 'idle' }) {
  return (
    <section className="page center">
      <Squirrel pose={pose} size={140} />
      <h1>{title}</h1>
      <p className="muted">{code} 화면은 곧 만들어요</p>
    </section>
  )
}
