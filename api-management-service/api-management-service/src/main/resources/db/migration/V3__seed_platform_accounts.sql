INSERT INTO management_users (organization_id, role_id, username, password_hash, created_at, updated_at)
SELECT NULL,roles.id, 'pfadmin','$2a$12$3gu7rVlPjqjOswOxaqEB7upccBWb1/BkF1.oSchQgCXpkMUQRbpjG',
        CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM roles WHERE roles.name = 'PLATFORM_ADMIN';

INSERT INTO management_users (organization_id, role_id, username, password_hash, created_at, updated_at)
SELECT NULL,roles.id, 'gateway-service','$2a$12$o7vF1AgWPLZxW3.2VEqvVuz3Sv.1BWiYMqGBw6eOr8zP6YX1l2Tdi',
       CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM roles WHERE roles.name = 'GATEWAY_SERVICE';