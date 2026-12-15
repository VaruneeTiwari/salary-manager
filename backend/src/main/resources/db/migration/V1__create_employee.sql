-- Portable across MySQL 8 and H2 (MODE=MySQL, used by the tests).
CREATE TABLE employee (
    id          BIGINT         NOT NULL AUTO_INCREMENT,
    full_name   VARCHAR(120)   NOT NULL,
    email       VARCHAR(160)   NOT NULL,
    job_title   VARCHAR(80)    NOT NULL,
    department  VARCHAR(60)    NOT NULL,
    country     VARCHAR(2)     NOT NULL,
    currency    VARCHAR(3)     NOT NULL,
    salary      DECIMAL(14, 2) NOT NULL,
    hire_date   DATE           NOT NULL,
    created_at  DATETIME       NOT NULL,
    updated_at  DATETIME       NOT NULL,
    CONSTRAINT pk_employee PRIMARY KEY (id),
    CONSTRAINT uk_employee_email UNIQUE (email),
    CONSTRAINT ck_employee_salary_positive CHECK (salary > 0)
);

CREATE INDEX idx_employee_country    ON employee (country);
CREATE INDEX idx_employee_department ON employee (department);
CREATE INDEX idx_employee_job_title  ON employee (job_title);
