UPDATE t_user SET role='ADMIN' WHERE account='e2eadmin0717';
UPDATE t_user SET login_fail_count=0, locked_until=NULL WHERE account='admin';
