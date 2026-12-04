const API_URL = '/api';

const alertBox = document.getElementById('alertBox');
const elementsList = document.getElementById('elementsList');
const setsList = document.getElementById('setsList');
const setElementsSelect = document.getElementById('setElementsSelect');
const queueContainer = document.getElementById('queueContainer');
const queueList = document.getElementById('queueList');

let batchQueue = [];

function showAlert(message, type = 'danger') {
    alertBox.className = `alert alert-${type}`;
    alertBox.innerHTML = `
        <button class="close-btn" onclick="alertBox.classList.add('hidden')">✖</button>
        <div>${message}</div>
    `;
}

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
        console.error("Ошибка при загрузке:", error);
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
        showAlert('Ошибка при добавлении. Возможно, элемент уже есть.');
    }
});

async function deleteElement(id) {
    if (!confirm('Удалить элемент?')) return;
    const res = await fetch(`${API_URL}/elements/${id}`, { method: 'DELETE' });

    if (res.ok) {
        await loadElements();
        await loadSets();
    } else {
        const errorText = await res.text();
        showAlert(`Ошибка удаления: ${errorText}`);
    }
}

async function loadSets() {
    const res = await fetch(`${API_URL}/sets`);
    const sets = await res.json();
    setsList.innerHTML = '';

    if (sets.length === 0) {
        setsList.innerHTML = '<div style="color: gray;">Множеств пока нет</div>';
        return;
    }

    sets.forEach(set => {
        const elBadges = set.elements.map(e => `<span class="badge">${e.value}</span>`).join('');
        setsList.innerHTML += `
            <div class="set-card">
                <div class="set-title">
                    <span>${set.name || 'Без названия'}</span>
                    <button class="btn btn-sm btn-outline-red" onclick="deleteSet(${set.id})">Удалить</button>
                </div>
                <div style="font-size: 0.8rem; color: #777; margin-bottom: 10px;">ID: ${set.id}</div>
                <div class="set-elements">
                    ${elBadges || '<span style="color: gray;">Пустое</span>'}
                </div>
            </div>
        `;
    });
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
                <span><b>${item.name}</b>: [${els}]</span>
                <button class="btn btn-sm btn-outline-red" onclick="removeFromQueue(${index})">✖</button>
            </li>
        `;
    });
}

window.addToQueue = function() {
    const name = document.getElementById('setName').value;
    const selectedOptions = Array.from(setElementsSelect.selectedOptions);
    const elementIds = selectedOptions.map(opt => parseInt(opt.value));

    if (!name || elementIds.length === 0) {
        alert("Заполните название и выберите элементы!");
        return;
    }

    batchQueue.push({ name, elementIds });
    document.getElementById('setName').value = '';
    setElementsSelect.selectedIndex = -1;
    updateQueueUI();
};

window.addSpecificToQueue = function(setData) {
    batchQueue.push(setData);
    updateQueueUI();
    showAlert('Множество добавлено в очередь.', 'success');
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
    const selectedOptions = Array.from(setElementsSelect.selectedOptions);
    const elementIds = selectedOptions.map(opt => parseInt(opt.value));

    if (elementIds.length === 0) return alert("Выберите элементы!");

    const res = await fetch(`${API_URL}/sets`, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ name, elementIds })
    });

    if (res.ok) {
        document.getElementById('setName').value = '';
        setElementsSelect.selectedIndex = -1;
        await loadSets();
        showAlert('Множество добавлено!', 'success');
    } else {
        const errorData = await res.json();

        if (res.status === 409) {
            let missingHtml = '<div class="mt-3">';
            missingHtml += '<p><b>Рекомендуемые действия:</b></p>';
            missingHtml += '<ul style="list-style: none; padding: 0;">';

            errorData.missingSets.forEach((ms) => {
                const msJson = JSON.stringify({ name: "Пересечение", elementIds: ms.elementIds }).replace(/"/g, '&quot;');
                missingHtml += `
                    <li style="margin-bottom: 8px; padding: 8px; background: #fff; border-radius: 4px; border: 1px solid #ddd; display: flex; justify-content: space-between; align-items: center;">
                        <span>Добавить недостающее множество: <b>[${ms.elements.join(', ')}]</b></span>
                        <button class="btn btn-sm btn-blue" onclick="addSpecificToQueue(${msJson})">➕ В очередь</button>
                    </li>
                `;
            });

            const currentSetJson = JSON.stringify({ name: name, elementIds: elementIds }).replace(/"/g, '&quot;');
            const currentElementsText = elementIds.map(id => {
                const opt = Array.from(setElementsSelect.options).find(o => parseInt(o.value) === id);
                return opt ? opt.text : id;
            }).join(', ');

            missingHtml += `
                <li style="margin-bottom: 8px; padding: 8px; background: #fff; border-radius: 4px; border: 1px solid #ddd; display: flex; justify-content: space-between; align-items: center;">
                    <span>Добавить ваше множество: <b>[${currentElementsText}]</b></span>
                    <button class="btn btn-sm btn-green" onclick="addSpecificToQueue(${currentSetJson})">➕ В очередь</button>
                </li>
            `;

            missingHtml += '</ul>';
            missingHtml += '<p style="font-size: 0.9em; color: #666; margin-top: 10px;"><i>Подсказка: если после добавления всех множеств из очереди всё равно возникает конфликт, попробуйте удалить элементы из существующих множеств вручную.</i></p>';
            missingHtml += '</div>';

            showAlert(`
                <h5>⛔ Нарушение ламинарности!</h5>
                <p>Новое множество пересекается с существующим (ID: ${errorData.conflictingSetId}).</p>
                ${missingHtml}
            `);
        } else {
            showAlert(`Ошибка: ${errorData.error}`);
        }
    }
});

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

        if (res.status === 409) {
            let missingHtml = '<ul style="list-style: none; padding: 0; margin-top: 10px;">';
            errorData.missingSets.forEach((ms) => {
                const msJson = JSON.stringify({ name: "Пересечение", elementIds: ms.elementIds }).replace(/"/g, '&quot;');
                missingHtml += `
                    <li style="margin-bottom: 8px; padding: 8px; background: #fff; border-radius: 4px; border: 1px solid #ddd; display: flex; justify-content: space-between; align-items: center;">
                        <span>Требуется добавить: <b>[${ms.elements.join(', ')}]</b></span>
                        <button class="btn btn-sm btn-blue" onclick="addSpecificToQueue(${msJson})">➕ В очередь</button>
                    </li>
                `;
            });
            missingHtml += '</ul>';

            showAlert(`
                <h5>Ошибка при сохранении очереди</h5>
                <p>Конфликт с существующим множеством (ID: ${errorData.conflictingSetId}).</p>
                ${missingHtml}
            `);
        } else {
            showAlert(`Ошибка: ${errorData.error || 'Неизвестная ошибка'}`);
        }
    }
};

async function deleteSet(id) {
    if (!confirm('Удалить множество?')) return;
    const res = await fetch(`${API_URL}/sets/${id}`, { method: 'DELETE' });
    if (res.ok) {
        await loadSets();
    }
}

document.addEventListener('DOMContentLoaded', () => {
    loadElements();
    loadSets();
});