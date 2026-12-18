/*
 * What this sample does:
 * Convert a born-digital or scanned PDF, PNG, JPEG, or WebP to HTML.
 * Convert to HTML is an AI-powered tool available only on the U.S. Cloud service.
 * Select no more than five distinct pages per call. For a 12-page
 * PDF, use 1-5, 6-10, and 11-12 in separate calls and name each output separately.
 * Starter converts only the first requested page. Paid plans convert up to five
 * pages per API call.
 * For an image, select page 1.
 * Simple pages can convert in seconds, while highly complex pages can take minutes.
 * We recommend using API polling so your application can check progress without
 * keeping the initial connection open.
 * Wait 2 seconds before checking status, then 4, 8, and at most 15 seconds.
 * The sample waits up to 60 minutes (PDFREST_POLL_TIMEOUT_SECONDS). Reaching
 * this limit does not cancel the job. Save the request ID to resume checking.
 *
 * Setup (environment):
 * - Copy .env.example to .env and set PDFREST_API_KEY, or set it in your environment.
 * - Leave PDFREST_URL unset or use https://api.pdfrest.com. This sample uses the U.S. Cloud service.
 *
 * Usage:
 *   dotnet run -- dvs-html-multipart input.pdf 1 output.html
 *
 * Output:
 * - Submits once, polls, then saves the HTML and prints conversion metadata, including any preview notices or quality warnings.
 */

using System.Diagnostics;
using System.Net.Http.Headers;
using Newtonsoft.Json.Linq;
using Samples;

namespace Samples.EndpointExamples.MultipartPayload;

public static class DvsHtml
{
    public static async Task Execute(string[] args)
    {
        var input = SampleInput.RequireFile(args, "dvs-html-multipart");
        var pages = args.Length > 1 ? args[1] : "1";
        var output = args.Length > 2 ? args[2] : "output.html";
        var key = SampleInput.RequireApiKey();
        // This is the sample's wait budget, not a service timeout.
        var configured = Environment.GetEnvironmentVariable("PDFREST_POLL_TIMEOUT_SECONDS") ?? "3600";
        if (!int.TryParse(configured, out var pollTimeout) || pollTimeout < 1 || pollTimeout > 86400)
            throw new ArgumentException("PDFREST_POLL_TIMEOUT_SECONDS must be an integer from 1 to 86400.");

        var mime = Path.GetExtension(input).ToLowerInvariant() switch
        {
            ".pdf" => "application/pdf",
            ".png" => "image/png",
            ".jpg" or ".jpeg" => "image/jpeg",
            ".webp" => "image/webp",
            _ => throw new ArgumentException("Use a PDF, PNG, JPEG (.jpg/.jpeg), or WebP input.")
        };
        // This Cloud-only endpoint does not use the dispatcher's optional region override.
        using var http = new HttpClient(new HttpClientHandler { AllowAutoRedirect = false })
        {
            BaseAddress = new Uri("https://api.pdfrest.com/"),
            Timeout = TimeSpan.FromMinutes(5)
        };
        http.DefaultRequestHeaders.Add("Api-Key", key);

        using var form = new MultipartFormDataContent();
        using var stream = File.OpenRead(input);
        using var file = new StreamContent(stream);
        file.Headers.ContentType = new MediaTypeHeaderValue(mime);
        form.Add(file, "file", Path.GetFileName(input));
        form.Add(new StringContent(pages), "pages");
        form.Add(new StringContent("html"), "output_type");

        using var request = new HttpRequestMessage(HttpMethod.Post, "dvs-html") { Content = form };
        request.Headers.TryAddWithoutValidation("Response-Type", "requestId");
        using var converted = await http.SendAsync(request);
        var json = await converted.Content.ReadAsStringAsync();
        if (!converted.IsSuccessStatusCode)
            throw new HttpRequestException($"Conversion submission failed: HTTP {(int)converted.StatusCode}: {json}");
        var requestId = JObject.Parse(json)["requestId"]?.Value<string>();
        if (string.IsNullOrWhiteSpace(requestId))
            throw new InvalidOperationException("No requestId returned. Check the submission before resending it.");
        Console.WriteLine($"requestId: {requestId}");

        var result = await PollUntilComplete(http, requestId, pollTimeout);
        Console.Error.WriteLine(result); // Includes preview notices or quality warnings.
        var id = result["outputId"]!.Value<string>()!;

        using var html = await http.GetAsync($"resource/{Uri.EscapeDataString(id)}?format=file");
        html.EnsureSuccessStatusCode();
        await File.WriteAllBytesAsync(output, await html.Content.ReadAsByteArrayAsync());
    }

    private static async Task<JObject> PollUntilComplete(
        HttpClient http, string requestId, int timeoutSeconds)
    {
        var budget = TimeSpan.FromSeconds(timeoutSeconds);
        var elapsed = Stopwatch.StartNew();
        var delay = 2;
        while (elapsed.Elapsed < budget)
        {
            var remaining = budget - elapsed.Elapsed;
            if (remaining <= TimeSpan.Zero) break;
            var lastWait = delay >= remaining.TotalSeconds;
            await Task.Delay(TimeSpan.FromSeconds(Math.Min(delay, remaining.TotalSeconds)));
            if (lastWait) break;
            remaining = budget - elapsed.Elapsed;
            if (remaining <= TimeSpan.Zero) break;
            using var poll = new HttpRequestMessage(HttpMethod.Get, $"request-status/{Uri.EscapeDataString(requestId)}");
            poll.Headers.Accept.Add(new("application/json"));
            using var checkTimeout = new CancellationTokenSource(TimeSpan.FromSeconds(Math.Min(15, remaining.TotalSeconds)));
            using var response = await http.SendAsync(poll, checkTimeout.Token);
            var body = await response.Content.ReadAsStringAsync(checkTimeout.Token);
            if (elapsed.Elapsed >= budget) break;
            if (!response.IsSuccessStatusCode)
                throw new HttpRequestException($"Status check failed for requestId {requestId}: HTTP {(int)response.StatusCode}: {body}");
            var result = JObject.Parse(body);
            var status = result["status"]?.Value<string>();
            if (result["error"] is null or { Type: JTokenType.Null })
            {
                if (status == "completed" && !string.IsNullOrWhiteSpace(result["outputId"]?.Value<string>())) return result;
                if (status == "pending")
                {
                    delay = Math.Min(delay * 2, 15);
                    continue;
                }
            }
            throw new InvalidOperationException($"Conversion did not complete for requestId {requestId}: {body}");
        }
        throw new TimeoutException($"Polling timed out. Resume checking requestId {requestId}; do not resubmit.");
    }
}
