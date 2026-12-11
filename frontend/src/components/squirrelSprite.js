// v0.8: 둥근 볼·큰 눈·작은 가방·배달부 모자. 다람쥐 자세 5개(idle·run·worry·yay·gulp)를 SVG symbol로 묶은 것. 화면에서는 <Squirrel pose="..."/>로 씀.
// 내용은 직접 그린 고정 SVG라 사용자 입력이 들어가지 않음.
export const SPRITE = `
 <g id="tailShape"><g transform="translate(16 20) scale(.9)">
  <g fill="#3a2a1e"><circle cx="140.0" cy="192.0" r="23.2"/><circle cx="153.4" cy="192.2" r="24.5"/><circle cx="165.3" cy="190.3" r="25.8"/><circle cx="175.8" cy="186.5" r="27.0"/><circle cx="184.7" cy="181.2" r="28.2"/><circle cx="192.2" cy="174.6" r="29.3"/><circle cx="198.1" cy="167.0" r="30.3"/><circle cx="202.5" cy="158.5" r="31.1"/><circle cx="205.4" cy="149.5" r="31.9"/><circle cx="206.7" cy="140.2" r="32.5"/><circle cx="206.5" cy="130.8" r="32.9"/><circle cx="204.7" cy="121.7" r="33.1"/><circle cx="201.4" cy="113.0" r="33.2"/><circle cx="196.5" cy="105.0" r="33.1"/><circle cx="190.0" cy="98.0" r="32.8"/><circle cx="184.1" cy="92.1" r="32.4"/><circle cx="179.1" cy="85.8" r="31.8"/><circle cx="175.1" cy="79.2" r="31.1"/><circle cx="172.2" cy="72.4" r="30.2"/><circle cx="170.2" cy="65.5" r="29.2"/><circle cx="169.2" cy="58.7" r="27.7"/><circle cx="169.2" cy="52.2" r="25.5"/><circle cx="170.3" cy="46.2" r="23.7"/><circle cx="172.3" cy="40.6" r="22.6"/><circle cx="175.4" cy="35.7" r="21.6"/><circle cx="179.5" cy="31.7" r="20.5"/><circle cx="184.6" cy="28.6" r="19.4"/><circle cx="190.8" cy="26.7" r="18.4"/><circle cx="198.0" cy="26.0" r="17.3"/></g>
  <g fill="#a8673a"><circle cx="140.0" cy="192.0" r="20.0"/><circle cx="153.4" cy="192.2" r="21.3"/><circle cx="165.3" cy="190.3" r="22.6"/><circle cx="175.8" cy="186.5" r="23.8"/><circle cx="184.7" cy="181.2" r="25.0"/><circle cx="192.2" cy="174.6" r="26.1"/><circle cx="198.1" cy="167.0" r="27.1"/><circle cx="202.5" cy="158.5" r="27.9"/><circle cx="205.4" cy="149.5" r="28.7"/><circle cx="206.7" cy="140.2" r="29.3"/><circle cx="206.5" cy="130.8" r="29.7"/><circle cx="204.7" cy="121.7" r="29.9"/><circle cx="201.4" cy="113.0" r="30.0"/><circle cx="196.5" cy="105.0" r="29.9"/><circle cx="190.0" cy="98.0" r="29.6"/><circle cx="184.1" cy="92.1" r="29.2"/><circle cx="179.1" cy="85.8" r="28.6"/><circle cx="175.1" cy="79.2" r="27.9"/><circle cx="172.2" cy="72.4" r="27.0"/><circle cx="170.2" cy="65.5" r="26.0"/><circle cx="169.2" cy="58.7" r="24.5"/><circle cx="169.2" cy="52.2" r="22.3"/><circle cx="170.3" cy="46.2" r="20.5"/><circle cx="172.3" cy="40.6" r="19.4"/><circle cx="175.4" cy="35.7" r="18.4"/><circle cx="179.5" cy="31.7" r="17.3"/><circle cx="184.6" cy="28.6" r="16.2"/><circle cx="190.8" cy="26.7" r="15.2"/><circle cx="198.0" cy="26.0" r="14.1"/></g>
  <g fill="#c27d48" opacity=".85"><circle cx="178.8" cy="186.5" r="10.0"/><circle cx="187.7" cy="181.2" r="10.5"/><circle cx="195.2" cy="174.6" r="11.0"/><circle cx="201.1" cy="167.0" r="11.4"/><circle cx="205.5" cy="158.5" r="11.7"/><circle cx="208.4" cy="149.5" r="12.0"/><circle cx="209.7" cy="140.2" r="12.3"/><circle cx="209.5" cy="130.8" r="12.5"/><circle cx="207.7" cy="121.7" r="12.6"/><circle cx="204.4" cy="113.0" r="12.6"/><circle cx="199.5" cy="105.0" r="12.6"/><circle cx="193.0" cy="98.0" r="12.5"/><circle cx="187.1" cy="92.1" r="12.3"/><circle cx="182.1" cy="85.8" r="12.0"/><circle cx="178.1" cy="79.2" r="11.7"/><circle cx="175.2" cy="72.4" r="11.3"/><circle cx="173.2" cy="65.5" r="10.9"/><circle cx="172.2" cy="58.7" r="10.3"/><circle cx="172.2" cy="52.2" r="9.3"/><circle cx="173.3" cy="46.2" r="8.6"/><circle cx="175.3" cy="40.6" r="8.2"/><circle cx="178.4" cy="35.7" r="7.7"/><circle cx="182.5" cy="31.7" r="7.3"/></g>
  <path d="M212 120 q8 2 10 9 M206 150 q8 4 8 12 M196 52 q6 -2 12 2 M178 44 q2 -6 8 -8" fill="none" stroke="#3a2a1e" stroke-width="2.4" stroke-linecap="round" opacity=".55"/>
 </g></g>
 <g id="torso">
  <path class="o fur" d="M74 204 C58 190 58 152 76 134 C88 124 132 122 144 136 C160 154 158 192 142 204 Z"/>
  <path class="cream" d="M88 200 C80 182 84 154 98 146 C106 142 116 142 124 146 C138 154 140 184 132 200 Z"/>
 </g>
 <g id="earL"><path class="o fur" d="M58 60 C52 42 54 26 62 24 C70 24 82 38 86 50 Z"/><path d="M64 52 C62 42 63 34 66 33 C70 34 76 42 78 50 Z" fill="#efb9a0"/></g>
 <g id="earR"><path class="o fur" d="M130 50 C134 38 146 24 154 24 C162 26 164 42 158 60 Z"/><path d="M138 50 C140 42 146 34 150 33 C153 34 154 42 152 52 Z" fill="#efb9a0"/></g>
 <g id="headShape">
  <path class="o fur" d="M108 44 C147 44 167 64 169 88 C184 100 186 134 162 146 C146 154 128 154 108 154 C88 154 70 154 54 146 C30 134 32 100 47 88 C49 64 69 44 108 44 Z"/>
  <ellipse class="cream" cx="64" cy="122" rx="26" ry="21"/><ellipse class="cream" cx="152" cy="122" rx="26" ry="21"/>
  <ellipse cx="58" cy="114" rx="11" ry="6.5" fill="#f2a08c" opacity=".65"/><ellipse cx="158" cy="114" rx="11" ry="6.5" fill="#f2a08c" opacity=".65"/>
  <path d="M52 112 l3 -2 M56 115 l3 -2 M157 112 l3 2 M161 115 l3 2" stroke="#fff" stroke-width="1.6" stroke-linecap="round" opacity=".7"/>
  <ellipse class="cream" cx="108" cy="118" rx="12" ry="11"/>
  <path d="M103.5 109 q4.5 -2 9 0 q-1 4 -4.5 5 q-3.5 -1 -4.5 -5 Z" fill="#3a2a1e" stroke="#3a2a1e" stroke-width="1.6" stroke-linejoin="round"/>
  <path class="ln" d="M108 114 v2 M101 116.5 q3.5 3 7 0 q3.5 3 7 0" stroke-width="2.2"/>
  <path d="M104 119 h4 v5.5 q-2 1 -4 0 Z M108 119 h4 v5 q-2 1 -4 0 Z" fill="#fff" stroke="#3a2a1e" stroke-width="2" stroke-linejoin="round"/>
 </g>
 <g id="bagStrap"><path d="M78 138 Q110 156 144 182" fill="none" stroke="#3a2a1e" stroke-width="7" stroke-linecap="round"/><path d="M78 138 Q110 156 144 182" fill="none" stroke="#c96a4f" stroke-width="3.5" stroke-linecap="round"/></g>
 <g id="bag"><g transform="translate(128 172) scale(.82)">
  <rect x="0" y="4" width="44" height="30" rx="8" fill="#ead8b4" stroke="#3a2a1e" stroke-width="3.2"/>
  <path d="M-2 12 a8 8 0 0 1 8 -9 h32 a8 8 0 0 1 8 9 l-1 6 q-23 9 -46 0 Z" fill="#d9705a" stroke="#3a2a1e" stroke-width="3.2" stroke-linejoin="round"/>
  <path d="M15 7 h14 a2 2 0 0 1 2 2 v7 a2 2 0 0 1 -2 2 h-14 a2 2 0 0 1 -2 -2 v-7 a2 2 0 0 1 2 -2 Z" fill="#fffaf2" stroke="#3a2a1e" stroke-width="1.8"/>
  <path d="M14 8 l8 5.5 l8 -5.5" fill="none" stroke="#3a2a1e" stroke-width="1.6" stroke-linejoin="round"/>
  <circle cx="22" cy="24" r="2.4" fill="#3a2a1e"/>
 </g></g>
 <g id="headStuffed">
  <path class="o fur" d="M108 44 C147 44 166 62 168 84 C192 94 198 138 168 152 C150 160 130 160 108 160 C86 160 66 160 48 152 C18 138 24 94 48 84 C50 62 69 44 108 44 Z"/>
  <g class="cheekL"><ellipse class="cream" cx="60" cy="126" rx="28" ry="24"/><ellipse cx="50" cy="116" rx="13" ry="7.5" fill="#f29a86" opacity=".75"/><path d="M42 112 l4 -3 M47 116 l4 -3" stroke="#fff" stroke-width="1.8" stroke-linecap="round" opacity=".8"/></g>
  <g class="cheekR"><ellipse class="cream" cx="156" cy="126" rx="28" ry="24"/><ellipse cx="166" cy="116" rx="13" ry="7.5" fill="#f29a86" opacity=".75"/><path d="M169 112 l4 3 M174 116 l4 3" stroke="#fff" stroke-width="1.8" stroke-linecap="round" opacity=".8"/></g>
  <ellipse class="cream" cx="108" cy="120" rx="11" ry="10"/>
  <path d="M104 111.5 q4 -1.8 8 0 q-1 3.5 -4 4.5 q-3 -1 -4 -4.5 Z" fill="#3a2a1e" stroke="#3a2a1e" stroke-width="1.6" stroke-linejoin="round"/>
  <path class="ln" d="M103 120 q5 3 10 0" stroke-width="2.2"/>
  <g transform="rotate(20 117 123)"><path d="M112 120 h12 v8.5 l-2 -1.7 l-2 1.7 l-2 -1.7 l-2 1.7 l-2 -1.7 l-2 1.7 Z" fill="#fffdf8" stroke="#3a2a1e" stroke-width="2" stroke-linejoin="round"/><path d="M115 123.5 h6" stroke="#3a2a1e" stroke-width="1.3" opacity=".6"/></g>
  <path class="ln puff" d="M10 110 l-7 -3 M8 126 h-8 M10 142 l-7 3 M206 110 l7 -3 M208 126 h8 M206 142 l7 3" stroke-width="2.4" opacity=".55"/>
 </g>
 <g id="cap"><g transform="rotate(-7 108 50)">
  <path d="M82 52 C80 34 94 24 108 24 C122 24 136 34 134 52 Z" fill="#d9705a" stroke="#3a2a1e" stroke-width="3.2" stroke-linejoin="round"/>
  <path d="M90 34 q8 -6 16 -6" fill="none" stroke="#fff" stroke-width="2.4" stroke-linecap="round" opacity=".45"/>
  <rect x="81" y="45" width="54" height="9" rx="3" fill="#3f4a5c" stroke="#3a2a1e" stroke-width="3"/>
  <path d="M84 54 C92 63 124 63 132 54 Z" fill="#2e3646" stroke="#3a2a1e" stroke-width="3" stroke-linejoin="round"/>
  <circle cx="108" cy="38" r="7" fill="#f5d27a" stroke="#3a2a1e" stroke-width="2.4"/>
  <path d="M104 35.5 h8 v5 h-8 Z M104 35.5 l4 3 l4 -3" fill="none" stroke="#3a2a1e" stroke-width="1.4" stroke-linejoin="round"/>
 </g></g>
 <g id="eyes">
  <ellipse cx="84" cy="92" rx="10.5" ry="12" fill="#2a1d14"/>
  <circle cx="88" cy="87" r="4.2" fill="#fff"/><circle cx="80" cy="97" r="1.9" fill="#fff"/>
  <ellipse cx="132" cy="92" rx="10.5" ry="12" fill="#2a1d14"/>
  <circle cx="136" cy="87" r="4.2" fill="#fff"/><circle cx="128" cy="97" r="1.9" fill="#fff"/>
 </g>
 <g id="lids"></g>
<symbol id="pose-idle" viewBox="0 0 240 230"><g class="idle">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/><use href="#bagStrap"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <path class="o fur" d="M86 156 C78 162 80 172 90 170 Z"/><path class="o fur" d="M132 156 C140 162 138 172 128 170 Z"/>
  <g class="bag"><use href="#bag"/></g>
  <g class="headwrap" transform="translate(108 152) scale(.88) translate(-108 -152)" style="transform-box:view-box"><use href="#earL"/><g class="ear"><use href="#earR"/></g><use href="#headShape"/><use href="#cap"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/></g>
 </g>
</g></symbol>
<symbol id="pose-run" viewBox="0 0 240 230"><g class="run">
 <ellipse class="shadow" cx="112" cy="210" rx="50" ry="6"/>
 <g class="speed"><path class="ln" d="M14 120 h22 M8 136 h26 M18 152 h16" stroke-width="3"/></g>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/><use href="#bagStrap"/>
  <g class="footL"><ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/></g><g class="footR"><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/></g>
  <g class="paper">
   <path d="M92 132 h40 v48 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 Z" fill="#fffdf8" stroke="#3a2a1e" stroke-width="2.8" stroke-linejoin="round"/>
   <path class="ln" d="M99 144 h26 M99 152 h18 M99 164 h26" stroke-width="2.2" opacity=".7"/>
  </g>
  <path class="o fur" d="M80 150 C90 144 98 150 94 158 C88 162 82 158 80 150 Z"/><path class="o fur" d="M140 150 C130 144 122 150 126 158 C132 162 138 158 140 150 Z"/>
  <g class="bag"><use href="#bag"/></g>
  <g class="headwrap" transform="translate(108 152) scale(.88) translate(-108 -152)" style="transform-box:view-box"><use href="#earL"/><use href="#earR"/><use href="#headShape"/><use href="#cap"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/></g>
 </g>
</g></symbol>
<symbol id="pose-worry" viewBox="0 0 240 230"><g class="worry">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/><use href="#bagStrap"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <g class="paper">
   <path d="M92 136 h40 v46 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 Z" fill="#f6efe2" stroke="#7a6a5a" stroke-width="2.6" stroke-linejoin="round" stroke-dasharray="5 3"/>
   <path d="M99 148 h22 M99 156 h14" stroke="#9a8a7a" stroke-width="2" fill="none" stroke-dasharray="3 4" stroke-linecap="round"/>
  </g>
  <path class="o fur" d="M84 152 C94 146 100 152 96 160 C90 164 84 160 84 152 Z"/><path class="o fur" d="M136 152 C126 146 120 152 124 160 C130 164 136 160 136 152 Z"/>
  <g class="bag"><use href="#bag"/></g>
  <g class="headwrap" transform="translate(108 152) scale(.88) translate(-108 -152)" style="transform-box:view-box"><use href="#earL"/><use href="#earR"/><use href="#headShape"/><use href="#cap"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/></g>
  <g class="sweat"><path d="M160 62 q6 10 0 15 q-8 -5 0 -15 Z" fill="#cfe8f5" stroke="#3a2a1e" stroke-width="2.4" stroke-linejoin="round"/></g>
 </g>
</g></symbol>
<symbol id="pose-yay" viewBox="0 0 240 230"><g class="yay">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/><use href="#bagStrap"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <path class="o fur" d="M132 156 C140 162 138 172 128 170 Z"/>
  <g class="bag"><use href="#bag"/></g>
  <g class="headwrap" transform="translate(108 152) scale(.88) translate(-108 -152)" style="transform-box:view-box"><use href="#earL"/><use href="#earR"/><use href="#headShape"/><use href="#cap"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/></g>
  <g class="arm">
   <path class="o fur" d="M82 150 C64 136 48 112 46 90 C48 82 60 82 60 92 C62 110 78 130 92 140 Z"/>
   <g transform="translate(50 66)">
    <ellipse cx="0" cy="8" rx="10" ry="12" fill="#b77a45" stroke="#3a2a1e" stroke-width="2.8"/>
    <path d="M-12 2 C-10 -10 10 -10 12 2 Z" fill="#7a5131" stroke="#3a2a1e" stroke-width="2.8" stroke-linejoin="round"/>
    <path class="ln" d="M0 -6 v-5" stroke-width="2.6"/>
   </g>
   <g class="spark"><path class="ln" d="M28 58 l-8 -6 M40 44 l-4 -9 M64 44 l4 -9" stroke-width="2.6"/></g>
  </g>
 </g>
</g></symbol>
<symbol id="pose-gulp" viewBox="0 0 240 230"><g class="idle gulp">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/><use href="#bagStrap"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <path class="o fur" d="M86 156 C78 162 80 172 90 170 Z"/><path class="o fur" d="M132 156 C140 162 138 172 128 170 Z"/>
  <g class="bag"><use href="#bag"/></g>
  <g class="headwrap" transform="translate(108 152) scale(.88) translate(-108 -152)" style="transform-box:view-box"><use href="#earL"/><g class="ear"><use href="#earR"/></g><use href="#headStuffed"/><use href="#cap"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/></g>
 </g>
<text x="8" y="66" font-size="18" font-weight="700" fill="#a8673a" font-family="Noto Sans CJK KR">꿀꺽</text></g></symbol>
`
