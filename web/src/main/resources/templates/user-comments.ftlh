<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Відгуки ${username}</title>
    <link rel="stylesheet" href="/css/style.css">
</head>
<body>
<nav class="top">
    <a class="logo" href="/books">Каталог книг</a>
    <a href="/books">Книги</a>
    <a href="/books/add">Додати книгу</a>
</nav>

<h1>Коментарі користувача: ${username}</h1>

<#if comments?has_content>
    <p class="muted">Усього відгуків: ${comments?size}</p>
    <ul class="comments">
        <#list comments as c>
            <li>
                <p><strong>${c.createdAt}</strong></p>
                <p>${c.text}</p>
                <p>Книга: <a href="/books/${c.bookId?c}">${c.bookTitle}</a></p>
            </li>
            <#sep><hr></#sep>
        </#list>
    </ul>
<#else>
    <p class="empty">Цей користувач ще нічого не писав</p>
</#if>

<p><a href="/books">До списку книг</a></p>
</body>
</html>
