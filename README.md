# 💳 ComptezyPay

Современный мини-банк на Spring Boot: регистрация пользователей, JWT-авторизация, кошельки в RUB / USD / EUR, пополнение, снятие, переводы между пользователями и обмен валют с комиссией.

![Java](https://img.shields.io/badge/Java-21-orange) ![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.3-green) ![PostgreSQL](https://img.shields.io/badge/PostgreSQL-16-blue) ![JWT](https://img.shields.io/badge/JWT-Security-red)

## Возможности

- Регистрация и вход по email и паролю
- Пароли хранятся в виде BCrypt-хэша,_openai
- JWT-токен сроком на 24 часа
- Автоматическое создание 3 кошельков: RUB, USD, EUR
- Пополнение и снятие средств
- Переводы между пользователями по email
- Обмен валют с комиссией 1%
- Дневной лимит 100 000 ₽ на переводы, снятие и обмен
- История всех операций
- Swagger UI и красивый веб-интерфейс на главной странице

## Технологии

- Java 21
- Spring Boot 4.1.3
- Spring Security + JWT (JJWT)
- Spring Data JPA / Hibernate
- PostgreSQL 16
- Lombok
- SpringDoc OpenAPI (Swagger)
- HTML + Tailwind CSS на фронтенде

## Как запустить локально

### 1. Установи зависимости

- Java 21
- PostgreSQL 16

### 2. Создай базу данных

В pgAdmin создай базу:

```text
nexopay_db
```

Если при установке PostgreSQL ты задал другой пароль, измени его в файле:

```text
src/main/resources/application.yaml
```

Таблицы создадутся автоматически благодаря `ddl-auto: update`.

### 3. Запусти приложение

В IntelliJ IDEA нажми Play у класса:

```text
NexoPayApplication
```

Или через терминал:

```bash
./mvnw spring-boot:run
```

### 4. Открой приложение

- Интерфейс банка: http://localhost:8080/
- Swagger UI: http://localhost:8080/swagger-ui.html

## Демо-сценарий

1. Зарегистрируй пользователя `petr@mail.com`
2. Зарегистрируй второго пользователя `anna@mail.com`
3. Войди под Petr
4. Пополни RUB-кошелёк
5. Переведи часть средств Anna
6. Обменяй RUB на USD
7. Сними часть средств и проверь дневной лимит

## API

| Метод | Endpoint | Описание |
|---|---|---|
| POST | `/api/auth/register` | Регистрация |
| POST | `/api/auth/login` | Вход, получение JWT |
| GET | `/api/wallets/my` | Мои кошельки |
| POST | `/api/wallets/deposit` | Пополнение |
| POST | `/api/wallets/withdraw` | Снятие |
| POST | `/api/transfers` | Перевод пользователю |
| POST | `/api/exchange` | Обмен валют |
| GET | `/api/transactions/my` | История операций |

Защищённые запросы требуют заголовок:

```text
Authorization: Bearer <token>
```

## Курсы обмена для демо

- USD = 90 RUB
- EUR = 98 RUB
- Комиссия обмена: 1%

## Структура проекта

```text
src/main/java/com/nexopay/nexopay
├── config       # Security, JWT-фильтр, Swagger
├── controller   # REST-контроллеры
├── dto          # Запросы и ответы API
├── exception    # Обработка ошибок
├── model        # Сущности и enum
├── repository   # Spring Data JPA репозитории
└── service      # Бизнес-логика
```

## Безопасность

- BCrypt для паролей
- Stateless JWT-сессии
- Отправитель перевода определяется из токена, а не из тела запроса
- Проверка баланса и дневного лимита

> JWT-секрет в демо-версии захардкожен в `JwtService`. В продакшене его нужно вынести в переменную окружения.

## Дальнейшее развитие

- Роли USER / ADMIN и админка
- Реальные курсы валют по API
- Уведомления по email
- Отдельный React-фронтенд
- Тесты и Docker Compose