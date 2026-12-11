/* =====================================================================
   Marky design system — single source of truth.
   Tokens (colour, type, radius, elevation) live here, are injected as
   CSS custom properties, documented, and exported to Compose.
   Every component is a function; docs and screens use the same functions.
   ===================================================================== */

/* ---------------- TOKENS ---------------- */
// [group, token, light, dark, usage]
const COLORS = [
  ['Surfaces','bg','#F5F4FA','#12111A','App background behind lists, notes and search'],
  ['Surfaces','surface','#FFFFFF','#1D1C28','Cards, search field, toolbar, menus, dialogs, checklist group'],
  ['Surfaces','surface-2','#ECEAF4','#262534','Segmented-control track, time chips'],
  ['Surfaces','surface-raised','#FFFFFF','#3A374F','Selected segment (needs to lift off surface-2 in dark)'],
  ['Surfaces','outline','#E3E1EE','#2E2C3D','Dividers, checklist separators, menu border'],
  ['Content','ink','#1C1B29','#EDEBF8','Primary text and icons'],
  ['Content','ink-2','#6C6981','#9C99B2','Secondary text: previews, meta, section headers, unchecked checkbox ring'],
  ['Content','ink-3','#9D9AB0','#6A6780','Placeholders, Markdown syntax characters in edit mode'],
  ['Accent','accent','#5B4BDB','#A196FF','Primary buttons, FAB, links, checked boxes, H3, focus ring, caret'],
  ['Accent','accent-pressed','#4A3BC4','#B6AEFF','Pressed state of accent fills'],
  ['Accent','on-accent','#FFFFFF','#17132E','Text and icons on accent'],
  ['Accent','accent-soft','#ECE9FF','#2C2848','Tonal buttons, active toolbar button, quotes, inline code, pinned chip'],
  ['Accent','accent-soft-pressed','#DCD6FF','#3A3460','Pressed state of accent-soft fills'],
  ['Accent','on-accent-soft','#4A3BC4','#C9C4FF','Text and icons on accent-soft'],
  ['Danger','danger','#D33A4E','#FF6F80','Delete actions, destructive menu item'],
  ['Danger','danger-pressed','#B42D40','#FF8D9A','Pressed destructive button'],
  ['Danger','on-danger','#FFFFFF','#2B0A11','Text on danger'],
  ['Danger','danger-soft','#FDE8EB','#3B1D25','Delete-dialog icon container, pressed danger text button'],
  ['Pinned tints','tint-amber','#FFF0D4','#3A2F1A','Pinned card #1, #4, …'],
  ['Pinned tints','tint-mint','#DFF5EA','#173328','Pinned card #2, #5, …'],
  ['Pinned tints','tint-sky','#DEEEFF','#172B40','Pinned card #3, #6, …'],
  ['Search & code','highlight','#FFE58F','#6B5A12','Search match background'],
  ['Search & code','on-highlight','#1C1B29','#FFF6D6','Search match text'],
  ['Search & code','selection','#D3CDFF','#463F7A','Text selection in the editor'],
  ['Search & code','code-bg','#1E1D2B','#0B0A12','Code block background (dark in both themes)'],
  ['Search & code','code-ink','#E6E4F5','#E6E4F5','Code block text'],
  ['Search & code','code-muted','#9C99B2','#8A87A0','Code block language label'],
  ['Search & code','code-accent','#C9C4FF','#C9C4FF','Copy chip text'],
  ['Search & code','code-chip','#FFFFFF14','#FFFFFF14','Copy chip fill (white 8%)'],
  ['Inverse & overlay','inverse','#2A2938','#EDEBF8','Snackbar background'],
  ['Inverse & overlay','on-inverse','#F3F2FA','#1C1B29','Snackbar text'],
  ['Inverse & overlay','inverse-accent','#C9C4FF','#5B4BDB','Snackbar action'],
  ['Inverse & overlay','inverse-danger','#FF8D9A','#D33A4E','Snackbar error icon'],
  ['Inverse & overlay','inverse-pressed','#F3F2FA1F','#1C1B291F','Pressed snackbar action (12%)'],
  ['Inverse & overlay','scrim','#100E2073','#000000A3','Behind dialogs (45% / 64%)'],
  ['States','state-pressed','#1C1B2914','#EDEBF81A','Pressed overlay on any surface (ink 8% / 10%)'],
  ['States','disabled-bg','#E7E6EE','#262534','Disabled button fill'],
  ['States','disabled-ink','#A9A6BA','#57546B','Disabled text and icons'],
];
// Mock-only colours (system keyboard): not part of the design system.
const MOCK = {light:{kb:'#D3D2DB',key:'#FFFFFF'},dark:{kb:'#1C1B25',key:'#3A3848'}};

const WEIGHT_NAMES = {100:'Thin',200:'ExtraLight',300:'Light',400:'Regular',500:'Medium',600:'SemiBold',700:'Bold',800:'ExtraBold'};
const COMPOSE_WEIGHT = {100:'Thin',200:'ExtraLight',300:'Light',400:'Normal',500:'Medium',600:'SemiBold',700:'Bold',800:'ExtraBold'};
// [token, family, weight, size, lineHeight, tracking(px), usage, extraSelectors]
const TYPE = [
  ['display','Manrope',800,34,40,-1,'Notes list large title',''],
  ['title-l','Manrope',800,28,34,-0.8,'Note title',''],
  ['headline','Manrope',800,24,30,-0.6,'Markdown H1','.md h1'],
  ['title-m','Manrope',800,20,26,-0.4,'Markdown H2, dialog and empty-state titles','.md h2'],
  ['title-s','Manrope',700,16,22,-0.1,'Card titles, compact app bar, Markdown H3 (in accent)','.md h3'],
  ['body-l','Manrope',400,16,26,0,'Reading text in preview, search input','.md'],
  ['body-m','Manrope',500,14,21,0,'Dialog body, empty-state body, snackbar',''],
  ['body-s','Manrope',400,13,19,0,'Card previews, search snippets, note meta',''],
  ['label-l','Manrope',700,15,20,0,'Buttons, FAB, menu items','.btn,.fab,.menu__item'],
  ['label-m','Manrope',700,13,18,0,'Segmented control, section headers, snackbar action, small buttons','.seg__opt,.sechead,.snack__action,.btn--sm'],
  ['label-s','Manrope',600,11,14,0.2,'Chips, timestamps, code language label','.chip,.md-code__lang'],
  ['mono-m','JetBrains Mono',400,14,24,0,'Edit mode: raw Markdown','.raw'],
  ['mono-s','JetBrains Mono',400,13,20,0,'Code blocks','.md pre'],
];
const FONTS = [
  {name:'Manrope',role:'UI + reading',weights:[200,300,400,500,600,700,800],used:[400,500,600,700,800],italic:false,
   meta:'Google Fonts · SIL Open Font License 1.1 · variable axis wght 200–800 · geometric grotesque with round, friendly forms.',
   note:'Manrope ships <b>no italic</b>. Markdown <code class="tok">*italic*</code> renders as a synthesized oblique (Compose does this automatically for <code class="tok">FontStyle.Italic</code> on iOS and Android). It looks fine at reading sizes. If we want a true italic later, we\'d need to swap the reading font.'},
  {name:'JetBrains Mono',role:'Raw Markdown + code',weights:[100,200,300,400,500,600,700,800],used:[400,700],italic:true,usedItalic:[400],
   meta:'Google Fonts · SIL Open Font License 1.1 · variable axis wght 100–800 with matching italics · every weight has the same advance width, so bold/italic in the editor never shift the text.'},
];
const SPACE = [2,4,8,12,16,20,24,32,40];
const RADII = [['xs',6,'Inline code, search highlight'],['sm',10,'Toolbar buttons, menu items, segment, small buttons'],['md',14,'Buttons, icon buttons, search field, snackbar'],['lg',18,'Note cards, FAB, checklist group, code block, menu'],['xl',22,'Pinned cards, formatting toolbar'],['2xl',28,'Dialog'],['full',999,'Chips, checkbox, count badge']];
const ELEV = [
  ['1','0 1px 2px rgba(20,16,60,.06), 0 1px 1px rgba(20,16,60,.04)','Cards, search field, checklist group, selected segment'],
  ['2','0 8px 24px -8px rgba(20,16,60,.24)','Formatting toolbar, menu, snackbar'],
  ['3','0 12px 24px -10px color-mix(in srgb, var(--c-accent) 75%, transparent)','FAB (accent-coloured glow)'],
  ['4','0 24px 48px -12px rgba(16,14,32,.38)','Dialog'],
];

/* ---------------- token CSS injection ---------------- */
function tokenCSS(){
  const vars = i => COLORS.map(c=>`--c-${c[1]}:${c[2+i]};`).join('') + `--c-kb:${MOCK[i?'dark':'light'].kb};--c-key:${MOCK[i?'dark':'light'].key};`;
  const L = vars(0), D = vars(1);
  const shape = RADII.map(([n,v])=>`--r-${n}:${v}px;`).join('') + ELEV.map(([n,v])=>`--e-${n}:${v};`).join('');
  const type = TYPE.map(([n,f,w,s,lh,tr,,extra])=>`.t-${n}${extra?','+extra:''}{font-family:"${f}",${f==='Manrope'?'sans-serif':'monospace'};font-weight:${w};font-size:${s}px;line-height:${lh}px;letter-spacing:${tr}px}`).join('\n');
  return `:root{${shape}}
:root,.theme-light{${L}color-scheme:light}
@media (prefers-color-scheme:dark){:root:not([data-theme="light"]){${D}color-scheme:dark}}
:root[data-theme="dark"],.theme-dark{${D}color-scheme:dark}
:root[data-theme="dark"] .theme-light,.theme-light{${L}color-scheme:light}
@media (prefers-color-scheme:dark){:root:not([data-theme="light"]) .theme-light{${L}}}
${type}`;
}
document.head.insertAdjacentHTML('beforeend', `<style id="tokens">${tokenCSS()}</style>`);

/* ---------------- ICONS ---------------- */
const ICONS = {
  search:'<circle cx="11" cy="11" r="7"/><path d="M20 20l-3.5-3.5"/>',
  import:'<path d="M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z"/><path d="M14 3v5h5M12 11v6M9 14l3 3 3-3"/>',
  export:'<path d="M12 15V3M7 8l5-5 5 5M5 14v5a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2v-5"/>',
  plus:'<path d="M12 5v14M5 12h14"/>',
  edit:'<path d="M4 20h4L19 9l-4-4L4 16v4z"/><path d="M13.5 6.5l4 4"/>',
  eye:'<path d="M2 12s3.5-7 10-7 10 7 10 7-3.5 7-10 7S2 12 2 12z"/><circle cx="12" cy="12" r="3"/>',
  back:'<path d="M15 5l-7 7 7 7"/>',
  more:'<circle cx="12" cy="5" r="1.4" fill="currentColor" stroke="none"/><circle cx="12" cy="12" r="1.4" fill="currentColor" stroke="none"/><circle cx="12" cy="19" r="1.4" fill="currentColor" stroke="none"/>',
  pin:'<path d="M9 3.5h6l-1 6.5 3.5 3.5h-11L10 10 9 3.5zM12 13.5V21"/>',
  'pin-off':'<path d="M9 3.5h6l-1 6.5 3.5 3.5h-11L10 10 9 3.5zM12 13.5V21M3 3l18 18"/>',
  trash:'<path d="M4 7h16M10 11v6M14 11v6M6 7l1 12a2 2 0 0 0 2 2h6a2 2 0 0 0 2-2l1-12M9 7V4h6v3"/>',
  close:'<path d="M6 6l12 12M18 6L6 18"/>',
  'x-circle':'<circle cx="12" cy="12" r="9"/><path d="M15 9l-6 6M9 9l6 6"/>',
  alert:'<circle cx="12" cy="12" r="9"/><path d="M12 7.5v5.5M12 16.5v.01"/>',
  check:'<path d="M5 12.5l4.5 4.5L19 7.5"/>',
  heading:'<path d="M6 4v16M18 4v16M6 12h12"/>',
  bold:'<path d="M7 5h6.5a3.5 3.5 0 0 1 0 7H7zM7 12h7.5a3.5 3.5 0 0 1 0 7H7z"/>',
  italic:'<path d="M19 4h-9M14 20H5M15 4L9 20"/>',
  'list-bullet':'<path d="M9 6h11M9 12h11M9 18h11"/><circle cx="4.5" cy="6" r="1" fill="currentColor"/><circle cx="4.5" cy="12" r="1" fill="currentColor"/><circle cx="4.5" cy="18" r="1" fill="currentColor"/>',
  'list-ordered':'<path d="M10 6h11M10 12h11M10 18h11M4 4l1.5-1v6M3.5 14.6a1.4 1.4 0 1 1 2.3 1.1L3.5 19.5H6"/>',
  checklist:'<rect x="3" y="4" width="7" height="7" rx="1.5"/><path d="M4.8 7.6l1.4 1.4L8.6 6.3M14 7.5h7M14 17.5h7"/><rect x="3" y="14" width="7" height="7" rx="1.5"/>',
  quote:'<path d="M6 7h4v4c0 3-1.6 5-4 6M14 7h4v4c0 3-1.6 5-4 6"/>',
  code:'<path d="M8 7l-5 5 5 5M16 7l5 5-5 5"/>',
  link:'<path d="M10 14a4 4 0 0 0 5.7 0l3-3a4 4 0 0 0-5.7-5.7l-1 1M14 10a4 4 0 0 0-5.7 0l-3 3a4 4 0 0 0 5.7 5.7l1-1"/>',
  file:'<path d="M14 3H7a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h10a2 2 0 0 0 2-2V8z"/><path d="M14 3v5h5M9 13h6M9 17h4"/>',
  palette:'<circle cx="12" cy="12" r="9"/><circle cx="8" cy="10" r="1.2"/><circle cx="12" cy="7.5" r="1.2"/><circle cx="16" cy="10" r="1.2"/><path d="M12 21a2.5 2.5 0 0 1 0-5h2a3 3 0 0 0 3-3"/>',
  type:'<path d="M5 7V5h14v2M12 5v14M9 19h6"/>',
  grid:'<rect x="4" y="4" width="7" height="7" rx="2"/><rect x="13" y="4" width="7" height="7" rx="2"/><rect x="4" y="13" width="7" height="7" rx="2"/><rect x="13" y="13" width="7" height="7" rx="2"/>',
  layers:'<path d="M12 3l9 5-9 5-9-5 9-5zM3 13l9 5 9-5"/>',
  phone:'<rect x="6" y="2.5" width="12" height="19" rx="3"/><path d="M11 18.5h2"/>',
};
const ICON_DOC = ['search','import','export','plus','edit','eye','back','more','pin','pin-off','trash','close','x-circle','alert','check','heading','bold','italic','list-bullet','list-ordered','checklist','quote','code','link','file'];
const icon = (n, cls='') => `<svg class="ic ${cls}" viewBox="0 0 24 24" aria-hidden="true">${ICONS[n]||''}</svg>`;

/* ---------------- HELPERS ---------------- */
const esc = s => String(s).replace(/&/g,'&amp;').replace(/</g,'&lt;').replace(/>/g,'&gt;').replace(/"/g,'&quot;');
const escRe = s => s.replace(/[.*+?^${}()|[\]\\]/g,'\\$&');
const st = s => s ? ` is-${s}` : '';                 // state class helper
const attrs = o => Object.entries(o).filter(([,v])=>v!=null&&v!==false).map(([k,v])=>v===true?k:`${k}="${esc(v)}"`).join(' ');

/* ---------------- MARKDOWN ---------------- */
const LI = /^(\s*)([-*+]|\d+\.)\s+(?:\[( |x|X)\]\s+)?(.*)$/;
function inline(s){
  s = esc(s);
  const codes=[];
  s = s.replace(/`([^`]+)`/g,(m,c)=>{codes.push(c);return `\u0000${codes.length-1}\u0000`;});
  s = s.replace(/\*\*([^*]+)\*\*/g,'<strong>$1</strong>');
  s = s.replace(/(^|[^*\w])\*([^*\s][^*]*?)\*(?!\*)/g,'$1<em>$2</em>');
  s = s.replace(/(^|[^\w])_([^_\s][^_]*?)_(?!\w)/g,'$1<em>$2</em>');
  s = s.replace(/\[([^\]]+)\]\(([^)\s]+)\)/g,(m,t,u)=>`<a href="${u}" target="_blank" rel="noopener">${t}</a>`);
  return s.replace(/\u0000(\d+)\u0000/g,(m,i)=>`<code>${codes[i]}</code>`);
}
function parseMd(src){
  const L = src.split('\n'), out=[]; let i=0;
  while(i<L.length){
    const line=L[i]; let m;
    if(!line.trim()){i++;continue;}
    if((m=line.match(/^```\s*(\S*)/))){ const buf=[]; i++; while(i<L.length && !/^```/.test(L[i])) buf.push(L[i++]); i++; out.push({t:'code',lang:m[1],x:buf.join('\n')}); continue; }
    if((m=line.match(/^(#{1,6})\s+(.*)$/))){ out.push({t:'h'+Math.min(m[1].length,3),x:m[2]}); i++; continue; }
    if(/^>\s?/.test(line)){ const buf=[]; while(i<L.length && /^>\s?/.test(L[i])) buf.push(L[i++].replace(/^>\s?/,'')); out.push({t:'quote',x:buf.join(' ')}); continue; }
    if(LI.test(line)){ const items=[]; while(i<L.length && LI.test(L[i])){ const mm=L[i].match(LI); items.push({depth:mm[1].length>=2?1:0,ord:/\d/.test(mm[2]),chk:mm[3]!==undefined?/x/i.test(mm[3]):null,x:mm[4],line:i}); i++; } out.push({t:'list',items}); continue; }
    const buf=[]; while(i<L.length && L[i].trim() && !/^(```|#{1,6}\s|>)/.test(L[i]) && !LI.test(L[i])) buf.push(L[i++].trim());
    out.push({t:'p',x:buf.join(' ')});
  }
  return out;
}
function renderList(n){
  const groups=[];
  for(const it of n.items){
    if(it.depth===1 && groups.length){ const g=groups[groups.length-1], last=g.items[g.items.length-1]; (last.sub||(last.sub=[])).push(it); continue; }
    const kind = it.chk!==null?'chk':it.ord?'ol':'ul';
    let g=groups[groups.length-1]; if(!g||g.kind!==kind){g={kind,items:[]};groups.push(g);}
    g.items.push({...it});
  }
  const sub = it => it.sub ? `<ul>${it.sub.map(s=>`<li>${inline(s.x)}</li>`).join('')}</ul>` : '';
  return groups.map(g=> g.kind==='chk'
    ? `<div class="md-checklist">${g.items.map(it=>`<div class="md-chk${it.chk?' is-done':''}">${checkbox({checked:it.chk,line:it.line})}<span class="md-chk__t">${inline(it.x)}</span></div>${sub(it)}`).join('')}</div>`
    : `<${g.kind}>${g.items.map(it=>`<li>${inline(it.x)}${sub(it)}</li>`).join('')}</${g.kind}>`).join('');
}
function renderMd(src){
  return `<div class="md">${parseMd(src).map(n=>{
    switch(n.t){
      case 'h1': case 'h2': case 'h3': return `<${n.t}>${inline(n.x)}</${n.t}>`;
      case 'p': return `<p>${inline(n.x)}</p>`;
      case 'quote': return `<blockquote>${inline(n.x)}</blockquote>`;
      case 'list': return renderList(n);
      case 'code': return codeBlock(n.lang,n.x);
    }
  }).join('')}</div>`;
}
function rawHL(src,o={}){
  let fence=false;
  return src.split('\n').map((line,i)=>{
    let l;
    if(/^```/.test(line)){fence=!fence; l=`<span class="mk">${esc(line)}</span>`;}
    else if(fence) l=`<span class="cd">${esc(line)}</span>`;
    else{
      l=esc(line); const codes=[];
      l=l.replace(/`([^`]+)`/g,(m,c)=>{codes.push(c);return `\u0000${codes.length-1}\u0000`;})
        .replace(/^(#{1,6}\s)(.*)$/,'<span class="mk">$1</span><span class="hd">$2</span>')
        .replace(/^(\s*)(- \[[ xX]\]|[-*+]|\d+\.)(\s)/,'$1<span class="mk">$2</span>$3')
        .replace(/^(&gt;\s?)/,'<span class="mk">$1</span>')
        .replace(/\*\*([^*]+)\*\*/g,'<span class="mk">**</span><b>$1</b><span class="mk">**</span>')
        .replace(/(^|[^*\w>])\*([^*\s][^*]*?)\*(?!\*)/g,'$1<span class="mk">*</span><i>$2</i><span class="mk">*</span>')
        .replace(/\[([^\]]+)\]\(([^)\s]+)\)/g,'<span class="mk">[</span>$1<span class="mk">](</span><span class="ur">$2</span><span class="mk">)</span>')
        .replace(/\u0000(\d+)\u0000/g,(m,k)=>`<span class="mk">\`</span><span class="cd">${codes[k]}</span><span class="mk">\`</span>`);
    }
    if(o.sel && o.sel.line===i) l=l.replace(o.sel.text,`<span class="sel">${o.sel.text}</span>`);
    if(o.caret && o.caret.line===i) l+='<span class="caret"></span>';
    return l;
  }).join('\n');
}
function plain(src){
  const segs=[]; let fence=false;
  for(const line of src.split('\n')){
    if(/^```/.test(line)){fence=!fence;continue;}
    if(!line.trim()) continue;
    const li = !fence && (LI.test(line) || /^#{1,6}\s/.test(line));
    const t = fence ? line.trim() : line.replace(/^#{1,6}\s+/,'').replace(/^\s*([-*+]|\d+\.)\s+(\[( |x|X)\]\s+)?/,'').replace(/^>\s?/,'')
      .replace(/\[([^\]]+)\]\([^)]+\)/g,'$1').replace(/[*_`]/g,'').trim();
    if(t) segs.push({t,li});
  }
  return segs.reduce((acc,s,i)=> i===0 ? s.t : acc + ((s.li||segs[i-1].li)?' · ':' ') + s.t, '');
}

/* ---------------- DATA ---------------- */
const MIN=60000, HOUR=60*MIN, DAY=24*HOUR;
const SAMPLE = [
  {id:'welcome',pinned:true,ago:2*MIN,title:'Welcome to Marky',body:
`Write in **Markdown**, read it *formatted*. Switch to **Preview** to see this note the way it's meant to be read.

## Try it
- [x] Open this note
- [ ] Tick a box right here in preview
- [ ] Create your first note

## Formatting
Use \`#\` for headings, \`**\` for **bold** and \`*\` for *italic*.

1. Lists start with \`-\` or \`1.\`
2. Nest them with two spaces
   - like this

### Good to know
> Formatting lives in the text, not in menus.

\`\`\`kotlin
fun greet() = "Hello, Marky"
\`\`\`

Learn more at [commonmark.org](https://commonmark.org).`},
  {id:'todo',pinned:true,ago:HOUR,title:'To-do',body:
`- [ ] Call the landlord
- [ ] Renew passport
- [x] Buy coffee filters
- [ ] Book dentist`},
  {id:'lisbon',pinned:false,ago:3*HOUR,title:'Trip to Lisbon',body:
`## Packing
- [x] Passport
- [x] Charger
- [ ] Sunscreen

## Day 1
1. Alfama walk
2. Tram 28 to Graça
3. Pastéis de nata at Manteigaria

> Saudade: a longing for something you love that is gone.`},
  {id:'cheat',pinned:false,ago:5*HOUR,title:'Markdown cheat sheet',body:
`# Heading 1
## Heading 2
### Heading 3

**bold**, *italic*, \`inline code\`, [a link](https://example.com)

- bullet
1. numbered
- [ ] checklist

> quote

\`\`\`
code block
\`\`\``},
  {id:'deep',pinned:false,ago:26*HOUR,title:'Reading notes: Deep Work',body:
`**Attention residue**: when you switch tasks, part of your attention stays stuck on the previous one.

- Schedule deep work in blocks of 90 minutes
- Batch shallow work (email, chat) into fixed slots
- Shutdown ritual at the end of the day

> Clarity about what matters provides clarity about what does not.`},
  {id:'ideas',pinned:false,ago:3*DAY+2*HOUR,title:'Project ideas',body:
`A plant-watering reminder that checks the weather forecast before nagging you.

## Other ideas
- Recipe scaler that converts units
- Packing list generator for trips`},
  {id:'shak',pinned:false,ago:9*DAY,title:'Shakshuka',body:
`## Ingredients
- 1 onion, 2 peppers, 3 garlic cloves
- 1 tsp cumin, 1 tsp paprika
- 1 can of tomatoes
- 6 eggs, feta

## Steps
1. Soften onions and peppers
2. Add spices and tomatoes, simmer 10 minutes
3. Crack in the eggs, cover until just set`},
  {id:'gifts',pinned:false,ago:13*DAY,title:'Gift ideas',body:
`- Mum: the ceramics class
- Alex: that vinyl reissue
- Sam: a good chef's knife`},
];
const freshNotes = () => SAMPLE.map(n=>({...n,t:Date.now()-n.ago}));
const IMPORTED = () => ({id:'imp'+Math.random().toString(36).slice(2,6),pinned:false,t:Date.now(),title:'Meeting notes',body:
`## Q1 planning
- Ship search before the beta
- [ ] Draft release notes
- [ ] Ask Kim about the icon`});
const sortNotes = ns => [...ns].sort((a,b)=>(b.pinned-a.pinned)||(b.t-a.t));

function ago(t){
  const d=Date.now()-t;
  if(d<MIN) return 'Now';
  if(d<HOUR) return `${Math.floor(d/MIN)}m`;
  if(d<DAY) return `${Math.floor(d/HOUR)}h`;
  if(d<2*DAY) return 'Yesterday';
  if(d<7*DAY) return new Date(t).toLocaleDateString('en-US',{weekday:'short'});
  return new Date(t).toLocaleDateString('en-US',{month:'short',day:'numeric'});
}
function agoLong(t){
  const d=Date.now()-t;
  if(d<MIN) return 'Edited just now';
  if(d<HOUR) return `Edited ${Math.floor(d/MIN)} min ago`;
  if(d<DAY) return `Edited ${Math.floor(d/HOUR)} h ago`;
  if(d<2*DAY) return 'Edited yesterday';
  if(d<7*DAY) return 'Edited on '+new Date(t).toLocaleDateString('en-US',{weekday:'long'});
  return 'Edited on '+new Date(t).toLocaleDateString('en-US',{month:'short',day:'numeric'});
}
function search(notes,q){
  q=q.trim().toLowerCase(); if(!q) return null;
  const byT=[...notes].sort((a,b)=>b.t-a.t), tm=[], xm=[];
  for(const n of byT){ if((n.title||'').toLowerCase().includes(q)) tm.push(n); else if(plain(n.body).toLowerCase().includes(q)) xm.push(n); }
  return {tm,xm};
}
const hl = (s,q) => q ? esc(s).replace(new RegExp(escRe(esc(q.trim())),'gi'),m=>`<mark>${m}</mark>`) : esc(s);
function snippet(n,q){
  const p=plain(n.body); const i=q?p.toLowerCase().indexOf(q.trim().toLowerCase()):-1;
  if(i<0) return hl(p.slice(0,120),q);
  let s=Math.max(0,i-26); if(s>0){const sp=p.indexOf(' ',s); if(sp>-1&&sp<i) s=sp+1;} return (s>0?'…':'')+hl(p.slice(s,s+120),q);
}

/* =====================================================================
   COMPONENTS — each takes {state} where relevant: pressed | focused | disabled | selected
   ===================================================================== */
function button(label,{variant='primary',size,ic,state,act,disabled}={}){
  const dis = disabled||state==='disabled';
  return `<button class="btn btn--${variant}${size==='sm'?' btn--sm':''}${st(state)}" ${attrs({'data-act':act,disabled:dis})}>${ic?icon(ic):''}<span>${label}</span></button>`;
}
function iconBtn(ic,{label,variant,state,act,size,extra}={}){
  const dis = state==='disabled';
  return `<button class="ibtn${variant?' ibtn--'+variant:''}${size==='sm'?' ibtn--sm':''}${st(state)}" ${attrs({'aria-label':label||ic,'data-act':act,disabled:dis,...(extra||{})})}>${icon(ic)}</button>`;
}
function fab({collapsed,state,act='new'}={}){
  return `<button class="fab t-label-l${collapsed?' fab--collapsed':''}${st(state)}" ${attrs({'data-act':act,'aria-label':'New note'})}>${icon('edit')}<span class="fab__label">New note</span></button>`;
}
function segmented(mode,{state,pressed}={}){
  const opt=(m,ic,l)=>`<button class="seg__opt${mode===m?' is-on':''}${pressed===m?' is-pressed':''}" data-act="mode" data-mode="${m}" aria-pressed="${mode===m}">${icon(ic)}${l}</button>`;
  return `<div class="seg${st(state)}" role="group" aria-label="Mode">${opt('edit','edit','Edit')}${opt('preview','eye','Preview')}</div>`;
}
function searchField({entry,value='',state,proto}={}){
  if(entry) return `<button class="sfield t-body-l${st(state)}" data-act="search">${icon('search')}<span class="sfield__ph">Search notes</span></button>`;
  const focused = state==='focused';
  const inner = proto
    ? `<input class="sfield__input t-body-l" type="search" data-input="q" placeholder="Search notes" value="${esc(value)}" autocomplete="off" enterkeyhint="search">`
    : value ? `<span class="sfield__text t-body-l">${esc(value)}${focused?'<span class="caret"></span>':''}</span>`
            : `<span class="sfield__ph t-body-l">${focused?'<span class="caret"></span>':''}Search notes</span>`;
  return `<div class="sfield${st(state)}">${icon('search')}${inner}${value?iconBtn('x-circle',{label:'Clear',size:'sm',act:'clear'}):''}</div>`;
}
function titleField({value='',focused,proto}={}){
  if(proto) return `<input class="title-field t-title-l" data-input="title" placeholder="Title" value="${esc(value)}" aria-label="Title">`;
  const c = focused?'<span class="caret"></span>':'';
  return `<div class="title-field t-title-l${focused?' is-focused':''}">${value?esc(value)+c:c+'<span class="ph">Title</span>'}</div>`;
}
const sectionHeader = (text,count) => `<div class="sechead t-label-m"><span>${text}</span>${count!=null?`<span>${count}</span>`:''}</div>`;
function chip(text,{variant,ic}={}){ return `<span class="chip t-label-s${variant?' chip--'+variant:''}">${ic?icon(ic):''}${text}</span>`; }
function noteCard(n,{state}={}){
  const text=plain(n.body);
  return `<button class="ncard${st(state)}" data-act="open" data-id="${n.id}">
    <div class="ncard__top"><span class="ncard__title t-title-s${n.title?'':' is-untitled'}">${esc(n.title||'Untitled')}</span>${chip(ago(n.t))}</div>
    <div class="ncard__text t-body-s${text?'':' is-empty'}">${text?esc(text):'No text yet'}</div></button>`;
}
const TINTS=['amber','mint','sky'];
function pinCard(n,i,{state}={}){
  const text=plain(n.body);
  return `<button class="pcard pcard--${TINTS[i%3]}${st(state)}" data-act="open" data-id="${n.id}">${icon('pin','pcard__pin')}
    <span class="pcard__title t-title-s">${esc(n.title||'Untitled')}</span><span class="pcard__text t-body-s">${esc(text||'No text yet')}</span><span class="pcard__time t-label-s">${ago(n.t)==='Now'?'Just now':ago(n.t)+(/[mh]$/.test(ago(n.t))?' ago':'')}</span></button>`;
}
function resultItem(n,q,{state}={}){
  return `<button class="ncard${st(state)}" data-act="open" data-id="${n.id}">
    <div class="ncard__top"><span class="ncard__title t-title-s">${hl(n.title||'Untitled',q)}</span>${chip(ago(n.t))}</div>
    <div class="ncard__text t-body-s">${snippet(n,q)}</div></button>`;
}
function checkbox({checked,state,line}={}){
  return `<button class="cbx${checked?' is-checked':''}${st(state)}" role="checkbox" aria-checked="${!!checked}" aria-label="Toggle item" ${attrs({'data-act':line!=null?'tick':null,'data-line':line})}>${icon('check')}</button>`;
}
const TOOLS=[['h','heading','Heading'],['b','bold','Bold'],['i','italic','Italic'],['ul','list-bullet','Bulleted list'],['ol','list-ordered','Numbered list'],['chk','checklist','Checklist'],['quote','quote','Quote'],['code','code','Code'],['link','link','Link']];
function toolbar({active=[],pressed,disabled}={}){
  return `<div class="tbar${disabled?' is-disabled':''}" role="toolbar" aria-label="Formatting">${TOOLS.map(([k,ic,l])=>`<button class="tbtn${active.includes(k)?' is-on':''}${pressed===k?' is-pressed':''}" data-fmt="${k}" aria-label="${l}">${icon(ic,k==='b'||k==='i'?'ic--bold':'')}</button>`).join('')}</div>`;
}
function codeBlock(lang,x){
  return `<div class="md-code"><div class="md-code__bar"><span class="md-code__lang t-label-s">${esc(lang||'code')}</span><button class="md-code__copy" data-act="copy">Copy</button></div><pre class="t-mono-s">${esc(x)}</pre></div>`;
}
function menu(n,{pressed}={}){
  const it=(k,ic,l,d)=>`<button class="menu__item t-label-l${d?' menu__item--danger':''}${pressed===k?' is-pressed':''}" data-act="${k}">${icon(ic)}${l}</button>`;
  return `<div class="menu" role="menu">${it('pin',n.pinned?'pin-off':'pin',n.pinned?'Unpin':'Pin to top')}${it('export','export','Export as .md')}<div class="menu__sep"></div>${it('delete','trash','Delete note',true)}</div>`;
}
function dialog(n,{pressed}={}){
  return `<div class="dialog" role="alertdialog" aria-labelledby="dlg-t"><div class="dialog__icon">${icon('trash')}</div>
    <div class="t-title-m" id="dlg-t">Delete “${esc(n.title||'Untitled')}”?</div>
    <p class="dialog__body t-body-m">This note will be permanently removed from this device. This can't be undone.</p>
    <div class="dialog__actions">${button('Cancel',{variant:'text',act:'cancel',state:pressed==='cancel'?'pressed':null})}${button('Delete',{variant:'danger',act:'confirm-delete',state:pressed==='delete'?'pressed':null})}</div></div>`;
}
function snackbar({text,action,pressed}={}){
  return `<div class="snack" role="status">${icon('alert')}<span class="snack__text t-body-m">${text}</span>${action?`<button class="snack__action t-label-m${pressed?' is-pressed':''}" data-act="snack-action">${action}</button>`:''}</div>`;
}
const ILLUS = {
  notes:`<rect x="26" y="24" width="72" height="86" rx="14" fill="var(--c-tint-amber)" transform="rotate(-9 62 67)"/><rect x="62" y="20" width="72" height="86" rx="14" fill="var(--c-tint-mint)" transform="rotate(8 98 63)"/><rect x="44" y="12" width="72" height="92" rx="14" fill="var(--c-surface)" stroke="var(--c-outline)" stroke-width="1.5"/><rect x="56" y="28" width="36" height="7" rx="3.5" fill="var(--c-ink)"/><rect x="56" y="44" width="48" height="5" rx="2.5" fill="var(--c-outline)"/><rect x="56" y="56" width="44" height="5" rx="2.5" fill="var(--c-outline)"/><rect x="56" y="68" width="28" height="5" rx="2.5" fill="var(--c-outline)"/><circle cx="118" cy="92" r="17" fill="var(--c-accent)"/><path d="M118 85v14M111 92h14" stroke="var(--c-on-accent)" stroke-width="2.6" stroke-linecap="round"/>`,
  search:`<rect x="30" y="14" width="76" height="92" rx="14" fill="var(--c-surface)" stroke="var(--c-outline)" stroke-width="1.5"/><rect x="42" y="30" width="36" height="7" rx="3.5" fill="var(--c-ink)"/><rect x="42" y="46" width="22" height="5" rx="2.5" fill="var(--c-outline)"/><rect x="66" y="45" width="24" height="7" rx="2.5" fill="var(--c-highlight)"/><rect x="42" y="58" width="50" height="5" rx="2.5" fill="var(--c-outline)"/><rect x="42" y="70" width="34" height="5" rx="2.5" fill="var(--c-outline)"/><circle cx="108" cy="72" r="19" fill="var(--c-accent-soft)" stroke="var(--c-accent)" stroke-width="6"/><path d="M122 86l12 12" stroke="var(--c-accent)" stroke-width="8" stroke-linecap="round"/>`,
  none:`<rect x="30" y="14" width="76" height="92" rx="14" fill="var(--c-surface)" stroke="var(--c-outline)" stroke-width="1.5" stroke-dasharray="5 5"/><rect x="42" y="30" width="36" height="7" rx="3.5" fill="var(--c-outline)"/><rect x="42" y="46" width="48" height="5" rx="2.5" fill="var(--c-outline)"/><rect x="42" y="58" width="40" height="5" rx="2.5" fill="var(--c-outline)"/><circle cx="108" cy="72" r="19" fill="var(--c-surface)" stroke="var(--c-ink-2)" stroke-width="6"/><path d="M122 86l12 12" stroke="var(--c-ink-2)" stroke-width="8" stroke-linecap="round"/><path d="M102 66l12 12M114 66l-12 12" stroke="var(--c-ink-2)" stroke-width="3" stroke-linecap="round"/>`,
  preview:`<rect x="40" y="12" width="80" height="96" rx="14" fill="var(--c-surface)" stroke="var(--c-outline)" stroke-width="1.5"/><rect x="52" y="28" width="40" height="7" rx="3.5" fill="var(--c-outline)"/><rect x="52" y="44" width="56" height="5" rx="2.5" fill="var(--c-outline)" opacity=".7"/><rect x="52" y="56" width="46" height="5" rx="2.5" fill="var(--c-outline)" opacity=".7"/><circle cx="118" cy="90" r="18" fill="var(--c-accent-soft)"/><path d="M106 90s4.5-7 12-7 12 7 12 7-4.5 7-12 7-12-7-12-7z" fill="none" stroke="var(--c-accent)" stroke-width="2.2" stroke-linejoin="round"/><circle cx="118" cy="90" r="3" fill="var(--c-accent)"/>`,
};
function emptyState(kind,{q}={}){
  const E={
    notes:['No notes yet','Tap <b>New note</b> to start writing, or bring one in from another app.', button('Import .md file',{variant:'tonal',size:'sm',ic:'import',act:'import'})],
    search:['Search all your notes','Type a word to look through every title and note. Title matches show first.',''],
    none:[`No results for “${esc(q||'')}”`,'Check the spelling or try a shorter word.',''],
    preview:['Nothing to preview yet','Switch to Edit and write something. Headings, lists and checklists show up here.', button('Start writing',{variant:'tonal',size:'sm',ic:'edit',act:'mode',})],
  }[kind];
  const [t,b,a]=E;
  return `<div class="empty"><svg class="empty__illus" viewBox="0 0 160 120" aria-hidden="true">${ILLUS[kind]}</svg><div class="t-title-m">${t}</div><p class="empty__body t-body-m">${b}</p>${a?`<div class="empty__actions">${a.replace('data-act="mode"','data-act="mode" data-mode="edit"')}</div>`:''}</div>`;
}
function kb(){ const r=(n)=>'<b></b>'.repeat(n);
  return `<div class="kb" aria-hidden="true"><div class="kb__r">${r(10)}</div><div class="kb__r">${r(9)}</div><div class="kb__r"><b class="w"></b>${r(7)}<b class="w"></b></div><div class="kb__r"><b class="w"></b><b class="w"></b><b class="sp"></b><b class="w"></b></div><div class="kb__lbl">System keyboard</div></div>`; }

/* =====================================================================
   SCREENS
   ===================================================================== */
function listScreen(o){
  const ns=sortNotes(o.notes), pinned=ns.filter(n=>n.pinned), rest=ns.filter(n=>!n.pinned), empty=!ns.length;
  let body='';
  if(empty) body=`<div style="padding-top:40px">${emptyState('notes')}</div>`;
  else{
    if(pinned.length) body+=sectionHeader('Pinned')+`<div class="shelf">${pinned.map((n,i)=>pinCard(n,i,{state:o.pressedId===n.id?'pressed':null})).join('')}</div>`;
    if(pinned.length && rest.length) body+=sectionHeader('Recent');
    body+=`<div class="stack">${rest.map(n=>noteCard(n,{state:o.pressedId===n.id?'pressed':null})).join('')}</div>`;
  }
  return `<div class="scr scr-list${o.compact?' is-scrolled':''}">
    <div class="appbar appbar--small"><span class="t-title-s">Notes</span><div class="appbar__actions">${iconBtn('search',{label:'Search',act:'search'})}${iconBtn('import',{label:'Import .md file',act:'import'})}</div></div>
    <div class="scr__body" data-scrollwatch ${o.compact?'data-scroll="250"':''}>
      <div class="appbar">${iconBtn('import',{label:'Import .md file',act:'import'})}</div>
      <h1 class="list__title t-display">Notes</h1>
      ${empty?'':`<div class="list__search">${searchField({entry:true})}</div>`}
      ${body}<div class="list__pad"></div>
    </div>
    <div class="scr__bottom">${fab({collapsed:o.compact})}${o.snack?snackbar(o.snack):''}</div>
  </div>`;
}
function noteScreen(o){
  const n=o.note, edit=o.mode==='edit';
  const meta = `${n.pinned?chip('Pinned',{variant:'accent',ic:'pin'}):''}${edit?`<span class="saved t-body-s">${icon('check')}Saved</span>`:`<span class="t-body-s">${agoLong(n.t)}</span>`}`;
  let body;
  if(!edit) body = n.body.trim() ? renderMd(n.body) : `<div style="padding-top:24px">${emptyState('preview')}</div>`;
  else if(o.proto) body = `<div class="editor"><pre class="raw t-mono-m editor__hl" aria-hidden="true">${rawHL(n.body)}\n</pre><textarea class="raw t-mono-m editor__ta" data-input="body" spellcheck="false" placeholder="Start writing in Markdown…" aria-label="Note text">${esc(n.body)}</textarea></div>`;
  else body = `<pre class="raw t-mono-m">${n.body ? rawHL(n.body,{caret:o.caret,sel:o.sel}) : `${o.titleFocus?'':'<span class="caret"></span>'}<span class="ph">Start writing in Markdown…</span>`}</pre>`;
  return `<div class="scr scr-note">
    <div class="topbar">${iconBtn('back',{label:'Back',act:'back'})}${segmented(o.mode)}${iconBtn('more',{label:'More actions',act:'menu',state:o.menu?'selected':null})}</div>
    <div class="scr__body" ${o.scroll?`data-scroll="${o.scroll}"`:''}>
      <div class="note__title">${titleField({value:n.title,focused:o.titleFocus,proto:o.proto})}</div>
      <div class="note__meta">${meta}</div>
      <div class="note__body${edit?' note__body--edit':''}">${body}</div>
    </div>
    ${edit?`<div class="scr__toolbar${o.kb?' on-kb':''}">${toolbar({active:o.active||[],disabled:o.titleFocus})}</div>${o.kb?kb():''}`:''}
    ${o.menu?`<div class="scr__menu">${menu(n,{pressed:o.menuPressed})}</div>`:''}
    ${o.dialog?`<div class="scrim" data-act="cancel">${dialog(n)}</div>`:''}
  </div>`;
}
function searchScreen(o){
  const r=search(o.notes,o.q||''); let body, center=false;
  if(!r){ body=emptyState('search'); center=true; }
  else if(!r.tm.length && !r.xm.length){ body=emptyState('none',{q:o.q}); center=true; }
  else body=`<div class="results">${r.tm.length?sectionHeader('Title matches',r.tm.length)+r.tm.map(n=>resultItem(n,o.q)).join(''):''}${r.xm.length?sectionHeader('Text matches',r.xm.length)+r.xm.map(n=>resultItem(n,o.q)).join(''):''}</div>`;
  return `<div class="scr scr-search">
    <div class="topbar topbar--search">${iconBtn('back',{label:'Back',act:'back'})}${searchField({value:o.q||'',state:o.kb||o.proto?'focused':null,proto:o.proto})}</div>
    <div class="scr__body${center?' scr__body--center':''}">${body}</div>
    ${o.kb?kb():''}
  </div>`;
}
const phone = (html,theme,id) => `<div class="phone${theme?' theme-'+theme:''}"${id?` id="${id}"`:''}><div class="screen"><div class="status"><span>9:41</span><span class="status__ic"><i></i><i></i></span></div><div class="host">${html}</div><div class="homebar"></div></div></div>`;

/* =====================================================================
   DOCS — DESIGN SYSTEM
   ===================================================================== */
const spec=(label,html,cls='')=>`<figure class="spec ${cls}"><div class="spec__stage">${html}</div><figcaption>${label}</figcaption></figure>`;
const specRow=(t,sub,items)=>`<div class="spec-row"><div class="spec-row__t">${t}${sub?`<small>${sub}</small>`:''}</div><div class="spec-row__items">${items.join('')}</div></div>`;
const specs=list=>`<dl class="specs">${list.map(([k,v])=>`<div><dt>${k}</dt><dd>${v}</dd></div>`).join('')}</dl>`;
const sec=(id,title,desc,body)=>`<section class="doc-sec" id="${id}"><div class="doc-sec__head"><h2>${title}</h2>${desc?`<p>${desc}</p>`:''}</div>${body}</section>`;
const STATES=['enabled','pressed','focused','disabled'];
const W = (ws)=>ws.map(w=>WEIGHT_NAMES[w]+' '+w).join(', ');

function lum(hex){ const c=[1,3,5].map(i=>parseInt(hex.slice(i,i+2),16)/255).map(v=>v<=.03928?v/12.92:((v+.055)/1.055)**2.4); return .2126*c[0]+.7152*c[1]+.0722*c[2]; }
const ratio=(a,b)=>{const x=lum(a),y=lum(b);return (Math.max(x,y)+.05)/(Math.min(x,y)+.05);};
const C=(tok,i)=>COLORS.find(c=>c[1]===tok)[2+i];
const camel=s=>s.replace(/-(\w)/g,(m,c)=>c.toUpperCase());
const composeHex=h=>{const r=h.slice(1,7).toUpperCase(),a=(h.length>7?h.slice(7,9):'FF').toUpperCase();return `Color(0x${a}${r})`;};

function exportKotlin(){
  const fields=COLORS.map(c=>`    val ${camel(c[1])}: Color,`).join('\n');
  const theme=i=>COLORS.map(c=>`    ${camel(c[1])} = ${composeHex(c[2+i])},`).join('\n');
  const fam=`val Manrope = FontFamily(\n${FONTS[0].used.map(w=>`    Font(Res.font.manrope_${WEIGHT_NAMES[w].toLowerCase()}, FontWeight.${COMPOSE_WEIGHT[w]}),`).join('\n')}\n)\nval JetBrainsMono = FontFamily(\n    Font(Res.font.jetbrainsmono_regular, FontWeight.Normal),\n    Font(Res.font.jetbrainsmono_italic, FontWeight.Normal, FontStyle.Italic),\n    Font(Res.font.jetbrainsmono_bold, FontWeight.Bold),\n)`;
  const type=TYPE.map(([n,f,w,s,lh,tr])=>`    val ${camel(n)} = TextStyle(fontFamily = ${f==='Manrope'?'Manrope':'JetBrainsMono'}, fontWeight = FontWeight.${COMPOSE_WEIGHT[w]}, fontSize = ${s}.sp, lineHeight = ${lh}.sp${tr?`, letterSpacing = (${tr}).sp`:''})`).join('\n');
  return esc(`// MarkyColors.kt  (generated from the design system)
@Immutable
data class MarkyColors(
${fields}
)

val LightMarkyColors = MarkyColors(
${theme(0)}
)

val DarkMarkyColors = MarkyColors(
${theme(1)}
)

// MarkyType.kt — fonts live in composeResources/font/
${fam}

object MarkyType {
${type}
}

// MarkyShapes.kt
object MarkyRadius { ${RADII.map(([n,v])=>`val ${n==='2xl'?'xxl':n} = ${v===999?'50 /* percent */':v+'.dp'}`).join('; ')} }
object MarkySpacing { ${SPACE.map(v=>`val s${v} = ${v}.dp`).join('; ')} }`);
}

function docColors(){
  const groups=[...new Set(COLORS.map(c=>c[0]))];
  const rows=groups.map(g=>`<div class="cgroup"><h3>${g}</h3><div class="ctable">${COLORS.filter(c=>c[0]===g).map(([,t,l,d,u])=>`
    <div class="crow"><div class="crow__sw"><span class="l${l.length>7?' chk':''}"><span style="position:absolute;inset:0;background:${l}"></span></span><span class="d${d.length>7?' chk':''}" style="background:${d.length>7?'#12111A':d}"><span style="position:absolute;inset:0;background:${d}"></span></span></div>
    <div><div class="crow__name">${t}</div><div class="crow__hex">${l} · ${d}</div><div class="crow__use">${u}</div></div></div>`).join('')}</div></div>`).join('');
  const pairs=[['ink','bg','Body text'],['ink-2','bg','Secondary text'],['ink-2','surface','Card preview'],['accent','surface','Links, text buttons'],['on-accent','accent','Primary button label'],['on-accent-soft','accent-soft','Tonal button, inline code'],['danger','surface','Destructive text'],['on-danger','danger','Delete button label'],['on-highlight','highlight','Search match'],['code-ink','code-bg','Code block'],['on-inverse','inverse','Snackbar text'],['inverse-accent','inverse','Snackbar action']];
  const ct=`<table class="contrast"><thead><tr><th>Pair</th><th>Used for</th><th>Light</th><th>Dark</th></tr></thead><tbody>${pairs.map(([f,b,u])=>{
    const cell=i=>{const r=ratio(C(f,i),C(b,i));return `<span class="pair" style="background:${C(b,i)};color:${C(f,i)}">Aa</span>${r.toFixed(1)}:1 <span class="pass${r<4.5?' warn':''}">${r>=7?'AAA':r>=4.5?'AA':'AA large'}</span>`;};
    return `<tr><td><code class="tok">${f}</code> on <code class="tok">${b}</code></td><td>${u}</td><td>${cell(0)}</td><td>${cell(1)}</td></tr>`;}).join('')}</tbody></table>`;
  return sec('colors','Colors','Every colour has a light and a dark value, and the app follows the system theme. Components only use these tokens, never raw hex. Values with a fourth byte (for example <code class="tok">#1C1B2914</code>) are translucent, written as #RRGGBBAA. In each swatch pair, <b>left is light</b> and <b>right is dark</b>.',
    rows + `<h3 style="font:800 15px Manrope;margin:28px 0 10px">Contrast checks (WCAG 2.1)</h3><div class="panel">${ct}</div>
    <details class="export"><summary>Show Compose export (MarkyColors.kt, MarkyType.kt, shapes)</summary><pre>${exportKotlin()}</pre></details>`);
}
function docType(){
  const fonts=FONTS.map(f=>`<div class="font-card"><span class="chip chip--accent t-label-s font-card__role">${f.role}</span><div class="font-card__name" style="font-family:'${f.name}';font-weight:800">${f.name}</div>
    <div class="font-card__meta">${f.meta}<br><b style="color:var(--c-ink)">We use:</b> ${W(f.used)}${f.usedItalic?' + Italic 400':''}</div>
    <div class="weights">${f.weights.map(w=>`<div class="wt${f.used.includes(w)?' is-used':''}"><div class="wt__aa" style="font-family:'${f.name}';font-weight:${w}">Aa</div><div class="wt__n">${WEIGHT_NAMES[w]} ${w}</div>${f.used.includes(w)?'<div class="wt__u">IN USE</div>':''}</div>`).join('')}</div>
    ${f.italic?`<div style="margin-top:10px" class="weights">${f.weights.map(w=>`<div class="wt${(f.usedItalic||[]).includes(w)?' is-used':''}"><div class="wt__aa" style="font-family:'${f.name}';font-weight:${w};font-style:italic">Aa</div><div class="wt__n">${WEIGHT_NAMES[w]} Italic</div>${(f.usedItalic||[]).includes(w)?'<div class="wt__u">IN USE</div>':''}</div>`).join('')}</div>`:''}
    ${f.note?`<div class="note-box">${f.note}</div>`:''}</div>`).join('');
  const scale=`<div class="panel" style="margin-top:16px;overflow-x:auto"><table class="tscale"><tbody>${TYPE.map(([n,f,w,s,lh,tr,u])=>`<tr><td class="name">${n}<small>${u}</small></td><td><div class="t-${n}" style="${n==='title-s'&&false?'':''}">${f==='Manrope'?(n.startsWith('label')?'New note':'Write it down, find it fast'):'## Try it — **bold**'}</div></td><td class="spec-cell">${f} ${WEIGHT_NAMES[w]} ${w}<br>${s}/${lh} sp · tracking ${tr}</td></tr>`).join('')}</tbody></table></div>`;
  return sec('typography','Typography','There are two families, both free on Google Fonts, bundled as font resources in <code class="tok">composeResources/font</code> so iOS and Android render identically. Highlighted weights are the ones we ship. The others exist in the family but stay unused to keep the app small. Sizes are in sp, and line heights are fixed so the edit and preview layouts stay put.',
    `<div class="fonts">${fonts}</div><h3 style="font:800 15px Manrope;margin:28px 0 0">Type scale</h3>${scale}`);
}
function docLayout(){
  return sec('shape','Spacing, shape & elevation','The layout uses a 4-point grid. The screen gutter is <b>16</b> for lists and <b>20</b> for reading text. Every touch target is at least <b>44 × 44</b>, and icon buttons pad out to 48.',
  `<div class="tok-grid"><div class="panel"><h3 style="font:800 15px Manrope;margin:0 0 10px">Spacing</h3>${SPACE.map(v=>`<div class="space-row"><code>s${v}</code><i style="width:${v*4}px"></i>${v}</div>`).join('')}</div>
   <div class="panel"><h3 style="font:800 15px Manrope;margin:0 0 10px">Corner radius</h3><div class="rad-grid">${RADII.map(([n,v,u])=>`<div class="rad"><i style="border-radius:${v===999?'999px':v+'px'}"></i><b>r-${n} · ${v===999?'full':v}</b>${u}</div>`).join('')}</div></div></div>
   <div class="panel" style="margin-top:16px"><h3 style="font:800 15px Manrope;margin:0 0 14px">Elevation</h3><div class="elev-grid" style="padding:10px">${ELEV.map(([n,v,u])=>`<div class="elev" style="box-shadow:${v}"><b>e-${n}</b>${u}</div>`).join('')}</div>
   <p class="crow__use" style="margin:14px 0 0">In dark mode, shadows mostly disappear, so depth comes from the lighter <code class="tok">surface</code> against <code class="tok">bg</code>.</p></div>`);
}
function docIcons(){
  return sec('icons','Icons','These are line icons on a 24 grid with a 1.8 stroke and round caps and joins, drawn in the Lucide style. In code, use <b>Lucide</b> (ISC license) assets as Compose ImageVectors. Bold and italic use a 2.4 stroke so they read as type.',
  `<div class="icon-grid">${ICON_DOC.map(n=>`<div class="icon-tile">${icon(n,n==='bold'||n==='italic'?'ic--bold':'')}${n}</div>`).join('')}</div>
   <div class="panel" style="margin-top:16px"><div class="spec-table">
    ${specRow('Colours','by role',[spec('ink · default',`<span style="color:var(--c-ink)">${icon('pin')}</span>`),spec('ink-2 · secondary',`<span style="color:var(--c-ink-2)">${icon('pin')}</span>`),spec('accent · active',`<span style="color:var(--c-accent)">${icon('pin')}</span>`),spec('danger',`<span style="color:var(--c-danger)">${icon('trash')}</span>`),spec('disabled-ink',`<span style="color:var(--c-disabled-ink)">${icon('pin')}</span>`)])}
    ${specRow('Sizes','',[spec('24 · app bars, menus',icon('search')),spec('20 · toolbar, fields',`<svg class="ic" style="width:20px;height:20px" viewBox="0 0 24 24">${ICONS.search}</svg>`),spec('16 · segment, card pin',`<svg class="ic" style="width:16px;height:16px" viewBox="0 0 24 24">${ICONS.search}</svg>`),spec('12 · chips',`<svg class="ic" style="width:12px;height:12px;stroke-width:2.4" viewBox="0 0 24 24">${ICONS.pin}</svg>`)])}
   </div></div>`);
}
function docComponents(){
  const n=freshNotes(), welcome=n[0], lisbon=n[2];
  const btnRow=(v,label,sub,lab='Button')=>specRow(label,sub,STATES.map(s=>spec(s,button(lab,{variant:v,state:s==='enabled'?null:s})))) ;
  const blocks=[
    sec('c-buttons','Buttons','Five variants, each with all four states. <b>Primary</b> is for the main action on a surface. <b>Tonal</b> is for secondary actions, such as those in empty states. <b>Text</b> is for low-emphasis actions like dialog Cancel. <b>Danger</b> is reserved for deleting.',
      `<div class="panel"><div class="spec-table">${btnRow('primary','Primary','accent')}${btnRow('tonal','Tonal','accent-soft')}${btnRow('text','Text','no fill')}${btnRow('danger','Danger','danger','Delete')}${btnRow('danger-text','Danger text','no fill','Delete')}
      ${specRow('Sizes','with icon',[spec('Medium · 48',button('Import .md file',{variant:'tonal',ic:'import'})),spec('Small · 36',button('Start writing',{variant:'tonal',size:'sm',ic:'edit'})),spec('Small disabled',button('Start writing',{variant:'tonal',size:'sm',ic:'edit',state:'disabled'}))])}</div></div>`+
      specs([['Height','48 (medium) · 36 (small)'],['Radius','r-md 14 · r-sm 10'],['Padding','22 horizontal (14 for text/small)'],['Label','label-l · small uses label-m'],['Pressed','fill → *-pressed token; text variants get state-pressed overlay'],['Disabled','disabled-bg fill + disabled-ink label; text variants keep no fill'],['Focused','2 px accent ring, 2 px offset (hardware keyboard, accessibility)']])),
    sec('c-iconbuttons','Icon buttons','These are used in app bars, the search field (clear) and dialogs. <b>Selected</b> marks a toggled state, such as the overflow button while its menu is open.',
      `<div class="panel"><div class="spec-table">${specRow('Standard','44 · icon 24',['enabled','pressed','selected','focused','disabled'].map(s=>spec(s,iconBtn('more',{state:s==='enabled'?null:s}))))}${specRow('Tonal','',['enabled','pressed','focused','disabled'].map(s=>spec(s,iconBtn('import',{variant:'tonal',state:s==='enabled'?null:s}))))}${specRow('Small','32 · icon 20',['enabled','pressed'].map(s=>spec(s,iconBtn('x-circle',{size:'sm',state:s==='enabled'?null:s}))))}</div></div>`+
      specs([['Size','44 visual, 48 touch target'],['Radius','r-md 14'],['Icon','24 · ink (small: 20 · ink-2)'],['Pressed','state-pressed overlay'],['Selected','accent-soft fill + on-accent-soft icon'],['Disabled','disabled-ink icon']])),
    sec('c-fab','New-note button (FAB)','This is the one-tap way to start writing. It is extended at the top of the list and collapses to an icon once the list scrolls.',
      `<div class="panel"><div class="spec-table">${specRow('Extended','',['enabled','pressed','focused'].map(s=>spec(s,fab({state:s==='enabled'?null:s}))))}${specRow('Collapsed','on scroll',['enabled','pressed'].map(s=>spec(s,fab({collapsed:true,state:s==='enabled'?null:s}))))}</div></div>`+
      specs([['Size','56 high · collapsed 56 × 56'],['Radius','r-lg 18'],['Fill','accent → accent-pressed + 97% scale'],['Elevation','e-3 (accent glow)'],['Position','16 from right, 30 above home indicator; moves up above a snackbar']])),
    sec('c-segmented','Mode switch (segmented control)','This switches a note between Edit and Preview. The note remembers its last mode<span class="proposal">proposal</span>.',
      `<div class="panel"><div class="spec-table">${specRow('States','',[spec('Edit selected',segmented('edit')),spec('Preview selected',segmented('preview')),spec('Pressed (other option)',segmented('preview',{pressed:'edit'})),spec('Focused',segmented('edit',{state:'focused'}))])}</div></div>`+
      specs([['Track','surface-2 · r-md 14 · 3 padding'],['Option','34 high · r-sm 10 · icon 16 + label-m'],['Selected','surface-raised + e-1, ink text'],['Unselected','ink-2 text; pressed → state-pressed']])),
    sec('c-search','Search field','On the notes list it\'s an entry point that opens Search. On the Search screen it\'s the live, auto-focused input.',
      `<div class="panel"><div class="spec-table">${specRow('Entry','notes list',[spec('enabled',searchField({entry:true}),'spec--w'),spec('pressed',searchField({entry:true,state:'pressed'}),'spec--w')])}${specRow('Input','search screen',[spec('focused · empty',searchField({state:'focused'}),'spec--w'),spec('focused · typing',searchField({state:'focused',value:'trip'}),'spec--w'),spec('filled · keyboard closed',searchField({value:'trip'}),'spec--w')])}</div></div>`+
      specs([['Height','46 · r-md 14'],['Fill','surface + e-1'],['Focused','1.5 px accent border, accent caret'],['Text','body-l (16 sp avoids iOS zoom); placeholder ink-3'],['Clear','small icon button, visible once text is entered']])),
    sec('c-title','Title field','The title is edited in place at the top of a note. A note with no title is listed as “Untitled”.',
      `<div class="panel"><div class="spec-table">${specRow('States','',[spec('placeholder',titleField({}),'spec--w'),spec('focused · empty',titleField({focused:true}),'spec--w'),spec('filled',titleField({value:'Trip to Lisbon'}),'spec--w'),spec('focused · filled',titleField({value:'Trip to Lisbon',focused:true}),'spec--w')])}</div></div>`+
      specs([['Type','title-l · ink · placeholder ink-3'],['Behaviour','No border or fill; wraps to multiple lines'],['While focused','Formatting toolbar is disabled']])),
    sec('c-chips','Section headers & chips','These are small labels for structure and status.',
      `<div class="panel"><div class="spec-table">${specRow('Section header','',[spec('plain',`<div style="width:240px;margin:0 -20px">${sectionHeader('Pinned')}</div>`),spec('with count',`<div style="width:240px;margin:0 -20px">${sectionHeader('Title matches',2)}</div>`)])}${specRow('Chips','',[spec('time',chip('3h')),spec('pinned',chip('Pinned',{variant:'accent',ic:'pin'})),spec('count',chip('4',{variant:'count'})),spec('autosave',`<span class="t-body-s" style="display:inline-flex;gap:4px;align-items:center;color:var(--c-ink-2)"><svg class="ic" style="width:14px;height:14px;stroke-width:2.4;color:var(--c-accent)" viewBox="0 0 24 24">${ICONS.check}</svg>Saved</span>`)])}</div></div>`+
      specs([['Chip','22 high · r-full · label-s'],['Time chip','surface-2 / ink-2'],['Pinned chip','accent-soft / on-accent-soft'],['Section header','label-m · ink-2 · 20 gutter']])),
    sec('c-notecard','Note card','This is the list entry: title, a two-line plain-text preview with Markdown syntax stripped, and the time since the last edit.',
      `<div class="panel"><div class="spec-table">${specRow('States','',[spec('enabled',noteCard(lisbon),'spec--w'),spec('pressed',noteCard(lisbon,{state:'pressed'}),'spec--w'),spec('focused',noteCard(lisbon,{state:'focused'}),'spec--w')])}${specRow('Content','edge cases',[spec('long title truncates',noteCard({...lisbon,title:'Reading notes: Deep Work by Cal Newport, chapters 1–4'}),'spec--w'),spec('untitled · no text',noteCard({id:'x',title:'',body:'',t:Date.now()}),'spec--w'),spec('just imported',noteCard({...IMPORTED()}),'spec--w')])}</div></div>`+
      specs([['Size','full width · padding 13/16 · gap 8 between cards'],['Radius / fill','r-lg 18 · surface · e-1'],['Title','title-s · 1 line, ellipsis'],['Preview','body-s · ink-2 · 2 lines; list items joined with “ · ”'],['Pressed','state-pressed overlay'],['Empty','“Untitled” / “No text yet” in ink-3']])),
    sec('c-pincard','Pinned card','Pinned notes sit on a horizontal shelf above the list. The tints cycle amber → mint → sky.',
      `<div class="panel"><div class="spec-table">${specRow('Tints','',[spec('amber',pinCard(welcome,0)),spec('mint',pinCard(n[1],1)),spec('sky',pinCard({...lisbon,pinned:true},2))])}${specRow('States','',[spec('pressed',pinCard(welcome,0,{state:'pressed'})),spec('focused',pinCard(welcome,0,{state:'focused'}))])}</div></div>`+
      specs([['Size','150 wide · min 128 high · r-xl 22'],['Content','pin 16 (55%) · title-s 2 lines · body-s 2 lines · label-s time'],['Order','pinned notes by last edited'],['Shelf','scrolls sideways · 16 gutter · 10 gap']])),
    sec('c-result','Search result','This is a note card with the match highlighted in the title and in a snippet centred on the first match.',
      `<div class="panel"><div class="spec-table">${specRow('Variants','',[spec('title match',resultItem(lisbon,'trip'),'spec--w'),spec('text match',resultItem(n[5],'trip'),'spec--w'),spec('pressed',resultItem(lisbon,'trip',{state:'pressed'}),'spec--w')])}</div></div>`+
      specs([['Highlight','highlight / on-highlight · r-xs'],['Snippet','body-s · 2 lines · starts ~26 chars before the match with “…”'],['Grouping','“Title matches” above “Text matches”, each by last edited']])),
    sec('c-checkbox','Checkbox','The checkbox shows up in checklists in preview mode, and you can tick it in place. Ticking saves the note like any other edit.',
      `<div class="panel"><div class="spec-table">${specRow('States','',[spec('unchecked',checkbox({})),spec('checked',checkbox({checked:true})),spec('pressed',checkbox({state:'pressed'})),spec('pressed · checked',checkbox({checked:true,state:'pressed'})),spec('focused',checkbox({state:'focused'})),spec('disabled',checkbox({state:'disabled'})),spec('disabled · checked',checkbox({checked:true,state:'disabled'}))])}${specRow('Checklist row','',[spec('in a group',`<div class="md" style="width:300px">${renderMd('- [x] Buy coffee filters\n- [ ] Renew passport')}</div>`)])}</div></div>`+
      specs([['Size','24 visual · 44 touch target'],['Unchecked','2 px ink-2 ring'],['Checked','accent fill + on-accent tick (stroke 3.2)'],['Pressed','state-pressed halo, 44 diameter'],['Done text','ink-2 + strikethrough in ink-3']])),
    sec('c-toolbar','Formatting toolbar','The toolbar sits above the keyboard in Edit mode. Each button inserts the same Markdown you could type yourself, and it wraps the selection where that makes sense.',
      `<div class="panel"><div class="spec-table">${specRow('Toolbar','',[spec('default',toolbar(),'spec--ww'),spec('selection is bold',toolbar({active:['b']}),'spec--ww'),spec('button pressed',toolbar({pressed:'chk'}),'spec--ww'),spec('disabled (title focused)',toolbar({disabled:true}),'spec--ww')])}
      ${specRow('Inserts','',[`<div class="t-body-s" style="color:var(--c-ink-2);line-height:2">${[['heading','## '],['bold','**sel**'],['italic','*sel*'],['list-bullet','- '],['list-ordered','1. '],['checklist','- [ ] '],['quote','> '],['code','`sel` or ``` block'],['link','[sel](https://)']].map(([i,s])=>`<span style="display:inline-flex;align-items:center;gap:6px;margin-right:16px"><svg class="ic" style="width:16px;height:16px" viewBox="0 0 24 24">${ICONS[i]}</svg><code class="tok">${esc(s)}</code></span>`).join('')}</div>`])}</div></div>`+
      specs([['Container','surface · r-xl 22 · e-2 · 5 padding · 8 margin'],['Button','36 · r-sm 10 · icon 20'],['Active','accent-soft / on-accent-soft (the selection already has this format)'],['Pressed','state-pressed'],['Disabled','disabled-ink, used while the title has focus']])),
    sec('c-bars','Top app bars','There are four bars: the large list title, the compact bar that appears on scroll, the note bar and the search bar.',
      `<div class="panel"><div class="spec-table">${specRow('Notes list','',[spec('large',`<div style="width:340px"><div class="appbar">${iconBtn('import')}</div><div class="t-display list__title" style="padding-bottom:0">Notes</div></div>`),spec('compact (scrolled)',`<div style="width:340px"><div class="appbar" style="padding-left:20px;border-bottom:1px solid var(--c-outline)"><span class="t-title-s">Notes</span><div class="appbar__actions">${iconBtn('search')}${iconBtn('import')}</div></div></div>`)])}
      ${specRow('Note','',[spec('edit',`<div class="topbar" style="width:340px">${iconBtn('back')}${segmented('edit')}${iconBtn('more')}</div>`),spec('menu open',`<div class="topbar" style="width:340px">${iconBtn('back')}${segmented('preview')}${iconBtn('more',{state:'selected'})}</div>`)])}
      ${specRow('Search','',[spec('focused',`<div class="topbar topbar--search" style="width:340px;padding:0">${iconBtn('back')}${searchField({state:'focused',value:'trip'})}</div>`)])}</div></div>`+
      specs([['Height','52–54 + status bar'],['Large title','display · 20 gutter'],['Compact','title-s · bg fill + outline bottom border, fades in after 60 px'],['Back','chevron icon on both platforms; Android system back and iOS edge swipe behave the same']])),
    sec('c-menu','Overflow menu',"These are a note's actions: pin or unpin, export, delete. Delete is set apart from the others and coloured as destructive.",
      `<div class="panel"><div class="spec-table">${specRow('Variants','',[spec('pinned note',menu(welcome)),spec('unpinned note',menu(lisbon)),spec('item pressed',menu(lisbon,{pressed:'export'})),spec('danger pressed',menu(lisbon,{pressed:'delete'}))])}</div></div>`+
      specs([['Container','surface · 1 px outline · r-lg 18 · e-2 · min 224 wide'],['Item','46 high · r-sm 10 · icon 20 ink-2 · label-l'],['Danger','danger text + icon'],['Anchor','below the overflow button, right-aligned']])),
    sec('c-dialog','Dialog','The only dialog is delete confirmation, and it names the note being deleted.',
      `<div class="panel"><div class="spec-table">${specRow('States','',[spec('default',`<div style="width:312px">${dialog(lisbon)}</div>`),spec('delete pressed',`<div style="width:312px">${dialog(lisbon,{pressed:'delete'})}</div>`)])}</div></div>`+
      specs([['Container','surface · r-2xl 28 · e-4 · max 312 wide · padding 24/20/16'],['Icon','44 tile · danger-soft / danger'],['Title','title-m, note title in quotes'],['Actions','Cancel (text) · Delete (danger), right-aligned'],['Scrim','scrim token; tapping it cancels']])),
    sec('c-snackbar','Snackbar','This reports a failed import without blocking the user. It dismisses itself after 4 s<span class="proposal">proposal</span>.',
      `<div class="panel"><div class="spec-table">${specRow('States','',[spec('import error',`<div style="width:336px">${snackbar({text:'Couldn’t import “notes.pdf”. Only .md files are supported.',action:'Try again'})}</div>`),spec('action pressed',`<div style="width:336px">${snackbar({text:'Couldn’t import “notes.pdf”. Only .md files are supported.',action:'Try again',pressed:true})}</div>`)])}</div></div>`+
      specs([['Container','inverse · r-md 14 · e-2 · 12 side margin'],['Icon','alert 20 · inverse-danger'],['Text','body-m · on-inverse'],['Action','label-m · inverse-accent · reopens the file picker']])),
    sec('c-empty','Empty states','Every empty screen explains what to do next.',
      `<div class="panel"><div class="spec-table">${specRow('Variants','',[spec('no notes',`<div style="width:320px">${emptyState('notes')}</div>`),spec('search: start typing',`<div style="width:320px">${emptyState('search')}</div>`),spec('search: no results',`<div style="width:320px">${emptyState('none',{q:'kiwi'})}</div>`),spec('empty preview',`<div style="width:320px">${emptyState('preview')}</div>`)])}</div></div>`+
      specs([['Illustration','160 × 120, built only from tokens so it adapts to dark mode'],['Title','title-m'],['Body','body-m · ink-2 · max ~260 wide'],['Action','optional tonal small button']])),
    sec('c-markdown','Markdown nodes','This is how each Markdown node renders in Preview. Edit mode shows the raw text in JetBrains Mono with the syntax characters dimmed.',
      `<div class="panel"><div class="spec-table">
      ${specRow('Headings','H1 · H2 · H3',[spec('',`<div style="width:320px">${renderMd('# Heading one\n## Heading two\n### Heading three')}</div>`)])}
      ${specRow('Inline','',[spec('',`<div style="width:320px">${renderMd('Plain text with **bold**, *italic*, `inline code` and a [web link](https://commonmark.org).')}</div>`)])}
      ${specRow('Lists','bulleted · numbered',[spec('',`<div style="width:300px">${renderMd('- Oat milk\n- Fruit\n  - Apples\n  - Lemons\n- Coffee beans')}</div>`),spec('',`<div style="width:300px">${renderMd('1. Preheat the oven\n2. Whisk the eggs\n3. Bake for 20 minutes')}</div>`)])}
      ${specRow('Checklist','',[spec('',`<div style="width:320px">${renderMd('- [x] Renew passport\n- [ ] Call the landlord\n- [ ] Book dentist')}</div>`)])}
      ${specRow('Quote','',[spec('',`<div style="width:320px">${renderMd('> Formatting lives in the text, not in menus.')}</div>`)])}
      ${specRow('Code block','copy chip',[spec('',`<div style="width:320px">${renderMd('```kotlin\nval notes = repo.observeAll()\n    .map { it.sortedBy(Note::pinned) }\n```')}</div>`)])}
      ${specRow('Edit mode','raw text',[spec('',`<pre class="raw t-mono-m" style="width:320px">${rawHL('## Try it\n- [x] Open this **note**\n> Use `#` for [headings](https://x.y)')}</pre>`)])}
      </div></div>`+
      specs([['Paragraph','body-l · 8 vertical margin'],['H1 / H2 / H3','headline / title-m / title-s in accent'],['Bullets','6 px accent dot; nested level is a ring'],['Numbers','22 px accent-soft badge'],['Checklist','grouped on a surface card with outline dividers'],['Quote','accent-soft fill, 4 px accent bar'],['Inline code','mono 13 · accent-soft · r-xs'],['Link','accent, bold, soft underline; opens in the browser'],['Code block','code-bg in both themes · mono-s · scrolls sideways'],['Copy chip','<span class="proposal">proposal</span>, not in spec']])),
  ];
  return blocks.join('');
}

function viewSystem(){
  return `<section id="overview"><div class="eyebrow">Marky · Design system</div><h1 class="page-h">Soft, friendly, Markdown-first</h1>
    <p class="lede">The design language for <b>Marky</b>, a local-first Markdown notes app for <b>iOS and Android phones</b>, built once in Compose Multiplatform. Everything below is reusable: tokens first, then components with every state. The feature pages put them together into real screens, and each has a clickable prototype.</p>
    <div class="hero-grid">
      <a class="hero-card" href="#colors">${icon('palette')}<b>Foundations</b><span>Colours with light and dark hex values, two type families with their weights, spacing, radius, elevation, icons.</span></a>
      <a class="hero-card" href="#c-buttons">${icon('grid')}<b>Components</b><span>18 components with enabled, pressed, focused, selected and disabled states.</span></a>
      <a class="hero-card" href="#/list">${icon('layers')}<b>Notes list</b><span>Home screen with pinned shelf, import, empty state and snackbar.</span></a>
      <a class="hero-card" href="#/note">${icon('file')}<b>Note</b><span>Preview and edit, formatting toolbar, menu, delete dialog.</span></a>
      <a class="hero-card" href="#/search">${icon('search')}<b>Search</b><span>Live results with highlighted matches and empty states.</span></a>
    </div></section>
    <div class="doc-group"><div class="eyebrow">Foundations</div>${docColors()}${docType()}${docLayout()}${docIcons()}</div>
    <div class="doc-group"><div class="eyebrow">Components</div>${docComponents()}</div>`;
}

/* =====================================================================
   FEATURES
   ===================================================================== */
const withNotes = f => { const n=freshNotes(); return f(n); };
const FEATURES = {
  list:{title:'Notes list',lede:'This is the home screen, where people land and pick what to work on. Pinned notes stay on top, and everything else is sorted by last edit. Search, import and the new-note button are one tap away.',
    points:['Pinned notes on a tinted shelf, then all other notes by last edited','Each entry shows the title, a text preview and the time since the last edit','The New note button opens an empty note ready for typing; it collapses on scroll','Import (icon only) picks a single .md file; the user stays on the list','An import error shows a snackbar; an empty list explains what to do'],
    hint:'Tap a note, the search field, <b>New note</b> or <b>import</b>. The first import succeeds and the second fails, so you can see both outcomes. Scroll the list to collapse the header.',
    start:()=>{P.screen='list';},
    states:()=>withNotes(n=>[
      ['Default','Pinned shelf, then recent notes.',listScreen({notes:n})],
      ['Scrolled','Compact bar with search; the FAB collapses to an icon.',listScreen({notes:n,compact:true})],
      ['Pressed card','Feedback while a note is being opened.',listScreen({notes:n,pressedId:'lisbon'})],
      ['No pinned notes','Section labels disappear.',listScreen({notes:n.map(x=>({...x,pinned:false}))})],
      ['After import','The imported note tops the unpinned list.',listScreen({notes:[...n,IMPORTED()]})],
      ['Import failed','Snackbar; the FAB moves up to make room.',listScreen({notes:n,snack:{text:'Couldn’t import “notes.pdf”. Only .md files are supported.',action:'Try again'}})],
      ['Empty: no notes','Explains the next step; the search field is hidden.',listScreen({notes:[]})],
      ['Dark theme','Follows the system setting.',listScreen({notes:n}),'dark'],
      ['Dark · empty','',listScreen({notes:[]}),'dark'],
    ])},
  note:{title:'Note: preview & edit',lede:'This is where people read and write. Preview renders the Markdown, and checklists can be ticked in place. Edit shows the raw text with a formatting toolbar above the keyboard. Everything saves automatically.',
    points:['The title is edited in place; a note with no title is listed as “Untitled”','Edit mode: raw Markdown with dimmed syntax, toolbar above the keyboard','Preview mode: formatted text, tickable checklists, links open in the browser','The segmented control switches modes','Actions: pin or unpin, export as .md, delete (with confirmation)'],
    hint:'Switch modes, tick boxes, type in Edit and use the toolbar (it wraps your selection). Open <b>⋮</b> to pin, export a real .md file or delete. An empty new note is discarded when you go back.',
    start:()=>{P.screen='note';P.id=P.id&&NP.find(x=>x.id===P.id)?P.id:'welcome';P.mode='preview';},
    states:()=>withNotes(n=>{const w=n[0], l=n[2], blank={id:'new',title:'',body:'',pinned:false,t:Date.now()}; return [
      ['Preview','Rendered Markdown with tickable checklist.',noteScreen({note:w,mode:'preview'})],
      ['Preview · scrolled','Lists, quote and code block.',noteScreen({note:w,mode:'preview',scroll:330})],
      ['Edit · typing','Raw Markdown, dimmed syntax, toolbar on the keyboard.',noteScreen({note:w,mode:'edit',kb:true,caret:{line:3}})],
      ['Edit · selection','The selection is already bold, so B is active.',noteScreen({note:w,mode:'edit',kb:true,sel:{line:0,text:'Markdown'},active:['b']})],
      ['Edit · title focused','The toolbar is disabled while editing the title.',noteScreen({note:l,mode:'edit',kb:true,titleFocus:true})],
      ['New note','Opens in Edit with the caret in the body.',noteScreen({note:blank,mode:'edit',kb:true})],
      ['Empty preview','Nothing to render yet.',noteScreen({note:blank,mode:'preview'})],
      ['Overflow menu','Unpin, export, delete.',noteScreen({note:w,mode:'preview',menu:true})],
      ['Delete confirmation','Names the note being deleted.',noteScreen({note:l,mode:'preview',dialog:true})],
      ['Dark · preview','',noteScreen({note:w,mode:'preview'}),'dark'],
      ['Dark · edit','',noteScreen({note:w,mode:'edit',kb:true,caret:{line:3}}),'dark'],
      ['Dark · dialog','',noteScreen({note:l,mode:'preview',dialog:true}),'dark'],
    ];})},
  search:{title:'Search',lede:'Search finds a note fast. It looks through every title and all note text. Title matches rank above text matches, and highlighted snippets help people pick the right result without opening several notes.',
    points:['The search field is focused when the screen opens','Results show the title and a snippet with matches highlighted','Title matches first, then text matches, each sorted by last edited','Empty states for “start typing” and “no results”'],
    hint:'Type anything, for example <b>trip</b>, <b>list</b> or <b>kiwi</b>. Tap a result to open the note, then go back.',
    start:()=>{P.screen='search';},
    states:()=>withNotes(n=>[
      ['Start','Focused field, keyboard up, hint.',searchScreen({notes:n,q:'',kb:true})],
      ['Typing','Title and text matches, highlighted.',searchScreen({notes:n,q:'trip',kb:true})],
      ['Results · keyboard closed','More results visible.',searchScreen({notes:n,q:'list'})],
      ['No results','Suggests checking the spelling.',searchScreen({notes:n,q:'kiwi',kb:true})],
      ['Dark · typing','',searchScreen({notes:n,q:'trip',kb:true}),'dark'],
      ['Dark · no results','',searchScreen({notes:n,q:'kiwi'}),'dark'],
    ])},
};
function viewFeature(key){
  const f=FEATURES[key];
  return `<div class="eyebrow">Feature</div><h1 class="page-h">${f.title}</h1><p class="lede">${f.lede}</p>
    <ul class="spec-points">${f.points.map(p=>`<li>${p}</li>`).join('')}</ul>
    <div class="feature">
      <div class="proto-col"><div class="cap">Live prototype <span>interactive</span></div>${phone('',null,'proto')}<p class="proto-hint">${f.hint}</p>${button('Reset prototype',{variant:'text',size:'sm',act:'reset'})}</div>
      <div><h2 class="states-h">Screens & states</h2><p class="states-sub">Every state this feature can be in, built only from design-system components.</p>
        <div class="states">${f.states().map(([c,d,h,th])=>`<figure class="state"><div class="state__phone">${phone(h,th)}</div><figcaption><b>${c}${th==='dark'?'':''}</b>${d}</figcaption></figure>`).join('')}</div></div>
    </div>`;
}

/* =====================================================================
   PROTOTYPE
   ===================================================================== */
let NP = freshNotes();
const P = {screen:'list',id:null,mode:'preview',q:'',menu:false,dialog:false,snack:null,imports:0};
let snackTimer;
function protoHTML(){
  const note=NP.find(n=>n.id===P.id);
  if(P.screen==='note' && note) return noteScreen({note,mode:P.mode,menu:P.menu,dialog:P.dialog,proto:true});
  if(P.screen==='search') return searchScreen({notes:NP,q:P.q,proto:true});
  return listScreen({notes:NP,snack:P.snack});
}
function protoRender(){
  const host=document.querySelector('#proto .host'); if(!host) return;
  const ae=document.activeElement, key=ae&&host.contains(ae)&&ae.dataset.input, sel=key?[ae.selectionStart,ae.selectionEnd]:null;
  const b0=host.querySelector('.scr__body'), sTop=b0?b0.scrollTop:0, same=host.dataset.screen===P.screen+P.id+P.mode;
  host.innerHTML=protoHTML(); host.dataset.screen=P.screen+P.id+P.mode;
  const b=host.querySelector('.scr__body'); if(b&&same) b.scrollTop=sTop;
  if(b&&b.hasAttribute('data-scrollwatch')){ const scr=host.querySelector('.scr'); const f=()=>scr.classList.toggle('is-scrolled',b.scrollTop>60); f(); b.addEventListener('scroll',f,{passive:true}); }
  if(key){ const el=host.querySelector(`[data-input="${key}"]`); if(el){ el.focus({preventScroll:true}); try{el.setSelectionRange(sel[0],sel[1]);}catch(e){} } }
}
function protoFocus(sel){ const el=document.querySelector('#proto '+sel); if(el){ el.focus({preventScroll:true}); if(el.setSelectionRange){const l=el.value.length; el.setSelectionRange(l,l);} } }
function showSnack(s){ P.snack=s; clearTimeout(snackTimer); snackTimer=setTimeout(()=>{P.snack=null; if(P.screen==='list') protoRender();},4000); }
function currentNote(){ return NP.find(n=>n.id===P.id); }
function leaveNote(){ const n=currentNote(); if(n && !n.title.trim() && !n.body.trim()) NP=NP.filter(x=>x!==n); }

document.addEventListener('click',e=>{
  if(e.target.closest('[data-act="reset"]')){ NP=freshNotes(); Object.assign(P,{id:null,mode:'preview',q:'',menu:false,dialog:false,snack:null,imports:0}); const f=FEATURES[route().feature]; f&&f.start(); protoRender(); return; }
  const proto=e.target.closest('#proto'); if(!proto) return;
  const a=e.target.closest('[data-act]');
  if(P.menu && !e.target.closest('.menu') && !(a&&a.dataset.act==='menu')){ P.menu=false; if(!a){protoRender();return;} }
  if(!a) return;
  if(a.classList.contains('scrim') && e.target!==a) return;   // clicks inside dialog
  const n=currentNote(), act=a.dataset.act;
  switch(act){
    case 'open': P.screen='note'; P.id=a.dataset.id; P.mode='preview'; P.menu=false; break;
    case 'back': if(P.screen==='note') leaveNote(); P.screen='list'; P.menu=false; P.dialog=false; break;
    case 'search': P.screen='search'; P.q=''; protoRender(); protoFocus('[data-input="q"]'); return;
    case 'clear': P.q=''; protoRender(); protoFocus('[data-input="q"]'); return;
    case 'new': { const nn={id:'n'+Date.now(),title:'',body:'',pinned:false,t:Date.now()}; NP.push(nn); P.screen='note'; P.id=nn.id; P.mode='edit'; protoRender(); protoFocus('[data-input="body"]'); return; }
    case 'import': P.imports++; if(P.imports%2){ NP.push(IMPORTED()); P.snack=null; } else showSnack({text:'Couldn’t import “notes.pdf”. Only .md files are supported.',action:'Try again'}); break;
    case 'snack-action': P.snack=null; clearTimeout(snackTimer); break;
    case 'mode': P.mode=a.dataset.mode||'edit'; P.menu=false; if(P.mode==='edit'){protoRender();protoFocus('[data-input="body"]');return;} break;
    case 'menu': P.menu=!P.menu; break;
    case 'pin': if(n){n.pinned=!n.pinned;} P.menu=false; break;
    case 'export': if(n){ const blob=new Blob([n.body],{type:'text/markdown'}); const u=URL.createObjectURL(blob); const l=document.createElement('a'); l.href=u; l.download=(n.title||'Untitled')+'.md'; l.click(); setTimeout(()=>URL.revokeObjectURL(u),1000);} P.menu=false; break;
    case 'delete': P.dialog=true; P.menu=false; break;
    case 'cancel': P.dialog=false; break;
    case 'confirm-delete': NP=NP.filter(x=>x!==n); P.dialog=false; P.screen='list'; break;
    case 'tick': if(n){ const L=n.body.split('\n'), i=+a.dataset.line; L[i]=L[i].replace(/\[( |x|X)\]/,m=>m==='[ ]'?'[x]':'[ ]'); n.body=L.join('\n'); n.t=Date.now(); } break;
    case 'copy': { const pre=a.closest('.md-code').querySelector('pre'); navigator.clipboard&&navigator.clipboard.writeText(pre.textContent).catch(()=>{}); a.textContent='Copied'; setTimeout(()=>{a.textContent='Copy';},1200); return; }
    default: return;
  }
  protoRender();
});
document.addEventListener('input',e=>{
  if(!e.target.closest('#proto')) return;
  const k=e.target.dataset.input, n=currentNote();
  if(k==='q'){ P.q=e.target.value; protoRender(); }
  else if(k==='title'&&n){ n.title=e.target.value; n.t=Date.now(); }
  else if(k==='body'&&n){ n.body=e.target.value; n.t=Date.now(); const pre=e.target.parentElement.querySelector('.editor__hl'); pre.innerHTML=rawHL(n.body)+'\n'; }
});
document.addEventListener('focusin',e=>{
  if(!e.target.closest('#proto')) return; const tb=document.querySelector('#proto .tbar'); if(!tb) return;
  if(e.target.dataset.input==='title') tb.classList.add('is-disabled'); else if(e.target.dataset.input==='body') tb.classList.remove('is-disabled');
});
document.addEventListener('mousedown',e=>{ if(e.target.closest('#proto [data-fmt]')) e.preventDefault(); });
document.addEventListener('click',e=>{ const b=e.target.closest('#proto [data-fmt]'); if(b) applyFmt(b.dataset.fmt); });
function applyFmt(kind){
  const ta=document.querySelector('#proto [data-input="body"]'); if(!ta) return;
  let v=ta.value,s=ta.selectionStart,e=ta.selectionEnd; const sel=v.slice(s,e);
  const wrap=(a,b=a,ph='text')=>{const inner=sel||ph; v=v.slice(0,s)+a+inner+b+v.slice(e); s+=a.length; e=s+inner.length;};
  const prefix=p=>{ const ls=v.lastIndexOf('\n',s-1)+1; let le=v.indexOf('\n',e); if(le<0) le=v.length; const blk=v.slice(ls,le).split('\n').map((l,i)=>(typeof p==='function'?p(i):p)+l).join('\n'); v=v.slice(0,ls)+blk+v.slice(le); s=ls+blk.length; e=s; };
  switch(kind){
    case 'b': wrap('**'); break; case 'i': wrap('*'); break;
    case 'h': prefix('## '); break; case 'ul': prefix('- '); break; case 'ol': prefix(i=>`${i+1}. `); break;
    case 'chk': prefix('- [ ] '); break; case 'quote': prefix('> '); break;
    case 'code': (!sel||sel.includes('\n')) ? wrap('```\n','\n```','code') : wrap('`'); break;
    case 'link': { const t=sel||'link'; v=v.slice(0,s)+`[${t}](https://)`+v.slice(e); s=s+t.length+3; e=s+8; break; }
  }
  ta.value=v; ta.focus(); ta.setSelectionRange(s,e); ta.dispatchEvent(new Event('input',{bubbles:true}));
}

/* =====================================================================
   NAV + ROUTER + THEME
   ===================================================================== */
const NAV=[
  ['Start',[['overview','Overview','layers']]],
  ['Foundations',[['colors','Colors','palette'],['typography','Typography','type'],['shape','Spacing & shape','grid'],['icons','Icons','pin']]],
  ['Components',[['c-buttons','Buttons'],['c-iconbuttons','Icon buttons'],['c-fab','New-note button'],['c-segmented','Mode switch'],['c-search','Search field'],['c-title','Title field'],['c-chips','Headers & chips'],['c-notecard','Note card'],['c-pincard','Pinned card'],['c-result','Search result'],['c-checkbox','Checkbox'],['c-toolbar','Formatting toolbar'],['c-bars','Top app bars'],['c-menu','Overflow menu'],['c-dialog','Dialog'],['c-snackbar','Snackbar'],['c-empty','Empty states'],['c-markdown','Markdown nodes']]],
  ['Features',[['/list','Notes list','layers'],['/note','Note: preview & edit','file'],['/search','Search','search']]],
];
document.getElementById('nav').innerHTML=NAV.map(([g,items])=>`<div class="nav__group"><div class="nav__h">${g}</div>${items.map(([h,l,ic])=>`<a class="nav__a" href="#${h}" data-h="${h}">${ic?icon(ic):''}${l}</a>`).join('')}</div>`).join('');

function route(){ const h=decodeURIComponent(location.hash.slice(1)); return h.startsWith('/')?{feature:h.slice(1)}:{anchor:h||'overview'}; }
let current=null;
function render(){
  const r=route(), main=document.getElementById('main');
  if(r.feature && FEATURES[r.feature]){
    if(current!==r.feature){ main.innerHTML=viewFeature(r.feature); current=r.feature; FEATURES[r.feature].start(); P.menu=false; P.dialog=false; protoRender(); applyScroll(); window.scrollTo(0,0); }
  } else {
    if(current!=='system'){ main.innerHTML=viewSystem(); current='system'; }
    const el=document.getElementById(r.anchor); if(el) el.scrollIntoView({block:'start'});
  }
  document.querySelectorAll('.nav__a').forEach(a=>a.classList.toggle('is-on', r.feature?a.dataset.h==='/'+r.feature:a.dataset.h===r.anchor));
}
function applyScroll(){ document.querySelectorAll('.state [data-scroll]').forEach(el=>{el.scrollTop=+el.dataset.scroll;}); }
window.addEventListener('hashchange',render);
render();
// fonts can shift layout — re-apply static scroll offsets once they load
document.fonts && document.fonts.ready.then(applyScroll);

const root=document.documentElement;
function setTheme(t){ if(t==='system') root.removeAttribute('data-theme'); else root.setAttribute('data-theme',t); document.querySelectorAll('[data-theme-set]').forEach(b=>b.classList.toggle('is-on',b.dataset.themeSet===t)); try{localStorage.setItem('marky-theme',t);}catch(e){} }
document.querySelectorAll('[data-theme-set]').forEach(b=>b.addEventListener('click',()=>setTheme(b.dataset.themeSet)));
let saved='system'; try{saved=localStorage.getItem('marky-theme')||'system';}catch(e){} setTheme(saved);
