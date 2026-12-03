# Student Housing Management System

A full-stack web app for student housing. Students search listings by budget, room count and neighbourhood; property managers create, edit and delete their listings. I built it while learning RESTful web services: a Java (Jersey / JAX-RS) API over MySQL, with a React + TypeScript frontend.

**Demo video:** [REST API implementation, Student Housing Portal](https://youtu.be/DDn99701Zek)
**Project report (French):** [Plateforme_de_Logement_etudiant_.pdf](Plateforme_de_Logement_etudiant_.pdf)

## Stack

| Layer | Tools |
|---|---|
| Backend | Java (compiled for Java 11, developed on JDK 21), Jersey 2.34 (JAX-RS), Maven, deployed as a WAR on Apache Tomcat 8.5 |
| Database | MySQL 8 via MySQL Connector/J 8.0.27, plain JDBC with prepared statements |
| Frontend | React 18, TypeScript 5, Vite 5, Tailwind CSS 3, Lucide icons |

## How it fits together

```
React (Vite dev server :5173)  --/api-->  Jersey REST API on Tomcat :8080  -->  MySQL
```

In development, Vite proxies every `/api` request to Tomcat (see `student-housing-client/vite.config.ts`), so the browser only ever talks to `localhost:5173`.

## Features

- Create, edit and delete property listings
- Search by minimum and maximum price, minimum number of rooms and neighbourhood
- Form validation with inline error messages
- Responsive layout for mobile and desktop

## API

| Method | Path | Description |
|---|---|---|
| GET | `/api/properties` | List all properties |
| GET | `/api/properties/{id}` | Get one property |
| POST | `/api/properties` | Create a property |
| PUT | `/api/properties/{id}` | Update a property |
| DELETE | `/api/properties/{id}` | Delete a property |
| GET | `/api/properties/search?minPrice=&maxPrice=&minRooms=&neighborhood=` | Search; every parameter is optional |

## Running it locally

### 1. Database

```sql
CREATE DATABASE student_housing;
USE student_housing;

CREATE TABLE properties (
    id INT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(100) NOT NULL,
    description TEXT,
    price DECIMAL(10,2) NOT NULL,
    rooms INT NOT NULL,
    address VARCHAR(200) NOT NULL,
    neighborhood VARCHAR(100),
    contact_phone VARCHAR(20)
);
```

### 2. Backend

The API reads its database settings from environment variables, so no credentials are stored in the code:

| Variable | Default |
|---|---|
| `DB_URL` | `jdbc:mysql://localhost:3306/student_housing` |
| `DB_USER` | `root` |
| `DB_PASSWORD` | empty (the XAMPP / fresh MySQL default) |

Set them where Tomcat can see them, for example in `$CATALINA_HOME/bin/setenv.sh` (`setenv.bat` on Windows):

```bash
export DB_USER=root
export DB_PASSWORD=your_mysql_password
```

Then build and deploy:

```bash
cd java-app
mvn clean package
# copy target/student-housing-1.0-SNAPSHOT.war into Tomcat's webapps/ folder
```

The API is then available at `http://localhost:8080/student-housing-1.0-SNAPSHOT/api/properties`.

### 3. Frontend

```bash
cd student-housing-client
npm install
npm run dev
```

Open http://localhost:5173.

## Project structure

```
student-housing/
├── java-app/                      Backend
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/housing/
│       │   ├── config/            Database settings and Jersey/CORS setup
│       │   ├── dao/               JDBC data access
│       │   ├── model/             Property entity
│       │   └── resources/         REST endpoints
│       └── webapp/WEB-INF/web.xml
└── student-housing-client/        Frontend
    ├── src/
    │   ├── components/            Layout, property card and forms, search form
    │   ├── pages/                 Property list page
    │   ├── services/              API calls
    │   └── types/                 TypeScript types
    └── vite.config.ts             Dev server and /api proxy
```

## Limitations

This is a learning project, not a production system:

- There is no authentication, so anyone who can reach the API can create, edit or delete listings.
- CORS is configured in three places (`web.xml`, `JerseyConfig` and `PropertyResource`) and only allows `http://localhost:5173`; a real deployment should keep a single configuration.
- Errors are logged with `System.out` and returned to the client as plain text.
