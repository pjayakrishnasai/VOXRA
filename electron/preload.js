const { contextBridge, ipcRenderer } = require('electron');

contextBridge.exposeInMainWorld('voxra_api', {
  sendAction: (channel, data) => {
    const validChannels = ['toMain'];
    if (validChannels.includes(channel)) {
      ipcRenderer.send(channel, data);
    }
  }
});
