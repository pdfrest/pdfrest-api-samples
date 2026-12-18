// Convert a born-digital or scanned PDF, PNG, JPEG, or WebP to HTML.
// Convert to HTML is an AI-powered tool available only on the U.S. Cloud service.
// Select no more than five distinct pages per call. For a 12-page
// PDF, use 1-5, 6-10, and 11-12 in separate calls and name each output separately.
// Starter converts only the first requested page. Paid plans convert up to five
// pages per API call.
// For an image, select page 1.
// Simple pages can convert in seconds, while highly complex pages can take minutes.
// We recommend using API polling so your application can check progress without
// keeping the initial connection open.
// Wait 2 seconds before checking status, then 4, 8, and at most 15 seconds.
// The sample waits up to 60 minutes (PDFREST_POLL_TIMEOUT_SECONDS). Reaching
// this limit does not cancel the job. Save the request ID to resume checking.
// Usage: node dvs-html.js input.pdf 1 output.html
const axios = require("axios");
const FormData = require("form-data");
const fs = require("fs");
const path = require("path");

const apiUrl = "https://api.pdfrest.com";
const apiKey = process.env.PDFREST_API_KEY || "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"; // Replace with your API key.

async function pollUntilComplete(requestId, timeoutSeconds) {
  const deadline = performance.now() + timeoutSeconds * 1000;
  const url = apiUrl + "/request-status/" + encodeURIComponent(requestId);
  let delay = 2000;
  let remaining;
  while ((remaining = deadline - performance.now()) > 0) {
    const lastWait = delay >= remaining;
    await new Promise((resolve) => setTimeout(resolve, Math.min(delay, remaining)));
    if (lastWait) break;
    remaining = deadline - performance.now();
    if (remaining <= 0) break;
    const { data: result } = await axios({
      url,
      headers: { "Api-Key": apiKey, Accept: "application/json" },
      signal: AbortSignal.timeout(Math.max(1, Math.min(15000, Math.floor(remaining)))),
      maxRedirects: 0,
    });
    if (performance.now() >= deadline) break;
    if (result.error == null) {
      if (result.status === "completed" && result.outputId) return result;
      if (result.status === "pending") {
        delay = Math.min(delay * 2, 15000);
        continue;
      }
    }
    throw new Error("Conversion did not complete for requestId " + requestId + ": " + JSON.stringify(result));
  }
  throw new Error("Polling timed out. Resume checking requestId " + requestId + "; do not resubmit.");
}

async function main() {
  // This is the sample's wait budget, not a service timeout.
  const configured = process.env.PDFREST_POLL_TIMEOUT_SECONDS ?? "3600";
  const timeoutSeconds = Number(configured);
  if (!/^\d+$/.test(configured) || !Number.isInteger(timeoutSeconds) || timeoutSeconds < 1 || timeoutSeconds > 86400) {
    throw new Error("PDFREST_POLL_TIMEOUT_SECONDS must be an integer from 1 to 86400.");
  }
  const [inputPath = "/path/to/input.pdf", pages = "1", output = "output.html"] = process.argv.slice(2);
  const contentTypes = {
    ".pdf": "application/pdf", ".png": "image/png",
    ".jpg": "image/jpeg", ".jpeg": "image/jpeg", ".webp": "image/webp",
  };
  const contentType = contentTypes[path.extname(inputPath).toLowerCase()];
  if (!contentType) throw new Error("Use a PDF, PNG, JPEG (.jpg/.jpeg), or WebP file.");
  const payload = new FormData();
  payload.append("file", fs.createReadStream(inputPath), { contentType });
  payload.append("pages", pages);
  payload.append("output_type", "html");
  const response = await axios({
    method: "post",
    url: apiUrl + "/dvs-html",
    headers: { "Api-Key": apiKey, "Response-Type": "requestId", ...payload.getHeaders() },
    data: payload,
    timeout: 300000,
    maxRedirects: 0,
    maxBodyLength: Infinity,
  });
  const requestId = response.data.requestId;
  if (typeof requestId !== "string" || !requestId) {
    throw new Error("No requestId returned. Check the submission before resending it.");
  }
  console.log("requestId: " + requestId);
  const result = await pollUntilComplete(requestId, timeoutSeconds);
  console.log(JSON.stringify(result, null, 2)); // Includes preview notices or quality warnings.
  const outputId = result.outputId;
  const downloaded = await axios({
    url: apiUrl + "/resource/" + encodeURIComponent(outputId),
    params: { format: "file" },
    headers: { "Api-Key": apiKey },
    responseType: "arraybuffer",
    timeout: 60000,
    maxRedirects: 0,
  });
  fs.writeFileSync(output, downloaded.data);
}

main().catch((error) => {
  console.error(error.message, error.response?.data || "");
  process.exitCode = 1;
});
