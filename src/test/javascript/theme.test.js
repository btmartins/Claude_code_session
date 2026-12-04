const { loadApp } = require('./setup/loadApp');

const THEME_KEY = 'ops-dashboard.theme';

function currentTheme(document) {
  return document.documentElement.getAttribute('data-theme');
}

beforeEach(() => {
  window.localStorage.clear();
  document.documentElement.removeAttribute('data-theme');
});

describe('theme toggle (TODO-231)', () => {
  test('AC-1/AC-2: the header toggle switches the data-theme on <html> and its label names the next theme', async () => {
    const { document } = await loadApp();
    const toggle = document.getElementById('theme-toggle');
    expect(document.getElementById('app-header').contains(toggle)).toBe(true);

    expect(currentTheme(document)).toBe('dark');
    expect(toggle.textContent).toMatch(/light/i);

    toggle.click();
    expect(currentTheme(document)).toBe('light');
    expect(toggle.textContent).toMatch(/dark/i);

    toggle.click();
    expect(currentTheme(document)).toBe('dark');
  });

  test('AC-3: the choice is persisted in localStorage and restored on load', async () => {
    const first = await loadApp();
    first.document.getElementById('theme-toggle').click();
    expect(window.localStorage.getItem(THEME_KEY)).toBe('light');

    document.documentElement.removeAttribute('data-theme');
    const second = await loadApp();
    expect(currentTheme(second.document)).toBe('light');
    expect(second.document.getElementById('theme-toggle').textContent).toMatch(/dark/i);
  });

  test('AC-4: with nothing stored the default is dark, whatever the OS setting', async () => {
    const original = window.matchMedia;
    window.matchMedia = (query) => ({ matches: /light/.test(query), media: query });
    try {
      window.localStorage.setItem(THEME_KEY, 'not-a-theme');
      const { document } = await loadApp();
      expect(currentTheme(document)).toBe('dark');
    } finally {
      window.matchMedia = original;
    }
  });
});
