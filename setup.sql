-- run once as root: the database and the account the app uses
CREATE DATABASE IF NOT EXISTS leaderboarddb;
CREATE USER IF NOT EXISTS 'lbapp'@'localhost' IDENTIFIED BY 'lbapp1234';
GRANT ALL PRIVILEGES ON leaderboarddb.* TO 'lbapp'@'localhost';
