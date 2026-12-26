import {url} from './paths.js'
export const state = {}
export const esc = v => String(v ?? '').replace(/[&<>"']/g, c =>
    ({'&':'&amp;','<':'&lt;','>':'&gt;','"':'&quot;',"'":'&#39;'}[c]))
export const date = r => esc(r.created_at?.slice(0,16))
export const link = (path,label,cls='btn-outline') => `<a class="${cls}" href="${esc(url(path))}">${esc(label)}</a>`
export const sideName = s => s===1?'찬성':'반대'
export const labels = ['','입론','반론','재반박','재반박','최종 발언']
export const status = {pending:'승인 대기',open:'진행 중',closed:'종료',rejected:'반려',archived:'보관'}
export const heading = (title,sub='') => `<section class="debate-header-card"><h1>${esc(title)}</h1>${sub}</section>`
export const panel = (title,content) => `<section class="step-card"><h2 class="section-title">${esc(title)}</h2>${content}</section>`
export const list = (items,render,empty='아직 등록된 내용이 없습니다.') =>
    items.map(render).join('') || `<p class="empty">${esc(empty)}</p>`
export const field = (name,label,value='',max=120,type='text',attr='') =>
    `<label class="form-group">${esc(label)}<input name="${name}" type="${type}" value="${esc(value)}" maxlength="${max}" required ${attr}></label>`
export const body = (label='내용',value='') => `<label class="form-group">${esc(label)}<textarea name="body" maxlength="1300" rows="4" required>${esc(value)}</textarea></label>`
export const select = (name,label,items) => `<label class="form-group">${esc(label)}<select required name="${name}">${items.map(([id,text])=>`<option value="${esc(id)}">${esc(text)}</option>`).join('')}</select></label>`
export const form = (action,params,label,content='',next='',confirm='') =>
    `<form class="${content?'login-form':'inline'}" data-action="${action}" data-next="${next}" data-confirm="${esc(confirm)}">
    ${Object.entries(params).map(([k,v])=>`<input type="hidden" name="${k}" value="${esc(v)}">`).join('')}
    ${content}<button class="${content?'login-submit-btn':'btn-outline'}">${esc(label)}</button></form>`
export const back = (path,title) => link(path,'← '+title,'back-link')
export const login = () => link('login','로그인 후 참여하기')
export const mine = () => state.me?.id
export const admin = () => state.me?.is_admin===1
export const publicDebates = () => state.debates.filter(d=>['open','closed'].includes(d.state))
export const prediction = id => state.predictions.find(p=>p.id===id)
export const debate = id => publicDebates().find(d=>d.id===id)
export const comments = id => state.remarks.filter(r=>r.did===id)
export const total = r => r.yes_count+r.no_count
export const score = d => d.likes+comments(d.id).length+total(d)
export const popular = (items,rank) => [...items].sort((a,b)=>rank(b)-rank(a)||a.id-b.id)
export function bars(r,pred=false,key=pred?'p':'d') {
    const n=total(r), high=n?Math.round(100*r.yes_count/n):0
    return `<div class="vote-summary"><span>${pred?'가능성 높음':'찬성'} ${high}%</span><span>${n}표</span><span>${pred?'터무니없음':'반대'} ${n?100-high:0}%</span></div>
        <div data-vote="${key}${r.id}" class="vote-bar ${n?'filled':''}"><div class="vote-bar-fill" style="width:${high}%"></div></div>`
}
export function ballot(r,pred=false) {
    const names=pred?['가능성 높음','터무니없음']:['찬성','반대']
    const buttons=names.map((name,i)=>form(pred?'vote':'poll',{[pred?'pid':'did']:r.id,side:i+1},(r.mine===i+1?'✓ ':'')+name)).join('')
    return panel(pred?'독자 투표':'찬반 투표',bars(r,pred)+(r.state==='closed'?'투표 종료':mine()?`<div class="vote-buttons">${buttons}</div><small>${r.mine?'선택을 변경할 수 있습니다.':'한 가지를 선택하세요.'}</small>`:login()))
}
export function debateCard(d) {
    return `<article class="debate-item"><div class="card-meta"><span class="tag-badge">${esc(prediction(d.pid).category)}</span>${status[d.state]}</div>
        <h3>${link('debate/'+d.id,d.title,'')}</h3><p>${esc(d.body.slice(0,100))}</p>${bars(d)}
        <div class="card-footer"><span>댓글 ${comments(d.id).length} · 추천 ${d.likes}</span>${link('debate/'+d.id,d.state==='open'?'토론 참여하기 →':'결과 보기 →')}</div></article>`
}

export function art(p) {
    const categories=[/국제|정치|외교|미국/,/기술|인공지능|AI/,/우주|화성/,/환경|기후|에너지/,/사회|인구|도시/]
    const index=categories.findIndex(pattern=>pattern.test(p.category+' '+p.title))
    return `<span aria-hidden="true" class="art tile-${index<0?5:index}"></span>`
}
export function predCard(p) {
    return `<article class="prediction-card">
        <div class="preview">${art(p)}<div><span class="tag-badge">${esc(p.category)}</span>
        <h3>${link('prediction/'+p.id,p.title,'')}</h3><small>예측 시기 · ${p.target_year}년</small>
        <p>${esc(p.body)}</p></div></div>${bars(p,true)}
        <div class="card-footer">토론 ${publicDebates().filter(d=>d.pid===p.id).length}개 ${link('prediction/'+p.id,'자세히 보기 →','more')}</div></article>`
}
export function compact(d) {
    const p=prediction(d.pid)
    return `<a class="row" href="${url('debate/'+d.id)}">${art(p)}<strong>${esc(d.title)}</strong>
        <span class="tag-badge">${esc(p.category)}</span><p>${esc(d.body)}</p>
        <small>댓글 ${comments(d.id).length}</small><small>추천 ${d.likes}</small></a>`
}
