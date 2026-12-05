let bbtCallbackCounter = 0;

export function exec(command, options = {}) {
  return new Promise((resolve, reject) => {
    const name = `bbt_exec_cb_${Date.now()}_${bbtCallbackCounter++}`;
    window[name] = (errno, stdout, stderr) => {
      delete window[name];
      resolve({ errno, stdout, stderr });
    };
    try {
      BBT.exec(command, JSON.stringify(options), name);
    } catch (error) {
      delete window[name];
      reject(error);
    }
  });
}

export function getDeviceInfo() {
  try {
    return JSON.parse(BBT.getDeviceInfo());
  } catch (e) {
    return {};
  }
}

export function getPluginInfo() {
  try {
    return JSON.parse(BBT.getPluginInfo());
  } catch (e) {
    return {};
  }
}

export function getExecutionMode() {
  try {
    return JSON.parse(BBT.getExecutionMode());
  } catch (e) {
    return { mode: "unknown", uid: -1, isRoot: false };
  }
}

export function toast(message) {
  BBT.toast(String(message));
}
