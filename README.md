# BerryChat - Phase 1: setup, database, sign-up and login

## 1. Install
JDK 21, Maven, MySQL Server + Workbench, Postman, Git.
VS Code extensions: "Extension Pack for Java" and "Spring Boot Extension Pack".
Check with `java -version` (must say 21) and `mvn -version`.

## 2. Project
Unzip and open the `berrychat` folder in VS Code. It is already created, so you don't need to generate one.
(To make one yourself at start.spring.io: Maven, Java 21, and Spring Web, Spring Data JPA, Validation,
OAuth2 Resource Server (includes Spring Security and JWT), MySQL Driver.)

Code is in `src/main/java/com/berrychat/chat`:
entity = database table, repository = queries, service = rules, controller = URLs,
dto = request/response shapes, config = security, exception = error messages.
The web page is in `src/main/resources/static`.

## 3. MySQL (run in Workbench as root, with your own password)
    CREATE DATABASE berrychat CHARACTER SET utf8mb4;
    CREATE USER 'berrychat'@'localhost' IDENTIFIED BY 'your-password';
    GRANT ALL PRIVILEGES ON berrychat.* TO 'berrychat'@'localhost';
Hibernate creates the `users` table on first run.

## 4. Run (VS Code terminal, cmd)
    set DB_PASSWORD=your-password
    set JWT_SECRET=type-at-least-32-random-characters-here
    mvn spring-boot:run
Open http://localhost:8080

## 5. Postman
- POST http://localhost:8080/api/auth/register, Body > raw > JSON:
  {"username":"star_one","email":"one@test.com","password":"password123"}
- POST /api/auth/login with email and password. Copy the `token`.
- GET /api/users/me, Authorization > Bearer Token > paste it. Without a token you get 401.

## 6. GitHub (create an empty repo first)
    git init
    git add .
    git commit -m "Phase 1: authentication"
    git branch -M main
    git remote add origin https://github.com/YOUR_NAME/berrychat.git
    git push -u origin main

## Ideas used here
A password hash (BCrypt) can be checked but not reversed. A JWT is a signed pass the browser
sends with each request, so the server can tell who you are.

## Phase 2: live chat
Run as before (stop the old server first). New tables are created automatically.
The page loads the STOMP library from a CDN, so you need internet.

Test with two users: open http://localhost:8080 in a normal window and in an Incognito window,
log in as a different user in each, search the other's username, click it, and send messages.
Refresh a window: the history should still be there.

Postman (Bearer token): GET /api/users?q=star, POST /api/conversations {"userId":2},
GET /api/conversations, GET /api/conversations/1/messages (another user's id gives 403).

## Account deletion
Run the test with `mvn test` (uses an in-memory database, not your MySQL).

### Backups and logs
Deletion removes data from the live database only. For a complete policy:
- Keep backups encrypted, access-limited, and expire them on a fixed schedule (for example 30 days).
- Keep a list of deleted user IDs outside the database backups, and delete them again after any restore.
- MySQL binary logs also hold old rows: set `binlog_expire_logs_seconds` to match your retention.
- Never log message text, passwords or tokens. Rotate application logs and delete old ones.
- Tell users in your privacy notice how long backups and logs are kept.

## Files, edit/delete, typing, online
Uploads are saved in the `uploads` folder (5 MB limit). Delete removes a message for both users. Online status refreshes every 10 seconds.

## Folder structure
    .gitignore
    README.md
    pom.xml
    src/main/java/com/berrychat/chat/ChatApplication.java
    src/main/java/com/berrychat/chat/config/WebSocketConfig.java
    src/main/java/com/berrychat/chat/controller/AccountController.java
    src/main/java/com/berrychat/chat/controller/AuthController.java
    src/main/java/com/berrychat/chat/controller/ChatController.java
    src/main/java/com/berrychat/chat/controller/MessageController.java
    src/main/java/com/berrychat/chat/dto/ChatDtos.java
    src/main/java/com/berrychat/chat/dto/Dtos.java
    src/main/java/com/berrychat/chat/entity/Conversation.java
    src/main/java/com/berrychat/chat/entity/ConversationMember.java
    src/main/java/com/berrychat/chat/entity/Message.java
    src/main/java/com/berrychat/chat/entity/MessageReadStatus.java
    src/main/java/com/berrychat/chat/entity/User.java
    src/main/java/com/berrychat/chat/exception/ApiExceptionHandler.java
    src/main/java/com/berrychat/chat/repository/ConversationMemberRepository.java
    src/main/java/com/berrychat/chat/repository/ConversationRepository.java
    src/main/java/com/berrychat/chat/repository/MessageReadStatusRepository.java
    src/main/java/com/berrychat/chat/repository/MessageRepository.java
    src/main/java/com/berrychat/chat/repository/UserRepository.java
    src/main/java/com/berrychat/chat/security/SecurityConfig.java
    src/main/java/com/berrychat/chat/service/AccountService.java
    src/main/java/com/berrychat/chat/service/AuthService.java
    src/main/java/com/berrychat/chat/service/ChatService.java
    src/main/java/com/berrychat/chat/service/FileStore.java
    src/main/resources/application.properties
    src/main/resources/static/css/style.css
    src/main/resources/static/index.html
    src/main/resources/static/js/app.js
    src/main/resources/static/js/chat.js
    src/main/resources/static/js/extra.js
    src/test/java/com/berrychat/chat/AccountDeletionTest.java
    src/main/resources/static/img/ (avatars and login art)

## Password reset
"Forgot your password?" makes an 8-digit code, valid for 15 minutes.
Without mail settings, the code is printed in the VS Code terminal (local testing only).
To send real email with Gmail, turn on 2-Step Verification, create an App Password, then before `mvn spring-boot:run`:

    set SPRING_MAIL_HOST=smtp.gmail.com
    set SPRING_MAIL_USERNAME=you@gmail.com
    set SPRING_MAIL_PASSWORD=your-app-password
