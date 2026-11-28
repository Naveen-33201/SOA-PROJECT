# MedFlow

MedFlow is the React + Vite frontend for the PS007 pharmaceutical supply-chain platform. It uses JavaScript/JSX, Bootstrap 5, React Router, Axios, and Lucide icons.

## Run locally

```sh
npm install
npm run dev
```

Start the API Gateway and its backend services on port `8090` before using data-backed pages. During Vite development, `/users`, `/auth`, `/medicines`, and `/orders` are proxied to `http://localhost:8090`; calls still reach the API Gateway and never call a microservice directly.

To use a different gateway URL, set `VITE_API_BASE_URL`. In a production build the default gateway URL is `http://localhost:8090`. If the deployed frontend and gateway use different origins, the gateway must allow the frontend origin through CORS.

## Available pages

- Home and medicine catalogue
- Customer registration and login
- Customer dashboard and order history
- Pharmacy inventory management and order review

Authentication uses the backend login response and `/users/me` profile endpoint. The token is held in `sessionStorage` for the current browser session.

## Quality checks

```sh
npm run lint
npm run build
```
