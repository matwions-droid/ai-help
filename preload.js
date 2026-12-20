const { contextBridge, ipcRenderer } = require('electron');
contextBridge.exposeInMainWorld('ihelp', {
  minimize: () => ipcRenderer.send('window:minimize'),
  close: () => ipcRenderer.send('window:close'),
  captureScreen: () => ipcRenderer.invoke('screen:capture'),
  saveKey: key => ipcRenderer.invoke('key:save', key),
  getKey: () => ipcRenderer.invoke('key:get')
});