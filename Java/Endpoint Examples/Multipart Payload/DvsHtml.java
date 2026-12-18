import io.github.cdimascio.dotenv.Dotenv;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Locale;
import java.util.concurrent.TimeUnit;
import okhttp3.HttpUrl;
import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import org.json.JSONObject;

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
// Usage: DvsHtml input.pdf 1 output.html
public class DvsHtml {
  private static final String API_URL = "https://api.pdfrest.com";
  // Specify your API key here, or set PDFREST_API_KEY in the environment or a .env file.
  private static final String DEFAULT_API_KEY = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx";

  public static void main(String[] args) throws IOException, InterruptedException {
    // This is the sample's wait budget, not a service timeout.
    String configured = System.getenv().getOrDefault("PDFREST_POLL_TIMEOUT_SECONDS", "3600");
    if (!configured.matches("[0-9]{1,5}")
        || Integer.parseInt(configured) < 1
        || Integer.parseInt(configured) > 86400) {
      throw new IllegalArgumentException(
          "PDFREST_POLL_TIMEOUT_SECONDS must be an integer from 1 to 86400.");
    }
    int pollTimeout = Integer.parseInt(configured);
    Path input = Path.of(args.length > 0 ? args[0] : "/path/to/input.pdf");
    String pages = args.length > 1 ? args[1] : "1";
    Path output = Path.of(args.length > 2 ? args[2] : "output.html");
    String key =
        Dotenv.configure()
            .ignoreIfMalformed()
            .ignoreIfMissing()
            .load()
            .get("PDFREST_API_KEY", DEFAULT_API_KEY);

    String filename = input.getFileName().toString();
    String extension = filename.substring(filename.lastIndexOf('.') + 1).toLowerCase(Locale.ROOT);
    String mime =
        switch (extension) {
          case "pdf" -> "application/pdf";
          case "png" -> "image/png";
          case "jpg", "jpeg" -> "image/jpeg";
          case "webp" -> "image/webp";
          default -> throw new IllegalArgumentException(
              "Use a PDF, PNG, JPEG (.jpg/.jpeg), or WebP input.");
        };
    var client =
        new OkHttpClient.Builder()
            .followRedirects(false)
            .followSslRedirects(false)
            .retryOnConnectionFailure(false)
            .callTimeout(Duration.ofMinutes(5))
            .readTimeout(Duration.ofMinutes(5))
            .build();
    var file = RequestBody.create(input.toFile(), MediaType.get(mime));
    var form =
        new MultipartBody.Builder()
            .setType(MultipartBody.FORM)
            .addFormDataPart("file", filename, file)
            .addFormDataPart("pages", pages)
            .addFormDataPart("output_type", "html")
            .build();

    var convert =
        new Request.Builder()
            .url(API_URL + "/dvs-html")
            .header("Api-Key", key)
            .header("Response-Type", "requestId")
            .post(form)
            .build();
    String requestId;
    try (Response response = client.newCall(convert).execute()) {
      String json = response.body() == null ? "" : response.body().string();
      if (!response.isSuccessful()) {
        throw new IOException(
            "Conversion submission failed: HTTP " + response.code() + ": " + json);
      }
      requestId = new JSONObject(json).optString("requestId", "");
      if (requestId.isEmpty()) {
        throw new IOException("No requestId returned. Check the submission before resending it.");
      }
    }
    System.out.println("requestId: " + requestId);
    JSONObject result = pollUntilComplete(client, key, requestId, pollTimeout);
    System.out.println(result.toString(2)); // Includes preview notices or quality warnings.
    String id = result.getString("outputId");

    var url =
        HttpUrl.get(API_URL)
            .newBuilder()
            .addPathSegment("resource")
            .addPathSegment(id)
            .addQueryParameter("format", "file")
            .build();
    var download = new Request.Builder().url(url).header("Api-Key", key).build();
    try (Response response = client.newCall(download).execute()) {
      if (!response.isSuccessful() || response.body() == null) {
        throw new IOException("Download failed: HTTP " + response.code());
      }
      Files.write(output, response.body().bytes());
    }
  }

  private static JSONObject pollUntilComplete(
      OkHttpClient client, String key, String requestId, int timeoutSeconds)
      throws IOException, InterruptedException {
    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(timeoutSeconds);
    int delay = 2;
    var url =
        HttpUrl.get(API_URL)
            .newBuilder()
            .addPathSegment("request-status")
            .addPathSegment(requestId)
            .build();
    var request =
        new Request.Builder()
            .url(url)
            .header("Api-Key", key)
            .header("Accept", "application/json")
            .build();
    long remaining;
    while ((remaining = deadline - System.nanoTime()) > 0) {
      long delayNanos = TimeUnit.SECONDS.toNanos(delay);
      TimeUnit.NANOSECONDS.sleep(Math.min(delayNanos, remaining));
      if (delayNanos >= remaining) break;
      remaining = deadline - System.nanoTime();
      if (remaining <= 0) break;
      var call = client.newCall(request);
      call.timeout()
          .timeout(Math.min(TimeUnit.SECONDS.toNanos(15), remaining), TimeUnit.NANOSECONDS);
      try (Response response = call.execute()) {
        String body = response.body() == null ? "" : response.body().string();
        if (System.nanoTime() >= deadline) break;
        if (!response.isSuccessful()) {
          throw new IOException(
              "Status check failed for requestId "
                  + requestId
                  + ": HTTP "
                  + response.code()
                  + ": "
                  + body);
        }
        var result = new JSONObject(body);
        String status = result.optString("status");
        if (result.isNull("error")) {
          if (status.equals("completed") && !result.optString("outputId", "").isEmpty())
            return result;
          if (status.equals("pending")) {
            delay = Math.min(delay * 2, 15);
            continue;
          }
        }
        throw new IOException(
            "Conversion did not complete for requestId " + requestId + ": " + body);
      }
    }
    throw new IOException(
        "Polling timed out. Resume checking requestId " + requestId + "; do not resubmit.");
  }
}
