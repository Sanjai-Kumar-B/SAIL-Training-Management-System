import requests
import os

def test_import():
    base_url = "http://localhost:5000/api/import"
    template_dir = "excel_imports"
    
    # 1. Test Employee Import
    emp_file = os.path.join(template_dir, "employee_template.xlsx")
    with open(emp_file, 'rb') as f:
        print("Testing Employee Import...")
        files = {'file': ('employee_template.xlsx', f, 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet')}
        response = requests.post(f"{base_url}/employees", files=files)
        print(response.status_code, response.json())
        
    # 2. Test Programme Import
    prog_file = os.path.join(template_dir, "program_template.xlsx")
    with open(prog_file, 'rb') as f:
        print("\nTesting Programme Import...")
        files = {'file': ('program_template.xlsx', f, 'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet')}
        response = requests.post(f"{base_url}/programmes", files=files)
        print(response.status_code, response.json())

if __name__ == "__main__":
    test_import()
