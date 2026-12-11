// 손그림 테두리용 SVG 필터 (앱 전체에서 한 번만 그림). 선만 살짝 흔들고 글자는 그대로 둠
export default function SketchDefs() {
  return (
    <svg width="0" height="0" style={{ position: 'absolute' }} aria-hidden="true" focusable="false">
      <filter id="wobble">
        <feTurbulence type="fractalNoise" baseFrequency=".035" numOctaves="2" seed="7" />
        <feDisplacementMap in="SourceGraphic" scale="3.2" />
      </filter>
    </svg>
  )
}
