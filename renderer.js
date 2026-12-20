const $ = id => document.getElementById(id);
$('min').onclick = () => window.ihelp.minimize();
$('close').onclick = () => window.ihelp.close();
$('save').onclick = async () => {
  const key = $('key').value.trim();
  if (!key) return setResult('Спочатку встав API key.');
  try { await window.ihelp.saveKey(key); setResult('Ключ збережено на цьому ПК.'); $('key').value=''; }
  catch(e) { setResult(e.message); }
};
$('scan').onclick = async () => {
  setResult('Зчитую видимий екран…');
  try {
    const image = await window.ihelp.captureScreen();
    $('question').dataset.screen = image;
    setResult('Знімок готовий. Натисни «Запитати AI», щоб отримати пояснення.');
  } catch(e) { setResult(e.message); }
};
$('ask').onclick = async () => {
  const question = $('question').value.trim();
  const image = $('question').dataset.screen;
  if (!question && !image) return setResult('Напиши запитання або зчитай екран.');
  const key = await window.ihelp.getKey();
  if (!key) return setResult('Додай OpenAI API key у налаштуваннях.');
  setResult('AI аналізує запит…');
  try {
    const content = [];
    if (question) content.push({type:'input_text', text:question});
    if (image) content.push({type:'input_image', image_url:image});
    content.push({type:'input_text', text:'Поясни українською. Якщо це навчальний приклад, покажи зрозумілі кроки та перевірку відповіді. Якщо на зображенні кілька завдань, уточни або розбери їх послідовно.'});
    const response = await fetch('https://api.openai.com/v1/responses', {
      method:'POST', headers:{'Content-Type':'application/json','Authorization':'Bearer '+key},
      body:JSON.stringify({model:'gpt-4.1-mini',input:[{role:'user',content}]})
    });
    const data = await response.json();
    if (!response.ok) throw new Error(data.error?.message || 'Помилка запиту до AI.');
    const answer = data.output?.flatMap(x=>x.content||[]).filter(x=>x.type==='output_text').map(x=>x.text).join('\n') || 'AI не повернув текстову відповідь.';
    setResult(answer);
  } catch(e) { setResult('Помилка: '+e.message); }
};
function setResult(text) { $('result').textContent = text; }