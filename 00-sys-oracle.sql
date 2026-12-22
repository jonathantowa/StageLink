-- SQL Developer (F5), SYS AS SYSDBA. Existing local user STAGE.
-- Next: reconnect as STAGE@FREEPDB1. Run src/main/resources/schema-oracle.sql,
-- then src/main/resources/data-oracle.sql and finally 03-verify-oracle.sql.
WHENEVER SQLERROR EXIT FAILURE ROLLBACK
ALTER SESSION SET CONTAINER = FREEPDB1;
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE TO stage;
ALTER USER stage QUOTA UNLIMITED ON USERS;
SELECT username, account_status, default_tablespace FROM dba_users WHERE username='STAGE';
SELECT privilege FROM dba_sys_privs WHERE grantee='STAGE' ORDER BY privilege;
WHENEVER SQLERROR CONTINUE
