import Stamp from './Stamp.jsx'
// 볼빵빵 영수증 모양 (S5·S6에서 같이 씀). 받은 데이터만 글자로 넣음 (HTML로 넣지 않음)
const STATUS = {
  PENDING: '수령 대기', CANCELED: '보내기 취소', GREETING: '인사로만', DECLINED: '받지 않음',
  ACTIVE: '약속 됨', DONE: '지켰어요', CLOSED: '끝냄', SETTLED: '퉁침',
}

function formatDate(iso) {
  if (!iso) return '미정'
  // 한국 정오 = UTC 03시라 UTC 요일이 곧 한국 요일
  const day = '일월화수목금토'[new Date(`${iso}T12:00:00+09:00`).getUTCDay()]
  return `${Number(iso.slice(5, 7))}/${Number(iso.slice(8, 10))}(${day})`
}

export default function Receipt({ p, animateStamp = false }) {
  const status = p.state ?? (p.returned ? '반송' : STATUS[p.status] ?? p.status)
  return (
    <div className="receipt-wrap"><div className="receipt">
      {p.stampWord && <Stamp word={p.stampWord} date={p.stampDate} animate={animateStamp} />}
      <b className="r-title">볼빵빵 영수증</b>
      <div className="r-no">No. {p.no}</div>
      <div className="cut" />
      <div>보낸 사람: {p.issuerName}</div>
      <div>받는 사람: {p.receiverName}</div>
      <div>품목: {p.content} ({p.direction === 'GIVE' ? '쏠게' : '받을게'})</div>
      <div>날짜: {formatDate(p.dueDate)}{p.placeNote ? ` · 장소: ${p.placeNote}` : ''}</div>
      <div>상태: {status}</div>
    </div></div>
  )
}
