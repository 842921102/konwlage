-- Customer deployment init placeholder
-- Import full schema from sql/knowl_db.sql before first start
CREATE DATABASE IF NOT EXISTS knowl_db DEFAULT CHARACTER SET utf8mb4;
USE knowl_db;
SELECT 'Run sql/knowl_db.sql and scripts/kb_phase2_upgrade.sql, kb_phase3_upgrade.sql on customer server' AS notice;
