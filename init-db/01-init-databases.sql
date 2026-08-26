-- Creates one schema per microservice (database-per-service pattern).
-- Each service also has createDatabaseIfNotExist=true in its JDBC URL,
-- so this script is a safety net that runs once when the MySQL
-- container's data volume is first created.

CREATE DATABASE IF NOT EXISTS authdb;
CREATE DATABASE IF NOT EXISTS insurancedb;
CREATE DATABASE IF NOT EXISTS claimdb;
