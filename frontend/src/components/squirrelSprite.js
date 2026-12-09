// 다람쥐 자세 5개(idle·run·worry·yay·gulp)를 SVG symbol로 묶은 것. 화면에서는 <Squirrel pose="..."/>로 씀.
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
 <g id="earL"><path class="o fur" d="M60 58 L56 26 L64 32 L66 22 L84 50 Z"/><path d="M64 50 L62 36 L76 50 Z" fill="#e7b48a"/></g>
 <g id="earR"><path class="o fur" d="M132 50 L150 22 L152 32 L160 26 L156 58 Z"/><path d="M140 50 L152 36 L152 50 Z" fill="#e7b48a"/></g>
 <g id="headShape">
  <path class="o fur" d="M108 46 C146 46 166 70 164 100 C162 126 140 140 108 140 C76 140 54 126 52 100 C50 70 70 46 108 46 Z"/>
  <path class="cream" d="M66 112 C64 98 80 92 94 100 C100 108 98 124 86 128 C76 128 68 122 66 112 Z"/>
  <path class="cream" d="M150 112 C152 98 136 92 122 100 C116 108 118 124 130 128 C140 128 148 122 150 112 Z"/>
  <path class="cream" d="M96 108 C100 98 116 98 120 108 C122 124 114 132 108 132 C102 132 94 124 96 108 Z"/>
  <path d="M103 104 h10 l-5 5 Z" fill="#3a2a1e" stroke="#3a2a1e" stroke-width="2" stroke-linejoin="round"/>
  <path class="ln" d="M108 109 v4 M100 113 h16" stroke-width="2.6"/>
  <path d="M102 114 h6 v9 h-6 Z M108 114 h6 v8 h-6 Z" fill="#fff" stroke="#3a2a1e" stroke-width="2.4" stroke-linejoin="round"/>
 </g>
 <g id="eyes">
  <ellipse cx="78" cy="88" rx="9" ry="10.5" fill="#2a1d14"/>
  <circle cx="81.5" cy="84" r="3.6" fill="#fff"/><circle cx="74.5" cy="92.5" r="1.6" fill="#fff"/>
  <ellipse cx="138" cy="88" rx="9" ry="10.5" fill="#2a1d14"/>
  <circle cx="141.5" cy="84" r="3.6" fill="#fff"/><circle cx="134.5" cy="92.5" r="1.6" fill="#fff"/>
 </g>
 <g id="lids"></g>
<symbol id="pose-idle" viewBox="0 0 240 230"><g class="idle">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <path class="o fur" d="M86 156 C78 162 80 172 90 170 Z"/><path class="o fur" d="M132 156 C140 162 138 172 128 170 Z"/>
  <use href="#earL"/><g class="ear"><use href="#earR"/></g><use href="#headShape"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/>
 </g>
</g></symbol>
<symbol id="pose-run" viewBox="0 0 240 230"><g class="run">
 <ellipse class="shadow" cx="112" cy="210" rx="50" ry="6"/>
 <g class="speed"><path class="ln" d="M14 120 h22 M8 136 h26 M18 152 h16" stroke-width="3"/></g>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/>
  <g class="footL"><ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/></g><g class="footR"><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/></g>
  <g class="paper">
   <path d="M92 132 h40 v48 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 Z" fill="#fffdf8" stroke="#3a2a1e" stroke-width="2.8" stroke-linejoin="round"/>
   <path class="ln" d="M99 144 h26 M99 152 h18 M99 164 h26" stroke-width="2.2" opacity=".7"/>
  </g>
  <path class="o fur" d="M80 150 C90 144 98 150 94 158 C88 162 82 158 80 150 Z"/><path class="o fur" d="M140 150 C130 144 122 150 126 158 C132 162 138 158 140 150 Z"/>
  <use href="#earL"/><use href="#earR"/><use href="#headShape"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/>
 </g>
</g></symbol>
<symbol id="pose-worry" viewBox="0 0 240 230"><g class="worry">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <g class="paper">
   <path d="M92 136 h40 v46 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 l-5 -4 l-5 4 Z" fill="#f6efe2" stroke="#7a6a5a" stroke-width="2.6" stroke-linejoin="round" stroke-dasharray="5 3"/>
   <path d="M99 148 h22 M99 156 h14" stroke="#9a8a7a" stroke-width="2" fill="none" stroke-dasharray="3 4" stroke-linecap="round"/>
  </g>
  <path class="o fur" d="M84 152 C94 146 100 152 96 160 C90 164 84 160 84 152 Z"/><path class="o fur" d="M136 152 C126 146 120 152 124 160 C130 164 136 160 136 152 Z"/>
  <use href="#earL"/><use href="#earR"/><use href="#headShape"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/>
  <g class="sweat"><path d="M160 62 q6 10 0 15 q-8 -5 0 -15 Z" fill="#cfe8f5" stroke="#3a2a1e" stroke-width="2.4" stroke-linejoin="round"/></g>
 </g>
</g></symbol>
<symbol id="pose-yay" viewBox="0 0 240 230"><g class="yay">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <path class="o fur" d="M132 156 C140 162 138 172 128 170 Z"/>
  <use href="#earL"/><use href="#earR"/><use href="#headShape"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/>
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
<symbol id="pose-gulp" viewBox="0 0 240 230"><g class="idle">
 <ellipse class="shadow" cx="112" cy="210" rx="56" ry="7"/>
 <g class="whole">
  <g class="tail"><use href="#tailShape"/></g><use href="#torso"/>
  <ellipse class="o fur" cx="86" cy="206" rx="16" ry="7"/><ellipse class="o fur" cx="132" cy="206" rx="16" ry="7"/>
  <path class="o fur" d="M86 156 C78 162 80 172 90 170 Z"/><path class="o fur" d="M132 156 C140 162 138 172 128 170 Z"/>
  <use href="#earL"/><g class="ear"><use href="#earR"/></g><circle class="o fur" cx="60" cy="110" r="17"/><circle class="o fur" cx="156" cy="110" r="17"/><use href="#headShape"/>
  <g class="eye"><use href="#eyes"/></g><use href="#lids"/>
 </g>
<text x="176" y="70" font-size="18" font-weight="700" fill="#a8673a" font-family="Noto Sans CJK KR">꿀꺽</text></g></symbol>
`
