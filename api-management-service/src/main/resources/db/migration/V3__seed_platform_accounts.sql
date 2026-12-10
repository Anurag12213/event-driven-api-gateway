INSERT INTO management_users(
                            organization_id,
                            role_id,
                            username,
                            password_hash,
                            enabled,
                            created_at,
                            updated_at
)
SELECT NULL,
       roles.id,
       'platform-admin',
       'fcf730b6d95236ecd3c9fc2d92d7b6b2bb061514961aec041d6c7a7192f592e4',
       TRUE,
 CURRENT_TIMESTAMP,
 CURRENT_TIMESTAMP
FROM roles WHERE roles.name='PLATFORM_ADMIN';


INSERT INTO management_users(
    organization_id,
    role_id,
    username,
    password_hash,
    enabled,
    created_at,
    updated_at
)
SELECT NULL,
       roles.id,
       'gateway-service',
       'fcf730b6d95236ecd3c9fc2d92d7b6b2bb061514961aec041d6c7a7192f592e4',
    TRUE,
         CURRENT_TIMESTAMP,
         CURRENT_TIMESTAMP
FROM roles WHERE roles.name='GATEWAY_SERVICE';