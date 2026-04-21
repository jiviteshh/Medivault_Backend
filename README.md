# 🏥 Medivault Backend

A secure, role-based medical record management system where **patients control access to their health data** and **doctors receive time-limited access upon approval**.

---

## 📌 Project Overview

Medivault is a backend system designed to provide **secure, controlled, and auditable access** to medical records.

It ensures that:
- Patients retain full ownership of their data
- Doctors access records only with explicit approval
- All actions are tracked for accountability

---

## 🚀 Core Features

### 🔐 Authentication & Authorization
- JWT-based authentication
- Role-based access control (`PATIENT`, `DOCTOR`, `ADMIN`)
- Secure login and registration flow

---

### 👤 User Management
- Patient and doctor registration
- Doctor accounts require **admin approval**
- Profile management for both roles

---

### 📁 Medical Records Management
- Upload, view, download, and delete records
- Secure storage using **AWS S3**
- Data isolation per user

---

### 🔑 Access Control System
- Doctors request access to patient records
- Patients approve or reject requests
- Access is **time-bound and revocable**

---

### ⏳ Session Management
- Access keys used to initiate sessions
- Sessions expire automatically
- Patients can revoke access anytime

---

### 📜 Audit Logging
Tracks critical system actions:
- Login / Logout
- Record access
- Access approvals
- Session lifecycle

---

## 🏗️ Architecture

```
Client → Controller → Service → Repository → Database
                         ↓
                    Security Layer (JWT)
                         ↓
                      AWS S3
```

---

## 🛠️ Tech Stack

| Layer        | Technology            |
|-------------|---------------------|
| Backend      | Spring Boot          |
| Security     | Spring Security + JWT|
| Database     | MySQL / PostgreSQL   |
| ORM          | Spring Data JPA      |
| Storage      | AWS S3               |
| Build Tool   | Maven                |

---

## 📦 Core Modules

### 🔐 Authentication
- `/api/v1/auth/register`
- `/api/v1/auth/login`

---

### 👤 Patient Module
- Profile management
- Upload & manage medical records
- Approve/reject doctor access

---

### 🧑‍⚕️ Doctor Module
- Profile management
- Request access to patient records
- Access records upon approval

---

### 🛡️ Admin Module
- Approve or reject doctor registrations

---

### 🔄 Access Flow

```
Doctor → Request Access
Patient → Approve Request
System → Generate Access Key
Doctor → Start Session
Doctor → Access Records
Session → Auto Expire
```

---

## 🧾 Database Design

Main entities:

- `User`
- `PatientProfile`
- `DoctorProfile`
- `MedicalRecord`
- `AccessRequest`
- `AccessKey`
- `ActiveSession`
- `AuditLog`

---

## 🔐 Security Highlights

- Stateless authentication using JWT
- Role-based endpoint protection
- Time-limited access sessions
- Secure access key mechanism
- Audit logs for traceability

---

## ⚙️ Setup & Installation

### 1️⃣ Clone Repository

```bash
git clone https://github.com/your-username/medivault.git
cd medivault
```

---

### 2️⃣ Configure Application

Update `application.properties`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/medivault
spring.datasource.username=root
spring.datasource.password=your_password

app.jwt.secret=your_secret_key
app.jwt.expiration-ms=86400000

aws.access-key=your_access_key
aws.secret-key=your_secret_key
aws.region=your_region
aws.s3.bucket=your_bucket_name
```

---

### 3️⃣ Run Application

```bash
mvn spring-boot:run
```

Application runs at:

```
http://localhost:8080
```

---

## 🧪 Testing

You can test APIs using:

- Postman
- cURL
- Swagger (if enabled)

---

## 🔄 Example Workflow

1. Patient registers and logs in  
2. Patient uploads medical records  
3. Doctor registers → waits for admin approval  
4. Doctor logs in after approval  
5. Doctor requests access  
6. Patient approves  
7. Doctor accesses records via session  

---

## 🚨 Important Notes

- Doctors cannot access records without approval  
- Access is temporary and revocable  
- AWS S3 must be configured for file storage  

---

## 📈 Future Enhancements

- Swagger/OpenAPI documentationn 
- Docker containerization  
- Email notifications  
- Rate limiting & advanced security  
- Frontend integration  

---

## 👥 Contributors

- **Kolli Jayanth Eswar**
- **@jiviteshh**

> Both contributors collaborated on **frontend and backend development**, system design, and overall architecture of the Medivault platform.
---

## 📄 License

This project is for educational and demonstration purposes.
