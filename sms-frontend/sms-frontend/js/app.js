'use strict';

(() => {
  const $ = (sel, root = document) => root.querySelector(sel);
  const esc = v => String(v ?? '').replace(/[&<>"']/g, c => (
    { '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));

  const DEPTS = ['CSE', 'AIDS', 'ECE', 'EEE', 'MECH'];
  const GRADES = ['O', 'A+', 'A', 'B+', 'B', 'C', 'D', 'F'];

  const view = $('#view');
  const dlg = $('#dlg');
  const confirmDlg = $('#confirm');
  let session = null;

  const isAdmin = () => session && session.role === 'ROLE_ADMIN';

  /* ---------- small UI helpers ---------- */

  function toast(message, type = 'ok') {
    const el = document.createElement('div');
    el.className = `toast ${type}`;
    el.textContent = message;
    $('#toasts').appendChild(el);
    setTimeout(() => el.remove(), 4000);
  }

  function errorBlock(e, retryId) {
    return `<div class="notice error"><p>${esc(e.message)}</p>${retryId ? `<button class="btn" id="${retryId}">Try again</button>` : ''}</div>`;
  }

  function openDialog(html, wide = false) {
    dlg.className = wide ? 'wide' : '';
    dlg.innerHTML = html;
    if (!dlg.open) dlg.showModal();
  }

  dlg.addEventListener('click', e => {
    if (e.target === dlg || e.target.closest('[data-close]')) dlg.close();
  });

  function confirmAction(title, message, actionLabel) {
    return new Promise(resolve => {
      confirmDlg.innerHTML = `
        <form method="dialog" class="dlg-body">
          <h2>${esc(title)}</h2>
          <p>${esc(message)}</p>
          <div class="dlg-actions">
            <button value="cancel" class="btn">Cancel</button>
            <button value="ok" class="btn danger">${esc(actionLabel)}</button>
          </div>
        </form>`;
      confirmDlg.returnValue = '';
      confirmDlg.addEventListener('close', () => resolve(confirmDlg.returnValue === 'ok'), { once: true });
      confirmDlg.showModal();
    });
  }

  function applyErrors(form, e) {
    form.querySelectorAll('[data-err]').forEach(n => { n.textContent = ''; });
    const general = form.querySelector('.form-error');
    if (general) general.textContent = '';
    let placed = false;
    if (e.fields) {
      for (const [field, msg] of Object.entries(e.fields)) {
        const slot = form.querySelector(`[data-err="${field}"]`);
        if (slot) { slot.textContent = msg; placed = true; }
      }
    }
    if (!placed && general) general.textContent = e.message;
  }

  const num = v => (v === '' || v == null ? null : Number(v));
  const chip = d => `<span class="chip dept-${esc(d)}">${esc(d)}</span>`;

  /* ---------- authentication ---------- */

  let authMode = 'login';

  function setAuthMode(mode) {
    authMode = mode;
    const register = mode === 'register';
    $('#tab-login').classList.toggle('active', !register);
    $('#tab-register').classList.toggle('active', register);
    $('#tab-login').setAttribute('aria-selected', String(!register));
    $('#tab-register').setAttribute('aria-selected', String(register));
    $('#confirmWrap').hidden = !register;
    $('#authSubmit').textContent = register ? 'Create account' : 'Sign in';
    $('#authHint').hidden = register;
    $('#authForm').password.autocomplete = register ? 'new-password' : 'current-password';
    $('#authError').textContent = '';
  }

  $('#tab-login').addEventListener('click', () => setAuthMode('login'));
  $('#tab-register').addEventListener('click', () => setAuthMode('register'));

  $('#authForm').addEventListener('submit', async ev => {
    ev.preventDefault();
    const form = ev.target;
    const email = form.email.value.trim();
    const password = form.password.value;
    const errorEl = $('#authError');
    errorEl.textContent = '';

    if (!email || !password) { errorEl.textContent = 'Enter your email and password.'; return; }
    if (authMode === 'register' && password !== form.confirm.value) {
      errorEl.textContent = 'The passwords do not match.';
      return;
    }

    const btn = $('#authSubmit');
    btn.disabled = true;
    try {
      const res = await Api.post(authMode === 'login' ? '/auth/login' : '/auth/register',
        { email, password }, { auth: false });
      session = Api.setSession(res);
      form.reset();
      showApp();
    } catch (e) {
      const detail = e.fields ? Object.values(e.fields).join(' ') : e.message;
      errorEl.textContent = detail;
    } finally {
      btn.disabled = false;
    }
  });

  function showAuth() {
    session = null;
    $('#app').hidden = true;
    $('#auth').hidden = false;
    setAuthMode('login');
  }

  function showApp() {
    $('#auth').hidden = true;
    $('#app').hidden = false;
    $('#whoEmail').textContent = session.email;
    $('#whoRole').textContent = isAdmin() ? 'Administrator' : 'Student';
    route();
  }

  $('#logout').addEventListener('click', () => {
    Api.clearSession();
    location.hash = '';
    showAuth();
  });

  Api.onUnauthorized(() => {
    Api.clearSession();
    if (dlg.open) dlg.close();
    showAuth();
    toast('Your session has ended. Sign in again.', 'error');
  });

  /* ---------- router ---------- */

  const routes = { dashboard: renderDashboard, students: renderStudents, courses: renderCourses };

  function route() {
    if (!session) return;
    const name = routes[location.hash.slice(1)] ? location.hash.slice(1) : 'dashboard';
    document.querySelectorAll('#nav a').forEach(a =>
      a.classList.toggle('active', a.dataset.route === name));
    routes[name]();
  }
  window.addEventListener('hashchange', route);

  /* ---------- dashboard ---------- */

  async function renderDashboard() {
    view.innerHTML = '<header class="page-head"><h1>Dashboard</h1></header><p class="muted">Loading…</p>';
    try {
      const s = await Api.get('/dashboard/stats');
      const counts = DEPTS.map(d => ({ d, n: (s.departmentWiseCount && s.departmentWiseCount[d]) || 0 }));
      const total = s.totalStudents;

      const strip = total === 0
        ? '<p class="muted">No students yet. Add the first one from the Students page.</p>'
        : `<div class="strip" role="img" aria-label="Students by department">
             ${counts.filter(c => c.n > 0).map(c =>
               `<span class="seg dept-bg-${c.d}" style="flex:${c.n}" title="${c.d}: ${c.n}"></span>`).join('')}
           </div>`;

      view.innerHTML = `
        <header class="page-head">
          <div>
            <h1>Dashboard</h1>
            <p class="muted">Signed in as ${esc(session.email)}</p>
          </div>
        </header>
        <section class="tiles">
          <div class="tile"><div class="tile-value">${s.totalStudents}</div><div class="tile-label">Students</div></div>
          <div class="tile"><div class="tile-value">${s.totalCourses}</div><div class="tile-label">Courses</div></div>
          <div class="tile"><div class="tile-value">${Number(s.averageCgpa).toFixed(2)}</div><div class="tile-label">Average CGPA</div></div>
        </section>
        <section class="panel">
          <h2>Students by department</h2>
          ${strip}
          <ul class="dept-list">
            ${counts.map(c => `
              <li>
                ${chip(c.d)}
                <span class="dept-count">${c.n}</span>
                <span class="muted">${total ? Math.round(c.n * 100 / total) : 0}%</span>
              </li>`).join('')}
          </ul>
        </section>`;
    } catch (e) {
      view.innerHTML = `<header class="page-head"><h1>Dashboard</h1></header>${errorBlock(e, 'retry')}`;
      $('#retry').addEventListener('click', renderDashboard);
    }
  }

  /* ---------- students ---------- */

  const filters = { query: '', department: '', year: '', sortBy: 'id', direction: 'asc', page: 0, size: 10 };
  let rowCache = new Map();

  function renderStudents() {
    view.innerHTML = `
      <header class="page-head">
        <h1>Students</h1>
        ${isAdmin() ? '<button class="btn primary" id="addStudent">Add student</button>' : ''}
      </header>
      <div class="toolbar">
        <input type="search" id="fQuery" placeholder="Search by name or roll number" value="${esc(filters.query)}" aria-label="Search students">
        <select id="fDept" aria-label="Department">
          <option value="">All departments</option>
          ${DEPTS.map(d => `<option ${filters.department === d ? 'selected' : ''}>${d}</option>`).join('')}
        </select>
        <select id="fYear" aria-label="Year">
          <option value="">All years</option>
          ${[1, 2, 3, 4].map(y => `<option value="${y}" ${String(filters.year) === String(y) ? 'selected' : ''}>Year ${y}</option>`).join('')}
        </select>
        <select id="fSort" aria-label="Sort by">
          ${[['id', 'Order added'], ['rollNumber', 'Roll number'], ['firstName', 'First name'],
             ['lastName', 'Last name'], ['cgpa', 'CGPA'], ['year', 'Year'], ['department', 'Department']]
             .map(([v, l]) => `<option value="${v}" ${filters.sortBy === v ? 'selected' : ''}>${l}</option>`).join('')}
        </select>
        <button class="btn" id="fDir" type="button">${filters.direction === 'asc' ? 'Ascending' : 'Descending'}</button>
      </div>
      <div id="tableWrap"></div>`;

    let timer;
    $('#fQuery').addEventListener('input', e => {
      clearTimeout(timer);
      timer = setTimeout(() => { filters.query = e.target.value.trim(); filters.page = 0; loadStudents(); }, 300);
    });
    $('#fDept').addEventListener('change', e => { filters.department = e.target.value; filters.page = 0; loadStudents(); });
    $('#fYear').addEventListener('change', e => { filters.year = e.target.value; filters.page = 0; loadStudents(); });
    $('#fSort').addEventListener('change', e => { filters.sortBy = e.target.value; filters.page = 0; loadStudents(); });
    $('#fDir').addEventListener('click', e => {
      filters.direction = filters.direction === 'asc' ? 'desc' : 'asc';
      e.target.textContent = filters.direction === 'asc' ? 'Ascending' : 'Descending';
      filters.page = 0;
      loadStudents();
    });
    if (isAdmin()) $('#addStudent').addEventListener('click', () => openStudentForm(null));

    loadStudents();
  }

  async function loadStudents() {
    const wrap = $('#tableWrap');
    if (!wrap) return;
    wrap.innerHTML = '<p class="muted">Loading students…</p>';

    const params = new URLSearchParams({
      page: filters.page, size: filters.size, sortBy: filters.sortBy, direction: filters.direction
    });
    if (filters.query) params.set('query', filters.query);
    if (filters.department) params.set('department', filters.department);
    if (filters.year) params.set('year', filters.year);

    try {
      const data = await Api.get(`/students?${params}`);
      rowCache = new Map(data.content.map(s => [s.id, s]));

      if (data.totalElements === 0) {
        const filtered = filters.query || filters.department || filters.year;
        wrap.innerHTML = `<div class="empty"><p>${filtered
          ? 'No students match these filters. Clear the search or choose a different department or year.'
          : 'No students yet.'}</p></div>`;
        return;
      }

      const from = data.page * data.size + 1;
      const to = from + data.content.length - 1;

      wrap.innerHTML = `
        <div class="table-scroll">
          <table>
            <thead><tr>
              <th>Roll number</th><th>Student</th><th>Department</th><th>Year</th><th class="num">CGPA</th><th></th>
            </tr></thead>
            <tbody>
              ${data.content.map(s => `
                <tr data-id="${s.id}">
                  <td class="roll">${esc(s.rollNumber)}</td>
                  <td>
                    <button class="link" data-act="view">${esc(s.firstName)} ${esc(s.lastName)}</button>
                    <div class="sub">${esc(s.email)}</div>
                  </td>
                  <td>${chip(s.department)}</td>
                  <td>${s.year}</td>
                  <td class="num">${Number(s.cgpa).toFixed(2)}</td>
                  <td class="row-actions">
                    ${isAdmin() ? '<button class="btn small" data-act="edit">Edit</button><button class="btn small danger-text" data-act="delete">Delete</button>' : ''}
                  </td>
                </tr>`).join('')}
            </tbody>
          </table>
        </div>
        <div class="pager">
          <span class="muted">Showing ${from}–${to} of ${data.totalElements}</span>
          <span>
            <button class="btn small" id="prevPage" ${data.first ? 'disabled' : ''}>Previous</button>
            <button class="btn small" id="nextPage" ${data.last ? 'disabled' : ''}>Next</button>
          </span>
        </div>`;

      $('#prevPage').addEventListener('click', () => { filters.page--; loadStudents(); });
      $('#nextPage').addEventListener('click', () => { filters.page++; loadStudents(); });
    } catch (e) {
      wrap.innerHTML = errorBlock(e, 'retryStudents');
      $('#retryStudents').addEventListener('click', loadStudents);
    }
  }

  view.addEventListener('click', async ev => {
    const btn = ev.target.closest('[data-act]');
    const row = ev.target.closest('tr[data-id]');
    if (!btn || !row) return;
    const id = Number(row.dataset.id);
    const student = rowCache.get(id);

    if (btn.dataset.act === 'view') openStudent(id);
    if (btn.dataset.act === 'edit') openStudentForm(student);
    if (btn.dataset.act === 'delete') {
      const ok = await confirmAction('Delete student',
        `Delete ${student.firstName} ${student.lastName} (${student.rollNumber}) and all of their enrollments? This cannot be undone.`,
        'Delete student');
      if (!ok) return;
      try {
        await Api.del(`/students/${id}`);
        toast('Student deleted');
        if (rowCache.size === 1 && filters.page > 0) filters.page--;
        loadStudents();
      } catch (e) { toast(e.message, 'error'); }
    }
  });

  function openStudentForm(student) {
    const s = student || {};
    openDialog(`
      <form id="studentForm" class="dlg-body" novalidate>
        <h2>${student ? 'Edit student' : 'Add student'}</h2>
        <div class="grid2">
          <label>Roll number<input name="rollNumber" value="${esc(s.rollNumber)}" required><span class="err" data-err="rollNumber"></span></label>
          <label>Email<input name="email" type="email" value="${esc(s.email)}" required><span class="err" data-err="email"></span></label>
          <label>First name<input name="firstName" value="${esc(s.firstName)}" required><span class="err" data-err="firstName"></span></label>
          <label>Last name<input name="lastName" value="${esc(s.lastName)}" required><span class="err" data-err="lastName"></span></label>
          <label>Department
            <select name="department" required>
              <option value="" disabled ${s.department ? '' : 'selected'}>Choose department</option>
              ${DEPTS.map(d => `<option ${s.department === d ? 'selected' : ''}>${d}</option>`).join('')}
            </select><span class="err" data-err="department"></span>
          </label>
          <label>Year
            <select name="year" required>
              <option value="" disabled ${s.year ? '' : 'selected'}>Choose year</option>
              ${[1, 2, 3, 4].map(y => `<option value="${y}" ${s.year === y ? 'selected' : ''}>Year ${y}</option>`).join('')}
            </select><span class="err" data-err="year"></span>
          </label>
          <label>CGPA (0 to 10)<input name="cgpa" type="number" step="0.01" min="0" max="10" value="${s.cgpa ?? ''}" required><span class="err" data-err="cgpa"></span></label>
        </div>
        <p class="form-error" role="alert"></p>
        <div class="dlg-actions">
          <button type="button" class="btn" data-close>Cancel</button>
          <button type="submit" class="btn primary">${student ? 'Save changes' : 'Add student'}</button>
        </div>
      </form>`);

    const form = $('#studentForm');
    form.addEventListener('submit', async ev => {
      ev.preventDefault();
      const fd = new FormData(form);
      const body = {
        rollNumber: fd.get('rollNumber').trim(),
        firstName: fd.get('firstName').trim(),
        lastName: fd.get('lastName').trim(),
        email: fd.get('email').trim(),
        department: fd.get('department') || null,
        year: num(fd.get('year')),
        cgpa: num(fd.get('cgpa'))
      };
      const submit = form.querySelector('[type="submit"]');
      submit.disabled = true;
      try {
        if (student) await Api.put(`/students/${student.id}`, body);
        else await Api.post('/students', body);
        dlg.close();
        toast(student ? 'Changes saved' : 'Student added');
        loadStudents();
      } catch (e) {
        applyErrors(form, e);
      } finally {
        submit.disabled = false;
      }
    });
  }

  /* ---------- student profile, enrollments and grades ---------- */

  async function openStudent(id) {
    openDialog('<div class="dlg-body"><p class="muted">Loading profile…</p></div>', true);
    try {
      const [student, courses] = await Promise.all([
        Api.get(`/students/${id}`),
        isAdmin() ? Api.get('/courses') : Promise.resolve([])
      ]);
      renderStudentDetail(student, courses);
    } catch (e) {
      dlg.innerHTML = `<div class="dlg-body">${errorBlock(e)}<div class="dlg-actions"><button class="btn" data-close>Close</button></div></div>`;
    }
  }

  function renderStudentDetail(s, courses) {
    const enrolled = new Set(s.enrollments.map(e => e.courseId));
    const available = courses.filter(c => !enrolled.has(c.id));
    const credits = s.enrollments.reduce((sum, e) => sum + e.credits, 0);

    openDialog(`
      <div class="dlg-body">
        <div class="profile-head">
          <div>
            <h2>${esc(s.firstName)} ${esc(s.lastName)}</h2>
            <p class="muted">Roll number ${esc(s.rollNumber)}</p><p class="muted">${esc(s.email)}</p>
          </div>
          ${chip(s.department)}
        </div>
        <dl class="facts">
          <div><dt>Year</dt><dd>${s.year}</dd></div>
          <div><dt>CGPA</dt><dd>${Number(s.cgpa).toFixed(2)}</dd></div>
          <div><dt>Credits enrolled</dt><dd>${credits}</dd></div>
          <div><dt>Joined</dt><dd>${esc(new Date(s.createdAt).toLocaleDateString())}</dd></div>
        </dl>

        <h3>Courses and grades</h3>
        ${s.enrollments.length === 0
          ? '<p class="muted">Not enrolled in any course yet.</p>'
          : `<div class="table-scroll"><table class="compact">
              <thead><tr><th>Course</th><th>Credits</th><th>Enrolled</th><th>Grade</th></tr></thead>
              <tbody>
                ${s.enrollments.map(e => `
                  <tr>
                    <td><strong>${esc(e.courseCode)}</strong><div class="sub">${esc(e.courseName)}</div></td>
                    <td>${e.credits}</td>
                    <td>${esc(e.enrolledDate)}</td>
                    <td>${isAdmin()
                      ? `<select class="grade" data-enrollment="${e.id}" aria-label="Grade for ${esc(e.courseCode)}">
                           <option value="" disabled ${e.grade ? '' : 'selected'}>Not graded</option>
                           ${GRADES.map(g => `<option ${e.grade === g ? 'selected' : ''}>${esc(g)}</option>`).join('')}
                         </select>`
                      : (e.grade ? esc(e.grade) : '<span class="muted">Not graded</span>')}</td>
                  </tr>`).join('')}
              </tbody></table></div>`}

        ${isAdmin() ? `
          <form id="enrollForm" class="enroll">
            <select name="courseId" aria-label="Course to enroll in" ${available.length ? '' : 'disabled'} required>
              <option value="" disabled selected>${available.length ? 'Choose a course' : 'Enrolled in every course'}</option>
              ${available.map(c => `<option value="${c.id}">${esc(c.courseCode)} - ${esc(c.courseName)}</option>`).join('')}
            </select>
            <button class="btn primary" type="submit" ${available.length ? '' : 'disabled'}>Enroll in course</button>
          </form>` : ''}

        <div class="dlg-actions"><button class="btn" data-close>Close</button></div>
      </div>`, true);

    dlg.querySelectorAll('select.grade').forEach(sel => {
      sel.addEventListener('change', async () => {
        sel.disabled = true;
        try {
          await Api.patch(`/enrollments/${sel.dataset.enrollment}/grade`, { grade: sel.value });
          toast('Grade saved');
        } catch (e) {
          toast(e.message, 'error');
          openStudent(s.id);
        } finally {
          sel.disabled = false;
        }
      });
    });

    const enrollForm = $('#enrollForm');
    if (enrollForm) {
      enrollForm.addEventListener('submit', async ev => {
        ev.preventDefault();
        const courseId = num(enrollForm.courseId.value);
        if (!courseId) return;
        try {
          await Api.post('/enrollments', { studentId: s.id, courseId });
          toast('Student enrolled');
          openStudent(s.id);
        } catch (e) { toast(e.message, 'error'); }
      });
    }
  }

  /* ---------- courses ---------- */

  async function renderCourses() {
    view.innerHTML = `
      <header class="page-head">
        <h1>Courses</h1>
        ${isAdmin() ? '<button class="btn primary" id="addCourse">Add course</button>' : ''}
      </header>
      <div id="courseWrap"><p class="muted">Loading courses…</p></div>`;
    if (isAdmin()) $('#addCourse').addEventListener('click', openCourseForm);

    try {
      const courses = await Api.get('/courses');
      $('#courseWrap').innerHTML = courses.length === 0
        ? '<div class="empty"><p>No courses yet.</p></div>'
        : `<div class="table-scroll"><table>
            <thead><tr><th>Code</th><th>Course name</th><th class="num">Credits</th></tr></thead>
            <tbody>${courses.map(c => `
              <tr><td class="roll">${esc(c.courseCode)}</td><td>${esc(c.courseName)}</td><td class="num">${c.credits}</td></tr>`).join('')}
            </tbody></table></div>`;
    } catch (e) {
      $('#courseWrap').innerHTML = errorBlock(e, 'retryCourses');
      $('#retryCourses').addEventListener('click', renderCourses);
    }
  }

  function openCourseForm() {
    openDialog(`
      <form id="courseForm" class="dlg-body" novalidate>
        <h2>Add course</h2>
        <label>Course code<input name="courseCode" required><span class="err" data-err="courseCode"></span></label>
        <label>Course name<input name="courseName" required><span class="err" data-err="courseName"></span></label>
        <label>Credits (1 to 10)<input name="credits" type="number" min="1" max="10" required><span class="err" data-err="credits"></span></label>
        <p class="form-error" role="alert"></p>
        <div class="dlg-actions">
          <button type="button" class="btn" data-close>Cancel</button>
          <button type="submit" class="btn primary">Add course</button>
        </div>
      </form>`);

    const form = $('#courseForm');
    form.addEventListener('submit', async ev => {
      ev.preventDefault();
      const submit = form.querySelector('[type="submit"]');
      submit.disabled = true;
      try {
        await Api.post('/courses', {
          courseCode: form.courseCode.value.trim(),
          courseName: form.courseName.value.trim(),
          credits: num(form.credits.value)
        });
        dlg.close();
        toast('Course added');
        renderCourses();
      } catch (e) {
        applyErrors(form, e);
      } finally {
        submit.disabled = false;
      }
    });
  }

  /* ---------- start ---------- */

  session = Api.getSession();
  if (session) showApp();
  else showAuth();
})();
