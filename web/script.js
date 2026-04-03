// State management
const app = {
    session: {
        id: null,
        name: '',
        participants: [],
        expenses: []
    }
};

// Setup participants based on the number entered
function setupParticipants() {
    const sessionName = document.getElementById('sessionName').value.trim();
    const numParticipants = parseInt(document.getElementById('numParticipants').value);

    if (!sessionName) {
        alert('Please enter a session name');
        return;
    }

    if (numParticipants < 2 || numParticipants > 10) {
        alert('Please enter between 2 and 10 participants');
        return;
    }

    app.session.name = sessionName;
    app.session.id = 'session_' + Date.now();

    // Create participant input fields
    const participantsList = document.getElementById('participantsList');
    participantsList.innerHTML = '';

    for (let i = 1; i <= numParticipants; i++) {
        const div = document.createElement('div');
        div.className = 'participant-input';
        div.innerHTML = `
            <label for="participant${i}">Participant ${i}:</label>
            <input type="text" id="participant${i}" placeholder="Enter name" required>
        `;
        participantsList.appendChild(div);
    }

    showSection('participantsSection');
}

// Confirm participants and move to tracking
function confirmParticipants() {
    const numParticipants = app.session.participants.length || parseInt(document.getElementById('numParticipants').value);
    const participants = [];

    for (let i = 1; i <= numParticipants; i++) {
        const name = document.getElementById(`participant${i}`)?.value.trim();
        if (!name) {
            alert('Please fill in all participant names');
            return;
        }
        participants.push({
            id: `person_${i}`,
            name: name,
            paid: 0,
            balance: 0
        });
    }

    app.session.participants = participants;

    // Update payer dropdown
    const payerSelect = document.getElementById('payer');
    payerSelect.innerHTML = '<option value="">Select who paid...</option>';
    participants.forEach(p => {
        const option = document.createElement('option');
        option.value = p.id;
        option.text = p.name;
        payerSelect.appendChild(option);
    });

    // Update session display
    document.getElementById('sessionNameDisplay').textContent = app.session.name;

    showSection('trackingSection');
}

// Add expense
function addExpense() {
    const payerId = document.getElementById('payer').value;
    const amount = parseFloat(document.getElementById('amount').value);
    const description = document.getElementById('description').value.trim();

    if (!payerId) {
        alert('Please select who paid');
        return;
    }

    if (!amount || amount <= 0) {
        alert('Please enter a valid amount');
        return;
    }

    if (!description) {
        alert('Please enter a description');
        return;
    }

    const payer = app.session.participants.find(p => p.id === payerId);
    const expense = {
        id: 'exp_' + Date.now(),
        payerId: payerId,
        payerName: payer.name,
        amount: amount,
        description: description,
        timestamp: new Date().toLocaleTimeString()
    };

    app.session.expenses.push(expense);
    payer.paid += amount;

    // Clear form
    document.getElementById('expenseForm').reset();

    // Update display
    updateExpensesList();
    updateSummary();
}

// Update expenses list display
function updateExpensesList() {
    const expensesList = document.getElementById('expensesList');
    expensesList.innerHTML = '';

    if (app.session.expenses.length === 0) {
        expensesList.innerHTML = '<div class="empty-state"><p>No expenses added yet</p></div>';
        return;
    }

    app.session.expenses.forEach(expense => {
        const div = document.createElement('div');
        div.className = 'expense-item';
        div.innerHTML = `
            <div class="expense-detail">
                <strong>${expense.payerName}</strong>
                <p>${expense.description}</p>
                <p style="font-size: 0.8em; color: #999;">${expense.timestamp}</p>
            </div>
            <div class="expense-amount">₹${expense.amount.toFixed(2)}</div>
            <button type="button" class="btn-danger" onclick="removeExpense('${expense.id}')">Delete</button>
        `;
        expensesList.appendChild(div);
    });
}

// Remove expense
function removeExpense(expenseId) {
    const expense = app.session.expenses.find(e => e.id === expenseId);
    if (expense) {
        const payer = app.session.participants.find(p => p.id === expense.payerId);
        payer.paid -= expense.amount;
        app.session.expenses = app.session.expenses.filter(e => e.id !== expenseId);
        updateExpensesList();
        updateSummary();
    }
}

// Update summary
function updateSummary() {
    const totalExpenses = app.session.expenses.reduce((sum, e) => sum + e.amount, 0);
    const perShare = app.session.participants.length > 0 ? totalExpenses / app.session.participants.length : 0;

    document.getElementById('totalExpenses').textContent = '₹' + totalExpenses.toFixed(2);
    document.getElementById('perShare').textContent = '₹' + perShare.toFixed(2);
}

// Settle expenses - calculate who owes whom
function settleExpenses() {
    if (app.session.expenses.length === 0) {
        alert('Please add at least one expense before settling');
        return;
    }

    const totalExpenses = app.session.expenses.reduce((sum, e) => sum + e.amount, 0);
    const perShare = totalExpenses / app.session.participants.length;

    // Calculate balances for each participant
    const balances = {};
    app.session.participants.forEach(p => {
        const paid = app.session.expenses
            .filter(e => e.payerId === p.id)
            .reduce((sum, e) => sum + e.amount, 0);
        balances[p.id] = paid - perShare;
        p.balance = balances[p.id];
    });

    // Find debtors and creditors
    const debtors = app.session.participants.filter(p => balances[p.id] < 0);
    const creditors = app.session.participants.filter(p => balances[p.id] > 0);

    // Generate settlements
    const settlements = [];
    if (creditors.length > 0) {
        const mainCreditor = creditors[0];
        debtors.forEach(debtor => {
            const amount = Math.abs(balances[debtor.id]);
            settlements.push({
                debtor: debtor.name,
                creditor: mainCreditor.name,
                amount: amount
            });
        });
    }

    // Display settlement results
    displaySettlement(settlements);
}

// Display settlement results
function displaySettlement(settlements) {
    const resultsDiv = document.getElementById('settlementResults');
    resultsDiv.innerHTML = '';

    if (settlements.length === 0) {
        resultsDiv.innerHTML = '<div class="empty-state"><p>Everyone is even!</p></div>';
    } else {
        settlements.forEach(s => {
            const div = document.createElement('div');
            div.className = 'settlement-item';
            div.innerHTML = `
                <div>
                    <strong>${s.debtor}</strong> pays to <strong>${s.creditor}</strong>
                </div>
                <div style="font-size: 1.2em; font-weight: bold; color: var(--warning-color);">
                    ₹${s.amount.toFixed(2)}
                </div>
            `;
            resultsDiv.appendChild(div);
        });
    }

    // Display participant balances
    displayBalances();

    showSection('settlementSection');
}

// Display participant balances
function displayBalances() {
    const balancesDiv = document.getElementById('balancesTable');
    balancesDiv.innerHTML = '';

    app.session.participants.forEach(p => {
        const div = document.createElement('div');
        div.className = 'balance-row';
        
        const paid = app.session.expenses
            .filter(e => e.payerId === p.id)
            .reduce((sum, e) => sum + e.amount, 0);
        
        const share = app.session.expenses.reduce((sum, e) => sum + e.amount, 0) / app.session.participants.length;
        const balance = paid - share;
        
        div.innerHTML = `
            <div class="balance-column">
                <p>Name</p>
                <strong>${p.name}</strong>
            </div>
            <div class="balance-column balance-paid">
                <p>Paid</p>
                <strong>₹${paid.toFixed(2)}</strong>
            </div>
            <div class="balance-column balance-balance">
                <p>Balance</p>
                <strong style="color: ${balance > 0 ? '#4CAF50' : '#f44336'}">
                    ${balance > 0 ? '+' : ''}₹${balance.toFixed(2)}
                </strong>
            </div>
        `;
        balancesDiv.appendChild(div);
    });
}

// Start new session
function newSession() {
    app.session = {
        id: null,
        name: '',
        participants: [],
        expenses: []
    };
    document.getElementById('sessionForm').reset();
    document.getElementById('expenseForm').reset();
    showSection('setupSection');
}

// Navigation
function showSection(sectionId) {
    // Hide all sections
    document.querySelectorAll('.section').forEach(section => {
        section.classList.remove('active');
    });

    // Show selected section
    const section = document.getElementById(sectionId);
    if (section) {
        section.classList.add('active');
    }
}

function goBack(sectionId) {
    showSection(sectionId);
}

// Initialize
document.addEventListener('DOMContentLoaded', () => {
    showSection('setupSection');
});
