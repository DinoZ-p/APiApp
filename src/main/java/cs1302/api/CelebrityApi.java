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

public class CelebrityApi {
    /** HTTP client. */
    public static final HttpClient HTTP_CLIENT = HttpClient.newBuilder()
            .version(HttpClient.Version.HTTP_2)           // uses HTTP protocol version 2 where possible
            .followRedirects(HttpClient.Redirect.NORMAL)  // always redirects, except from HTTPS to HTTP
            .build();                                     // builds and returns a HttpClient object

    /** Google {@code Gson} object for parsing JSON-formatted strings. */
    public static Gson GSON = new GsonBuilder()
            .setPrettyPrinting()                          // enable nice output when printing
            .create();                                    // builds and returns a Gson object


    private static final String ENDPOINT = "https://api.api-ninjas.com/v1/celebrity";

    private static final String key = "wGu5shZUaudgBLfJblrKiw==5blo7RLMPdzTwKjE";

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
                .header("X-Api-Key", key)
                .build();

        HttpResponse<String> response = HTTP_CLIENT
                .send(request, HttpResponse.BodyHandlers.ofString());
        final int statusCode = response.statusCode();
        if (statusCode != 200) {
            throw new IOException("response status code not 200:" + statusCode);
        } // if
        return response.body().trim();
    } // fetchString

    /**
     * Return an {@code Optional} describing the root element of the JSON
     * response for a "search" query.
     * @param name query string
     * @param
     * @return an {@code Optional} describing the root element of the response
     */
    public static Optional<Celebrity[]> search(String name, String minNetWorth,String maxNetWorth) {
        System.out.printf("Searching for: %s,%s,%s\n", name,minNetWorth,maxNetWorth);
        System.out.println("This may take some time to download...");
        try {
            String url =  String.format(
                    "%s?name=%s&min_net_worth=%s&max_net_worth=%s",
                    ENDPOINT,
                    URLEncoder.encode(name, StandardCharsets.UTF_8),
                    minNetWorth,
                    maxNetWorth);
            String json = fetchString(url);
            Celebrity[] result = GSON.fromJson(json, Celebrity[].class);
            return Optional.<Celebrity[]>ofNullable(result);
        } catch (IllegalArgumentException | IOException | InterruptedException e) {
            return Optional.<Celebrity[]>empty();
        } // try
    } // search

    public static void main(String[] args) {
        CelebrityApi
                .search("Michael", "0", "22000000000")
                .ifPresent(response -> {
                    for (Celebrity result : response) {
                        System.out.println(result.getName());
                    }
                });
    }

}
