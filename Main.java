import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.*;
import java.io.IOException;

import com.google.gson.Gson;
import com.google.gson.JsonObject;

/**
 * Simple Crypto Price Tracker using CoinGecko API.
 *
 * Features:
 *  - Track multiple coins (BTC, ETH, SOL, ...)
 *  - Fetch current price and 24h change in EUR
 *  - Add/remove coins by symbol
 */
public class Main {

    // Map user-friendly symbols -> CoinGecko IDs
    private static final Map<String, String> SUPPORTED_COINS = Map.of(
            "btc", "bitcoin",
            "eth", "ethereum",
            "sol", "solana",
            "ada", "cardano",
            "xrp", "ripple"
    );

    private static final String VS_CURRENCY = "eur";

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        CryptoTracker tracker = new CryptoTracker(VS_CURRENCY);

        // Default tracked coins
        tracker.addCoin("btc");
        tracker.addCoin("eth");
        tracker.addCoin("sol");

        System.out.println("=== Crypto Price Tracker (Java) ===");
        System.out.println("Using CoinGecko API – prices in " + VS_CURRENCY.toUpperCase());
        System.out.println("Supported symbols: " + SUPPORTED_COINS.keySet());
        System.out.println();

        boolean running = true;
        while (running) {
            System.out.println("\nMenu:");
            System.out.println("1. Show tracked coins");
            System.out.println("2. Fetch latest prices");
            System.out.println("3. Add coin to tracking");
            System.out.println("4. Remove coin from tracking");
            System.out.println("5. Exit");
            System.out.print("Choose an option: ");

            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> {
                    System.out.println("\nCurrently tracked coins: " + tracker.getTrackedSymbols());
                }
                case "2" -> {
                    try {
                        List<CryptoPrice> prices = tracker.fetchPrices();
                        if (prices.isEmpty()) {
                            System.out.println("No coins are currently being tracked.");
                        } else {
                            System.out.println("\nLatest Prices:");
                            for (CryptoPrice price : prices) {
                                System.out.println(price);
                            }
                        }
                    } catch (IOException | InterruptedException e) {
                        System.out.println("Error while fetching prices: " + e.getMessage());
                    }
                }
                case "3" -> {
                    System.out.print("Enter coin symbol to add (e.g. btc, eth, sol): ");
                    String symbol = scanner.nextLine().trim().toLowerCase();
                    if (SUPPORTED_COINS.containsKey(symbol)) {
                        tracker.addCoin(symbol);
                        System.out.println("Added " + symbol.toUpperCase() + " to tracking.");
                    } else {
                        System.out.println("Symbol not supported. Supported: " + SUPPORTED_COINS.keySet());
                    }
                }
                case "4" -> {
                    System.out.print("Enter coin symbol to remove: ");
                    String symbol = scanner.nextLine().trim().toLowerCase();
                    if (tracker.removeCoin(symbol)) {
                        System.out.println("Removed " + symbol.toUpperCase() + " from tracking.");
                    } else {
                        System.out.println("That symbol was not being tracked.");
                    }
                }
                case "5" -> {
                    running = false;
                    System.out.println("Exiting. Goodbye!");
                }
                default -> System.out.println("Invalid option. Please try again.");
            }
        }

        scanner.close();
    }

    /**
     * Represents crypto's price info
     */
    static class CryptoPrice {
        private final String symbol;
        private final String name;
        private final String currency;
        private final double price;
        private final double change24h;

        public CryptoPrice(String symbol, String name, String currency, double price, double change24h) {
            this.symbol = symbol;
            this.name = name;
            this.currency = currency;
            this.price = price;
            this.change24h = change24h;
        }

        @Override
        public String toString() {
            String sign = change24h >= 0 ? "+" : "";
            return String.format(
                    "%-4s (%-9s): %8.2f %s  |  24h: %s%.2f%%",
                    symbol.toUpperCase(),
                    name,
                    price,
                    currency.toUpperCase(),
                    sign,
                    change24h
            );
        }
    }

    /**
     * Handles fetching price data from CoinGecko.
     */
    static class CryptoTracker {
        private final Set<String> trackedSymbols = new HashSet<>();
        private final HttpClient httpClient = HttpClient.newHttpClient();
        private final Gson gson = new Gson();
        private final String vsCurrency;

        public CryptoTracker(String vsCurrency) {
            this.vsCurrency = vsCurrency;
        }

        public void addCoin(String symbol) {
            trackedSymbols.add(symbol.toLowerCase());
        }

        public boolean removeCoin(String symbol) {
            return trackedSymbols.remove(symbol.toLowerCase());
        }

        public Set<String> getTrackedSymbols() {
            return new HashSet<>(trackedSymbols);
        }

        public List<CryptoPrice> fetchPrices() throws IOException, InterruptedException {
            List<CryptoPrice> result = new ArrayList<>();

            if (trackedSymbols.isEmpty()) {
                return result;
            }

            // Map symbols to CoinGecko IDs
            List<String> ids = new ArrayList<>();
            for (String symbol : trackedSymbols) {
                String id = SUPPORTED_COINS.get(symbol);
                if (id != null) {
                    ids.add(id);
                }
            }

            if (ids.isEmpty()) {
                return result;
            }

            String idsParam = String.join(",", ids);
            String url = String.format(
                    "https://api.coingecko.com/api/v3/simple/price?ids=%s&vs_currencies=%s&include_24hr_change=true",
                    idsParam,
                    vsCurrency
            );

            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

            if (response.statusCode() != 200) {
                System.out.println("API returned status: " + response.statusCode());
                return result;
            }

            JsonObject root = gson.fromJson(response.body(), JsonObject.class);

            for (String symbol : trackedSymbols) {
                String id = SUPPORTED_COINS.get(symbol);
                if (id == null) continue;

                if (root.has(id)) {
                    JsonObject obj = root.getAsJsonObject(id);

                    double price = obj.has(vsCurrency) ? obj.get(vsCurrency).getAsDouble() : Double.NaN;
                    String changeKey = vsCurrency + "_24h_change";
                    double change = obj.has(changeKey) ? obj.get(changeKey).getAsDouble() : Double.NaN;

                    CryptoPrice cp = new CryptoPrice(
                            symbol,
                            id,
                            vsCurrency,
                            price,
                            change
                    );
                    result.add(cp);
                }
            }

            return result;
        }
    }
}
