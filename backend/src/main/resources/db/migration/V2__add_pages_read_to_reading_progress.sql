ALTER TABLE reading_progress
    ADD COLUMN pages_read INTEGER NOT NULL DEFAULT 0 CHECK (pages_read >= 0);
