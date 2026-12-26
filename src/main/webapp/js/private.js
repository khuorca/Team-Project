import {state as db,esc,date,link,sideName,labels,status,heading,panel,list,field,body,select,form,back,mine,admin,publicDebates,prediction,debate} from './ui.js'

import {planning,planSummary,polls,attachment,materials} from './strategy-tools.js'

export function auth(signup) {
    const name=signup?'회원가입':'로그인'
    const password=signup?'new-password':'current-password'
    const mode=document.querySelector('#view').dataset.localMode
    return `<section class="login-box"><h1 class="login-title">${name}</h1>
        <p class="login-sub">${signup?'영문·숫자·밑줄로 아이디를 만들고 8자 이상 비밀번호를 입력하세요.':mode==='demo'?'테스트 관리자 아이디는 admin, 비밀번호는 1234입니다.':'투표와 토론 참여를 위해 로그인해 주세요.'}</p>
        ${form(signup?'signup':'login',{},name,
            field('login','아이디','',32,'text','autocomplete="username" pattern="[a-zA-Z0-9_]{3,32}"')+
            (signup?field('nickname','닉네임','',24):'')+
            field('password','비밀번호','',128,'password',`${signup?'minlength="8" ':''}autocomplete="${password}"`)+
            (signup?field('confirm','비밀번호 확인','',128,'password','autocomplete="new-password"'):''))}
        ${mode==='normal'?'<a class="btn-outline" href="http://127.0.0.1:18081/future/login.jsp">테스트 관리자용 데모 로그인 →</a><small>데모가 열리지 않으면 run-demo.cmd를 실행하세요.</small>':''}
        <div class="login-links">${signup?link('login','로그인',''):link('signup','회원가입','')}${link('home','홈으로 돌아가기','')}</div></section>`
}
export function my() {
    const id=mine(), votes=db.predictions.filter(p=>p.mine), mineDebates=db.debates.filter(d=>d.author===id)
    const remarks=db.remarks.filter(r=>r.author===id)
    const comments=[...remarks,...db.replies.filter(r=>r.author===id)]
    const ownTeams=db.teams.filter(t=>t.member_id===id)
    const joined=publicDebates().filter(d=>d.mine||remarks.some(r=>r.did===d.id)||ownTeams.some(t=>t.did===d.id&&t.grade!=='waiting')||db.speeches.some(s=>s.author===id&&s.did===d.id))
    const pending=publicDebates().filter(d=>d.state==='open'&&ownTeams.some(t=>t.did===d.id&&t.grade==='waiting'))
    return heading('마이페이지',`<p>${esc(db.me.login_id)} · 참여 토론 ${joined.length}개 · 예측 투표 ${votes.length}개 · 댓글 ${comments.length}개</p>`)+
        `<div class="prediction-grid">${panel('내 프로필',form('profile',{},'닉네임 변경',field('nickname','닉네임',db.me.nickname,24)))}
        ${panel('내가 투표한 예측',list(votes,p=>link('prediction/'+p.id,p.title+' · '+(p.mine===1?'가능성 높음':'터무니없음'))))}
        ${panel('내가 신청한 토론',list(mineDebates,d=>`<p>${esc(d.title)} · ${status[d.state]}</p>`))}
        ${panel('참여 토론',list(joined,d=>link('debate/'+d.id,d.title+' · '+status[d.state]+(d.mine?' · '+sideName(d.mine):''))))}
        ${panel('내가 작성한 게시글',list(db.posts.filter(p=>p.author===id),p=>link('post/'+p.id,p.title)))}
        ${panel('내가 작성한 댓글',list(comments,r=>link(r.post_id?'post/'+r.post_id:r.round_no?`speech/${r.did}/${r.round_no}/${r.side_no}`:'debate/'+r.did,r.body.slice(0,70))))}
        ${pending.length?panel('전략실 가입 승인 대기',list(pending,d=>link('debate/'+d.id,d.title))):''}</div>
        ${panel('활동 기록',list([...mineDebates,...remarks,...db.posts.filter(p=>p.author===id),...db.speeches.filter(s=>s.author===id),...db.replies.filter(r=>r.author===id)].sort((a,b)=>b.created_at.localeCompare(a.created_at)),r=>`<p>${date(r)} · ${esc((r.title||r.body).slice(0,60))}</p>`))}`
}

export function manage() {
    if(!admin()) return
    const requests=db.debates.filter(d=>d.state==='pending')
    return heading('관리자 페이지',`<p>토론장 승인 대기 ${requests.length}건</p>`)+
        panel('개설 신청',list(requests,d=>`<article class="step-card"><strong>${esc(d.title)}</strong><small>${esc(prediction(d.pid).title)} · ${esc(d.nickname)}</small><p>${esc(d.body)}</p><div class="toolbar">${form('approve',{did:d.id},'승인')}${form('reject',{did:d.id},'반려')}</div></article>`))+
        panel('책 속 예측 관리',link('edit','+ 예측 등록')+list(db.predictions,p=>`<div class="toolbar">${link('prediction/'+p.id,p.title,'')}<div>${link('edit/'+p.id,'수정')} ${form('deletePrediction',{pid:p.id},'삭제','','','연결된 토론과 전략실, 투표도 모두 삭제됩니다. 계속할까요?')}</div></div>`))+
        panel('토론과 게시글 관리',list(publicDebates(),d=>`<details><summary>${esc(d.title)} · ${status[d.state]}</summary>
        <div class="stack">${link('debate/'+d.id,'토론과 댓글 관리')}
        ${d.state==='open'?form('assign',{did:d.id},'팀장 지정',select('side','팀',[1,2].map(s=>[s,sideName(s)+' · '+(db.teams.find(t=>t.did===d.id&&t.grade==='leader'&&t.side_no===s)?.nickname||'공석')]))+
        select('target','새 팀장',db.users.map(u=>[u.id,u.nickname+' (#'+u.id+')'])),'','선택한 회원에게 전략실 접근과 발언 권한을 부여할까요?'):''}
        ${form('deleteDebate',{did:d.id},'토론 삭제','','','전략실과 발언 및 댓글도 삭제됩니다. 계속할까요?')}</div></details>`))
}
export function edit(id) {
    if(!admin()||id&&!prediction(id)) return
    const p=prediction(id)||{}
    return back('admin','관리자 페이지')+panel(id?'예측 수정':'예측 등록',form('prediction',{pid:id||0},'저장',
        field('title','예측 제목',p.title)+field('category','분야',p.category,30)+field('year','예측 연도',p.target_year,4,'number','min="1000" max="9999"')+body('책 속 예측과 토론 배경',p.body),'admin'))
}

function team(did,side) {
    return db.teams.find(t=>t.did===did&&t.side_no===side&&t.member_id===mine()&&t.grade!=='waiting')
}
export function strategy(did,side) {
    const d=debate(did),t=team(did,side)
    if(!d||!t) return
    const lead=t.grade==='leader', active=d.state==='open', args={did,side}
    const users=db.teams.filter(u=>u.did===did&&u.side_no===side)
    const members=users.filter(u=>u.grade!=='waiting')
    const agendas=db.agendas.filter(a=>a.did===did&&a.side_no===side)
    const posts=db.posts.filter(p=>agendas.some(a=>a.id===p.aid)&&p.pinned)
    const speeches=db.speeches.filter(s=>s.did===did)
    const round=Math.min(5,speeches.length+1)
    const turn=round===5?!speeches.some(s=>s.round_no===5&&s.side_no===side):side===(round%2?1:2)
    const agendaLink=a=>link('agenda/'+a.id,a.title+' · '+db.posts.filter(p=>p.aid===a.id).length+'개 글 →')
    const nav=`<nav class="team-nav"><strong>전략실</strong>${['팀원 및 승인','회의 안건','핵심 정리','보관 자료','최종 전략'].map((name,i)=>`<a href="#team-${i}">${name}</a>`).join('')}</nav>`
    return back('debate/'+did,d.title)+`<div class="team-layout">${nav}<div class="stack" id="team-0">`+heading(sideName(side)+' 측 전략실',`<p>팀원 ${members.length}명 · 안건 ${agendas.length}개 · ${active?'진행 중':'토론 종료'}</p><small>${members.map(u=>esc(u.nickname)+(u.grade==='leader'?' (팀장)':'')).join(', ')}</small>`)+
        (lead&&active?panel('가입 신청',list(users.filter(u=>u.grade==='waiting'),u=>`<div class="toolbar">${esc(u.nickname)} ${form('accept',{...args,target:u.member_id},'가입 승인')}${form('deny',{...args,target:u.member_id},'거절')}</div>`)):'')+
        `<div class="prediction-grid" id="team-1">${panel('회의 안건',list(agendas.filter(a=>a.state==='open'),agendaLink)+
        (active?planning(args,lead,speeches):''))}
        ${panel('승인 대기',list(agendas.filter(a=>a.state==='pending'),a=>`<div class="stack">${esc(a.title)} · ${esc(a.nickname)} ${planSummary(a)}${lead&&active?form('openAgenda',{...args,aid:a.id},'안건 승인'):''}</div>`))}
        <div id="team-2">${panel('핵심 정리',list(posts,p=>link('post/'+p.id,p.title)))}</div>
        <div id="team-3">${panel('보관 자료',list(agendas.filter(a=>a.state==='archived'),agendaLink))}</div></div><div id="team-4">`+
        (active?panel('최종 전략 · '+round+'차 '+labels[round],lead&&turn?form('speak',{...args,round},'공식 발언 제출',body('공개할 최종 전략'),'debate/'+did,'제출 즉시 공개되며 수정할 수 없습니다. 제출할까요?'):'해당 차례의 팀장이 공식 발언을 제출합니다.'):'토론 종료')+'</div></div></div>'
}
export function agenda(id) {
    const a=db.agendas.find(r=>r.id===id&&r.state!=='pending')
    if(!a) return
    const did=a.did,side=a.side_no,args={did,side,aid:id},path=`strategy/${did}/${side}`
    const open=a.state==='open'&&debate(did).state==='open'
    return back(path,'전략실')+heading(a.title,'<small>'+status[a.state]+'</small>'+planSummary(a))+
        polls(args,open,team(did,side).grade==='leader')+
        panel('안건 게시판',list(db.posts.filter(p=>p.aid===id),p=>link('post/'+p.id,(p.pinned?'[핵심] ':'')+p.title+' · '+p.nickname)))+
        (open?panel('새 게시글 작성',form('post',args,'게시글 등록',field('title','제목')+body('의견과 참고 자료 링크')+attachment(false)))+
        (team(did,side).grade==='leader'?form('archive',args,'논의 종료 및 보관','',path,'읽기 전용으로 보관할까요?'):''):'')
}
export function post(id) {
    const p=db.posts.find(r=>r.id===id)
    if(!p) return
    const a=db.agendas.find(r=>r.id===p.aid),args={did:a.did,side:a.side_no,aid:a.id,post:id}
    const open=a.state==='open'&&debate(a.did).state==='open'
    return back('agenda/'+a.id,a.title)+heading(p.title,`<small>${esc(p.nickname)} · ${date(p)}</small><p class="prose">${esc(p.body)}</p>`)+
        (open&&team(a.did,a.side_no).grade==='leader'?form('pin',args,p.pinned?'핵심 정리에서 빼기':'핵심 정리에 추가'):'')+
        (admin()&&team(a.did,a.side_no)?form('removePost',args,'게시글 삭제','','agenda/'+a.id,'글과 답글 및 모든 첨부 버전을 삭제할까요?'):'')+
        materials(args,open)+
        panel('팀원 의견',list(db.replies.filter(r=>r.post_id===id),r=>`<div class="comment-item"><strong>${esc(r.nickname)} · ${date(r)}</strong><p class="prose">${esc(r.body)}</p></div>`)+
        (open?form('reply',args,'답글 등록',body('답글')):''))
}
