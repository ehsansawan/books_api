# Books API | إدارة الكتب

تطبيق Java 17 باستخدام Spring Boot وMaven. تُحفظ الكتب في قائمة في الذاكرة، لذلك تبدأ بقائمة فارغة عند كل إعادة تشغيل للتطبيق.

## التشغيل باستخدام Docker

شغّل Docker Desktop وافتح PowerShell في المجلد الذي يحتوي على `pom.xml` و`docker-compose.yml`. يحتاج البناء الأول إلى اتصال بالإنترنت لتنزيل الصور والمكتبات.

```powershell
docker compose up --build
```

انتظر ظهور `Started BooksApplication`. اترك النافذة مفتوحة وافتح [قائمة الكتب](http://localhost:8080/api/books) في المتصفح. ظهور `[]` عند البداية يعني أن التطبيق يعمل والقائمة فارغة. للتوقف اضغط Ctrl+C ثم نفّذ `docker compose down`.

## تجربة العمليات

افتح نافذة PowerShell ثانية في المجلد نفسه. نفّذ الأمثلة بالترتيب.

### عرض الكتب وإضافة كتاب

```powershell
$url = 'http://localhost:8080/api/books'
curl.exe -i $url

$body = @{
    title = 'The Little Prince'
    author = 'Antoine de Saint-Exupery'
    isbn = '9780156012195'
    publishedYear = 1943
} | ConvertTo-Json

$book = Invoke-RestMethod -Uri $url -Method Post -ContentType 'application/json' -Body $body
$book
docker compose ps
curl.exe -i $url
```

يُرجع طلب الإضافة `201 Created` مع الكتاب ورقم يولّده التطبيق. يُرجع العرض `200 OK` ومصفوفة JSON تضمّ الكتاب. يمكنك تصوير نتيجة الأمرين الأخيرين معًا لإظهار الحاوية والاستجابة.

### التحقق من الأخطاء والحذف

```powershell
'{"title":"   ","author":"Sam"}' | curl.exe -i -H "Content-Type: application/json" --data-binary '@-' $url
'{"title":"Example","author":""}' | curl.exe -i -H "Content-Type: application/json" --data-binary '@-' $url
curl.exe -i -X DELETE "$url/$($book.id)"
curl.exe -i -X DELETE "$url/$($book.id)"
```

| الطلب | النتيجة المتوقعة |
| --- | --- |
| عنوان فارغ أو مفقود أو مسافات | `400` مع `{"message":"Title is required."}` |
| مؤلف فارغ أو مفقود أو مسافات | `400` مع `{"message":"Author is required."}` |
| حذف كتاب موجود | `204 No Content` |
| إعادة حذف الكتاب نفسه | `404 Not Found` مع رسالة تتضمن رقم الكتاب |

## تصميم الطبقات

- يستقبل [BookController](src/main/java/com/example/books/controller/BookController.java) طلبات HTTP على المسار `/api/books` ويستدعي واجهة `BookService`. يتولى `ApiExceptionHandler` تحويل الاستثناءات إلى استجابات JSON.
- يطبّق [BookServiceImpl](src/main/java/com/example/books/service/BookServiceImpl.java) قواعد التحقق، ويطلب التخزين والحذف عبر واجهة `BookRepository`.
- يدير [InMemoryBookRepository](src/main/java/com/example/books/repository/InMemoryBookRepository.java) قائمة `List<Book>` ويرقّم الكتب ويعيد نسخة للقراءة عند العرض. تتزامن عمليات القائمة حتى لا يتكرر رقم الكتاب عند وصول طلبين معًا.

يربط Spring الطبقات بحقن التنفيذ المناسب في المُنشئ (constructor) لكل صنف. لا يستورد المتحكم المستودع ولا يستدعيه.

## البناء المحلي والتكامل المستمر

إذا كان JDK 17 وMaven متوفرين، يمكن التشغيل من دون Docker بعد إيقاف أي نسخة أخرى تستخدم المنفذ 8080.

```powershell
mvn -B package
java -jar target/books-api.jar
```

ينفّذ [ملف GitHub Actions](.github/workflows/ci.yml) أمر البناء نفسه عند كل `push` على أي فرع. يبني [Dockerfile](Dockerfile) ملف JAR باستخدام Maven ثم ينسخه إلى صورة Java للتشغيل. يربط [Compose](docker-compose.yml) منفذ الحاوية 8080 بالمنفذ 8080 على الجهاز المحلي.
