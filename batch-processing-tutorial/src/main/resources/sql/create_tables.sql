-- 1. 社員テーブル
CREATE TABLE employee
(
    id   BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL COMMENT 'Jane Doe',
    age  INT          NOT NULL COMMENT '35'
);

-- 2. 顧客テーブル
CREATE TABLE customer
(
    id            BIGINT AUTO_INCREMENT PRIMARY KEY,
    employee_id   BIGINT      NOT NULL,
    tel_number    VARCHAR(20) NOT NULL COMMENT '電話番号',
    amount        BIGINT NOT NULL DEFAULT 0 COMMENT '契約金額',
    contracted_at DATETIME    NOT NULL COMMENT '契約日',
    FOREIGN KEY (employee_id) REFERENCES employee (id)
);

-- 3. バッチ実行テーブル (新規)
CREATE TABLE batch_result
(
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    batch_code  VARCHAR(50) NOT NULL COMMENT 'batch code',
    result      ENUM('SUCCESS', 'FAIL') NOT NULL,
    operated_at DATETIME    NOT NULL
);
