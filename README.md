# 🔋 SocialBattery

**Understand your social energy. Manage your interactions. Take control of your balance.**

SocialBattery is a full-stack web application designed to help individuals understand, track, and manage their social energy through interaction tracking, personalized analytics, and intelligent insights.

The platform allows users to monitor their social battery, record daily interactions, identify energy patterns, and make informed decisions about their social well-being.

## 📌 Project Overview

SocialBattery provides a centralized platform to understand how everyday social interactions influence personal energy levels.

It combines a Spring Boot REST API backend with a React-based frontend and a PostgreSQL database to deliver a secure and interactive experience.

## 🎯 Problem Statement

Social interactions affect individuals differently. Certain activities may improve energy levels, while others can cause mental or emotional exhaustion.

However, people often lack a structured way to record these interactions, recognize patterns, and understand how their social activities influence their energy.

## 💡 Proposed Solution

SocialBattery offers a digital platform that helps users:

- Track their social interactions.
- Monitor their social battery levels.
- Analyze daily and historical energy patterns.
- Compare the impact of different interactions.
- Receive personalized recommendations and insights.
- Manage their account and security settings.

## ✨ Key Features

### 🔐 Authentication & Security
- User registration and login.
- JWT-based authentication.
- BCrypt password hashing.
- Secure password recovery.
- Security question management.
- Profile and password management.

### 🔋 Social Battery Management
- Monitor social battery levels.
- Track battery history.
- Compare battery levels across interactions.
- View battery analytics.
- Receive personalized recommendations.

### 📊 Interaction Tracking & Insights
- Record and manage social interactions.
- Analyze interaction intensity and impact.
- View daily interaction trends.
- Explore personalized interaction insights.
- Identify patterns in social energy levels.

### 📈 Dashboard & Analytics
- Personalized dashboard.
- Battery statistics and history.
- Daily trends and visual analytics.
- Interaction insights and recommendations.

## 🛠️ Technology Stack

| Technology | Purpose |
|---|---|
| Java | Backend programming |
| Spring Boot | REST API development |
| Spring Security | Application security |
| Spring Data JPA | Database operations |
| JWT | Authentication |
| BCrypt | Password hashing |
| PostgreSQL | Database |
| Neon | Cloud-hosted PostgreSQL |
| React | Frontend development |
| TypeScript | Type-safe frontend development |
| Vite | Frontend build tool |
| Tailwind CSS | UI styling |
| Recharts | Data visualization |
| Axios | API communication |
| Maven | Backend build management |
| Git & GitHub | Version control |

## 🏗️ System Architecture

SocialBattery follows a full-stack client-server architecture.

```text
          React Frontend
          (TypeScript + Vite)
                 |
                 | HTTP / REST API
                 | JWT Authentication
                 |
          Spring Boot Backend
                 |
       -----------------------
       |          |          |
   Controllers  Services  Security
       |          |          |
       -----------------------
                 |
          Spring Data JPA
                 |
          PostgreSQL
             (Neon)
```

## 📂 Project Structure

```text
SocialBattery/
│
├── backend/
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/SocialBattery/
│   │   │   │   ├── config/
│   │   │   │   ├── controller/
│   │   │   │   ├── dto/
│   │   │   │   ├── entity/
│   │   │   │   ├── repository/
│   │   │   │   ├── security/
│   │   │   │   └── service/
│   │   │   └── resources/
│   │   └── test/
│   ├── pom.xml
│   ├── mvnw
│   └── mvnw.cmd
│
├── frontend/
│   ├── public/
│   ├── src/
│   │   ├── components/
│   │   ├── context/
│   │   ├── hooks/
│   │   ├── layouts/
│   │   ├── pages/
│   │   ├── services/
│   │   ├── types/
│   │   └── utils/
│   ├── package.json
│   └── vite.config.ts
│
├── .gitignore
└── README.md
```

## ⚙️ Installation & Setup

### Prerequisites

- JDK 21 or compatible Java environment.
- Node.js and npm.
- PostgreSQL database (local or Neon).
- Git.

### 1. Clone the Repository

```bash
git clone https://github.com/namithmodagala247/SocialBattery.git
cd SocialBattery
```

### 2. Configure Backend

Navigate to the backend directory:

```bash
cd backend
```

Configure the required environment variables:

```text
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_base64_encoded_secret
```

Ensure the database connection URL in `application.properties` points to your PostgreSQL database.

**Important:** Never commit actual database credentials or JWT secrets to GitHub.

Run the backend:

Windows:

```powershell
.\mvnw.cmd spring-boot:run
```

Linux/macOS:

```bash
./mvnw spring-boot:run
```

Backend default address:

```text
http://localhost:8080
```

### 3. Configure Frontend

Open another terminal:

```bash
cd frontend
npm install
```

Start the development server:

```bash
npm run dev
```

Frontend default address:

```text
http://localhost:5173
```

### 4. Build Frontend

```bash
npm run build
```

### 5. Run Backend Tests

From the backend directory:

```bash
.\mvnw.cmd clean test
```

## 🔄 User Workflow

1. Register a new account.
2. Log in securely.
3. Access the personalized dashboard.
4. Record social interactions.
5. Monitor social battery levels.
6. Explore battery history and analytics.
7. Analyze daily interaction trends.
8. View personalized insights and recommendations.
9. Manage profile and security settings.

## 🚀 Future Enhancements

- AI-powered social energy predictions.
- Advanced personalized recommendations.
- Mood and emotional pattern tracking.
- Calendar integration and activity planning.
- Enhanced data visualization.
- Mobile application support.
- More advanced behavioral analytics.

## 👨‍💻 Developer

**Namith Modagala**

GitHub: [@namithmodagala247](https://github.com/namithmodagala247)

## 📄 License

This project is currently developed for learning and development purposes. A formal open-source license can be added later.

---

⭐ If you find this project interesting, consider starring the repository!