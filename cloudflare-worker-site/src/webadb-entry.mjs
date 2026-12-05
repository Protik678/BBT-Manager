import { Adb, AdbDaemonTransport } from "@yume-chan/adb";
import AdbWebCredentialStore from "@yume-chan/adb-credential-web";
import { AdbDaemonWebUsbDevice, AdbDaemonWebUsbDeviceManager } from "@yume-chan/adb-daemon-webusb";

const PACKAGE = "com.buildbetter.manager";
const SERVER_NAME = "axeron_server";
const MAX_ATTEMPTS = 3;
const REAPPEAR_MS = 15000;
const QUIET_MS = 15000;
const PROBE_MS = 10000;
const TCP_SWITCH_MS = 5000;
const TCP_ACTIVE_MARK = "__BBT_TCP_ACTIVE=";

function isUsbDrop(e) {
  return e instanceof Error && (e.name === "NetworkError" || /transfer error/i.test(e.message));
}

function isSessionLost(e) {
  return (
    isUsbDrop(e) ||
    (e instanceof Error && (/Unknown command: 48545541/.test(e.message) || /USB connection lost/.test(e.message)))
  );
}

async function reappear(serial) {
  const manager = AdbDaemonWebUsbDeviceManager.BROWSER;
  if (!manager) return undefined;
  const deadline = Date.now() + REAPPEAR_MS;
  while (Date.now() < deadline) {
    await new Promise((r) => setTimeout(r, 500));
    const devices = await manager.getDevices();
    const found = devices.find((d) => d.serial === serial);
    if (found) return found;
  }
  return undefined;
}

export function createWebAdbController(callbacks) {
  const { onLog, onStateChange, onDeviceBusy } = callbacks;
  let adb = undefined;
  let selected = undefined;

  async function probe(device) {
    const reset = device.disconnected.then(() => {
      throw new Error("USB connection lost");
    });
    const timeout = new Promise((_, reject) =>
      setTimeout(() => reject(new Error("USB connection lost: the phone stopped answering")), PROBE_MS),
    );
    await Promise.race([device.subprocess.noneProtocol.spawnWaitText("echo ok"), reset, timeout]);
  }

  async function open(device, attempt = 1) {
    let candidate;
    try {
      let connection;
      try {
        connection = await device.connect();
      } catch (e) {
        if (!(e instanceof AdbDaemonWebUsbDevice.DeviceBusyError)) throw e;
        await device.raw.close().catch(() => {});
        try {
          connection = await device.connect();
        } catch (again) {
          if (!(again instanceof AdbDaemonWebUsbDevice.DeviceBusyError)) throw again;
          onLog(
            "Another program holds this phone's ADB interface (adb server, Android Studio, scrcpy, or another browser tab). Close it or run `adb kill-server`, then try again.",
          );
          onDeviceBusy(true);
          onStateChange("failed", "");
          return false;
        }
      }

      onLog("Waiting for you to allow USB debugging on the device...");
      const transport = await AdbDaemonTransport.authenticate({
        serial: device.serial,
        connection,
        credentialStore: new AdbWebCredentialStore("BBT Manager Web"),
      });
      candidate = new Adb(transport);
      await probe(candidate);

      adb = candidate;
      const name = device.name || device.serial || "Android Device";
      onLog(`Connected to ${name}`);
      onStateChange("connected", name);

      transport.disconnected.then(() => {
        if (!adb || adb.transport !== transport) return;
        adb = undefined;
        onLog("Device disconnected.");
        onStateChange("idle", "");
      });
      return true;
    } catch (e) {
      await candidate?.close().catch(() => {});
      if (adb === candidate) adb = undefined;
      await device.raw.close().catch(() => {});

      if (isSessionLost(e) && attempt < MAX_ATTEMPTS) {
        onLog(
          `Connection reset (${e.message || e}). Phones often restart USB debugging right after Allow; waiting for device...`,
        );
        const again = await reappear(device.serial);
        if (again) {
          selected = again;
          onLog(`Reconnecting (attempt ${attempt + 1} of ${MAX_ATTEMPTS})...`);
          return open(again, attempt + 1);
        }
        onLog("The device did not come back. Unplug and replug the cable, unlock the phone, and click Connect again.");
      } else if (isSessionLost(e)) {
        onLog(`Connection kept resetting (${e.message || e}). Try another USB cable/port, then press Connect again.`);
      } else {
        onLog(`Connect failed: ${e?.message || e}`);
      }
      onStateChange("failed", "");
      return false;
    }
  }

  async function applyTcpMode(device) {
    const text = await device.subprocess.noneProtocol.spawnWaitText(
      `content call --uri content://${PACKAGE}.server --method getTcpConfig 2>&1; ` +
        `echo ${TCP_ACTIVE_MARK}$(getprop service.adb.tcp.port)`,
    );
    const mode = text.match(/tcp_mode=(true|false)/)?.[1];
    const port = Number(text.match(/tcp_port=(\d+)/)?.[1]) || undefined;
    const activePort = Number(text.match(new RegExp(`${TCP_ACTIVE_MARK}(\\d+)`))?.[1]) || undefined;
    onLog(`TCP mode ${mode ?? "?"}, configured port ${port ?? "?"}, ADB TCP port ${activePort ?? "none"}`);

    if (mode !== "true" || !port || port < 1024 || port > 65535) {
      onLog(mode === undefined ? "Couldn't read BBT Manager TCP config. Staying on USB." : "TCP mode is off in BBT Manager. Staying on USB.");
      return "unchanged";
    }
    if (activePort === port) {
      onLog(`ADB is already listening on TCP port ${port}.`);
      return "unchanged";
    }

    onLog(`TCP mode is enabled: switching ADB to TCP port ${port}...`);
    const outcome = await Promise.race([
      device.tcpip.setPort(port).then(
        () => "switched",
        (e) => (/restarting/i.test(String(e?.message ?? e)) ? "switched" : `error: ${e?.message ?? e}`),
      ),
      device.disconnected.then(() => "dropped"),
      new Promise((resolve) => setTimeout(() => resolve("timeout"), TCP_SWITCH_MS)),
    ]);

    if (outcome === "switched" || outcome === "dropped") {
      onLog(`ADB is restarting on TCP port ${port}.`);
      return "switched";
    }
    if (outcome === "timeout") {
      onLog(`TCP switch to port ${port} timed out; continuing over USB.`);
      return "unconfirmed";
    }
    onLog(`Couldn't switch ADB to TCP port ${port} (${outcome.slice(7)}). Staying on USB.`);
    return "unchanged";
  }

  async function switchToTcpFirst(device) {
    let outcome = "unchanged";
    try {
      outcome = await applyTcpMode(device);
    } catch (e) {
      onLog(`Couldn't apply TCP mode (${e?.message || e}). Staying on USB.`);
      return device;
    }
    if (outcome !== "switched") return device;

    await Promise.race([device.disconnected, new Promise((r) => setTimeout(r, TCP_SWITCH_MS))]);
    await device.close().catch(() => {});
    if (adb === device) adb = undefined;

    onLog("Waiting for device to reconnect over USB...");
    const again = selected && (await reappear(selected.serial));
    if (!again) {
      onLog("Phone did not reconnect over USB after TCP switch. Start BBT Manager from TCP Debugging in the app, or replug USB.");
      return undefined;
    }
    selected = again;
    onStateChange("connecting", "");
    const ok = await open(again);
    if (!ok || !adb) return undefined;
    onStateChange("activating", again.name || again.serial);
    return adb;
  }

  return {
    isSupported() {
      return typeof navigator !== "undefined" && "usb" in navigator;
    },
    isConnected() {
      return Boolean(adb);
    },
    async connect() {
      onDeviceBusy(false);
      onStateChange("connecting", "");
      try {
        const manager = AdbDaemonWebUsbDeviceManager.BROWSER;
        if (!manager) {
          onLog("WebUSB is unavailable in this browser/context. Use Chromium over HTTPS or localhost.");
          onStateChange("failed", "");
          return;
        }
        const device = await manager.requestDevice();
        if (!device) {
          onLog("No device selected.");
          onStateChange("idle", "");
          return;
        }
        selected = device;
        onLog(`Selected ${device.name || "Android device"} (${device.serial})`);
        await open(device);
      } catch (e) {
        onLog(`Connect failed: ${e?.message || e}`);
        onStateChange("failed", "");
      }
    },
    async retry() {
      onDeviceBusy(false);
      if (!selected) return this.connect();
      onStateChange("connecting", "");
      onLog("Trying again...");
      await open(selected);
    },
    async disconnect() {
      const current = adb;
      adb = undefined;
      await current?.close().catch(() => {});
      onStateChange("idle", "");
      onLog("Disconnected.");
    },
    async activate(retried = false) {
      if (!adb) {
        onLog("Not connected to any ADB device.");
        onStateChange("failed", "");
        return;
      }
      onStateChange("activating", selected?.name || selected?.serial || "device");
      const device = retried ? adb : await switchToTcpFirst(adb);
      if (!device) {
        onStateChange("failed", "");
        return;
      }
      const shell = device.subprocess.noneProtocol;
      let lost = false;
      const disconnected = device.disconnected.then(() => {
        lost = true;
        throw new Error("USB connection lost");
      });
      disconnected.catch(() => {});
      const step = (work) => Promise.race([work, disconnected]);
      let quiet;
      try {
        onLog(`$ pm path ${PACKAGE}`);
        const pmPath = (await step(shell.spawnWaitText(`pm path ${PACKAGE}`))).trim();
        onLog(pmPath || "(nothing)");
        const apk = pmPath.split("\n")[0]?.replace(/^package:/, "").trim();
        if (!apk) {
          onLog("BBT Manager (com.buildbetter.manager) is not installed on this device.");
          onStateChange("failed", "");
          return;
        }
        const apkDir = apk.substring(0, apk.lastIndexOf("/"));
        const starter = (await step(shell.spawnWaitText(`ls ${apkDir}/lib/*/libaxeron.so`)))
          .trim()
          .split("\n")[0];
        if (!starter || !starter.endsWith("libaxeron.so")) {
          onLog(`Can't find libaxeron.so under ${apkDir}/lib. Try reinstalling BBT Manager.`);
          onStateChange("failed", "");
          return;
        }

        onLog(`$ ${starter}`);
        const proc = await step(shell.spawn(`${starter} 2>&1; echo "__BBT_EXIT=$?"`));
        const reader = proc.output.getReader();
        const decoder = new TextDecoder();
        let pending = "";
        let exitCode;
        let lastOutput = Date.now();
        quiet = setInterval(() => {
          const seconds = Math.round((Date.now() - lastOutput) / 1000);
          if (seconds >= QUIET_MS / 1000) onLog(`(waiting on starter output: ${seconds}s)`);
        }, QUIET_MS);

        while (true) {
          const { done, value } = await step(reader.read());
          if (done) break;
          lastOutput = Date.now();
          pending += decoder.decode(value, { stream: true });
          const parts = pending.split("\n");
          pending = parts.pop() || "";
          for (const raw of parts) {
            const line = raw.replace(/\r$/, "");
            const exit = line.match(/^__BBT_EXIT=(\d+)/);
            if (exit) exitCode = Number(exit[1]);
            else onLog(line);
          }
        }
        clearInterval(quiet);
        if (pending) onLog(pending.replace(/\r$/, ""));

        if (exitCode !== 0) {
          onLog(
            exitCode === undefined
              ? "The starter ended without an exit code."
              : `Starter exited with ${exitCode}.`,
          );
          onStateChange("failed", "");
          return;
        }

        await new Promise((r) => setTimeout(r, 2000));
        onLog(`$ pidof ${SERVER_NAME}`);
        const pid = (await step(shell.spawnWaitText(`pidof ${SERVER_NAME}`))).trim();
        if (pid) {
          onLog(`${SERVER_NAME} is running (PID ${pid}). BBT Manager is now active!`);
          onStateChange("done", selected?.name || selected?.serial || "device");
        } else {
          onLog(`${SERVER_NAME} did not stay running. Open BBT Manager to inspect the activation log.`);
          onStateChange("failed", "");
        }
      } catch (e) {
        clearInterval(quiet);
        if ((lost || isSessionLost(e)) && !retried && selected) {
          onLog(`Connection reset during activation (${e?.message || e}). Reconnecting...`);
          await device.close().catch(() => {});
          if (adb === device) adb = undefined;
          onStateChange("connecting", "");
          const ok = await open(selected);
          if (ok && adb) return this.activate(true);
          return;
        }
        onLog(`Activate failed: ${e?.message || e}`);
        onStateChange("failed", "");
      } finally {
        clearInterval(quiet);
      }
    },
  };
}
