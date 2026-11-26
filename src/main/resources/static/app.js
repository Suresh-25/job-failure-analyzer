// ===== Settings =====
const API = "/api";

const STAGES = {
  APPLIED: "Applied",
  SCREENING: "Screening / HR Call",
  TECHNICAL: "Technical Interview",
  FINAL_ROUND: "Final Round",
  OFFER: "Offer"
};

const OUTCOMES = {
  PENDING: "Pending",
  NO_RESPONSE: "No response",
  REJECTED: "Rejected",
  ACCEPTED: "Accepted"
};

let applications = []; // list currently shown in the table

// ===== Helpers =====

// Stops weird characters (like <script>) in user text from breaking the page
function esc(text) {
  if (text === null || text === undefined) return "";
  return String(text)
    .replace(/&/g, "&amp;")
    .replace(/</g, "&lt;")
    .replace(/>/g, "&gt;")
    .replace(/"/g, "&quot;");
}

// Builds <option> tags from an object like STAGES
function optionsHtml(map, selected) {
  return Object.entries(map)
    .map(([value, label]) =>
      `<option value="${value}" ${value === selected ? "selected" : ""}>${label}</option>`)
    .join("");
}

// One place for all calls to the backend
async function callApi(path, options) {
  const response = await fetch(API + path, options);
  if (!response.ok) {
    throw new Error("Server returned " + response.status);
  }
  if (response.status === 204) return null; // DELETE returns nothing
  return response.json();
}

function todayString() {
  return new Date().toISOString().slice(0, 10); // yyyy-mm-dd
}

// ===== Show the table =====

async function loadApplications() {
  applications = await callApi("/applications");
  applications.sort((a, b) => b.id - a.id); // newest first
  renderTable();
}

function renderTable() {
  document.getElementById("count").textContent = "(" + applications.length + ")";

  if (applications.length === 0) {
    document.getElementById("rows").innerHTML =
      `<tr><td colspan="7" class="empty">No applications yet. Add your first one above 👆</td></tr>`;
    return;
  }

  document.getElementById("rows").innerHTML = applications.map(app => `
    <tr data-id="${app.id}">
      <td class="company">${esc(app.companyName)}</td>
      <td>${esc(app.jobTitle)}</td>
      <td class="muted">${esc(app.appliedDate)}</td>
      <td>
        <select class="stage-pill" data-field="stageReached">${optionsHtml(STAGES, app.stageReached)}</select>
      </td>
      <td>
        <select class="outcome-${app.outcome}" data-field="outcome">${optionsHtml(OUTCOMES, app.outcome)}</select>
      </td>
      <td class="muted">${esc(app.notes)}</td>
      <td><button class="btn-delete" data-action="delete">Delete</button></td>
    </tr>
  `).join("");
}

// ===== Show the analysis =====

async function loadAnalysis() {
  const r = await callApi("/analysis");

  // 1) Stat tiles
  document.getElementById("summary").innerHTML = `
    <div class="stat stat-total">
      <span class="stat-num">${r.totalApplications}</span>
      <span class="stat-label">Applications submitted</span>
    </div>
    <div class="stat stat-none">
      <span class="stat-num">${r.noResponse}</span>
      <span class="stat-label">No response</span>
    </div>
    <div class="stat stat-rejected">
      <span class="stat-num">${r.rejectedBeforeInterview}</span>
      <span class="stat-label">Rejected before interview</span>
    </div>
    <div class="stat stat-pending">
      <span class="stat-num">${r.pending}</span>
      <span class="stat-label">Still pending</span>
    </div>`;

  // 2) Funnel bars
  const max = Math.max(1, ...r.funnel.map(f => f.count));
  document.getElementById("funnel").innerHTML = r.funnel.map((f, index) => {
    const width = Math.max(4, (f.count / max) * 100);
    const isBottleneck = f.stage === r.bottleneck;
    const rate = index === 0 ? "" : `<span class="funnel-rate">${f.conversionPercent}% convert</span>`;
    const badge = isBottleneck ? `<span class="badge">⚠ Bottleneck</span>` : "";
    return `
      <div class="funnel-row">
        <div class="funnel-label">${esc(f.stage)} ${rate} ${badge}</div>
        <div class="funnel-track">
          <div class="funnel-bar ${isBottleneck ? "bottleneck" : ""}" style="width:${width}%">${f.count}</div>
        </div>
      </div>`;
  }).join("");

  // 3) Insight box
  const tips = r.suggestions.map(s => `<li>${esc(s)}</li>`).join("");
  document.getElementById("insight").innerHTML = `
    <div class="insight">
      <div class="insight-head">💡 Insight</div>
      <p class="insight-text">${esc(r.insight)}</p>
      <p class="insight-meta">Bottleneck stage: <b>${esc(r.bottleneck)}</b></p>
      ${tips ? "<ul>" + tips + "</ul>" : ""}
    </div>`;
}

async function refreshAll() {
  try {
    await loadApplications();
    await loadAnalysis();
  } catch (err) {
    document.getElementById("summary").innerHTML =
      `<p class="error">Could not reach the backend. Is the Spring Boot app running? (${esc(err.message)})</p>`;
  }
}

// ===== Add a new application =====

async function addApplication() {
  const errorBox = document.getElementById("formError");
  errorBox.textContent = "";

  const body = {
    companyName: document.getElementById("companyName").value.trim(),
    jobTitle: document.getElementById("jobTitle").value.trim(),
    appliedDate: document.getElementById("appliedDate").value || todayString(),
    stageReached: document.getElementById("stageReached").value,
    outcome: document.getElementById("outcome").value,
    notes: document.getElementById("notes").value.trim()
  };

  if (!body.companyName || !body.jobTitle) {
    errorBox.textContent = "Company and Job title are required.";
    return;
  }

  try {
    await callApi("/applications", {
      method: "POST",
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(body)
    });
    document.getElementById("companyName").value = "";
    document.getElementById("jobTitle").value = "";
    document.getElementById("notes").value = "";
    await refreshAll();
  } catch (err) {
    errorBox.textContent = "Could not add application: " + err.message;
  }
}

// ===== Update stage/outcome, delete =====

async function updateField(id, field, value) {
  const app = applications.find(a => a.id === id);
  app[field] = value;

  // We send the WHOLE object because PUT replaces everything.
  await callApi("/applications/" + id, {
    method: "PUT",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(app)
  });
  renderTable();        // re-draw so the pill color changes
  await loadAnalysis(); // numbers changed, so refresh the analysis
}

async function deleteApplication(id) {
  if (!confirm("Delete this application?")) return;
  await callApi("/applications/" + id, { method: "DELETE" });
  await refreshAll();
}

// ===== Wire up the page =====

document.getElementById("stageReached").innerHTML = optionsHtml(STAGES, "APPLIED");
document.getElementById("outcome").innerHTML = optionsHtml(OUTCOMES, "PENDING");
document.getElementById("appliedDate").value = todayString();

document.getElementById("addBtn").addEventListener("click", addApplication);

// One listener for the whole table (works for rows added later too)
document.getElementById("rows").addEventListener("change", event => {
  const select = event.target.closest("select[data-field]");
  if (!select) return;
  const id = Number(select.closest("tr").dataset.id);
  updateField(id, select.dataset.field, select.value)
    .catch(err => alert("Could not update: " + err.message));
});

document.getElementById("rows").addEventListener("click", event => {
  const button = event.target.closest("button[data-action='delete']");
  if (!button) return;
  deleteApplication(Number(button.closest("tr").dataset.id))
    .catch(err => alert("Could not delete: " + err.message));
});

refreshAll();