const state = {
  machines: new Map(),
  selectedMachine: "CS879",
  socket: null
};

const machineGrid = document.querySelector("#machineGrid");
const machineTabs = document.querySelector("#machineTabs");
const historyRows = document.querySelector("#historyRows");
const historyTitle = document.querySelector("#historyTitle");
const socketState = document.querySelector("#socketState");
const clock = document.querySelector("#clock");

function formatNumber(value, digits = 1) {
  if (value === null || value === undefined || Number.isNaN(Number(value))) {
    return "-";
  }
  return Number(value).toFixed(digits);
}

function formatTime(value) {
  if (!value) {
    return "pending";
  }
  return new Intl.DateTimeFormat(undefined, {
    hour: "2-digit",
    minute: "2-digit",
    second: "2-digit"
  }).format(new Date(value));
}

function escapeHtml(value) {
  return String(value ?? "")
    .replaceAll("&", "&amp;")
    .replaceAll("<", "&lt;")
    .replaceAll(">", "&gt;")
    .replaceAll('"', "&quot;")
    .replaceAll("'", "&#039;");
}

async function fetchJson(path) {
  const response = await fetch(path, { headers: { Accept: "application/json" } });
  if (!response.ok) {
    throw new Error(`${response.status} ${response.statusText}`);
  }
  return response.json();
}

async function loadMachines() {
  const machines = await fetchJson("/api/machines");
  state.machines.clear();
  machines.forEach((summary) => state.machines.set(summary.machine.id, summary));
  if (!state.machines.has(state.selectedMachine) && machines.length > 0) {
    state.selectedMachine = machines[0].machine.id;
  }
  renderMachines();
  renderTabs();
  await loadHistory();
}

async function loadHistory() {
  if (!state.selectedMachine) {
    renderHistory([]);
    return;
  }
  const page = await fetchJson(`/api/machines/${encodeURIComponent(state.selectedMachine)}/readings?size=12`);
  renderHistory(page.content ?? []);
}

function renderMachines() {
  const cards = Array.from(state.machines.values()).map((summary) => {
    const latest = summary.latestReading;
    const status = summary.status;
    const connected = status.connected;
    const running = latest?.running ?? false;
    const alarm = latest?.alarm1 || latest?.alarm2;
    const temp = latest?.temperature ?? null;
    const badgeClass = alarm ? "bad" : connected ? "ok" : status.consecutiveFailures > 0 ? "warn" : "";
    const runClass = running ? "good" : "";
    const alarmText = alarm ? "ACTIVE" : "Clear";
    const alarmClass = alarm ? "alarm" : "";
    return `
      <article class="machine-card">
        <div class="machine-top">
          <div>
            <div class="machine-name">${escapeHtml(summary.machine.id)}</div>
            <div class="eyebrow">Port ${escapeHtml(summary.machine.port)}</div>
          </div>
          <div class="status-stack">
            <span class="state-badge ${badgeClass}">${connected ? "Connected" : "Disconnected"}</span>
            <span class="state-badge ${status.simulated ? "warn" : ""}">${status.simulated ? "Simulated" : "Modbus"}</span>
          </div>
        </div>
        <div class="machine-visual ${running ? "running" : ""}" aria-hidden="true"></div>
        <div class="metric-grid">
          <div class="metric">
            <div class="metric-label">Run</div>
            <div class="metric-value ${runClass}">${running ? "ON" : "OFF"}</div>
          </div>
          <div class="metric">
            <div class="metric-label">Alarms</div>
            <div class="metric-value ${alarmClass}">${alarmText}</div>
          </div>
          <div class="metric">
            <div class="metric-label">Velocity</div>
            <div class="metric-value">${formatNumber(latest?.velocity, 2)} m/min</div>
          </div>
          <div class="metric">
            <div class="metric-label">Temperature</div>
            <div class="metric-value ${temp > 70 ? "hot" : ""}">${formatNumber(temp, 1)} C</div>
          </div>
          <div class="metric">
            <div class="metric-label">Total</div>
            <div class="metric-value">${latest?.totalCounter ?? 0}</div>
          </div>
          <div class="metric">
            <div class="metric-label">Daily</div>
            <div class="metric-value">${latest?.dailyCounter ?? 0}</div>
          </div>
        </div>
        <div class="status-line">
          <span>${escapeHtml(status.lastError ?? "OK")}</span>
          <span>${formatTime(latest?.recordedAt)}</span>
        </div>
      </article>
    `;
  });
  machineGrid.innerHTML = cards.join("");
}

function renderTabs() {
  machineTabs.innerHTML = Array.from(state.machines.keys()).map((id) => `
    <button type="button" class="tab-button ${id === state.selectedMachine ? "active" : ""}" data-machine="${escapeHtml(id)}">
      ${escapeHtml(id)}
    </button>
  `).join("");
}

function renderHistory(readings) {
  historyTitle.textContent = `${state.selectedMachine} Samples`;
  if (readings.length === 0) {
    historyRows.innerHTML = `<tr><td colspan="9" class="empty-row">No samples yet</td></tr>`;
    return;
  }
  historyRows.innerHTML = readings.map((reading) => `
    <tr>
      <td>${formatTime(reading.recordedAt)}</td>
      <td>${escapeHtml(reading.machineId)}</td>
      <td>${reading.running ? "ON" : "OFF"}</td>
      <td>${reading.alarm1 ? "ACTIVE" : "Clear"}</td>
      <td>${reading.alarm2 ? "ACTIVE" : "Clear"}</td>
      <td>${reading.totalCounter}</td>
      <td>${reading.dailyCounter}</td>
      <td>${formatNumber(reading.velocity, 2)}</td>
      <td>${formatNumber(reading.temperature, 1)}</td>
    </tr>
  `).join("");
}

function setSocketState(label, className) {
  socketState.textContent = label;
  socketState.className = `connection-pill ${className ?? ""}`;
}

function connectSocket() {
  const scheme = location.protocol === "https:" ? "wss" : "ws";
  const socket = new WebSocket(`${scheme}://${location.host}/ws`);
  state.socket = socket;

  socket.addEventListener("open", () => {
    setSocketState("Connecting", "");
    socket.send("CONNECT\naccept-version:1.2\nheart-beat:10000,10000\n\n\0");
  });

  socket.addEventListener("message", (event) => {
    String(event.data).split("\0").filter(Boolean).forEach(handleStompFrame);
  });

  socket.addEventListener("close", () => {
    setSocketState("Offline", "disconnected");
    window.setTimeout(connectSocket, 3000);
  });

  socket.addEventListener("error", () => {
    setSocketState("Socket Error", "disconnected");
  });
}

function handleStompFrame(frame) {
  if (frame.startsWith("CONNECTED")) {
    setSocketState("Live", "connected");
    Array.from(state.machines.keys()).forEach((machineId, index) => {
      state.socket.send(`SUBSCRIBE\nid:machine-${index}\ndestination:/topic/machines/${machineId}\n\n\0`);
    });
    return;
  }
  if (!frame.startsWith("MESSAGE")) {
    return;
  }
  const separator = frame.indexOf("\n\n");
  if (separator < 0) {
    return;
  }
  const payload = JSON.parse(frame.slice(separator + 2));
  const machineId = payload.reading.machineId;
  const existing = state.machines.get(machineId);
  if (!existing) {
    return;
  }
  state.machines.set(machineId, {
    ...existing,
    status: payload.status,
    latestReading: payload.reading
  });
  renderMachines();
  if (machineId === state.selectedMachine) {
    loadHistory().catch(showLoadError);
  }
}

function showLoadError(error) {
  setSocketState("API Error", "disconnected");
  historyRows.innerHTML = `<tr><td colspan="9" class="empty-row">${escapeHtml(error.message)}</td></tr>`;
}

machineTabs.addEventListener("click", (event) => {
  const button = event.target.closest("button[data-machine]");
  if (!button) {
    return;
  }
  state.selectedMachine = button.dataset.machine;
  renderTabs();
  loadHistory().catch(showLoadError);
});

window.setInterval(() => {
  clock.textContent = formatTime(new Date().toISOString());
}, 1000);

loadMachines()
  .then(connectSocket)
  .catch(showLoadError);
