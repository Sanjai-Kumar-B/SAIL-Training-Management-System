"""
Mock Data Generator for SAIL Training Management System
Generates realistic employee, training programme, and schedule data
"""

import sqlite3
from datetime import datetime, timedelta
import random
from database import get_db_connection

# Configuration
NUM_EMPLOYEES = 50
NUM_PROGRAMMES = 20
NUM_SCHEDULES = 30

# Sample data pools
DEPARTMENTS = [
    'Production', 'Quality Control', 'Maintenance', 'Human Resources',
    'Finance', 'Safety', 'Engineering', 'Operations', 'IT', 'Administration'
]

DESIGNATIONS = {
    'Executive': [
        'General Manager', 'Deputy General Manager', 'Assistant General Manager',
        'Senior Manager', 'Manager', 'Deputy Manager', 'Assistant Manager'
    ],
    'Non-Executive': [
        'Senior Technician', 'Technician', 'Junior Technician', 'Operator',
        'Senior Operator', 'Clerk', 'Assistant', 'Helper', 'Supervisor'
    ]
}

CATEGORIES = ['GENERAL', 'SC', 'ST', 'OBC']

FIRST_NAMES = [
    'Rajesh', 'Priya', 'Amit', 'Sneha', 'Vikram', 'Anjali', 'Suresh', 'Kavita',
    'Arun', 'Meera', 'Ravi', 'Deepa', 'Manoj', 'Pooja', 'Sanjay', 'Nisha',
    'Ramesh', 'Sunita', 'Kiran', 'Lakshmi', 'Vijay', 'Rekha', 'Ashok', 'Geeta',
    'Dinesh', 'Savita', 'Prakash', 'Usha', 'Mohan', 'Radha', 'Santosh', 'Anita',
    'Naresh', 'Shanti', 'Mahesh', 'Kamala', 'Sunil', 'Parvati', 'Rajendra', 'Sarita'
]

LAST_NAMES = [
    'Kumar', 'Singh', 'Sharma', 'Verma', 'Gupta', 'Reddy', 'Patel', 'Rao',
    'Nair', 'Iyer', 'Joshi', 'Desai', 'Mehta', 'Shah', 'Pillai', 'Menon',
    'Kulkarni', 'Agarwal', 'Banerjee', 'Chatterjee', 'Das', 'Ghosh', 'Mishra', 'Pandey'
]

TRAINING_PROGRAMMES = [
    {
        'title': 'Advanced Steel Manufacturing Techniques',
        'code': 'ASMT-101',
        'description': 'Comprehensive training on modern steel manufacturing processes and quality control',
        'duration': 5,
        'type': 'In-House',
        'faculty': 'Dr. R.K. Sharma'
    },
    {
        'title': 'Industrial Safety and Hazard Management',
        'code': 'ISHM-201',
        'description': 'Safety protocols, hazard identification, and emergency response procedures',
        'duration': 3,
        'type': 'In-House',
        'faculty': 'Safety Training Institute'
    },
    {
        'title': 'Quality Management Systems - ISO 9001',
        'code': 'QMS-301',
        'description': 'ISO 9001 standards implementation and quality assurance practices',
        'duration': 4,
        'type': 'Sponsored',
        'faculty': 'Bureau of Indian Standards'
    },
    {
        'title': 'Leadership and Team Management',
        'code': 'LTM-401',
        'description': 'Developing leadership skills and effective team management strategies',
        'duration': 3,
        'type': 'Sponsored',
        'faculty': 'Indian Institute of Management'
    },
    {
        'title': 'Preventive Maintenance Practices',
        'code': 'PMP-501',
        'description': 'Maintenance planning, predictive maintenance, and equipment reliability',
        'duration': 4,
        'type': 'In-House',
        'faculty': 'Maintenance Department'
    },
    {
        'title': 'Environmental Management and Sustainability',
        'code': 'EMS-601',
        'description': 'Environmental compliance, waste management, and sustainable practices',
        'duration': 2,
        'type': 'Sponsored',
        'faculty': 'Environmental Protection Agency'
    },
    {
        'title': 'Fire Safety and Emergency Response',
        'code': 'FSER-701',
        'description': 'Fire prevention, firefighting techniques, and emergency evacuation procedures',
        'duration': 2,
        'type': 'In-House',
        'faculty': 'Fire Safety Department'
    },
    {
        'title': 'Computer Skills and MS Office',
        'code': 'CSMO-801',
        'description': 'Basic computer operations, MS Office suite, and email communication',
        'duration': 5,
        'type': 'In-House',
        'faculty': 'IT Training Center'
    },
    {
        'title': 'Financial Management for Managers',
        'code': 'FMM-901',
        'description': 'Budget planning, financial analysis, and cost control techniques',
        'duration': 3,
        'type': 'Sponsored',
        'faculty': 'Institute of Chartered Accountants'
    },
    {
        'title': 'Workplace Communication Skills',
        'code': 'WCS-1001',
        'description': 'Effective communication, presentation skills, and interpersonal relations',
        'duration': 2,
        'type': 'In-House',
        'faculty': 'HR Development Center'
    },
    {
        'title': 'Metallurgy and Material Science',
        'code': 'MMS-1101',
        'description': 'Advanced metallurgical processes and material properties',
        'duration': 6,
        'type': 'Sponsored',
        'faculty': 'National Metallurgical Laboratory'
    },
    {
        'title': 'Energy Conservation and Management',
        'code': 'ECM-1201',
        'description': 'Energy efficiency, conservation techniques, and renewable energy',
        'duration': 3,
        'type': 'In-House',
        'faculty': 'Energy Management Cell'
    },
    {
        'title': 'Industrial Automation and PLC',
        'code': 'IAPLC-1301',
        'description': 'Programmable Logic Controllers and industrial automation systems',
        'duration': 5,
        'type': 'Sponsored',
        'faculty': 'Automation Training Institute'
    },
    {
        'title': 'Human Resource Management',
        'code': 'HRM-1401',
        'description': 'HR policies, employee relations, and performance management',
        'duration': 4,
        'type': 'Sponsored',
        'faculty': 'XLRI School of Management'
    },
    {
        'title': 'Occupational Health and Hygiene',
        'code': 'OHH-1501',
        'description': 'Workplace health monitoring, hygiene standards, and medical surveillance',
        'duration': 2,
        'type': 'In-House',
        'faculty': 'Occupational Health Center'
    },
    {
        'title': 'Project Management Professional',
        'code': 'PMP-1601',
        'description': 'Project planning, execution, monitoring, and control methodologies',
        'duration': 5,
        'type': 'Sponsored',
        'faculty': 'Project Management Institute'
    },
    {
        'title': 'Welding Technology and Inspection',
        'code': 'WTI-1701',
        'description': 'Advanced welding techniques and quality inspection methods',
        'duration': 4,
        'type': 'In-House',
        'faculty': 'Welding Research Institute'
    },
    {
        'title': 'Cyber Security Awareness',
        'code': 'CSA-1801',
        'description': 'Information security, data protection, and cyber threat prevention',
        'duration': 2,
        'type': 'Sponsored',
        'faculty': 'National Cyber Security Center'
    },
    {
        'title': 'Stress Management and Work-Life Balance',
        'code': 'SMWLB-1901',
        'description': 'Stress reduction techniques, mindfulness, and maintaining work-life balance',
        'duration': 1,
        'type': 'In-House',
        'faculty': 'Wellness Center'
    },
    {
        'title': 'Supply Chain and Logistics Management',
        'code': 'SCLM-2001',
        'description': 'Supply chain optimization, inventory management, and logistics planning',
        'duration': 4,
        'type': 'Sponsored',
        'faculty': 'Indian Institute of Materials Management'
    }
]

LOCATIONS = [
    'SAIL Training Center - Bhilai',
    'SAIL Training Center - Rourkela',
    'SAIL Training Center - Durgapur',
    'SAIL Training Center - Bokaro',
    'SAIL Management Training Institute - Ranchi',
    'External Venue - Delhi',
    'External Venue - Mumbai',
    'External Venue - Bangalore',
    'Plant Training Hall - A Block',
    'Plant Training Hall - B Block'
]


def clear_existing_data():
    """Clear all existing data from tables"""
    conn = get_db_connection()
    conn.execute('DELETE FROM TrainingParticipation')
    conn.execute('DELETE FROM TrainingSchedules')
    conn.execute('DELETE FROM TrainingProgrammes')
    conn.execute('DELETE FROM Employees')
    conn.commit()
    conn.close()
    print("✓ Cleared existing data")


def generate_employees():
    """Generate mock employee data"""
    conn = get_db_connection()
    employees = []
    
    for i in range(1, NUM_EMPLOYEES + 1):
        # Determine if executive (30% chance)
        is_executive = 1 if random.random() < 0.3 else 0
        
        # Select designation based on executive status
        designation_pool = DESIGNATIONS['Executive'] if is_executive else DESIGNATIONS['Non-Executive']
        designation = random.choice(designation_pool)
        
        # Generate employee details
        first_name = random.choice(FIRST_NAMES)
        last_name = random.choice(LAST_NAMES)
        full_name = f"{first_name} {last_name}"
        
        employee_number = f"SAIL{str(i).zfill(5)}"
        category = random.choice(CATEGORIES)
        department = random.choice(DEPARTMENTS)
        
        # Generate joining date (between 1995 and 2023)
        start_date = datetime(1995, 1, 1)
        end_date = datetime(2023, 12, 31)
        days_between = (end_date - start_date).days
        random_days = random.randint(0, days_between)
        date_of_joining = (start_date + timedelta(days=random_days)).strftime('%Y-%m-%d')
        
        employees.append({
            'EmployeeNumber': employee_number,
            'FullName': full_name,
            'Designation': designation,
            'IsExecutive': is_executive,
            'Category': category,
            'DateOfJoining': date_of_joining,
            'Department': department
        })
    
    # Insert employees
    for emp in employees:
        conn.execute('''
            INSERT INTO Employees (EmployeeNumber, FullName, Designation, IsExecutive, Category, DateOfJoining, Department)
            VALUES (?, ?, ?, ?, ?, ?, ?)
        ''', (
            emp['EmployeeNumber'],
            emp['FullName'],
            emp['Designation'],
            emp['IsExecutive'],
            emp['Category'],
            emp['DateOfJoining'],
            emp['Department']
        ))
    
    conn.commit()
    conn.close()
    print(f"✓ Generated {NUM_EMPLOYEES} employees")
    return employees


def generate_training_programmes():
    """Generate mock training programme data"""
    conn = get_db_connection()
    programme_ids = []
    
    for prog in TRAINING_PROGRAMMES:
        cursor = conn.execute('''
            INSERT INTO TrainingProgrammes (ProgrammeTitle, Code, Description, DurationDays, TrainingType, Faculty)
            VALUES (?, ?, ?, ?, ?, ?)
        ''', (
            prog['title'],
            prog['code'],
            prog['description'],
            prog['duration'],
            prog['type'],
            prog['faculty']
        ))
        programme_ids.append(cursor.lastrowid)
    
    conn.commit()
    conn.close()
    print(f"✓ Generated {len(TRAINING_PROGRAMMES)} training programmes")
    return programme_ids


def generate_schedules(programme_ids):
    """Generate mock training schedule data"""
    conn = get_db_connection()
    schedule_ids = []
    
    # Generate schedules for the past year and upcoming 6 months
    start_date = datetime.now() - timedelta(days=365)
    end_date = datetime.now() + timedelta(days=180)
    
    for i in range(NUM_SCHEDULES):
        # Pick a random programme
        programme_id = random.choice(programme_ids)
        
        # Get programme duration
        prog_data = conn.execute('SELECT DurationDays FROM TrainingProgrammes WHERE ProgrammeID = ?', 
                                (programme_id,)).fetchone()
        duration_days = prog_data['DurationDays']
        
        # Generate random start date
        days_range = (end_date - start_date).days
        random_days = random.randint(0, days_range)
        schedule_start = start_date + timedelta(days=random_days)
        schedule_end = schedule_start + timedelta(days=duration_days - 1)
        
        location = random.choice(LOCATIONS)
        
        cursor = conn.execute('''
            INSERT INTO TrainingSchedules (ProgrammeID, StartDate, EndDate, Location)
            VALUES (?, ?, ?, ?)
        ''', (
            programme_id,
            schedule_start.strftime('%Y-%m-%d'),
            schedule_end.strftime('%Y-%m-%d'),
            location
        ))
        schedule_ids.append(cursor.lastrowid)
    
    conn.commit()
    conn.close()
    print(f"✓ Generated {NUM_SCHEDULES} training schedules")
    return schedule_ids


def generate_participations(schedule_ids):
    """Generate mock training participation data"""
    conn = get_db_connection()
    
    # Get all employee IDs
    employees = conn.execute('SELECT EmployeeID FROM Employees').fetchall()
    employee_ids = [emp['EmployeeID'] for emp in employees]
    
    participation_count = 0
    
    for schedule_id in schedule_ids:
        # Get schedule details
        schedule = conn.execute('''
            SELECT s.*, p.DurationDays 
            FROM TrainingSchedules s
            JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
            WHERE s.ScheduleID = ?
        ''', (schedule_id,)).fetchone()
        
        # Randomly assign 5-15 participants per schedule
        num_participants = random.randint(5, 15)
        selected_employees = random.sample(employee_ids, min(num_participants, len(employee_ids)))
        
        for emp_id in selected_employees:
            # 90% completion rate
            status = 'Completed' if random.random() < 0.9 else 'Absent'
            mandays = schedule['DurationDays'] if status == 'Completed' else 0
            
            try:
                conn.execute('''
                    INSERT INTO TrainingParticipation (ScheduleID, EmployeeID, Status, Mandays)
                    VALUES (?, ?, ?, ?)
                ''', (schedule_id, emp_id, status, mandays))
                participation_count += 1
            except sqlite3.IntegrityError:
                # Skip if duplicate
                pass
    
    conn.commit()
    conn.close()
    print(f"✓ Generated {participation_count} training participation records")


def print_summary():
    """Print summary of generated data"""
    conn = get_db_connection()
    
    emp_count = conn.execute('SELECT COUNT(*) as count FROM Employees').fetchone()['count']
    prog_count = conn.execute('SELECT COUNT(*) as count FROM TrainingProgrammes').fetchone()['count']
    sched_count = conn.execute('SELECT COUNT(*) as count FROM TrainingSchedules').fetchone()['count']
    part_count = conn.execute('SELECT COUNT(*) as count FROM TrainingParticipation').fetchone()['count']
    
    exec_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE IsExecutive = 1').fetchone()['count']
    non_exec_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE IsExecutive = 0').fetchone()['count']
    
    sc_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE Category = "SC"').fetchone()['count']
    st_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE Category = "ST"').fetchone()['count']
    
    conn.close()
    
    print("\n" + "="*60)
    print("MOCK DATA GENERATION SUMMARY")
    print("="*60)
    print(f"Total Employees:           {emp_count}")
    print(f"  - Executive:             {exec_count}")
    print(f"  - Non-Executive:         {non_exec_count}")
    print(f"  - SC Category:           {sc_count}")
    print(f"  - ST Category:           {st_count}")
    print(f"\nTotal Training Programmes: {prog_count}")
    print(f"Total Training Schedules:  {sched_count}")
    print(f"Total Participations:      {part_count}")
    print("="*60)
    print("\n✓ Mock data generation completed successfully!")


def main():
    """Main execution function"""
    print("\n" + "="*60)
    print("SAIL TRAINING MANAGEMENT SYSTEM - MOCK DATA GENERATOR")
    print("="*60 + "\n")
    
    print("Starting mock data generation...\n")
    
    # Clear existing data
    clear_existing_data()
    
    # Generate data
    generate_employees()
    programme_ids = generate_training_programmes()
    schedule_ids = generate_schedules(programme_ids)
    generate_participations(schedule_ids)
    
    # Print summary
    print_summary()


if __name__ == '__main__':
    main()
