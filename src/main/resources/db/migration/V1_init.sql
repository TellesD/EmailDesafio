package db.migration

class V1_init {
    CREATE TABLE mailbox (
    name VARCHAR(100) PRIMARY KEY,
    CONSTRAINT ck_mailbox_lowercase CHECK (name = lower(name))
    );

    CREATE TABLE folder (
    idt BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    mailbox_name VARCHAR(100) NOT NULL REFERENCES mailbox(name) ON DELETE CASCADE,
    CONSTRAINT uk_folder_mailbox_name UNIQUE (mailbox_name, name)
    );

    CREATE TABLE message (
    idt BIGSERIAL PRIMARY KEY,
    sender VARCHAR(100) NOT NULL,
    recipient VARCHAR(100) NOT NULL,
    subject VARCHAR(50),
    body TEXT,
    sent_at TIMESTAMP NOT NULL,
    read BOOLEAN NOT NULL,
    folder_id BIGINT NOT NULL REFERENCES folder(idt) ON DELETE CASCADE
    );

    CREATE INDEX ix_folder_mailbox ON folder(mailbox_name);
    CREATE INDEX ix_message_folder ON message(folder_id);
    CREATE INDEX ix_message_folder_sent_at ON message(folder_id, sent_at DESC);
}