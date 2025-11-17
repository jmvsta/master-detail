# Быстрый старт

## Локальная разработка

### Требования
- Java 21
- Gradle 8.5+
- Node.js 18+
- PostgreSQL 15

### Шаги

1. **Создайте базу данных PostgreSQL:**
```bash
psql -U postgres
CREATE DATABASE masterdetail;
\q
```

2. **Запустите Backend:**
```bash
./gradlew bootRun
```

3. **Запустите Frontend (в отдельном терминале):**
```bash
cd frontend
npm install
npm start
```

4. **Откройте приложение:**
- Frontend: http://localhost:3000
- Swagger: http://localhost:8080/swagger-ui.html
