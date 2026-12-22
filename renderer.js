const $ = id => document.getElementById(id);
$('min').onclick = () => window.ihelp.minimize();
$('close').onclick = () => window.ihelp.close();

const defaults = { panel: '#151e2e', border: '#8064ed' };
function applyTheme(panel, border) {
  document.documentElement.style.setProperty('--panel-color', panel);
  document.documentElement.style.setProperty('--border-color', border);
  $('panelColor').value = panel;
  $('borderColor').value = border;
}
function loadTheme() {
  let saved = {};
  try { saved = JSON.parse(localStorage.getItem('ihelp-theme') || '{}'); } catch {}
  applyTheme(saved.panel || defaults.panel, saved.border || defaults.border);
}
function saveTheme() {
  const theme = { panel: $('panelColor').value, border: $('borderColor').value };
  applyTheme(theme.panel, theme.border);
  localStorage.setItem('ihelp-theme', JSON.stringify(theme));
}
$('panelColor').addEventListener('input', saveTheme);
$('borderColor').addEventListener('input', saveTheme);
$('resetTheme').onclick = () => { applyTheme(defaults.panel, defaults.border); localStorage.removeItem('ihelp-theme'); };
loadTheme();

$('save').onclick = async () => {
  const key = $('key').value.trim();
  if (!key) return setResult('Спочатку встав API key.');
  try { await window.ihelp.saveKey(key); setResult('Ключ збережено на цьому ПК.'); $('key').value=''; }
  catch(e) { setResult(e.message); }
};
$('scan').onclick = async () => {
  setStatus('Зчитую екран…');
  try {
    const image = await window.ihelp.captureScreen();
    $('question').dataset.screen = image;
    setStatus('Знімок готовий. Натисни «Запитати AI».');
  } catch(e) { setStatus('Не вдалося зчитати екран.'); setResult(e.message); }
};
$('ask').onclick = async () => {
  const question = $('question').value.trim();
  const image = $('question').dataset.screen;
  if (!question && !image) return setResult('Напиши запитання або спочатку зчитай екран.');
  const key = await window.ihelp.getKey();
  if (!key) return setResult('Додай OpenAI API key у налаштуваннях AI.');
  setStatus('Думаю…');
  setResult('Аналізую запит і вміст екрана…');
  try {
    const content = [];
    if (question) content.push({type:'input_text', text:question});
    if (image) content.push({type:'input_image', image_url:image});
    content.push({type:'input_text', text:'Відповідай українською, чітко й зрозуміло. Якщо це навчальне завдання, поясни логіку крок за кроком.'});
    const response = await fetch('https://api.openai.com/v1/responses', {
      method:'POST', headers:{'Content-Type':'application/json','Authorization':'Bearer '+key},
      body:JSON.stringify({model:'gpt-4.1-mini',input:[{role:'user',content}]})
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error?.message || 'Помилка запиту до AI.');
    const answer = data.output?.flatMap(x=>x.content||[]).filter(x=>x.type==='output_text').map(x=>x.text).join('\n') || 'AI не повернув текстову відповідь.';
    setResult(answer);
    setStatus('Готово');
    delete $('question').dataset.screen;
  } catch(e) { setStatus('Сталася помилка'); setResult('Помилка: '+e.message); }
};
function setResult(text) { $('result').textContent = text; }
function setStatus(text) { $('statusText').textContent = text; }