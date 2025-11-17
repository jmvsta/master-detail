# Master-Detail Application

Приложение для управления документами и их спецификациями с архитектурой Master-Detail.

## Технологический стек

- **Backend**: Spring Boot 3.5.7, Java 21
- **Frontend**: React 18, TypeScript, Bootstrap 5
- **База данных**: PostgreSQL 15
- **API Documentation**: Swagger/OpenAPI 3
- **Контейнеризация**: Docker, Docker Compose

## Функциональность

### Master (Документы)
- Номер документа (уникальный)
- Дата документа
- Сумма документа (автоматически пересчитывается на основе спецификаций)
- Примечание

### Detail (Спецификации)
- Наименование
- Сумма

### Основные возможности
- ✅ CRUD операции для документов
- ✅ CRUD операции для спецификаций
- ✅ Автоматический пересчет суммы документа на основе спецификаций
- ✅ Проверка уникальности номера документа на уровне транзакции
- ✅ Логирование ошибок в отдельную таблицу БД (в отдельной транзакции)
- ✅ Связь один-ко-многим через маппинг таблицу
- ✅ ID с использованием sequence

## Структура проекта

```
master-detail/
├── src/                          # Backend (Spring Boot)
│   ├── main/
│   │   ├── java/
│   │   │   └── com/jmvstv_v/master_detail/
│   │   │       ├── config/       # Конфигурация (CORS, Swagger)
│   │   │       ├── controller/   # REST контроллеры
│   │   │       ├── dto/          # Data Transfer Objects
│   │   │       ├── entity/       # JPA сущности
│   │   │       ├── repository/   # JPA репозитории
│   │   │       └── service/      # Бизнес-логика
│   │   └── resources/
│   │       └── application.properties
├── frontend/                     # Frontend (React TypeScript)
│   ├── src/
│   │   ├── components/           # React компоненты
│   │   ├── services/             # API сервисы
│   │   └── types/                # TypeScript типы
│   ├── public/
│   └── package.json
└── README.md
```

## Требования

- для локальной разработки:
  - Java 21
  - Gradle 8.5+
  - Node.js 18+
  - PostgreSQL 15

## Локальная разработка

### 1. Настройка PostgreSQL

#### Установка PostgreSQL

1. Скачайте PostgreSQL с официального сайта: https://www.postgresql.org/download/windows/
2. Установите PostgreSQL 15
3. Установите пароль для пользователя бд

#### Создание базы данных

```bash
# Подключитесь к PostgreSQL
psql -U postgres

# Создайте базу данных
CREATE DATABASE masterdetail;

# Выйдите из psql
\q
```

### 2. Настройка Backend

```bash
# Убедитесь, что вы в корневой директории проекта
cd master-detail

# Обновите application.properties если нужно изменить настройки БД
# По умолчанию:
# - URL: jdbc:postgresql://localhost:5432/masterdetail
# - Username: 
# - Password: 

# Запустите приложение
./gradlew bootRun

# Или соберите и запустите JAR
./gradlew build
java -jar build/libs/master-detail-0.0.1-SNAPSHOT.jar
```

Backend будет доступен на http://localhost:8080

### 3. Настройка Frontend

```bash
# Перейдите в директорию frontend
cd frontend

# Установите зависимости
npm install

# Запустите приложение в режиме разработки
npm start
```

Frontend будет доступен на http://localhost:3000

## API Endpoints

### Документы

- `GET /api/documents` - Получить все документы
- `GET /api/documents/{id}` - Получить документ по ID
- `POST /api/documents` - Создать новый документ
- `PUT /api/documents/{id}` - Обновить документ
- `DELETE /api/documents/{id}` - Удалить документ

### Спецификации

- `POST /api/documents/{documentId}/specifications` - Добавить спецификацию к документу
- `DELETE /api/documents/{documentId}/specifications/{specificationId}` - Удалить спецификацию из документа

## Swagger UI

После запуска приложения, документация API доступна по адресу:
http://localhost:8080/swagger-ui.html

## Структура базы данных

### Таблицы

1. **documents** - Документы (Master)
   - `id` (BIGSERIAL, PRIMARY KEY)
   - `number` (VARCHAR, UNIQUE, NOT NULL)
   - `date` (DATE, NOT NULL)
   - `amount` (NUMERIC(19,2), NOT NULL)
   - `note` (VARCHAR(1000))

2. **specifications** - Спецификации (Detail)
   - `id` (BIGSERIAL, PRIMARY KEY)
   - `name` (VARCHAR, NOT NULL)
   - `amount` (NUMERIC(19,2), NOT NULL)

3. **document_specifications** - Маппинг таблица (Many-to-Many)
   - `id` (BIGSERIAL, PRIMARY KEY)
   - `document_id` (BIGINT, FOREIGN KEY -> documents.id)
   - `specification_id` (BIGINT, FOREIGN KEY -> specifications.id)

4. **error_logs** - Логи ошибок
   - `id` (BIGSERIAL, PRIMARY KEY)
   - `timestamp` (TIMESTAMP, NOT NULL)
   - `error_message` (VARCHAR(500), NOT NULL)
   - `details` (VARCHAR(1000))
   - `entity_type` (VARCHAR(100))
   - `operation` (VARCHAR(100))

### Sequences

- `document_seq` - для генерации ID документов
- `specification_seq` - для генерации ID спецификаций
- `document_specification_seq` - для генерации ID связей
- `error_log_seq` - для генерации ID логов ошибок

## Особенности реализации

### Автоматический пересчет суммы

Сумма документа автоматически пересчитывается при:
- Создании документа со спецификациями
- Обновлении документа (добавление/удаление спецификаций)
- Добавлении спецификации к документу
- Удалении спецификации из документа

### Проверка уникальности

Проверка уникальности номера документа выполняется на уровне транзакции:
- При создании документа
- При обновлении документа

При нарушении уникальности:
- Выбрасывается исключение с сообщением для пользователя
- Ошибка логируется в таблицу `error_logs` в отдельной транзакции

### Логирование ошибок

Ошибки логируются в таблицу `error_logs` с использованием отдельной транзакции (`REQUIRES_NEW`), чтобы гарантировать сохранение лога даже при откате основной транзакции.

## Устранение неполадок

### Проблема: Backend не может подключиться к PostgreSQL

**Решение:**
1. Убедитесь, что PostgreSQL запущен
2. Проверьте настройки в `application.properties`
3. Проверьте, что база данных `masterdetail` создана
4. Проверьте права доступа пользователя `postgres`

### Проблема: Frontend не может подключиться к Backend

**Решение:**
1. Убедитесь, что Backend запущен на порту 8080
2. Проверьте настройки CORS в `CorsConfig.java`
3. Проверьте переменную окружения `REACT_APP_API_URL` в frontend

### Проблема: Ошибка при сборке Docker образа

**Решение:**
1. Убедитесь, что все файлы на месте
2. Проверьте версии Java и Node.js в Dockerfile
3. Очистите кэш Docker: `docker system prune -a`

