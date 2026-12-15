-- Run on the existing dashboard database. Safe to repeat.
USE student_performance_dashboard;
SET @history_sql = IF(EXISTS(
  SELECT 1 FROM information_schema.columns WHERE table_schema=DATABASE()
  AND table_name='correction_requests' AND column_name='previous_value'
), 'SELECT 1 AS already_installed',
'ALTER TABLE correction_requests ADD COLUMN previous_value VARCHAR(64) NULL');
PREPARE add_history FROM @history_sql;
EXECUTE add_history;
DEALLOCATE PREPARE add_history;
