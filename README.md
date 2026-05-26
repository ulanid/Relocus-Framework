# Relocus - Інтелектуальна система автоматизованого тестування

## Тема бакалаврської роботи
РОЗРОБЛЕННЯ ІНТЕЛЕКТУАЛЬНОЇ СИСТЕМИ АВТОМАТИЗОВАНОГО ТЕСТУВАННЯ ВЕБ ПЛАТФОРМИ SOFT SKILLS SCHOOL ІЗ РОЗПІЗНАВАННЯМ ВЕБ-ЕЛЕМЕНТІВ

## Автор
**Войтович Уляна Сергіївна**

## Науковий керівник
**Мікусь Михайло Романович** - Senior Test Automation Engineer at Eleks

---

## Опис проєкту

**Relocus** - фреймворк автоматизованого тестування з вбудованим AI-модулем самовідновлення локаторів.

Однією з ключових проблем у підтримці автоматизованих тестів є нестабільність локаторів - після кожного оновлення інтерфейсу тестувальник змушений вручну знаходити та виправляти зламані XPath-вирази. Relocus вирішує цю проблему шляхом інтеграції локальної мовної моделі, яка аналізує HTML-контекст сторінки і автоматично генерує новий валідний локатор на основі семантичного опису елемента.

Фреймворк побудований на принципі мінімального втручання: тестувальнику достатньо описати елемент зрозумілою мовою через анотацію `@AIDescription` - решту бере на себе AI-модуль. Відновлені локатори кешуються у JSON-файлі, що дозволяє при повторних запусках обходитись без виклику моделі і значно скорочує час виконання тестів.

У цьому репозиторії фреймворк демонструється на прикладі тестування платформи **Soft Skills School** - але завдяки модульній архітектурі його можна адаптувати під будь-який веб-застосунок, замінивши лише Example project частину.

### Ключові можливості
- Автоматичне відновлення зламаних локаторів через AI (Ollama + LLaMA3)
- Кешування відновлених локаторів у `locators.json`
- Повторне використання кешу без виклику AI
- Семантичні описи елементів через анотацію `@AIDescription`
- Верифікація результатів через MongoDB
- Звітність через Allure Report

### Технічний стек
- Java 17
- Selenium WebDriver 4
- TestNG
- Maven
- Ollama (LLaMA3, Phi-3)
- MongoDB
- Allure Report

---

## Архітектура

Фреймворк розділений на дві незалежні частини:

```
Test Layer (UI) -> Business Object Layer (BO) -> Page Object Layer (PO) -> AI Module

[ Example project (налаштовується тестувальником) ] -> [ Common core ]
```

### Common core - не потребує змін

Це готовий AI-модуль, який обробляє відновлення локаторів. Тестувальник підключає його і використовує як є:

- `CustomElement` - розширений WebElement який автоматично викликає AI при невдалому пошуку
- `Decorator` - перехоплює ініціалізацію елементів через PageFactory і підключає AI-модуль
- `OllamaService` - відправляє запити до Ollama, отримує та валідує згенерований XPath
- `LocatorStorage` - зберігає та завантажує відновлені локатори з JSON-кешу

### Example project - налаштовується під конкретний проєкт

Це частина, яку тестувальник створює сам для свого застосунку:

- **Test Layer** (`src/test/java/ui/mvp/`) - тестові класи з анотаціями Allure
- **Business Object Layer** (`src/main/java/bo/mvp/`) - бізнес-логіка тестових сценаріїв
- **Page Object Layer** (`src/main/java/po/mvp/`) - опис сторінок з `@FindBy` та `@AIDescription`

Щоб адаптувати Relocus під інший застосунок, достатньо замінити вміст цих трьох папок - написати свої Page Object з описами елементів через `@AIDescription`, свої бізнес-об'єкти та тестові класи. Common core залишається незмінним.

### Тестові сценарії (для платформи Soft Skills School)
| Тест | Локаторів | Час відновлення (перший запуск) |
|------|-----------|----------------------------------|
| LoginTest | 5 | ~12 с |
| RegistrationTest | 11 | ~22 с |
| AddCharacteristicTest | 5 | ~17 с |
| AddSkillTest | 5 | ~18 с |
| CreateTestTest | 7 | ~20 с |
| TakeTestTest | 7 | ~25 с |

---

## Системні вимоги

Перед початком переконайтесь що встановлено:

- Java 17+ - [завантажити](https://adoptium.net)
- Maven 3.8+ - [завантажити](https://maven.apache.org/download.cgi)
- Node.js 18+ - [завантажити](https://nodejs.org)
- Google Chrome (остання версія)
- MongoDB Atlas (безкоштовний хмарний) або локальний MongoDB
- RAM 8GB+ (для запуску Ollama з LLaMA3)
- Вільне місце на диску: ~8GB (llama3 ~4.7GB, phi3 ~2.3GB)

> IntelliJ IDEA не є обов'язковим - всі команди виконуються через термінал. Якщо потрібна IDE - [завантажити безкоштовно](https://www.jetbrains.com/idea/download)

---

## Покрокова інструкція з розгортання

### Крок 1. Встановлення Ollama та AI-моделей

Ollama - це інструмент для запуску AI-моделей локально на вашому комп'ютері. Він необхідний для роботи AI-модуля відновлення локаторів.

**1.1** Завантажити та встановити Ollama з https://ollama.ai

**1.2** Завантажити моделі (llama3 ~4.7GB, phi3 ~2.3GB - може зайняти деякий час):
```bash
ollama pull llama3
ollama pull phi3
```

**1.3** Перевірити що моделі завантажились:
```bash
ollama list
```

Має з'явитись список з `llama3` та `phi3`.

---

### Крок 2. Клонування та налаштування фреймворку

**2.1** Клонувати репозиторій:
```bash
git clone https://github.com/ulanid/bachelor-voitovych.git
cd bachelor-voitovych
```

**2.2** Створити файл конфігурації на основі шаблону:
```bash
cp config.properties.example config.properties
```

**2.3** Відкрити `config.properties` і заповнити своїми даними:
```properties
browser=chrome
use_ai=true
mongodb_uri=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/?appName=<app>
mongodb_database=<назва бази даних>
base_url=http://localhost:3000/
```

**2.4** Встановити залежності Maven:
```bash
mvn clean install -DskipTests
```

---

### Крок 3. Розгортання платформи Soft Skills School

Для запуску тестів необхідна платформа Soft Skills School. Доступні дві версії:
- **Стабільна** - платформа в оригінальному вигляді
- **Модифікована** - платформа з навмисно перейменованими атрибутами елементів для демонстрації AI-відновлення локаторів

#### 3.1 Бекенд

**Стабільна версія:**
```bash
git clone https://github.com/Local-Test-Soft-Skills-School/backend.git
cd backend
npm install
```

**Модифікована версія:**
```bash
git clone https://github.com/Local-Test-Modified-Soft-Skills-School/backend.git
cd backend
npm install
```

Створити `.env` файл:
```bash
cp .env.example .env
```

Відкрити `.env` і заповнити:
```
MONGO_URL=mongodb+srv://<username>:<password>@<cluster>.mongodb.net/educationDB
PORT= 3001 / 5000 <- для стабільної та модифікованої версії відповідно
JWT_SECRET=<згенерувати командою: openssl rand -hex 32>
```

Запустити бекенд:
```bash
npm run start:dev
```

> Зупинити бекенд: `Ctrl+C` -> `y`

---

#### 3.2 Фронтенд

Відкрити новий термінал і клонувати потрібну версію:

**Стабільна версія:**
```bash
git clone https://github.com/Local-Test-Soft-Skills-School/frontend.git
cd frontend
npm install
npm start
```

**Модифікована версія:**
```bash
git clone https://github.com/Local-Test-Modified-Soft-Skills-School/frontend.git
cd frontend
npm install
npm start
```

Обидві версії запускаються на порті `3000`. Якщо запустити обидві одночасно - модифікована автоматично займе порт `3002`, тоді в `config.properties` змінити:
```properties
base_url=http://localhost:3002/
```

> Зупинити фронтенд: `Ctrl+C` -> `y`

---

#### 3.3 Налаштування тестового користувача

**3.3.1** Зареєструватись на платформі через браузер (`http://localhost:3000`)

**3.3.2** Відкрити MongoDB Atlas або локальний MongoDB і знайти колекцію `users`

**3.3.3** Знайти документ свого користувача за email і змінити поле `role`:
```json
{ "role": "ADMIN" }
```

> Без ролі ADMIN тести `AddCharacteristicTest`, `AddSkillTest` та `CreateTestTest` будуть падати - ці тести використовують адміністративні функції платформи.

Переконатись що база даних містить такі колекції: `users`, `characteristics`, `soft_skills`, `tests`, `questions`, `feedbacks`

---

### Крок 4. Запуск тестів

**4.1** Видалити результати попередніх запусків (якщо є):
```bash
rm -rf allure-results
```

**4.2** Запустити Ollama в окремому терміналі:
```bash
ollama serve
```

**4.3** Запустити всі тести:
```bash
mvn clean test
```
При першому запуску AI-модуль відновлюватиме локатори - це займе 2-3 хвилини. При повторних запусках локатори завантажуються з кешу і тести виконуються значно швидше.
АБО запустити окремий тест (наприклад тільки LoginTest):
```bash
mvn test -Dtest=LoginTest
```
Важливо: При запуску повного suite через mvn clean test додатково виконуються скріншоти сторінки та збір DOM після кожного тесту для Allure-звіту, що збільшує загальний час виконання. Запуск окремого тесту є швидшим і підходить для швидкої перевірки конкретного сценарію.

---

### Крок 5. Перегляд Allure-звіту

```bash
allure serve allure-results
```

Звіт відкриється у браузері автоматично. Рекомендована вкладка для перегляду - **Behaviors**, де тести згруповані за функціональністю платформи.

---

## Структура проєкту

```
src/
├── main/java/
│   ├── ai/           # Common core: OllamaService, LocatorStorage
│   ├── bo/mvp/       # Example project: Business Object Layer
│   ├── driver/       # Common core: WebDriver провайдер
│   ├── po/mvp/       # Example project: Page Object Layer
│   └── util/         # Common core: CustomElement, Decorator, MongoDB утиліти
└── test/java/
    └── ui/mvp/       # Example project: тестові класи
config.properties.example  # шаблон конфігурації
testng.xml                  # TestNG suite
```

---

## Як працює AI-відновлення локаторів

1. Selenium намагається знайти елемент по `@FindBy` XPath
2. Якщо елемент не знайдено - `CustomElement.init()` викликає `OllamaService`
3. AI отримує HTML-контекст сторінки та семантичний опис елемента з `@AIDescription`
4. LLaMA3 генерує новий XPath
5. Якщо XPath валідний і елемент знайдено - зберігається в `locators.json`
6. При наступному запуску - локатор завантажується з кешу без виклику AI