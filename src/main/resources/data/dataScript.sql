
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
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360001'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 1', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360002'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 2', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360003'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 3', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360004'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 4', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360005'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 5', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360006'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 6', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360007'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 7', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360008'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 8', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360009'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 9', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000a'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 10', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000b'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 11', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000c'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 12', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000d'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 13', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000e'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 14', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000f'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 15', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360010'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 16', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360011'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 17', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360012'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 18', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360013'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 19', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360014'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 20', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360015'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 21', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360016'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 22', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360017'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 23', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360018'), uuid_in('24917aa9-db47-45aa-ba24-44f0ee2f6eca'), 'Simulator door 24', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360019'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 25', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001a'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 26', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001b'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 27', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001c'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 28', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001d'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 29', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001e'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 30', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001f'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 31', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360020'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 32', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360021'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 33', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360022'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 34', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360023'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 35', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360024'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 36', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360025'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 37', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360026'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 38', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360027'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 39', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360028'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 40', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360029'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 41', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002a'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 42', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002b'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 43', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002c'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 44', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002d'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 45', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002e'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 46', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002f'), uuid_in('74bc7cc2-c403-4ffb-bad9-ca92950001ff'), 'Simulator door 47', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360030'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 48', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360031'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 49', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360032'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 50', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360033'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 51', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360034'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 52', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360035'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 53', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360036'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 54', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360037'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 55', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360038'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 56', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360039'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 57', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003a'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 58', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003b'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 59', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003c'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 60', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003d'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 61', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003e'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 62', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003f'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 63', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360040'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 64', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360041'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 65', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360042'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 66', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360043'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 67', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360044'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 68', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360045'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 69', 'Simulator'),
    (uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360046'), uuid_in('8814357d-fee0-441f-9ba0-406fa729ebb8'), 'Simulator door 70', 'Simulator');

INSERT INTO devices (id, door_id, name, device_type, credential_hash) VALUES
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a111'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360001'), 'Simulator device 1', 'DIGITAL_DOOR', '054418c3b505714d4f611461c969114193cece48a13c8e2f3987eec5b397fdb3'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a222'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360002'), 'Simulator device 2', 'DIGITAL_DOOR', 'a070b13eb1448644c32bfbeedc745b0d27b2d30f8bd41fff52e94041f3fae52d'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a113'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360003'), 'Simulator device 3', 'DIGITAL_DOOR', '357c5b2211108d9d0bce0be65200ad47960b0fc7b047bfa25231ce7476113378'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a114'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360004'), 'Simulator device 4', 'DIGITAL_DOOR', 'de285539bd095f0e3a4f9c1951e130ed82c8de4d8395f565728b81289fe36d45'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a223'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360005'), 'Simulator device 5', 'DIGITAL_DOOR', 'd5b584be11e184ec1b8da390852335bb0f6813ed74e62efda6585fbce971436e'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a224'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360006'), 'Simulator device 6', 'DIGITAL_DOOR', '10ae9f539e232c584c6a3ed31ae790321457f60986f92993e3a179e8a361f722'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a225'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360002'), 'Entry phone 1', 'ENTRY_PHONE', '14e43416f9b0d7678d2012b3c1cb7e24c8d600ccfab9c8d7b1d121b37fe31536'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a226'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360004'), 'Entry phone 2', 'ENTRY_PHONE', '1f0a9a9c03ee7eed66ca7a8cf30623338c2b398e49aa082eaafd7fd26790e754'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a227'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360006'), 'Entry phone 3', 'ENTRY_PHONE', '642b60a66654a69f9a474eb38a65455027a437c25713642ffdcee9a63a1ccc89'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a228'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360008'), 'Entry phone 4', 'ENTRY_PHONE', '40048f43c4664a7f25d9a378cfe1da3b13841393d68525fc34d1670c42f06467'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a229'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000a'), 'Entry phone 5', 'ENTRY_PHONE', '7cb0b9f823a90dd8f126d8185509eeb8e47f1bc0415849260f242df630506f59'),
    (uuid_in('d06c72ee-56f1-4b6a-9a7a-18b58e36a230'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000c'), 'Entry phone 6', 'ENTRY_PHONE', 'bca4c33bd1fd15a5c7517fa16e7e962327f58ee0ddd4396ff78c963ebb63af51'),
    (uuid_in('357aaa0c-47d1-4802-bbe1-7f08d7467799'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360007'), 'Simulator device 7', 'DIGITAL_DOOR', '5f2eb2e87eca560747719f4b33d833fbbe47b8dd6bc426b7d9ec441b8020b81b'),
    (uuid_in('63015fd1-b4f1-4c6f-a93b-33b3f5f4db2d'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360008'), 'Simulator device 8', 'DIGITAL_DOOR', 'd1fb4bd0166827afad40f80c1a24df58a2d74181645bce9ba2e440f65b887b85'),
    (uuid_in('16562e00-21cf-44d0-8eca-f6b1a6cf9528'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360009'), 'Simulator device 9', 'DIGITAL_DOOR', '577c8f6a832c5aa3b9d39818e7e15364ea92b0a6f7d7656e624b3c63ecb1fb2b'),
    (uuid_in('ca9fcaa7-f8ee-4c48-8208-c25e9663b230'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000a'), 'Simulator device 10', 'DIGITAL_DOOR', '9f73c9edb3888f08ff45e93311208d93883d2e5267e16b02ab6cb6a41ad5684a'),
    (uuid_in('739a8eec-3e1b-4ff9-8e6c-3e424dbf725d'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000b'), 'Simulator device 11', 'DIGITAL_DOOR', '5ea41201d04ee5447d8366fa8532ea35f987005c1e3478b0c076d3c9ea9f580f'),
    (uuid_in('5202135a-3f51-4be0-a96e-33438df0a384'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000c'), 'Simulator device 12', 'DIGITAL_DOOR', 'cd0bf5ce1d841e993a9321275dcd49921736afee8b919cac7e27325d63e038d7'),
    (uuid_in('3544c23d-60bc-4698-bc36-2065f9da9330'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000d'), 'Simulator device 13', 'DIGITAL_DOOR', '8792576c6622976b73af3e61ad316df857fae23d654cb134211d03467709d887'),
    (uuid_in('8bd24b2e-4f23-4f25-beb2-6e2385612bfd'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000e'), 'Simulator device 14', 'DIGITAL_DOOR', '06ebcb0887a6af180da2ae093dbe1959769774450f348eeea1d8f251bd5cea30'),
    (uuid_in('e8673de1-e86b-42d6-8520-3930f07a1414'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000f'), 'Simulator device 15', 'DIGITAL_DOOR', 'de5425d96590f9673d2e450d433af9e5e6546413b8a3daca82dd3e6db50274a3'),
    (uuid_in('864d6736-a3c6-41f0-bd55-b094b4d13ddf'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360010'), 'Simulator device 16', 'DIGITAL_DOOR', '33ba1318d992dafb938f604170659631a9bcdce3ad6d5284968151c0390c6e12'),
    (uuid_in('cc91183a-5103-4fb3-8d61-6b723dea7b67'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360011'), 'Simulator device 17', 'DIGITAL_DOOR', '3b3ac6954fcf608e5797d6aea6308db31d46bb1a856406448f33d9cc59b7496e'),
    (uuid_in('26c808bb-71ab-4579-9111-6841209ed128'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360012'), 'Simulator device 18', 'DIGITAL_DOOR', '770adaba018a815ad874b632568b2c2e9a7ad817631ff2ee62f77c0c1a11417e'),
    (uuid_in('258a5c32-b5b5-41b2-95dd-0c8b449b01d1'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360013'), 'Simulator device 19', 'DIGITAL_DOOR', '49590242431dd6a1095f9bd518523b0924b93ac6274467b7f6dccd645fe6b4e5'),
    (uuid_in('05ab1d8a-4e72-48eb-9aa0-bec093bb5033'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360014'), 'Simulator device 20', 'DIGITAL_DOOR', '6bcd1c899c98576de31d6e62a63aad1e256250f0997464ed1d6bdc599a268dde'),
    (uuid_in('73491718-c641-4711-abe6-648b950f7b52'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360015'), 'Simulator device 21', 'DIGITAL_DOOR', 'efb514a045f3b2459aec97255e41989230a609b4277ab35fdc48a2a092e03ea6'),
    (uuid_in('cdbab03e-3426-4a8b-a0ba-389e7f235924'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360016'), 'Simulator device 22', 'DIGITAL_DOOR', '93dfddd40f514d9a9e89c2f9cb4aeb264e41bb873de413baf1431a491d105ff5'),
    (uuid_in('7d072dd5-b30c-4263-83ca-12c986f53068'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360017'), 'Simulator device 23', 'DIGITAL_DOOR', 'd4eb05fef4d979c1165832372e239ad6aaec9e681044d191ad9132c9989c4d8e'),
    (uuid_in('a969bba0-711f-47e1-98d1-e6ffb1aea9da'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360018'), 'Simulator device 24', 'DIGITAL_DOOR', 'bd6d6a7c5af13e6320584163888f51c65dbdefe22a1613b87c3dc292a12d642d'),
    (uuid_in('cb7ebd94-f5c7-4a62-a69f-75b9287058ac'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360019'), 'Simulator device 25', 'DIGITAL_DOOR', 'aead97381c7b2698213bff6b024bcb6ce2e1e5443b46cf9b8886c43efac47d3b'),
    (uuid_in('432d437d-e254-4088-8d5d-93f76d53def2'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001a'), 'Simulator device 26', 'DIGITAL_DOOR', '2931f6489fbfedca66db67f258744d0b211677c981fe7b977144680a9c8be066'),
    (uuid_in('0f99b626-9b2b-4f50-8a44-feb3a41635cb'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001b'), 'Simulator device 27', 'DIGITAL_DOOR', 'c6b82ed9f1d2c5795f94ba9f377c4ff821b811fc0e2f7e2fd0085d417dd02b39'),
    (uuid_in('bee808c5-7a58-42da-b4cb-8a06a68d8e1e'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001c'), 'Simulator device 28', 'DIGITAL_DOOR', '7a96209d6ec4e9c563352d71a1945903bbeab4791bfab989697f886b44caf4a9'),
    (uuid_in('71d56c04-3c43-4ea5-92a1-0d56a0f5d360'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001d'), 'Simulator device 29', 'DIGITAL_DOOR', '66458710a9edcdd1bec436de129e38fe05110d907d46f21d0d3b5fe31d617c3a'),
    (uuid_in('c9d1e41d-3743-44b1-8f87-ad94c45c5aa8'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001e'), 'Simulator device 30', 'DIGITAL_DOOR', 'a503cfb97a20285d9f19d9faa09f04307ed043ad9fb5d3c145629bf1f2123de8'),
    (uuid_in('72d179e0-4537-4eab-b309-f092848388f6'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001f'), 'Simulator device 31', 'DIGITAL_DOOR', '59fc1746b8f516ceaa797cc5acc7b9d1345d498151020dee558c048703d5a9dd'),
    (uuid_in('dd9daa43-1c79-46b4-a7c9-8296acef9158'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360020'), 'Simulator device 32', 'DIGITAL_DOOR', 'd224cec5a877fa9ce431667db12e56e5ab05dd54186cb2fc37d9f10ed9ccbd6d'),
    (uuid_in('1fcec907-1c57-4c73-8d6c-ca26410881a7'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360021'), 'Simulator device 33', 'DIGITAL_DOOR', '9074b40527c97933bc243cb002cf4b987eeaea134a2bd2c0d59d73c13a911612'),
    (uuid_in('7a50b57f-6d3e-4dc4-baca-dbbf5320f462'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360022'), 'Simulator device 34', 'DIGITAL_DOOR', '88a6e56628aa246e56211540bd0a01e894b2693404245ee698b5d8a887deb84e'),
    (uuid_in('6688e966-0f23-4eab-8d56-4e0162cdc882'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360023'), 'Simulator device 35', 'DIGITAL_DOOR', '6cf3f624e084200fbdc4e1c31bc5c5cecb4805bb08c1ac6b1d6648b74d1d3609'),
    (uuid_in('da92cce6-56bc-4b72-9f0c-75bc3d8bce67'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360024'), 'Simulator device 36', 'DIGITAL_DOOR', '4e93fa3b0a9875234dd85fee05d8654668821f6af63e1ee2eee942c718813f00'),
    (uuid_in('b9e15dce-42a3-49db-b507-3d00d6d420e9'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360025'), 'Simulator device 37', 'DIGITAL_DOOR', 'f02d7f35294cd56de482fc79886f41190c315d8b1b7bce5819461db74efa664e'),
    (uuid_in('57699aa5-44bc-4652-9c12-7197a1346219'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360026'), 'Simulator device 38', 'DIGITAL_DOOR', '0995d9a58cc36a7ee87a38af63305ff029b8e8d747e44665dda085338a08575c'),
    (uuid_in('ab808f05-f2bd-4f4b-b14b-09aa2eba5e30'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360027'), 'Simulator device 39', 'DIGITAL_DOOR', 'bc130f5bb6fed44456a3f6f33e91ae0468e07b89e678ed8dd72416800bfba3cb'),
    (uuid_in('eaa4c001-8e9c-4d0f-a728-7f1087b16eee'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360028'), 'Simulator device 40', 'DIGITAL_DOOR', '16f5dfeffe87bde0b5589c6a073cd801573e2ae0094ca9386d28220f201ebdd0'),
    (uuid_in('b2066c3d-8dc1-4d77-8915-51cbdaccf9af'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360029'), 'Simulator device 41', 'DIGITAL_DOOR', '0bcd87275a1f742a691c0f5135827c70cff03495b003b1b94276bd120f61a58e'),
    (uuid_in('68908ff4-f1ab-4eb2-be65-30ad2cdfe159'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002a'), 'Simulator device 42', 'DIGITAL_DOOR', '933337ec1c5beecd8b87724bcabbf68932ba49bc92a41c4e648644fed96b3383'),
    (uuid_in('2ef37ea8-2d5b-45d3-9ea0-0bb08ce15900'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002b'), 'Simulator device 43', 'DIGITAL_DOOR', 'a9261dfae20c2a1e7792a50d519da29e75706d5e43a9d0e7ed6a0c700bc9c51d'),
    (uuid_in('f893a71c-7df8-40ae-9df9-03012bb41266'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002c'), 'Simulator device 44', 'DIGITAL_DOOR', 'd46c46836dad505bf9ea414ba6c5b0c867e12226425f8587f9d8d700e4b8da84'),
    (uuid_in('2c6c4112-26b5-426d-ae80-bfb11c8eeaae'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002d'), 'Simulator device 45', 'DIGITAL_DOOR', '60c49f354e0725e6fc85e77e81f6343e21cea32f339a1f57c272fda8c5a2e397'),
    (uuid_in('fb5fc2f8-8846-451c-bf7a-54a24d115ba1'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002e'), 'Simulator device 46', 'DIGITAL_DOOR', 'ede0d3e24b36679cc975ed78864d6fc692e8b53494626a96cd3e8a5a88398951'),
    (uuid_in('5cbb6507-d029-4532-92fb-4bd4fe5c6882'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002f'), 'Simulator device 47', 'DIGITAL_DOOR', 'bb7216fc7226eb0fbb89b0f7ca2bb798c599e11561ebcc1df4412f10440ed22a'),
    (uuid_in('8ec7808f-2bce-4d52-b366-c7ffcf574241'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360030'), 'Simulator device 48', 'DIGITAL_DOOR', 'da785ac0e49e2825f20c7779c049bf0913a883b62493e34e764f50210df8e157'),
    (uuid_in('1718e6d3-9bdb-4142-9370-a2de51dd626f'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360031'), 'Simulator device 49', 'DIGITAL_DOOR', '74b2d0b8b2eb85306e48c7d0b80a28e5a6c3693167e0e3b0c24ec25d3a0ec3d9'),
    (uuid_in('0ec9ead4-d4b3-43c3-be67-7ae11d5e716a'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360032'), 'Simulator device 50', 'DIGITAL_DOOR', '8c9986ee8f799cb400ec8bfb29533757699ea149546fe3fa7e52a1b663f18f18'),
    (uuid_in('82a8435a-35d8-4bab-adb9-b144b3fbd853'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360033'), 'Simulator device 51', 'DIGITAL_DOOR', 'a43dd9d2c231b2c53d9a15175b5a2270522b2ac7be9de21d7a6f96f779749be6'),
    (uuid_in('1b57866f-fcbc-4be1-9fb8-93df430115e2'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360034'), 'Simulator device 52', 'DIGITAL_DOOR', 'a482f1d1881198501a66583b254f555af97e4bd684bae7d5194f0dbffe797c47'),
    (uuid_in('92f4301a-c4cf-41cb-9c34-3800f7df229f'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360035'), 'Simulator device 53', 'DIGITAL_DOOR', '7e6929eaf4939ad3dd712d19e2954158f271259afd5a5fee516568f4e2c8f85e'),
    (uuid_in('1bad01df-480b-4522-9a9b-dc83ef984d9f'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360036'), 'Simulator device 54', 'DIGITAL_DOOR', '35fa385f046414037ade29724811963312709d9800c811acf26bf5a07e4f5c4a'),
    (uuid_in('04ab0ac0-9e01-4bab-9eaf-a55496b75b49'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360037'), 'Simulator device 55', 'DIGITAL_DOOR', '6ebde8480e745c65563677e33b1f67f67f8d5207db1dbfa46491ff77d60a3460'),
    (uuid_in('5d3493e7-e798-4fe7-aea4-6a24ab48b851'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360038'), 'Simulator device 56', 'DIGITAL_DOOR', '29b31cb8284d3c52e2331bc9dd06ab01a8dd012dfe06d55e1c20df88d70d92aa'),
    (uuid_in('b224ac9b-8b63-4df8-9e9f-716bad01ffca'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360039'), 'Simulator device 57', 'DIGITAL_DOOR', '863ac1d2333449d4c7c774b2fba3633e733b303feedade025de13b38e29b16d0'),
    (uuid_in('0d02fd08-c365-4a05-ac65-04b8475035eb'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003a'), 'Simulator device 58', 'DIGITAL_DOOR', 'af38960f145a5c19baf9d73e15e4bb5a035f581062a3465ea185e075f6b63a19'),
    (uuid_in('12c118d6-d86b-4f18-890c-26248a38fe06'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003b'), 'Simulator device 59', 'DIGITAL_DOOR', '926a2dbf701189611d9d145ae81b26af233480e4f93497cd423432cac7186c6d'),
    (uuid_in('0b76b426-29c4-45c9-b8b3-e57a29d00fde'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003c'), 'Simulator device 60', 'DIGITAL_DOOR', 'b272b16d3e6a9cbf12eeee37655ba990759fffb18da5a7fb1a7ab717258f7e39'),
    (uuid_in('fa63675a-66dc-4bd4-812f-fbb61a236855'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003d'), 'Simulator device 61', 'DIGITAL_DOOR', 'de429b0cf598f53c67aba5a68fc50140f8c2ff971bf402fa8ffb1dce553f03d9'),
    (uuid_in('fd31b79e-9e85-4663-9f0c-45c0f0b1f7b2'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003e'), 'Simulator device 62', 'DIGITAL_DOOR', '85445f3c3a7f3d57c097fafe62df6f01da13626aef0d1bdb9b86c56fcc5b1a88'),
    (uuid_in('2b73270e-588b-490b-9ef0-7b3d4f6befa2'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003f'), 'Simulator device 63', 'DIGITAL_DOOR', '7c4f021885b51f458287c90b811f3a5d281fb60598d3289db6dff9ac70ca9d1e'),
    (uuid_in('6f9fd007-463d-41f9-916a-28e83e883182'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360040'), 'Simulator device 64', 'DIGITAL_DOOR', 'fe0351421b8f720f64983cf712f6e624314254bed1e52f5fb28749cdd6ade2b4'),
    (uuid_in('6e577a0f-3a2e-4c6b-9d20-81643c366236'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360041'), 'Simulator device 65', 'DIGITAL_DOOR', '6b12fde58e3d6201e40b46ebeb675132f03a4181c118d722bfd729a570fe7c0b'),
    (uuid_in('245a8cc4-4146-4b5f-9370-57f5c59fbbcb'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360042'), 'Simulator device 66', 'DIGITAL_DOOR', '5bddb35b9d47e7627229f7336f713da8068d277de671dfe57839b773282ad093'),
    (uuid_in('4f893828-0ee2-49bf-9b27-2c557aec2afe'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360043'), 'Simulator device 67', 'DIGITAL_DOOR', 'bb2006c376e3ecdd075af46fa27255bac6b1e2e4d92b5348757141ab4dded8e7'),
    (uuid_in('36b78222-c412-48c9-8622-0919979fc563'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360044'), 'Simulator device 68', 'DIGITAL_DOOR', 'd3c28316e276108feee44e2c26aa7be6a0301398c51f73db2dd14e3e1688fcc8'),
    (uuid_in('84bba63b-d99e-45f3-bf19-eea4fb4a8703'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360045'), 'Simulator device 69', 'DIGITAL_DOOR', '9e673c640a10185278ac4bedd3bc1ff172ae83231b7b3f5404ded63ab242257d'),
    (uuid_in('792da8c7-8561-4a75-aaed-0cee1ac461f4'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360046'), 'Simulator device 70', 'DIGITAL_DOOR', '413282ea614dda42b01a0aad7dfcc2ec0ca270f9e5206647ec8be6457be92c04'),
    (uuid_in('65924fb9-a91f-407a-96aa-d9208e489eee'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36000e'), 'Entry phone 7', 'ENTRY_PHONE', '94a913262839191a4e45fb369fdee4efb0f9c23b9a1b8d6c3d8515fcaa56fbbd'),
    (uuid_in('291da1df-d25d-4dcd-a2c5-099553f67216'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360010'), 'Entry phone 8', 'ENTRY_PHONE', 'a4ebd87089a2f6dc8a3f28949c3c8b03cc2239784d9e7de7ad301e97ec37f026'),
    (uuid_in('f81aba5a-6d10-467f-9caa-42f01d141b48'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360012'), 'Entry phone 9', 'ENTRY_PHONE', '3ffb788567da89d6b06f91d974e7f569ee4a8eb934e266fc05c5eacbd84258bb'),
    (uuid_in('81b22af9-081e-46f5-a166-47be5e906f21'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360014'), 'Entry phone 10', 'ENTRY_PHONE', 'bb0d128a3a7348b0d82a15c5519e53c6d60e337857e841bbebc50c76d0161fd4'),
    (uuid_in('fc0c783e-29c2-4bee-8f64-7c34d4f98c88'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360016'), 'Entry phone 11', 'ENTRY_PHONE', '5e943e6907c3bc48e57e5e62682e0646282d178df5711b20e3f4d11538966b68'),
    (uuid_in('5ede8337-6c85-44ce-b057-5cf819328826'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360018'), 'Entry phone 12', 'ENTRY_PHONE', 'aa964dd143bffe76cd6e0520f72f48fa61170d7bfad0fdbec34b4a7a00206e0b'),
    (uuid_in('269c6304-190a-4bdc-81fa-28ba57da6cfc'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001a'), 'Entry phone 13', 'ENTRY_PHONE', 'f1050de7a5a55ed9487d77633934bc247f68b261feb39b93d201d9f231f1e76f'),
    (uuid_in('d5dd4cd1-a6d5-4409-a890-a13ae992260c'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001c'), 'Entry phone 14', 'ENTRY_PHONE', 'b0da1457e8d367ed9de2e126f2444769f47d8b08be0e090f927ba419683eb256'),
    (uuid_in('5ab0d370-827b-4bcd-b579-5bc44dd58bb9'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36001e'), 'Entry phone 15', 'ENTRY_PHONE', 'dc1e3b6ba2e129d1322255e63164c883dd2436f33f165d33b3dc40df287a411a'),
    (uuid_in('b9b3fa4e-4ce1-4cee-b917-8d11e6646141'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360020'), 'Entry phone 16', 'ENTRY_PHONE', '6d1fec14a36e6ae708471744039a52b782feb023515cf042894a777be3d97912'),
    (uuid_in('9faad852-3380-409b-b3a4-9db572c1a2db'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360022'), 'Entry phone 17', 'ENTRY_PHONE', 'fcf3a1d4d4b78db349cb18952de0b220cd51b0b92fa21b33cfa15ca9cee8ff75'),
    (uuid_in('90318a19-32ef-4e6b-baaf-4ad49cf34a76'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360024'), 'Entry phone 18', 'ENTRY_PHONE', '5e153b97fd668e174a3cafe43b0682e01e8162de374bbed0d5d5e34a21f02dea'),
    (uuid_in('fb25e518-31e2-4780-bac7-eca36aa16d57'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360026'), 'Entry phone 19', 'ENTRY_PHONE', '9afe2f5e5a7f94b573f0be9ecb763fa0cedd657abae37962207c98e14da9fde3'),
    (uuid_in('3f5993b4-9f2e-42b0-9653-0540280f48db'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360028'), 'Entry phone 20', 'ENTRY_PHONE', '380b7cbea0f8df1acda956f4c6cd233b0e485a07e78d76bc67020778ffb7aa07'),
    (uuid_in('da6c5dbf-62db-4635-8ae3-6663ca0dd7b1'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002a'), 'Entry phone 21', 'ENTRY_PHONE', '7ab164a3d0a9fa90f2c533108617b798ae7448db6e3b5b5e9658acce40aa8d0e'),
    (uuid_in('a3f79481-4fb9-4371-b3ac-86e7685a669a'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002c'), 'Entry phone 22', 'ENTRY_PHONE', '37c3bd467b1b9a3a4d0e63dd791f334a4340aaa9df529deeb6102b1c60aa9c1a'),
    (uuid_in('9005b6d1-fff2-4c5b-bb41-def8eb692c7e'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36002e'), 'Entry phone 23', 'ENTRY_PHONE', '1b10f3b169dd9229f20ee70aaf43df4cc2932ea0cae3c5bf9194e39525f49a14'),
    (uuid_in('2c490fd6-638d-4286-a6c8-53fdfcf73ff5'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360030'), 'Entry phone 24', 'ENTRY_PHONE', 'dd857d6d3d18095f49cabb3ec56929bbb922925afbd5ff3e397f9d61c33e3006'),
    (uuid_in('d66a5ed9-933a-48e5-80ca-7d5571436ad2'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360032'), 'Entry phone 25', 'ENTRY_PHONE', 'fdbc205d8d3a8f429b857329be83e61654f26a26f733f5c689bd99d391eb9955'),
    (uuid_in('f626dff6-1eed-4761-aa43-4bf12365cef0'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360034'), 'Entry phone 26', 'ENTRY_PHONE', '19b4ea34de81ace97c7457658fd83a955041d681aff471143332eadad993fad9'),
    (uuid_in('5fa1673d-8e17-4284-9a3e-b676228b8608'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360036'), 'Entry phone 27', 'ENTRY_PHONE', 'a5e1b22374f9a34db9c3b07a3f4c32b9f495e796ce943bc5b23ced3526e1e00f'),
    (uuid_in('205dafe3-60e5-4591-8d3a-0abe055b20b7'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e360038'), 'Entry phone 28', 'ENTRY_PHONE', '7ba066e2d1376b9d723da82ee2a06a38d59da3669d44ac3c35429efb8fb6f90a'),
    (uuid_in('ecda4f99-584c-4af7-bf84-0bd8d24fe3f1'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003a'), 'Entry phone 29', 'ENTRY_PHONE', '1c2aa23488e57b5af1d0a06919ed1c2c27793502fe13def5ac35840e2b8a04f4'),
    (uuid_in('e40ded1b-a485-47c0-a109-56b067bf0d09'), uuid_in('c06c72ee-56f1-4b6a-9a7a-18b58e36003c'), 'Entry phone 30', 'ENTRY_PHONE', '8d95c113ad7f6ea84706b57b1312f0de90a297d3390e07928130de92863df5cd');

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