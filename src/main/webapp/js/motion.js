const enabled=()=>typeof Element.prototype.animate==='function' &&
    matchMedia('(prefers-reduced-motion: no-preference)').matches

export function revealCards(root) {
    if(!enabled()) return
    const cards=root.querySelectorAll('.prediction-card,.debate-item,.row')
    for(const [i,card] of cards.entries()) {
        if(i===6) break
        card.animate([{opacity:0,transform:'translateY(7px)'},{opacity:1,transform:'none'}],
            {duration:270,delay:i*40,easing:'ease-out',fill:'backwards'})
    }
}

export function animateVotes(root,previous) {
    if(!enabled()) return
    for(const bar of root.querySelectorAll('.vote-bar.filled')) {
        const fill=bar.firstElementChild
        const from=previous.get(bar.dataset.vote)
        if(!from) {
            // Reveal both colors together, including a unanimous vote.
            bar.animate([{clipPath:'inset(0 100% 0 0)'},{clipPath:'inset(0)'}],
                {duration:420,easing:'ease-out'})
        } else if(from!==fill.style.width) {
            fill.animate([{width:from},{width:fill.style.width}],{duration:350,easing:'ease-out'})
        }
    }
}
