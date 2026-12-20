const { app, BrowserWindow, ipcMain, desktopCapturer, safeStorage } = require('electron');
const path = require('path');
let win;
let encryptedKey = null;

function createWindow() {
  win = new BrowserWindow({
    width: 390, height: 590, minWidth: 340, minHeight: 440,
    alwaysOnTop: true, frame: false, resizable: true,
    backgroundColor: '#101522',
    webPreferences: { preload: path.join(__dirname, 'preload.js'), contextIsolation: true, nodeIntegration: false }
  });
  win.loadFile('index.html');
}
app.whenReady().then(createWindow);
app.on('window-all-closed', () => { if (process.platform !== 'darwin') app.quit(); });
ipcMain.on('window:minimize', () => win?.minimize());
ipcMain.on('window:close', () => win?.close());
ipcMain.handle('screen:capture', async () => {
  const sources = await desktopCapturer.getSources({ types: ['screen'], thumbnailSize: { width: 1600, height: 1000 } });
  if (!sources.length) throw new Error('Не знайдено екран для знімка.');
  return sources[0].thumbnail.toDataURL();
});
ipcMain.handle('key:save', async (_event, key) => {
  if (!safeStorage.isEncryptionAvailable()) throw new Error('Захищене збереження недоступне на цьому пристрої.');
  encryptedKey = safeStorage.encryptString(String(key || ''));
  return true;
});
ipcMain.handle('key:get', async () => encryptedKey ? safeStorage.decryptString(encryptedKey) : '');
