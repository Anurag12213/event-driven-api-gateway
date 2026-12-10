-- Update Platform Admin password
UPDATE management_users
SET
    password_hash = '$2a$12$BqLPOXZ8FoypE.QSm6atROdTOGDpi57pMYNKyp9UcO9gw//gcHdO2',
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'platform-admin'
  AND role_id = (
    SELECT id
    FROM roles
    WHERE name = 'PLATFORM_ADMIN'
);

-- Update Gateway Service password
UPDATE management_users
SET
    password_hash = '$2a$12$ppPGaCqewPNdZ0d5q5pYcOCznVve83JEizR9Dg5rEQRSDQ9YhxOSO',
    updated_at = CURRENT_TIMESTAMP
WHERE username = 'gateway-service'
  AND role_id = (
    SELECT id
    FROM roles
    WHERE name = 'GATEWAY_SERVICE'
);