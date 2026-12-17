"use strict";

const MAX_TASK_LENGTH = 25;
const tasks = [];
let nextTaskId = 1;

const taskForm = document.querySelector("#task-form");
const taskInput = document.querySelector("#new-task");
const taskList = document.querySelector("#task-list");
const emptyState = document.querySelector("#empty-state");
const taskCount = document.querySelector("#task-count");
const statusMessage = document.querySelector("#status-message");

function showMessage(message, isError = false) {
  statusMessage.textContent = message;
  statusMessage.classList.toggle("is-error", isError);
}

function renderTasks() {
  taskList.replaceChildren();
  emptyState.hidden = tasks.length > 0;

  for (const task of tasks) {
    const item = document.createElement("li");
    item.className = "task-item";
    item.classList.toggle("is-complete", task.completed);
    item.dataset.taskId = String(task.id);

    const toggleButton = document.createElement("button");
    toggleButton.type = "button";
    toggleButton.className = "task-toggle";
    toggleButton.dataset.action = "toggle";
    toggleButton.setAttribute("aria-pressed", String(task.completed));
    toggleButton.setAttribute(
      "aria-label",
      `${task.completed ? "Mark as active" : "Mark as complete"}: ${task.text}`,
    );

    const taskText = document.createElement("span");
    taskText.className = "task-text";
    taskText.textContent = task.text;

    const deleteButton = document.createElement("button");
    deleteButton.type = "button";
    deleteButton.className = "task-action";
    deleteButton.dataset.action = "delete";
    deleteButton.textContent = "Delete";
    deleteButton.setAttribute("aria-label", `Delete: ${task.text}`);

    item.append(toggleButton, taskText, deleteButton);
    taskList.append(item);
  }

  const remainingTasks = tasks.filter((task) => !task.completed).length;
  taskCount.textContent = `${remainingTasks} ${remainingTasks === 1 ? "task" : "tasks"} left`;
}

function addTask(text) {
  tasks.push({ id: nextTaskId, text, completed: false });
  nextTaskId += 1;
  renderTasks();
}

taskForm.addEventListener("submit", (event) => {
  event.preventDefault();
  const enteredText = taskInput.value;
  const text = enteredText.trim();

  if (text.length === 0) {
    showMessage("Enter a task before adding it.", true);
    taskInput.focus();
    return;
  }

  if (enteredText.length > MAX_TASK_LENGTH) {
    showMessage(`Task must be ${MAX_TASK_LENGTH} characters or fewer.`, true);
    taskInput.focus();
    return;
  }

  addTask(text);
  taskForm.reset();
  taskInput.focus();
  showMessage(`Added task: ${text}`);
});

taskList.addEventListener("click", (event) => {
  const actionButton = event.target.closest("button[data-action]");
  if (!actionButton || !taskList.contains(actionButton)) {
    return;
  }

  const item = actionButton.closest(".task-item");
  const taskIndex = tasks.findIndex((task) => task.id === Number(item.dataset.taskId));
  if (taskIndex === -1) {
    return;
  }

  const task = tasks[taskIndex];

  if (actionButton.dataset.action === "toggle") {
    task.completed = !task.completed;
    renderTasks();
    showMessage(`${task.completed ? "Completed" : "Reopened"} task: ${task.text}`);
    return;
  }

  if (actionButton.dataset.action === "delete") {
    tasks.splice(taskIndex, 1);
    renderTasks();
    showMessage(`Deleted task: ${task.text}`);
  }
});

renderTasks();
