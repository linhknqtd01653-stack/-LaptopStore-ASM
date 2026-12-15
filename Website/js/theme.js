(function (global) {
  const THEME_KEY = "laptopstore_theme";

  function getSavedTheme() {
    try {
      const saved = localStorage.getItem(THEME_KEY);
      return saved === "dark" ? "dark" : "light";
    } catch (e) {
      return "light";
    }
  }

  function applyTheme(theme) {
    const normalized = theme === "dark" ? "dark" : "light";
    document.documentElement.setAttribute("data-theme", normalized);
    try {
      localStorage.setItem(THEME_KEY, normalized);
    } catch (e) {
      // Ignore storage error in restricted mode
    }
    updateToggleButtons(normalized);
    return normalized;
  }

  function updateToggleButtons(theme) {
    const btn = document.getElementById("btn-theme-toggle");
    if (!btn) return;
    const isDark = theme === "dark";
    btn.setAttribute("aria-pressed", String(isDark));
    btn.setAttribute(
      "title",
      isDark ? "Chuyển sang giao diện Sáng (Light Mode)" : "Chuyển sang giao diện Tối (Dark Mode)"
    );
    btn.innerHTML = isDark
      ? `<svg class="theme-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><circle cx="12" cy="12" r="4"/><path d="M12 2v2"/><path d="M12 20v2"/><path d="m4.93 4.93 1.41 1.41"/><path d="m17.66 17.66 1.41 1.41"/><path d="M2 12h2"/><path d="M20 12h2"/><path d="m6.34 17.66-1.41 1.41"/><path d="m19.07 4.93-1.41 1.41"/></svg><span class="theme-label">Sáng</span>`
      : `<svg class="theme-icon" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round" aria-hidden="true"><path d="M12 3a6 6 0 0 0 9 9 9 9 0 1 1-9-9Z"/></svg><span class="theme-label">Tối</span>`;
  }

  function toggleTheme() {
    const current = document.documentElement.getAttribute("data-theme") || getSavedTheme();
    return applyTheme(current === "dark" ? "light" : "dark");
  }

  // Apply immediately in <head> to prevent light/dark flash
  applyTheme(getSavedTheme());

  global.LaptopStoreTheme = {
    THEME_KEY,
    getSavedTheme,
    applyTheme,
    toggleTheme,
    updateToggleButtons
  };
})(window);
