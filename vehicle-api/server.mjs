import http from 'node:http';
import { timingSafeEqual } from 'node:crypto';
import { pathToFileURL } from 'node:url';

// DVLA credentials stay on this server; never ship them inside the Android APK.
export function createVehicleServer({ apiKey, token, fetchImpl = fetch }) {
  if (!apiKey || !token || token.length < 24) throw new Error('Set DVLA_API_KEY and a VEHICLE_API_TOKEN of at least 24 characters');
  let active = 0;
  let windowStart = Date.now();
  let requests = 0;
  return http.createServer(async (req, res) => {
    const send = (status, data) => {
      res.writeHead(status, { 'Content-Type': 'application/json', 'Cache-Control': 'no-store' });
      res.end(JSON.stringify(data));
    };
    if (req.method !== 'POST' || req.url !== '/api/vehicles') return send(404, { error: 'not_found' });
    const supplied = Buffer.from(req.headers.authorization ?? '');
    const expected = Buffer.from(`Bearer ${token}`);
    if (supplied.length !== expected.length || !timingSafeEqual(supplied, expected)) return send(401, { error: 'unauthorized' });
    if (Date.now() - windowStart > 60_000) { requests = 0; windowStart = Date.now(); }
    if (++requests > 30 || active >= 4) return send(429, { error: 'rate_limited' });
    active++;
    try {
      let body = '';
      for await (const chunk of req) {
        body += chunk;
        if (Buffer.byteLength(body) > 1024) return send(413, { error: 'too_large' });
      }
      let input;
      try { input = JSON.parse(body); } catch { return send(400, { error: 'invalid_request' }); }
      const plate = typeof input.registrationNumber === 'string' ? input.registrationNumber.replace(/\s/g, '').toUpperCase() : '';
      if (!/^[A-Z0-9]{2,7}$/.test(plate) || !/[0-9]/.test(plate)) return send(400, { error: 'invalid_registration' });
      const upstream = await fetchImpl('https://driver-vehicle-licensing.api.gov.uk/vehicle-enquiry/v1/vehicles', {
        method: 'POST',
        headers: { 'x-api-key': apiKey, 'Content-Type': 'application/json', Accept: 'application/json' },
        body: JSON.stringify({ registrationNumber: plate }),
        signal: AbortSignal.timeout(15_000),
        redirect: 'error'
      });
      if (!upstream.ok) return send([400, 404, 429].includes(upstream.status) ? upstream.status : 503, { error: 'lookup_failed' });
      const data = await upstream.json();
      if (data.registrationNumber?.replace(/\s/g, '').toUpperCase() !== plate) return send(502, { error: 'invalid_provider_response' });
      const result = {};
      for (const field of ['registrationNumber', 'make', 'colour', 'fuelType', 'euroStatus', 'yearOfManufacture', 'taxStatus', 'motStatus', 'co2Emissions']) {
        if (typeof data[field] === 'string' || typeof data[field] === 'number') result[field] = data[field];
      }
      return send(200, result);
    } catch { return send(503, { error: 'unavailable' }); }
    finally { active--; }
  });
}

if (process.argv[1] && import.meta.url === pathToFileURL(process.argv[1]).href) {
  const server = createVehicleServer({ apiKey: process.env.DVLA_API_KEY, token: process.env.VEHICLE_API_TOKEN });
  server.requestTimeout = 20_000;
  server.listen(Number(process.env.PORT ?? 8787), '127.0.0.1', () => console.log('Vehicle API listening on 127.0.0.1'));
}
