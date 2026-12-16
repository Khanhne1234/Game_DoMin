-- FILE IMPORT TRỰC TIẾP DATABASE GAME DÒ MÌN
-- MySQL 8.0.16+ hoặc MariaDB 10.4+.
-- MySQL Workbench: File > Open SQL Script > chọn file này > Execute All.
-- phpMyAdmin: Import > chọn file này > Go/Thực hiện.
-- Chạy bằng tài khoản có quyền CREATE DATABASE và CREATE TABLE.
-- Tự tạo database do_min, hai bảng, khóa và chỉ mục; không cần tạo DB trước.
-- Không xóa dữ liệu cũ; không tạo tài khoản hoặc mật khẩu mặc định.
-- Sau import, đăng ký tài khoản người chơi trong ứng dụng.
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS do_min CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
USE do_min;

CREATE TABLE IF NOT EXISTS users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    username VARCHAR(30) CHARACTER SET ascii COLLATE ascii_general_ci NOT NULL,
    password_hash VARCHAR(255) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    created_at DATETIME(3) NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    `role` ENUM('PLAYER','ADMIN') NOT NULL DEFAULT 'PLAYER',
    is_locked BOOLEAN NOT NULL DEFAULT FALSE,
    PRIMARY KEY (id),
    CONSTRAINT uq_users_username UNIQUE (username)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS game_results (
    id BIGINT NOT NULL AUTO_INCREMENT,
    game_id CHAR(36) CHARACTER SET ascii COLLATE ascii_bin NOT NULL,
    user_id BIGINT NOT NULL,
    difficulty ENUM('EASY','MEDIUM','HARD') NOT NULL,
    won BOOLEAN NOT NULL,
    duration_ms BIGINT NOT NULL,
    played_at DATETIME(3) NOT NULL,
    rank_hidden BOOLEAN NOT NULL DEFAULT FALSE,
    rank_hidden_reason VARCHAR(255) DEFAULT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uq_game_results_game_id UNIQUE (game_id),
    CONSTRAINT fk_game_results_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT ON UPDATE RESTRICT,
    CONSTRAINT ck_game_results_duration CHECK (duration_ms >= 0),
    CONSTRAINT ck_game_results_won CHECK (won IN (0,1)),
    INDEX idx_history (user_id, played_at, id),
    INDEX idx_ranking (difficulty, won, user_id, duration_ms, played_at)
) ENGINE=InnoDB;
