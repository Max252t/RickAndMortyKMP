const assets = __ASSETS__;
const prefix = 'rickmorty:' + self.registration.scope + ':';
const cacheName = prefix + '__VERSION__';

self.addEventListener('install', event => {
    event.waitUntil(caches.open(cacheName).then(cache => cache.addAll(assets)));
});

self.addEventListener('activate', event => {
    event.waitUntil((async () => {
        for (const name of await caches.keys()) {
            if (name.startsWith(prefix) && name !== cacheName) await caches.delete(name);
        }
        await self.clients.claim();
    })());
});

self.addEventListener('fetch', event => {
    const request = event.request;
    if (request.method !== 'GET' || !request.url.startsWith(self.registration.scope)) return;
    event.respondWith((async () => {
        const cache = await caches.open(cacheName);
        const key = request.mode === 'navigate' ? 'index.html' : request.url;
        const response = await cache.match(key);
        if (!response) return fetch(request);
        const range = /^bytes=(\d+)-(\d*)$/.exec(request.headers.get('range') || '');
        if (!range) return response;
        const body = await response.blob();
        const start = Number(range[1]);
        const end = range[2] ? Math.min(Number(range[2]), body.size - 1) : body.size - 1;
        if (start > end) return new Response(null, {status: 416});
        return new Response(body.slice(start, end + 1), {
            status: 206,
            headers: {
                'Content-Type': body.type,
                'Content-Range': `bytes ${start}-${end}/${body.size}`
            }
        });
    })());
});
