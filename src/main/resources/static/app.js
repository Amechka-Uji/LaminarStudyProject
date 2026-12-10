const API_URL = '/api';

const alertBox = document.getElementById('alertBox');
const elementsList = document.getElementById('elementsList');
const setsList = document.getElementById('setsList');
const setElementsSelect = document.getElementById('setElementsSelect');
const queueContainer = document.getElementById('queueContainer');
const queueList = document.getElementById('queueList');

let batchQueue = [];

document.querySelectorAll('.tab-btn').forEach(btn => {
    btn.addEventListener('click', () => {
        document.querySelectorAll('.tab-btn').forEach(b => b.classList.remove('active'));
        document.querySelectorAll('.tab-content').forEach(c => c.classList.remove('active'));

        btn.classList.add('active');
        document.getElementById(btn.dataset.target).classList.add('active');
    });
});

function showAlert(message, type = 'danger') {
    alertBox.className = `alert alert-${type}`;
    alertBox.innerHTML = `
        <button class="close-btn" onclick="alertBox.classList.add('hidden')">✖</button>
        <div>${message}</div>
    `;
}

const SEGMENTSETS_API = '/api/segmentsets';

async function loadSegmentSets() {
    try {
        const res = await fetch(SEGMENTSETS_API);
        const segmentSets = await res.json();

        const select = document.getElementById('setSegmentSetId');
        if (!select) return;

        select.innerHTML = '<option value="">-- Выберите сегмент --</option>';
        segmentSets.forEach(seg => {
            select.innerHTML += `<option value="${seg.id}">${seg.name}</option>`;
        });
        return segmentSets;
    } catch (error) {
        console.error("Ошибка при загрузке сегментов:", error);
    }
}

window.createSegmentSet = async function() {
    const name = prompt("Введите название нового сегмента (семейства):");
    if (!name) return;

    const res = await fetch(SEGMENTSETS_API, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name })
    });

    if (res.ok) {
        await loadSegmentSets();
        showAlert('Сегмент успешно создан!', 'success');
    } else {
        showAlert('Ошибка при создании сегмента.', 'danger');
    }
};

async function loadElements() {
    try {
        const res = await fetch(`${API_URL}/elements`);
        const elements = await res.json();

        elementsList.innerHTML = '';
        setElementsSelect.innerHTML = '';

        if (elements.length === 0) {
            elementsList.innerHTML = '<li class="list-group-item" style="color: gray;">Список пуст</li>';
        }

        elements.forEach(el => {
            elementsList.innerHTML += `
                <li class="list-group-item">
                    <span><strong>${el.value}</strong> <small style="color: gray;">(ID: ${el.id})</small></span>
                    <button class="btn btn-sm btn-outline-red" onclick="deleteElement(${el.id})">Удалить</button>
                </li>
            `;
            setElementsSelect.innerHTML += `<option value="${el.id}">${el.value}</option>`;
        });
    } catch (error) {
        console.error("Ошибка при загрузке элементов:", error);
    }
}

document.getElementById('addElementForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const value = document.getElementById('elementValue').value;

    const res = await fetch(`${API_URL}/elements`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ value: value })
    });

    if (res.ok) {
        document.getElementById('elementValue').value = '';
        await loadElements();
        alertBox.classList.add('hidden');
    } else {
        showAlert('Ошибка при добавлении. Возможно, элемент уже существует.');
    }
});

window.deleteElement = async function(id) {
    if (!confirm('Удалить элемент? Это может сломать ламинарность существующих множеств!')) return;

    const res = await fetch(`${API_URL}/elements/${id}`, { method: 'DELETE' });

    if (res.ok) {
        await loadElements();
        await loadSets();
        showAlert('Элемент успешно удален.', 'success');
    } else {
        let errorMessage = 'Неизвестная ошибка';
        try {
            const errorData = await res.json();
            errorMessage = errorData.error || errorData.message || errorMessage;
        } catch (e) {
            errorMessage = await res.text();
        }
        showAlert(`Ошибка удаления: ${errorMessage}`);
    }
};

async function loadSets() {
    try {
        const res = await fetch(`${API_URL}/sets`);
        if (!res.ok) throw new Error(`HTTP error! status: ${res.status}`);

        const sets = await res.json();
        setsList.innerHTML = '';

        if (sets.length === 0) {
            setsList.innerHTML = '<div style="color: gray;">Множеств пока нет</div>';
            return;
        }

        sets.forEach(set => {
            const elBadges = set.elements.map(e => `<span class="badge bg-secondary">${e.value}</span>`).join('');
            const segmentSetName = set.segmentSet ? set.segmentSet.name : 'Без сегмента';

            setsList.innerHTML += `
                <div class="set-card">
                    <div class="set-title">
                        <span>${set.name || 'Без названия'} <small style="font-size: 0.75rem; color: #666;">[${segmentSetName}]</small></span>
                        <button class="btn btn-sm btn-outline-red" onclick="deleteSet(${set.id})">Удалить</button>
                    </div>
                    <div style="font-size: 0.8rem; color: #777; margin-bottom: 10px;">ID: ${set.id}</div>
                    <div class="set-elements">
                        ${elBadges || '<span style="color: gray; font-size: 0.9rem;">Пустое множество</span>'}
                    </div>
                </div>
            `;
        });
    } catch (error) {
        console.error("Ошибка при отрисовке множеств:", error);
    }
}

function updateQueueUI() {
    if (batchQueue.length === 0) {
        queueContainer.classList.add('hidden');
        return;
    }

    queueContainer.classList.remove('hidden');
    queueList.innerHTML = '';
    batchQueue.forEach((item, index) => {
        const els = item.elementIds.map(id => {
            const opt = Array.from(setElementsSelect.options).find(o => parseInt(o.value) === id);
            return opt ? opt.text : id;
        }).join(', ');

        queueList.innerHTML += `
            <li>
                <span><b>${item.name}</b> (Сегмент ID: ${item.segmentSetId}): [${els}]</span>
                <button class="btn btn-sm btn-outline-red" onclick="removeFromQueue(${index})">✖</button>
            </li>
        `;
    });
}

window.addToQueue = function() {
    const name = document.getElementById('setName').value;
    const segmentSetId = document.getElementById('setSegmentSetId').value;
    const selectedOptions = Array.from(setElementsSelect.selectedOptions);
    const elementIds = selectedOptions.map(opt => parseInt(opt.value));

    if (!name || elementIds.length === 0 || !segmentSetId) {
        alert("Заполните название, выберите сегмент и элементы!");
        return;
    }

    batchQueue.push({ name, elementIds, segmentSetId });
    document.getElementById('setName').value = '';
    setElementsSelect.selectedIndex = -1;
    updateQueueUI();
};

window.removeFromQueue = function(index) {
    batchQueue.splice(index, 1);
    updateQueueUI();
};

window.clearQueue = function() {
    batchQueue = [];
    updateQueueUI();
};

document.getElementById('addSetForm').addEventListener('submit', async (e) => {
    e.preventDefault();
    const name = document.getElementById('setName').value;
    const segmentSetId = document.getElementById('setSegmentSetId').value;
    const selectedOptions = Array.from(setElementsSelect.selectedOptions);
    const elementIds = selectedOptions.map(opt => parseInt(opt.value));

    if (!segmentSetId) return alert("Выберите сегмент!");
    if (elementIds.length === 0) return alert("Выберите элементы!");

    try {
        const res = await fetch(`${API_URL}/sets`, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ name, elementIds, segmentSetId })
        });

        if (res.ok) {
            document.getElementById('setName').value = '';
            setElementsSelect.selectedIndex = -1;
            await loadSets();
            showAlert('Множество добавлено!', 'success');
        } else {
            const errorData = await res.json();

            // Проверяем: это ошибка ламинарности (есть missingSets) или просто ошибка (дубликат)?
            if (res.status === 409 && errorData.missingSets && errorData.missingSets.length > 0) {

                let missingHtml = '<ul>';
                errorData.missingSets.forEach(ms => {
                    missingHtml += `<li>Множество из элементов: <strong>[${ms.elements.join(', ')}]</strong></li>`;
                });
                missingHtml += '</ul>';

                const missingSetJSON = JSON.stringify(errorData.missingSets[0]).replace(/"/g, '&quot;');
                const currentSetJSON = JSON.stringify({ name: name, elementIds: elementIds, segmentSetId: segmentSetId }).replace(/"/g, '&quot;');

                showAlert(`
                    <h5>⛔ Нарушение ламинарности!</h5>
                    <p>Новое множество пересекается с существующим (ID: ${errorData.conflictingSetId}).</p>
                    <p>Необходимо сначала добавить:</p>
                    ${missingHtml}
                    <div style="margin-top: 10px;">
                        <button class="btn btn-blue" onclick="autoAddToQueue(${missingSetJSON}, ${currentSetJSON})">
                            ⚡ Добавить в очередь для исправления
                        </button>
                    </div>
                `);
            } else {
                showAlert(`Ошибка: ${errorData.error || errorData.message || 'Неизвестная ошибка сервера'}`);
            }
        }
    } catch (error) {
        console.error("Ошибка при отправке запроса:", error);
        showAlert("Сервер недоступен или произошла ошибка при чтении ответа.", 'danger');
    }
});

window.autoAddToQueue = function(missingSet, currentSet) {
    batchQueue.push({ name: "Пересечение (авто)", elementIds: missingSet.elementIds, segmentSetId: currentSet.segmentSetId });
    batchQueue.push(currentSet);
    updateQueueUI();
    document.getElementById('setName').value = '';
    setElementsSelect.selectedIndex = -1;
    alertBox.classList.add('hidden');
};

window.sendBatchQueue = async function() {
    if (batchQueue.length === 0) return;

    const res = await fetch(`${API_URL}/sets/batch`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ sets: batchQueue })
    });

    if (res.ok) {
        batchQueue = [];
        updateQueueUI();
        await loadSets();
        showAlert('Очередь успешно сохранена!', 'success');
    } else {
        const errorData = await res.json();
        showAlert(`
            <h5>Ошибка при сохранении очереди</h5>
            <p>${errorData.error || errorData.message}</p>
        `);
    }
};

window.deleteSet = async function(id) {
    if (!confirm('Удалить множество?')) return;
    const res = await fetch(`${API_URL}/sets/${id}`, { method: 'DELETE' });
    if (res.ok) {
        await loadSets();
        showAlert('Множество удалено.', 'success');
    }
};

const RULES_API = '/api/rules';

async function loadRules() {
    try {
        const res = await fetch(RULES_API);
        const rules = await res.json();

        const tableBody = document.getElementById('rulesTableBody');
        tableBody.innerHTML = '';

        if (rules.length === 0) {
            tableBody.innerHTML = '<tr><td colspan="4" style="text-align:center; color:gray;">Правил пока нет</td></tr>';
            return;
        }

        rules.forEach(rule => {
            const statusBadge = rule.isEnabled
                ? '<span class="badge bg-success">Включено</span>'
                : '<span class="badge" style="background:#95a5a6; color:white;">Выключено</span>';

            tableBody.innerHTML += `
                <tr>
                    <td>${rule.id}</td>
                    <td>${rule.name}</td>
                    <td>${statusBadge}</td>
                    <td>
                        <button class="btn btn-sm btn-outline-red" onclick="toggleRule(${rule.id})">
                            ${rule.isEnabled ? 'Выключить' : 'Включить'}
                        </button>
                        <button class="btn btn-sm btn-outline-red" onclick="deleteRule(${rule.id})" style="margin-left: 5px;">Удалить</button>
                    </td>
                </tr>
            `;
        });
    } catch (error) {
        console.error("Ошибка при загрузке правил:", error);
    }
}

document.getElementById('addRuleForm').addEventListener('submit', async (e) => {
    e.preventDefault();

    const requestBody = {
        name: document.getElementById('ruleName').value,
        namespace: document.getElementById('ruleNamespace').value,
        modelName: document.getElementById('ruleModelName').value,
        xmlContent: document.getElementById('ruleXml').value
    };

    try {
        const res = await fetch(RULES_API, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify(requestBody)
        });

        if (res.ok) {
            showAlert('Правило успешно добавлено и проверено на противоречия!', 'success');
            e.target.reset();
            await loadRules();
        } else {
            const errorData = await res.json();
            showAlert(`Ошибка: ${errorData.error || 'Не удалось добавить правило'}`, 'danger');
        }
    } catch (error) {
        console.error("Ошибка сети:", error);
        showAlert("Сервер недоступен.", 'danger');
    }
});

window.toggleRule = async function(id) {
    const res = await fetch(`${RULES_API}/${id}/toggle`, { method: 'PUT' });
    if (res.ok) {
        await loadRules();
    } else {
        showAlert('Ошибка при изменении статуса правила.', 'danger');
    }
};

window.deleteRule = async function(id) {
    if (!confirm('Удалить это правило?')) return;

    const res = await fetch(`${RULES_API}/${id}`, { method: 'DELETE' });
    if (res.ok) {
        await loadRules();
        showAlert('Правило удалено.', 'success');
    } else {
        showAlert('Ошибка при удалении правила.', 'danger');
    }
};

document.addEventListener('DOMContentLoaded', () => {
    loadSegmentSets();
    loadElements();
    loadSets();
    loadRules();
});