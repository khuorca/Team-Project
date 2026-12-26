const pages={
    "home": "index",
    "explore": "explore",
    "debates": "debates",
    "prediction": "prediction_detail",
    "debate": "debate_detail",
    "speech": "speech",
    "request": "request",
    "login": "login",
    "signup": "signup",
    "my": "mypage",
    "admin": "admin",
    "edit": "prediction_edit",
    "strategy": "strategy",
    "agenda": "agenda",
    "post": "post"
}
export const query=new URLSearchParams(location.search)
const page=document.querySelector('#view').dataset.page
export const current=[page,...['id','step','side'].map(key=>query.get(key)).filter(Boolean)].join('/')
export function url(path) {
    const [key,...args]=path.split('/')
    if(!Object.hasOwn(pages,key)||args.some(v=>!/^\d+$/.test(v))) return 'index.jsp'
    const params=new URLSearchParams()
    args.forEach((v,i)=>params.set(['id','step','side'][i],v))
    if(key==='login'||key==='signup') params.set('next',['login','signup'].includes(page)?query.get('next')||'home':current)
    return pages[key]+'.jsp'+(params.toString()?'?'+params:'')
}
