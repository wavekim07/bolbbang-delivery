// 하단 탭 아이콘: 굵은 선 + 둥근 모양으로 다람쥐 그림체에 맞춤
const P = { fill: 'none', stroke: 'currentColor', strokeWidth: 2.2, strokeLinecap: 'round', strokeLinejoin: 'round' }

export default function TabIcon({ name }) {
  return (
    <svg viewBox="0 0 24 24" width="24" height="24" aria-hidden="true">
      {name === 'home' && (<>
        <path {...P} d="M4 11.5 12 5l8 6.5" />
        <path {...P} d="M6.5 10v8.5a1 1 0 0 0 1 1h9a1 1 0 0 0 1-1V10" />
        <path {...P} d="M10.5 19.5v-4.5h3v4.5" />
      </>)}
      {name === 'issue' && (<>
        <rect {...P} x="3.5" y="6" width="17" height="12.5" rx="2.5" />
        <path {...P} d="m4.5 7.5 7.5 5.5 7.5-5.5" />
      </>)}
      {name === 'balance' && (<>
        {/* 도토리 */}
        <path {...P} d="M5 10.5c0-2.5 3-4 7-4s7 1.5 7 4H5Z" />
        <path {...P} d="M6.5 10.5c0 5 2.5 8.5 5.5 9 3-.5 5.5-4 5.5-9" />
        <path {...P} d="M12 6.5V4.5c0-.6.4-1 1-1" />
      </>)}
      {name === 'recap' && (<>
        <path {...P} d="M12 3.5 14.2 9l5.8.4-4.5 3.7 1.4 5.6L12 15.6l-4.9 3.1 1.4-5.6L4 9.4 9.8 9 12 3.5Z" />
      </>)}
    </svg>
  )
}
