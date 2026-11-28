/**
 * Employee Management System (EMS) - Frontend JavaScript
 * Connects modern SPA UI to the Java 21 Backend REST API
 */

const API_BASE = '';
let currentEmployees = [];

// =========================================================================
// INITIALIZATION
// =========================================================================

document.addEventListener('DOMContentLoaded', () => {
  initTabs();
  initModals();
  initForms();
  initSearch();
  initDemos();

  // Load initial data
  loadDashboardStats();
  loadEmployees();
  populateCastingDropdown();
  runConstructorTrace('developer');
});

// =========================================================================
// TAB NAVIGATION
// =========================================================================

function initTabs() {
  const tabs = document.querySelectorAll('.nav-tab');
  tabs.forEach(tab => {
    tab.addEventListener('click', () => {
      const targetId = tab.getAttribute('data-tab');
      navigateToTab(targetId);
    });
  });
}

function navigateToTab(tabId) {
  // Update nav buttons
  document.querySelectorAll('.nav-tab').forEach(t => {
    t.classList.toggle('active', t.getAttribute('data-tab') === tabId);
  });

  // Update tab content sections
  document.querySelectorAll('.tab-content').forEach(section => {
    section.classList.toggle('active', section.id === tabId);
  });

  // Tab-specific refreshes
  if (tabId === 'tab-dashboard') {
    loadDashboardStats();
  } else if (tabId === 'tab-directory') {
    loadEmployees();
  } else if (tabId === 'tab-polymorphism') {
    populateCastingDropdown();
    runRuntimePolymorphismDemo();
  }
}

// =========================================================================
// DASHBOARD STATS
// =========================================================================

async function loadDashboardStats() {
  try {
    const res = await fetch(`${API_BASE}/api/stats`);
    if (!res.ok) throw new Error('Failed to fetch stats');
    const data = await res.json();

    document.getElementById('statTotalEmployees').textContent = data.totalEmployees;
    document.getElementById('statTotalManagers').textContent = data.totalManagers;
    document.getElementById('statTotalDevelopers').textContent = data.totalDevelopers;
    document.getElementById('statTotalTesters').textContent = data.totalTesters;
    document.getElementById('statTotalHR').textContent = data.totalHR;

    document.getElementById('statTotalPayroll').textContent = formatCurrency(data.totalPayroll);
    document.getElementById('statAverageSalary').textContent = formatCurrency(data.averageSalary);
  } catch (err) {
    console.error('Error loading stats:', err);
  }
}

// =========================================================================
// EMPLOYEE DIRECTORY & CRUD
// =========================================================================

async function loadEmployees(searchQuery = '') {
  try {
    const url = searchQuery
      ? `${API_BASE}/api/employees?q=${encodeURIComponent(searchQuery)}`
      : `${API_BASE}/api/employees`;

    const res = await fetch(url);
    if (!res.ok) throw new Error('Failed to fetch employees');
    currentEmployees = await res.json();
    renderEmployeeTable(currentEmployees);
    populateCastingDropdown();
  } catch (err) {
    console.error('Error loading employees:', err);
    document.getElementById('employeeTableBody').innerHTML = `
      <tr><td colspan="8" class="text-center py-4 text-danger">Failed to load employee records from backend.</td></tr>
    `;
  }
}

function renderEmployeeTable(employees) {
  const tbody = document.getElementById('employeeTableBody');
  document.getElementById('employeeCountText').textContent = `Showing ${employees.length} employee${employees.length === 1 ? '' : 's'}`;

  if (!employees || employees.length === 0) {
    tbody.innerHTML = `
      <tr><td colspan="8" class="text-center py-4 text-muted">No matching employee records found.</td></tr>
    `;
    return;
  }

  tbody.innerHTML = employees.map(emp => {
    const roleBadgeClass = getRoleBadgeClass(emp.role);
    return `
      <tr>
        <td><strong>#${emp.id}</strong></td>
        <td>
          <div style="font-weight:600; color:var(--gray-900);">${escapeHtml(emp.name)}</div>
          <small class="text-muted" style="font-family:var(--font-mono); font-size:0.75rem;">${emp.className}.java</small>
        </td>
        <td><span class="role-badge ${roleBadgeClass}">${escapeHtml(emp.role)}</span></td>
        <td>${escapeHtml(emp.department)}</td>
        <td>${escapeHtml(emp.designation)}</td>
        <td>${formatCurrency(emp.basicSalary)}</td>
        <td>
          <strong style="color:var(--primary); font-size:0.95rem;">${formatCurrency(emp.calculatedSalary)}</strong>
          ${emp.calculatedTax ? `<div style="font-size:0.72rem; color:var(--gray-500);">Tax: -${formatCurrency(emp.calculatedTax)}</div>` : ''}
        </td>
        <td>
          <div class="flex-row gap-2">
            <button class="btn btn-outline btn-sm" onclick="inspectEmployee(${emp.id})" title="Inspect OOP Concepts">
              Inspect OOP
            </button>
            <button class="btn btn-outline btn-sm" onclick="openEditModal(${emp.id})" title="Edit Details">
              Edit
            </button>
            <button class="btn-danger-sm" onclick="deleteEmployee(${emp.id}, '${escapeJs(emp.name)}')" title="Delete Record">
              Delete
            </button>
          </div>
        </td>
      </tr>
    `;
  }).join('');
}

function getRoleBadgeClass(role) {
  const r = (role || '').toLowerCase();
  if (r.includes('manager')) return 'role-badge-manager';
  if (r.includes('developer')) return 'role-badge-developer';
  if (r.includes('tester')) return 'role-badge-tester';
  if (r.includes('hr')) return 'role-badge-hr';
  return 'badge-info';
}

function initSearch() {
  const searchInput = document.getElementById('employeeSearchInput');
  let debounceTimeout = null;
  searchInput.addEventListener('input', (e) => {
    clearTimeout(debounceTimeout);
    debounceTimeout = setTimeout(() => {
      loadEmployees(e.target.value.trim());
    }, 250);
  });

  document.getElementById('refreshEmployeesBtn').addEventListener('click', () => {
    searchInput.value = '';
    loadEmployees();
    loadDashboardStats();
  });
}

// =========================================================================
// MODALS & FORMS
// =========================================================================

function initModals() {
  // Add Employee Modal
  const addModal = document.getElementById('employeeModal');
  document.getElementById('openAddModalBtn').addEventListener('click', () => {
    openAddModal();
  });
  document.getElementById('closeEmployeeModalBtn').addEventListener('click', () => {
    addModal.classList.remove('active');
  });
  document.getElementById('cancelModalBtn').addEventListener('click', () => {
    addModal.classList.remove('active');
  });

  // View Details Modal
  const viewModal = document.getElementById('viewDetailsModal');
  document.getElementById('closeViewModalBtn').addEventListener('click', () => {
    viewModal.classList.remove('active');
  });
  document.getElementById('closeViewBtn').addEventListener('click', () => {
    viewModal.classList.remove('active');
  });
}

function openAddModal() {
  document.getElementById('formMode').value = 'add';
  document.getElementById('modalTitle').textContent = 'Add New Employee';
  document.getElementById('employeeForm').reset();
  document.getElementById('formRole').disabled = false;
  document.getElementById('roleSelectGroup').style.display = 'block';
  updateDynamicRoleFields('developer');
  document.getElementById('employeeModal').classList.add('active');
}

function openEditModal(id) {
  const emp = currentEmployees.find(e => e.id === id);
  if (!emp) return;

  document.getElementById('formMode').value = 'edit';
  document.getElementById('formEmployeeId').value = emp.id;
  document.getElementById('modalTitle').textContent = `Edit Employee: ${emp.name} (#${emp.id})`;

  document.getElementById('formName').value = emp.name;
  document.getElementById('formDepartment').value = emp.department;
  document.getElementById('formDesignation').value = emp.designation;
  document.getElementById('formBasicSalary').value = emp.basicSalary;

  // Lock role dropdown on edit to preserve inheritance class instance
  const roleSelect = document.getElementById('formRole');
  const roleKey = (emp.role || 'developer').toLowerCase();
  roleSelect.value = roleKey.includes('manager') ? 'manager' :
                     roleKey.includes('developer') ? 'developer' :
                     roleKey.includes('tester') ? 'tester' : 'hr';
  roleSelect.disabled = true;

  updateDynamicRoleFields(roleSelect.value);

  // Populate role-specific fields
  if (roleSelect.value === 'manager') {
    document.getElementById('mgrTeamSize').value = emp.teamSize || 5;
    document.getElementById('mgrBudget').value = emp.departmentBudget || 100000;
    document.getElementById('mgrBonus').value = emp.bonusPercentage || 15;
  } else if (roleSelect.value === 'developer') {
    document.getElementById('devLanguage').value = emp.programmingLanguage || 'Java';
    document.getElementById('devCerts').value = emp.certificationsCount || 2;
    document.getElementById('devOvertime').value = emp.overtimeHours || 0;
    document.getElementById('devRate').value = emp.hourlyOvertimeRate || 50;
  } else if (roleSelect.value === 'tester') {
    document.getElementById('tstTool').value = emp.testingTool || 'Selenium';
    document.getElementById('tstCerts').value = emp.certificationsCount || 1;
    document.getElementById('tstBugs').value = emp.bugsReported || 0;
    document.getElementById('tstRate').value = emp.bugIncentiveRate || 60;
  } else if (roleSelect.value === 'hr') {
    document.getElementById('hrTarget').value = emp.recruitmentTarget || 10;
    document.getElementById('hrHired').value = emp.employeesHired || 0;
    document.getElementById('hrComm').value = emp.commissionPerHire || 350;
  }

  document.getElementById('employeeModal').classList.add('active');
}

function initForms() {
  const roleSelect = document.getElementById('formRole');
  roleSelect.addEventListener('change', (e) => {
    updateDynamicRoleFields(e.target.value);
  });

  const employeeForm = document.getElementById('employeeForm');
  employeeForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    await handleFormSubmit();
  });
}

function updateDynamicRoleFields(role) {
  document.getElementById('fieldsManager').style.display = (role === 'manager') ? 'block' : 'none';
  document.getElementById('fieldsDeveloper').style.display = (role === 'developer') ? 'block' : 'none';
  document.getElementById('fieldsTester').style.display = (role === 'tester') ? 'block' : 'none';
  document.getElementById('fieldsHR').style.display = (role === 'hr') ? 'block' : 'none';

  const titleMap = {
    manager: 'Manager Attributes (Single Inheritance)',
    developer: 'Developer Attributes (Multilevel Inheritance)',
    tester: 'Tester Attributes (Multilevel & Hierarchical Inheritance)',
    hr: 'HR Specialist Attributes (Hierarchical Inheritance)'
  };
  document.getElementById('subclassFieldsTitle').textContent = titleMap[role] || 'Subclass Attributes';
}

async function handleFormSubmit() {
  const mode = document.getElementById('formMode').value;
  const role = document.getElementById('formRole').value;

  const payload = {
    name: document.getElementById('formName').value.trim(),
    department: document.getElementById('formDepartment').value.trim(),
    designation: document.getElementById('formDesignation').value.trim(),
    basicSalary: parseFloat(document.getElementById('formBasicSalary').value) || 0,
    role: role
  };

  // Attach role-specific attributes
  if (role === 'manager') {
    payload.teamSize = parseInt(document.getElementById('mgrTeamSize').value) || 1;
    payload.departmentBudget = parseFloat(document.getElementById('mgrBudget').value) || 0;
    payload.bonusPercentage = parseFloat(document.getElementById('mgrBonus').value) || 0;
  } else if (role === 'developer') {
    payload.programmingLanguage = document.getElementById('devLanguage').value.trim();
    payload.certificationsCount = parseInt(document.getElementById('devCerts').value) || 0;
    payload.overtimeHours = parseInt(document.getElementById('devOvertime').value) || 0;
    payload.hourlyOvertimeRate = parseFloat(document.getElementById('devRate').value) || 0;
  } else if (role === 'tester') {
    payload.testingTool = document.getElementById('tstTool').value.trim();
    payload.certificationsCount = parseInt(document.getElementById('tstCerts').value) || 0;
    payload.bugsReported = parseInt(document.getElementById('tstBugs').value) || 0;
    payload.bugIncentiveRate = parseFloat(document.getElementById('tstRate').value) || 0;
  } else if (role === 'hr') {
    payload.recruitmentTarget = parseInt(document.getElementById('hrTarget').value) || 0;
    payload.employeesHired = parseInt(document.getElementById('hrHired').value) || 0;
    payload.commissionPerHire = parseFloat(document.getElementById('hrComm').value) || 0;
  }

  try {
    let res;
    if (mode === 'add') {
      res = await fetch(`${API_BASE}/api/employees`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
    } else {
      const id = document.getElementById('formEmployeeId').value;
      res = await fetch(`${API_BASE}/api/employees/${id}`, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
    }

    if (!res.ok) {
      const errData = await res.json();
      throw new Error(errData.error || 'Operation failed');
    }

    // Close modal & reload data
    document.getElementById('employeeModal').classList.remove('active');
    await loadEmployees();
    await loadDashboardStats();
  } catch (err) {
    alert(`Error: ${err.message}`);
  }
}

async function deleteEmployee(id, name) {
  if (!confirm(`Are you sure you want to delete employee #${id}: "${name}"?\nThis demonstrates removing an object from the ArrayList<Employee> repository.`)) {
    return;
  }

  try {
    const res = await fetch(`${API_BASE}/api/employees/${id}`, {
      method: 'DELETE'
    });
    if (!res.ok) throw new Error('Failed to delete employee');

    await loadEmployees();
    await loadDashboardStats();
  } catch (err) {
    alert(`Delete failed: ${err.message}`);
  }
}

// =========================================================================
// INSPECT EMPLOYEE OOP DETAILS (MODAL)
// =========================================================================

function inspectEmployee(id) {
  const emp = currentEmployees.find(e => e.id === id);
  if (!emp) return;

  const body = document.getElementById('viewModalBody');
  document.getElementById('viewModalTitle').textContent = `OOP Inspection: ${emp.name} (#${emp.id})`;

  let roleDetailsHtml = '';
  if (emp.role === 'Manager') {
    roleDetailsHtml = `
      <div class="inspect-item"><span>Team Size</span><strong>${emp.teamSize} members</strong></div>
      <div class="inspect-item"><span>Department Budget</span><strong>${formatCurrency(emp.departmentBudget)}</strong></div>
      <div class="inspect-item"><span>Bonus Percentage</span><strong>${emp.bonusPercentage}%</strong></div>
      <div class="inspect-item"><span>Management Allowance</span><strong>${formatCurrency(emp.managementAllowance)}</strong></div>
    `;
  } else if (emp.role === 'Developer') {
    roleDetailsHtml = `
      <div class="inspect-item"><span>Technical Domain</span><strong>${escapeHtml(emp.technicalDomain)}</strong></div>
      <div class="inspect-item"><span>Primary Language</span><strong>${escapeHtml(emp.programmingLanguage)}</strong></div>
      <div class="inspect-item"><span>Certifications</span><strong>${emp.certificationsCount} Certified</strong></div>
      <div class="inspect-item"><span>Overtime Pay</span><strong>${emp.overtimeHours} hrs @ $${emp.hourlyOvertimeRate}/hr</strong></div>
    `;
  } else if (emp.role === 'Tester') {
    roleDetailsHtml = `
      <div class="inspect-item"><span>Technical Domain</span><strong>${escapeHtml(emp.technicalDomain)}</strong></div>
      <div class="inspect-item"><span>Testing Framework</span><strong>${escapeHtml(emp.testingTool)}</strong></div>
      <div class="inspect-item"><span>Bugs Reported</span><strong>${emp.bugsReported} Bugs</strong></div>
      <div class="inspect-item"><span>Bug Incentive Rate</span><strong>$${emp.bugIncentiveRate}/bug</strong></div>
    `;
  } else if (emp.role === 'HR') {
    roleDetailsHtml = `
      <div class="inspect-item"><span>Recruitment Target</span><strong>${emp.recruitmentTarget} candidates</strong></div>
      <div class="inspect-item"><span>Hired Count</span><strong>${emp.employeesHired} hired</strong></div>
      <div class="inspect-item"><span>Commission Per Hire</span><strong>$${emp.commissionPerHire}/candidate</strong></div>
      <div class="inspect-item"><span>HR Allowance</span><strong>$3,000.00</strong></div>
    `;
  }

  body.innerHTML = `
    <!-- 1. Encapsulated Identity -->
    <div class="inspect-section">
      <h4>1. Encapsulated Base Attributes (Parent: Employee.java)</h4>
      <div class="inspect-grid">
        <div class="inspect-item"><span>Employee ID</span><strong>#${emp.id}</strong></div>
        <div class="inspect-item"><span>Employee Name</span><strong>${escapeHtml(emp.name)}</strong></div>
        <div class="inspect-item"><span>Department</span><strong>${escapeHtml(emp.department)}</strong></div>
        <div class="inspect-item"><span>Designation</span><strong>${escapeHtml(emp.designation)}</strong></div>
        <div class="inspect-item"><span>Base Salary</span><strong>${formatCurrency(emp.basicSalary)}</strong></div>
        <div class="inspect-item"><span>Gross Calculated Salary</span><strong style="color:var(--primary); font-size:1.05rem;">${formatCurrency(emp.calculatedSalary)}</strong></div>
      </div>
    </div>

    <!-- 2. Inheritance Type & Lineage -->
    <div class="inspect-section">
      <h4>2. Inheritance Classification &amp; Lineage</h4>
      <div class="oop-note-box mb-2">
        <strong>Pattern:</strong> ${escapeHtml(emp.inheritanceType)}<br>
        <strong>Runtime Class:</strong> <code>com.ems.model.${emp.className}</code>
      </div>
    </div>

    <!-- 3. Subclass Specific Attributes -->
    <div class="inspect-section">
      <h4>3. Subclass Encapsulated Attributes (${emp.role})</h4>
      <div class="inspect-grid">
        ${roleDetailsHtml}
      </div>
    </div>

    <!-- 4. Multiple Inheritance of Type (Interfaces) -->
    ${emp.taxRegime ? `
    <div class="inspect-section">
      <h4>4. Interfaces Implemented (Multiple Type Inheritance)</h4>
      <div class="inspect-grid">
        <div class="inspect-item"><span>TaxCalculable Interface</span><strong>${escapeHtml(emp.taxRegime)} (-${formatCurrency(emp.calculatedTax)})</strong></div>
        <div class="inspect-item"><span>Appraisable Interface</span><strong>${escapeHtml(emp.performanceRating)} (Score: ${emp.appraisalScore}/100)</strong></div>
      </div>
    </div>
    ` : ''}

    <!-- 5. Subclass-Specific Action (Downcasting Target) -->
    <div class="inspect-section">
      <h4>5. Subclass Specific Behavior (Downcasting Output)</h4>
      <div class="cast-output-pill">${escapeHtml(emp.roleTask)}</div>
    </div>
  `;

  document.getElementById('viewDetailsModal').classList.add('active');
}

// =========================================================================
// POLYMORPHISM & INHERITANCE DEMOS
// =========================================================================

function initDemos() {
  // Method Overloading Form
  const overloadForm = document.getElementById('overloadingForm');
  overloadForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    const basicSalary = parseFloat(document.getElementById('overloadBasic').value) || 0;
    const bonus = parseFloat(document.getElementById('overloadBonus').value) || 0;
    const allowance = parseFloat(document.getElementById('overloadAllowance').value) || 0;

    try {
      const res = await fetch(`${API_BASE}/api/demo/overloading`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ basicSalary, bonus, allowance })
      });
      const data = await res.json();

      document.getElementById('resSig1').textContent = formatCurrency(data.result1);
      document.getElementById('resSig2').textContent = formatCurrency(data.result2);
      document.getElementById('resSig3').textContent = formatCurrency(data.result3);
    } catch (err) {
      console.error('Overloading demo failed:', err);
    }
  });

  // Upcasting / Downcasting demo
  document.getElementById('runCastingDemoBtn').addEventListener('click', () => {
    const sel = document.getElementById('castingEmployeeSelect');
    if (sel.value) {
      runCastingDemo(parseInt(sel.value));
    }
  });

  // Runtime Polymorphism Button
  document.getElementById('runRuntimePolymorphismBtn').addEventListener('click', () => {
    runRuntimePolymorphismDemo();
  });

  // Constructor Chaining Button
  document.getElementById('runConstructorTraceBtn').addEventListener('click', () => {
    const type = document.getElementById('chainingTypeSelect').value;
    runConstructorTrace(type);
  });
}

function populateCastingDropdown() {
  const sel = document.getElementById('castingEmployeeSelect');
  if (!sel) return;
  sel.innerHTML = currentEmployees.map(e => `
    <option value="${e.id}">${e.name} (#${e.id} - ${e.role})</option>
  `).join('');

  if (currentEmployees.length > 0 && !sel.value) {
    sel.value = currentEmployees[0].id;
  }
}

async function runCastingDemo(empId) {
  try {
    const res = await fetch(`${API_BASE}/api/demo/casting?id=${empId}`);
    if (!res.ok) throw new Error('Casting inspection failed');
    const data = await res.json();

    document.getElementById('castUpcastDesc').textContent = data.upcastingDescription;

    const tagsContainer = document.getElementById('castInstanceofTags');
    tagsContainer.innerHTML = `
      <span class="tag-badge ${data.isManager ? 'tag-true' : 'tag-false'}">instanceof Manager: ${data.isManager}</span>
      <span class="tag-badge ${data.isTechnicalEmployee ? 'tag-true' : 'tag-false'}">instanceof TechnicalEmployee: ${data.isTechnicalEmployee}</span>
      <span class="tag-badge ${data.isDeveloper ? 'tag-true' : 'tag-false'}">instanceof Developer: ${data.isDeveloper}</span>
      <span class="tag-badge ${data.isTester ? 'tag-true' : 'tag-false'}">instanceof Tester: ${data.isTester}</span>
      <span class="tag-badge ${data.isHR ? 'tag-true' : 'tag-false'}">instanceof HR: ${data.isHR}</span>
    `;

    document.getElementById('castSubclassMethod').textContent = data.subclassSpecificMethodName;
    document.getElementById('castMethodOutput').textContent = data.subclassSpecificMethodOutput;
    document.getElementById('castSafetyNote').innerHTML = `<strong>Safety Check:</strong> ${escapeHtml(data.safetyCheckExplanation)}`;
  } catch (err) {
    console.error('Casting inspection error:', err);
  }
}

async function runRuntimePolymorphismDemo() {
  const tbody = document.getElementById('runtimePolyTableBody');
  tbody.innerHTML = `<tr><td colspan="6" class="text-center py-3">Resolving dynamic method dispatch...</td></tr>`;

  try {
    const res = await fetch(`${API_BASE}/api/demo/runtime-polymorphism`);
    if (!res.ok) throw new Error('Dynamic dispatch call failed');
    const list = await res.json();

    tbody.innerHTML = list.map(item => `
      <tr>
        <td>
          <strong>${escapeHtml(item.name)}</strong>
          <div style="font-size:0.75rem; color:var(--gray-500);">ID: #${item.id}</div>
        </td>
        <td><span class="badge badge-primary">Employee (Parent Ref)</span></td>
        <td><strong style="color:var(--gray-900); font-family:var(--font-mono);">${item.actualRuntimeClass}</strong></td>
        <td><code style="color:var(--primary); font-weight:600;">${item.invokedMethodName}</code></td>
        <td style="font-size:0.8rem; color:var(--gray-600);">${escapeHtml(item.formulaApplied)}</td>
        <td><strong style="color:var(--success); font-size:0.95rem;">${formatCurrency(item.calculatedSalary)}</strong></td>
      </tr>
    `).join('');
  } catch (err) {
    tbody.innerHTML = `<tr><td colspan="6" class="text-center py-3 text-danger">Error running runtime polymorphism: ${err.message}</td></tr>`;
  }
}

async function runConstructorTrace(type) {
  const container = document.getElementById('chainingOutputSteps');
  container.innerHTML = `<div class="text-center py-3 text-muted">Tracing constructor chaining execution...</div>`;

  try {
    const res = await fetch(`${API_BASE}/api/demo/constructor-chaining?type=${type}`);
    if (!res.ok) throw new Error('Trace failed');
    const data = await res.json();

    container.innerHTML = data.executionSteps.map((step, idx) => `
      <div class="chain-step">
        <div class="chain-step-num">${idx + 1}</div>
        <div class="chain-step-text">${escapeHtml(step)}</div>
      </div>
    `).join('');

    document.getElementById('chainingExplanationText').innerHTML = `
      <strong>Inheritance Call Sequence (${escapeHtml(data.requestedType.toUpperCase())}):</strong><br>
      <pre style="font-family:var(--font-mono); font-size:0.78rem; margin-top:0.35rem; white-space:pre-wrap;">${escapeHtml(data.inheritanceDepthExplanation)}</pre>
    `;
  } catch (err) {
    container.innerHTML = `<div class="text-danger py-3">Error tracing constructors: ${err.message}</div>`;
  }
}

// =========================================================================
// UTILITY HELPERS
// =========================================================================

function formatCurrency(val) {
  const num = typeof val === 'number' ? val : parseFloat(val) || 0;
  return new Intl.NumberFormat('en-US', { style: 'currency', currency: 'USD' }).format(num);
}

function escapeHtml(str) {
  if (!str) return '';
  return String(str)
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;');
}

function escapeJs(str) {
  if (!str) return '';
  return String(str).replace(/'/g, "\\'").replace(/"/g, '\\"');
}
