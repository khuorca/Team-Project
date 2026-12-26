import {current,query,url} from './paths.js'
import {state,link,form,mine,admin,panel,esc} from './ui.js'
import {home,browse,bindBrowse,detail,room,speech,request} from './public.js'
import {auth,my,manage,edit,strategy,agenda,post} from './private.js?v=login2'
import {revealCards,animateVotes} from './motion.js'

const view=document.querySelector('#view')
const routes={home,explore:()=>browse(true),debates:()=>browse(false),prediction:detail,
    debate:room,speech,request,login:()=>auth(false),signup:()=>auth(true),my,admin:manage,edit,strategy,agenda,post}
let timer,loaded=false,busy=false,revision=0

function notice(text) {
    const box=document.querySelector('#notice')
    box.textContent=text
    box.hidden=false
    clearTimeout(timer)
    timer=setTimeout(()=>box.hidden=true,4500)
}
function render() {
    const path=current
    const [page,...params]=path.split('/')
    const guest=['login','signup'].includes(page)
    if(!mine()&&['request','my','admin','edit','strategy','agenda','post'].includes(page)) {
        location.replace(url('login'))
        return
    }
    if(guest&&mine()) { location.replace(url('my'));return }
    document.querySelector('#account').innerHTML=mine()?
        (admin()?link('admin','관리자',''):'')+link('my','마이페이지','')+form('logout',{},'로그아웃'):link('login','로그인','login')
    const active=page==='prediction'?'explore':['debate','speech','request','strategy','agenda','post'].includes(page)?'debates':page
    document.querySelectorAll('nav a').forEach(a=>a.classList.toggle('active',a.getAttribute('href')===url(active)))
    view.className=guest?'login-page-main':page==='home'?'home':'page-main'
    const content=Object.hasOwn(routes,page)&&params.every(x=>/^\d+$/.test(x))?routes[page](...params.map(Number)):null
    if(page!=='home') view.innerHTML=content||panel('페이지를 찾을 수 없거나 접근 권한이 없습니다.',link('home','홈으로'))
    if(page==='explore'||page==='debates') bindBrowse(page==='explore')
    document.title=(view.querySelector('h1')?.innerText.replace('\n',' ')||'독서 토론')+' · 100년의 예측'
}

async function api(body) {
    const res=await fetch('api',body?{method:'POST',body,headers:{'X-CSRF':document.querySelector('meta[name=csrf]').content}}:{cache:'no-store'})
    const result=await res.json()
    if(!res.ok) throw new Error(result.error||'요청 실패')
    return result
}
async function load() {
    const requestId=++revision
    try {
        const data=await api()
        if(requestId!==revision) return
        Object.keys(state).forEach(k=>delete state[k])
        Object.assign(state,data)
        const first=!loaded
        const previous=new Map([...view.querySelectorAll('.vote-bar.filled')].map(bar=>[bar.dataset.vote,bar.firstElementChild.style.width]))
        loaded=true
        render()
        if(first && current==='home') revealCards(view)
        if(!['explore','debates'].includes(current)) animateVotes(view,previous)
    } catch(error) {
        if(requestId!==revision) return
        loaded=false
        view.className='page-main'
        view.innerHTML=panel('연결을 확인해 주세요',`<p>${esc(error.message)}</p><button id="retry" class="btn-outline">다시 시도</button>`)
        document.querySelector('#retry').onclick=()=>location.reload()
        console.error(error)
    }
}

document.addEventListener('submit',async e=>{
    const f=e.target
    if(!f.dataset.action) return
    e.preventDefault()
    if(busy||f.dataset.confirm&&!confirm(f.dataset.confirm)) return
    const action=f.dataset.action
    const inputs=new FormData(f)
    if(action==='login' && view.dataset.localMode==='normal' &&
        inputs.get('login').trim().toLowerCase()==='admin' && inputs.get('password')==='1234') {
        notice('데모 계정입니다. 아래의 데모 로그인 링크를 눌러 주세요.')
        return
    }
    const file=inputs.get('file')
    if(file?.name && (!file.size || file.size>5*1024*1024)) {
        notice('5MB 이하의 비어 있지 않은 파일을 선택하세요.')
        return
    }
    if(!file?.name) inputs.delete('file')
    const data=file?.name?inputs:new URLSearchParams(inputs)
    data.set('action',action)
    busy=true
    f.querySelector('button').disabled=true
    try {
        await api(data)
        if(action==='logout') {
            document.querySelector('#account').replaceChildren()
            view.replaceChildren()
            location.replace(url('home'))
            return
        }
        const next=['login','signup'].includes(action)?query.get('next')||'home':f.dataset.next
        if(next) { location.assign(url(next));return }
        await load()
        if(loaded) notice(({login:'로그인했습니다.',signup:'가입을 완료했습니다.',request:'개설을 신청했습니다.',speak:'공식 발언을 공개했습니다.'})[action]||'처리했습니다.')
    } catch(error) { notice(error.message) }
    finally { busy=false;f.querySelector('button').disabled=false }
})
if(view.dataset.page==='home'&&location.hash.length>1) location.replace(url(location.hash.slice(1)))
window.addEventListener('pageshow',e=>{if(e.persisted) location.reload()})
load()
