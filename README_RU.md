# QA-Shop — учебный проект Java + Playwright + Allure + Jenkins

## Что внутри

- Java 21 + Spring Boot — небольшое тестируемое приложение интернет-магазина.
- Playwright for Java — UI-автоматизация браузера Chromium.
- JUnit 5 — тестовый фреймворк.
- Allure JUnit Jupiter — сбор результатов для Allure Report.
- Jenkinsfile — пример CI pipeline для Jenkins на Windows-агенте.

## 1. Что установить

1. JDK 21 (проверь: `java -version`).
2. Apache Maven 3.6.3 или новее (проверь: `mvn -version`).
3. IntelliJ IDEA или Visual Studio Code.
4. Git — если будешь подключать проект к Jenkins через репозиторий.
5. Для локального Allure-отчёта — Allure Report Commandline.
6. Для Jenkins — Jenkins и плагины Pipeline, JUnit и Allure.

Первый запуск Maven скачает зависимости. Playwright также установит браузерные компоненты.

## 2. Открыть проект

Распакуй архив, открой папку `QA-Shop` в IDE и дождись импорта Maven.

## 3. Запустить само приложение

В терминале из корневой папки:

```bash
mvn spring-boot:run
```

Открой в браузере:

`http://localhost:8080`

Проверка API:

`http://localhost:8080/api/products`

Остановить приложение: `Ctrl + C`.

## 4. Запустить автоматизированные тесты

Тесты сами поднимают Spring Boot на случайном свободном порту, поэтому отдельно запускать приложение перед тестами не нужно.

```bash
mvn clean test
```

При первом запуске Playwright может скачать Chromium. Если браузер не найден, установи Chromium командой:

```bash
mvn exec:java -Dexec.mainClass=com.microsoft.playwright.CLI -Dexec.args="install chromium"
```

В проект уже добавлен `exec-maven-plugin`, поэтому команда доступна без дополнительной настройки.

Результаты JUnit: `target/surefire-reports/`

Результаты Allure: `target/allure-results/`

## 5. Создать Allure HTML-отчёт

Установи Allure Report Commandline и добавь его `bin` в PATH. Проверь:

```bash
allure --version
```

После `mvn clean test` выполни:

```bash
allure serve target/allure-results
```

Команда соберёт отчёт и откроет его в браузере.

Альтернативно:

```bash
allure generate target/allure-results -o target/allure-report --clean
allure open target/allure-report
```

Важно: `allure-results` — это исходные файлы результатов, а `allure-report` — готовый HTML-отчёт. Не удаляй `allure-results`, пока не построил отчёт.

## 6. Что именно проверяют тесты

| Тест | Проверка |
|---|---|
| `productCatalogShouldBeDisplayed` | Каталог отображается, есть три товара |
| `shouldAddProductToCart` | Товар добавляется, счётчик и сумма меняются |
| `shouldRemoveProductFromCart` | Товар удаляется, корзина становится пустой |
| `checkoutShouldRequireCustomerName` | Нельзя оформить заказ без имени |
| `shouldCompleteOrder` | Заказ оформляется, корзина очищается |

Тесты находятся в `src/test/java/com/example/qashop/ShopUiTest.java`.

## 7. Подключение к Jenkins

### 7.1. Установить плагины

В Jenkins открой Manage Jenkins -> Plugins и установи:
- Pipeline;
- JUnit;
- Allure.

Перезапусти Jenkins, если он попросит.

### 7.2. Настроить Allure Commandline

1. Открой Manage Jenkins -> Tools.
2. Найди Allure Commandline installations.
3. Нажми Add Allure Commandline.
4. В поле Name укажи точно `Allure` — это имя используется в Jenkinsfile.
5. Выбери автоматическую установку или укажи локальный путь к установленному Allure Commandline.
6. Сохрани настройки.

### 7.3. Добавить проект в Git

Из корня проекта:

```bash
git init
git add .
git commit -m "Initial QA-Shop project"
```

Создай репозиторий в Git-платформе и отправь туда проект. Не загружай папку `target`.

### 7.4. Создать Pipeline

1. В Jenkins нажми New Item.
2. Введи имя `QA-Shop-Pipeline`.
3. Выбери Pipeline.
4. В разделе Pipeline выбери Pipeline script from SCM.
5. SCM: Git.
6. Укажи URL своего репозитория и credentials, если репозиторий приватный.
7. Script Path: `Jenkinsfile`.
8. Сохрани и нажми Build Now.

Jenkins скачает код, выполнит `mvn clean test`, затем опубликует Allure-отчёт и JUnit-результаты.

### Важно про агент Jenkins

Этот Jenkinsfile использует команду `bat`, то есть рассчитан на Windows-агент с установленными JDK 21 и Maven. Для Linux-агента замени `bat 'mvn -B clean test'` на `sh 'mvn -B clean test'`.

Если Jenkins запущен как служба Windows, убедись, что у учётной записи службы есть доступ к JDK и Maven, а переменные PATH/JAVA_HOME настроены для этой службы.

## 8. Как объяснить проект на экзамене

1. Spring Boot — приложение, которое тестируем.
2. Playwright — инструмент для управления браузером: открывает страницы, нажимает кнопки, вводит текст и проверяет элементы.
3. JUnit 5 — запускает тестовые методы и определяет их результат.
4. Allure — получает результаты тестов, шаги, метаданные и вложения, после чего формирует понятный отчёт.
5. Jenkins — CI-сервер, который получает код из Git, запускает Maven-тесты и публикует отчёт.

Ключевая последовательность:

`Git -> Jenkins -> Maven -> JUnit + Playwright -> allure-results -> Allure Report`

## 9. Полезные команды для демонстрации

```bash
# Запустить приложение
mvn spring-boot:run

# Запустить все тесты с очисткой старых результатов
mvn clean test

# Запустить один тестовый класс
mvn -Dtest=ShopUiTest test

# Запустить один тестовый метод
mvn -Dtest=ShopUiTest#shouldCompleteOrder test

# Открыть Allure-отчёт
allure serve target/allure-results

# Собрать JAR приложения
mvn clean package -DskipTests
```

## 10. Возможные проблемы

- `mvn is not recognized` — Maven не установлен или его `bin` не добавлен в PATH.
- `JAVA_HOME is not defined` — настрой JAVA_HOME на JDK 21.
- Playwright не находит Chromium — установи браузерные компоненты Playwright.
- Allure не создаёт отчёт — проверь, что после тестов существует `target/allure-results` и в нём есть файлы.
- Jenkins не находит Allure — проверь имя установки в Manage Jenkins -> Tools: оно должно совпадать с `Allure` в Jenkinsfile.
- Jenkins не находит Maven — установи Maven на агент или настрой Maven в Manage Jenkins -> Tools и используй `withMaven`, если установлен соответствующий Pipeline Maven Integration plugin.

## Документация

- Playwright Java: https://playwright.dev/java/docs/intro
- Allure JUnit Jupiter: https://allurereport.org/docs/junit-jupiter/
- Spring Boot: https://docs.spring.io/spring-boot/
- Jenkins Pipeline: https://www.jenkins.io/doc/book/pipeline/
- Jenkins Allure Plugin: https://plugins.jenkins.io/allure-jenkins-plugin/
