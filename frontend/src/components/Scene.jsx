import Squirrel from './Squirrel.jsx'

// 장면 배경 + 다람쥐 + 말풍선. 배경 그림은 public/scenes (JSP 받는 화면과 같이 씀)
// scene: office(도토리 우체국) · road(숲길) · door(받는 사람 집 앞)
export default function Scene({ scene = 'office', pose = 'idle', size = 110, height = 200, bubble, sign, side = 'right', children, className = '' }) {
  return (
    <div className={`scene scene-${scene} sq-${side} ${className}`} style={{ height }}>
      <img className="scene-bg" src={`/scenes/${scene}.svg`} alt="" aria-hidden="true" />
      {sign && <div className="board sketch"><b>{sign}</b></div>}
      <div className="scene-sq">
        <Squirrel pose={pose} size={size} />
        {bubble && <div className="bubble sketch">{bubble}</div>}
      </div>
      {children}
    </div>
  )
}
