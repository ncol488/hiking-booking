# CAR-HMS frontend

Angular app for CAR-HMS. See the root [README](../README.md) for how to run the whole system.

Requires Node 22 or 24 (`.nvmrc` pins 22).

```bash
npm ci
npm start        # http://localhost:4200, /api is proxied to http://localhost:8080
npm test
npm run build    # output in dist/frontend/browser
```
