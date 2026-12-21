/* Keeps a copy of the TV map on the TV's computer, so it still opens if the internet drops.
   It uses the website first, and the saved copy when the website does not answer within 4 seconds. */
const BOX='event-map-tv-20', FILES=['./', 'bg.jpg', 'qrlogo.png', 'ecard-qr.png', 'yuu.png', 'logo.png', 'body-sc-tv.woff2', 'body.woff2', 'cond-sc-tv.woff2', 'cond.woff2', 'display-sc-tv.woff2', 'display.woff2', 'map.css', 'map.js', 'orl.png', 'orr.png', 'qr.js', 'settings.js', 'signs.html', 'ta-body.woff2', 'ta-cond.woff2', 'ta-display.woff2', 'tv.css', 'words.js'];
self.addEventListener('install',e=>{self.skipWaiting();e.waitUntil(caches.open(BOX).then(c=>c.addAll(FILES)))});
self.addEventListener('activate',e=>e.waitUntil(self.clients.claim()));
self.addEventListener('fetch',e=>{const u=new URL(e.request.url);if(e.request.method!=='GET'||u.origin!==location.origin)return;
  e.respondWith(caches.open(BOX).then(async c=>{const old=await c.match(e.request,{ignoreSearch:true});
    const fresh=fetch(e.request,{cache:'no-cache'}).then(r=>{if(r.ok)c.put(e.request,r.clone());return r.ok||!old?r:old});
    if(!old)return fresh;return Promise.race([fresh.catch(()=>old),new Promise(ok=>setTimeout(()=>ok(old),4000))])}))});
