import { SPRITE } from './squirrelSprite.js'
import '../styles/squirrel.css'

// 앱 맨 위에 한 번만 넣는 그림 묶음
export function SquirrelSprite() {
  return (
    <svg className="sq-sprite" width="0" height="0" style={{ position: 'absolute' }} aria-hidden="true">
      <defs dangerouslySetInnerHTML={{ __html: SPRITE }} />
    </svg>
  )
}

// pose: idle(기본) · run(배달) · worry(걱정) · yay(축하) · gulp(삼켜버렸어요)
export default function Squirrel({ pose = 'idle', size = 120, label }) {
  return (
    <svg
      className="squirrel"
      viewBox="0 0 240 230"
      width={size}
      height={size * 230 / 240}
      role="img"
      aria-label={label ?? '다람쥐'}
    >
      <use href={`#pose-${pose}`} />
    </svg>
  )
}
