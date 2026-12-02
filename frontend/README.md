# Listing search UI

The UI requires Node.js 18 or newer.

To run it locally, start the Spring Boot application from the repository root, then run:

```shell
cd frontend
npm install
npm run dev
```

Open the Vite URL shown in the terminal. Requests to `/api` are proxied to the Spring Boot app on port 8080.

To build the UI for Spring Boot, run `npm run build` from this directory. The generated static files are written to `src/main/resources/static`, so the built UI is served from the application root.
