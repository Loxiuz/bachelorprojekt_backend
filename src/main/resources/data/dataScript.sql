
INSERT INTO roles (id, role_name) VALUES (1,'ROLE_ADMIN'),(2,'ROLE_TENANT_USER'), (3,'ROLE_TENANT_ADMIN');

INSERT INTO tenants(id, tenant_name) VALUES (uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Test Tenant 1'),
                                            (uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Test Tenant 2'),
                                            (uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Test Tenant 3');

INSERT INTO tenant_configs (tenant_id, rule_config, alarm_config) VALUES
    (uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), '{
      "rules": [
        {
          "ruleId": "high_activity_1",
          "name": "Høj aktivitet",
          "ruleType": "HIGH_ACTIVITY",
          "deviceType": "DIGITAL_DOOR",
          "ruleCondition": {
            "openings": 3,
            "withinMinutes": 5
          }
        },
        {
          "ruleId": "low_battery_1",
          "name": "Lavt batteri",
          "ruleType": "LOW_BATTERY",
          "deviceType": "DIGITAL_DOOR",
          "ruleCondition": {
            "minimumLevel": 20
          }
        },
        {
          "ruleId": "low_battery_2",
          "name": "Lavt batteri kritisk",
          "ruleType": "LOW_BATTERY",
          "deviceType": "ENTRY_PHONE",
          "ruleCondition": {
            "minimumLevel": 15
          }
        },
        {
          "ruleId": "low_signal_strength_1",
          "name": "Lav signalstyrke",
          "ruleType": "LOW_SIGNAL_STRENGTH",
          "deviceType": "ENTRY_PHONE",
            "ruleCondition": {
                "signalStrengthThreshold": 30,
                "durationMinutes": 2
            }
        }

      ]
    }', '{
      "alarms": [
        {
          "ruleId": "high_activity_1",
          "severity": "MEDIUM",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_battery_1",
          "severity": "HIGH",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_battery_2",
          "severity": "HIGH",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_signal_strength_1",
          "severity": "MEDIUM",
          "notificationTypes": ["EMAIL"]
        }
      ]
    }'
        ),
    (uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'),
     '{
      "rules": [
       {
         "ruleId": "high_activity_1",
         "name": "Høj aktivitet aften",
         "ruleType": "HIGH_ACTIVITY",
         "deviceType": "DIGITAL_DOOR",
         "ruleCondition": {
           "openings": 5,
           "withinMinutes": 10
         }
       },
       {
         "ruleId": "low_battery_1",
         "name": "Lavt batteri kritisk",
         "ruleType": "LOW_BATTERY",
         "deviceType": "DIGITAL_DOOR",
         "ruleCondition": {
           "minimumLevel": 10
         }
       },
       {
         "ruleId": "low_battery_2",
         "name": "Lavt batteri entryphone",
         "ruleType": "LOW_BATTERY",
         "deviceType": "ENTRY_PHONE",
         "ruleCondition": {
           "minimumLevel": 14
         }
       },
       {
         "ruleId": "low_signal_strength_1",
         "name": "Lav signalstyrke aften",
         "ruleType": "LOW_SIGNAL_STRENGTH",
         "deviceType": "ENTRY_PHONE",
         "ruleCondition": {
           "signalStrengthThreshold":25,
           "durationMinutes": 2
         }
       }
     ]
}', '{
      "alarms": [
        {
          "ruleId": "high_activity_1",
          "severity": "HIGH",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_battery_1",
          "severity": "MEDIUM",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_battery_2",
          "severity": "HIGH",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_signal_strength_1",
          "severity": "MEDIUM",
          "notificationTypes": ["EMAIL"]
        }
      ]
    }'),
    (uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'),
     '{
      "rules": [
       {
         "ruleId": "high_activity_1",
         "name": "Høj aktivitet lager",
         "ruleType": "HIGH_ACTIVITY",
         "deviceType": "DIGITAL_DOOR",
         "ruleCondition": {
           "openings": 8,
           "withinMinutes": 12
         }
       },
       {
         "ruleId": "low_battery_1",
         "name": "Lavt batteri tidlig varsling",
         "ruleType": "LOW_BATTERY",
         "deviceType": "DIGITAL_DOOR",
         "ruleCondition": {
           "minimumLevel": 30
         }
       },
       {
         "ruleId": "low_battery_2",
         "name": "Lavt batteri entryphone lager",
         "ruleType": "LOW_BATTERY",
         "deviceType": "ENTRY_PHONE",
         "ruleCondition": {
           "minimumLevel": 18
         }
       },
       {
         "ruleId": "low_signal_strength_1",
         "name": "Lav signalstyrke lager",
         "ruleType": "LOW_SIGNAL_STRENGTH",
         "deviceType": "ENTRY_PHONE",
         "ruleCondition": {
           "signalStrengthThreshold": 20,
           "durationMinutes": 2
         }
       }
     ]}', '{
      "alarms": [
        {
          "ruleId": "high_activity_1",
          "severity": "HIGH",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_battery_1",
          "severity": "MEDIUM",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_battery_2",
          "severity": "HIGH",
          "notificationTypes": ["EMAIL"]
        },
        {
          "ruleId": "low_signal_strength_1",
          "severity": "MEDIUM",
          "notificationTypes": ["EMAIL"]
        }
      ]
    }');

INSERT INTO doors (id, tenant_id, name, location) VALUES
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 1', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a113'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Main entrance', 'Ground floor'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a114'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Storage room', 'Basement'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 2', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a223'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Reception entrance', 'Ground floor'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a224'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Back entrance', 'Loading area'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a225'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Entry phone 5', 'Reception area'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a226'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Entry phone 6', 'Reception area');

INSERT INTO devices (id, door_id, name, device_type, credential_hash) VALUES
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a111'), 'Simulator device 1', 'DIGITAL_DOOR', 'a839fdae05426a951f397f45dcdf85fe0493304acafc7d6e4f8ada69dc23f9e3'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a222'), 'Simulator device 2', 'DIGITAL_DOOR', 'd952a1f2807354db6702dd7b77db0cd7f78678908ad9016e7c981e40fa2f898e'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a113'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a113'), 'Main entrance sensor', 'DIGITAL_DOOR', 'c34dfb61a85c92afa181698c2a84e676cdad430b0c6bc7f18d1cbba204ba2104'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a114'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a114'), 'Storage room sensor', 'DIGITAL_DOOR', '969b4913c5fddcd1ded8af2f28e1fb049f2f3aeb50bb1264f7fe9ee92bd141c1'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a223'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a223'), 'Reception sensor', 'DIGITAL_DOOR', 'bc63e59ea5a08d8ff41cca4b431a32a019a091c75d3a86781cd9444130f9eb43'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a224'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a224'), 'Back entrance sensor', 'DIGITAL_DOOR', '42363e02d0cc15217d919dbcc5321126daa67462df14f5695707619ddfb96419'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a225'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a111'), 'Entry phone 1', 'ENTRY_PHONE', '2300e7ecd43f2fd772d5df0123660ac97def2881d83d697e973da4dba6d02573'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a226'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a222'), 'Entry phone 2', 'ENTRY_PHONE', '126eba145ad759ddba57d4f2fd7a6e83401fbe79c00c596ffe74fbfe2a167dc5'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a227'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a113'), 'Entry phone 3', 'ENTRY_PHONE', '9c8b802defa366268a2a294f318e13449d8210ca88cfed45583c4d209eeeb641'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a228'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a114'), 'Entry phone 4', 'ENTRY_PHONE', 'ebd5910e689f4acc2e7fa1dc28674422f4d0d22693368f6b0d41650d5c3e29ea'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a229'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a225'), 'Entry phone 5', 'ENTRY_PHONE', 'e150f4e0e86276689cbabe859c4223865ce629ab1a624f6e9537d682dd627d8d'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a230'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36a226'), 'Entry phone 6', 'ENTRY_PHONE', '9b3530c4e94acb0638159adcd5481624bdea789ca62c841b33aecb19fc2bbaff');

INSERT INTO device_events(id, device_id, event_type, occurred_at) VALUES
    (uuid_in('f06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a111'), 'DOOR_OPENED', now()),
    (uuid_in('f06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a222'), 'DOOR_OPENED', now());

INSERT INTO users (id, username, email, password, role_id, tenant_id) VALUES
    (uuid_in('cf42006d-eb56-42d8-a959-c171af9be80e'), 'admin', 'admin@tenant1.local', '$2a$12$UjaMRw0tknm8BeXbD8MVp.g42jcWFKYy3L0dQdds3BIf4zlnR2Dvm', 1, uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d62'), 'tenant1user1', 'tenant1user1@tenant1.local', '$2a$10$CrmFBq5eb6mx2YUTaVtvTeHXEJywoud8z0LC0gWwM9sF./izVqZCK', 2, uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d63'), 'tenant1user2', 'tenant1user2@tenant1.local', '$2a$10$/w3C9lD8dEr7QFsggd8bp.EUbTd5/KrBDsb.pWbr11nC8hYYs0QfS', 2, uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d64'), 'tenant1admin', 'tenant1admin@tenant1.local', '$2a$10$g40qHKu8WI6AofhK3Mz0seWKlPXAIHNv9xqR.1hAHrFT9A.qdCTWK', 3, uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d65'), 'tenant2user1', 'tenant2user1@tenant2.local', '$2a$10$4dWH9LQxZDgorWFC01mwLeY3SxElJYQj1QcgFU6guUVrXL6g1n7Sa', 2, uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d66'), 'tenant2user2', 'tenant2user2@tenant2.local', '$2a$10$BdDKgDM5.XB2RsPcq14uwOC26uMr581Pu/oQMQB36xZR2aqWMdVpK', 2, uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d67'), 'tenant2admin', 'tenant2admin@tenant2.local', '$2a$10$f8rCVQI0c1bxk296O6./4.RXDfa2u3wce6tBsMTo8lN3npx1Yvi6i', 3, uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d68'), 'tenant3user1', 'tenant3user1@tenant3.local', '$2a$10$zqAKyRsqVVUkPXuuovfiy.vzh.EDHUtepDCHOoJAQvyJDHiG6.baS', 2, uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d69'), 'tenant3user2', 'tenant3user2@tenant3.local', '$2a$10$Q3byePYbUjPtgfVR/p3LKOuTl5hJssMb/3jjgm/tXcopV3myRkXw.', 2, uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8')),
    (uuid_in('8b5e291c-0e68-4038-81f2-b82963608d10'), 'tenant3admin', 'tenant3admin@tenant3.local', '$2a$10$Xk4oo8SIHfMFYiPGQxUix.gtVbyStKYC2I6H7T6PFm.ZQvCQzC5li', 3, uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'));

-- Muligvis nødvendig i frontend
INSERT INTO permissions (id, permission_name) VALUES
    (1, 'VIEW_ACTIVITIES');

INSERT INTO roles_permissions(role_id, permission_id) VALUES
(1, 1),
(2, 1),
(3, 1);