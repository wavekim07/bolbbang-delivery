import { useId } from 'react'

// 도장 이름 (12-11 파도김 결정)
export const STAMP_NAME = '볼빵빵 우체국'

// 영수증 위에 찍히는 둥근 도장. word: 접수·약속·인사…, date: 2026.12.11
// 접수(수령 대기)는 흐리게, 약속은 찍히는 움직임(쾅)
export default function Stamp({ word, date, animate = false }) {
  const id = useId().replace(/:/g, '')
  const faded = word === '접수' || word === '취소' || word === '반송' || word === '사양'
  return (
    <svg className={`stamp${faded ? ' faded' : ''}${animate ? ' bang' : ''}`} viewBox="0 0 100 100" width="92" height="92" role="img" aria-label={`${STAMP_NAME} ${word} 도장`}>
      <defs>
        <path id={`arc${id}`} d="M 18 50 A 32 32 0 0 1 82 50" />
        <filter id={`ink${id}`}><feTurbulence type="fractalNoise" baseFrequency=".9" numOctaves="2" seed="3" /><feDisplacementMap in="SourceGraphic" scale="1.6" /></filter>
      </defs>
      <g filter={`url(#ink${id})`} fill="none" stroke="currentColor">
        <circle cx="50" cy="50" r="45" strokeWidth="3.5" />
        <circle cx="50" cy="50" r="30" strokeWidth="1.6" />
        <text fill="currentColor" stroke="none" fontSize="11" fontWeight="800" letterSpacing="1">
          <textPath href={`#arc${id}`} startOffset="50%" textAnchor="middle">{STAMP_NAME}</textPath>
        </text>
        <text x="50" y="56" fill="currentColor" stroke="none" fontSize={word.length > 1 ? 17 : 22} fontWeight="900" textAnchor="middle">{word}</text>
        <text x="50" y="88" fill="currentColor" stroke="none" fontSize="8" fontWeight="700" textAnchor="middle">{date}</text>
        <text x="20" y="72" fill="currentColor" stroke="none" fontSize="9">★</text>
        <text x="72" y="72" fill="currentColor" stroke="none" fontSize="9">★</text>
      </g>
    </svg>
  )
}
