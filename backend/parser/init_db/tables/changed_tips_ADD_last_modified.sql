ALTER TABLE public.changed_tips
    ADD COLUMN IF NOT EXISTS last_modified timestamp NOT NULL DEFAULT (current_timestamp); 