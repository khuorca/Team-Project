import {state as db,esc,date,link,sideName,labels,heading,panel,list,field,body,select,form,back,login,mine,admin,publicDebates,prediction,debate,comments,total,score,popular,ballot,debateCard,predCard,art,compact,bars} from './ui.js'

import {revealCards} from './motion.js'
import {url} from './paths.js'

export function home() {
    document.querySelector('#featuredPredictions').innerHTML=list(popular(db.predictions,total).slice(0,3),predCard)
    document.querySelector('#featuredDebates').innerHTML=list(popular(publicDebates(),score).slice(0,3),compact)
}

const filters={explore:{},debates:{}}
const decade=p=>p.target_year>=2050?'2050년대 이후':Math.floor(p.target_year/10)*10+'년대'
export function browse(isPred) {
    const f=filters[isPred?'explore':'debates']
    const chips=(key,name,options)=>`<div class="filter-group"><div class="filter-label">${name}</div><div class="filter-chips">${['',...new Set(options)].map(v=>`<button class="chip ${(f[key]||'')===v?'active':''}" data-key="${key}" data-value="${esc(v)}">${esc(v||'전체')}</button>`).join('')}</div></div>`
    const items=publicDebates()
    const stats=`<div class="stats-row">${[['전체 토론',items.length],['진행 중',items.filter(d=>d.state==='open').length],['전체 댓글',db.remarks.length]].map(([name,n])=>`<div class="stat-box">${name}<strong>${n}</strong></div>`).join('')}</div>`
    return `<section class="explore-hero"><h1>${isPred?'책 속 미래 예측을 탐험해보세요':'전체 토론장'}</h1>
        <p>《앞으로 100년》이 예측한 미래를 탐색하고, 현실과 비교하며 토론에 참여해보세요.</p>
        <form id="search" class="search-bar"><input type="search" aria-label="검색어" placeholder="제목이나 내용을 검색하세요" value="${esc(f.q)}"><button>검색</button></form>${isPred?'':link('request','+ 토론 등록','h-pre')}</section>${isPred?'':stats}
        <div class="explore-layout"><aside class="filter-box"><h2>필터</h2>
        ${chips('cat','분야별',db.predictions.map(p=>p.category))}
        ${isPred?chips('year','연도별',db.predictions.map(decade).sort()):chips('phase','진행 상태',['진행 중','종료'])}<button type="button" class="reset">필터 초기화</button></aside>
        <section class="explore-results"><div class="toolbar"><span id="count"></span>
        <select id="sort" class="sort-select" aria-label="정렬 기준"><option>인기순</option><option ${f.latest?'selected':''}>최신순</option></select>
        ${isPred?'<button class="toggle" aria-pressed="false">목록 보기</button>':''}</div><div id="results" class="${isPred?'cards':'debate-list'}"></div></section></div>`
}
export function bindBrowse(isPred) {
    const f=filters[isPred?'explore':'debates']
    function update(animate=true){
        const rows=(isPred?db.predictions:publicDebates()).filter(r=>{
            const p=isPred?r:prediction(r.pid)
            return (!f.cat||p.category===f.cat) && (!f.year||decade(p)===f.year)
                && (!f.phase||(r.state==='open'?'진행 중':'종료')===f.phase)
                && [r.title,r.body,p.title,p.category].join(' ').toLowerCase().includes((f.q||'').trim().toLowerCase())
        })
        document.querySelector('#count').textContent=`총 ${rows.length}개`
        document.querySelector('#results').innerHTML=list(f.latest?rows:popular(rows,isPred?total:score),isPred?predCard:debateCard,'검색 조건에 맞는 결과가 없습니다.')
        if(animate) revealCards(document.querySelector('#results'))
    }
    document.querySelector('#search').onsubmit=e=>{e.preventDefault();update()}
    document.querySelector('#search input').oninput=e=>{f.q=e.target.value;update(false)}
    document.querySelector('#sort').onchange=e=>{f.latest=e.target.selectedIndex===1;update()}
    document.querySelector('.reset').onclick=()=>{
        filters[isPred?'explore':'debates']={}
        document.querySelector('#view').innerHTML=browse(isPred)
        bindBrowse(isPred)
    }
    if(isPred) document.querySelector('.toggle').onclick=({currentTarget:btn})=>{
        const on=document.querySelector('#results').classList.toggle('single')
        btn.setAttribute('aria-pressed',on)
        btn.textContent=on?'카드 보기':'목록 보기'
        revealCards(document.querySelector('#results'))
    }
    document.querySelectorAll('.chip').forEach(btn=>btn.onclick=()=>{
        f[btn.dataset.key]=btn.dataset.value
        for(const b of btn.parentElement.children) b.classList.toggle('active',b===btn)
        update()
    })
    update()
}

export function detail(id) {
    const p=prediction(id)
    if(!p) return
    const related=publicDebates().filter(d=>d.pid===id)
    return back('explore','예측 탐험')+`<div class="pred-detail-top">${art(p)}
        <section class="pred-summary-card"><span class="tag-badge">${esc(p.category)}</span><h1>${esc(p.title)}</h1>
        ${bars(p,true)}</section>
        ${panel('콘텐츠 정보',`<p>도서　《앞으로 100년》</p><p>예측 시기　${p.target_year}년</p><p>관련 토론　${related.length}개</p>`)}</div>
        <div class="debate-layout"><div class="debate-steps">
        ${panel('책 속 예측',`<p class="prose">${esc(p.body)}</p>`)}
        ${ballot(p,true)}</div>
        <aside class="stack"><div class="toolbar"><h2>관련 토론장</h2>${link('request/'+id,'+ 토론장 개설 신청')}</div>${list(related,debateCard)}</aside></div>`
}

export function request(id) {
    const options=db.predictions.map(p=>[p.id,p.title]).sort((a,b)=>(b[0]===id)-(a[0]===id))
    return back(id?'prediction/'+id:'debates','돌아가기')+panel('토론장 개설 신청',options.length?form('request',{},'승인 요청',
        select('pid','관련 예측',options)+field('title','토론 주제')+body('토론 소개')+
        select('side','승인 후 맡을 팀장 역할',[[1,'찬성 측'],[2,'반대 측']])+'<p>운영자가 승인하면 공개됩니다. 상대 측 첫 지원자가 상대 팀장이 됩니다.</p>','my'):'먼저 예측을 등록해 주세요.')
}

function discussion(d,s) {
    const rows=comments(d.id).filter(r=>s?r.round_no===s.round_no&&r.side_no===s.side_no:!r.round_no)
    const args=s?{did:d.id,round:s.round_no,side:s.side_no}:{did:d.id}
    return panel((s?'발언 댓글':'일반 댓글')+' '+rows.length,
        (mine()?form('remark',args,'댓글 등록',body('의견을 남겨주세요')):login())+
        list(rows,r=>`<article class="comment-item"><strong>${esc(r.nickname)}</strong><small>${date(r)}</small><p class="prose">${esc(r.body)}</p>${admin()||r.author===mine()?form('removeRemark',{did:d.id,rid:r.id},'삭제','','','댓글을 삭제할까요?'):''}</article>`))
}
export function speech(id,round,side) {
    const d=debate(id),s=db.speeches.find(r=>r.did===id&&r.round_no===round&&r.side_no===side)
    if(!s||!d) return
    const canQuote=d.state==='open'&&db.teams.some(t=>t.did===id&&t.member_id===mine()&&t.side_no!==side&&t.grade!=='waiting')
    const quote=canQuote?`<a class="btn-outline" href="${url('strategy/'+id+'/'+(3-side))}&amp;quote=${round}#team-1">우리 팀 안건에 인용하기</a>`:''
    return back('debate/'+id,d.title)+heading(`${round}차 ${labels[round]} · ${sideName(side)} 측`,
        `<small>${esc(s.nickname)} · ${date(s)}</small><p class="prose">${esc(s.body)}</p>${quote}`)+discussion(d,s)
}
export function room(id) {
    const d=debate(id)
    if(!d) return
    const own=db.teams.find(t=>t.did===id&&t.member_id===mine())
    const teams=[1,2].map(side=>{
        const leader=db.teams.find(t=>t.did===id&&t.side_no===side&&t.grade==='leader')
        const enter=own?.side_no===side?(own.grade==='waiting'?'가입 승인 대기':link(`strategy/${id}/${side}`,'전략실 입장')):
            own||d.state==='closed'?'':mine()?form('join',{did:id,side},leader?'가입 신청':'팀장 지원','','','한 토론에서는 한쪽 팀만 선택할 수 있습니다. 신청할까요?'):login()
        return `<div class="stack"><strong>${sideName(side)} 측</strong><small>팀장 · ${esc(leader?.nickname||'모집 중')}</small>${enter}</div>`
    }).join('')
    const steps=[1,2,3,4,5].map(round=>panel(`${round}차 발언 · ${labels[round]}`,(round===5?[1,2]:[round%2?1:2]).map(side=>{
        const s=db.speeches.find(r=>r.did===id&&r.round_no===round&&r.side_no===side)
        const count=comments(id).filter(r=>r.round_no===round&&r.side_no===side).length
        return `<div class="stack"><small>${sideName(side)} 측 · ${s?esc(s.nickname)+' · '+date(s):'발언 대기'}</small>${s?`<p>${esc(s.body.slice(0,150))}</p>${link(`speech/${id}/${round}/${side}`,`발언 상세 보기 · 댓글 ${count}개 →`)}`:''}</div>`
    }).join(''))).join('')
    return back('debates','전체 토론')+heading(d.title,`<small>${d.state==='closed'?'종료':'진행 중'} · ${esc(d.nickname)} · ${date(d)}</small>
        <p class="prose">${esc(d.body)}</p><div class="toolbar">${link('prediction/'+d.pid,prediction(d.pid).title)}
        ${mine()?form('like',{did:id},(d.liked?'추천 취소 ':'추천 ')+d.likes):'추천 '+d.likes}</div>`)+
        `<div class="debate-layout"><section class="debate-steps"><h2>공식 발언</h2>${steps}</section>
        <aside class="stack">${ballot(d)}${panel('비공개 전략실',teams)}${discussion(d)}</aside></div>`
}
