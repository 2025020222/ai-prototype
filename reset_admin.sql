-- Reset admin account: unlock + restore original password 'admin123'
UPDATE t_user SET 
  login_fail_count = 0, 
  locked_until = NULL,
  password = '$2a$10$P0gPfnkeCfi0N6fcEfZbGOgetU86THFoo9M29v7.SvaiDZ/mQMAO.',
  status = 1
WHERE account = 'admin';

-- Verify the change
SELECT account, login_fail_count, locked_until, status, role FROM t_user WHERE account = 'admin';
