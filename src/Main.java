import java.util.List;
import java.util.concurrent.TimeUnit;

public class Main {
    public static void main(String[] args) throws Exception {
        CrptApi api = new CrptApi(TimeUnit.SECONDS, 5);

        CrptApi.Document doc = new CrptApi.Document();
        doc.doc_id = "12345";
        doc.doc_status = "NEW";
        doc.doc_type = "LP_INTRODUCE_GOODS";
        doc.owner_inn = "1234567890";
        doc.producer_inn = "1234567890";
        doc.production_date = "2023-10-01";
        doc.production_type = "SELF_PRODUCED";

        CrptApi.Product product = new CrptApi.Product();
        product.tnved_code = "1234567890";
        product.uit_code = "010463003407002921wskg1E44R1qym2406401";

        doc.products = List.of(product);

        try {
            String response = api.createDocument(doc, "подпись_в_base64");
            System.out.println("Ответ API: " + response);
        } catch (Exception e) {
            System.err.println("Ошибка: " + e.getMessage());
        } finally {
            api.shutdown();
        }
    }
}
