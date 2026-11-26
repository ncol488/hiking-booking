CREATE UNIQUE INDEX uk_sign_up_active_hiker_hike
    ON sign_up (hiker_id, hike_id)
    WHERE status IN ('CONFIRMED', 'WAITLISTED');

CREATE UNIQUE INDEX uk_user_account_email_lower ON user_account (LOWER(email));
CREATE UNIQUE INDEX uk_hiker_email_lower ON hiker (LOWER(email));
