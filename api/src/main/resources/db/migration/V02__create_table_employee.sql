CREATE TABLE employees (
    id UUID NOT NULL PRIMARY KEY,
    name VARCHAR(255) NOT NULL,
    registration_number VARCHAR(255) NOT NULL UNIQUE,
    position VARCHAR(255),
    active BOOLEAN NOT NULL DEFAULT TRUE,
    post_id UUID NOT NULL,
    created_at TIMESTAMP NOT NULL,
    updated_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_employees_post
        FOREIGN KEY (post_id) REFERENCES posts(id)
);
