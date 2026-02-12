import requests
import json
import time

BASE_URL = "http://localhost:8080/api"
AUTH_URL = f"{BASE_URL}/auth"

def print_result(test_name, success, message):
    status = "PASS" if success else "FAIL"
    print(f"[{status}] {test_name}: {message}")

def test_login(username, password):
    try:
        response = requests.post(f"{AUTH_URL}/login", json={
            "username": username,
            "password": password
        })
        if response.status_code == 200:
            return True, response.json().get("token")
        else:
            return False, f"Status {response.status_code}: {response.text}"
    except Exception as e:
        return False, str(e)

def test_protected_endpoint(endpoint, token=None):
    headers = {}
    if token:
        headers["Authorization"] = f"Bearer {token}"
    
    try:
        response = requests.get(f"{BASE_URL}/{endpoint}", headers=headers)
        return response.status_code
    except Exception as e:
        return 500

def run_tests():
    print("=== SECURITY SMOKE TESTS ===\n")

    # 1. Test Login (Admin)
    success, token = test_login("admin", "admin123")
    print_result("Login (Admin)", success, "Token received" if success else token)
    
    if not success:
        print("Skipping remaining tests due to login failure.")
        return

    admin_token = token

    # 2. Test Unauthenticated Access (Should fail)
    status = test_protected_endpoint("employees")
    print_result("Unauthenticated Access", status == 401, f"Status {status} (Expected 401)")

    # 3. Test Authenticated Access (Should pass)
    status = test_protected_endpoint("employees", admin_token)
    print_result("Authenticated Access (Admin)", status == 200, f"Status {status} (Expected 200)")

    print("\n=== TESTS COMPLETED ===")

if __name__ == "__main__":
    run_tests()
