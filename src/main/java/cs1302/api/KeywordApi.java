package cs1302.api;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

import java.io.IOException;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class KeywordApi {
    /** HTTP client. */
    public static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)           // uses HTTP protocol version 2 where possible
            .followRedirects(HttpClient.Redirect.NORMAL)  // always redirects, except from HTTPS to HTTP
            .build();                                     // builds and returns a HttpClient object

    /** Google {@code Gson} object for parsing JSON-formatted strings. */
    public static Gson GSON = new GsonBuilder()
            .setPrettyPrinting()                          // enable nice output when printing
            .create();                                    // builds and returns a Gson object


    private static final String ENDPOINT = "http://api.bing.com/qsonhs.aspx";



    /**
     * Returns the response body string data from a URI.
     * @param uri location of desired content
     * @return response body string
     * @throws IOException if an I/O error occurs when sending or receiving
     * @throws InterruptedException if the HTTP client's {@code send} method is
     *    interrupted
     */
    private static String fetchString(String uri) throws IOException, InterruptedException {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(uri))
                .build();

        HttpResponse<String> response = HTTP_CLIENT
                .send(request, HttpResponse.BodyHandlers.ofString());
        final int statusCode = response.statusCode();
        if (statusCode != 200) {
            throw new IOException("response status code not 200:" + statusCode);
        } // if
        return response.body().trim();
    } // fetchString

    public static class Result {
         Result1 AS;
    }

    public static class Result1 {
        String Query;
        int FullResults;
        Result2[] Results;
    }

    public static class Result2 {
        String Type;
        Suggests[] Suggests;

    }

    public static class Suggests {
        String Txt;
        String Type;
        String Sk;
        String HCS;
    }

    /**
     * Return an {@code Optional} describing the root element of the JSON
     * response for a "search" query.
     * @param q query string
     * @return an {@code Optional} describing the root element of the response
     */
    public static Optional<Result> search(String q) {
        System.out.printf("Searching for: %s\n", q);
        System.out.println("This may take some time to download...");
        try {
            String url =  String.format(
                    "%s?q=%s",
                    ENDPOINT,
                    URLEncoder.encode(q, StandardCharsets.UTF_8));
            String json = fetchString(url);
            Result result = GSON.fromJson(json, Result.class);
            return Optional.<Result>ofNullable(result);
        } catch (IllegalArgumentException | IOException | InterruptedException e) {
            return Optional.<Result>empty();
        } // try
    } // search



    public static void main(String[] args) {
        search("Michael")
                .ifPresent(response -> {
                    Result2[] results = response.AS.Results;
                    for (Suggests result : results[0].Suggests) {
                        System.out.println(result.Txt);
                    }
                });
    }
}
