# Mise companion project page

This is an **optional** static project page for the PICO Space Program entry. It is not the native PICO app, and it is not required by the hackathon. The native app is the Android APK in `dist/` and the PICO Spatial SDK project in `app/`.

## Files

- `index.html` — the page.
- `style.css` — dark editorial styling matching the app palette.
- `script.js` — resolves the configured GitHub/release/video/document links; hides the demo button when no video URL is configured.
- `config.js` — **edit this before deploying**:
  - `repo`: your public GitHub repository URL
  - `release`: your public GitHub Release URL containing `Mise-1.0.0.apk`
  - `video`: your public YouTube URL (leave blank to hide the demo button)
- `assets/` — web-optimized screenshots and the architecture diagram. The canonical full-resolution captures are in `../docs/screenshots/`.

## Preview locally

```bash
cd site
python3 -m http.server 8080
# open http://127.0.0.1:8080/
```

## Render / Docker

From the repository root:

```bash
docker build -t mise-site .
docker run --rm -p 8080:8080 -e PORT=8080 mise-site
```

Then open `http://127.0.0.1:8080/`. On Render, create a Web Service from the repository and use the root `Dockerfile`; the container reads `$PORT` and binds `0.0.0.0`.

No accounts, keys or API calls are needed. Do not add analytics or third-party trackers without reviewing PICO's rules and your own privacy commitments. The page deliberately makes no network requests and uses only self-hosted assets and system fonts.
