const issueForm = document.getElementById('createIssueForm');
const issuesTableBody = document.getElementById('issuesTableBody');
const filterAssignee = document.getElementById('filterAssignee');
const filterStatus = document.getElementById('filterStatus');
const applyFiltersBtn = document.getElementById('applyFilters');
const messageDiv = document.getElementById('message');

issueForm.addEventListener('submit', async (e) => {
    e.preventDefault();
    clearMessage();

    const payload = {
        title: document.getElementById('title').value,
        storyPoints: Number(document.getElementById('storyPoints').value),
        severity: document.getElementById('severity').value,
        assignees: document.getElementById('assignees').value
            .split(',')
            .map(v => v.trim())
            .filter(Boolean)
    };

    const response = await fetch('/api/issues', {
        method: 'POST',
        headers: {'Content-Type': 'application/json'},
        body: JSON.stringify(payload)
    });

    if (!response.ok) {
        showError(await extractError(response));
        return;
    }

    issueForm.reset();
    await fetchIssues();
});

applyFiltersBtn.addEventListener('click', async () => {
    await fetchIssues();
});

async function fetchIssues() {
    clearMessage();
    const params = new URLSearchParams();
    if (filterAssignee.value.trim()) params.set('assignee', filterAssignee.value.trim());
    if (filterStatus.value) params.set('status', filterStatus.value);

    const url = params.toString() ? `/api/issues?${params.toString()}` : '/api/issues';
    const response = await fetch(url);

    if (!response.ok) {
        showError(await extractError(response));
        return;
    }

    const issues = await response.json();
    renderIssues(issues);
}

function renderIssues(issues) {
    issuesTableBody.innerHTML = '';
    for (const issue of issues) {
        const tr = document.createElement('tr');
        tr.innerHTML = `
            <td>${issue.id}</td>
            <td>${issue.title}</td>
            <td>${issue.storyPoints}</td>
            <td>${issue.severity}</td>
            <td>${issue.assignees.join(', ')}</td>
            <td>${issue.status}</td>
            <td>${transitionButtons(issue)}</td>
            <td>${commentsSection(issue)}</td>
        `;
        issuesTableBody.appendChild(tr);
    }

    bindTransitionEvents();
    bindCommentEvents();
}

function transitionButtons(issue) {
    if (issue.status === 'START') {
        return `
          <div class="transition-box">
            <input type="text" id="transition-assignees-${issue.id}" placeholder="Assignee(s) for IN_PROGRESS" />
            <button data-id="${issue.id}" data-target="IN_PROGRESS">Move to IN_PROGRESS</button>
          </div>
        `;
    }
    if (issue.status === 'IN_PROGRESS') {
        return `<button data-id="${issue.id}" data-target="COMPLETED">Move to COMPLETED</button>`;
    }
    return '-';
}

function bindTransitionEvents() {
    document.querySelectorAll('button[data-id]').forEach(btn => {
        btn.addEventListener('click', async () => {
            clearMessage();
            const id = btn.getAttribute('data-id');
            const targetStatus = btn.getAttribute('data-target');
            let assignees = [];
            if (targetStatus === 'IN_PROGRESS') {
                const input = document.getElementById(`transition-assignees-${id}`);
                assignees = (input?.value || '')
                    .split(',')
                    .map(v => v.trim())
                    .filter(Boolean);
            }
            const response = await fetch(`/api/issues/${id}/transition`, {
                method: 'PUT',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({targetStatus, assignees})
            });

            if (!response.ok) {
                showError(await extractError(response));
                return;
            }
            await fetchIssues();
        });
    });
}

function commentsSection(issue) {
    const existing = (issue.comments || []).map(c => `• ${c.text}`).join('<br/>');
    return `
      <div>
        <div class="comment-list">${existing || 'No comments'}</div>
        <div class="comment-box">
            <input type="text" id="comment-input-${issue.id}" placeholder="Add comment" maxlength="1000" />
            <button data-comment-id="${issue.id}">Add</button>
        </div>
      </div>
    `;
}

function bindCommentEvents() {
    document.querySelectorAll('button[data-comment-id]').forEach(btn => {
        btn.addEventListener('click', async () => {
            clearMessage();
            const id = btn.getAttribute('data-comment-id');
            const input = document.getElementById(`comment-input-${id}`);
            const text = (input?.value || '').trim();
            if (!text) {
                showError('Comment is required');
                return;
            }

            const response = await fetch(`/api/issues/${id}/comments`, {
                method: 'POST',
                headers: {'Content-Type': 'application/json'},
                body: JSON.stringify({text})
            });

            if (!response.ok) {
                showError(await extractError(response));
                return;
            }
            await fetchIssues();
        });
    });
}

async function extractError(response) {
    try {
        const error = await response.json();
        return error.message || 'Something went wrong';
    } catch {
        return 'Something went wrong';
    }
}

function showError(msg) {
    messageDiv.textContent = msg;
}

function clearMessage() {
    messageDiv.textContent = '';
}

fetchIssues();
