<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Клієнт</title>

    <style>
        #account-updates {
border: 1px solid #ccc;
padding: 8px;
margin-bottom: 16px;
height: 220px;
overflow-y: scroll;
background-color: #fafafa;
box-sizing: border-box;
}

.account-message {
padding: 6px;
border-bottom: 1px solid #ddd;
}

.account-message:last-child {
border-bottom: none;
}

.waiting-message {
color: #666;
font-style: italic;
}
</style>
</head>
<div id="transferModal" style="display:none; position:fixed; left:0; top:0; width:100%; height:100%;
     background-color:rgba(0,0,0,0.4);">

    <div style="background:white; width:400px; margin:120px auto; padding:20px; border:1px solid #ccc;">
        <h2>Переказ коштів</h2>

        <form method="post" action="/ui/accounts/transfer">
            <#if _csrf??><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" /></#if>

            <label>З рахунку:</label><br>
            <input id="fromAccountNumber" name="fromAccountNumber" required style="width:100%;"><br><br>

            <label>На рахунок:</label><br>
            <input name="toAccountNumber" required style="width:100%;"><br><br>

            <label>Сума:</label><br>
            <input name="amount" type="number" step="0.01" min="0.01" required style="width:100%;"><br><br>

            <button type="submit">Submit</button>
            <button type="button" onclick="closeTransferModal()">Cancel</button>
        </form>
    </div>
</div>

<script>
    function openTransferModal(accountNumber) {
document.getElementById('fromAccountNumber').value = accountNumber;
document.getElementById('transferModal').style.display = 'block';
}

    function closeTransferModal() {
document.getElementById('transferModal').style.display = 'none';
}
</script>
<body>
<p><a href="/ui/customers">← До списку</a></p>

<#if customer??>
    <h1>${customer.name}</h1>
    <p>Email: ${customer.email}</p>
    <p>Телефон: ${customer.phone!"-"}</p>
    <p>Вік: ${customer.age}</p>

    <h2>Повідомлення WebSocket</h2>
    <div id="account-updates"></div>

    <h2>Створити рахунок</h2>
    <form method="post" action="/ui/customers/${customer.id}/accounts">
        <#if _csrf??><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" /></#if>
        <label>Валюта:
            <select name="currency">
                <#list currencies as currency>
                    <option value="${currency}">${currency}</option>
                </#list>
            </select>
        </label>
        <button type="submit">Додати рахунок</button>
    </form>

    <h2>Рахунки</h2>
    <table border="1" cellpadding="6">
        <tr>
            <th>ID</th>
            <th>Номер</th>
            <th>Баланс</th>
            <th>Валюта</th>
            <th>Дія</th>
        </tr>
        <#list customer.accounts as account>
            <tr>
                <td>${account.id}</td>
                <td>${account.number!"Номер ще не сформовано"}</td>
                <td>${account.balance}</td>
                <td>${account.currency}</td>
                <<td>
                    <form method="post" action="/ui/customers/${customer.id}/accounts/${account.id}/delete" style="display:inline;">
                        <#if _csrf??><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" /></#if>
                        <button type="submit">Видалити</button>
                    </form>

                    <button type="button"
                            onclick="openTransferModal('${account.number}')">
                        Перевести на інший рахунок
                    </button>
                </td>
            </tr>
        </#list>
    </table>
<#else>
    <h1>Клієнта не знайдено</h1>
</#if>

<script src="https://cdn.jsdelivr.net/npm/sockjs-client@1/dist/sockjs.min.js"></script>
<script src="https://cdn.jsdelivr.net/npm/stompjs@2.3.3/lib/stomp.min.js"></script>

<script>
    const storageKey = 'accountMessages_global';
    const block = document.getElementById('account-updates');

    function getMessages() {
const saved = sessionStorage.getItem(storageKey);
return saved ? JSON.parse(saved) : [];
}

    function saveMessages(messages) {
sessionStorage.setItem(storageKey, JSON.stringify(messages));
}

    function renderMessages() {
const messages = getMessages();
block.innerHTML = '';

if (messages.length === 0) {
const waitingDiv = document.createElement('div');
waitingDiv.className = 'account-message waiting-message';
waitingDiv.textContent = 'Очікування змін рахунків...';
block.appendChild(waitingDiv);
return;
}

        messages.forEach(function (text) {
const messageDiv = document.createElement('div');
messageDiv.className = 'account-message';
messageDiv.textContent = text;
block.appendChild(messageDiv);
});

        block.scrollTop = block.scrollHeight;
    }

    function addAccountMessage(text) {
const messages = getMessages();

const time = new Date().toLocaleTimeString();
messages.push('[' + time + '] ' + text);

saveMessages(messages);
renderMessages();
}

    renderMessages();

    const socket = new SockJS('/ws');
    const stompClient = Stomp.over(socket);
    stompClient.debug = null;

    stompClient.connect({}, function () {
stompClient.subscribe('/topic/accounts', function (message) {
const update = JSON.parse(message.body);

const text = 'Оновлення рахунку: ' +
update.operation + ', номер: ' + update.number +
', баланс: ' + update.balance + ' ' + update.currency;

addAccountMessage(text);
});
    });
</script>
</body>
</html>