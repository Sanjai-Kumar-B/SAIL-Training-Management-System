import requests
import json

# Test Employee Profile API
base_url = 'http://localhost:8080/api'

print("=" * 80)
print("EMPLOYEE PROFILE API VALIDATION")
print("=" * 80)
print()

# Step 1: Get all employees to find valid IDs
print("Step 1: Fetching all employees...")
try:
    response = requests.get(f'{base_url}/employees')
    if response.status_code == 200:
        employees = response.json()
        print(f"✅ Found {len(employees)} employees in database")
        
        # Get first 5 employee IDs for testing
        sample_ids = [emp.get('employeeId') for emp in employees[:5] if emp.get('employeeId')]
        print(f"Sample Employee IDs: {sample_ids}")
        print()
    else:
        print(f"❌ Failed to fetch employees: {response.status_code}")
        print(response.text)
        exit(1)
except Exception as e:
    print(f"❌ Error: {e}")
    exit(1)

# Step 2: Test Employee Profile API
print("Step 2: Testing Employee Profile API...")
print("-" * 80)

test_results = []

for emp_id in sample_ids[:3]:  # Test first 3 employees
    print(f"\nTesting Employee ID: {emp_id}")
    try:
        response = requests.get(f'{base_url}/employees/{emp_id}/profile')
        
        if response.status_code == 200:
            profile = response.json()
            
            # Validation checks
            checks = {
                'HTTP 200': True,
                'employeeId matches': profile.get('employeeId') == emp_id,
                'name populated': bool(profile.get('name')),
                'department populated': bool(profile.get('department')),
                'trainingHistory exists': 'trainingHistory' in profile,
                'totalTrainings present': 'totalTrainings' in profile
            }
            
            all_passed = all(checks.values())
            status = "✅ PASS" if all_passed else "❌ FAIL"
            
            print(f"  Status: {status}")
            print(f"  Name: {profile.get('name')}")
            print(f"  Department: {profile.get('department')}")
            print(f"  Total Trainings: {profile.get('totalTrainings', 0)}")
            print(f"  Training History Records: {len(profile.get('trainingHistory', []))}")
            
            # Check for failed validations
            failed = [k for k, v in checks.items() if not v]
            if failed:
                print(f"  ❌ Failed checks: {', '.join(failed)}")
            
            test_results.append({
                'employeeId': emp_id,
                'status': 'PASS' if all_passed else 'FAIL',
                'checks': checks
            })
            
        else:
            print(f"  ❌ HTTP {response.status_code}")
            print(f"  Response: {response.text}")
            test_results.append({
                'employeeId': emp_id,
                'status': 'FAIL',
                'error': f'HTTP {response.status_code}'
            })
            
    except Exception as e:
        print(f"  ❌ Error: {e}")
        test_results.append({
            'employeeId': emp_id,
            'status': 'ERROR',
            'error': str(e)
        })

# Summary
print()
print("=" * 80)
print("VALIDATION SUMMARY")
print("=" * 80)

passed = sum(1 for r in test_results if r['status'] == 'PASS')
failed = sum(1 for r in test_results if r['status'] in ['FAIL', 'ERROR'])

print(f"Total Tests: {len(test_results)}")
print(f"Passed: {passed}")
print(f"Failed: {failed}")
print()

if failed == 0:
    print("✅ ALL TESTS PASSED - Employee Profile API is working correctly")
    print("✅ Logical JOIN between employees and training_history validated")
else:
    print("❌ SOME TESTS FAILED - Review errors above")

print("=" * 80)
