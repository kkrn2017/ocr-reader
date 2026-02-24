# ocr-reader
OCR reading with Java Service

## OcrController

REST controller that handles image uploads for OCR processing and retrieval of saved results.

**Base path:** `/api/ocr`

### Endpoints

#### Upload Image

```
POST /api/ocr/upload
```

Accepts an image file via multipart form data, extracts text using Tesseract OCR, saves the result to the database, and returns it.

**Request:**
- Content-Type: `multipart/form-data`
- Form field: `file` (required) — the image file to process

**Example:**
```bash
curl -X POST -F "file=@/path/to/image.png" http://localhost:8080/api/ocr/upload
```

**Response (201 Created):**
```json
{
  "id": 1,
  "fileName": "image.png",
  "extractedText": "Text extracted from the image",
  "createdAt": "2026-02-23T10:15:30"
}
```

**Error responses:**

| Status | Condition |
|--------|-----------|
| 400 Bad Request | File is empty or not an image content type |
| 413 Payload Too Large | File exceeds the 10MB upload limit |

```json
{
  "error": "File must be an image (received: text/plain)",
  "timestamp": "2026-02-23T10:15:30"
}
```

---

#### Get All Results

```
GET /api/ocr/results
```

Returns all saved OCR results.

**Example:**
```bash
curl http://localhost:8080/api/ocr/results
```

**Response (200 OK):**
```json
[
  {
    "id": 1,
    "fileName": "image.png",
    "extractedText": "Text extracted from the image",
    "createdAt": "2026-02-23T10:15:30"
  }
]
```

---

#### Get Result by ID

```
GET /api/ocr/results/{id}
```

Returns a single OCR result by its ID.

**Path parameter:**
- `id` (Long) — the OCR result ID

**Example:**
```bash
curl http://localhost:8080/api/ocr/results/1
```

**Response (200 OK):**
```json
{
  "id": 1,
  "fileName": "image.png",
  "extractedText": "Text extracted from the image",
  "createdAt": "2026-02-23T10:15:30"
}
```

**Error response:**

| Status | Condition |
|--------|-----------|
| 404 Not Found | No result exists with the given ID |

### Response DTO

All endpoints return `OcrResultResponse` objects:

| Field | Type | Description |
|-------|------|-------------|
| `id` | Long | Auto-generated ID |
| `fileName` | String | Original uploaded file name |
| `extractedText` | String | Text extracted by Tesseract OCR |
| `createdAt` | LocalDateTime | Timestamp when the result was created |
