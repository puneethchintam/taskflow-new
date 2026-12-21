const API = "/api/tasks";

let currentFilter = "all";

// Handle API requests
async function request(url, options = {}) {

    const response = await fetch(url, options);

    if (!response.ok) {
        throw new Error(`Request failed: ${response.status}`);
    }

    if (response.status === 204) {
        return null;
    }

    return response.json();
}

// Load available priorities
async function loadPriorities() {

    const priorities = await request(`${API}/priorities`);

    const select = document.getElementById("priority");

    select.replaceChildren();

    priorities.forEach(priority => {

        const option = document.createElement("option");

        option.value = priority;
        option.textContent = priority;

        select.appendChild(option);
    });

    select.value = "MEDIUM";
}

// Load task statistics
async function loadStats() {

    const stats = await request(`${API}/stats`);

    document.getElementById("allCount").textContent =
        stats.allCount;

    document.getElementById("todoCount").textContent =
        stats.todoCount;

    document.getElementById("doneCount").textContent =
        stats.doneCount;
}

// Load tasks
async function loadTasks(filter = currentFilter) {

    currentFilter = filter;

    try {

        const tasks = await request(`${API}?filter=${filter}`);

        const taskList = document.getElementById("taskList");

        taskList.replaceChildren();

        tasks.forEach(task => {

            const card = document.createElement("div");

            card.className = task.completed
                ? "task completed"
                : "task";

            const title = document.createElement("h3");
            title.textContent = task.title;

            const notes = document.createElement("p");
            notes.textContent = task.notes || "";

            const priority = document.createElement("p");
            priority.textContent = `Priority: ${task.priority}`;

            const dueDate = document.createElement("p");
            dueDate.textContent =
                `Due Date: ${task.dueDate || "Not specified"}`;

            const actions = document.createElement("div");
            actions.className = "actions";

            const toggleButton = document.createElement("button");
            toggleButton.className = "toggle";
            toggleButton.textContent =
                task.completed ? "Reopen" : "Complete";

            toggleButton.onclick = () => toggleTask(task.id);

            const editButton = document.createElement("button");
            editButton.className = "edit";
            editButton.textContent = "Edit";
            editButton.onclick = () => editTask(task.id);

            const deleteButton = document.createElement("button");
            deleteButton.className = "delete";
            deleteButton.textContent = "Delete";
            deleteButton.onclick = () => deleteTask(task.id);

            actions.append(toggleButton, editButton, deleteButton);

            card.append(title, notes, priority, dueDate, actions);

            taskList.appendChild(card);
        });

        await loadStats();

    } catch (error) {

        console.error(error);
        alert("Unable to load tasks.");
    }
}

// Create or update task
document.getElementById("taskForm")
    .addEventListener("submit", async function (event) {

        event.preventDefault();

        const id = document.getElementById("taskId").value;

        const task = {

            title: document.getElementById("title").value,

            notes: document.getElementById("notes").value,

            priority: document.getElementById("priority").value,

            dueDate: document.getElementById("dueDate").value || null
        };

        const url = id ? `${API}/${id}` : API;

        const method = id ? "PUT" : "POST";

        try {

            await request(url, {

                method: method,

                headers: {
                    "Content-Type": "application/json"
                },

                body: JSON.stringify(task)
            });

            this.reset();

            document.getElementById("taskId").value = "";

            document.getElementById("priority").value = "MEDIUM";

            document.getElementById("submitButton").textContent =
                "Add Task";

            await loadTasks();

        } catch (error) {

            console.error(error);
            alert("Unable to save task.");
        }
    });

// Edit task
async function editTask(id) {

    try {

        const task = await request(`${API}/${id}`);

        document.getElementById("taskId").value = task.id;

        document.getElementById("title").value = task.title;

        document.getElementById("notes").value = task.notes || "";

        document.getElementById("priority").value = task.priority;

        document.getElementById("dueDate").value =
            task.dueDate || "";

        document.getElementById("submitButton").textContent =
            "Update Task";

        window.scrollTo({ top: 0, behavior: "smooth" });

    } catch (error) {

        console.error(error);
        alert("Unable to edit task.");
    }
}

// Complete or reopen task
async function toggleTask(id) {

    try {

        await request(`${API}/${id}/toggle`, {
            method: "PATCH"
        });

        await loadTasks();

    } catch (error) {

        console.error(error);
        alert("Unable to update task status.");
    }
}

// Delete task
async function deleteTask(id) {

    if (!confirm("Are you sure you want to delete this task?")) {
        return;
    }

    try {

        await request(`${API}/${id}`, {
            method: "DELETE"
        });

        await loadTasks();

    } catch (error) {

        console.error(error);
        alert("Unable to delete task.");
    }
}

// Initialize application
async function initialize() {

    try {

        await loadPriorities();
        await loadTasks();

    } catch (error) {

        console.error(error);
        alert("Unable to connect to the backend.");
    }
}

initialize();