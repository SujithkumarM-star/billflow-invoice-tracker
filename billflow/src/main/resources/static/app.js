let allInvoices = [];
let currentFilter = 'ALL';

const fmt = n => '₹' + Number(n || 0).toLocaleString('en-IN', { minimumFractionDigits: 2, maximumFractionDigits: 2 });

function showToast(msg) {
    const t = document.getElementById('toast');
    t.textContent = msg;
    t.classList.add('show');
    setTimeout(() => t.classList.remove('show'), 2600);
}

function openModal(id) { document.getElementById(id).classList.add('open'); }
function closeModal(id) { document.getElementById(id).classList.remove('open'); }

function setFilter(status, btn) {
    currentFilter = status;
    document.querySelectorAll('.nav-btn').forEach(b => b.classList.remove('active'));
    btn.classList.add('active');
    document.getElementById('tableTitle').textContent = status === 'ALL' ? 'All Invoices' : status + ' Invoices';
    renderTable();
}

function updatePreview() {
    const qty = parseFloat(document.getElementById('itemQty').value) || 0;
    const price = parseFloat(document.getElementById('itemPrice').value) || 0;
    const gst = parseFloat(document.getElementById('gstRate').value) || 0;
    const total = qty * price * (1 + gst / 100);
    document.getElementById('liveTotal').textContent = fmt(total);
}

async function loadAll() {
    const [dash, clients, invoices] = await Promise.all([
        fetch('/api/dashboard').then(r => r.json()),
        fetch('/api/clients').then(r => r.json()),
        fetch('/api/invoices').then(r => r.json())
    ]);

    allInvoices = invoices;

    // KPI cards + Collection Rate bar
    document.getElementById('totalBilled').textContent = fmt(dash.totalBilled);
    document.getElementById('totalCollected').textContent = fmt(dash.totalCollected);
    document.getElementById('pendingDues').textContent = fmt(dash.pendingDues);
    const pct = dash.totalBilled > 0 ? Math.round((dash.totalCollected / dash.totalBilled) * 100) : 0;
    document.getElementById('collectionBar').style.width = pct + '%';
    document.getElementById('collectionPct').textContent = pct + '% collection rate';
    document.getElementById('invoiceCountText').textContent = invoices.length + ' total invoices';

    // Sidebar badge counts
    const counts = { ALL: invoices.length, PAID: 0, SENT: 0, OVERDUE: 0 };
    invoices.forEach(i => { if (counts[i.status] !== undefined) counts[i.status]++; });
    Object.keys(counts).forEach(k => document.getElementById('cnt-' + k).textContent = counts[k]);
    document.getElementById('overdueAlertText').textContent =
        counts.OVERDUE > 0 ? `${counts.OVERDUE} overdue invoice(s) need follow-up` : 'No overdue invoices';

    // Client dropdown
    document.getElementById('clientSelect').innerHTML = clients
        .map(c => `<option value="${c.id}">${c.name}</option>`).join('');

    renderTable();
}

function renderTable() {
    const q = document.getElementById('searchInput').value.trim().toLowerCase();
    const filtered = allInvoices.filter(inv => {
        const matchStatus = currentFilter === 'ALL' || inv.status === currentFilter;
        const matchQuery = !q || inv.client.name.toLowerCase().includes(q) || ('#' + inv.id).includes(q);
        return matchStatus && matchQuery;
    });

    const tbody = document.getElementById('invoiceTable');
    if (filtered.length === 0) {
        tbody.innerHTML = `<tr><td colspan="6" style="text-align:center;color:#64748b;padding:32px;">No matching invoices found.</td></tr>`;
        return;
    }

    tbody.innerHTML = filtered.map(inv => `
    <tr>
      <td class="mono">#INV-${String(inv.id).padStart(3, '0')}</td>
      <td><strong>${inv.client.name}</strong><div class="client-sub">${inv.client.email}</div></td>
      <td class="mono">${inv.dueDate || '-'}</td>
      <td class="mono">${fmt(inv.totalAmount)}</td>
      <td><span class="badge ${inv.status}">${inv.status}</span></td>
      <td>
        <div class="actions">
          ${inv.status !== 'PAID' ? `<button class="btn btn-sm btn-pay" onclick="markPaid(${inv.id})">Mark Paid</button>` : ''}
          <a class="btn btn-sm btn-pdf" href="/api/invoices/${inv.id}/pdf">PDF</a>
        </div>
      </td>
    </tr>
  `).join('');
}

async function addClient() {
    const name = document.getElementById('cName').value.trim();
    const email = document.getElementById('cEmail').value.trim();
    const gstin = document.getElementById('cGstin').value.trim();
    if (!name || !email) return showToast('Enter client name and email');

    await fetch('/api/clients', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, email, gstin })
    });
    document.getElementById('cName').value = '';
    document.getElementById('cEmail').value = '';
    document.getElementById('cGstin').value = '';
    closeModal('clientModal');
    showToast('Client added successfully!');
    loadAll();
}

async function createInvoice() {
    const clientId = document.getElementById('clientSelect').value;
    const description = document.getElementById('itemDesc').value.trim();
    const quantity = parseInt(document.getElementById('itemQty').value);
    const unitPrice = parseFloat(document.getElementById('itemPrice').value);
    const gstRate = parseFloat(document.getElementById('gstRate').value) || 18;
    const dueDate = document.getElementById('dueDate').value || null;
    if (!clientId || !description || !unitPrice) return showToast('Fill client, item, and price');

    await fetch(`/api/invoices/${clientId}`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ dueDate, gstRate, items: [{ description, quantity, unitPrice }] })
    });
    document.getElementById('itemDesc').value = '';
    document.getElementById('itemPrice').value = '';
    document.getElementById('liveTotal').textContent = '₹0.00';
    closeModal('invoiceModal');
    showToast('Invoice created!');
    loadAll();
}

async function markPaid(id) {
    await fetch(`/api/invoices/${id}/pay`, { method: 'PATCH' });
    showToast(`Invoice #INV-${String(id).padStart(3, '0')} marked as PAID`);
    loadAll();
}

loadAll();