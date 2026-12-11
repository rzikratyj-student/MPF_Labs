insert into books(title, author, pub_year) values ('Кобзар', 'Тарас Шевченко', 1840);
insert into books(title, author, pub_year) values ('Тигролови', 'Іван Багряний', 1944);
insert into books(title, author, pub_year) values ('Лісова пісня', 'Леся Українка', 1911);
insert into books(title, author, pub_year) values ('Інтернат', 'Сергій Жадан', 2017);
insert into books(title, author, pub_year) values ('Чистий код', 'Роберт Мартін', 2008);
insert into books(title, author, pub_year) values ('Effective Java', 'Joshua Bloch', 2018);
insert into books(title, author, pub_year) values ('Spring in Action', 'Craig Walls', 2022);
insert into books(title, author, pub_year) values ('Місто', 'Валер''ян Підмогильний', 1928);
insert into books(title, author, pub_year) values ('Ворошиловград', 'Сергій Жадан', 2010);
insert into books(title, author, pub_year) values ('Head First Java', 'Kathy Sierra', 2022);
insert into books(title, author, pub_year) values ('Захар Беркут', 'Іван Франко', 1883);
insert into books(title, author, pub_year) values ('Солодка Даруся', 'Марія Матіос', 2004);

insert into users(username, password, role) values ('admin', '-', 'ADMIN');
insert into users(username, password, role) values ('olena', '-', 'USER');
insert into users(username, password, role) values ('petro', '-', 'USER');

insert into comments(book_id, user_id, text, created_at) values (1, 2, 'Читала ще в школі, зараз відкрила по-новому', timestamp '2026-11-20 10:15:00');
insert into comments(book_id, user_id, text, created_at) values (2, 2, 'Дуже динамічно, проковтнула за два вечори', timestamp '2026-11-22 18:40:00');
insert into comments(book_id, user_id, text, created_at) values (5, 3, 'Обов''язково для всіх, хто пише код', timestamp '2026-11-25 09:05:00');
insert into comments(book_id, user_id, text, created_at) values (4, 3, 'Важка, але дуже сильна книга', timestamp '2026-11-28 21:30:00');
insert into comments(book_id, user_id, text, created_at) values (7, 1, 'Гарний старт для Spring', timestamp '2026-12-01 12:00:00');
