// server.mjs
import { createServer } from 'node:http';

const backendUrl = "http://localhost:8080";

const deviceTypes = {
    digitalDoor: {
        createState: () => ({ batteryLevel: 50, locked: true, doorOpen: false, isOnline: true, readAt: new Date().toISOString() }),
        update: (state) => {
            const batteryLevel = Math.max(0, state.batteryLevel - 1);
            const doorOpen = Math.random() < 0.1 ? !state.doorOpen : state.doorOpen;
            const randomIsLocked = Math.random() < 0.1 ? !state.locked : state.locked;
            const locked = doorOpen ? false : randomIsLocked;
            const isOnline = Math.random() < 0.05 ? !state.isOnline : state.isOnline;
            return { batteryLevel, locked, doorOpen, isOnline, readAt: new Date().toISOString() };
        },
    },
    entryPhone: {
        createState: () => ({ batteryLevel: 50, signalStrength: 90, status: "IDLE", isOnline: true, readAt: new Date().toISOString() }),
        update: (state) => {
            const batteryLevel = Math.max(0, state.batteryLevel - 1);
            const signalStrength = Math.max(0, Math.min(100, state.signalStrength + (Math.random() * 10 - 5)));
            const statusOptions = ["IDLE", "RINGING", "IN_CALL"];
            const status = statusOptions[Math.floor(Math.random() * statusOptions.length)];
            const isOnline = Math.random() < 0.05 ? !state.isOnline : state.isOnline;
            return { batteryLevel, signalStrength: Math.round(signalStrength), status, isOnline, readAt: new Date().toISOString() };
        },
    },
};

const deviceConfigs = [
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a111', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_001' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a222', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_002' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a113', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_003' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a114', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_004' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a223', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_005' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a224', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_006' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a225', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_007' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a226', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_008' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a227', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_009' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a228', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_010' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a229', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_011' },
    { id: 'd06c72ee-56f1-4b6a-9a7a-18b58e36a230', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_012' },
    { id: '357aaa0c-47d1-4802-bbe1-7f08d7467799', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_013' },
    { id: '63015fd1-b4f1-4c6f-a93b-33b3f5f4db2d', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_014' },
    { id: '16562e00-21cf-44d0-8eca-f6b1a6cf9528', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_015' },
    { id: 'ca9fcaa7-f8ee-4c48-8208-c25e9663b230', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_016' },
    { id: '739a8eec-3e1b-4ff9-8e6c-3e424dbf725d', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_017' },
    { id: '5202135a-3f51-4be0-a96e-33438df0a384', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_018' },
    { id: '3544c23d-60bc-4698-bc36-2065f9da9330', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_019' },
    { id: '8bd24b2e-4f23-4f25-beb2-6e2385612bfd', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_020' },
    { id: 'e8673de1-e86b-42d6-8520-3930f07a1414', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_021' },
    { id: '864d6736-a3c6-41f0-bd55-b094b4d13ddf', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_022' },
    { id: 'cc91183a-5103-4fb3-8d61-6b723dea7b67', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_023' },
    { id: '26c808bb-71ab-4579-9111-6841209ed128', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_024' },
    { id: '258a5c32-b5b5-41b2-95dd-0c8b449b01d1', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_025' },
    { id: '05ab1d8a-4e72-48eb-9aa0-bec093bb5033', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_026' },
    { id: '73491718-c641-4711-abe6-648b950f7b52', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_027' },
    { id: 'cdbab03e-3426-4a8b-a0ba-389e7f235924', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_028' },
    { id: '7d072dd5-b30c-4263-83ca-12c986f53068', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_029' },
    { id: 'a969bba0-711f-47e1-98d1-e6ffb1aea9da', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_030' },
    { id: 'cb7ebd94-f5c7-4a62-a69f-75b9287058ac', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_031' },
    { id: '432d437d-e254-4088-8d5d-93f76d53def2', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_032' },
    { id: '0f99b626-9b2b-4f50-8a44-feb3a41635cb', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_033' },
    { id: 'bee808c5-7a58-42da-b4cb-8a06a68d8e1e', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_034' },
    { id: '71d56c04-3c43-4ea5-92a1-0d56a0f5d360', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_035' },
    { id: 'c9d1e41d-3743-44b1-8f87-ad94c45c5aa8', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_036' },
    { id: '72d179e0-4537-4eab-b309-f092848388f6', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_037' },
    { id: 'dd9daa43-1c79-46b4-a7c9-8296acef9158', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_038' },
    { id: '1fcec907-1c57-4c73-8d6c-ca26410881a7', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_039' },
    { id: '7a50b57f-6d3e-4dc4-baca-dbbf5320f462', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_040' },
    { id: '6688e966-0f23-4eab-8d56-4e0162cdc882', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_041' },
    { id: 'da92cce6-56bc-4b72-9f0c-75bc3d8bce67', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_042' },
    { id: 'b9e15dce-42a3-49db-b507-3d00d6d420e9', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_043' },
    { id: '57699aa5-44bc-4652-9c12-7197a1346219', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_044' },
    { id: 'ab808f05-f2bd-4f4b-b14b-09aa2eba5e30', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_045' },
    { id: 'eaa4c001-8e9c-4d0f-a728-7f1087b16eee', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_046' },
    { id: 'b2066c3d-8dc1-4d77-8915-51cbdaccf9af', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_047' },
    { id: '68908ff4-f1ab-4eb2-be65-30ad2cdfe159', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_048' },
    { id: '2ef37ea8-2d5b-45d3-9ea0-0bb08ce15900', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_049' },
    { id: 'f893a71c-7df8-40ae-9df9-03012bb41266', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_050' },
    { id: '2c6c4112-26b5-426d-ae80-bfb11c8eeaae', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_051' },
    { id: 'fb5fc2f8-8846-451c-bf7a-54a24d115ba1', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_052' },
    { id: '5cbb6507-d029-4532-92fb-4bd4fe5c6882', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_053' },
    { id: '8ec7808f-2bce-4d52-b366-c7ffcf574241', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_054' },
    { id: '1718e6d3-9bdb-4142-9370-a2de51dd626f', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_055' },
    { id: '0ec9ead4-d4b3-43c3-be67-7ae11d5e716a', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_056' },
    { id: '82a8435a-35d8-4bab-adb9-b144b3fbd853', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_057' },
    { id: '1b57866f-fcbc-4be1-9fb8-93df430115e2', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_058' },
    { id: '92f4301a-c4cf-41cb-9c34-3800f7df229f', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_059' },
    { id: '1bad01df-480b-4522-9a9b-dc83ef984d9f', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_060' },
    { id: '04ab0ac0-9e01-4bab-9eaf-a55496b75b49', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_061' },
    { id: '5d3493e7-e798-4fe7-aea4-6a24ab48b851', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_062' },
    { id: 'b224ac9b-8b63-4df8-9e9f-716bad01ffca', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_063' },
    { id: '0d02fd08-c365-4a05-ac65-04b8475035eb', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_064' },
    { id: '12c118d6-d86b-4f18-890c-26248a38fe06', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_065' },
    { id: '0b76b426-29c4-45c9-b8b3-e57a29d00fde', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_066' },
    { id: 'fa63675a-66dc-4bd4-812f-fbb61a236855', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_067' },
    { id: 'fd31b79e-9e85-4663-9f0c-45c0f0b1f7b2', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_068' },
    { id: '2b73270e-588b-490b-9ef0-7b3d4f6befa2', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_069' },
    { id: '6f9fd007-463d-41f9-916a-28e83e883182', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_070' },
    { id: '6e577a0f-3a2e-4c6b-9d20-81643c366236', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_071' },
    { id: '245a8cc4-4146-4b5f-9370-57f5c59fbbcb', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_072' },
    { id: '4f893828-0ee2-49bf-9b27-2c557aec2afe', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_073' },
    { id: '36b78222-c412-48c9-8622-0919979fc563', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_074' },
    { id: '84bba63b-d99e-45f3-bf19-eea4fb4a8703', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_075' },
    { id: '792da8c7-8561-4a75-aaed-0cee1ac461f4', type: 'digitalDoor', intervalMs: 2000, tokenEnv: 'TOKEN_076' },
    { id: '65924fb9-a91f-407a-96aa-d9208e489eee', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_077' },
    { id: '291da1df-d25d-4dcd-a2c5-099553f67216', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_078' },
    { id: 'f81aba5a-6d10-467f-9caa-42f01d141b48', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_079' },
    { id: '81b22af9-081e-46f5-a166-47be5e906f21', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_080' },
    { id: 'fc0c783e-29c2-4bee-8f64-7c34d4f98c88', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_081' },
    { id: '5ede8337-6c85-44ce-b057-5cf819328826', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_082' },
    { id: '269c6304-190a-4bdc-81fa-28ba57da6cfc', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_083' },
    { id: 'd5dd4cd1-a6d5-4409-a890-a13ae992260c', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_084' },
    { id: '5ab0d370-827b-4bcd-b579-5bc44dd58bb9', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_085' },
    { id: 'b9b3fa4e-4ce1-4cee-b917-8d11e6646141', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_086' },
    { id: '9faad852-3380-409b-b3a4-9db572c1a2db', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_087' },
    { id: '90318a19-32ef-4e6b-baaf-4ad49cf34a76', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_088' },
    { id: 'fb25e518-31e2-4780-bac7-eca36aa16d57', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_089' },
    { id: '3f5993b4-9f2e-42b0-9653-0540280f48db', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_090' },
    { id: 'da6c5dbf-62db-4635-8ae3-6663ca0dd7b1', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_091' },
    { id: 'a3f79481-4fb9-4371-b3ac-86e7685a669a', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_092' },
    { id: '9005b6d1-fff2-4c5b-bb41-def8eb692c7e', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_093' },
    { id: '2c490fd6-638d-4286-a6c8-53fdfcf73ff5', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_094' },
    { id: 'd66a5ed9-933a-48e5-80ca-7d5571436ad2', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_095' },
    { id: 'f626dff6-1eed-4761-aa43-4bf12365cef0', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_096' },
    { id: '5fa1673d-8e17-4284-9a3e-b676228b8608', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_097' },
    { id: '205dafe3-60e5-4591-8d3a-0abe055b20b7', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_098' },
    { id: 'ecda4f99-584c-4af7-bf84-0bd8d24fe3f1', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_099' },
    { id: 'e40ded1b-a485-47c0-a109-56b067bf0d09', type: 'entryPhone', intervalMs: 2000, tokenEnv: 'TOKEN_100' },
].map((config) => ({
    ...config,
    token: process.env[config.tokenEnv],
})).filter((config) => {
    if (config.token && !/^[A-Za-z0-9_-]{43}$/.test(config.token)) {
        throw new Error(`Invalid credential format for device ${config.id}`);
    }
    return Boolean(config.token);
});

if (deviceConfigs.length === 0) {
    throw new Error("Set at least one TOKEN_### environment variable");
}

function createDevice(config) {
    const definition = deviceTypes[config.type];
    if (!definition) {
        throw new Error(`Ukendt device type: ${config.type}`);
    }
    return { ...config, state: definition.createState(), sending: false };
}

async function tick(device) {
    if (device.sending) return;
    device.sending = true;
    device.state = deviceTypes[device.type].update(device.state);

    try {
        const response = await fetch(`${backendUrl}/statuses/new`, {
            method: "POST",
            headers: {
                "Content-Type": "application/json",
                "Authorization": `Bearer ${device.token}`,
            },
            body: JSON.stringify(device.state),
        });
        if (!response.ok) {
            console.error(`Backend svarede med HTTP ${response.status} for ${device.id}`);
        }
    } catch (error) {
        console.error(`Kunne ikke sende status for ${device.id}:`, error.message);
    } finally {
        device.sending = false;
    }
}

const devices = deviceConfigs.map(createDevice);
for (const device of devices) {
    setInterval(() => tick(device), device.intervalMs);
}

const server = createServer((req, res) => {
    res.writeHead(200, { 'Content-Type': 'text/plain' });
    res.end('Simulator server kører\n');
});

const simulatorPort = 3000;
server.listen(simulatorPort, '127.0.0.1', () => {
    console.log(`Listening on 127.0.0.1:${server.address().port}`);
});
