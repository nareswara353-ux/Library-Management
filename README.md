# Library Management System

Sistem manajemen perpustakaan berbasis web — Spring Boot 3 + Thymeleaf + MySQL.

## Tech Stack

| Komponen | Versi |
|---|---|
| Java | 21 |
| Spring Boot | 3.3.5 |
| Spring Data JPA | 3.x |
| Thymeleaf Layout Dialect | 3.3.0 |
| MySQL | 8.x |
| Bootstrap | 5.3.3 |
| Bootstrap Icons | 1.11.1 |

## Fitur

- CRUD Buku + pencarian multi-field (judul, pengarang, ISBN, penerbit)
- CRUD Anggota perpustakaan
- Peminjaman buku dengan pengecekan ketersediaan otomatis
- Pengembalian + kalkulasi denda Rp 5.000/hari (jika > 30 hari)
- Monitoring buku overdue
- Dashboard statistik lengkap

## Setup Database

```sql
CREATE DATABASE library_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

## application.properties

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/library_db?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=root123
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect
spring.thymeleaf.cache=false
server.port=8080
```

> File ini ada di .gitignore — buat ulang setiap kali clone repository.

## Cara Menjalankan

```bash
# 1. Buat database
mysql -u root -p -e "CREATE DATABASE library_db CHARACTER SET utf8mb4;"

# 2. Buat src/main/resources/application.properties (lihat di atas)

# 3. Jalankan
mvn spring-boot:run
```

Buka browser: **http://localhost:8080**

Tabel database dibuat otomatis oleh Hibernate (`ddl-auto=update`).

## Struktur Project

```
library/
├── pom.xml
├── .gitignore
├── README.md
└── src/main/
    ├── java/com/example/library/
    │   ├── LibraryApplication.java
    │   ├── entity/         Book, Patron, BorrowingRecord
    │   ├── repository/     BookRepository, PatronRepository, BorrowingRecordRepository
    │   ├── service/        BookService, PatronService, BorrowingService
    │   └── controller/     WebController, BookWebController,
    │                       PatronWebController, BorrowingWebController
    └── resources/
        ├── application.properties
        ├── templates/
        │   ├── layout/default.html
        │   ├── fragments/ header, sidebar, footer
        │   ├── dashboard.html
        │   ├── book/      list, form, detail
        │   ├── patron/    list, form
        │   └── borrowing/ list, form, overdue
        └── static/
            ├── css/custom.css
            └── js/custom.js
```

## Lisensi

MIT License