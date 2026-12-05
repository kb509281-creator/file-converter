# File Converter — JSON ⇄ XML ⇄ CSV

Консольна програма на Java, яка конвертує файли між форматами **JSON**, **XML** і **CSV**
в усіх шести напрямках:

| | → JSON | → XML | → CSV |
|---|:---:|:---:|:---:|
| **JSON** | — | ✅ | ✅ |
| **XML** | ✅ | — | ✅ |
| **CSV** | ✅ | ✅ | — |

Формат файлу визначається за **розширенням** (`.json`, `.xml`, `.csv`, регістр не важливий).

## Вимоги

* Java 17 або новіша
* Maven 3.8+ (або Maven Wrapper `./mvnw`, якщо він є в проєкті)

## Збірка

```bash
mvn clean package
```

Після збірки з'явиться виконуваний файл `target/file-converter.jar` (усі залежності вже всередині).
Щоб зібрати без запуску тестів: `mvn clean package -DskipTests`.

## Запуск

```bash
java -jar file-converter.jar --input input.json --output output.xml
```

| Параметр | Опис |
|---|---|
| `--input <файл>` | файл, який потрібно прочитати (`.json`, `.xml` або `.csv`) |
| `--output <файл>` | файл, який буде створено (`.json`, `.xml` або `.csv`); якщо він уже існує — буде перезаписаний, відсутні папки створюються автоматично |
| `--csv-mapping <колонки>` | *(опційно)* назви колонок для CSV-файлу **без заголовка**, через кому: `id,name,city` |
| `-h`, `--help` | показати довідку |

Параметри можна писати як `--input файл`, `-input файл` або `--input=файл`.

### Приклади (файли лежать у папці `examples/`)

```bash
# JSON → XML
java -jar target/file-converter.jar --input examples/people.json --output people-from-json.xml

# XML → JSON
java -jar target/file-converter.jar --input examples/people.xml --output people-from-xml.json

# CSV → JSON
java -jar target/file-converter.jar --input examples/people.csv --output people-from-csv.json

# JSON → CSV
java -jar target/file-converter.jar --input examples/people.json --output people-from-json.csv

# CSV → XML
java -jar target/file-converter.jar --input examples/people.csv --output people-from-csv.xml

# XML → CSV
java -jar target/file-converter.jar --input examples/people.xml --output people-from-xml.csv

# CSV без заголовка: назви колонок задаються параметром --csv-mapping
java -jar target/file-converter.jar --input examples/no-header.csv --output result.json --csv-mapping id,name,city
```

Код завершення: `0` — успіх, `1` — помилка конвертації, `2` — неправильні параметри командного рядка.

## Приклад результату

`examples/people.json` → CSV:

```csv
id,name,address.city
1,Anna,Kyiv
2,Ola,Lviv
```

`examples/people.csv` → XML:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<root>
  <item>
    <id>1</id>
    <name>Anna</name>
    <city>Kyiv</city>
  </item>
  <item>
    <id>2</id>
    <name>Ola</name>
    <city>Lviv</city>
  </item>
</root>
```

## Правила конвертації

Усі парсери перетворюють файл у спільне дерево даних (об'єкти, списки, прості значення),
а генератори записують це дерево у потрібний формат. Тому будь-яка пара форматів працює однаково.

**JSON**
* ключі зберігають порядок; числа та `true/false/null` читаються як є.

**XML**
* кореневий елемент стає ключем верхнього рівня: `<person>…</person>` → `{"person": {…}}`;
* елемент із текстом → рядок, порожній елемент → порожній рядок;
* однакові елементи, що повторюються, → список;
* атрибути → ключі з `@` (`@id`), текст поряд із вкладеними елементами → ключ `#text`;
* при записі: об'єкт з одним ключем дає кореневий елемент (`{"person": {…}}` → `<person>`),
  в усіх інших випадках корінь називається `root`; список на верхньому рівні дає елементи `<item>`;
  ключі, які не можна використати як назву тега, виправляються (`first name` → `first_name`).

**CSV**
* перший рядок — заголовок (або назви беруться з `--csv-mapping`), роздільник — кома;
* значення в лапках можуть містити коми та переноси рядків; порожні рядки пропускаються;
* усі значення з CSV є рядками (`"30"`, а не `30`), щоб нічого не втратити під час конвертації;
* при записі вкладені значення «розгортаються» в колонки: `address.city`, `tags[0]`;
  заголовок містить усі колонки з усіх рядків, відсутнє значення дає порожню клітинку;
* для запису береться список рядків: якщо дані загорнуті в об'єкти з одним ключем
  (`{"users": [ … ]}`, `<root><item>…</item></root>`), вони автоматично «розгортаються».

## Обробка помилок

Програма не показує технічні stack trace, а пише зрозумілі повідомлення:

* файл не знайдено, це папка, файл не читається, файл не в UTF-8;
* невалідні JSON / XML / CSV (із номером рядка й колонки, де це можливо);
* невідоме розширення файлу, однаковий формат на вході й виході, один і той самий файл на вході й виході;
* `--csv-mapping` для не-CSV файлу, рядок CSV з більшою кількістю значень, ніж колонок, дублікати назв колонок;
* XML з `DOCTYPE` відхиляється (захист від XXE-атак).

Якщо конвертація не вдалася, вихідний файл не створюється.

## Архітектура

```
src/main/java/com/example/converter
├── cli        Main, CliApplication, CliArgumentParser, CliArguments, CliUsageException
├── parser     Parser, ParserFactory, DefaultParserFactory,
│              JacksonJsonParser, DomXmlParser, OpenCsvParser
├── generator  Generator, GeneratorFactory, DefaultGeneratorFactory,
│              JacksonJsonGenerator, DomXmlGenerator, OpenCsvGenerator
├── convert    ConversionStrategy, ParserGeneratorStrategy, ConversionStrategyFactory, ConverterFacade
└── utils      FileFormat, FileUtils, TreeUtils, XmlNames, ConversionOptions, ConversionException
src/test/java  юніт-тести (JUnit 5 + Mockito) з тією ж структурою пакетів
```

### Патерни GoF

| Патерн | Де використано |
|---|---|
| **Factory Method / Abstract Factory** | `ParserFactory` і `GeneratorFactory` створюють потрібний парсер/генератор за форматом файлу |
| **Strategy** | `ConversionStrategy` — один сценарій конвертації; `ConversionStrategyFactory` обирає сценарій за парою форматів |
| **Adapter** | `JacksonJson*` (бібліотека Jackson), `OpenCsv*` (OpenCSV), `DomXml*` (стандартний DOM) приховують бібліотеки за інтерфейсами `Parser` / `Generator` |
| **Facade** | `ConverterFacade` — один простий метод `convert(input, output, options)` для CLI |

### SOLID

* **S** — кожен клас має одну відповідальність (парсинг, генерація, вибір сценарію, робота з файлами, CLI);
* **O** — новий формат додається новим парсером/генератором і рядком у фабриці, решта коду не змінюється;
* **L** — будь-яка реалізація `Parser` / `Generator` / `ConversionStrategy` взаємозамінна;
* **I** — інтерфейси маленькі (`Parser` та `Generator` мають по одному методу);
* **D** — `ConverterFacade`, `ConversionStrategyFactory` і `CliApplication` залежать від інтерфейсів, залежності передаються через конструктор (це дозволяє підміняти їх у тестах через Mockito).

## Тести

```bash
mvn test
```

* **JUnit 5** — тести парсерів, генераторів, утиліт, розбору аргументів;
* **Mockito** — тести `ConverterFacade`, `ConversionStrategyFactory`, `CliApplication` (залежності підміняються моками);
* `ConversionIntegrationTest` — усі шість напрямків конвертації на справжніх файлах.
