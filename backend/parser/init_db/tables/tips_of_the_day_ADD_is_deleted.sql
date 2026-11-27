ALTER TABLE public.tips_of_the_day
    ADD COLUMN IF NOT EXISTS is_deleted bool DEFAULT (FALSE);