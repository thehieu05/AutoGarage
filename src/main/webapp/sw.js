/* Service worker toi gian: cho phep "Cai dat ung dung" (PWA) va hien trang thong bao khi mat mang. */
const CACHE = 'autogarage-v3';
const OFFLINE_URL = 'offline.html';
const PRECACHE = [OFFLINE_URL, 'assets/css/style.css', 'assets/icons/icon-192.png'];

self.addEventListener('install', (e) => {
    e.waitUntil(caches.open(CACHE).then((c) => c.addAll(PRECACHE)).then(() => self.skipWaiting()));
});

self.addEventListener('activate', (e) => {
    e.waitUntil(caches.keys().then((keys) => Promise.all(keys.filter((k) => k !== CACHE).map((k) => caches.delete(k))))
        .then(() => self.clients.claim()));
});

self.addEventListener('fetch', (e) => {
    const req = e.request;
    if (req.method !== 'GET') return;
    if (req.mode === 'navigate') {
        // Trang luon lay moi tu may chu (du lieu dong), mat mang thi hien trang offline
        e.respondWith(fetch(req).catch(() => caches.match(OFFLINE_URL)));
        return;
    }
    const url = new URL(req.url);
    if (url.origin === location.origin && url.pathname.includes('/assets/')) {
        e.respondWith(fetch(req).then((res) => {
            const copy = res.clone();
            caches.open(CACHE).then((c) => c.put(req, copy));
            return res;
        }).catch(() => caches.match(req)));
    }
});
