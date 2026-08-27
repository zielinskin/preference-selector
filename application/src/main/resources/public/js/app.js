const state = { users: [], optionTypes: [], options: [], preferences: [], results: [] };

const $ = (selector) => document.querySelector(selector);
const $$ = (selector) => [...document.querySelectorAll(selector)];
const byId = (items, id) => items.find(item => item.id === Number(id));
const optionTypeFor = (option) => byId(state.optionTypes, option?.optionTypeId);
const escapeHtml = (value) => String(value ?? "").replace(/[&<>'"]/g, char => ({ "&": "&amp;", "<": "&lt;", ">": "&gt;", "'": "&#39;", '"': "&quot;" }[char]));

async function api(path, options = {}) {
    const response = await fetch(path, {
        ...options,
        headers: { "Content-Type": "application/json", ...(options.headers || {}) }
    });
    if (!response.ok) {
        const errorBody = await response.text();
        let detail = errorBody;
        try { detail = JSON.parse(errorBody).message || errorBody; } catch (_) { /* Plain-text response. */ }
        throw new Error(detail || `Request failed (${response.status})`);
    }
    if (response.status === 204 || response.headers.get("content-length") === "0") return null;
    const text = await response.text();
    return text ? JSON.parse(text) : null;
}

function toast(message, isError = false) {
    const element = $("#toast");
    element.textContent = message;
    element.classList.toggle("error", isError);
    element.classList.add("show");
    clearTimeout(toast.timer);
    toast.timer = setTimeout(() => element.classList.remove("show"), 3200);
}

async function loadAll() {
    try {
        const [users, optionTypes, options, preferences, results] = await Promise.all([
            api("/users"), api("/option-types"), api("/options"), api("/preferences"), api("/selection-results")
        ]);
        Object.assign(state, { users, optionTypes, options, preferences, results });
        renderAll();
    } catch (error) {
        toast(`Could not load application data: ${error.message}`, true);
    }
}

function renderAll() {
    renderSelectionControls();
    renderPreferenceForm();
    renderPreferences();
    renderResources();
    renderHistory();
}

function renderSelectionControls() {
    $("#participant-list").innerHTML = state.users.length
        ? state.users.map(user => `<label class="choice-chip"><input type="checkbox" name="participant" value="${user.id}"><span>${escapeHtml(user.name)}</span></label>`).join("")
        : '<p class="empty-state">Add people in “People & options” first.</p>';

    const usedTypeIds = new Set(state.options.map(option => option.optionTypeId));
    const types = state.optionTypes.filter(type => usedTypeIds.has(type.id)).sort((a, b) => a.name.localeCompare(b.name));
    $("#type-list").innerHTML = types.length
        ? types.map((type, index) => `<label class="choice-chip"><input type="radio" name="selection-type" value="${type.id}" ${index === 0 ? "checked" : ""}><span>${escapeHtml(type.name)}</span></label>`).join("")
        : '<p class="empty-state">Add at least one option first.</p>';
}

function renderPreferenceForm() {
    const userSelect = $("#preference-user");
    const optionSelect = $("#preference-option");
    const currentUser = userSelect.value;
    const currentOption = optionSelect.value;
    userSelect.innerHTML = '<option value="">Choose a person</option>' + state.users.map(user => `<option value="${user.id}">${escapeHtml(user.name)}</option>`).join("");
    optionSelect.innerHTML = '<option value="">Choose an option</option>' + state.options.map(option => `<option value="${option.id}">${escapeHtml(option.name)} · ${escapeHtml(optionTypeFor(option)?.name || "Unknown type")}</option>`).join("");
    if (state.users.some(user => String(user.id) === currentUser)) userSelect.value = currentUser;
    if (state.options.some(option => String(option.id) === currentOption)) optionSelect.value = currentOption;
}

function renderPreferences() {
    $("#preference-count").textContent = `${state.preferences.length} rating${state.preferences.length === 1 ? "" : "s"}`;
    $("#preference-rows").innerHTML = state.preferences.length ? state.preferences
        .sort((a, b) => (byId(state.users, a.userId)?.name || "").localeCompare(byId(state.users, b.userId)?.name || ""))
        .map(preference => {
            const user = byId(state.users, preference.userId);
            const option = byId(state.options, preference.optionId);
            return `<tr><td>${escapeHtml(user?.name || `User ${preference.userId}`)}</td><td>${escapeHtml(option?.name || `Option ${preference.optionId}`)}</td><td><span class="tag">${escapeHtml(optionTypeFor(option)?.name || "—")}</span></td><td><span class="score">${escapeHtml(preference.preferenceValue)}</span></td><td>${preference.necessary ? '<span class="tag required">Must-have</span>' : '<span class="tag">Flexible</span>'}</td><td><div class="row-actions"><button class="icon-button" data-edit-preference="${preference.id}" aria-label="Edit preference">Edit</button><button class="icon-button" data-delete-preference="${preference.id}" aria-label="Delete preference">Delete</button></div></td></tr>`;
        }).join("")
        : '<tr><td colspan="6" class="empty-state">No preferences yet. Add the first rating above.</td></tr>';
}

function initials(name) {
    return String(name || "?").trim().split(/\s+/).slice(0, 2).map(part => part[0]).join("").toUpperCase();
}

function renderResources() {
    $("#user-count").textContent = `${state.users.length} total`;
    $("#option-type-count").textContent = `${state.optionTypes.length} total`;
    $("#option-count").textContent = `${state.options.length} total`;
    $("#user-list").innerHTML = state.users.length ? state.users.map(user => `<div class="resource-item"><span class="avatar">${escapeHtml(initials(user.name))}</span><span class="resource-name">${escapeHtml(user.name)}</span><button class="icon-button" data-edit-user="${user.id}">Edit</button><button class="icon-button" data-delete-user="${user.id}">Delete</button></div>`).join("") : '<p class="empty-state">No people added yet.</p>';
    $("#option-type-list").innerHTML = state.optionTypes.length ? [...state.optionTypes].sort((a,b) => a.name.localeCompare(b.name)).map(type => `<div class="resource-item"><span class="avatar">${escapeHtml(initials(type.name))}</span><span class="resource-name">${escapeHtml(type.name)}</span><button class="icon-button" data-edit-option-type="${type.id}">Edit</button><button class="icon-button" data-delete-option-type="${type.id}">Delete</button></div>`).join("") : '<p class="empty-state">No option types added yet.</p>';
    const optionTypeSelect = $("#option-type");
    const selectedType = optionTypeSelect.value;
    optionTypeSelect.innerHTML = '<option value="">Choose a type</option>' + [...state.optionTypes].sort((a,b) => a.name.localeCompare(b.name)).map(type => `<option value="${type.id}">${escapeHtml(type.name)}</option>`).join("");
    if (state.optionTypes.some(type => String(type.id) === selectedType)) optionTypeSelect.value = selectedType;
    $("#option-list").innerHTML = state.options.length ? [...state.options].sort((a,b) => (optionTypeFor(a)?.name || "").localeCompare(optionTypeFor(b)?.name || "") || a.name.localeCompare(b.name)).map(option => `<div class="resource-item"><span class="avatar">${escapeHtml(initials(optionTypeFor(option)?.name))}</span><span class="resource-name">${escapeHtml(option.name)}<small class="resource-sub">${escapeHtml(optionTypeFor(option)?.name || "Unknown type")}</small></span><button class="icon-button" data-edit-option="${option.id}">Edit</button><button class="icon-button" data-delete-option="${option.id}">Delete</button></div>`).join("") : '<p class="empty-state">No options added yet.</p>';
}

function renderHistory() {
    const results = [...state.results].sort((a, b) => b.id - a.id);
    $("#history-list").innerHTML = results.length ? results.map(result => {
        const option = byId(state.options, result.optionId);
        const people = [...result.userIds].map(id => byId(state.users, id)?.name || `User ${id}`).join(", ");
        const date = result.date ? new Date(`${result.date}T00:00:00`).toLocaleDateString(undefined, { month:"long", day:"numeric", year:"numeric" }) : "Unknown date";
        return `<article class="panel history-card"><span class="date">${escapeHtml(date)}</span><h2>${escapeHtml(option?.name || `Option ${result.optionId}`)}</h2><p>${escapeHtml(people)}</p><span class="tag">${escapeHtml(optionTypeFor(option)?.name || "—")}</span></article>`;
    }).join("") : '<div class="panel empty-state">No decisions have been made yet.</div>';
}

function navigate(view) {
    const target = $(`#${view}-view`) ? view : "select";
    $$(".view").forEach(element => element.classList.toggle("active", element.id === `${target}-view`));
    $$(".nav-link").forEach(element => element.classList.toggle("active", element.dataset.view === target));
    history.replaceState(null, "", `#${target}`);
    window.scrollTo({ top: 0, behavior: "smooth" });
}

async function saveResource(path, body, successMessage) {
    await api(path, { method: body.id ? "PUT" : "POST", body: JSON.stringify(body) });
    toast(successMessage);
    await loadAll();
}

$("#selection-form").addEventListener("submit", async event => {
    event.preventDefault();
    const userIds = $$('input[name="participant"]:checked').map(input => Number(input.value));
    const typeInput = $('input[name="selection-type"]:checked');
    if (!userIds.length) return toast("Select at least one person.", true);
    if (!typeInput) return toast("Select an option type.", true);
    const type = byId(state.optionTypes, typeInput.value);
    const eligibleOptionIds = new Set(state.options.filter(option => option.optionTypeId === type.id).map(option => option.id));
    const hasEligiblePreference = state.preferences.some(preference => userIds.includes(preference.userId) && eligibleOptionIds.has(preference.optionId));
    if (!hasEligiblePreference) return toast("Add a preference for this group and option type first.", true);
    const button = event.currentTarget.querySelector("button[type=submit]");
    button.disabled = true;
    try {
        const result = await api(`/types/${encodeURIComponent(type.name)}/options/select`, { method: "POST", body: JSON.stringify(userIds) });
        const option = byId(state.options, result.optionId);
        $("#result-name").textContent = option?.name || `Option ${result.optionId}`;
        $("#result-type").textContent = optionTypeFor(option)?.name || type.name;
        $("#result-date").textContent = result.date;
        $("#result-people").textContent = userIds.map(id => byId(state.users, id)?.name).filter(Boolean).join(" · ");
        $("#result-empty").classList.add("hidden");
        $("#result-content").classList.remove("hidden");
        await loadAll();
    } catch (error) { toast(`Could not make a selection: ${error.message}`, true); }
    finally { button.disabled = false; }
});

$("#choose-again").addEventListener("click", () => {
    $("#result-content").classList.add("hidden");
    $("#result-empty").classList.remove("hidden");
});

$("#user-form").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.currentTarget;
    try {
        const id = Number($("#user-id").value) || null;
        await saveResource("/users", { id, name: $("#user-name").value.trim() }, id ? "Person updated." : "Person added.");
        form.reset(); $("#user-id").value = "";
    } catch (error) { toast(error.message, true); }
});

$("#option-form").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.currentTarget;
    try {
        const id = Number($("#option-id").value) || null;
        await saveResource("/options", { id, name: $("#option-name").value.trim(), optionTypeId: Number($("#option-type").value) }, id ? "Option updated." : "Option added.");
        form.reset(); $("#option-id").value = "";
    } catch (error) { toast(error.message, true); }
});

$("#option-type-form").addEventListener("submit", async event => {
    event.preventDefault();
    const form = event.currentTarget;
    try {
        const id = Number($("#option-type-id").value) || null;
        await saveResource("/option-types", { id, name: $("#option-type-name").value.trim() }, id ? "Option type updated." : "Option type added.");
        form.reset(); $("#option-type-id").value = "";
    } catch (error) { toast(error.message, true); }
});

$("#preference-form").addEventListener("submit", async event => {
    event.preventDefault();
    try {
        const id = Number($("#preference-id").value) || null;
        const body = { id, userId: Number($("#preference-user").value), optionId: Number($("#preference-option").value), preferenceValue: Number($("#preference-value").value), necessary: $("#preference-necessary").checked };
        await saveResource("/preferences", body, id ? "Preference updated." : "Preference saved.");
        resetPreferenceForm();
    } catch (error) { toast(error.message.includes("constraint") ? "That person already has a rating for this option." : error.message, true); }
});

function resetPreferenceForm() {
    $("#preference-form").reset();
    $("#preference-id").value = "";
    $("#preference-value").value = 5;
    $("#cancel-preference").classList.add("hidden");
}
$("#cancel-preference").addEventListener("click", resetPreferenceForm);

document.addEventListener("click", async event => {
    const nav = event.target.closest("[data-view]");
    if (nav) return navigate(nav.dataset.view);
    const action = Object.keys(event.target.dataset).find(key => key.startsWith("edit") || key.startsWith("delete"));
    if (!action) return;
    const id = Number(event.target.dataset[action]);
    if (action === "editUser") { const user = byId(state.users,id); $("#user-id").value=user.id; $("#user-name").value=user.name; $("#user-name").focus(); }
    if (action === "editOption") { const option=byId(state.options,id); $("#option-id").value=option.id; $("#option-name").value=option.name; $("#option-type").value=option.optionTypeId; $("#option-name").focus(); }
    if (action === "editOptionType") { const type=byId(state.optionTypes,id); $("#option-type-id").value=type.id; $("#option-type-name").value=type.name; $("#option-type-name").focus(); }
    if (action === "editPreference") { const p=byId(state.preferences,id); $("#preference-id").value=p.id; $("#preference-user").value=p.userId; $("#preference-option").value=p.optionId; $("#preference-value").value=p.preferenceValue; $("#preference-necessary").checked=p.necessary; $("#cancel-preference").classList.remove("hidden"); window.scrollTo({top:0,behavior:"smooth"}); }
    if (action.startsWith("delete")) {
        const resource = action.replace("delete", "").toLowerCase();
        const endpoint = { user:"users", option:"options", optiontype:"option-types", preference:"preferences" }[resource];
        if (!confirm(`Delete this ${resource}?`)) return;
        try { await api(`/${endpoint}/${id}`, { method:"DELETE" }); toast(`${resource[0].toUpperCase()+resource.slice(1)} deleted.`); await loadAll(); }
        catch (error) { toast(`Could not delete it. Remove related preferences or history first.`, true); }
    }
});

window.addEventListener("hashchange", () => navigate(location.hash.slice(1)));
navigate(location.hash.slice(1) || "select");
loadAll();
