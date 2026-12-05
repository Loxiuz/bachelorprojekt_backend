
INSERT INTO roles (id, role_name) VALUES (1,'ROLE_ADMIN'),(2,'ROLE_USER');

INSERT INTO tenants(id, tenant_name) VALUES (uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Test Tenant 1'),
                                            (uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Test Tenant 2');

INSERT INTO tenant_configs (tenant_id, rule_config, alarm_config) VALUES
    (uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), '{
      "rules": [
        {
          "name": "Høj aktivitet",
          "ruleType": "HIGH_ACTIVITY",
          "deviceType": "DIGITAL_DOOR",
          "ruleCondition": {
            "openings": 3,
            "withinMinutes": 5
          }
        },
        {
          "name": "Lavt batteri",
          "ruleType": "LOW_BATTERY",
          "deviceType": "DIGITAL_DOOR",
          "ruleCondition": {
            "minimumLevel": 15
          }
        }
      ]
    }', '{}'),
    (uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), '{"rules":[]}', '{}');

INSERT INTO doors (id, tenant_id, name, location) VALUES
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 1', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a113'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Main entrance', 'Ground floor'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a114'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Storage room', 'Basement'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 2', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a223'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Reception entrance', 'Ground floor'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a224'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Back entrance', 'Loading area');

INSERT INTO devices (id, door_id, name, device_type, credential_hash) VALUES
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a111'), 'Simulator device 1', 'DIGITAL_DOOR', 'a839fdae05426a951f397f45dcdf85fe0493304acafc7d6e4f8ada69dc23f9e3'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a222'), 'Simulator device 2', 'DIGITAL_DOOR', 'd952a1f2807354db6702dd7b77db0cd7f78678908ad9016e7c981e40fa2f898e'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a113'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a113'), 'Main entrance sensor', 'DIGITAL_DOOR', 'c34dfb61a85c92afa181698c2a84e676cdad430b0c6bc7f18d1cbba204ba2104'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a114'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a114'), 'Storage room sensor', 'DIGITAL_DOOR', '969b4913c5fddcd1ded8af2f28e1fb049f2f3aeb50bb1264f7fe9ee92bd141c1'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a223'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a223'), 'Reception sensor', 'DIGITAL_DOOR', 'bc63e59ea5a08d8ff41cca4b431a32a019a091c75d3a86781cd9444130f9eb43'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a224'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a224'), 'Back entrance sensor', 'DIGITAL_DOOR', '42363e02d0cc15217d919dbcc5321126daa67462df14f5695707619ddfb96419');

INSERT INTO device_events(id, device_id, event_type, occurred_at) VALUES
    (uuid_in('f06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a111'), 'DOOR_OPENED', now()),
    (uuid_in('f06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a222'), 'DOOR_OPENED', now());

INSERT INTO alarms(id, device_id, type, device_event_id, created_at, acknowledged) VALUES
    (uuid_in('e06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a111'), 'HIGH_ACTIVITY', uuid_in('f06c72ee-56f1-4b6a-9a7a-18b58e36a111'), now(), false),
    (uuid_in('e06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a222'), 'LOW_BATTERY', uuid_in('f06c72ee-56f1-4b6a-9a7a-18b58e36a222'), now(), false);

INSERT INTO users (id,username, password, role_id, tenant_id) VALUES
    (uuid_in('cf42006d-eb56-42d8-a959-c171af9be80e'),'admin','$2a$12$UjaMRw0tknm8BeXbD8MVp.g42jcWFKYy3L0dQdds3BIf4zlnR2Dvm', 1, uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d62'),'malte', '$2a$12$VxaQgWyJdReC.tJvFQC79OQM710shzYgjKNQ0iS16J3qMMKf6n8F.', 2, uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'));

-- Muligvis nødvendig i frontend
INSERT INTO permissions (id, permission_name) VALUES
    (1, 'MANAGE_USERS');

INSERT INTO roles_permissions(role_id, permission_id) VALUES
(1, 1)