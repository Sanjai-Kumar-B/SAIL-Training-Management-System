# SAIL Training Management System

A professional web application for managing employee training programs at SAIL (Steel Authority of India Limited). This system modernizes the legacy FoxPro-based training management workflow with a government-style professional interface.

## Overview

The SAIL Training Management System is designed to streamline the entire training lifecycle - from employee master data management to training program definition, scheduling, participation tracking, and comprehensive reporting. The application features a traditional government website aesthetic with formal layouts and structured information presentation.

## Key Features

### 📊 Dashboard
- Real-time overview of training statistics and key metrics
- Quick access to recent activities and pending tasks
- Government-style formal table-based layout with structured sections

### 👥 Employee Master Management
- Comprehensive employee database with designation and category tracking
- Support for SC/ST classification for compliance reporting
- Bulk upload and individual record management
- Executive vs. Non-Executive categorization

### 📚 Training Programme Definition
- Create and manage technical, safety, and managerial training courses
- Define program details including duration, objectives, and target audience
- Track training categories and types

### 📅 Training Schedule & Participation
- Calendar-based scheduling of training sessions
- Track employee participation and attendance
- Monthly training entry workflow
- Link employees to specific training programs

### 📈 Reports & Analytics
- **SC/ST Training Coverage Reports**: Compliance tracking for scheduled caste/tribe employees
- **Annual Training Summaries**: Year-over-year training statistics
- **Department-wise Analysis**: Training distribution across departments
- **Performance Reports**: Target vs. actual training metrics
- **Training Mandays Calculation**: Resource utilization tracking
- PDF export functionality for all reports

### 🗄️ Database Configuration (Admin)
- **MySQL Integration**: Connect to external MySQL databases
- **Connection Testing**: Validate database credentials before saving
- **Schema Validation**: Ensure MySQL database has required tables
- **Data Synchronization**: One-way sync from MySQL to local SQLite
- **Database Switching**: Toggle between SQLite and MySQL as primary data source
- **Statistics Dashboard**: View record counts and database health

## 🛠️ Tech Stack

![React](https://img.shields.io/badge/React-18.x-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-5.x-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![Python](https://img.shields.io/badge/Python-3.8+-3776AB?style=for-the-badge&logo=python&logoColor=white)
![Flask](https://img.shields.io/badge/Flask-3.x-000000?style=for-the-badge&logo=flask&logoColor=white)
![SQLite](https://img.shields.io/badge/SQLite-3.x-003B57?style=for-the-badge&logo=sqlite&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8.0+-4479A1?style=for-the-badge&logo=mysql&logoColor=white)

### 🎨 Frontend Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| **React** | 18.x | Core UI framework for building interactive components |
| **Vite** | 5.x | Lightning-fast build tool and development server |
| **React Router DOM** | 6.x | Client-side routing and navigation |
| **Vanilla CSS** | - | Custom government-style design system with conservative aesthetics |
| **Lucide React** | Latest | Modern, consistent icon library |

**Design System Features:**
- Conservative color scheme with SAIL official blue (`#18316E`)
- Traditional blue headers for government-style formality
- Minimal shadows and simplified borders
- Formal table-based layouts for structured data presentation
- Custom-built components following government website patterns

### ⚙️ Backend Technologies

| Technology | Version | Purpose |
|------------|---------|---------|
| **Python** | 3.8+ | Server-side programming language |
| **Flask** | 3.x | Lightweight REST API framework |
| **SQLite** | 3.x | Embedded relational database (default) |
| **MySQL** | 8.0+ | External relational database (optional) |
| **SQLAlchemy** | Latest | Python SQL toolkit and ORM |
| **ReportLab** | Latest | PDF generation for training reports |
| **Flask-CORS** | Latest | Cross-Origin Resource Sharing support |

**Database Features:**
- Default SQLite for standalone operation
- Optional MySQL integration for enterprise deployments
- One-way data synchronization from MySQL to SQLite
- Schema validation and connection testing

### 🔧 Development Tools

| Tool | Purpose |
|------|---------|
| **npm** | Frontend package management |
| **pip** | Python package management |
| **ESLint** | JavaScript/React code quality and linting |
| **Git** | Version control |
| **PowerShell** | Automation scripts for running both servers |

### 📦 Key Dependencies

**Frontend:**
```json
{
  "react": "^18.x",
  "react-dom": "^18.x",
  "react-router-dom": "^6.x",
  "lucide-react": "latest",
  "vite": "^5.x"
}
```

**Backend:**
```python
Flask>=3.0.0
Flask-CORS>=4.0.0
SQLAlchemy>=2.0.0
reportlab>=4.0.0
```

## Setup & Installation

### Prerequisites
- **Python**: 3.8 or higher
- **Node.js**: 16 or higher
- **npm**: 7 or higher

### Backend Setup

1. Navigate to the backend directory:
   ```bash
   cd backend
   ```

2. Install Python dependencies:
   ```bash
   pip install -r requirements.txt
   ```

3. Initialize the database (if needed):
   ```bash
   python init_db.py
   ```

### Frontend Setup

1. Navigate to the frontend directory:
   ```bash
   cd frontend
   ```

2. Install Node.js dependencies:
   ```bash
   npm install
   ```

## Running the Application

### Option 1: Using PowerShell Script (Recommended)

Run both backend and frontend servers simultaneously:
```powershell
.\run_app.ps1
```

### Option 2: Manual Execution

**Terminal 1 - Backend Server:**
```bash
cd backend
python app.py
```
The backend API will run on `http://localhost:5000`

**Terminal 2 - Frontend Development Server:**
```bash
cd frontend
npm run dev
```
The frontend will run on `http://localhost:5173`

### Accessing the Application

Open your browser and navigate to:
```
http://localhost:5173
```

## Project Structure

```
SAIL/
├── frontend/                 # React frontend application
│   ├── src/
│   │   ├── components/      # Reusable UI components
│   │   ├── pages/           # Page components (Dashboard, Employee Master, etc.)
│   │   ├── services/        # API service layer
│   │   ├── index.css        # Global styles and design system
│   │   ├── App.jsx          # Main application component with routing
│   │   └── main.jsx         # Application entry point
│   ├── public/              # Static assets (SAIL logo, etc.)
│   ├── package.json         # Frontend dependencies
│   └── vite.config.js       # Vite configuration
│
├── backend/                 # Flask backend API
│   ├── routes/              # API route handlers
│   ├── models.py            # SQLAlchemy database models
│   ├── database.py          # Database configuration
│   ├── app.py               # Flask application entry point
│   ├── schema.sql           # Database schema definition
│   ├── sail.db              # SQLite database file
│   └── requirements.txt     # Python dependencies
│
├── database/                # Database scripts and documentation
├── docs/                    # Project documentation
├── run_app.ps1              # PowerShell script to run both servers
└── README.md                # This file
```

## Design Philosophy

The application follows a **traditional government website aesthetic** with:
- **Formal Layouts**: Structured sections with prominent headers
- **Conservative Color Scheme**: Professional blues and neutral tones
- **Table-Based Information Display**: Clear, organized data presentation
- **Minimal Visual Effects**: Simplified borders and subtle shadows
- **Official Branding**: SAIL logo and brand colors throughout

This design ensures familiarity for government/PSU users transitioning from the legacy FoxPro system.

## Database Schema

The system uses a normalized relational database with the following core tables:
- `employees`: Employee master data
- `training_programmes`: Training course definitions
- `training_schedules`: Scheduled training sessions
- `participations`: Employee-training linkage
- Supporting tables for categories, designations, and departments

## Development Workflow

1. **Planning**: Requirements analysis and design
2. **Implementation**: Feature development following government UI patterns
3. **Testing**: Validation of functionality and reports
4. **Deployment**: Internal PSU environment deployment

## Future Enhancements

- Advanced filtering and search capabilities
- Email notifications for upcoming trainings
- Mobile-responsive design
- Integration with HR systems
- Enhanced analytics and dashboards

## Support & Maintenance

For internal SAIL use only. Contact the IT department for support and feature requests.

## License

**Internal Use Only** - Steel Authority of India Limited (SAIL)

---

**Version**: 1.0  
**Last Updated**: January 2026  
**Developed for**: SAIL Training Department
