# I help

Visible Windows desktop study assistant. It stays above other windows, can capture the screen only when you press **Зчитати екран**, and sends the screenshot/question to the OpenAI API for an explanation in Ukrainian.

## Run locally
1. Install Node.js 20 or newer.
2. In this folder run `npm install`.
3. Run `npm start`.
4. Open **Налаштування AI**, add your own OpenAI API key, and save it on this PC.
5. Type a question or press **Зчитати екран**, then press **Запитати AI**.

## Build Windows installer
Run `npm run dist`. GitHub Actions also builds a Windows installer on every push to `main`; download it from the workflow run's **Artifacts** section.

## Privacy
Screen capture happens only after a button press. The screenshot and question are sent to the OpenAI API when you press **Запитати AI**. The API key is stored locally using Electron safeStorage. This is a learning assistant, not a tool for bypassing exams or school assessment rules.