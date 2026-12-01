# AI SMS Campaign Content Generator

A complete React + Spring Boot application for composing SMS campaigns and generating three AI-written variants.

## Features

- Professional responsive SMS campaign composer
- Strict 1600-character limit with live counter
- AI generation modal with campaign type, tone, length, and emoji controls
- Exactly three selectable generated variants
- Success toast and backend validation/error handling
- Gemini API integration isolated in the Spring Boot backend
- No authentication, database, or SMS sending

## Technology

- React 19, Vite, Tailwind CSS 4, Lucide React, Axios
- Java 21, Spring Boot 3.5, Maven, Spring Validation
- Google Gemini API (`generateContent`)

## Project Structure

```text
SMS/
├── frontend/
│   ├── src/components/
│   ├── src/services/campaignApi.js
│   ├── src/App.jsx
│   └── src/index.css
└── backend/
    └── src/main/java/com/aisms/campaign/
        ├── controller/
        ├── service/
        ├── dto/
        ├── config/
        └── exception/
```

## Prerequisites

- Node.js 20 or newer
- Java 21
- Maven 3.9+
- A Gemini API key from Google AI Studio

## Setup

### Frontend

```powershell
cd C:\Users\Lenovo\Desktop\SMS\frontend
Copy-Item .env.example .env.local
npm install
npm run dev
```

The frontend runs at http://localhost:5173.

### Backend

```powershell
cd C:\Users\Lenovo\Desktop\SMS\backend
Copy-Item .env.example .env
$env:GEMINI_API_KEY="your-gemini-api-key"
$env:GEMINI_MODEL="gemini-3.5-flash-lite"
$env:FRONTEND_URL="http://localhost:5173"
mvn spring-boot:run
```

The backend runs at http://localhost:8080.

Create a Gemini API key in [Google AI Studio](https://aistudio.google.com/app/apikey). Set it as `GEMINI_API_KEY` in the same PowerShell window used to start the backend. Spring Boot does not load `.env` files automatically; the PowerShell environment commands above make the value available to the backend process. The `.env.example` files document the variables. Never commit or share a real API key.

## API

### Generate campaign variants

`POST /api/campaigns/generate`

```json
{
  "prompt": "Generate a Black Friday promotional SMS offering 25% off interior painting services",
  "campaignType": "Promotional",
  "tone": "Persuasive",
  "strictLength": true,
  "includeEmojis": true
}
```

Response:

```json
{
  "variants": [
    {"id": 1, "content": "Example message one", "characterCount": 18},
    {"id": 2, "content": "Example message two", "characterCount": 18},
    {"id": 3, "content": "Example message three", "characterCount": 20}
  ]
}
```

## Tests and Builds

```powershell
cd C:\Users\Lenovo\Desktop\SMS\backend
mvn test
mvn clean package

cd C:\Users\Lenovo\Desktop\SMS\frontend
npm run build
```

## Troubleshooting

- **AI not configured:** set `GEMINI_API_KEY` and restart Spring Boot.
- **CORS error:** confirm `FRONTEND_URL=http://localhost:5173`.
- **Backend unavailable:** confirm the server is running on port 8080.
- **Unauthorized:** verify the Gemini API key and confirm Gemini API access is enabled for its Google project.
- **Rate limit/quota:** check Gemini API usage and limits for the Google project associated with the key. Wait and retry if the limit is temporary.

## Screenshots

Add application screenshots here.

## Demo Video

Add a demonstration video link here.
