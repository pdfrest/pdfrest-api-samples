# /// script
# requires-python = ">=3.9"
# dependencies = ["requests>=2.32.4,<3", "requests-toolbelt>=1,<2"]
# ///

import json
import os
from pathlib import Path
import sys
import time
from urllib.parse import quote

import requests
from requests_toolbelt import MultipartEncoder

# Convert a born-digital or scanned PDF, PNG, JPEG, or WebP to HTML.
# Convert to HTML is an AI-powered tool available only on the U.S. Cloud service.
# Select no more than five distinct pages per call. For a 12-page
# PDF, use 1-5, 6-10, and 11-12 in separate calls and name each output separately.
# Starter converts only the first requested page. Paid plans convert up to five
# pages per API call.
# For an image, select page 1.
# Simple pages can convert in seconds, while highly complex pages can take minutes.
# We recommend using API polling so your application can check progress without
# keeping the initial connection open.
# Wait 2 seconds before checking status, then 4, 8, and at most 15 seconds.
# The sample waits up to 60 minutes (PDFREST_POLL_TIMEOUT_SECONDS). Reaching
# this limit does not cancel the job. Save the request ID to resume checking.
# Usage: python dvs-html.py input.pdf 1 output.html
api_url = "https://api.pdfrest.com"
api_key = os.getenv("PDFREST_API_KEY") or "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"  # Replace with your API key.
input_path = Path(sys.argv[1] if len(sys.argv) > 1 else "/path/to/input.pdf")
content_types = {
    ".pdf": "application/pdf",
    ".png": "image/png",
    ".jpg": "image/jpeg",
    ".jpeg": "image/jpeg",
    ".webp": "image/webp",
}
pages = sys.argv[2] if len(sys.argv) > 2 else "1"
output_path = Path(sys.argv[3] if len(sys.argv) > 3 else "output.html")

# This is the sample's wait budget, not a service timeout. Validate it before submitting.
poll_timeout = os.environ.get("PDFREST_POLL_TIMEOUT_SECONDS", "3600")
if not poll_timeout.isdecimal() or len(poll_timeout) > 5 or not 1 <= int(poll_timeout) <= 86400:
    raise SystemExit("PDFREST_POLL_TIMEOUT_SECONDS must be an integer from 1 to 86400.")


def poll_until_complete(request_id):
    status_url = f"{api_url}/request-status/{quote(request_id, safe='')}"
    deadline = time.monotonic() + int(poll_timeout)
    delay = 2
    while (remaining := deadline - time.monotonic()) > 0:
        time.sleep(min(delay, remaining))
        remaining = deadline - time.monotonic()
        if remaining <= 0:
            break
        response = requests.get(
            status_url, headers={"Api-Key": api_key, "Accept": "application/json"},
            timeout=min(15, remaining), allow_redirects=False,
        )
        if time.monotonic() >= deadline:
            break
        if not 200 <= response.status_code < 300:
            raise SystemExit(f"Status check failed for requestId {request_id}: HTTP {response.status_code}: {response.text}")
        result = response.json()
        if result.get("error") is None:
            if result.get("status") == "completed" and result.get("outputId"):
                return result
            if result.get("status") == "pending":
                delay = min(delay * 2, 15)
                continue
        raise SystemExit(f"Conversion did not complete for requestId {request_id}: {result}")
    raise SystemExit(f"Polling timed out. Resume checking requestId {request_id}; do not resubmit.")


try:
    with input_path.open("rb") as input_file:
        form = MultipartEncoder(fields={
            "file": (input_path.name, input_file, content_types[input_path.suffix.lower()]),
            "pages": pages,
            "output_type": "html",
        })
        response = requests.post(
            f"{api_url}/dvs-html",
            data=form,
            headers={"Api-Key": api_key, "Accept": "application/json", "Response-Type": "requestId", "Content-Type": form.content_type},
            timeout=(10, 300),
            allow_redirects=False,
        )
    if 300 <= response.status_code < 400:
        raise requests.HTTPError('Unexpected conversion redirect', response=response)
    response.raise_for_status()
    request_id = response.json().get("requestId")
    if not isinstance(request_id, str) or not request_id:
        raise SystemExit("No requestId returned. Check the submission before resending it.")
    print(f"requestId: {request_id}")
    result = poll_until_complete(request_id)
    print(json.dumps(result, indent=2))  # Includes any preview notices or quality warnings.
    output_id = quote(result["outputId"], safe="")
    download = requests.get(
        f"{api_url}/resource/{output_id}",
        params={"format": "file"},
        headers={"Api-Key": api_key},
        timeout=(10, 60),
        allow_redirects=False,
    )
    if 300 <= download.status_code < 400:
        raise requests.HTTPError('Unexpected download redirect', response=download)
    download.raise_for_status()
    output_path.write_bytes(download.content)
except requests.HTTPError as error:
    print(f"HTTP {error.response.status_code}: {error.response.text}", file=sys.stderr)
    raise SystemExit(1)
except requests.RequestException as error:
    raise SystemExit(f"HTTP request failed: {error}") from error
