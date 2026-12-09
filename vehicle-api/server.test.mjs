import { test } from 'node:test';
import assert from 'node:assert/strict';
import { createVehicleServer } from './server.mjs';

const token = 'test-client-token-at-least-24-characters';
test('proxy authenticates, normalises registration, protects credentials and preserves missing fields', async () => {
  let calls = 0;
  const server = createVehicleServer({ apiKey: 'server-only-secret', token, fetchImpl: async (url, options) => {
    calls++;
    assert.equal(url, 'https://driver-vehicle-licensing.api.gov.uk/vehicle-enquiry/v1/vehicles');
    assert.equal(options.headers['x-api-key'], 'server-only-secret');
    assert.deepEqual(JSON.parse(options.body), { registrationNumber: 'AB12CDE' });
    return new Response(JSON.stringify({ registrationNumber: 'AB12CDE', make: 'TEST', fuelType: 'PETROL', privateField: 'excluded' }));
  }});
  await new Promise(resolve => server.listen(0, '127.0.0.1', resolve));
  try {
    const url = `http://127.0.0.1:${server.address().port}/api/vehicles`;
    const request = (body, auth = token) => fetch(url, { method: 'POST', headers: { Authorization: `Bearer ${auth}` }, body: JSON.stringify(body) });
    assert.equal((await request({ registrationNumber: 'AB12CDE' }, 'wrong')).status, 401);
    assert.equal((await request({ registrationNumber: '../../' })).status, 400);
    const response = await request({ registrationNumber: 'ab12 cde' });
    assert.deepEqual(await response.json(), { registrationNumber: 'AB12CDE', make: 'TEST', fuelType: 'PETROL' });
    assert.equal(calls, 1);
  } finally { await new Promise(resolve => server.close(resolve)); }
});

test('missing credentials fail before starting', () => {
  assert.throws(() => createVehicleServer({ apiKey: '', token }));
});
