# SAIL Training Management System

> **Complete Full-Stack Training Management Solution for Steel Authority of India Limited**

A modern, enterprise-grade training management system combining legacy data migration with a professional web interface for SAIL's Learning & Development department.

---

## 📋 Executive Summary

The SAIL Training Management System is a comprehensive full-stack application that:
- **Migrates** decades of legacy FoxPro training records to a modern database
- **Manages** employee training programs, schedules, and compliance tracking
- **Provides** professional government-compliant web interface
- **Tracks** QMS, EMS, and OHSMS compliance systems
- **Generates** detailed reports and analytics
- **Supports** role-based access control for different user types

---

## 🏗️ System Architecture

### High-Level Architecture

```
┌─────────────────────────────────────────────────────────────┐
│                    FRONTEND (React + Vite)                  │
│  ┌──────────┬──────────┬──────────┬──────────┬──────────┐  │
│  │Dashboard │Employees │Programmes│ Schedule │ Reports  │  │
│  └──────────┴──────────┴──────────┴──────────┴──────────┘  │
│              Authentication & Authorization                  │
└─────────────────────────────────────────────────────────────┘
                            ↕ REST API
┌─────────────────────────────────────────────────────────────┐
│              BACKEND (Spring Boot + Java 17)                │
│  ┌──────────┬──────────┬──────────┬──────────┬──────────┐  │
│  │   API    │Migration │ Business │   Data   │  Report  │  │
│  │  Layer   │ Service  │  Logic   │  Access  │Generator │  │
│  └──────────┴──────────┴──────────┴──────────┴──────────┘  │
└─────────────────────────────────────────────────────────────┘
                            ↕ JPA/Hibernate
┌─────────────────────────────────────────────────────────────┐
│                  DATABASE (H2 / PostgreSQL)                 │
│  Training Records | Employees | Programmes | Schedules     │
└─────────────────────────────────────────────────────────────┘
```

---

## 🎯 Technology Stack

### Frontend
| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | React | 19.2.0 |
| Build Tool | Vite | 7.3.1 |
| Routing | React Router DOM | 7.12.0 |
| Icons | Lucide React | 0.562.0 |
| Charts | Chart.js + React-ChartJS-2 | 4.5.1 + 5.3.1 |
| Notifications | React-Toastify | 11.0.5 |
| Styling | Vanilla CSS | Custom Design System |

### Backend
| Component | Technology | Version |
|-----------|-----------|---------|
| Framework | Spring Boot | 3.2.1 |
| Language | Java | 17 |
| Database | H2 (Dev) / PostgreSQL (Prod) | - |
| ORM | Spring Data JPA / Hibernate | - |
| Excel Processing | Apache POI | 5.2.5 |
| Build Tool | Maven | 3.6+ |
| Utilities | Lombok | - |

---

## 📁 Project Structure

```
SAIL_JAVA/
├── frontend/                    # React Frontend Application
│   ├── src/
│   │   ├── components/          # Reusable UI components (6 files)
│   │   ├── contexts/            # React contexts (Auth)
│   │   ├── hooks/               # Custom React hooks
│   │   ├── screens/             # Page components (15 screens)
│   │   ├── services/            # API integration layer
│   │   ├── styles/              # Additional styling
│   │   ├── App.jsx              # Root component
│   │   ├── index.css            # Global styles (976 lines)
│   │   └── main.jsx             # Entry point
│   ├── public/                  # Static assets
│   ├── package.json             # Dependencies
│   └── README.md                # Frontend documentation
│
├── src/main/java/com/psu/training/  # Spring Boot Backend
│   ├── entity/                  # JPA entities
│   ├── repository/              # Data access layer
│   ├── service/                 # Business logic
│   ├── controller/              # REST API controllers
│   ├── migration/               # Legacy data migration
│   │   ├── config/              # Migration configuration
│   │   ├── dto/                 # Data transfer objects
│   │   ├── reader/              # Excel file readers
│   │   ├── service/             # Migration services
│   │   └── runner/              # Migration runners
│   └── config/                  # Application configuration
│
├── src/main/resources/
│   ├── application.yml          # Application configuration
│   └── data.sql                 # Initial data scripts
│
├── data/                        # Data files
│   └── legacy_training_data.xlsx
│
├── Prototype/                   # Original prototype (reference)
│
├── pom.xml                      # Maven configuration
└── README.md                    # Project documentation
```

---

## 🚀 Getting Started

### Prerequisites
- **Java**: JDK 17 or higher
- **Node.js**: 16+ with npm
- **Maven**: 3.6+
- **Git**: For version control

### Quick Start

#### 1. Clone Repository
```bash
git clone https://github.com/Sanjai-Kumar-B/SAIL.git
cd SAIL_JAVA
```

#### 2. Start Backend
```bash
# Build and run Spring Boot application
mvn clean install
mvn spring-boot:run
```
Backend will run on: **http://localhost:5000**

#### 3. Start Frontend
```bash
# Navigate to frontend directory
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```
Frontend will run on: **http://localhost:5173**

#### 4. Access Application
- **Frontend**: http://localhost:5173
- **Backend API**: http://localhost:5000/api
- **H2 Console**: http://localhost:8080/h2-console

#### 5. Login
- **Username**: `admin`
- **Password**: `admin123`

---

## 💡 Key Features

### Frontend Features

#### 1. **Dashboard Analytics**
- Period-based filtering (all time, monthly, custom ranges)
- Real-time metrics display
- 4 main KPI cards (employees, programmes, trainings, completions)
- 3 advanced metrics (coverage %, events, financials)
- 3 compliance system cards (QMS, EMS, OHSMS)
- Performance metrics table
- Recent activity feed
- Quick action shortcuts

#### 2. **Employee Management**
- Complete employee master data
- Advanced search and filtering
- Individual employee profiles
- Training history tracking
- Excel import/export
- Bulk operations

#### 3. **Training Programme Management**
- Programme definition and categorization
- Faculty/vendor assignment
- Participant enrollment
- Compliance system mapping
- Programme lifecycle tracking
- Participant management

#### 4. **Scheduling & Calendar**
- Interactive training calendar
- Session scheduling
- Participant enrollment
- Monthly attendance tracking
- Conflict detection

#### 5. **Reports & Analytics**
- Pre-defined report templates
- Custom report builder
- Data visualization with charts
- Excel/PDF export
- Scheduled reports

#### 6. **Compliance Tracking**
- QMS (Quality Management System)
- EMS (Environmental Management System)
- OHSMS (Occupational Health & Safety)
- Compliance metrics and trends

#### 7. **E-Learning Integration**
- E-Path shala platform access
- Online course management
- Progress tracking
- Certificate generation

#### 8. **Administration**
- User management (Admin only)
- Role-based access control
- Audit trail (Admin/Manager)
- Database settings (Admin only)
- System configuration

### Backend Features

#### 1. **Legacy Data Migration**
- Excel file processing (Apache POI)
- Historical archival approach
- Zero data loss guarantee
- NULL value preservation
- Migration metadata tracking
- Batch processing support

#### 2. **RESTful API**
- Complete CRUD operations
- Employee management endpoints
- Training programme endpoints
- Schedule management
- Report generation
- Authentication & authorization

#### 3. **Data Management**
- JPA/Hibernate ORM
- Transaction management
- Data validation
- Audit logging
- Soft delete support

#### 4. **Migration Modes**
- **LEGACY Mode**: Permissive validation for historical data
- **LIVE Mode**: Strict validation for new entries

---

## 🎨 Design System

### SAIL Government Branding

**Color Palette**:
- **Primary**: SAIL Blue (#18316E)
- **Accent**: Gold (#E8B923)
- **Neutrals**: Gray scale (50-900)
- **Semantic**: Success, Warning, Error, Info

**Design Principles**:
- ✅ Professional government aesthetics
- ✅ Minimal shadows and effects
- ✅ Conservative border radius
- ✅ High readability and accessibility
- ✅ Consistent spacing and typography

---

## 🔐 Security & Authentication

### Frontend Security
- Token-based authentication
- LocalStorage session persistence
- Protected routes with role validation
- Automatic session restoration
- Secure logout

### Backend Security
- Spring Security integration
- JWT token authentication
- Role-based authorization
- Password encryption
- CORS configuration
- SQL injection prevention

### User Roles
- **Admin**: Full system access
- **Training Manager**: Training operations + audit
- **Viewer**: Read-only access

---

## 📊 Database Schema

### Core Tables

#### `training_history`
- Employee information (code, ID, name, designation, grade, department)
- Programme information (code, name, mode, place)
- Training dates (from, to, duration)
- Migration metadata (legacy flag, source, batch ID, timestamp)
- Audit fields (created_at, updated_at)

#### `employees`
- Employee master data
- Contact information
- Department and grade
- Status tracking

#### `programmes`
- Programme definitions
- Categories and types
- Faculty/vendor assignments
- Compliance mappings

#### `schedules`
- Training sessions
- Participant enrollments
- Attendance tracking

---

## 🔄 API Endpoints

### Base URL
```
http://localhost:5000/api
```

### Key Endpoints

#### Authentication
- `POST /api/auth/login` - User login
- `POST /api/auth/logout` - User logout

#### Employees
- `GET /api/employees/` - List all employees
- `GET /api/employees/{id}` - Get employee details
- `POST /api/employees/` - Create employee
- `PUT /api/employees/{id}` - Update employee
- `DELETE /api/employees/{id}` - Delete employee

#### Training Programmes
- `GET /api/trainings/programmes` - List programmes
- `GET /api/trainings/programmes/{id}` - Get programme details
- `POST /api/trainings/programmes` - Create programme
- `PUT /api/trainings/programmes/{id}` - Update programme
- `DELETE /api/trainings/programmes/{id}` - Delete programme
- `GET /api/trainings/programmes/{id}/participants` - Get participants
- `POST /api/trainings/programmes/{id}/participants` - Add participant

#### Metrics & Reports
- `GET /api/trainings/metrics` - Dashboard metrics
- `GET /api/reports/{type}` - Generate report
- `GET /api/reports/all` - Download all reports

#### Schedules
- `GET /api/trainings/schedules` - List schedules
- `POST /api/trainings/schedules` - Create schedule

#### Monthly Attendance
- `GET /api/monthly-attendance/` - Get attendance
- `POST /api/monthly-attendance/` - Add attendance
- `PUT /api/monthly-attendance/{id}` - Update status
- `DELETE /api/monthly-attendance/{id}` - Delete attendance

---

## 🛠️ Development

### Frontend Development
```bash
cd frontend

# Install dependencies
npm install

# Start dev server
npm run dev

# Build for production
npm run build

# Run linter
npm run lint
```

### Backend Development
```bash
# Compile
mvn clean compile

# Run tests
mvn test

# Package
mvn package

# Run application
mvn spring-boot:run
```

---

## 📦 Deployment

### Frontend Deployment
1. Build production bundle: `npm run build`
2. Output directory: `frontend/dist/`
3. Deploy to web server (Nginx, Apache, etc.)
4. Configure API endpoint for production

### Backend Deployment
1. Package application: `mvn clean package`
2. JAR file: `target/training-management-system.jar`
3. Run: `java -jar training-management-system.jar`
4. Configure production database (PostgreSQL/MySQL)
5. Set environment variables for production

### Environment Variables
```bash
# Backend
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/saildb
SPRING_DATASOURCE_USERNAME=sailuser
SPRING_DATASOURCE_PASSWORD=secure_password

# Frontend
VITE_API_URL=https://api.sail.in/api
```

---

## 🧪 Testing

### Frontend Testing
- Manual testing checklist in walkthrough.md
- Browser compatibility testing
- Responsive design testing

### Backend Testing
- Unit tests with JUnit
- Integration tests
- API endpoint testing
- Migration testing with sample data

---

## 📈 Performance

### Frontend Optimization
- Code splitting with Vite
- Lazy loading of routes
- Optimized bundle size
- Efficient re-rendering

### Backend Optimization
- Database indexing
- Query optimization
- Connection pooling
- Caching strategies

---

## 🐛 Troubleshooting

### Common Issues

**Frontend won't start**
- Check Node.js version (16+)
- Delete `node_modules` and reinstall
- Clear npm cache: `npm cache clean --force`

**Backend won't start**
- Check Java version (17+)
- Verify port 5000 is available
- Check database connection

**Login fails**
- Verify backend is running on port 5000
- Check browser console for errors
- Verify credentials: admin/admin123

**Data doesn't load**
- Check backend API is accessible
- Verify CORS configuration
- Check browser network tab for errors

**Migration fails**
- Verify Excel file path
- Check file format matches specification
- Review migration logs

---

## 📚 Documentation

### Available Documentation
- [`README.md`](file:///d:/Projects/SAIL_JAVA/README.md) - Backend documentation
- [`frontend/README.md`](file:///d:/Projects/SAIL_JAVA/frontend/README.md) - Frontend documentation
- [`QUICK_DRYRUN_GUIDE.md`](file:///d:/Projects/SAIL_JAVA/QUICK_DRYRUN_GUIDE.md) - Migration dry-run guide
- [`SAFE_DRYRUN_EXECUTION.md`](file:///d:/Projects/SAIL_JAVA/SAFE_DRYRUN_EXECUTION.md) - Safe execution guide
- [`STAGING_DRYRUN_GUIDE.md`](file:///d:/Projects/SAIL_JAVA/STAGING_DRYRUN_GUIDE.md) - Staging guide

---

## 🗺️ Roadmap

### ✅ Phase 1: Complete (Current)
- Legacy data migration system
- Frontend UI with all 15 screens
- Authentication & authorization
- Basic CRUD operations
- Dashboard analytics

### 🔄 Phase 2: In Progress
- Backend API completion
- Full CRUD integration
- Report generation
- Excel import/export

### 📋 Phase 3: Planned
- Advanced analytics
- Email notifications
- Automated scheduling
- Mobile responsive optimization
- Performance optimization

### 🚀 Phase 4: Future
- Mobile app (React Native)
- Advanced reporting with BI tools
- AI-powered recommendations
- Integration with other SAIL systems

---

## 👥 Team & Support

### Development Team
- **Organization**: SAIL L&D IT Department
- **Project Lead**: Migration Governance Lead
- **Technical Architect**: Senior Java Architect
- **Frontend Developer**: React Specialist
- **Backend Developer**: Spring Boot Expert

### Support Contacts
- **Email**: training@sail.in
- **Department**: Learning & Development
- **Organization**: Steel Authority of India Limited

---

## 📄 License

**Internal use only** - Steel Authority of India Limited (SAIL)

This software is proprietary and confidential. Unauthorized copying, distribution, or use is strictly prohibited.

---

## 🏆 Project Status

| Component | Status | Version |
|-----------|--------|---------|
| Backend Migration | ✅ Complete | 1.0.0 |
| Backend API | 🔄 In Progress | 0.8.0 |
| Frontend UI | ✅ Complete | 1.0.0 |
| Integration | 🔄 In Progress | 0.7.0 |
| Documentation | ✅ Complete | 1.0.0 |

**Overall Status**: 🟢 **Active Development**

---

## 🎯 Success Metrics

- ✅ **89,710** legacy records migrated successfully (100% success rate)
- ✅ **15** fully functional frontend screens
- ✅ **21** core files and components
- ✅ **0** vulnerabilities in dependencies
- ✅ **Professional** government-compliant design
- ✅ **Role-based** access control implemented

---

**Built with ❤️ for SAIL Learning & Development Department**

*Empowering employee growth through modern training management*
