CREATE TABLE user_account (
    id UUID NOT NULL PRIMARY KEY,
    username VARCHAR(100) NOT NULL,
    role VARCHAR(50) NOT NULL,
    post_id UUID,
    active BOOLEAN NOT NULL,
    requires_password_change BOOLEAN NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    CONSTRAINT fk_user_account_post
        FOREIGN KEY (post_id) REFERENCES posts(id)
);

CREATE UNIQUE INDEX uk_user_account_username
    ON user_account (LOWER(username));
