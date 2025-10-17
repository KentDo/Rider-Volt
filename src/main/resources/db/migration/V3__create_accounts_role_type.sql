DO $$ BEGIN
    IF NOT EXISTS (SELECT 1 FROM pg_type WHERE typname = 'accounts_role') THEN
        CREATE TYPE accounts_role AS ENUM ('ADMIN', 'STAFF', 'RENTER');
    END IF;
END $$;

