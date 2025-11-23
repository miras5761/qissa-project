# QISSA Backend API

Backend система для интерактивных детских сказок.

## Запуск проекта

1. Клонировать репозиторий
2. Установить зависимости: `mvn clean install`
3. Запустить: `mvn spring-boot:run`

## API Endpoints

### Аутентификация
- `POST /api/auth/register` - Регистрация
- `POST /api/auth/login` - Вход
- `POST /api/auth/child-login` - Вход для детей по PIN

### Сказки
- `GET /api/stories` - Получить сказки с фильтрами
- `GET /api/stories/{id}` - Получить сказку по ID
- `GET /api/stories/recommended` - Рекомендованные сказки
- `POST /api/stories` - Создать сказку (авторы)

### AI Генерация
- `POST /api/ai/generate-story` - Сгенерировать сказку через ИИ

### Детские профили
- `POST /api/users/children` - Создать детский профиль
- `GET /api/users/children` - Получить детские профили

### Чтение
- `POST /api/reading/start/{storyId}` - Начать чтение
- `PUT /api/reading/progress/{storyId}` - Обновить прогресс
- `POST /api/reading/complete/{storyId}` - Завершить чтение

## Роли пользователей
- PARENT - Родитель
- CHILD - Ребенок
- AUTHOR - Автор сказок