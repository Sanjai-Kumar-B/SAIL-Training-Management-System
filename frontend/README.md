# SAIL Training Management System - Frontend

> **Professional Training Management Interface for Steel Authority of India Limited**

A modern, government-compliant web application for managing employee training programs, schedules, and compliance tracking at SAIL.

---

## 🎯 Overview

This React-based frontend application provides a comprehensive interface for SAIL's Learning & Development department to manage:
- Employee training records
- Training programme definitions
- Scheduling and calendar management
- Compliance tracking (QMS, EMS, OHSMS)
- Skill matrix and competency mapping
- E-learning integration (E-Path shala)
- Reporting and analytics

---

## 🏗️ Technology Stack

- **Framework**: React 19.2.0
- **Build Tool**: Vite 7.3.1
- **Routing**: React Router DOM 7.12.0
- **Icons**: Lucide React 0.562.0
- **Charts**: Chart.js 4.5.1 + React-ChartJS-2 5.3.1
- **Notifications**: React-Toastify 11.0.5
- **Utilities**: Classnames 2.5.1
- **Styling**: Vanilla CSS with custom design system

---

## 🎨 Design Philosophy

### SAIL Government Branding
- **Primary Color**: SAIL Blue (#18316E)
- **Accent Color**: Gold (#E8B923)
- **Design Approach**: Professional, conservative, government-appropriate
- **UI Style**: Minimal shadows, clean borders, high readability

### Key Design Principles
- ✅ Accessibility-first approach
- ✅ Responsive design for all screen sizes
- ✅ Consistent component library
- ✅ Role-based UI visibility
- ✅ Professional government aesthetics

---

## 📁 Project Structure

```
frontend/
├── src/
│   ├── components/          # Reusable UI components
│   │   ├── Layout.jsx       # Main app layout with sidebar & topbar
│   │   ├── Logo.jsx         # SAIL logo component
│   │   ├── ProtectedRoute.jsx  # Route authentication wrapper
│   │   ├── DataGrid.jsx     # Reusable data table
│   │   ├── ImportModal.jsx  # Excel import functionality
│   │   └── ActionStrip.jsx  # Page header action bar
│   │
│   ├── contexts/            # React context providers
│   │   └── AuthContext.jsx  # Authentication & authorization
│   │
│   ├── hooks/               # Custom React hooks
│   │   └── useGlobalShortcuts.js  # Keyboard shortcuts
│   │
│   ├── screens/             # Page components (15 screens)
│   │   ├── Login.jsx        # Authentication page
│   │   ├── Dashboard.jsx    # Main analytics dashboard
│   │   ├── EmployeeMaster.jsx      # Employee management
│   │   ├── EmployeeDetails.jsx     # Employee profile
│   │   ├── TrainingProgrammeDef.jsx  # Programme management
│   │   ├── ProgramDetails.jsx      # Programme details
│   │   ├── TrainingSchedule.jsx    # Calendar & scheduling
│   │   ├── Reports.jsx      # Report generation
│   │   ├── SkillMatrix.jsx  # Competency tracking
│   │   ├── EPathShala.jsx   # E-learning platform
│   │   ├── OtherEvents.jsx  # Non-training events
│   │   ├── UserManagement.jsx      # User & role management
│   │   ├── AuditTrail.jsx   # System audit logs
│   │   └── DatabaseSettings.jsx    # Database configuration
│   │
│   ├── services/            # API integration layer
│   │   ├── api.js           # REST API client
│   │   └── databaseService.js  # Database utilities
│   │
│   ├── styles/              # Additional styling
│   │   └── foxpro-theme.css  # Legacy theme support
│   │
│   ├── App.jsx              # Root component with routing
│   ├── App.css              # App-level styles
│   ├── main.jsx             # Application entry point
│   └── index.css            # Global styles (976 lines)
│
├── public/                  # Static assets
│   └── sail-logo.png        # SAIL official logo
│
├── index.html               # HTML template
├── package.json             # Dependencies & scripts
└── vite.config.js           # Vite configuration
```

---

## 🚀 Getting Started

### Prerequisites
- Node.js 16+ 
- npm or yarn
- Backend API running on `http://localhost:5000`

### Installation

```bash
# Navigate to frontend directory
cd d:\Projects\SAIL_JAVA\frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

The application will be available at **http://localhost:5173**

### Default Credentials
- **Username**: `admin`
- **Password**: `admin123`

---

## 📱 Application Features

### 1. Dashboard
- **Period Filtering**: All time, current month, last 3/6 months, custom date ranges
- **Key Metrics**: Employee count, programmes, active trainings, completion rates
- **Advanced Analytics**: Coverage percentage, event count, financial tracking
- **Compliance Tracking**: QMS (Quality), EMS (Environment), OHSMS (Safety)
- **Performance Metrics**: Target vs actual comparison
- **Recent Activity**: System activity feed
- **Quick Actions**: Common operations shortcut panel

### 2. Employee Management
- Complete employee master data
- Search and filter capabilities
- Individual employee profiles
- Training history tracking
- Export functionality

### 3. Training Programme Management
- Programme definition and categorization
- Faculty/vendor assignment
- Participant management
- Compliance system mapping
- Programme lifecycle tracking

### 4. Scheduling & Calendar
- Training session scheduling
- Calendar view
- Participant enrollment
- Monthly attendance tracking

### 5. Reports & Analytics
- Pre-defined report templates
- Custom report generation
- Excel/PDF export
- Data visualization with charts

### 6. Skill Matrix
- Competency mapping
- Skill gap analysis
- Training needs identification

### 7. E-Path Shala Integration
- E-learning platform access
- Online course management
- Progress tracking

### 8. Administration (Role-Based)
- **User Management**: User accounts and roles (Admin only)
- **Audit Trail**: System activity logs (Admin/Manager)
- **Database Settings**: Configuration management (Admin only)

---

## 🔐 Authentication & Authorization

### Role-Based Access Control
- **Admin**: Full system access
- **Training Manager**: Training operations + audit access
- **Viewer**: Read-only access

### Protected Routes
Routes are protected using the `ProtectedRoute` component with role validation.

### Session Management
- Token-based authentication
- LocalStorage persistence
- Automatic session restoration
- Secure logout

---

## 🎨 Styling System

### Design Tokens (CSS Variables)
```css
--sail-blue: #18316E          /* Primary brand color */
--sail-accent: #E8B923        /* Accent gold */
--gray-50 to --gray-900       /* Neutral palette */
--success, --warning, --error /* Semantic colors */
```

### Component Library
- **Cards**: `.card`, `.stat-card`
- **Buttons**: `.btn`, `.btn-primary`, `.btn-outline`
- **Forms**: `.form-group`, `.form-input`
- **Tables**: `.data-table`
- **Badges**: `.badge`, `.badge-success`
- **Alerts**: `.alert`, `.alert-info`

### Responsive Breakpoints
- Desktop: 1024px+
- Tablet: 768px - 1023px
- Mobile: < 768px

---

## 🔌 API Integration

### Base URL
```javascript
const API_URL = 'http://localhost:5000/api';
```

### Available Endpoints
- `/api/employees/*` - Employee operations
- `/api/trainings/*` - Training programme operations
- `/api/reports/*` - Report generation
- `/api/auth/*` - Authentication
- `/api/monthly-attendance/*` - Attendance tracking

### Error Handling
- Automatic error response parsing
- User-friendly error messages
- Network failure handling

---

## 🛠️ Development

### Available Scripts

```bash
# Start development server
npm run dev

# Build for production
npm run build

# Preview production build
npm run preview

# Run linter
npm run lint
```

### Code Quality
- ESLint configuration included
- React hooks linting
- Import validation

---

## 📦 Build & Deployment

### Production Build
```bash
npm run build
```

Output directory: `dist/`

### Environment Configuration
Update API endpoint for production in `src/services/api.js`:
```javascript
const API_URL = process.env.VITE_API_URL || 'http://localhost:5000/api';
```

---

## 🐛 Troubleshooting

### Common Issues

**Issue**: Login fails
- **Cause**: Backend not running
- **Solution**: Start Spring Boot backend on port 5000

**Issue**: Data doesn't load
- **Cause**: API connection failed
- **Solution**: Check backend status and CORS configuration

**Issue**: Logo doesn't display
- **Cause**: Missing logo file
- **Solution**: Add `sail-logo.png` to `public/` directory

**Issue**: Styling looks broken
- **Cause**: CSS not loaded
- **Solution**: Hard refresh (Ctrl+Shift+R) or clear cache

---

## 📄 License

Internal use only - Steel Authority of India Limited (SAIL)

---

## 👥 Support

For technical support or questions:
- **Department**: SAIL L&D IT Department
- **Project**: Training Management System
- **Contact**: training@sail.in

---

## 🔄 Version History

- **v0.0.0** (Current) - Initial prototype UI replication
  - Complete UI implementation
  - All 15 screens functional
  - Authentication system
  - API integration layer
  - SAIL government branding

---

## 📚 Additional Documentation

- [`implementation_plan.md`](file:///C:/Users/ksanj/.gemini/antigravity/brain/c7fafd4c-8d01-48a9-b623-a9930f3148e9/implementation_plan.md) - Detailed implementation plan
- [`walkthrough.md`](file:///C:/Users/ksanj/.gemini/antigravity/brain/c7fafd4c-8d01-48a9-b623-a9930f3148e9/walkthrough.md) - Implementation walkthrough
- [`task.md`](file:///C:/Users/ksanj/.gemini/antigravity/brain/c7fafd4c-8d01-48a9-b623-a9930f3148e9/task.md) - Task checklist

---

**Built with ❤️ for SAIL L&D Department**
