// 템플릿 종류별 그림 (DB엔 종류 코드만 있고, 그림은 화면에서 붙임)
// 관리자 화면(AdminServlet.KINDS)과 같은 목록
export const ICON = { MEAL: '🍖', DRINK: '☕', DO: '🙋', GIFT: '🎁', PLAY: '🎮', RIDE: '🚗', ETC: '✏️' }
export const iconOf = (kind) => ICON[kind] ?? '✏️'
