ALTER TABLE conversations ADD COLUMN direct_key varchar(80);
CREATE UNIQUE INDEX uq_conversations_direct_key
    ON conversations (direct_key) WHERE direct_key IS NOT NULL;

ALTER TABLE conversation_participants ADD COLUMN hidden_at timestamptz;