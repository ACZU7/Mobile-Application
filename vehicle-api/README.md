# Real DVLA vehicle lookup

The Android CAZ screen supports real vehicle details through this small Node 22+ server. It calls DVLA Vehicle Enquiry Service (VES). It does not return an official Clean Air Zone charge decision. DVLA may omit Euro status and does not provide a model in its documented VES response; missing information stays unknown.

## Required access

Apply for your own key at https://register-for-ves.driver-vehicle-licensing.api.gov.uk/ . API documentation: https://developer-portal.driver-vehicle-licensing.api.gov.uk/apis/vehicle-enquiry-service/vehicle-enquiry-service-description.html . Omar configured a private local development key on 9 December 2026. Credentials and local configuration are excluded from the submitted project; a fresh checkout needs its own configuration below.

Keep `DVLA_API_KEY` on the server, never in Android source, Gradle properties or the APK. Set a separate `VEHICLE_API_TOKEN` (at least 24 random characters) for the pilot client. This shared pilot token is not a substitute for user authentication in a public deployment. The server listens only on localhost, limits requests and forwards only selected vehicle fields. It does not log registrations or responses.

## Local Android test after obtaining a key

Set these environment variables privately in the terminal running the server, then run `node vehicle-api/server.mjs`:

```text
DVLA_API_KEY=<your approved DVLA key>
VEHICLE_API_TOKEN=<a separate random pilot client token>
```

Add these entries to the ignored root `local.properties`:

```properties
vehicle.api.url=http://127.0.0.1:8787/api/vehicles
vehicle.api.token=<the same pilot client token>
```

Connect a device/emulator, run `adb reverse tcp:8787 tcp:8787`, and rebuild/install the debug app. Local HTTP is allowed only for loopback/emulator hosts in the debug manifest. Release deployments require HTTPS and a hosted backend; none has been deployed. Never put the DVLA key in either property. Without configuration the app displays an explicit unavailable message and offers the official checker, rather than returning fictional vehicle details.

## Validation

`node --test vehicle-api/server.test.mjs` exercises authentication, input normalization, invalid requests, provider field filtering and missing credentials using mocked DVLA responses. Android unit tests cover real-detail presentation state, missing configuration and input validation. Live DVLA calls still require your key and a device check.
