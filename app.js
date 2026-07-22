// WealthPulse Web App Core JavaScript Engine

const CURRENCIES = {
  USD: { symbol: '$', rate: 1.0 },
  EUR: { symbol: '€', rate: 0.92 },
  GBP: { symbol: '£', rate: 0.78 },
  INR: { symbol: '₹', rate: 83.5 }
};

let currentCurrency = 'USD';

// Initial Mock Seed Data
const DEFAULT_TRANSACTIONS = [
  { id: 1, title: 'Tech Corp Monthly Salary', amount: 5400.00, type: 'INCOME', category: 'Investments', date: Date.now() - 86400000 * 1, account: 'Main Checking', note: 'Bi-weekly paycheck' },
  { id: 2, title: 'Luxury Apartment Rent', amount: 1650.00, type: 'EXPENSE', category: 'Housing', date: Date.now() - 86400000 * 2, account: 'Main Checking', note: 'Monthly rent' },
  { id: 3, title: 'Whole Foods Market', amount: 184.50, type: 'EXPENSE', category: 'Food & Dining', date: Date.now() - 86400000 * 3, account: 'Credit Card', note: 'Groceries' },
  { id: 4, title: 'Vanguard Index Fund', amount: 1000.00, type: 'EXPENSE', category: 'Investments', date: Date.now() - 86400000 * 4, account: 'Investment Portfolio', note: 'S&P 500' },
  { id: 5, title: 'Freelance Design Retainer', amount: 850.00, type: 'INCOME', category: 'Investments', date: Date.now() - 86400000 * 5, account: 'Main Checking', note: 'Client project' },
  { id: 6, title: 'Shell Gas & Fuel', amount: 62.30, type: 'EXPENSE', category: 'Transportation', date: Date.now() - 86400000 * 6, account: 'Credit Card', note: 'Fuel refill' },
  { id: 7, title: 'Netflix & Spotify', amount: 32.99, type: 'EXPENSE', category: 'Entertainment', date: Date.now() - 86400000 * 7, account: 'Credit Card', note: 'Subscriptions' },
  { id: 8, title: 'City Utilities Charge', amount: 145.20, type: 'EXPENSE', category: 'Utilities & Bills', date: Date.now() - 86400000 * 8, account: 'Main Checking', note: 'Electric & Water' }
];

const DEFAULT_BUDGETS = [
  { category: 'Housing', limit: 1800.00, color: '#4F46E5' },
  { category: 'Food & Dining', limit: 650.00, color: '#10B981' },
  { category: 'Shopping', limit: 400.00, color: '#F59E0B' },
  { category: 'Entertainment', limit: 250.00, color: '#EC4899' },
  { category: 'Transportation', limit: 350.00, color: '#3B82F6' },
  { category: 'Utilities & Bills', limit: 250.00, color: '#8B5CF6' },
  { category: 'Investments', limit: 1200.00, color: '#06B6D4' }
];

const DEFAULT_GOALS = [
  { id: 1, title: 'Emergency Reserve Fund', target: 15000, current: 11800, date: 'Dec 2026', color: '#10B981' },
  { id: 2, title: 'House Down Payment', target: 50000, current: 24500, date: 'Aug 2027', color: '#6366F1' },
  { id: 3, title: 'Japan Summer Trip', target: 4500, current: 3400, date: 'May 2027', color: '#EC4899' },
  { id: 4, title: 'Next-Gen Workstation', target: 3000, current: 2100, date: 'Nov 2026', color: '#F59E0B' }
];

const DEFAULT_ACCOUNTS = [
  { name: 'Main Checking', balance: 8450.50 },
  { name: 'High-Yield Savings', balance: 24800.00 },
  { name: 'Credit Card', balance: -640.25 },
  { name: 'Investment Portfolio', balance: 32520.00 }
];

// App State Management
class Store {
  static get(key, defaultValue) {
    const data = localStorage.getItem('wealthpulse_' + key);
    return data ? JSON.parse(data) : defaultValue;
  }
  static set(key, value) {
    localStorage.setItem('wealthpulse_' + key, JSON.stringify(value));
  }
}

// Data Stores
let transactions = Store.get('transactions', DEFAULT_TRANSACTIONS);
let budgets = Store.get('budgets', DEFAULT_BUDGETS);
let goals = Store.get('goals', DEFAULT_GOALS);
let accounts = Store.get('accounts', DEFAULT_ACCOUNTS);

// Chart Instances
let donutChart = null;
let barChart = null;

// Helpers
function formatCurrency(val) {
  const curr = CURRENCIES[currentCurrency];
  const converted = val * curr.rate;
  return curr.symbol + converted.toLocaleString('en-US', { minimumFractionDigits: 2, maximumFractionDigits: 2 });
}

function saveState() {
  Store.set('transactions', transactions);
  Store.set('budgets', budgets);
  Store.set('goals', goals);
  Store.set('accounts', accounts);
  render();
}

// Navigation & Screen Switcher
function initNavigation() {
  document.querySelectorAll('.nav-item').forEach(btn => {
    btn.addEventListener('click', (e) => {
      document.querySelectorAll('.nav-item').forEach(b => b.classList.remove('active'));
      const target = btn.dataset.target;
      btn.classList.add('active');

      document.querySelectorAll('.screen').forEach(s => s.style.display = 'none');
      document.getElementById(target + '-screen').style.display = 'block';

      if (target === 'dashboard') {
        renderCharts();
      }
    });
  });
}

// Main Render Function
function render() {
  renderMetrics();
  renderTransactions();
  renderBudgets();
  renderGoals();
  renderCharts();
}

function renderMetrics() {
  const netWorth = accounts.reduce((acc, a) => acc + a.balance, 0);
  const totalIncome = transactions.filter(t => t.type === 'INCOME').reduce((acc, t) => acc + t.amount, 0);
  const totalExpense = transactions.filter(t => t.type === 'EXPENSE').reduce((acc, t) => acc + t.amount, 0);
  const netCashFlow = totalIncome - totalExpense;
  const savingsRate = totalIncome > 0 ? ((netCashFlow / totalIncome) * 100).toFixed(1) : 0;

  document.getElementById('net-worth-display').innerText = formatCurrency(netWorth);
  document.getElementById('total-income-display').innerText = '+' + formatCurrency(totalIncome);
  document.getElementById('total-expense-display').innerText = '-' + formatCurrency(totalExpense);
  document.getElementById('savings-rate-display').innerText = `Savings Rate: ${savingsRate}%`;
}

function renderTransactions() {
  const listEl = document.getElementById('transactions-list');
  const searchQuery = document.getElementById('search-tx')?.value.toLowerCase() || '';
  const filterType = document.getElementById('filter-tx-type')?.value || 'ALL';

  const filtered = transactions.filter(tx => {
    const matchesSearch = tx.title.toLowerCase().includes(searchQuery) || tx.category.toLowerCase().includes(searchQuery);
    const matchesFilter = filterType === 'ALL' || tx.type === filterType;
    return matchesSearch && matchesFilter;
  });

  if (filtered.length === 0) {
    listEl.innerHTML = `<div style="text-align:center; padding:30px; color:var(--text-muted)">No transactions found.</div>`;
    return;
  }

  listEl.innerHTML = filtered.map(tx => {
    const isExpense = tx.type === 'EXPENSE';
    const amountClass = isExpense ? 'color: var(--danger-rose)' : 'color: var(--primary-emerald-light)';
    const prefix = isExpense ? '-' : '+';
    const iconBg = isExpense ? 'rgba(239,68,68,0.15)' : 'rgba(16,185,129,0.15)';
    const dateStr = new Date(tx.date).toLocaleDateString('en-US', { month: 'short', day: 'numeric' });

    return `
      <div class="transaction-item">
        <div style="display:flex; align-items:center; gap:14px;">
          <div class="tx-icon" style="background:${iconBg}; color:${isExpense ? 'var(--danger-rose)' : 'var(--primary-emerald)'}">
            ${tx.category.charAt(0)}
          </div>
          <div>
            <div style="font-weight:700;">${tx.title}</div>
            <div style="font-size:12px; color:var(--text-muted);">${tx.category} • ${tx.account} • ${dateStr}</div>
          </div>
        </div>
        <div style="display:flex; align-items:center; gap:14px;">
          <span class="tx-amount" style="${amountClass}">${prefix}${formatCurrency(tx.amount)}</span>
          <button class="btn btn-outline" style="padding:4px 8px; font-size:12px;" onclick="deleteTransaction(${tx.id})">🗑️</button>
        </div>
      </div>
    `;
  }).join('');
}

function deleteTransaction(id) {
  transactions = transactions.filter(t => t.id !== id);
  saveState();
}

function renderBudgets() {
  const container = document.getElementById('budget-list-container');
  if (!container) return;

  const catSpend = {};
  transactions.filter(t => t.type === 'EXPENSE').forEach(t => {
    catSpend[t.category] = (catSpend[t.category] || 0) + t.amount;
  });

  container.innerHTML = budgets.map(b => {
    const spent = catSpend[b.category] || 0;
    const pct = b.limit > 0 ? Math.min(Math.round((spent / b.limit) * 100), 120) : 0;
    let badgeClass = 'badge-safe';
    let badgeText = 'On Track';

    if (pct > 100) { badgeClass = 'badge-danger'; badgeText = 'Exceeded'; }
    else if (pct >= 80) { badgeClass = 'badge-warning'; badgeText = 'Near Limit'; }

    return `
      <div class="card" style="margin-bottom:16px; padding:18px;">
        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:8px;">
          <div style="display:flex; align-items:center; gap:10px;">
            <strong style="font-size:16px;">${b.category}</strong>
            <span class="badge ${badgeClass}">${badgeText}</span>
          </div>
          <button class="btn btn-outline" style="padding:4px 10px; font-size:12px;" onclick="openEditBudgetModal('${b.category}', ${b.limit})">Edit Cap</button>
        </div>
        <div style="display:flex; justify-content:space-between; font-size:13px; color:var(--text-muted);">
          <span>${formatCurrency(spent)} spent</span>
          <span>${formatCurrency(b.limit)} limit (${pct}%)</span>
        </div>
        <div class="progress-track">
          <div class="progress-fill" style="width:${Math.min(pct, 100)}%; background:${pct > 100 ? 'var(--danger-rose)' : pct >= 80 ? 'var(--warning-amber)' : 'var(--primary-emerald)'}"></div>
        </div>
      </div>
    `;
  }).join('');
}

function renderGoals() {
  const container = document.getElementById('goals-list-container');
  if (!container) return;

  container.innerHTML = goals.map(g => {
    const pct = Math.min(Math.round((g.current / g.target) * 100), 100);

    return `
      <div class="card" style="margin-bottom:16px; padding:20px;">
        <div style="display:flex; justify-content:space-between; align-items:center; margin-bottom:12px;">
          <div>
            <strong style="font-size:18px;">${g.title}</strong>
            <div style="font-size:12px; color:var(--text-muted);">Target Date: ${g.date}</div>
          </div>
          <span style="font-size:22px; font-weight:800; color:var(--primary-emerald-light);">${pct}%</span>
        </div>
        <div class="progress-track" style="height:10px;">
          <div class="progress-fill" style="width:${pct}%; background: linear-gradient(90deg, var(--primary-emerald), var(--accent-indigo));"></div>
        </div>
        <div style="display:flex; justify-content:space-between; align-items:center; margin-top:16px;">
          <span style="font-weight:700;">${formatCurrency(g.current)} / ${formatCurrency(g.target)}</span>
          <div style="display:flex; gap:8px;">
            <button class="btn btn-secondary" style="padding:6px 12px; font-size:13px;" onclick="adjustGoal(${g.id}, -100)">- $100</button>
            <button class="btn btn-primary" style="padding:6px 14px; font-size:13px;" onclick="adjustGoal(${g.id}, 250)">+ $250 Deposit</button>
          </div>
        </div>
      </div>
    `;
  }).join('');
}

function adjustGoal(id, delta) {
  goals = goals.map(g => {
    if (g.id === id) {
      const updated = Math.max(0, Math.min(g.target, g.current + delta));
      return { ...g, current: updated };
    }
    return g;
  });
  saveState();
}

function renderCharts() {
  const catSpend = {};
  transactions.filter(t => t.type === 'EXPENSE').forEach(t => {
    catSpend[t.category] = (catSpend[t.category] || 0) + t.amount;
  });

  const categories = Object.keys(catSpend);
  const values = Object.values(catSpend);

  // Donut Chart
  const donutCtx = document.getElementById('donutChartCanvas')?.getContext('2d');
  if (donutCtx) {
    if (donutChart) donutChart.destroy();
    donutChart = new Chart(donutCtx, {
      type: 'doughnut',
      data: {
        labels: categories,
        datasets: [{
          data: values,
          backgroundColor: ['#6366F1', '#10B981', '#F59E0B', '#EC4899', '#3B82F6', '#8B5CF6', '#06B6D4'],
          borderWidth: 2,
          borderColor: '#1e293b'
        }]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { position: 'bottom', labels: { color: '#f8fafc', font: { family: 'Plus Jakarta Sans' } } }
        },
        cutout: '70%'
      }
    });
  }

  // Bar Chart
  const barCtx = document.getElementById('barChartCanvas')?.getContext('2d');
  if (barCtx) {
    if (barChart) barChart.destroy();
    const labels = budgets.map(b => b.category);
    const limits = budgets.map(b => b.limit);
    const actuals = budgets.map(b => catSpend[b.category] || 0);

    barChart = new Chart(barCtx, {
      type: 'bar',
      data: {
        labels: labels,
        datasets: [
          { label: 'Budget Cap', data: limits, backgroundColor: 'rgba(99, 102, 241, 0.4)', borderRadius: 6 },
          { label: 'Actual Spent', data: actuals, backgroundColor: 'rgba(16, 185, 129, 0.85)', borderRadius: 6 }
        ]
      },
      options: {
        responsive: true,
        plugins: {
          legend: { labels: { color: '#f8fafc' } }
        },
        scales: {
          x: { ticks: { color: '#94a3b8' }, grid: { color: 'rgba(255,255,255,0.05)' } },
          y: { ticks: { color: '#94a3b8' }, grid: { color: 'rgba(255,255,255,0.05)' } }
        }
      }
    });
  }
}

// Modal Dialog Handlers
function initModals() {
  document.getElementById('open-add-tx-btn').addEventListener('click', () => {
    document.getElementById('add-tx-modal').classList.add('active');
  });

  document.getElementById('close-add-tx-modal').addEventListener('click', () => {
    document.getElementById('add-tx-modal').classList.remove('active');
  });

  document.getElementById('add-tx-form').addEventListener('submit', (e) => {
    e.preventDefault();
    const title = document.getElementById('tx-title').value;
    const amount = parseFloat(document.getElementById('tx-amount').value);
    const type = document.getElementById('tx-type').value;
    const category = document.getElementById('tx-category').value;
    const account = document.getElementById('tx-account').value;

    if (!title || isNaN(amount) || amount <= 0) return;

    transactions.unshift({
      id: Date.now(),
      title,
      amount,
      type,
      category,
      account,
      date: Date.now()
    });

    document.getElementById('add-tx-modal').classList.remove('active');
    document.getElementById('add-tx-form').reset();
    saveState();
  });
}

// Global scope bindings
window.deleteTransaction = deleteTransaction;
window.adjustGoal = adjustGoal;
window.openEditBudgetModal = function(catName, currentLimit) {
  const newLimit = prompt(`Enter new monthly budget cap for ${catName}:`, currentLimit);
  if (newLimit !== null) {
    const val = parseFloat(newLimit);
    if (!isNaN(val) && val > 0) {
      budgets = budgets.map(b => b.category === catName ? { ...b, limit: val } : b);
      saveState();
    }
  }
};

document.addEventListener('DOMContentLoaded', () => {
  initNavigation();
  initModals();
  render();
});
