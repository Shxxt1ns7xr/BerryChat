
# BerryChat

### Real-time conversations. A little sweeter.

BerryChat is a browser-based messaging application built using **Java 21 and Spring Boot**. It aims to provide a simple, secure, and interactive space where users can connect and communicate.

The project combines a Java backend, relational database management, and WebSocket-based communication to build a full-stack real-time messaging platform.

---

##  Features

-  Secure user authentication and authorization
-  User profile management
-  Search and discover users
-  Private one-to-one conversations
-  Real-time messaging using WebSockets
-  Persistent message storage using MySQL
-  Message seen receipts
-  Real-time notifications
-  Account deletion and associated data cleanup

---

## 🛠️ Tech Stack

| Technology | Purpose |
|---|---|
| Java 21 | Backend programming |
| Spring Boot 4.2.1 | Application framework |
| Spring Security | Authentication and security |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| MySQL | Relational database |
| Spring WebSocket | Real-time communication |
| STOMP | Messaging protocol |
| Spring Boot Validation | Input validation |
| Spring Boot Mail | Email functionality |
| OAuth2 Resource Server | Resource server security |
| H2 Database | Testing |
| HTML5 | Frontend structure |
| CSS3 | Frontend styling |
| JavaScript | Frontend functionality |
| Maven | Build management |

---

## 🏗️ Architecture

BerryChat follows a layered Spring Boot architecture.

```text
                BERRYCHAT
                    |
          HTML / CSS / JavaScript
                    |
              REST API / HTTP
                    |
                    ▼
               SPRING BOOT
                    |
       ┌────────────┼────────────┐
       |            |            |
   Controller    Security    Validation
       |
       ▼
   Service Layer
       |
       ▼
  Repository Layer
       |
       ▼
  Spring Data JPA
       |
       ▼
      MySQL


      REAL-TIME COMMUNICATION
                 |
                 ▼
         Spring WebSocket
                 |
                 ▼
          STOMP Protocol
                 |
                 ▼
         Live Messaging
```

## 🔒 Security

BerryChat focuses on secure application development through:

- Spring Security for authentication and authorization.
- Secure password hashing.
- Protected application resources.
- Server-side permission validation.
- User-specific access to conversations and messages.
- Database integrity and relationship management.

---

## 🎯 Project Goals

BerryChat is developed to explore real-world software engineering concepts, including:

- Backend development with Spring Boot.
- RESTful API development.
- Authentication and authorization.
- Relational database management.
- Object-relational mapping with Hibernate.
- Real-time communication using WebSockets.
- Secure user and conversation management.

---

## 👨‍💻 Author

**Dimple Pawa**

GitHub: [@Shxxt1ns7xr](https://github.com/Shxxt1ns7xr)

---

<p align="center">
  <b>BerryChat</b>
  <br/>
  <i>Real-time conversations. A little sweeter.</i>
</p>

<p align="center">
  If you like this project, consider giving it a ⭐
</p>
