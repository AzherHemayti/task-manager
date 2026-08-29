# Task Manager — Spring Boot Mini Project

Ek complete Task Manager application: **Java Spring Boot backend (REST API)** + **HTML/CSS/JS frontend** jo library "card catalog" ke design se inspire hai. Poora project ek hi Maven project ke andar hai — backend aur frontend dono sath chalte hain.

---

## 1. Ye Project Kya Karta Hai

Ye ek **to-do / task management app** hai jisme aap:
- Naye tasks bana sakte hain (title, description, due date ke sath)
- Sare tasks browser mein dekh sakte hain — index-card style UI mein
- Kisi task ko **completed** mark kar sakte hain (ek "DONE" stamp lag jata hai)
- Tasks ko **edit** kar sakte hain
- Tasks **delete** kar sakte hain
- Tasks ko status ke hisaab se **filter** kar sakte hain (All / Pending / Completed)
- Title se tasks **search** kar sakte hain

Sab kuch ek hi browser tab mein hota hai (`http://localhost:8080`) — koi Postman ya separate tool ki zaroorat nahi.

---

## 2. Architecture — Ye Kaam Kaise Karta Hai

Project do hisso mein bata hai jo **ek hi server (port 8080)** se serve hote hain:

```
Browser (Frontend)  ⇄  Spring Boot Server (Backend)  ⇄  H2 Database (memory mein)
   index.html            REST API + Business Logic         tasks table
```

### Data kahan se aa raha hai? (Step-by-step flow)

1. **Browser** mein jab aap `http://localhost:8080` kholte hain, Spring Boot `src/main/resources/static/index.html` file serve karta hai (Spring Boot ka built-in rule: `static/` folder ki files automatically web root pe available hoti hain).

2. Page load hote hi, `index.html` ke andar JavaScript (`fetch('/api/tasks')`) ek HTTP request bhejta hai backend ko — **same server, same port**, isliye koi CORS issue nahi hota.

3. Request pehle **`TaskController`** (`controller/TaskController.java`) tak pohanchti hai. Ye layer sirf HTTP requests ko handle karti hai — URL, method (GET/POST/etc.), aur request body ko samajhti hai.

4. Controller aage **`TaskService`** (`service/TaskService.java`) ko call karta hai. Ye layer **business logic** rakhti hai — jaise "agar task na mile to error do", ya "task complete mark karne se pehle usko dhoondo".

5. Service aage **`TaskRepository`** (`repository/TaskRepository.java`) ko call karta hai. Ye Spring Data JPA ka interface hai — isme koi manual SQL nahi likhna padta, Spring khud query bana leta hai method ke naam se (jaise `findByCompleted`).

6. Repository **H2 Database** se baat karta hai — ye ek **in-memory database** hai, matlab ye data RAM mein store hota hai, kisi file mein nahi.

7. Data wapas usi path se return hota hai: `H2 → Repository → Service → Controller → JSON response → Browser`. Frontend JavaScript is JSON ko le kar cards render kar deta hai.

### ⚠️ Important: Data kahan tak rehta hai?

H2 **in-memory** database hai — iska matlab:
- Jab tak app chal rahi hai, data available hai.
- **Jab app band karein (Ctrl+C), sara data delete ho jata hai.**
- Har baar app restart karne pe, `DataSeeder.java` (`config/DataSeeder.java`) 3 sample tasks dobara insert kar deta hai — taake demo ke liye khali screen na dikhe.

Agar aap chahte hain ke data **permanently save** rahe (app band karne ke baad bhi), to H2 ki jagah **MySQL ya PostgreSQL** use karna hoga — is README ke "Next Steps" section mein bataya gaya hai.

---

## 3. Project Structure

```
task-manager/
├── pom.xml                                     Maven config — dependencies yahan defined hain
├── src/main/java/com/example/taskmanager/
│   ├── TaskManagerApplication.java             App ka entry point (main method)
│   ├── controller/
│   │   └── TaskController.java                 REST endpoints (/api/tasks/...)
│   ├── service/
│   │   └── TaskService.java                    Business logic
│   ├── repository/
│   │   └── TaskRepository.java                 Database access (Spring Data JPA)
│   ├── model/
│   │   └── Task.java                           Entity — ye hi "tasks" table ka structure hai
│   ├── exception/
│   │   ├── TaskNotFoundException.java          Custom error jab task na mile
│   │   └── GlobalExceptionHandler.java         Sare errors ko clean JSON mein convert karta hai
│   └── config/
│       └── DataSeeder.java                     Startup pe sample data dalta hai
└── src/main/resources/
    ├── application.properties                  Database aur server settings
    └── static/
        └── index.html                          Poora frontend (HTML+CSS+JS ek hi file mein)
```

---

## 4. Tech Stack

| Layer          | Technology                          |
|-----------------|--------------------------------------|
| Backend         | Java 17, Spring Boot 3.3.2           |
| Database access | Spring Data JPA (Hibernate)          |
| Database        | H2 (in-memory)                       |
| Validation      | Jakarta Bean Validation              |
| Frontend        | Plain HTML, CSS, JavaScript (no framework) |
| Build tool      | Maven                                |

**Note on running it:** Bun ya Node.js is project ko run **nahi** kar sakte — wo JavaScript/TypeScript runtimes hain. Ye ek Java project hai, isliye ise **Maven** aur **Java** se hi run kiya ja sakta hai (neeche instructions hain).

---

## 5. How to Run

### Prerequisites
Apke computer pe ye do cheezein installed honi chahiye:

1. **Java 17 ya usse naya version**
   Check karein: `java -version`
   Nahi hai to yahan se install karein: https://adoptium.net

2. **Maven**
   Check karein: `mvn -version`
   Nahi hai to yahan se install karein: https://maven.apache.org/download.cgi
   (Ya phir IntelliJ IDEA / Eclipse use karein — dono mein Maven built-in hota hai, alag se install karne ki zaroorat nahi.)

### Steps (Terminal se)

```bash
# 1. Zip file ko extract karein aur project folder mein jayein
cd task-manager

# 2. App run karein
mvn spring-boot:run
```

Terminal mein ye line dikhne pe app ready hai:
```
Started TaskManagerApplication in X.XXX seconds
```

### Steps (IDE se — IntelliJ / Eclipse / VS Code)
1. Project folder ko IDE mein open karein (Maven project detect ho jayega automatically).
2. `TaskManagerApplication.java` file open karein.
3. `main` method ke pas green ▶ Run button click karein.

### App Access Karein
- **Frontend (poori app):** `http://localhost:8080`
- **H2 Database Console** (optional — data ko table form mein dekhne ke liye):
  `http://localhost:8080/h2-console`
  - JDBC URL: `jdbc:h2:mem:taskdb`
  - Username: `sa`
  - Password: *(khali chodein)*
  - "Connect" pe click karein, phir left side "TASKS" table pe click karke data dekh sakte hain.

---

## 6. API Endpoints (Backend Reference)

Ye endpoints frontend khud use karta hai, lekin aap inhe Postman/curl se bhi directly test kar sakte hain.

| Method | Endpoint                     | Kaam                              |
|--------|-------------------------------|------------------------------------|
| GET    | `/api/tasks`                  | Sare tasks list karein             |
| GET    | `/api/tasks?completed=true`   | Sirf completed tasks               |
| GET    | `/api/tasks?completed=false`  | Sirf pending tasks                 |
| GET    | `/api/tasks?search=spring`    | Title mein keyword search karein   |
| GET    | `/api/tasks/{id}`             | Ek specific task get karein        |
| POST   | `/api/tasks`                  | Naya task banayein                 |
| PUT    | `/api/tasks/{id}`             | Task ki details update karein      |
| PATCH  | `/api/tasks/{id}/complete`    | Task ko completed mark karein      |
| DELETE | `/api/tasks/{id}`             | Task delete karein                 |

### Example Requests (curl)

**Naya task banayein:**
```bash
curl -X POST http://localhost:8080/api/tasks \
  -H "Content-Type: application/json" \
  -d '{"title": "Docker seekhein", "description": "Containers samjhein", "dueDate": "2026-09-01"}'
```

**Sare tasks dekhein:**
```bash
curl http://localhost:8080/api/tasks
```

**Task complete mark karein (id=1):**
```bash
curl -X PATCH http://localhost:8080/api/tasks/1/complete
```

**Task delete karein (id=1):**
```bash
curl -X DELETE http://localhost:8080/api/tasks/1
```

---

## 7. Troubleshooting

| Problem | Solution |
|---|---|
| `mvn: command not found` | Maven install nahi hai — upar diye gaye link se install karein, ya IDE use karein |
| Port 8080 already in use | `application.properties` mein `server.port=8080` ko `server.port=8081` (ya koi aur number) kar dein |
| Restart karne pe purane tasks gayab | Normal hai — H2 in-memory hai, restart pe reset ho jata hai (Section 2 dekhein) |
| Browser pe blank page | Confirm karein URL `http://localhost:8080` hai (na ke `/api/tasks`), aur terminal mein "Started TaskManagerApplication" dikh raha ho |

---

## 8. Next Steps (Agar Project Ko Aage Badhana Ho)
- **MySQL/PostgreSQL** use karein H2 ki jagah — taake data restart ke baad bhi save rahe
- **Spring Security** add karke login/authentication lagayein
- **Pagination + sorting** add karein bade data ke liye
- **Swagger/OpenAPI** documentation add karein (`springdoc-openapi` dependency se)
- Deployment: Railway, Render, ya Docker container ke zariye online host karein
