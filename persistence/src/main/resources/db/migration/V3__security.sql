alter table users add column enabled boolean not null default true;
alter table users add column confirm_code varchar(64);

update users set password = '$2a$10$eOx13AYb39NNl/czPgprPe12PTeIRpChy7efPjmIGg0k/qyyX3/z6' where username = 'admin';
update users set password = '$2a$10$im7FgkU0cCM.5I/zbSr6L.bX.cGuwkSqPpMIrB2Idz1E9TXWlf61q' where username = 'olena';
update users set password = '$2a$10$qwDWG9lwfC2lj5OsITBtyuP4ePihk5fkUw/fmgkr2DTixiNamDRtu' where username = 'petro';
