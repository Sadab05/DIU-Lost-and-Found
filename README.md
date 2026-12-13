# DIU Lost & Found Portal

A beginner-friendly, full-stack Java OOP university mini-project built for **Daffodil International University (DIU)** using **Spring Boot 3.4**, **Spring Data JPA**, **MySQL**, **Spring Security**, and **Thymeleaf** with pure HTML5 + CSS3 styled to match the official DIU Student Portal.

---

## Features

- **Public Student Portal (No Login Required):**
  - **Dashboard (`/`):** DIU Student Portal-style hero banner with live stats, quick-action tiles, keyword + category search, and all campus Lost/Found posts.
  - **Lost Items (`/lost`) & Found Items (`/found`):** Dedicated filtered views with one-click **"I Found This"** and **"Claim Item"** buttons.
  - **Post a Query (`/post/new`):** Report lost or found items with Jakarta Bean Validation inline errors and optional photo upload (saved locally to `/uploads/`).
  - **Helpdesk Requests (`/posts/{id}/request`):** Submit ownership claims (`CLAIM`) or found-item drop-off reports (`FOUND_REPORT`) and receive a **Helpdesk Reference ID** (`DIU-HD-XXXX`).
- **Secure Admin Helpdesk (`/admin/**`):**
  - **Admin Login (`/admin/login`):** Protected with Spring Security + BCrypt hashing + CSRF tokens.
  - **Admin Dashboard (`/admin/dashboard`):** Review pending requests, **Confirm & Approve** (marks item `RESOLVED`), **Reject** (reverts item back to `OPEN` when no other pending requests remain), and delete spam/invalid posts.
- **Automatic Sample Data:** On first startup with an empty database, `DataInitializer` automatically inserts **6 realistic DIU campus posts** (3 Lost, 3 Found) and **2 pending helpdesk requests**.

---

## Prerequisites

- **Java 17+** (JDK 17 or newer)
- **Maven 3.9+** (or IntelliJ IDEA with bundled Maven)
- **MySQL 8.x** running locally (e.g., MySQL Server or XAMPP)

---

## How to Run the Project

### 1. Configure MySQL Credentials
Open `src/main/resources/application.properties` and update your local MySQL username and password:

```properties
spring.datasource.username=root
spring.datasource.password=YOUR_MYSQL_PASSWORD
```

> **Note:** Make sure your MySQL server is running on port `3306`. You do **not** need to manually create the database or tables — `createDatabaseIfNotExist=true` and `spring.jpa.hibernate.ddl-auto=update` will automatically create `diu_lost_found_db`, `item_posts`, and `helpdesk_requests`.

### 2. Optional: Add Your PNG Logo
The portal already renders a crisp vector DIU crest logo (`src/main/resources/static/images/diu-logo.svg`) automatically as a fallback.  
If you want to use your original PNG crest image, simply copy it to:

```text
src/main/resources/static/images/diu-logo.png
```

All pages check `/images/diu-logo.png` first and fall back to `/images/diu-logo.svg` automatically.

### 3. Run with Maven (Terminal)
From the project root folder:

```bash
mvn spring-boot:run
```

### 4. Or Run with IntelliJ IDEA
1. Open the project folder (`DIU Lost and Found`) in IntelliJ IDEA.
2. Wait for Maven to download dependencies automatically.
3. Open `src/main/java/com/diu/lostandfound/DiuLostAndFoundApplication.java`.
4. Click the green **Run** button beside `main()`.

### 5. Open in Browser
- **Public Student Portal:** `http://localhost:8080`
- **Admin Login:** `http://localhost:8080/admin/login`

---

## Default Admin Login Credentials

| Field | Value |
|---|---|
| **Login URL** | `http://localhost:8080/admin/login` |
| **Username** | `admin` |
| **Password** | `12345678` |

*(Configured using BCrypt in `SecurityConfig.java`.)*

---

## Project Structure

```text
src/main/java/com/diu/lostandfound/
├── DiuLostAndFoundApplication.java      # Spring Boot entry point
├── config/
│   ├── DataInitializer.java             # Seeds 6 sample posts & 2 pending requests on first run
│   ├── SecurityConfig.java              # Spring Security (ROLE_ADMIN, BCrypt, CSRF)
│   └── WebConfig.java                   # Serves uploaded photos from /uploads/**
├── controller/
│   ├── PublicPortalController.java      # Handles /, /lost, /found, /post/new, /posts/{id}/request
│   └── AdminController.java             # Handles /admin/login, /admin/dashboard, approve/reject/delete
├── model/
│   ├── BaseEntity.java                  # Abstract parent entity (id, createdAt, @PrePersist)
│   ├── ItemPost.java                    # item_posts table entity (extends BaseEntity)
│   ├── HelpdeskRequest.java             # helpdesk_requests table entity (extends BaseEntity)
│   ├── PostType.java                    # Enum: LOST, FOUND
│   ├── PostStatus.java                  # Enum: OPEN, PENDING_APPROVAL, RESOLVED
│   ├── RequestType.java                 # Enum: CLAIM, FOUND_REPORT
│   └── RequestStatus.java               # Enum: PENDING, APPROVED, REJECTED
├── repository/
│   ├── ItemPostRepository.java          # Spring Data JPA interface for item_posts
│   └── HelpdeskRequestRepository.java   # Spring Data JPA interface for helpdesk_requests
└── service/
    ├── ItemPostService.java             # Business logic & image upload for posts
    └── HelpdeskRequestService.java      # Claim/Found verification workflow logic
```

---

## OOP Viva Cheat Sheet

Use this quick reference to explain every OOP & Spring Boot concept directly from your code during your viva:

| Concept | How It Is Demonstrated in This Project | Exact File & Lines |
|---|---|---|
| **Abstraction** | `BaseEntity` is declared `public abstract class BaseEntity` with `@MappedSuperclass` so it cannot be instantiated directly. `ItemPostRepository` and `HelpdeskRequestRepository` are interfaces hiding SQL/JDBC details behind `JpaRepository`. | `model/BaseEntity.java` (L19), `repository/ItemPostRepository.java` (L20) |
| **Inheritance** | Both `ItemPost` and `HelpdeskRequest` use `extends BaseEntity` to inherit common `id`, `createdAt`, `@PrePersist`, and getters/setters without repeating code. | `model/ItemPost.java` (L24), `model/HelpdeskRequest.java` (L27) |
| **Encapsulation** | All entity attributes are `private` with explicit public constructors, getters, and setters (no Lombok), plus Bean Validation annotations (`@NotBlank`, `@Size`, `@NotNull`) protecting data integrity. | `model/ItemPost.java` (L26–L206), `model/HelpdeskRequest.java` (L29–L169) |
| **Polymorphism** | Spring injects runtime proxy implementations for `ItemPostRepository`, `HelpdeskRequestRepository`, `PasswordEncoder` (`BCryptPasswordEncoder`), and `CommandLineRunner` (`DataInitializer`) via their interface types. | `config/SecurityConfig.java` (L26–L30), `service/ItemPostService.java` (L58–L64) |
| **Enums (Type Safety)** | Fixed domain states (`LOST`/`FOUND`, `OPEN`/`PENDING_APPROVAL`/`RESOLVED`, `CLAIM`/`FOUND_REPORT`, `PENDING`/`APPROVED`/`REJECTED`) are modeled as Java `enum` classes instead of error-prone raw strings. | `model/PostType.java`, `model/PostStatus.java`, `model/RequestType.java`, `model/RequestStatus.java` |
| **Association (`@ManyToOne`)** | Each `HelpdeskRequest` holds a reference to its parent `ItemPost` via `@ManyToOne` + `@JoinColumn(name = "post_id")`, creating the foreign-key relationship in MySQL. | `model/HelpdeskRequest.java` (L29–L31) |
| **Dependency Injection (DI)** | Controllers and Services declare `private final` dependencies and receive them via **Constructor Injection** instead of creating objects with `new`. | `controller/PublicPortalController.java` (L38–L42), `service/HelpdeskRequestService.java` (L30–L34) |
| **MVC Architecture** | **Model:** `model/` entities & `service/` business rules; **View:** `resources/templates/*.html` (Thymeleaf); **Controller:** `PublicPortalController` & `AdminController` mapping HTTP requests to views. | `model/`, `service/`, `controller/`, `templates/` |
