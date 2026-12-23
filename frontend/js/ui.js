/* ==========================================================================
   StyleSync – Shared UI Helpers
   Toasts, Confirm Dialog, File Upload Preview, Sidebar Shell, Scroll Reveal
   ========================================================================== */

(function (global) {
  'use strict';

  const UI = {
    toast(message, type = 'info') {
      let container = document.getElementById('ss-toast-container');
      if (!container) {
        container = document.createElement('div');
        container.id = 'ss-toast-container';
        container.className = 'ss-toast-container';
        document.body.appendChild(container);
      }
      const icons = {
        success: 'bi-check-circle-fill',
        danger: 'bi-exclamation-circle-fill',
        info: 'bi-stars'
      };
      const el = document.createElement('div');
      el.className = `ss-toast toast-${type}`;
      el.innerHTML = `<i class="bi ${icons[type] || icons.info}"></i><span>${message}</span>`;
      container.appendChild(el);
      setTimeout(() => {
        el.style.opacity = '0';
        el.style.transform = 'translateY(12px)';
        el.style.transition = 'all 0.3s ease';
        setTimeout(() => el.remove(), 320);
      }, 3100);
    },

    escapeHtml(str) {
      return String(str ?? '')
        .replace(/&/g, '&amp;')
        .replace(/</g, '&lt;')
        .replace(/>/g, '&gt;')
        .replace(/"/g, '&quot;')
        .replace(/'/g, '&#39;');
    },

    confirmAction(title, message, confirmText = 'Delete', onConfirm) {
      let modalEl = document.getElementById('ssConfirmModal');
      if (!modalEl) {
        modalEl = document.createElement('div');
        modalEl.className = 'modal fade';
        modalEl.id = 'ssConfirmModal';
        modalEl.tabIndex = -1;
        modalEl.innerHTML = `
          <div class="modal-dialog modal-dialog-centered modal-sm">
            <div class="modal-content modal-content-ss">
              <div class="modal-header">
                <h5 class="modal-title font-serif fs-4 mb-0" id="ssConfirmTitle"></h5>
                <button type="button" class="btn-close" data-bs-dismiss="modal" aria-label="Close"></button>
              </div>
              <div class="modal-body text-muted-ss small" id="ssConfirmMsg"></div>
              <div class="modal-footer justify-content-end gap-2">
                <button type="button" class="btn-ss btn-ss-beige btn-ss-sm" data-bs-dismiss="modal">Cancel</button>
                <button type="button" class="btn-ss btn-ss-dark btn-ss-sm" id="ssConfirmBtn"></button>
              </div>
            </div>
          </div>`;
        document.body.appendChild(modalEl);
      }
      modalEl.querySelector('#ssConfirmTitle').textContent = title;
      modalEl.querySelector('#ssConfirmMsg').textContent = message;
      const btn = modalEl.querySelector('#ssConfirmBtn');
      btn.textContent = confirmText;
      const bsModal = bootstrap.Modal.getOrCreateInstance(modalEl);
      const handler = () => {
        bsModal.hide();
        btn.removeEventListener('click', handler);
        if (typeof onConfirm === 'function') onConfirm();
      };
      btn.onclick = handler;
      bsModal.show();
    },

    bindDropzone(dropzoneEl, inputEl, previewEl, onDataUrl) {
      if (!dropzoneEl || !inputEl) return;

      const handleFile = (file) => {
        if (!file) return;
        if (!file.type.startsWith('image/')) {
          UI.toast('Please upload a valid image file (JPG, PNG, WEBP).', 'danger');
          return;
        }
        if (file.size > 4 * 1024 * 1024) {
          UI.toast('Image must be under 4 MB for local storage.', 'danger');
          return;
        }
        const reader = new FileReader();
        reader.onload = (e) => {
          const url = e.target.result;
          if (previewEl) {
            previewEl.src = url;
            previewEl.classList.remove('d-none');
          }
          const placeholder = dropzoneEl.querySelector('.ss-dropzone-placeholder');
          if (placeholder) placeholder.classList.add('d-none');
          if (typeof onDataUrl === 'function') onDataUrl(url);
        };
        reader.readAsDataURL(file);
      };

      dropzoneEl.addEventListener('click', () => inputEl.click());
      inputEl.addEventListener('change', (e) => handleFile(e.target.files[0]));

      ['dragenter', 'dragover'].forEach((evt) => {
        dropzoneEl.addEventListener(evt, (e) => {
          e.preventDefault();
          dropzoneEl.classList.add('is-dragover');
        });
      });
      ['dragleave', 'drop'].forEach((evt) => {
        dropzoneEl.addEventListener(evt, (e) => {
          e.preventDefault();
          dropzoneEl.classList.remove('is-dragover');
        });
      });
      dropzoneEl.addEventListener('drop', (e) => {
        const file = e.dataTransfer.files[0];
        handleFile(file);
      });
    },

    initScrollReveal() {
      const els = document.querySelectorAll('.reveal');
      if (!els.length) return;
      const obs = new IntersectionObserver(
        (entries) => {
          entries.forEach((entry) => {
            if (entry.isIntersecting) {
              entry.target.classList.add('is-visible');
              obs.unobserve(entry.target);
            }
          });
        },
        { threshold: 0.12 }
      );
      els.forEach((el) => obs.observe(el));
    },

    initNavbarScroll() {
      const nav = document.querySelector('.ss-navbar');
      let bar = document.querySelector('.ss-scroll-progress');
      if (!bar) {
        bar = document.createElement('div');
        bar.className = 'ss-scroll-progress';
        document.body.appendChild(bar);
      }
      const onScroll = () => {
        if (nav) nav.classList.toggle('scrolled', window.scrollY > 36);
        const docH = document.documentElement.scrollHeight - window.innerHeight;
        const pct = docH > 0 ? (window.scrollY / docH) * 100 : 0;
        bar.style.width = `${Math.min(100, Math.max(0, pct))}%`;
      };
      window.addEventListener('scroll', onScroll, { passive: true });
      onScroll();
    },

    initSidebarToggle() {
      const sidebar = document.querySelector('.ss-sidebar');
      const toggleBtn = document.querySelector('[data-sidebar-toggle]');
      if (!sidebar || !toggleBtn) return;

      let backdrop = document.querySelector('.ss-sidebar-backdrop');
      if (!backdrop) {
        backdrop = document.createElement('div');
        backdrop.className = 'ss-sidebar-backdrop';
        document.body.appendChild(backdrop);
      }

      const close = () => {
        sidebar.classList.remove('open');
        backdrop.classList.remove('show');
      };
      toggleBtn.addEventListener('click', () => {
        sidebar.classList.toggle('open');
        backdrop.classList.toggle('show', sidebar.classList.contains('open'));
      });
      backdrop.addEventListener('click', close);
    },

    renderUserSidebarCounts() {
      const db = StyleSyncStore.getDB();
      const wEl = document.querySelector('[data-count="wardrobe"]');
      const fEl = document.querySelector('[data-count="favorites"]');
      const pEl = document.querySelector('[data-count="planner"]');
      if (wEl) wEl.textContent = db.wardrobe.length;
      if (fEl) fEl.textContent = db.favorites.length;
      if (pEl) pEl.textContent = db.planner.length;
    },

    renderAdminSidebarCounts() {
      const db = StyleSyncStore.getDB();
      const uEl = document.querySelector('[data-count="users"]');
      const cEl = document.querySelector('[data-count="categories"]');
      const oEl = document.querySelector('[data-count="outfits"]');
      if (uEl) uEl.textContent = db.users.length;
      if (cEl) cEl.textContent = db.categories.length;
      if (oEl) oEl.textContent = db.outfits.length;
    },

    renderSidebarUserCard() {
      const user = StyleSyncStore.getCurrentUser();
      if (!user) return;
      document.querySelectorAll('[data-user-name]').forEach((el) => (el.textContent = user.name));
      document.querySelectorAll('[data-user-email]').forEach((el) => (el.textContent = user.email));
      document.querySelectorAll('[data-user-role]').forEach((el) => (el.textContent = user.role));
      document.querySelectorAll('[data-user-avatar]').forEach((el) => {
        el.src = StyleSyncStore.resolveImg(user.avatar);
      });
    },

    todayDayName() {
      const idx = new Date().getDay(); // 0=Sun..6=Sat
      return ['Sunday', 'Monday', 'Tuesday', 'Wednesday', 'Thursday', 'Friday', 'Saturday'][idx];
    },

    // Reusable Outfit Card HTML
    outfitCardHTML(outfit, opts = {}) {
      const isFav = StyleSyncStore.isFavorite(outfit.id);
      const showMatch = opts.showMatch !== false;
      const onClickView = opts.onViewAttr || `data-view-outfit="${outfit.id}"`;
      const paletteDots = (outfit.palette || [])
        .map((c) => `<span class="ss-swatch" style="background:${c}"></span>`)
        .join('');
      return `
        <article class="ss-fashion-card">
          <div class="ss-fashion-media">
            <img src="${StyleSyncStore.resolveImg(outfit.image)}" alt="${UI.escapeHtml(outfit.title)}" loading="lazy">
            ${
              showMatch
                ? `<span class="ss-fashion-badge"><i class="bi bi-stars me-1"></i>${outfit.matchScore}% Match</span>`
                : `<span class="ss-fashion-badge light">${UI.escapeHtml(outfit.occasion)}</span>`
            }
            <div class="ss-fashion-actions">
              <button type="button" class="btn-icon-circle ${isFav ? 'is-active' : ''}" data-fav-toggle="${outfit.id}" title="${isFav ? 'Remove from favorites' : 'Save to favorites'}">
                <i class="bi ${isFav ? 'bi-heart-fill' : 'bi-heart'}"></i>
              </button>
              <button type="button" class="btn-icon-circle" data-plan-outfit="${outfit.id}" title="Schedule in Planner">
                <i class="bi bi-calendar-plus"></i>
              </button>
            </div>
            <div class="ss-fashion-overlay-cta">
              <button type="button" class="btn-ss btn-ss-light btn-ss-sm w-100" ${onClickView}>
                Inspect Look
              </button>
            </div>
          </div>
          <div class="ss-fashion-body">
            <div class="d-flex align-items-center justify-content-between mb-1">
              <span class="text-uppercase small fw-semibold text-sand" style="font-size:0.68rem;letter-spacing:0.12em;">${UI.escapeHtml(outfit.occasion)} · ${UI.escapeHtml(outfit.style)}</span>
              <div class="d-flex align-items-center gap-1">${paletteDots}</div>
            </div>
            <h5 class="font-serif fs-4 mb-2">${UI.escapeHtml(outfit.title)}</h5>
            <p class="text-muted-ss small mb-3 flex-grow-1">${UI.escapeHtml(outfit.notes || '')}</p>
            <div class="d-flex align-items-center justify-content-between pt-2 border-top border-beige">
              <span class="small text-muted-ss"><i class="bi bi-cloud-sun me-1"></i>${UI.escapeHtml(outfit.season)}</span>
              <button type="button" class="btn btn-link p-0 text-decoration-none text-dark small fw-semibold" ${onClickView}>
                Details <i class="bi bi-arrow-right ms-1"></i>
              </button>
            </div>
          </div>
        </article>`;
    },

    // Reusable Outfit Detail Modal + Planner Quick Assign Modal
    ensureGlobalModals() {
      if (!document.getElementById('outfitDetailModal')) {
        const div = document.createElement('div');
        div.innerHTML = `
          <div class="modal fade" id="outfitDetailModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered modal-lg">
              <div class="modal-content modal-content-ss">
                <div class="row g-0">
                  <div class="col-md-5">
                    <img id="odmImg" src="" alt="" class="w-100 h-100 object-fit-cover" style="min-height:360px;object-position:center top;">
                  </div>
                  <div class="col-md-7 d-flex flex-column">
                    <div class="modal-header">
                      <div>
                        <span class="small text-uppercase fw-semibold text-sand" style="letter-spacing:0.14em;" id="odmMeta"></span>
                        <h4 class="font-serif fs-2 mb-0 mt-1" id="odmTitle"></h4>
                      </div>
                      <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                    </div>
                    <div class="modal-body flex-grow-1">
                      <div class="d-flex flex-wrap gap-2 mb-3">
                        <span class="ss-match-badge" id="odmScore"></span>
                        <span class="ss-pill" id="odmSeason"></span>
                        <span class="ss-pill" id="odmWeather"></span>
                      </div>
                      <p class="text-muted-ss mb-3" id="odmNotes"></p>
                      <h6 class="text-uppercase small fw-semibold mb-2" style="letter-spacing:0.12em;">Key Pieces</h6>
                      <ul class="list-unstyled mb-3" id="odmItems"></ul>
                      <h6 class="text-uppercase small fw-semibold mb-2" style="letter-spacing:0.12em;">Color Story</h6>
                      <div class="d-flex align-items-center gap-2" id="odmPalette"></div>
                    </div>
                    <div class="modal-footer justify-content-between">
                      <button type="button" class="btn-ss btn-ss-beige btn-ss-sm" id="odmFavBtn">
                        <i class="bi bi-heart"></i> Save Look
                      </button>
                      <button type="button" class="btn-ss btn-ss-dark btn-ss-sm" id="odmPlanBtn">
                        <i class="bi bi-calendar-plus"></i> Add to Planner
                      </button>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>

          <div class="modal fade" id="quickPlanModal" tabindex="-1" aria-hidden="true">
            <div class="modal-dialog modal-dialog-centered">
              <div class="modal-content modal-content-ss">
                <div class="modal-header">
                  <h5 class="modal-title font-serif fs-3 mb-0">Schedule Outfit</h5>
                  <button type="button" class="btn-close" data-bs-dismiss="modal"></button>
                </div>
                <form id="quickPlanForm">
                  <div class="modal-body">
                    <input type="hidden" id="qpOutfitId">
                    <div class="d-flex align-items-center gap-3 p-2 bg-cream rounded mb-3 border border-beige">
                      <img id="qpOutfitImg" src="" alt="" class="rounded" style="width:54px;height:66px;object-fit:cover;object-position:center top;">
                      <div>
                        <div class="fw-semibold" id="qpOutfitTitle"></div>
                        <div class="small text-muted-ss" id="qpOutfitMeta"></div>
                      </div>
                    </div>
                    <div class="mb-3">
                      <label class="form-label form-label-ss">Choose Day</label>
                      <select id="qpDay" class="form-select form-select-ss" required>
                        ${StyleSyncStore.DAYS.map((d) => `<option value="${d}">${d}</option>`).join('')}
                      </select>
                    </div>
                    <div class="mb-3">
                      <label class="form-label form-label-ss">Occasion</label>
                      <select id="qpOccasion" class="form-select form-select-ss">
                        ${StyleSyncStore.OCCASIONS.map((o) => `<option value="${o}">${o}</option>`).join('')}
                      </select>
                    </div>
                    <div class="mb-0">
                      <label class="form-label form-label-ss">Styling Note (Optional)</label>
                      <input type="text" id="qpNote" class="form-control form-control-ss" placeholder="e.g., Pair with brushed gold hoops & black tote">
                    </div>
                  </div>
                  <div class="modal-footer">
                    <button type="button" class="btn-ss btn-ss-beige btn-ss-sm" data-bs-dismiss="modal">Cancel</button>
                    <button type="submit" class="btn-ss btn-ss-dark btn-ss-sm">Save to Calendar</button>
                  </div>
                </form>
              </div>
            </div>
          </div>`;
        document.body.appendChild(div);

        document.getElementById('quickPlanForm').addEventListener('submit', (e) => {
          e.preventDefault();
          const id = document.getElementById('qpOutfitId').value;
          const day = document.getElementById('qpDay').value;
          const occ = document.getElementById('qpOccasion').value;
          const note = document.getElementById('qpNote').value.trim();
          StyleSyncStore.setPlanForDay(day, id, occ, note);
          bootstrap.Modal.getInstance(document.getElementById('quickPlanModal')).hide();
          UI.toast(`Outfit scheduled for ${day}!`, 'success');
          UI.renderUserSidebarCounts();
          document.dispatchEvent(new CustomEvent('stylesync:updated'));
        });
      }
    },

    openOutfitDetail(outfitId) {
      UI.ensureGlobalModals();
      const outfit = StyleSyncStore.getOutfitById(outfitId);
      if (!outfit) return;
      document.getElementById('odmImg').src = StyleSyncStore.resolveImg(outfit.image);
      document.getElementById('odmMeta').textContent = `${outfit.occasion} · ${outfit.style}`;
      document.getElementById('odmTitle').textContent = outfit.title;
      document.getElementById('odmScore').innerHTML = `<i class="bi bi-stars"></i> ${outfit.matchScore}% AI Match`;
      document.getElementById('odmSeason').textContent = outfit.season;
      document.getElementById('odmWeather').textContent = outfit.weather || 'Mild & Clear';
      document.getElementById('odmNotes').textContent = outfit.notes || '';
      document.getElementById('odmItems').innerHTML = (outfit.items || [])
        .map((it) => `<li class="py-1 border-bottom border-beige small d-flex align-items-center gap-2"><i class="bi bi-check2 text-sand"></i>${UI.escapeHtml(it)}</li>`)
        .join('');
      document.getElementById('odmPalette').innerHTML = (outfit.palette || [])
        .map((hex) => `<span class="ss-swatch" style="width:24px;height:24px;background:${hex}" title="${hex}"></span>`)
        .join('');

      const favBtn = document.getElementById('odmFavBtn');
      const syncFavBtn = () => {
        const active = StyleSyncStore.isFavorite(outfit.id);
        favBtn.innerHTML = `<i class="bi ${active ? 'bi-heart-fill' : 'bi-heart'}"></i> ${active ? 'Saved' : 'Save Look'}`;
        favBtn.classList.toggle('btn-ss-dark', active);
        favBtn.classList.toggle('btn-ss-beige', !active);
      };
      syncFavBtn();
      favBtn.onclick = () => {
        const added = StyleSyncStore.toggleFavorite(outfit.id);
        syncFavBtn();
        UI.toast(added ? 'Added to your Favorites!' : 'Removed from Favorites.', added ? 'success' : 'info');
        UI.renderUserSidebarCounts();
        document.dispatchEvent(new CustomEvent('stylesync:updated'));
      };

      document.getElementById('odmPlanBtn').onclick = () => {
        bootstrap.Modal.getInstance(document.getElementById('outfitDetailModal')).hide();
        UI.openQuickPlan(outfit.id);
      };

      bootstrap.Modal.getOrCreateInstance(document.getElementById('outfitDetailModal')).show();
    },

    openQuickPlan(outfitId, preselectedDay) {
      UI.ensureGlobalModals();
      const outfit = StyleSyncStore.getOutfitById(outfitId);
      if (!outfit) return;
      document.getElementById('qpOutfitId').value = outfit.id;
      document.getElementById('qpOutfitImg').src = StyleSyncStore.resolveImg(outfit.image);
      document.getElementById('qpOutfitTitle').textContent = outfit.title;
      document.getElementById('qpOutfitMeta').textContent = `${outfit.occasion} · ${outfit.style}`;
      document.getElementById('qpDay').value = preselectedDay || UI.todayDayName();
      document.getElementById('qpOccasion').value = outfit.occasion || 'Casual';
      document.getElementById('qpNote').value = '';
      bootstrap.Modal.getOrCreateInstance(document.getElementById('quickPlanModal')).show();
    },

    bindGlobalOutfitActions() {
      document.addEventListener('click', (e) => {
        const favBtn = e.target.closest('[data-fav-toggle]');
        if (favBtn) {
          e.preventDefault();
          const id = favBtn.getAttribute('data-fav-toggle');
          const added = StyleSyncStore.toggleFavorite(id);
          UI.toast(added ? 'Saved to Favorites!' : 'Removed from Favorites.', added ? 'success' : 'info');
          UI.renderUserSidebarCounts();
          // Update all buttons for that id
          document.querySelectorAll(`[data-fav-toggle="${id}"]`).forEach((b) => {
            b.classList.toggle('is-active', added);
            b.classList.remove('pop');
            void b.offsetWidth;
            b.classList.add('pop');
            const icon = b.querySelector('i');
            if (icon) {
              icon.classList.toggle('bi-heart-fill', added);
              icon.classList.toggle('bi-heart', !added);
            }
          });
          document.dispatchEvent(new CustomEvent('stylesync:updated'));
          return;
        }
        const planBtn = e.target.closest('[data-plan-outfit]');
        if (planBtn) {
          e.preventDefault();
          UI.openQuickPlan(planBtn.getAttribute('data-plan-outfit'));
          return;
        }
        const viewBtn = e.target.closest('[data-view-outfit]');
        if (viewBtn) {
          e.preventDefault();
          UI.openOutfitDetail(viewBtn.getAttribute('data-view-outfit'));
        }
      });
    },

    // Reusable User & Admin Sidebar Builders (keeps every page DRY & consistent)
    userSidebarHTML(active) {
      const items = [
        { key: 'dashboard', label: 'Overview', icon: 'bi-grid', href: 'dashboard.html' },
        { key: 'wardrobe', label: 'My Wardrobe', icon: 'bi-layers', href: 'wardrobe.html', count: 'wardrobe' },
        { key: 'recommendations', label: 'AI Stylist', icon: 'bi-stars', href: 'recommendations.html' },
        { key: 'planner', label: 'Outfit Planner', icon: 'bi-calendar3', href: 'planner.html', count: 'planner' },
        { key: 'favorites', label: 'Favorites', icon: 'bi-heart', href: 'favorites.html', count: 'favorites' },
        { key: 'profile', label: 'Profile & Style', icon: 'bi-person', href: 'profile.html' }
      ];
      return `
        <a href="index.html" class="ss-brand mb-1 px-2">
          <span class="ss-brand-mark">S</span>
          <span>StyleSync</span>
        </a>
        <div class="small text-muted-ss px-2 mb-2" style="font-size:0.72rem;letter-spacing:0.12em;text-transform:uppercase;">Personal Studio</div>
        <div class="ss-sidebar-label">Wardrobe & AI</div>
        ${items
          .map(
            (i) => `
          <a href="${i.href}" class="ss-sidebar-link ${active === i.key ? 'active' : ''}">
            <i class="bi ${i.icon}"></i>
            <span>${i.label}</span>
            ${i.count ? `<span class="ss-sidebar-count" data-count="${i.count}">0</span>` : ''}
          </a>`
          )
          .join('')}
        <div class="ss-sidebar-label">Explore</div>
        <a href="index.html" class="ss-sidebar-link"><i class="bi bi-globe"></i><span>Public Showcase</span></a>
        <a href="admin/dashboard.html" class="ss-sidebar-link"><i class="bi bi-shield-check"></i><span>Admin Panel</span></a>
        <div class="ss-sidebar-footer mt-auto">
          <div class="d-flex align-items-center gap-2 mb-2">
            <img src="assets/images/avatar-user.jpg" data-user-avatar alt="User" class="ss-avatar">
            <div class="min-w-0">
              <div class="fw-semibold small text-truncate" data-user-name>Elena Rostova</div>
              <div class="text-muted-ss text-truncate" style="font-size:0.72rem;" data-user-email>elena@stylesync.ai</div>
            </div>
          </div>
          <a href="auth.html" class="btn-ss btn-ss-beige btn-ss-sm w-100">
            <i class="bi bi-box-arrow-right"></i> Switch Account
          </a>
        </div>`;
    },

    adminSidebarHTML(active) {
      const items = [
        { key: 'dashboard', label: 'Dashboard', icon: 'bi-speedometer2', href: 'dashboard.html' },
        { key: 'users', label: 'Users', icon: 'bi-people', href: 'users.html', count: 'users' },
        { key: 'categories', label: 'Categories', icon: 'bi-tags', href: 'categories.html', count: 'categories' },
        { key: 'outfits', label: 'Outfits', icon: 'bi-columns-gap', href: 'outfits.html', count: 'outfits' },
        { key: 'analytics', label: 'Analytics & Settings', icon: 'bi-bar-chart-line', href: 'analytics.html' }
      ];
      return `
        <a href="../index.html" class="ss-brand ss-brand-light mb-1 px-2">
          <span class="ss-brand-mark">S</span>
          <span>StyleSync</span>
        </a>
        <div class="px-2 mb-2">
          <span class="admin-badge"><i class="bi bi-shield-lock"></i> Admin Atelier</span>
        </div>
        <div class="ss-sidebar-label">Management</div>
        ${items
          .map(
            (i) => `
          <a href="${i.href}" class="ss-sidebar-link ${active === i.key ? 'active' : ''}">
            <i class="bi ${i.icon}"></i>
            <span>${i.label}</span>
            ${i.count ? `<span class="ss-sidebar-count" data-count="${i.count}">0</span>` : ''}
          </a>`
          )
          .join('')}
        <div class="ss-sidebar-label">Switch View</div>
        <a href="../dashboard.html" class="ss-sidebar-link"><i class="bi bi-person-workspace"></i><span>User Studio</span></a>
        <a href="../index.html" class="ss-sidebar-link"><i class="bi bi-globe"></i><span>Live Website</span></a>
        <div class="ss-sidebar-footer mt-auto">
          <div class="d-flex align-items-center gap-2 mb-2">
            <img src="../assets/images/avatar-admin.jpg" alt="Admin" class="ss-avatar border-secondary">
            <div class="min-w-0 text-white">
              <div class="fw-semibold small text-truncate">Julian Mercer</div>
              <div style="font-size:0.7rem;color:rgba(232,223,211,0.65);">Fashion Director</div>
            </div>
          </div>
          <a href="../auth.html" class="btn-ss btn-ss-outline-light btn-ss-sm w-100">
            <i class="bi bi-box-arrow-left"></i> Sign Out
          </a>
        </div>`;
    }
  };

  global.StyleSyncUI = UI;

  document.addEventListener('DOMContentLoaded', () => {
    UI.initScrollReveal();
    UI.initNavbarScroll();
    UI.bindGlobalOutfitActions();
  });
})(window);
