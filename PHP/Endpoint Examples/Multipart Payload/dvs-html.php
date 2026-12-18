<?php
require 'vendor/autoload.php';

use GuzzleHttp\Client;
use GuzzleHttp\Psr7\Utils;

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
// Usage: php dvs-html.php input.pdf 1 output.html
$apiUrl = 'https://api.pdfrest.com';
$apiKey = getenv('PDFREST_API_KEY') ?: 'xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx'; // Replace with your API key.
$client = new Client(['http_errors' => false, 'allow_redirects' => false]);

$inputPath = $argv[1] ?? '/path/to/input.pdf';
$pages = $argv[2] ?? '1';
$output = $argv[3] ?? 'output.html';
$contentType = match (strtolower(pathinfo($inputPath, PATHINFO_EXTENSION))) {
    'pdf' => 'application/pdf',
    'png' => 'image/png',
    'jpg', 'jpeg' => 'image/jpeg',
    'webp' => 'image/webp',
    default => throw new InvalidArgumentException('Use a PDF, PNG, JPEG (.jpg/.jpeg), or WebP file.'),
};

// This is the sample's wait budget, not a service timeout.
$pollTimeout = filter_var(
    getenv('PDFREST_POLL_TIMEOUT_SECONDS') !== false ? getenv('PDFREST_POLL_TIMEOUT_SECONDS') : '3600',
    FILTER_VALIDATE_INT,
    ['options' => ['min_range' => 1, 'max_range' => 86400]]
);
if ($pollTimeout === false) {
    throw new InvalidArgumentException('PDFREST_POLL_TIMEOUT_SECONDS must be an integer from 1 to 86400.');
}

$response = $client->request('POST', $apiUrl . '/dvs-html', [
    'headers' => ['Api-Key' => $apiKey, 'Accept' => 'application/json', 'Response-Type' => 'requestId'],
    'timeout' => 300,
    'multipart' => [
        ['name' => 'file', 'contents' => Utils::tryFopen($inputPath, 'rb'),
            'filename' => basename($inputPath), 'headers' => ['Content-Type' => $contentType]],
        ['name' => 'pages', 'contents' => $pages],
        ['name' => 'output_type', 'contents' => 'html'],
    ],
]);
if ($response->getStatusCode() >= 300) {
    fwrite(STDERR, 'HTTP ' . $response->getStatusCode() . ': ' . $response->getBody());
    exit(1);
}
$accepted = json_decode((string) $response->getBody(), true, 512, JSON_THROW_ON_ERROR);
$requestId = $accepted['requestId'] ?? null;
if (!is_string($requestId) || $requestId === '') {
    throw new RuntimeException('No requestId returned. Check the submission before resending it.');
}
echo 'requestId: ' . $requestId . PHP_EOL;

$deadline = hrtime(true) / 1e9 + $pollTimeout;
$delay = 2;
$resume = "Resume checking requestId $requestId; do not resubmit.";
$statusUrl = $apiUrl . '/request-status/' . rawurlencode($requestId);
while (($remaining = $deadline - hrtime(true) / 1e9) > 0) {
    usleep((int) (min($delay, $remaining) * 1000000));
    $remaining = $deadline - hrtime(true) / 1e9;
    if ($remaining <= 0) {
        break;
    }
    $statusResponse = $client->request('GET', $statusUrl, [
        'headers' => ['Api-Key' => $apiKey, 'Accept' => 'application/json'],
        'timeout' => min(15, $remaining),
    ]);
    if (hrtime(true) / 1e9 >= $deadline) {
        break;
    }
    $body = (string) $statusResponse->getBody();
    if ($statusResponse->getStatusCode() >= 300) {
        throw new RuntimeException('Status check failed: HTTP ' . $statusResponse->getStatusCode() . ": $body. $resume");
    }
    $result = json_decode($body, true, 512, JSON_THROW_ON_ERROR);
    $status = $result['status'] ?? null;
    if (isset($result['error']) || !in_array($status, ['pending', 'completed'], true)) {
        throw new RuntimeException("Conversion did not complete for requestId $requestId: $body");
    }
    if ($status === 'completed') {
        break;
    }
    $delay = min($delay * 2, 15);
}
if (($status ?? null) !== 'completed') {
    throw new RuntimeException("Polling timed out. $resume");
}
echo json_encode($result, JSON_PRETTY_PRINT) . PHP_EOL; // Includes preview notices or quality warnings.
$outputId = $result['outputId'] ?? null;
if (!is_string($outputId) || $outputId === '') {
    throw new RuntimeException("No outputId returned for requestId $requestId.");
}

$download = $client->request('GET', $apiUrl . '/resource/' . rawurlencode($outputId), [
    'headers' => ['Api-Key' => $apiKey],
    'query' => ['format' => 'file'],
    'timeout' => 60,
]);
if ($download->getStatusCode() >= 300) {
    fwrite(STDERR, 'Download failed: HTTP ' . $download->getStatusCode() . PHP_EOL);
    exit(1);
}
if (file_put_contents($output, (string) $download->getBody()) === false) {
    throw new RuntimeException("Could not save output to $output.");
}
