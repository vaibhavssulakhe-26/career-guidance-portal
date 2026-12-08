# Career Guidance and Information Portal

A simple prototype: browse/search careers by category, take an interest
questionnaire, save & compare careers, book a counsellor appointment, and
an admin panel to manage careers, courses and announcements.

Stack: Java 17+ · Spring Boot (embedded Tomcat) · Spring Data JPA ·
H2 in-memory by default (MySQL settings are in
`src/main/resources/application.properties` as a commented block) ·
plain HTML/CSS/JavaScript in `src/main/resources/static` (no npm).

## Run steps

Prerequisite: a full JDK 17+ (not just a JRE), and Maven — or use the
included wrapper `./mvnw` which downloads Maven itself.

```bash
cd CareerGuidancePortal
./mvnw spring-boot:run        # or: mvn spring-boot:run
```

Then open http://localhost:8080

No database setup needed: on startup the app reseeds an in-memory H2
database with 5 categories, 15 careers, 10 courses, 2 announcements
and the demo users below.

> This laptop note: the default `java` here is a JRE without `javac`,
> so if plain `./mvnw spring-boot:run` fails to compile, run it with:
> `JAVA_HOME=/usr/lib/jvm/java-latest-openjdk ./mvnw spring-boot:run`

## Demo logins

| Username | Password   | Role    |
|----------|------------|---------|
| admin    | admin123   | ADMIN   |
| student  | student123 | STUDENT |

New students can also self-register from Login / Register.
Passwords are stored BCrypt-hashed; login uses a server session.

## Features

- Home page with search bar, category cards and announcements
- Career search by keyword + category filter, detail page with skills,
  qualifications, training routes, salary outlook and related courses
- 8-question interest questionnaire scored into Technology / Healthcare /
  Business / Creative / Education / Engineering, top 3 areas shown with links
- Save careers (login required) and compare any 2 side by side
- Counsellor appointment request form; admin can view requests
- Admin panel: add/edit/delete careers, courses, announcements

## Using MySQL instead of H2

In `application.properties`, uncomment the MySQL block at the bottom
(set your MySQL username/password and create the `career_portal`
database first), and comment out the H2 `spring.datasource` lines.

## Project layout

- `src/main/java/com/careerguidance/model` — User, Career, Category, Course,
  SavedCareer, Appointment, Announcement
- `src/main/java/com/careerguidance/repo` — Spring Data JPA repositories
- `src/main/java/com/careerguidance/controller/ApiController.java` — REST API under `/api`
- `src/main/java/com/careerguidance/DataSeeder.java` — startup seed data
- `src/main/resources/static` — `index.html`, `style.css`, `app.js`
