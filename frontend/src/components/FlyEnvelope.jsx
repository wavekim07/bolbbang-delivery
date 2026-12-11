// 링크 복사·공유할 때 편지봉투가 "슝" 날아가는 연출 (key가 바뀔 때마다 다시 재생)
export default function FlyEnvelope({ show }) {
  if (!show) return null
  return (
    <span className="fly-env" aria-hidden="true">
      <span className="env">✉️</span>
      <span className="whoosh">슝~</span>
    </span>
  )
}
