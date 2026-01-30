# eduNexus - Online Education Platform

A full-stack online education management system built with **React + Spring Boot**, featuring role-based access control, real-time attendance tracking, homework management, and cloud file storage.

![React](https://img.shields.io/badge/React-18.x-61DAFB?logo=react)
![TypeScript](https://img.shields.io/badge/TypeScript-5.x-3178C6?logo=typescript)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-2.x-6DB33F?logo=springboot)
![MySQL](https://img.shields.io/badge/MySQL-8.x-4479A1?logo=mysql)
![TailwindCSS](https://img.shields.io/badge/TailwindCSS-3.x-06B6D4?logo=tailwindcss)

## Features

### For Teachers
- **Course Management** - Create courses with auto-generated share codes for student enrollment
- **Homework System** - Assign homework with deadlines, review submissions, and provide grades
- **Attendance Tracking** - Create check-in sessions with time limits, monitor real-time attendance
- **Material Sharing** - Upload course materials via presigned URLs (AWS S3)

### For Students
- **Course Enrollment** - Join courses using share codes
- **Homework Submission** - Submit assignments with file attachments before deadlines
- **Attendance Check-in** - Sign in to attendance sessions within time windows
- **Progress Tracking** - View grades and submission history

### For Administrators
- **User Management** - CRUD operations for all users with role-based filtering
- **System Overview** - Dashboard with user statistics by role

## Tech Stack

### Frontend
| Technology | Purpose |
|------------|---------|
| React 18 + TypeScript | UI Framework with type safety |
| Vite | Build tool & dev server |
| TailwindCSS | Utility-first styling |
| React Query (TanStack) | Server state management & caching |
| React Router v6 | Client-side routing |
| Zustand | Client state management |
| React Hook Form + Zod | Form handling & validation |
| Headless UI | Accessible UI components |

### Backend
| Technology | Purpose |
|------------|---------|
| Spring Boot 2.x | REST API framework |
| MyBatis | ORM & SQL mapping |
| MySQL 8 | Relational database |
| JWT | Stateless authentication |
| AWS S3 | Cloud file storage with presigned URLs |

## Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                        Frontend                              │
│  ┌─────────┐  ┌─────────┐  ┌─────────┐  ┌─────────┐        │
│  │ Student │  │ Teacher │  │  Admin  │  │  Auth   │        │
│  │  Pages  │  │  Pages  │  │  Pages  │  │  Guard  │        │
│  └────┬────┘  └────┬────┘  └────┬────┘  └────┬────┘        │
│       └────────────┴────────────┴────────────┘              │
│                         │                                    │
│              ┌──────────┴──────────┐                        │
│              │   React Query API   │                        │
│              │      Layer          │                        │
│              └──────────┬──────────┘                        │
└─────────────────────────┼───────────────────────────────────┘
                          │ HTTP/REST
┌─────────────────────────┼───────────────────────────────────┐
│                         ▼            Backend                 │
│              ┌──────────────────────┐                       │
│              │    Spring Boot API   │                       │
│              │     Controllers      │                       │
│              └──────────┬───────────┘                       │
│                         │                                    │
│    ┌────────────────────┼────────────────────┐              │
│    │                    │                    │              │
│    ▼                    ▼                    ▼              │
│ ┌──────┐          ┌──────────┐         ┌─────────┐         │
│ │ JWT  │          │ Services │         │   S3    │         │
│ │Filter│          │  Layer   │         │ Client  │         │
│ └──────┘          └────┬─────┘         └─────────┘         │
│                        │                                    │
│              ┌─────────┴─────────┐                          │
│              │  MyBatis Mappers  │                          │
│              └─────────┬─────────┘                          │
│                        │                                    │
│              ┌─────────▼─────────┐                          │
│              │      MySQL        │                          │
│              └───────────────────┘                          │
└─────────────────────────────────────────────────────────────┘
```

## Project Structure

```
eduNexus/
├── frontend/                    # React frontend
│   ├── src/
│   │   ├── api/                # API client & endpoints
│   │   ├── components/         # Reusable UI components
│   │   │   ├── shared/        # CourseCard, Header, etc.
│   │   │   └── ui/            # Modal, FileUpload, etc.
│   │   ├── pages/             # Page components
│   │   │   ├── admin/         # Admin dashboard
│   │   │   ├── teacher/       # Teacher portal
│   │   │   ├── student/       # Student portal
│   │   │   └── common/        # Shared pages (Profile)
│   │   ├── store/             # Zustand stores
│   │   ├── router/            # Route definitions
│   │   └── types/             # TypeScript types
│   └── package.json
│
├── EducationOnlineDemo/         # Spring Boot backend
│   ├── src/main/java/com/gdut/education/
│   │   ├── controller/        # REST controllers
│   │   ├── service/           # Business logic
│   │   ├── mapper/            # MyBatis mappers
│   │   ├── pojo/              # Entity classes
│   │   ├── config/            # App configuration
│   │   ├── filter/            # JWT filter
│   │   └── utils/             # Utilities (JWT, S3)
│   └── src/main/resources/
│       ├── mappers/           # MyBatis XML mappings
│       └── application.properties
│
└── README.md
```

## Getting Started

### Prerequisites
- Node.js 18+
- Java 8+
- MySQL 8+
- AWS Account (for S3 file storage)

### Backend Setup

```bash
# 1. Create MySQL database
mysql -u root -p
CREATE DATABASE education_online;

# 2. Configure database connection
# Edit: EducationOnlineDemo/src/main/resources/application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/education_online
spring.datasource.username=your_username
spring.datasource.password=your_password

# 3. Configure AWS S3 (optional)
aws.s3.access-key=YOUR_ACCESS_KEY
aws.s3.secret-key=YOUR_SECRET_KEY
aws.s3.bucket-name=your-bucket-name
aws.s3.region=us-east-1

# 4. Run the application
cd EducationOnlineDemo
mvn spring-boot:run
```

### Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev

# Build for production
npm run build
```

## API Endpoints

### Authentication
| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/user/login` | User login |
| POST | `/user/register` | User registration |

### Courses
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/course/getCoursesByTeacherId` | Get teacher's courses |
| POST | `/course/addCourse` | Create new course |
| POST | `/course/deleteCourse` | Delete course |

### Homework
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/homework/getHomeworksByCourseId` | Get course homework |
| POST | `/homework/addHomework` | Create homework |
| GET | `/submitHomework/getSubmissions` | Get submissions |
| POST | `/submitHomework/submit` | Submit homework |

### Attendance
| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/attendance/getAttendancesByCourseId` | Get attendance sessions |
| POST | `/attendance/addAttendance` | Create attendance session |
| POST | `/userSign/signIn` | Student check-in |

## Key Implementation Highlights

### 1. Role-Based Access Control
```typescript
// Frontend route protection with role validation
<ProtectedRoute allowedRoles={[0, 1, 2]} />

// Backend JWT filter validates token and extracts user role
```

### 2. Optimistic Updates with React Query
```typescript
// Instant UI feedback while syncing with server
const mutation = useMutation({
  mutationFn: submitHomework,
  onSuccess: () => {
    queryClient.invalidateQueries(['homework']);
  }
});
```

### 3. Presigned URL File Upload
```typescript
// Secure direct-to-S3 uploads without exposing credentials
const { uploadUrl } = await getPresignedUrl(filename);
await fetch(uploadUrl, { method: 'PUT', body: file });
```

### 4. Real-time Attendance Validation
```typescript
// Server-side time window validation
if (currentTime > attendance.endTime) {
  return Result.error("Check-in session has ended");
}
```

## Screenshots

| Teacher Dashboard | Student Portal |
|-------------------|----------------|
| ![Teacher](docs/teacher.png) | ![Student](docs/student.png) |

| Homework Management | Attendance Tracking |
|---------------------|---------------------|
| ![Homework](docs/homework.png) | ![Attendance](docs/attendance.png) |

## License

MIT License - feel free to use this project for learning or as a starting point for your own projects.

---

Built with ❤️ using React, Spring Boot, and modern web technologies.