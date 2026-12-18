#!/bin/sh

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
# Usage: sh dvs-html.sh input.pdf 1 output.html
set -eu

API_URL="https://api.pdfrest.com"
API_KEY="${PDFREST_API_KEY:-xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx}" # Replace with your API key.

INPUT_PATH=${1:-/path/to/input.pdf}
PAGES=${2:-1}
output=${3:-output.html}

extension=$(printf '%s' "${INPUT_PATH##*.}" | tr '[:upper:]' '[:lower:]')
case "$extension" in
  pdf) mime=application/pdf ;;
  png) mime=image/png ;;
  jpg|jpeg) mime=image/jpeg ;;
  webp) mime=image/webp ;;
  *) echo 'Use a PDF, PNG, JPEG (.jpg/.jpeg), or WebP file.' >&2; exit 1 ;;
esac
escaped=$(printf '%s' "$INPUT_PATH" | sed 's/[\\"]/\\&/g')

# This is the sample's wait budget, not a service timeout.
poll_timeout=${PDFREST_POLL_TIMEOUT_SECONDS-3600}
case "$poll_timeout" in
    ''|*[!0-9]*) echo 'PDFREST_POLL_TIMEOUT_SECONDS must be an integer from 1 to 86400.' >&2; exit 1 ;;
esac
if [ "${#poll_timeout}" -gt 5 ] || [ "$poll_timeout" -lt 1 ] || [ "$poll_timeout" -gt 86400 ]; then
    echo 'PDFREST_POLL_TIMEOUT_SECONDS must be an integer from 1 to 86400.' >&2
    exit 1
fi
# Strip leading zeros before the shell's arithmetic expansion.
poll_timeout=$(printf '%s' "$poll_timeout" | sed 's/^0*//')
fail() { printf '%s\n' "$*" >&2; exit 1; }
call() {
    curl --silent --show-error --fail-with-body --connect-timeout 10 \
        --location --max-redirs 0 -H "Api-Key: $API_KEY" "$@"
}

# Submit once. The response contains a request ID, not an output ID.
response=$(call --max-time 300 --retry 0 -H 'Response-Type: requestId' \
    -F "file=@\"$escaped\";type=$mime" --form-string "pages=$PAGES" \
    --form-string 'output_type=html' "$API_URL/dvs-html") \
    || fail "Submission failed: $response"
request_id=$(printf '%s' "$response" | jq -er '.requestId | select(type == "string" and length > 0)') \
    || fail 'No requestId returned. Check the submission before resending it.'
printf 'requestId: %s\n' "$request_id"
request_path=$(printf '%s' "$request_id" | jq -Rr @uri)
resume="Resume checking requestId $request_id; do not resubmit."
deadline=$(( $(date +%s) + poll_timeout ))
delay=2
state=

while [ "$(date +%s)" -lt "$deadline" ]; do
    remaining=$(( deadline - $(date +%s) ))
    if [ "$remaining" -le 0 ]; then break; fi
    wait_time=$delay
    if [ "$wait_time" -gt "$remaining" ]; then wait_time=$remaining; fi
    sleep "$wait_time"
    remaining=$(( deadline - $(date +%s) ))
    if [ "$remaining" -le 0 ]; then break; fi
    max_time=$remaining
    if [ "$max_time" -gt 15 ]; then max_time=15; fi
    response=$(call --max-time "$max_time" "$API_URL/request-status/$request_path") \
        || fail "Status check failed: $response. $resume"
    if [ "$(date +%s)" -ge "$deadline" ]; then break; fi
    state=$(printf '%s' "$response" | jq -r 'if .error != null then "error" else .status end')
    case "$state" in
        completed) break ;;
        pending) ;;
        *) fail "Conversion did not complete for requestId $request_id: $response" ;;
    esac
    delay=$(( delay * 2 ))
    if [ "$delay" -gt 15 ]; then delay=15; fi
done

[ "$state" = completed ] || fail "Polling timed out. $resume"
printf '%s\n' "$response"  # Includes preview notices or quality warnings.
output_id=$(printf '%s' "$response" | jq -er '.outputId | select(type == "string" and length > 0) | @uri') \
    || fail "No outputId returned for requestId $request_id."
tmp=$(mktemp)
trap 'rm -f "$tmp"' EXIT
call --max-time 60 --output "$tmp" "$API_URL/resource/$output_id?format=file"
mv -- "$tmp" "$output"
