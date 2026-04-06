# map-viewer front-end

This is the React and Vite client for the `map-viewer` example.

## What It Does

- renders a Leaflet-based map
- requests clustered markers from the backend as the viewport changes
- shows cluster counts for grouped markers
- shows extra fields such as `placeName` for singleton markers

## Development

Install dependencies:

```bash
npm install
```

Run the development server:

```bash
npm run dev
```

The Vite dev server proxies `/api` requests to `http://localhost:8080`, so the backend should be running locally.

## Other Commands

```bash
npm run build
npm run lint
npm run preview
```
