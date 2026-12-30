# ShareIt

Для сборки нужны JDK 21 и Maven. Выполните в корне проекта:

```sh
mvn clean package
```

Тесты используют H2. Для обычного запуска создайте базу PostgreSQL
`shareit` на localhost:5432. Пользователь по умолчанию — `postgres`.
Укажите пароль в переменной окружения `DB_PASSWORD` или создайте
`shareIt-server/shareit-local.properties` со строкой
`shareit.local.password=ваш_пароль`. Этот файл исключён из Git.
URL и пользователя можно изменить через `SPRING_DATASOURCE_URL`
и `SPRING_DATASOURCE_USERNAME`.

Из корня проекта запустите в отдельных терминалах:

```sh
java -jar shareIt-server/target/shareit-server-0.0.1-SNAPSHOT.jar
java -jar shareIt-gateway/target/shareit-gateway-0.0.1-SNAPSHOT.jar
```

В IntelliJ IDEA запускайте `ShareItApp` из модуля `shareit-server`
и `ShareItGatewayApp` из `shareit-gateway`.
Отправляйте запросы на http://localhost:8080. Gateway проверяет данные
и обращается к серверу на http://localhost:9090.
