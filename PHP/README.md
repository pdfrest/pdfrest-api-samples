**pdfRest API Example**

In this directory you will find sample calls to single endpoints, as well as more advanced workflows presented in PHP

### Prerequisites

- PHP 8.2 or higher installed on your system. If PHP is not installed, download it from the official PHP website: [https://www.php.net/downloads.php](https://www.php.net/downloads.php)

- Composer installed on your system. If you don't have Composer installed, download it from the official Composer website: [https://getcomposer.org/](https://getcomposer.org/)

### Installation

1. Clone this repository or download your file of choice.

2. Navigate to the directory containing the `php` file.

3. Install the required dependencies (Guzzle HTTP client) by following the instructions at https://docs.guzzlephp.org/en/stable/overview.html

### Usage

1. Set your pdfRest API key in the `$headers` array. Replace `'xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx'` with your actual API key.

2. Provide the path to the PDF file you want to process in the `$options` array. Replace `'/path/to/file'` with the actual file path.

3. Execute the PHP script from the command line:

```bash
php pdfrest_api_example.php

Optional deletion toggle
- Some samples include an optional delete step to remove uploaded/generated files from pdfRest servers. This is controlled by a local `$DELETE_SENSITIVE_FILES = false;` variable near the top of the file. Set it to `true` to enable deletion; it is off by default.
```

## Tutorials

Find explanations of API requests, code breakdowns, and workflow examples.

- [Add attachments to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-attachments-to-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Add images to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-images-to-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Add tables to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-tables-to-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Add text to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-text-to-a-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Add vector lines and rectangles to PDF files](https://pdfrest.com/learning/tutorials/how-to-add-vector-lines-and-rectangles-to-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Apply TDM reservations to PDF](https://pdfrest.com/learning/tutorials/how-to-apply-tdm-reservations-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Change a PDF password](https://pdfrest.com/learning/tutorials/how-to-change-pdf-password-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Check PDF properties and metadata](https://pdfrest.com/learning/tutorials/how-to-check-pdf-conditions-and-metadata-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Compress PDFs](https://pdfrest.com/learning/tutorials/how-to-compress-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert BMP to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-bmp-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert CSV to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-csv-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert email to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-email-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert Excel to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-microsoft-excel-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert HTML to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-html-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert JPG to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-jpg-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert JSON to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-json-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert Markdown to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-markdown-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF color profiles](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-colors-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF files from RGB to CMYK](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-files-from-rgb-to-cmyk-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to BMP](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-bmp-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to Excel](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-excel-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to JPG](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-jpg-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to Markdown](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-markdown-with-php-code/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to PDF/A](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-pdf-a-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to PDF/X](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-pdfx-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to PNG](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-png-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to PostScript](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-postscript-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to PowerPoint](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-powerpoint-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to TIFF](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-tiff-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDF to Word](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-to-word-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDFs to HTML](https://pdfrest.com/learning/tutorials/how-to-convert-pdfs-and-images-to-html-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PDFs to grayscale](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-files-from-color-to-black-and-white-grayscale-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert plain text to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-plain-text-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PNG to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-png-to-pdf-in-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PostScript to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-postscript-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert PowerPoint to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-microsoft-powerpoint-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert TIFF to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-tiff-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert Word to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-microsoft-word-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert XFA forms to AcroForms](https://pdfrest.com/learning/tutorials/how-to-convert-pdf-forms-from-xfa-to-acroforms-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Convert XML to PDF](https://pdfrest.com/learning/tutorials/how-to-convert-xml-to-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Create a blank PDF](https://pdfrest.com/learning/tutorials/how-to-create-a-blank-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Create a ZUGFeRD PDF](https://pdfrest.com/learning/tutorials/how-to-create-a-zugferd-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Crop PDF](https://pdfrest.com/learning/tutorials/how-to-crop-pdf-with-php-code/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Delete files from pdfRest](https://pdfrest.com/learning/tutorials/how-to-delete-files-on-demand-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Delete pages from PDF files](https://pdfrest.com/learning/tutorials/how-to-delete-pages-from-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Digitally sign PDFs](https://pdfrest.com/learning/tutorials/how-to-digitally-sign-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Encrypt PDFs](https://pdfrest.com/learning/tutorials/how-to-encrypt-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Export PDF form data](https://pdfrest.com/learning/tutorials/how-to-export-pdf-form-data-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Extract images from PDF files](https://pdfrest.com/learning/tutorials/how-to-extract-images-from-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Extract pages from PDF files](https://pdfrest.com/learning/tutorials/how-to-extract-pages-from-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Extract text from PDFs](https://pdfrest.com/learning/tutorials/how-to-extract-pdf-text-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Find exact text or patterns in PDFs](https://pdfrest.com/learning/tutorials/how-to-search-for-text-in-pdfs-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Find PDF text by meaning with AI Search](https://pdfrest.com/learning/tutorials/how-to-search-pdf-text-by-meaning-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Flatten annotations in PDF files](https://pdfrest.com/learning/tutorials/how-to-flatten-annotations-in-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Flatten PDF forms](https://pdfrest.com/learning/tutorials/how-to-flatten-pdf-forms-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Flatten PDF layers](https://pdfrest.com/learning/tutorials/how-to-flatten-pdf-layers-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Flatten PDF transparencies](https://pdfrest.com/learning/tutorials/how-to-flatten-pdf-transparencies-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Highlight text in PDFs](https://pdfrest.com/learning/tutorials/how-to-highlight-text-in-pdfs-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Import data into PDF forms](https://pdfrest.com/learning/tutorials/how-to-import-data-to-pdf-forms-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Linearize PDFs](https://pdfrest.com/learning/tutorials/how-to-linearize-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Merge files of different formats into one PDF](https://pdfrest.com/learning/tutorials/how-to-merge-different-file-formats-together-as-a-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Merge PDFs](https://pdfrest.com/learning/tutorials/how-to-merge-pdfs-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Poll for API request status](https://pdfrest.com/learning/tutorials/how-to-poll-for-api-request-status-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Rasterize PDF files](https://pdfrest.com/learning/tutorials/how-to-rasterize-pdf-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Redact PDF text](https://pdfrest.com/learning/tutorials/how-to-redact-pdf-text-with-php-code/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Refry a PDF](https://pdfrest.com/learning/tutorials/how-to-refry-a-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Reconstruct HTML from document scans](https://pdfrest.com/learning/tutorials/how-to-reconstruct-html-from-document-scans-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Remove a PDF password](https://pdfrest.com/learning/tutorials/how-to-remove-pdf-password-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Remove PDF restrictions](https://pdfrest.com/learning/tutorials/how-to-remove-pdf-restrictions-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Replace text in PDFs](https://pdfrest.com/learning/tutorials/how-to-replace-text-in-pdfs-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Resize PDF pages](https://pdfrest.com/learning/tutorials/how-to-resize-pdf-pages-with-php-code/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Restrict PDF permissions](https://pdfrest.com/learning/tutorials/how-to-restrict-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Split PDFs](https://pdfrest.com/learning/tutorials/how-to-split-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Summarize PDF text](https://pdfrest.com/learning/tutorials/how-to-summarize-pdf-text-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Translate PDF text](https://pdfrest.com/learning/tutorials/how-to-translate-pdf-text-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Unzip files](https://pdfrest.com/learning/tutorials/how-to-unzip-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Upload a single binary file](https://pdfrest.com/learning/tutorials/how-to-upload-a-single-binary-file-to-pdfrest-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Upload multiple files](https://pdfrest.com/learning/tutorials/how-to-upload-multiple-files-to-pdfrest-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Use OCR to extract text from PDF images](https://pdfrest.com/learning/tutorials/how-to-use-ocr-to-extract-text-from-pdf-images-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Use OCR to make PDF image text searchable](https://pdfrest.com/learning/tutorials/how-to-use-ocr-to-make-pdf-image-text-searchable-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Validate a ZUGFeRD PDF](https://pdfrest.com/learning/tutorials/how-to-validate-a-zugferd-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Validate PDF/A conformance](https://pdfrest.com/learning/tutorials/how-to-validate-pdf-a-conformance-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Watermark PDFs](https://pdfrest.com/learning/tutorials/how-to-watermark-pdf-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
- [Zip files](https://pdfrest.com/learning/tutorials/how-to-zip-files-with-php/?utm_source=github&utm_medium=referral&utm_campaign=api_samples)
