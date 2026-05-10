const tokenKey = "personalFinance.jwt";

const authView = document.querySelector("#authView");
const dashboardView = document.querySelector("#dashboardView");
const authForm = document.querySelector("#authForm");
const authTitle = document.querySelector("#authTitle");
const authMessage = document.querySelector("#authMessage");
const authSubmitButton = document.querySelector("#authSubmitButton");
const logoutButton = document.querySelector("#logoutButton");
const userPill = document.querySelector("#userPill");
const transactionForm = document.querySelector("#transactionForm");
const transactionMessage = document.querySelector("#transactionMessage");
const activityList = document.querySelector("#activityList");
const balanceValue = document.querySelector("#balanceValue");
const incomeValue = document.querySelector("#incomeValue");
const expenseValue = document.querySelector("#expenseValue");

let authMode = "login";
let totals = {
    balance: 0,
    income: 0,
    expense: 0
};
let selectedTransactionType = "OUTGOING";

const moneyFormatter = new Intl.NumberFormat("de-DE", {
    style: "currency",
    currency: "EUR"
});

function getToken() {
    return localStorage.getItem(tokenKey);
}

function setToken(token) {
    localStorage.setItem(tokenKey, token);
}

function clearToken() {
    localStorage.removeItem(tokenKey);
}

function setMessage(element, message, isSuccess = false) {
    element.textContent = message;
    element.classList.toggle("is-success", isSuccess);
}

function setAuthMode(mode) {
    authMode = mode;
    authTitle.textContent = mode === "login" ? "Einloggen" : "Registrieren";
    authSubmitButton.textContent = mode === "login" ? "Einloggen" : "Account erstellen";
    authMessage.textContent = "";

    document.querySelectorAll("[data-auth-mode]").forEach((button) => {
        button.classList.toggle("is-active", button.dataset.authMode === mode);
    });

    const passwordInput = document.querySelector("#passwordInput");
    passwordInput.autocomplete = mode === "login" ? "current-password" : "new-password";
}

function showAuth(message = "") {
    authView.classList.remove("is-hidden");
    dashboardView.classList.add("is-hidden");
    logoutButton.classList.add("is-hidden");
    setMessage(authMessage, message);
}

function showDashboard(user) {
    userPill.textContent = user.email;
    authView.classList.add("is-hidden");
    dashboardView.classList.remove("is-hidden");
    logoutButton.classList.remove("is-hidden");
}

async function apiRequest(path, options = {}) {
    const headers = {
        Accept: "application/json",
        ...options.headers
    };

    if (options.body) {
        headers["Content-Type"] = "application/json";
    }

    if (options.auth) {
        const token = getToken();

        if (token) {
            headers.Authorization = `Bearer ${token}`;
        }
    }

    const response = await fetch(path, {
        ...options,
        headers,
        body: options.body ? JSON.stringify(options.body) : undefined
    });

    const contentType = response.headers.get("content-type") || "";
    const responseText = await response.text();
    let payload = responseText;

    if (responseText && contentType.includes("application/json")) {
        try {
            payload = JSON.parse(responseText);
        } catch (error) {
            payload = responseText;
        }
    }

    if (!response.ok) {
        const fallback = response.status === 401
            ? "Bitte melde dich erneut an."
            : "Die Anfrage konnte nicht verarbeitet werden.";
        const message = typeof payload === "object" && payload.message
            ? payload.message
            : payload;

        throw new Error(typeof message === "string" && message ? message : fallback);
    }

    return payload;
}

async function login(email, password) {
    const loginResponse = await apiRequest("/api/public/user/login", {
        method: "POST",
        body: { email, password }
    });

    setToken(loginResponse.token);
    await loadDashboard();
}

async function register(email, password) {
    await apiRequest("/api/public/user/register", {
        method: "POST",
        body: { email, password }
    });

    await login(email, password);
}

async function loadDashboard() {
    try {
        const user = await apiRequest("/api/private/user", { auth: true });
        showDashboard(user);
        await loadTransactions();
    } catch (error) {
        clearToken();
        showAuth(error.message);
    }
}

async function loadTransactions() {
    const transactions = await apiRequest("/api/private/transaction", { auth: true });
    renderTransactions(transactions);
}

function renderTotals() {
    balanceValue.textContent = moneyFormatter.format(totals.balance);
    incomeValue.textContent = moneyFormatter.format(totals.income);
    expenseValue.textContent = moneyFormatter.format(totals.expense);
}

function resetTotals() {
    totals = {
        balance: 0,
        income: 0,
        expense: 0
    };

    renderTotals();
}

function applyTransactionToTotals(transaction) {
    const amount = Math.abs(Number(transaction.amount) || 0);

    if (transaction.transactionType === "RECEIVING") {
        totals.income += amount;
        totals.balance += amount;
    } else {
        totals.expense += amount;
        totals.balance -= amount;
    }

    renderTotals();
}

function renderTransactions(transactions) {
    const transactionList = Array.isArray(transactions) ? transactions : [];

    resetTotals();
    activityList.innerHTML = "";

    if (!transactionList.length) {
        activityList.innerHTML = '<li class="empty-state">Noch keine gespeicherte Transaktion.</li>';
        return;
    }

    transactionList.forEach((transaction) => {
        addActivity(transaction, false);
        applyTransactionToTotals(transaction);
    });
}

function addActivity(transaction, prepend = true) {
    const emptyState = activityList.querySelector(".empty-state");

    if (emptyState) {
        emptyState.remove();
    }

    const item = document.createElement("li");
    const description = document.createElement("strong");
    const amount = document.createElement("span");
    const normalizedAmount = Math.abs(Number(transaction.amount) || 0);
    const isIncome = transaction.transactionType === "RECEIVING";

    description.textContent = transaction.description || "Transaktion";
    amount.className = "amount";
    amount.classList.toggle("is-expense", !isIncome);
    amount.textContent = `${isIncome ? "+" : "-"} ${moneyFormatter.format(normalizedAmount)}`;

    item.append(description, amount);

    if (prepend) {
        activityList.prepend(item);
    } else {
        activityList.append(item);
    }
}

function setTransactionType(transactionType) {
    selectedTransactionType = transactionType;

    document.querySelectorAll("[data-transaction-type]").forEach((button) => {
        button.classList.toggle("is-active", button.dataset.transactionType === transactionType);
    });
}

document.querySelectorAll("[data-auth-mode]").forEach((button) => {
    button.addEventListener("click", () => setAuthMode(button.dataset.authMode));
});

document.querySelectorAll("[data-transaction-type]").forEach((button) => {
    button.addEventListener("click", () => setTransactionType(button.dataset.transactionType));
});

authForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const formData = new FormData(authForm);
    const email = String(formData.get("email") || "").trim();
    const password = String(formData.get("password") || "");
    const emailInput = document.querySelector("#emailInput");

    if (!emailInput.validity.valid) {
        setMessage(authMessage, "Bitte gib eine gueltige E-Mail-Adresse ein.");
        return;
    }

    if (!email || !password) {
        setMessage(authMessage, "E-Mail-Adresse und Passwort sind erforderlich.");
        return;
    }

    authSubmitButton.disabled = true;
    setMessage(authMessage, authMode === "login" ? "Login läuft..." : "Account wird erstellt...", true);

    try {
        if (authMode === "login") {
            await login(email, password);
        } else {
            await register(email, password);
        }

        authForm.reset();
    } catch (error) {
        setMessage(authMessage, error.message);
    } finally {
        authSubmitButton.disabled = false;
    }
});

transactionForm.addEventListener("submit", async (event) => {
    event.preventDefault();

    const formData = new FormData(transactionForm);
    const amount = Number(formData.get("amount"));
    const description = String(formData.get("description") || "").trim();

    if (!Number.isFinite(amount) || amount <= 0) {
        setMessage(transactionMessage, "Bitte gib einen Betrag groesser als 0 ein.");
        return;
    }

    setMessage(transactionMessage, "Transaktion wird gespeichert...", true);

    try {
        const transaction = await apiRequest("/api/private/transaction/save", {
            method: "POST",
            auth: true,
            body: { amount: Math.abs(amount), description, transactionType: selectedTransactionType }
        });

        addActivity(transaction);
        applyTransactionToTotals(transaction);
        transactionForm.reset();
        setTransactionType("OUTGOING");
        setMessage(transactionMessage, "Gespeichert.", true);
    } catch (error) {
        setMessage(transactionMessage, error.message);
    }
});

logoutButton.addEventListener("click", () => {
    clearToken();
    resetTotals();
    activityList.innerHTML = '<li class="empty-state">Noch keine gespeicherte Transaktion.</li>';
    showAuth();
});

setAuthMode("login");

if (getToken()) {
    loadDashboard();
} else {
    showAuth();
}
