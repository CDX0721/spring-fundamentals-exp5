-- PostgreSQL数据库初始化脚本

CREATE DATABASE oomall_demo;

-- 创建用户并设置密码
CREATE USER demouser WITH PASSWORD '123456';

-- 创建schema
CREATE SCHEMA test;

-- 授予用户权限（包括表和序列的权限）
GRANT ALL ON ALL TABLES IN SCHEMA test TO demouser;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA test TO demouser;


