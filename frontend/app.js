const API = "/api/tasks";
let currentFilter = "all";
let editingTaskId = null;
let toastTimer;

const taskList = document.getElementById("taskList");
const emptyState = document.getElementById("emptyState");
const modalBackdrop = document.getElementById("modalBackdrop");
const taskForm = document.getElementById("taskForm");

document.getElementById("dateLabel").textContent =
  new Intl.DateTimeFormat("en", { weekday: "long", month: "long", day: "numeric" }).format(new Date());
document.getElementById("todayLabel").textContent =
  new Intl.DateTimeFormat("en", { weekday: "long" }).format(new Date()).toUpperCase() + " · YOUR DAY";

async function request(url, options = {}) {
  const response = await fetch(url, options);
  const data = await response.json();
  if (!response.ok) throw new Error(data.error || "Request failed.");
  return data;
}

function formBody(values) {
  return new URLSearchParams(values).toString();
}

async function loadTasks() {
  const params = new URLSearchParams({
    filter: currentFilter,
    search: document.getElementById("searchInput").value.trim(),
    sort: document.getElementById("sortSelect").value
  });
  try {
    const tasks = await request(`${API}?${params}`);
    renderTasks(tasks);
    updateCounts();
  } catch (error) {
    showToast(error.message);
  }
}

async function updateCounts() {
  try {
    const [all, active, completed] = await Promise.all([
      request(`${API}?filter=all`),
      request(`${API}?filter=active`),
      request(`${API}?filter=completed`)
    ]);
    document.getElementById("allCount").textContent = all.length;
    document.getElementById("activeCount").textContent = active.length;
    document.getElementById("completedCount").textContent = completed.length;
    const percent = all.length ? Math.round(completed.length / all.length * 100) : 0;
    document.getElementById("progressFill").style.width = `${percent}%`;
    document.getElementById("progressPercent").textContent = `${percent}%`;
    document.getElementById("progressText").textContent = all.length
      ? `${completed.length} of ${all.length} tasks completed. Keep going!`
      : "A fresh start. Add your first task!";
  } catch (error) {
    console.error(error);
  }
}

function renderTasks(tasks) {
  taskList.innerHTML = "";
  document.getElementById("resultCount").textContent =
    `${tasks.length} ${tasks.length === 1 ? "task" : "tasks"}`;
  document.getElementById("listTitle").textContent =
    currentFilter === "active" ? "In progress" :
    currentFilter === "completed" ? "Completed" : "All tasks";
  emptyState.classList.toggle("visible", tasks.length === 0);

  tasks.forEach(task => {
    const card = document.createElement("article");
    card.className = `task-card ${task.completed ? "is-complete" : ""}`;

    const check = document.createElement("button");
    check.className = `check-button ${task.completed ? "done" : ""}`;
    check.textContent = task.completed ? "✓" : "";
    check.setAttribute("aria-label", task.completed ? "Mark as active" : "Mark as completed");
    check.addEventListener("click", () => toggleTask(task));

    const main = document.createElement("div");
    main.className = "task-main";
    const title = document.createElement("h4");
    title.className = "task-title";
    title.textContent = task.title;
    main.appendChild(title);

    if (task.description) {
      const description = document.createElement("p");
      description.className = "task-description";
      description.textContent = task.description;
      main.appendChild(description);
    }

    const meta = document.createElement("div");
    meta.className = "task-meta";
    const priority = document.createElement("span");
    priority.className = `pill priority-${task.priority}`;
    priority.textContent = `${task.priority[0].toUpperCase()}${task.priority.slice(1)} priority`;
    meta.appendChild(priority);

    if (task.category) {
      const category = document.createElement("span");
      category.className = "pill";
      category.textContent = task.category;
      meta.appendChild(category);
    }
    if (task.dueDate) {
      const due = document.createElement("span");
      due.className = "due-date";
      due.textContent = `Due ${formatDate(task.dueDate)}`;
      meta.appendChild(due);
    }
    main.appendChild(meta);

    const actions = document.createElement("div");
    actions.className = "task-actions";
    const edit = document.createElement("button");
    edit.className = "mini-button";
    edit.textContent = "✎";
    edit.title = "Edit task";
    edit.addEventListener("click", () => openEditModal(task));
    const remove = document.createElement("button");
    remove.className = "mini-button";
    remove.textContent = "×";
    remove.title = "Delete task";
    remove.addEventListener("click", () => deleteTask(task.id));
    actions.append(edit, remove);

    card.append(check, main, actions);
    taskList.appendChild(card);
  });
}

function formatDate(value) {
  const date = new Date(`${value}T00:00:00`);
  return date.toLocaleDateString("en", { month: "short", day: "numeric" });
}

async function toggleTask(task) {
  try {
    await request(`${API}/${task.id}`, {
      method: "PUT",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: formBody({ action: String(!task.completed) })
    });
    await loadTasks();
    showToast(task.completed ? "Task moved back to in progress." : "Nicely done! Task completed.");
  } catch (error) { showToast(error.message); }
}

async function deleteTask(id) {
  if (!confirm("Delete this task?")) return;
  try {
    await request(`${API}/${id}`, { method: "DELETE" });
    await loadTasks();
    showToast("Task deleted.");
  } catch (error) { showToast(error.message); }
}

function openModal() {
  editingTaskId = null;
  taskForm.reset();
  document.getElementById("modalTitle").textContent = "Create a task";
  document.getElementById("saveTaskButton").innerHTML = 'Save task <span>→</span>';
  modalBackdrop.classList.add("open");
  modalBackdrop.setAttribute("aria-hidden", "false");
  setTimeout(() => document.getElementById("titleInput").focus(), 50);
}

function openEditModal(task) {
  editingTaskId = task.id;
  document.getElementById("modalTitle").textContent = "Edit your task";
  document.getElementById("saveTaskButton").innerHTML = 'Save changes <span>→</span>';
  document.getElementById("titleInput").value = task.title;
  document.getElementById("descriptionInput").value = task.description;
  document.getElementById("priorityInput").value = task.priority;
  document.getElementById("categoryInput").value = task.category || "Other";
  document.getElementById("dueDateInput").value = task.dueDate;
  modalBackdrop.classList.add("open");
  modalBackdrop.setAttribute("aria-hidden", "false");
}

function closeModal() {
  modalBackdrop.classList.remove("open");
  modalBackdrop.setAttribute("aria-hidden", "true");
}

taskForm.addEventListener("submit", async event => {
  event.preventDefault();
  const values = Object.fromEntries(new FormData(taskForm).entries());
  const url = editingTaskId ? `${API}/${editingTaskId}` : API;
  try {
    await request(url, {
      method: editingTaskId ? "PUT" : "POST",
      headers: { "Content-Type": "application/x-www-form-urlencoded" },
      body: formBody(values)
    });
    closeModal();
    await loadTasks();
    showToast(editingTaskId ? "Changes saved." : "Your new task is on the list!");
  } catch (error) { showToast(error.message); }
});

function showToast(message) {
  const toast = document.getElementById("toast");
  toast.textContent = message;
  toast.classList.add("show");
  clearTimeout(toastTimer);
  toastTimer = setTimeout(() => toast.classList.remove("show"), 2600);
}

document.getElementById("openModal").addEventListener("click", openModal);
document.getElementById("emptyAdd").addEventListener("click", openModal);
document.getElementById("closeModal").addEventListener("click", closeModal);
document.getElementById("cancelModal").addEventListener("click", closeModal);
modalBackdrop.addEventListener("click", event => {
  if (event.target === modalBackdrop) closeModal();
});
document.addEventListener("keydown", event => {
  if (event.key === "Escape") closeModal();
});
document.querySelectorAll("[data-filter]").forEach(button => {
  button.addEventListener("click", () => {
    currentFilter = button.dataset.filter;
    document.querySelectorAll("[data-filter]").forEach(item =>
      item.classList.toggle("active", item === button));
    loadTasks();
  });
});
document.getElementById("sortSelect").addEventListener("change", loadTasks);
let searchDelay;
document.getElementById("searchInput").addEventListener("input", () => {
  clearTimeout(searchDelay);
  searchDelay = setTimeout(loadTasks, 250);
});

loadTasks();

// OBSERVER: the browser view subscribes to model-change events.
// When the model changes, the server pushes an SSE event and the view refreshes.
if (typeof EventSource !== "undefined") {
  const taskEvents = new EventSource("/api/events");
  taskEvents.addEventListener("task-changed", () => {
    loadTasks();
  });
  taskEvents.onerror = () => {
    // EventSource reconnects automatically when the connection is restored.
  };
}
