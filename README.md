# 🎬 Cinema Management System

A comprehensive Cinema Management System built with **Spring Boot** for managing movies, theaters, showtimes, bookings, customers, and payments. This project was developed as a university project demonstrating full-stack Java web development.

![Java](https://img.shields.io/badge/Java-21-orange?style=flat-square&logo=openjdk)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.0-green?style=flat-square&logo=springboot)
![H2 Database](https://img.shields.io/badge/Database-H2-blue?style=flat-square)
![Thymeleaf](https://img.shields.io/badge/Template-Thymeleaf-darkgreen?style=flat-square)
![Bootstrap](https://img.shields.io/badge/UI-Bootstrap%205-purple?style=flat-square&logo=bootstrap)

## 📋 Table of Contents

- [Features](#-features)
- [Tech Stack](#-tech-stack)
- [Project Structure](#-project-structure)
- [Getting Started](#-getting-started)
- [API Endpoints](#-api-endpoints)
- [Contributing](#-contributing)
- [License](#-license)

## ✨ Features

### 7 Core Modules

| Module | Description |
|--------|-------------|
| 🎬 **Movie Management** | Add, edit, delete movies with details like genre, duration, rating |
| 🎭 **Theater Management** | Manage theaters with seating capacity, type (Standard/VIP/IMAX/Dolby) |
| 🕐 **Showtime Scheduling** | Schedule movie screenings with pricing and seat availability |
| 🎫 **Booking & Reservation** | Book tickets with automatic seat management |
| 👥 **Customer Management** | Customer profiles with membership tiers (Regular/Silver/Gold/Platinum) |
| 💳 **Payment Processing** | Multiple payment methods with transaction tracking |
| 📊 **Reporting & Analytics** | Dashboard with revenue, booking stats, and customer analytics |

### Additional Features

- ✅ Auto-generated booking references and transaction IDs
- ✅ Membership-based discount system (up to 15% for Platinum members)
- ✅ Loyalty points tracking
- ✅ RESTful API for all modules
- ✅ Responsive dark-themed UI (Netflix-inspired)
- ✅ Sample data auto-loading on first run
- ✅ H2 Database Console for development

## 🛠 Tech Stack

- **Backend:** Java 21, Spring Boot 3.2.0
- **Database:** H2 (Embedded, file-based)
- **ORM:** Spring Data JPA / Hibernate
- **Template Engine:** Thymeleaf
- **Frontend:** Bootstrap 5.3, Bootstrap Icons
- **Build Tool:** Maven

## 📁 Project Structure

```
cinema-management-system/
├── src/main/java/com/cinema/
│   ├── CinemaManagementApplication.java
│   ├── config/
│   │   └── DataLoader.java
│   ├── controller/
│   │   ├── MovieController.java
│   │   ├── TheaterController.java
│   │   ├── ShowtimeController.java
│   │   ├── CustomerController.java
│   │   ├── BookingController.java
│   │   ├── PaymentController.java
│   │   ├── ReportingController.java
│   │   └── WebController.java
│   ├── model/
│   │   ├── Movie.java
│   │   ├── Theater.java
│   │   ├── Showtime.java
│   │   ├── Customer.java
│   │   ├── Booking.java
│   │   └── Payment.java
│   ├── repository/
│   │   └── [6 JPA Repositories]
│   └── service/
│       └── [7 Service Classes]
├── src/main/resources/
│   ├── application.properties
│   └── templates/
│       ├── index.html
│       ├── layout.html
│       ├── movies/
│       ├── theaters/
│       ├── showtimes/
│       ├── customers/
│       ├── bookings/
│       ├── payments/
│       └── reports/
├── pom.xml
├── LICENSE
├── CONTRIBUTING.md
└── README.md
```

## 🚀 Getting Started

### Prerequisites

- Java 17 or higher (Java 21 recommended)
- Maven 3.6+ (or use the included Maven wrapper)

### Installation

1. **Clone the repository**
   ```bash
   git clone https://github.com/YOUR_USERNAME/cinema-management-system.git
   cd cinema-management-system
   ```

2. **Build the project**
   ```bash
   mvn clean install
   ```

3. **Run the application**
   ```bash
   mvn spring-boot:run
   ```

4. **Access the application**
   - **Web UI:** http://localhost:8080
   - **H2 Console:** http://localhost:8080/h2-console
     - JDBC URL: `jdbc:h2:file:./data/cinemadb`
     - Username: `admin`
     - Password: `admin`

### Sample Data

On first run, the application automatically loads:
- 5 Movies (Inception, The Dark Knight, Interstellar, etc.)
- 4 Theaters (Standard, VIP, IMAX, Dolby Atmos)
- 15 Showtimes
- 5 Sample Customers

## 🔌 API Endpoints

### Movies API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/movies` | Get all movies |
| GET | `/api/movies/{id}` | Get movie by ID |
| POST | `/api/movies` | Create new movie |
| PUT | `/api/movies/{id}` | Update movie |
| DELETE | `/api/movies/{id}` | Delete movie |

### Bookings API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/bookings` | Get all bookings |
| POST | `/api/bookings` | Create booking |
| POST | `/api/bookings/{id}/confirm` | Confirm booking |
| POST | `/api/bookings/{id}/cancel` | Cancel booking |

### Reports API
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/reports/dashboard` | Dashboard summary |
| GET | `/api/reports/revenue/daily` | Daily revenue report |
| GET | `/api/reports/movies/top` | Top performing movies |
| GET | `/api/reports/customers/analytics` | Customer analytics |

> 📝 See all endpoints in the Reports Dashboard or use tools like Postman.

## 🤝 Contributing

Contributions are welcome! Please see [CONTRIBUTING.md](CONTRIBUTING.md) for guidelines.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.

## 👨‍💻 Author

**University Project** - Cinema Management System

---

⭐ Star this repository if you find it helpful!
