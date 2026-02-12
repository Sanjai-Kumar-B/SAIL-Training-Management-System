import requests

url = 'http://localhost:8080/api/employees/import'
files = {'file': open('d:/Projects/SAIL_JAVA/Employee.xlsx', 'rb')}
data = {'uploadedBy': 'SYSTEM_ADMIN'}

response = requests.post(url, files=files, data=data)
print(f"Status Code: {response.status_code}")
print(f"Response: {response.text}")
