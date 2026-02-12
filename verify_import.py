import requests
import json

# Query 1: Check Employee Count & Data Source
print("=" * 80)
print("SQL VERIFICATION QUERIES - HR DATA INTEGRATION")
print("=" * 80)
print()

# Get all employees to verify
url = 'http://localhost:8080/api/employees'
response = requests.get(url)

if response.status_code == 200:
    employees = response.json()
    print(f"✅ Total Employees Imported: {len(employees)}")
    print()
    
    # Sample first 5 employees
    print("Sample Employee Records:")
    print("-" * 80)
    for i, emp in enumerate(employees[:5], 1):
        print(f"{i}. Employee ID: {emp.get('employeeId', 'N/A')}")
        print(f"   Name: {emp.get('name', 'N/A')}")
        print(f"   Department: {emp.get('department', 'N/A')}")
        print(f"   Designation: {emp.get('designation', 'N/A')}")
        print(f"   Grade: {emp.get('grade', 'N/A')}")
        print()
    
    # Verify data source and legacy flags
    data_sources = {}
    legacy_counts = {'legacy': 0, 'live': 0}
    
    for emp in employees:
        ds = emp.get('dataSource', 'UNKNOWN')
        data_sources[ds] = data_sources.get(ds, 0) + 1
        
        if emp.get('isLegacyRecord', False):
            legacy_counts['legacy'] += 1
        else:
            legacy_counts['live'] += 1
    
    print("Data Source Distribution:")
    print("-" * 80)
    for ds, count in data_sources.items():
        print(f"  {ds}: {count} employees")
    print()
    
    print("Legacy vs Live Records:")
    print("-" * 80)
    print(f"  Legacy Records (isLegacyRecord=true): {legacy_counts['legacy']}")
    print(f"  Live Records (isLegacyRecord=false): {legacy_counts['live']}")
    print()
    
    # Check for employee IDs that might match training history
    print("Sample Employee IDs for JOIN verification:")
    print("-" * 80)
    sample_ids = [emp.get('employeeId') for emp in employees[:10] if emp.get('employeeId')]
    for emp_id in sample_ids:
        print(f"  {emp_id}")
    print()
    
else:
    print(f"❌ Failed to fetch employees: {response.status_code}")
    print(response.text)

print("=" * 80)
print("VALIDATION COMPLETE")
print("=" * 80)
