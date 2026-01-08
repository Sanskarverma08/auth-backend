# 🔐 Secure Authentication Backend

A production-grade authentication and authorization backend built with **Java Spring Boot**. Implements enterprise-level security practices including JWT authentication, role-based access control, and brute-force protection.

![Java](https://img.shields.io/badge/Java-17%2B-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2-green?style=flat-square&logo=springboot)
![License](https://img.shields.io/badge/License-MIT-blue?style=flat-square)

## ✨ Features

- 🔑 **User Registration & Login** with strong password validation
- 🎫 **JWT Authentication** (Access Token + Refresh Token)
- 👥 **Role-Based Access Control** (USER & ADMIN roles)
- 🛡️ **Brute-Force Protection** with automatic account locking
- 📧 **Two-Factor Authentication** (Email OTP)
- 🔒 **Security Headers** (CORS, CSP, HSTS)
- 🗄️ **H2/MySQL Database** support

## 🛠️ Tech Stack

| Technology | Purpose |
|------------|---------|
| Java 17+ | Programming Language |
| Spring Boot 3.2 | Application Framework |
| Spring Security | Authentication & Authorization |
| Spring Data JPA | Database Access |
| JWT (JJWT) | Token-based Authentication |
| BCrypt | Password Hashing |
| H2 / MySQL | Database |
| Maven | Build Tool |

## 🚀 Quick Start

### Prerequisites
- Java JDK 17 or higher
- Maven (or use included Maven wrapper)

### Run the Application

```bash
# Clone the repository
git clone https://github.com/YOUR_USERNAME/auth-backend.git
cd auth-backend

# Run with Maven wrapper
./mvnw spring-boot:run -DskipTests

# Or on Windows
.\mvnw.cmd spring-boot:run -DskipTests
```

The server starts at `http://localhost:8080`

### Default Admin Credentials
- **Email:** `admin@example.com`
- **Password:** `Admin@123`

> ⚠️ **Change the default password in production!**

## 📡 API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/login` | User login |
| POST | `/api/auth/verify-otp` | Verify 2FA OTP |
| POST | `/api/auth/refresh` | Refresh access token |
| POST | `/api/auth/logout` | Logout user |

### User Profile
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/users/me` | Get current user profile |
| PUT | `/api/users/me` | Update profile |

### Admin (Requires ADMIN role)
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/admin/users` | List all users |
| GET | `/api/admin/users/{id}` | Get user by ID |
| DELETE | `/api/admin/users/{id}` | Delete user |
| POST | `/api/admin/users/{id}/unlock` | Unlock account |
| PUT | `/api/admin/users/{id}/roles` | Update user roles |

## 🔧 Configuration

### Environment Variables

| Variable | Description | Default |
|----------|-------------|---------|
| `JWT_SECRET` | JWT signing secret | (random) |
| `DB_USERNAME` | Database username | sa |
| `DB_PASSWORD` | Database password | (empty) |
| `MAIL_HOST` | SMTP server host | smtp.gmail.com |
| `MAIL_USERNAME` | Email username | - |
| `MAIL_PASSWORD` | Email password | - |

### H2 Console (Development)
- URL: `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:authdb`
- Username: `sa`
- Password: *(empty)*

## 📁 Project Structure

```
src/main/java/com/auth/
├── AuthApplication.java      # Entry point
├── config/                   # Configuration classes
├── controller/               # REST controllers
├── dto/                      # Request/Response objects
├── entity/                   # JPA entities
├── exception/                # Exception handling
├── repository/               # Data access layer
├── security/                 # Security configuration
└── service/                  # Business logic
```

## 🔐 Security Features

| Feature | Implementation |
|---------|---------------|
| Password Hashing | BCrypt (10 rounds) |
| Token Expiry | Access: 15 min, Refresh: 7 days |
| Account Lock | After 5 failed attempts |
| Lock Duration | 30 minutes |
| CORS | Configurable origins |
| CSRF | Disabled (stateless API) |

## 📝 License

This project is licensed under the MIT License.

## 🤝 Contributing

Contributions are welcome! Please feel free to submit a Pull Request.

---

⭐ **Star this repo if you find it helpful!**
