// 템플릿 종류별 그림 (DB엔 종류 코드만 있고, 그림은 화면에서 붙임)
export const ICON = { MEAL: '🍖', DRINK: '☕', DO: '🙋' }
export const iconOf = (kind) => ICON[kind] ?? '✏️'
