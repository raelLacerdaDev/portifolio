BEGIN;

CREATE UNIQUE INDEX IF NOT EXISTS uk_profile_email_ci ON tb_profile (upper(email));
CREATE UNIQUE INDEX IF NOT EXISTS uk_skill_name_ci ON tb_skill (upper(name));

COMMIT;
