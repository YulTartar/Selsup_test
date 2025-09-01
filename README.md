# CrptApi – Тестовое задание

## 📌 Описание
Проект реализует клиент для работы с API **Честного знака**.  
Класс `CrptApi`:
- Thread-safe;
- Поддерживает ограничение количества запросов к API за указанный интервал времени;
- Реализует метод `createDocument` для создания документа «Ввод в оборот товара, произведенного в РФ».

## 🛠 Технологии
- Java 11
- HttpClient (стандартный в Java 11)
- Без сторонних библиотек

## 🚀 Как использовать
1. Создайте экземпляр API:
   ```java
   CrptApi api = new CrptApi(TimeUnit.SECONDS, 5);
2. Сформируйте документ:
  ```java
   CrptApi.Document doc = new CrptApi.Document();
    doc.doc_id = "12345";
    doc.doc_status = "NEW";
    doc.doc_type = "LP_INTRODUCE_GOODS";
    doc.owner_inn = "1234567890";
    doc.producer_inn = "1234567890";
    doc.production_date = "2023-10-01";
    doc.production_type = "SELF_PRODUCED";
    doc.products = List.of(new CrptApi.Product());
3. Отправьте запрос:
  ```java
   String response = api.createDocument(doc, "подпись_в_base64");
    System.out.println(response);

