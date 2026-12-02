# Student Management - Frontend

Plain HTML, CSS and JavaScript. No build step.

## Run

1. Start the Spring Boot backend (http://localhost:8080).
2. Serve this folder on port **5500** (the backend's CORS list allows http://localhost:5500 and http://localhost:5173):

   - VS Code: right-click `index.html` > "Open with Live Server" (set port 5500), or
   - `python3 -m http.server 5500`, or
   - `npx serve -l 5500 .`

3. Open **http://localhost:5500** (use `localhost`, not `127.0.0.1`).
4. Sign in with `admin@college.edu` / `admin123`, or create a student account.

## Backend URL

Edit `js/config.js` if the API is not at `http://localhost:8080/api/v1`.

## Using Vite (port 5173) instead

Copy `css/`, `js/` and `index.html` into a Vite project's `public/` folder (or serve them as-is); nothing else changes.
