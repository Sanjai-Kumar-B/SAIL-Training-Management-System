import sqlite3

conn = sqlite3.connect('sail.db')
conn.row_factory = sqlite3.Row

print("\n" + "="*80)
print("SAIL TRAINING MANAGEMENT SYSTEM - MOCK DATA SUMMARY")
print("="*80 + "\n")

# Get counts
emp_count = conn.execute('SELECT COUNT(*) as count FROM Employees').fetchone()['count']
prog_count = conn.execute('SELECT COUNT(*) as count FROM TrainingProgrammes').fetchone()['count']
sched_count = conn.execute('SELECT COUNT(*) as count FROM TrainingSchedules').fetchone()['count']
part_count = conn.execute('SELECT COUNT(*) as count FROM TrainingParticipation').fetchone()['count']

exec_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE IsExecutive = 1').fetchone()['count']
non_exec_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE IsExecutive = 0').fetchone()['count']

sc_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE Category = "SC"').fetchone()['count']
st_count = conn.execute('SELECT COUNT(*) as count FROM Employees WHERE Category = "ST"').fetchone()['count']

print(f"📊 STATISTICS")
print(f"{'─'*80}")
print(f"Total Employees:           {emp_count}")
print(f"  - Executive:             {exec_count}")
print(f"  - Non-Executive:         {non_exec_count}")
print(f"  - SC Category:           {sc_count}")
print(f"  - ST Category:           {st_count}")
print(f"\nTotal Training Programmes: {prog_count}")
print(f"Total Training Schedules:  {sched_count}")
print(f"Total Participations:      {part_count}\n")

print(f"👥 SAMPLE EMPLOYEES (First 10)")
print(f"{'─'*80}")
print(f"{'Emp ID':<15} {'Name':<25} {'Department':<20} {'Designation':<20}")
print(f"{'─'*80}")
employees = conn.execute('SELECT EmployeeNumber, FullName, Department, Designation FROM Employees LIMIT 10').fetchall()
for emp in employees:
    print(f"{emp['EmployeeNumber']:<15} {emp['FullName']:<25} {emp['Department']:<20} {emp['Designation']:<20}")

print(f"\n📚 SAMPLE TRAINING PROGRAMMES (First 10)")
print(f"{'─'*80}")
print(f"{'Code':<15} {'Title':<50} {'Duration':<10}")
print(f"{'─'*80}")
programmes = conn.execute('SELECT Code, ProgrammeTitle, DurationDays FROM TrainingProgrammes LIMIT 10').fetchall()
for prog in programmes:
    print(f"{prog['Code']:<15} {prog['ProgrammeTitle']:<50} {prog['DurationDays']} days")

print(f"\n📅 SAMPLE TRAINING SCHEDULES (First 10)")
print(f"{'─'*80}")
print(f"{'Programme':<40} {'Start Date':<15} {'End Date':<15} {'Location':<30}")
print(f"{'─'*80}")
schedules = conn.execute('''
    SELECT p.ProgrammeTitle, s.StartDate, s.EndDate, s.Location 
    FROM TrainingSchedules s
    JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
    LIMIT 10
''').fetchall()
for sched in schedules:
    print(f"{sched['ProgrammeTitle']:<40} {sched['StartDate']:<15} {sched['EndDate']:<15} {sched['Location']:<30}")

print(f"\n{'='*80}\n")

conn.close()
