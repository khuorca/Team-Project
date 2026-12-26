import {state as db,esc,form,field,select,link,panel,labels,sideName,mine,date,bars} from './ui.js'
import {query} from './paths.js'

export function planning(args,lead,speeches) {
    const options=speeches.filter(s=>s.side_no!==args.side)
    const quote=options.length?`<label class="form-group">상대 발언 인용
        <select name="quote"><option value="">인용 없이 작성</option>
        ${options.map(s=>`<option value="${s.round_no}" ${Number(query.get('quote'))===s.round_no?'selected':''}>
        ${s.round_no}차 ${labels[s.round_no]} · ${esc(s.body.slice(0,35))}</option>`).join('')}</select></label>`:''
    return form('agenda',args,lead?'안건 등록':'안건 승인 요청',field('title','새 안건')+
        '<label class="form-group">회의 목표 (선택)<textarea name="goal" maxlength="500" rows="3" placeholder="이번 회의에서 결정할 내용을 적어 주세요."></textarea></label>'+quote)
}

export function planSummary(a) {
    const s=db.speeches.find(s=>s.did===a.did&&s.round_no===a.quote_round&&s.side_no===a.quote_side)
    const goal=a.goal?`<div><strong>회의 목표</strong><p class="prose">${esc(a.goal)}</p></div>`:''
    return goal+(s?`<blockquote class="team-quote">
        ${link(`speech/${a.did}/${s.round_no}/${s.side_no}`,sideName(s.side_no)+' 측 '+s.round_no+'차 발언 보기 →','more')}
        <p class="prose">${esc(s.body)}</p></blockquote>`:'')
}

export function polls(args,open,leader) {
    const items=db.polls.filter(p=>p.aid===args.aid)
    if(!items.length&&!open) return ''
    const content=items.map(p=>{
        const active=open&&!p.closed
        const target={...args,poll:p.id}
        const votes=['찬성','반대'].map((label,i)=>form('choose',{...target,choice:i+1},(p.mine===i+1?'✓ ':'')+label)).join('')
        const close=leader||mine()===p.author?form('closePoll',target,'마감','','','투표를 마감할까요?'):''
        return `<section class="stack team-poll"><div class="toolbar"><strong>${esc(p.question)}</strong>
            <small>${esc(p.nickname)} · ${active?'진행 중':'마감'}</small></div>${bars(p,false,'team')}
            ${active?`<div class="toolbar"><div class="vote-buttons">${votes}</div>${close}</div>`:''}</section>`
    }).join('')
    return panel('팀 내부 투표',content+(open?`<details><summary>+ 새 투표 만들기</summary>
        ${form('createPoll',args,'투표 시작',field('question','찬반으로 결정할 질문'))}</details>`:''))
}

const types='.pdf,.txt,.csv,.png,.jpg,.jpeg,.docx,.pptx,.xlsx,.hwp,.hwpx'
export function attachment(required) {
    return `<label class="form-group">자료 첨부${required?'':' (선택)'}
        <input type="file" name="file" accept="${types}" ${required?'required':''}>
        <small>최대 5MB · PDF, TXT, CSV, PNG, JPG, DOCX, PPTX, XLSX, HWP, HWPX</small></label>`
}
export function materials(args,open) {
    const files=db.files.filter(f=>f.post_id===args.post)
    if(!files.length&&!open) return ''
    const groups=new Map()
    for(const f of files) {
        if(!groups.has(f.document_id)) groups.set(f.document_id,[])
        groups.get(f.document_id).push(f)
    }
    const download=f=>`<div class="stack file-version">
        <a download="${esc(f.filename)}" href="api?download=${f.id}">↓ ${esc(f.filename)} · v${f.revision}</a>
        <small>${Math.ceil(f.size_bytes/1024)} KB · ${esc(f.nickname)} · ${date(f)}</small></div>`
    const cards=[...groups.values()].map(([latest,...old])=>download(latest)+
        (old.length?`<details><summary>이전 버전 ${old.length}개</summary>${old.map(download).join('')}</details>`:'')).join('')
    const options=[[0,'새 자료 추가'],...[...groups.values()].map(([f])=>[f.document_id,`${f.filename} · v${f.revision} → 새 버전`])]
    return panel('공유 자료',cards+(open?form('upload',args,'자료 올리기',select('document','등록 방식',options)+attachment(true)):''))
}
