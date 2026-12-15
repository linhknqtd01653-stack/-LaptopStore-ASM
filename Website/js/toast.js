(function (global) {
  const PENDING_KEY = "laptopstore_pending_toast";
  const MAX_VISIBLE = 4;
  const DEFAULT_DURATION = 3200;
  const DEDUPE_MS = 450;

  let lastShown = { key: "", time: 0 };

  const ICONS = {
    success: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/><path d="m9 11 3 3L22 4"/></svg>`,
    error: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="10"/><path d="m15 9-6 6"/><path d="m9 9 6 6"/></svg>`,
    warning: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="m21.73 18-8-14a2 2 0 0 0-3.48 0l-8 14A2 2 0 0 0 4 21h16a2 2 0 0 0 1.73-3Z"/><path d="M12 9v4"/><path d="M12 17h.01"/></svg>`,
    info: `<svg viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="10"/><path d="M12 16v-4"/><path d="M12 8h.01"/></svg>`
  };

  function normalizeType(type) {
    if (type === "success" || type === "error" || type === "warning" || type === "info") {
      return type;
    }
    return "info";
  }

  function ensureContainer() {
    let container = document.getElementById("toast-container");
    if (!container && document.body) {
      container = document.createElement("div");
      container.id = "toast-container";
      container.className = "toast-container";
      container.setAttribute("aria-live", "polite");
      container.setAttribute("aria-atomic", "false");
      document.body.appendChild(container);
    }
    return container;
  }

  function removeToast(toastEl) {
    if (!toastEl || toastEl.dataset.closing === "true") return;
    toastEl.dataset.closing = "true";
    toastEl.classList.remove("show");
    toastEl.classList.add("hide");
    window.setTimeout(() => {
      if (toastEl.parentNode) {
        toastEl.parentNode.removeChild(toastEl);
      }
    }, 260);
  }

  function show(message, type = "info", options = {}) {
    const cleanMsg = String(message || "").trim();
    if (!cleanMsg) return null;

    const safeType = normalizeType(type);
    const duration = typeof options.duration === "number" ? options.duration : DEFAULT_DURATION;
    const key = `${safeType}::${cleanMsg}`;
    const now = Date.now();

    if (lastShown.key === key && now - lastShown.time < DEDUPE_MS) {
      return null;
    }
    lastShown = { key, time: now };

    const container = ensureContainer();
    if (!container) return null;

    while (container.children.length >= MAX_VISIBLE) {
      container.removeChild(container.firstElementChild);
    }

    const toast = document.createElement("div");
    toast.className = `toast toast-${safeType}`;
    toast.setAttribute("role", safeType === "error" ? "alert" : "status");

    const iconSpan = document.createElement("span");
    iconSpan.className = "toast-icon";
    iconSpan.innerHTML = ICONS[safeType];

    const bodyDiv = document.createElement("div");
    bodyDiv.className = "toast-message";
    bodyDiv.textContent = cleanMsg;

    const closeBtn = document.createElement("button");
    closeBtn.type = "button";
    closeBtn.className = "toast-close";
    closeBtn.setAttribute("aria-label", "Đóng thông báo");
    closeBtn.textContent = "×";

    toast.appendChild(iconSpan);
    toast.appendChild(bodyDiv);
    toast.appendChild(closeBtn);

    let timerId = null;
    let remaining = duration;
    let startedAt = Date.now();

    function startTimer() {
      if (duration <= 0) return;
      startedAt = Date.now();
      timerId = window.setTimeout(() => removeToast(toast), remaining);
    }

    function pauseTimer() {
      if (timerId !== null) {
        window.clearTimeout(timerId);
        timerId = null;
        remaining = Math.max(400, remaining - (Date.now() - startedAt));
      }
    }

    closeBtn.addEventListener("click", () => {
      if (timerId !== null) window.clearTimeout(timerId);
      removeToast(toast);
    });

    toast.addEventListener("mouseenter", pauseTimer);
    toast.addEventListener("mouseleave", startTimer);

    container.appendChild(toast);
    void toast.offsetWidth;
    toast.classList.add("show");
    startTimer();
    return toast;
  }

  function queueNextPage(message, type = "info") {
    try {
      sessionStorage.setItem(PENDING_KEY, JSON.stringify({ message: String(message || ""), type: normalizeType(type) }));
    } catch (e) {
      // Ignore storage restriction
    }
  }

  function flushPending() {
    try {
      const raw = sessionStorage.getItem(PENDING_KEY);
      if (!raw) return;
      sessionStorage.removeItem(PENDING_KEY);
      const data = JSON.parse(raw);
      if (data && data.message) {
        show(data.message, data.type || "info");
      }
    } catch (e) {
      // Ignore invalid pending toast
    }
  }

  document.addEventListener("DOMContentLoaded", flushPending);

  global.LaptopStoreToast = {
    show,
    success: (msg, opts) => show(msg, "success", opts),
    error: (msg, opts) => show(msg, "error", opts),
    warning: (msg, opts) => show(msg, "warning", opts),
    info: (msg, opts) => show(msg, "info", opts),
    queueNextPage,
    flushPending
  };
})(window);
