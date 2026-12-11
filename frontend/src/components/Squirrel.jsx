import idle from '../assets/squirrel/idle.png'
import run from '../assets/squirrel/run.png'
import worry from '../assets/squirrel/worry.png'
import yay from '../assets/squirrel/yay.png'
import gulp from '../assets/squirrel/gulp.png'
import '../styles/squirrel.css'

// 다람쥐 그림 v1.0: 파도김이 GPT로 그린 5자세를 잘라 배경만 투명하게 만든 PNG.
// 움직임은 CSS로 몸 전체에 줌 (자세마다 다르게).
const IMG = { idle, run, worry, yay, gulp }

// pose: idle(기본) · run(배달) · worry(걱정) · yay(축하) · gulp(삼켜버렸어요)
export default function Squirrel({ pose = 'idle', size = 120, label }) {
  return (
    <span className={`squirrel sq-${pose}`} style={{ width: size, height: size }}>
      <img src={IMG[pose] ?? idle} width={size} height={size} alt={label ?? '다람쥐'} draggable="false" />
    </span>
  )
}
