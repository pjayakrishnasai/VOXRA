const { app, BrowserWindow } = require('electron');
const path = require('path');

function createWindow() {
  const win = new BrowserWindow({
    width: 1280,
    height: 720,
    title: "VOXRA AI Studio",
    backgroundColor: '#0A0E17',
    webPreferences: {
      preload: path.join(__file__, '../preload.js'),
      contextIsolation: true,
      nodeIntegration: false
    }
  });

  // Load local Vite dev server stream
  win.loadURL('http://localhost:5173');

  // Open console in debug environments
  // win.webContents.openDevTools();
}

app.whenReady().then(() => {
  createWindow();

  app.on('activate', () => {
    if (BrowserWindow.getAllWindows().length === 0) createWindow();
  });
});

app.on('window-all-closed', () => {
  if (process.platform !== 'darwin') app.quit();
});
