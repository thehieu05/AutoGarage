// AutoGarage PRO - Interactive UI Enhancements
document.addEventListener('DOMContentLoaded', function () {
    // 1. Highlight active navigation link automatically
    const currentPath = window.location.pathname;
    document.querySelectorAll('.nav-links a').forEach(link => {
        const href = link.getAttribute('href');
        if (href && (currentPath === href || (href.length > 1 && currentPath.startsWith(href) && !href.endsWith('/home')))) {
            link.classList.add('active');
        } else if (href && href.endsWith('/home') && (currentPath.endsWith('/home') || currentPath.endsWith('/AutoGarage/'))) {
            link.classList.add('active');
        }
    });

    // 2. Mobile nav toggle
    const navToggle = document.getElementById('navToggle');
    const navLinks = document.getElementById('navLinks');
    if (navToggle && navLinks) {
        navToggle.addEventListener('click', () => navLinks.classList.toggle('open'));
    }

    // 3. Auto-dismiss flash alerts after 5 seconds
    document.querySelectorAll('.alert-dismissible').forEach(el => {
        setTimeout(() => {
            el.style.transition = 'opacity 0.4s ease';
            el.style.opacity = '0';
            setTimeout(() => el.remove(), 400);
        }, 5000);
    });

    // 4. Live booking estimator (total price, count, estimated minutes + card highlight)
    const serviceCheckboxes = document.querySelectorAll('input[name="serviceIds"]');
    const estimateEl = document.getElementById('estimatedTotal');
    const countEl = document.getElementById('selectedCount');
    const durationEl = document.getElementById('estimatedMinutes');

    if (serviceCheckboxes.length > 0 && estimateEl) {
        const updateBookingSummary = () => {
            let total = 0;
            let count = 0;
            let mins = 0;
            serviceCheckboxes.forEach(cb => {
                const parentCard = cb.closest('.checkbox-item');
                if (cb.checked) {
                    total += parseFloat(cb.dataset.price || '0');
                    mins += parseInt(cb.dataset.minutes || '0', 10);
                    count++;
                    if (parentCard) parentCard.classList.add('selected');
                } else if (parentCard) {
                    parentCard.classList.remove('selected');
                }
            });
            estimateEl.textContent = total.toLocaleString('vi-VN') + ' đ';
            if (countEl) countEl.textContent = count + ' dịch vụ';
            if (durationEl) durationEl.textContent = '~' + mins + ' phút';
        };
        serviceCheckboxes.forEach(cb => cb.addEventListener('change', updateBookingSummary));
        updateBookingSummary();
    }

    // 5. Home page service category filter + keyword search
    const filterButtons = document.querySelectorAll('[data-filter-cat]');
    const serviceCards = document.querySelectorAll('.service-card[data-category]');
    const homeSearch = document.getElementById('serviceSearchInput');
    let activeCategory = 'ALL';

    const applyServiceFilter = () => {
        const q = homeSearch ? homeSearch.value.trim().toLowerCase() : '';
        serviceCards.forEach(card => {
            const cat = card.dataset.category || '';
            const text = card.textContent.toLowerCase();
            const matchCat = (activeCategory === 'ALL' || cat === activeCategory);
            const matchText = (!q || text.includes(q));
            card.style.display = (matchCat && matchText) ? '' : 'none';
        });
    };

    if (filterButtons.length > 0) {
        filterButtons.forEach(btn => {
            btn.addEventListener('click', () => {
                filterButtons.forEach(b => b.classList.remove('active'));
                btn.classList.add('active');
                activeCategory = btn.dataset.filterCat;
                applyServiceFilter();
            });
        });
    }
    if (homeSearch) {
        homeSearch.addEventListener('input', applyServiceFilter);
    }

    // 6. Instant table search for Admin / Mechanic / Customer tables
    document.querySelectorAll('[data-table-search]').forEach(input => {
        const tableId = input.dataset.tableSearch;
        const table = document.getElementById(tableId);
        if (!table) return;
        input.addEventListener('input', () => {
            const q = input.value.trim().toLowerCase();
            table.querySelectorAll('tbody tr').forEach(row => {
                row.style.display = row.textContent.toLowerCase().includes(q) ? '' : 'none';
            });
        });
    });

    // 7. Quick-fill demo credentials on Login page
    document.querySelectorAll('[data-demo-user]').forEach(btn => {
        btn.addEventListener('click', () => {
            const u = document.getElementById('username');
            const p = document.getElementById('password');
            if (u && p) {
                u.value = btn.dataset.demoUser;
                p.value = btn.dataset.demoPass;
                u.focus();
            }
        });
    });

    // 8. Hien dan cac khoi khi cuon toi (tat neu nguoi dung chon giam chuyen dong)
    if ('IntersectionObserver' in window && !window.matchMedia('(prefers-reduced-motion: reduce)').matches) {
        const io = new IntersectionObserver(entries => entries.forEach(en => {
            if (en.isIntersecting) {
                en.target.classList.add('seen');
                io.unobserve(en.target);
            }
        }), { rootMargin: '0px 0px -40px 0px' });
        document.querySelectorAll('.home .process-card, .home .service-card, .home .gallery-card').forEach((el, i) => {
            if (el.getBoundingClientRect().top < window.innerHeight) return;
            el.style.setProperty('--d', (i % 4) * 70 + 'ms');
            el.classList.add('reveal');
            io.observe(el);
        });
    }
});
