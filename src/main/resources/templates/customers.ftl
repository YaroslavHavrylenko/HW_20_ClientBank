<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Клієнти банку</title>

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
<body>
<h1>Клієнти банку</h1>

<h2>Створити нового користувача</h2>
<form method="post" action="/ui/customers">
    <#if _csrf??><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" /></#if>
    <label>Ім'я: <input name="name" minlength="2" required></label><br>
    <label>Email: <input name="email" type="email" required></label><br>
    <label>Вік: <input name="age" type="number" min="18" required></label><br>
    <label>Пароль: <input name="password" type="password" required></label><br>
    <label>Телефон: <input name="phone" pattern="\+?[0-9]{10,15}" placeholder="+380671111111" required></label><br>
    <button type="submit">Створити</button>
</form>

<h2>Повідомлення WebSocket</h2>
<div id="account-updates"></div>

<h2>Список користувачів</h2>
<table border="1" cellpadding="6">
    <tr>
        <th>ID</th>
        <th>Ім'я</th>
        <th>Email</th>
        <th>Телефон</th>
        <th>Вік</th>
        <th>Рахунки</th>
        <th>Дія</th>
    </tr>
    <#list customers as customer>
        <tr>
            <td>${customer.id}</td>
            <td>${customer.name}</td>
            <td>${customer.email}</td>
            <td>${customer.phone!"-"}</td>
            <td>${customer.age}</td>
            <td>${customer.accounts?size}</td>
            <td><a href="/ui/customers/${customer.id}">Відкрити</a></td>
        </tr>
    </#list>
</table>

<p><a href="/ui/employers">Переглянути роботодавців</a></p>
<p><a href="/customers" target="_blank">Користувачі JSON</a></p>

<form method="post" action="/logout">
    <#if _csrf??><input type="hidden" name="${_csrf.parameterName}" value="${_csrf.token}" /></#if>
    <button type="submit">Вийти</button>
</form>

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