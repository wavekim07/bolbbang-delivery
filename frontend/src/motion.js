// 기기에서 "동작 줄이기"를 켠 사람에게는 연출을 건너뜀
export function reducedMotion() {
  return typeof window !== 'undefined' && window.matchMedia?.('(prefers-reduced-motion: reduce)').matches
}
