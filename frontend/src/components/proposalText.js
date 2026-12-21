// 제안 문장: "날짜를 12/27(일)로 바꾸기" 등
export function proposalText(w) {
  if (w.type === 'EXTEND') return `날짜를 ${w.newDueLabel}로 바꾸기`
  if (w.type === 'SETTLE') return `‘${w.partnerContent}’ 영수증과 퉁치기`
  return w.type === 'DONE' ? '약속 지켰어요' : '이번 약속 끝내기'
}
