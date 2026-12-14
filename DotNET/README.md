# DotNET pdfRest API Samples

This folder contains .NET 8 C# samples for the pdfRest API. It is a single console project that dispatches to many scenario‑focused samples:

- Endpoint Examples/JSON Payload: upload a file, then call an endpoint with JSON.
- Endpoint Examples/Multipart Payload: send files + parameters via multipart/form‑data.
- Complex Flow Examples: multi‑step workflows across multiple endpoints.

All samples are callable from a single dispatcher (`Program.cs`) using `dotnet run -- <command> [args]`.

## Requirements

- .NET 8 SDK installed (`dotnet --version` should print 8.x)

## Setup

1. From this folder, copy the environment template and set your key:

   ```bash
   cp .env.example .env
   # then edit .env and set your API key
   # PDFREST_API_KEY=your_api_key_here
   ```

2. Optional: set a regional API base (EU/GDPR). Add to `.env` if you want calls to remain in the EU:

   ```
   PDFREST_URL=https://eu-api.pdfrest.com
   ```

   For details see https://pdfrest.com/pricing#how-do-eu-gdpr-api-calls-work

Notes
- This project loads `.env` via `DotNetEnv.Env.Load()` and reads settings from environment variables at runtime.
- Never commit your real API key. Only `.env.example` is versioned.

## Build

Run from this folder:

```bash
dotnet build
```

## Run: General Pattern

The dispatcher prints a help summary. To see it:

```bash
dotnet run --
```

Run any sample via:

```bash
dotnet run -- <command> [args]
```

Examples:

- Convert to Markdown (JSON two‑step):
  ```bash
  dotnet run -- markdown-json /path/to/input.pdf
  ```
- Convert to PDF (multipart):
  ```bash
  dotnet run -- pdf-multipart /path/to/input.html
  ```
- Export form data (JSON two‑step):
  ```bash
  dotnet run -- exported-form-data /path/to/input.pdf
  ```
- Merge different file types (complex flow):
  ```bash
  dotnet run -- merge-different-file-types image.png slides.pptx
  ```

## Useful Commands (sampler)

JSON two‑step (upload → JSON):
- `markdown-json <pdf>`
- `rasterized-pdf <pdf>`
- `extracted-text <pdf>`
- `extracted-images <pdf>`
- `pdf-info <pdf>`
- `exported-form-data <pdf>`

Multipart (single call with files/params):
- `pdf-multipart <file>`
- `png-multipart|jpg-multipart|gif-multipart|bmp-multipart|tif-multipart <file>`
- `word-multipart|excel-multipart|powerpoint-multipart <file>`
- `merged-pdf-multipart <file1> <file2>`
- `upload-multipart <file>` / `get-resource-multipart <id> [out]`

Complex flows (multi‑step):
- `merge-different-file-types <image> <ppt>`
- `ocr-with-extract-text <pdf>`
- `pdfa-3b-with-attachment <pdf> <xml>`
- `preserve-word-document <officeFile>`
- `protected-watermark <pdf>`
- `redact-preview-and-finalize <pdf>`

The dispatcher prints a complete list with arguments and brief descriptions.

## Handy Runner Scripts

Quick sanity runners are provided under `scripts/`:

- JSON endpoints: `scripts/run_json_samples.sh /path/to/input_dir`
- Multipart endpoints: `scripts/run_multipart_samples.sh /path/to/input_dir`
- Complex flows: `scripts/run_complex_flow.sh /path/to/input_dir`

Each script builds the project once, discovers suitable inputs inside the directory you provide, and runs a curated set of commands, reporting PASS/FAIL/SKIP.

## Output & Verification

- Most endpoints return JSON. The samples print the response body for inspection.
- Some flows produce downloadable files; use `upload*`/`get-resource*` or JSON resource IDs to retrieve binary outputs when needed.
- For binary verification, write bytes to disk and open the file (e.g., PDFs/images) in your preferred viewer.

## Optional deletion toggle

- Some samples include an optional delete step to remove uploaded/generated files from pdfRest servers. This is controlled by a local `var deleteSensitiveFiles = false;` variable near the top of the file. Set it to `true` to enable deletion; it is off by default.

## Project Structure & Build Notes

- Single .NET 8 console app; `Program.cs` dispatches to all samples.
- Source is organized in scenario folders; each sample is a static class with `Execute(string[] args)`.
- The project uses default compile globs and loads `.env` automatically.
- If you add new samples, follow the header + wrapper pattern already present and register the command in `Program.cs`.

## Region/GDPR

Set `PDFREST_URL=https://eu-api.pdfrest.com` to keep processing in the EU region. By default, the base URL is `https://api.pdfrest.com`.

## Support

- API docs and endpoint details: https://pdfrest.com/docs
- Solutions guides: https://pdfrest.com/solutions

## Tutorials

Find explanations of API requests, code breakdowns, and workflow examples.

- [Add attachments to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-attachments-to-pdf-files/)
- [Add images to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-images-to-pdf-files-in-net-with-c/)
- [Add tables to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-tables-to-pdf-files-in-net-with-c/)
- [Add text to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-text-to-pdf-files-in-net-with-c/)
- [Add vector lines and rectangles to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-vector-lines-and-rectangles-to-pdf-files-in-net-with-c/)
- [Apply TDM reservations to PDF](https://pdfrest.com/learning/tutorials/how-to-apply-tdm-reservations-to-pdf-in-net-with-c/)
- [Change a PDF password](https://pdfrest.com/learning/tutorials/how-to-change-pdf-password-in-net-with-c/)
- [Check PDF properties and metadata](https://pdfrest.com/learning/tutorials/how-to-check-pdf-conditions-and-metadata-in-net-with-c/)
- [Compress PDFs](https://pdfrest.com/learning/tutorials/how-to-compress-pdf-files-in-net-with-c/)
- [Convert BMP to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-bmp-to-pdf-in-net-with-c/)
- [Convert CSV to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-csv-to-pdf-in-net-with-c/)
- [Convert email to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-email-to-pdf-in-net-with-c/)
- [Convert Excel to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-microsoft-excel-to-pdf-in-net-with-c/)
- [Convert HTML to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-html-to-pdf-in-net-with-c/)
- [Convert JPG to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-jpg-to-pdf-in-net-with-c/)
- [Convert JSON to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-json-to-pdf-in-net-with-c/)
- [Convert Markdown to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-markdown-to-pdf-in-net-with-c/)
- [Convert PDF color profiles](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-colors-in-net-with-c/)
- [Convert PDF files from RGB to CMYK](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-files-from-rgb-to-cmyk-in-net-with-c/)
- [Convert PDF to BMP](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-bmp-in-net-with-c/)
- [Convert PDF to Excel](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-excel-with-in-net-with-c/)
- [Convert PDF to JPG](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-jpg-in-net-with-c/)
- [Convert PDF to Markdown](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-markdown-in-net-with-c/)
- [Convert PDF to PDF/A](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-pdf-a-in-net-with-c/)
- [Convert PDF to PDF/X](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-pdfx-with-net-c/)
- [Convert PDF to PNG](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-png-in-net-with-c/)
- [Convert PDF to PostScript](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-postscript-in-net-with-c/)
- [Convert PDF to PowerPoint](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-powerpoint-in-net-with-c/)
- [Convert PDF to TIFF](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-tiff-in-net-with-c/)
- [Convert PDF to Word](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-word-in-net-with-c/)
- [Convert PDFs to grayscale](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-files-from-color-to-black-and-white-grayscale-in-net-with-c/)
- [Convert plain text to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-plain-text-to-pdf-in-net-with-c/)
- [Convert PNG to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-png-to-pdf-in-net-with-c/)
- [Convert PostScript to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-postscript-to-pdf-in-net-with-c/)
- [Convert PowerPoint to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-microsoft-powerpoint-to-pdf-in-net-with-c/)
- [Convert TIFF to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-tiff-to-pdf-in-net-with-c/)
- [Convert Word to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-microsoft-word-to-pdf-in-net-with-c/)
- [Convert XFA forms to AcroForms](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-forms-from-xfa-to-acroforms-in-net-with-c/)
- [Convert XML to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-xml-to-pdf-in-net-with-c/)
- [Create a blank PDF](https://pdfrest.com/learning/tutorials/how-to-create-a-blank-pdf-in-net-with-c/)
- [Create a ZUGFeRD PDF](https://pdfrest.com/learning/tutorials/how-to-create-a-zugferd-pdf-in-net-with-c/)
- [Crop PDF](https://pdfrest.com/learning/tutorials/how-to-crop-pdf-in-net-with-c/)
- [Delete files from pdfRest](https://pdfrest.com/learning/tutorials/how-to-delete-files-on-demand-in-net-with-c/)
- [Delete pages from PDF files](https://pdfrest.com/learning/tutorials/how-to-delete-pages-from-pdf-files-in-net-with-c/)
- [Digitally sign PDFs](https://pdfrest.com/learning/tutorials/how-to-digitally-sign-pdf-files-in-net-with-c-code/)
- [Encrypt PDFs](https://pdfrest.com/learning/tutorials/how-to-encrypt-pdf-files-in-net-with-c/)
- [Export PDF form data](https://pdfrest.com/learning/tutorials/how-to-export-pdf-form-data-with-dot-net-c-sharp/)
- [Extract images from PDF files](https://pdfrest.com/learning/tutorials/how-to-extract-images-from-pdf-files-in-net-with-c/)
- [Extract pages from PDF files](https://pdfrest.com/learning/tutorials/how-to-extract-pages-from-pdf-files-in-net-with-c/)
- [Extract text from PDFs](https://pdfrest.com/learning/tutorials/how-to-extract-pdf-text-with-dot-net-c-sharp/)
- [Find exact text or patterns in PDFs](https://pdfrest.com/learning/tutorials/how-to-search-for-text-in-pdfs-in-net-with-c/)
- [Find PDF text by meaning with AI Search](https://pdfrest.com/learning/tutorials/how-to-search-pdf-text-by-meaning-in-net-with-c/)
- [Flatten annotations in PDF files](https://pdfrest.com/learning/tutorials/how-to-flatten-annotations-in-pdf-files-in-net-with-c/)
- [Flatten PDF forms](https://pdfrest.com/learning/tutorials/how-to-flatten-pdf-forms-in-net-with-c/)
- [Flatten PDF layers](https://pdfrest.com/learning/tutorials/how-to-flatten-layers-in-pdf-files-in-net-with-c/)
- [Flatten PDF transparencies](https://pdfrest.com/learning/tutorials/how-to-flatten-pdf-transparencies-in-net-with-c/)
- [Highlight text in PDFs](https://pdfrest.com/learning/tutorials/how-to-highlight-text-in-pdfs-in-net-with-c/)
- [Import data into PDF forms](https://pdfrest.com/learning/tutorials/how-to-import-data-to-pdf-forms-in-net-with-c/)
- [Linearize PDFs](https://pdfrest.com/learning/tutorials/how-to-linearize-pdf-in-net-with-c/)
- [Merge files of different formats into one PDF](https://pdfrest.com/learning/tutorials/how-to-merge-different-file-formats-together-as-a-pdf-in-net-with-c/)
- [Merge PDFs](https://pdfrest.com/learning/tutorials/how-to-merge-pdfs-with-dot-net-c-sharp/)
- [Poll for API request status](https://pdfrest.com/learning/tutorials/how-to-poll-for-api-request-status-in-net-with-c/)
- [Rasterize PDF files](https://pdfrest.com/learning/tutorials/how-to-rasterize-pdf-files-in-net-with-c/)
- [Redact PDF text](https://pdfrest.com/learning/tutorials/how-to-redact-pdf-text-in-net-with-c-code/)
- [Refry a PDF](https://pdfrest.com/learning/tutorials/how-to-refry-a-pdf-in-net-with-c/)
- [Remove a PDF password](https://pdfrest.com/learning/tutorials/how-to-remove-pdf-password-in-net-with-c/)
- [Remove PDF restrictions](https://pdfrest.com/learning/tutorials/how-to-remove-pdf-restrictions-in-net-with-c/)
- [Replace text in PDFs](https://pdfrest.com/learning/tutorials/how-to-replace-text-in-pdfs-in-net-with-c/)
- [Resize PDF pages](https://pdfrest.com/learning/tutorials/how-to-resize-pdf-pages-with-c-code-in-net/)
- [Restrict PDF permissions](https://pdfrest.com/learning/tutorials/how-to-restrict-pdf-in-net-with-c/)
- [Split PDFs](https://pdfrest.com/learning/tutorials/how-to-split-pdf-in-net-with-c/)
- [Summarize PDF text](https://pdfrest.com/learning/tutorials/how-to-summarize-pdf-text-in-net-with-c/)
- [Translate PDF text](https://pdfrest.com/learning/tutorials/how-to-translate-pdf-text-in-net-with-c/)
- [Unzip files](https://pdfrest.com/learning/tutorials/how-to-unzip-files-in-net-with-c/)
- [Upload a single binary file](https://pdfrest.com/learning/tutorials/how-to-upload-a-single-binary-file-to-pdfrest-in-net-with-c-2/)
- [Upload multiple files](https://pdfrest.com/learning/tutorials/how-to-upload-multiple-files-to-pdfrest-in-net-with-c/)
- [Use OCR to extract text from PDF images](https://pdfrest.com/learning/tutorials/how-to-use-ocr-to-extract-text-from-pdf-images-in-net-with-c/)
- [Use OCR to make PDF image text searchable](https://pdfrest.com/learning/tutorials/how-to-use-ocr-to-make-pdf-image-text-searchable-in-net-with-c/)
- [Validate a ZUGFeRD PDF](https://pdfrest.com/learning/tutorials/how-to-validate-a-zugferd-pdf-in-net-with-c/)
- [Validate PDF/A conformance](https://pdfrest.com/learning/tutorials/how-to-validate-pdf-a-conformance-in-net-with-c/)
- [Watermark PDFs](https://pdfrest.com/learning/tutorials/how-to-watermark-pdf-in-net-with-c/)
- [Zip files](https://pdfrest.com/learning/tutorials/how-to-zip-files-in-net-with-c/)
