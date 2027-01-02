// Playwright check of the listening page: 3 buttons + 1 note per sound, a « bof » survives a reload,
// « Copier mes notes » gives the right text. Usage: node page.test.js (builds the page from essai.json).
const { chromium } = require('playwright');
const { execFileSync } = require('child_process');
const fs = require('fs');
const os = require('os');
const path = require('path');

const here = __dirname;
const dir = fs.mkdtempSync(path.join(os.tmpdir(), 'page-test-'));
execFileSync('python3', [path.join(here, '..', 'page.py'), path.join(here, 'essai.json'), dir]);
const url = 'file://' + path.join(dir, 'page.html');

function check(ok, what) {
  if (!ok) { console.error('ÉCHEC: ' + what); process.exitCode = 1; } else console.log('ok: ' + what);
}

(async () => {
  const browser = await chromium.launch();
  const ctx = await browser.newContext({ viewport: { width: 400, height: 900 } });
  const page = await ctx.newPage();
  page.on('pageerror', e => check(false, 'erreur JS: ' + e.message));
  await page.goto(url);
  const cards = await page.locator('.son').count();
  check(cards === 3, `3 sons (vu ${cards})`);
  for (let i = 0; i < cards; i++) {
    const c = page.locator('.son').nth(i);
    const labels = await c.locator('.pick button').allTextContents();
    check(JSON.stringify(labels) === '["garder","bof","non"]', `son ${i}: 3 boutons ${labels}`);
    check(await c.locator('input.note').count() === 1, `son ${i}: 1 note`);
  }
  await page.locator('[data-cle="dubstep-a"] button[data-v="bof"]').click();
  await page.locator('#note-dubstep-b').fill('trop aigu');
  await page.reload();
  check(await page.locator('[data-cle="dubstep-a"] button[data-v="bof"]').getAttribute('aria-pressed') === 'true',
        '« bof » toujours là après rechargement');
  check(await page.locator('#note-dubstep-b').inputValue() === 'trop aigu', 'note gardée après rechargement');
  await page.locator('#copier').click();
  const text = await page.locator('#notes-texte').inputValue();
  const want = "Notes d'écoute : essai\n" +
    'Dubstep : Avant (synthé maison) = pas écouté ; A (pluck échantillonné) = bof ; ' +
    'B (harpe sur plusieurs) = pas écouté : « trop aigu »';
  check(text === want, 'texte copié exact:\n' + text);
  const overflow = await page.evaluate(() => document.documentElement.scrollWidth > window.innerWidth);
  check(!overflow, 'pas de défilement horizontal à 400 px');
  await browser.close();
  fs.rmSync(dir, { recursive: true, force: true });
})();
