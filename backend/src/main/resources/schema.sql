/* =========================================================
   (옵션) DB 생성/선택 - Spring Boot schema.sql 자동 실행에서는
   보통 비권장. 필요 시 수동 실행할 때만 사용하세요.
========================================================= */
/*
CREATE DATABASE IF NOT EXISTS sojdb
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_bin;
USE sojdb;
*/

-- =========================
-- users
-- =========================
CREATE TABLE IF NOT EXISTS users (
                                     id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                     email VARCHAR(255) NOT NULL UNIQUE COMMENT '이메일',
    password VARCHAR(255) NOT NULL COMMENT '비밀번호',
    name VARCHAR(100) NOT NULL COMMENT '이름',
    user_role VARCHAR(50) NOT NULL COMMENT '사용자 역할'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='유저 테이블';

-- =========================
-- problems
-- =========================
CREATE TABLE IF NOT EXISTS problems (
                                        id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '문제 번호',
                                        time_limit VARCHAR(50) NOT NULL COMMENT '시간 제한',
    memory_limit VARCHAR(50) NOT NULL COMMENT '메모리 제한',
    title VARCHAR(255) NOT NULL COMMENT '문제 이름',
    problem_content TEXT NOT NULL COMMENT '문제 내용',
    input_content TEXT NOT NULL COMMENT '입력 내용',
    output_content TEXT NOT NULL COMMENT '출력 내용',
    limit_content TEXT NOT NULL COMMENT '제한 사항'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='문제 테이블';

-- =========================
-- coding_tests
-- =========================
CREATE TABLE IF NOT EXISTS coding_tests (
                                            id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                            title VARCHAR(255) NOT NULL COMMENT '제목',
    start_time DATETIME NOT NULL COMMENT '시작 시각',
    exam_duration INT NOT NULL COMMENT '응시 시간 (시)',
    access_code VARCHAR(50) NOT NULL UNIQUE COMMENT '입장 코드'
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='코딩 테스트 테이블';

-- =========================
-- test_problems (코테-문제 매핑)
-- =========================
CREATE TABLE IF NOT EXISTS test_problems (
                                             id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                             test_id INT NOT NULL COMMENT '코딩 테스트 식별자 (FK)',
                                             problem_id INT NOT NULL COMMENT '문제 번호 (FK)',

                                             UNIQUE KEY uk_test_problems_test_problem (test_id, problem_id),

    CONSTRAINT fk_test_problems_test_id
    FOREIGN KEY (test_id) REFERENCES coding_tests(id) ON DELETE CASCADE,
    CONSTRAINT fk_test_problems_problem_id
    FOREIGN KEY (problem_id) REFERENCES problems(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='코테 문제 테이블';

-- =========================
-- input_examples
-- =========================
CREATE TABLE IF NOT EXISTS input_examples (
                                              id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                              problem_id INT NOT NULL COMMENT '문제 번호 (FK)',
                                              example TEXT NOT NULL COMMENT '입력 예시',

                                              CONSTRAINT fk_input_examples_problem_id
                                              FOREIGN KEY (problem_id) REFERENCES problems(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='입력 예시 테이블';

-- =========================
-- output_examples
-- =========================
CREATE TABLE IF NOT EXISTS output_examples (
                                               id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                               problem_id INT NOT NULL COMMENT '문제 번호 (FK)',
                                               example TEXT NOT NULL COMMENT '출력 예시',

                                               CONSTRAINT fk_output_examples_problem_id
                                               FOREIGN KEY (problem_id) REFERENCES problems(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='출력 예시 테이블';

-- =========================
-- code_notes
-- =========================
CREATE TABLE IF NOT EXISTS code_notes (
                                          id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                          user_id INT NOT NULL COMMENT '유저 식별자 (FK)',
                                          problem_id INT NOT NULL COMMENT '문제 번호 (FK)',
                                          title VARCHAR(255) NOT NULL COMMENT '제목',
    code TEXT NOT NULL COMMENT '작성 코드',
    memo TEXT NULL COMMENT '메모',

    state ENUM('IN_PROGRESS', 'DONE') NOT NULL DEFAULT 'IN_PROGRESS' COMMENT '풀이 상태(풀이 중/완료)',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '생성일',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '마지막 수정일',

    UNIQUE KEY uk_code_notes_user_problem (user_id, problem_id),

    CONSTRAINT fk_code_notes_user_id
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_code_notes_problem_id
    FOREIGN KEY (problem_id) REFERENCES problems(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='코드 노트 테이블';

-- =========================
-- user_test_records (사용자가 응시한 코테)
-- =========================
CREATE TABLE IF NOT EXISTS user_test_records (
                                                 id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                                 user_id INT NOT NULL COMMENT '유저 식별자 (FK)',
                                                 test_id INT NOT NULL COMMENT '코딩 테스트 식별자 (FK)',

                                                 UNIQUE KEY uk_user_test_records_user_test (user_id, test_id),

    CONSTRAINT fk_user_test_records_user_id
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_test_records_test_id
    FOREIGN KEY (test_id) REFERENCES coding_tests(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='유저 코딩 테스트 응시 기록 테이블';

-- =========================
-- user_test_codes (유저의 코테 문제별 코드)
-- =========================
CREATE TABLE IF NOT EXISTS user_test_codes (
                                               id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                               code TEXT NOT NULL COMMENT '작성 코드',
                                               test_problem_id INT NOT NULL COMMENT '코테 문제 식별자 (FK)',
                                               user_id INT NOT NULL COMMENT '유저 식별자 (FK)',

                                               UNIQUE KEY uk_user_test_codes_user_test_problem (user_id, test_problem_id),

    CONSTRAINT fk_user_test_codes_user_id
    FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE,
    CONSTRAINT fk_user_test_codes_test_problem_id
    FOREIGN KEY (test_problem_id) REFERENCES test_problems(id) ON DELETE CASCADE
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='유저 코딩 테스트 코드 테이블';

-- =========================
-- refresh_tokens
-- =========================
CREATE TABLE IF NOT EXISTS refresh_tokens (
                                              id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                                              user_email VARCHAR(255) NOT NULL,
    token_hash VARCHAR(255) NOT NULL UNIQUE,
    expires_at DATETIME NOT NULL,
    revoked BOOLEAN DEFAULT FALSE,
    created_at DATETIME DEFAULT CURRENT_TIMESTAMP,

    INDEX idx_refresh_tokens_user_email (user_email),
    INDEX idx_refresh_tokens_token_hash (token_hash),
    INDEX idx_refresh_tokens_expires_at (expires_at)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='리프레시 토큰 테이블';

-- =========================
-- notices (공지사항 / 도움말)
-- =========================
CREATE TABLE IF NOT EXISTS notices (
                                       id INT NOT NULL AUTO_INCREMENT PRIMARY KEY COMMENT '식별자',
                                       type ENUM('NOTICE','HELP') NOT NULL COMMENT '구분 (NOTICE: 공지사항, HELP: 도움말)',
    title VARCHAR(255) NOT NULL COMMENT '제목',
    content TEXT NOT NULL COMMENT '상세 내용',
    author_id INT NOT NULL COMMENT '작성자 식별자',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP COMMENT '생성일',
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '수정일',
    CONSTRAINT fk_notice_author FOREIGN KEY (author_id) REFERENCES users(id)
    ) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin COMMENT='공지사항 및 도움말 테이블';
