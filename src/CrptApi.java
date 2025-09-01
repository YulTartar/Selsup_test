import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.*;

public class CrptApi {

    private static final String API_URL = "https://ismp.crpt.ru/api/v3/lk/documents/create";

    private final HttpClient httpClient;
    private final Semaphore semaphore;
    private final ScheduledExecutorService scheduler;

    public CrptApi(TimeUnit timeUnit, int requestLimit) {
        this.httpClient = HttpClient.newHttpClient();

        this.semaphore = new Semaphore(requestLimit, true);
        this.scheduler = Executors.newScheduledThreadPool(1);

        long period = timeUnit.toMillis(1);
        scheduler.scheduleAtFixedRate(() -> {
            semaphore.release(requestLimit - semaphore.availablePermits());
        }, period, period, TimeUnit.MILLISECONDS);
    }


    public String createDocument(Document document, String signature)
            throws IOException, InterruptedException {

        semaphore.acquire();

        String body = wrapRequest(document, signature);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(30))
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpResponse<String> response =
                httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new IOException("Ошибка API: " + response.statusCode() + " - " + response.body());
        }

        return response.body();
    }

    private String wrapRequest(Document document, String signature) {
        return "{"
                + "\"document\":" + document.toJson() + ","
                + "\"signature\":\"" + escape(signature) + "\""
                + "}";
    }

    public void shutdown() {
        scheduler.shutdown();
    }

    private static String escape(String value) {
        if (value == null) return "";
        return value.replace("\"", "\\\"")
                .replace("\n", "\\n")
                .replace("\r", "\\r");
    }


    public static class Document {
        public String doc_id;
        public String doc_status;
        public String doc_type;
        public Boolean importRequest;
        public String owner_inn;
        public String participant_inn;
        public String producer_inn;
        public String production_date;
        public String production_type;
        public String reg_date;
        public String reg_number;
        public List<Product> products;

        public String toJson() {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            if (doc_id != null) sb.append("\"doc_id\":\"").append(escape(doc_id)).append("\",");
            if (doc_status != null) sb.append("\"doc_status\":\"").append(escape(doc_status)).append("\",");
            if (doc_type != null) sb.append("\"doc_type\":\"").append(escape(doc_type)).append("\",");
            if (importRequest != null) sb.append("\"importRequest\":").append(importRequest).append(",");
            if (owner_inn != null) sb.append("\"owner_inn\":\"").append(escape(owner_inn)).append("\",");
            if (participant_inn != null) sb.append("\"participant_inn\":\"").append(escape(participant_inn)).append("\",");
            if (producer_inn != null) sb.append("\"producer_inn\":\"").append(escape(producer_inn)).append("\",");
            if (production_date != null) sb.append("\"production_date\":\"").append(escape(production_date)).append("\",");
            if (production_type != null) sb.append("\"production_type\":\"").append(escape(production_type)).append("\",");
            if (reg_date != null) sb.append("\"reg_date\":\"").append(escape(reg_date)).append("\",");
            if (reg_number != null) sb.append("\"reg_number\":\"").append(escape(reg_number)).append("\",");

            sb.append("\"products\":[");
            if (products != null) {
                for (int i = 0; i < products.size(); i++) {
                    sb.append(products.get(i).toJson());
                    if (i < products.size() - 1) sb.append(",");
                }
            }
            sb.append("]");

            sb.append("}");
            return sb.toString();
        }
    }


    public static class Product {
        public String certificate_document;
        public String certificate_document_date;
        public String certificate_document_number;
        public String owner_inn;
        public String producer_inn;
        public String production_date;
        public String tnved_code;
        public String uit_code;
        public String uitu_code;

        public String toJson() {
            StringBuilder sb = new StringBuilder();
            sb.append("{");
            if (certificate_document != null)
                sb.append("\"certificate_document\":\"").append(escape(certificate_document)).append("\",");
            if (certificate_document_date != null)
                sb.append("\"certificate_document_date\":\"").append(escape(certificate_document_date)).append("\",");
            if (certificate_document_number != null)
                sb.append("\"certificate_document_number\":\"").append(escape(certificate_document_number)).append("\",");
            if (owner_inn != null)
                sb.append("\"owner_inn\":\"").append(escape(owner_inn)).append("\",");
            if (producer_inn != null)
                sb.append("\"producer_inn\":\"").append(escape(producer_inn)).append("\",");
            if (production_date != null)
                sb.append("\"production_date\":\"").append(escape(production_date)).append("\",");
            if (tnved_code != null)
                sb.append("\"tnved_code\":\"").append(escape(tnved_code)).append("\",");
            if (uit_code != null)
                sb.append("\"uit_code\":\"").append(escape(uit_code)).append("\",");
            if (uitu_code != null)
                sb.append("\"uitu_code\":\"").append(escape(uitu_code)).append("\",");

            if (sb.charAt(sb.length() - 1) == ',') {
                sb.deleteCharAt(sb.length() - 1);
            }
            sb.append("}");
            return sb.toString();
        }
    }
}
