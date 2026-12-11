<!DOCTYPE html>
<html lang="uk">
<head>
    <meta charset="UTF-8">
    <title>Нова книга</title>
</head>
<body style="margin:0; padding:0; background:#f2f4f7; font-family:Arial, Helvetica, sans-serif; color:#222;">
<table width="100%" cellpadding="0" cellspacing="0" style="background:#f2f4f7; padding:24px 0;">
    <tr>
        <td align="center">
            <table width="560" cellpadding="0" cellspacing="0" style="background:#ffffff; border-radius:8px; overflow:hidden;">
                <tr>
                    <td style="padding:24px 32px 8px 32px;">
                        <img src="${logoUrl}" style="width:150px; margin-bottom:20px;" alt="BookApp">
                        <h1 style="margin:0; font-size:22px; color:#1a5fb4;">У каталозі нова книга</h1>
                    </td>
                </tr>
                <tr>
                    <td style="padding:16px 32px;">
                        <div style="background:#eef4fc; border:1px solid #c7d9f2; border-left:5px solid #1a5fb4; border-radius:6px; padding:16px 20px;">
                            <p style="margin:0 0 8px 0; font-size:18px;"><b>${title}</b></p>
                            <p style="margin:0 0 4px 0;">Автор: ${author}</p>
                            <p style="margin:0 0 4px 0;">Рік видання: ${year}</p>
                            <p style="margin:0; color:#666; font-size:13px;">Додано: ${added}</p>
                        </div>
                        <#if year?number < 2000>
                            <p style="color:#a36b00; margin:16px 0 0 0;"><b>Раритетне видання!</b> Книзі вже ${2026 - year?number} років.</p>
                        </#if>
                        <p style="margin:20px 0 0 0;">
                            <a href="${bookUrl}" style="background:#1a5fb4; color:#fff; text-decoration:none; padding:10px 18px; border-radius:4px; display:inline-block;">Відкрити в каталозі</a>
                        </p>
                    </td>
                </tr>
                <tr>
                    <td style="padding:16px 32px; background:#fafafa; border-top:1px solid #eee; color:#888; font-size:12px;">
                        BookApp &copy; 2026. Цей лист прийшов, бо ви адмін каталогу.
                    </td>
                </tr>
            </table>
        </td>
    </tr>
</table>
</body>
</html>
