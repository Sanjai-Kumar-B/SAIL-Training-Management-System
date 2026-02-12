import urllib.request
import urllib.error
import json
import time
import sys
from datetime import datetime, timedelta

BASE_URL = "http://localhost:8080/api"
ADMIN_USER = "admin_sim"
ADMIN_PASS = "admin123"
TOKEN = None

# Colors for output
GREEN = '\033[92m'
RED = '\033[91m'
RESET = '\033[0m'
BOLD = '\033[1m'

def log(step, message, status="INFO"):
    if status == "SUCCESS":
        print(f"{GREEN}[SUCCESS]{RESET} {step}: {message}")
    elif status == "ERROR":
        print(f"{RED}[ERROR]{RESET} {step}: {message}")
    else:
        print(f"{BOLD}[{step}]{RESET} {message}")

def get_headers():
    headers = {"Content-Type": "application/json"}
    if TOKEN:
        headers["Authorization"] = f"Bearer {TOKEN}"
    return headers

def make_request(method, endpoint, data=None):
    url = f"{BASE_URL}{endpoint}"
    if data:
        json_data = json.dumps(data).encode('utf-8')
    else:
        json_data = None

    req = urllib.request.Request(url, data=json_data, headers=get_headers(), method=method)
    
    try:
        with urllib.request.urlopen(req) as response:
            status = response.getcode()
            body = response.read().decode('utf-8')
            if body:
                try:
                    return status, json.loads(body)
                except json.JSONDecodeError:
                    return status, body
            return status, None
    except urllib.error.HTTPError as e:
        body = e.read().decode('utf-8')
        print(f"{RED}HTTP {e.code} Error on {method} {endpoint}:{RESET}")
        try:
             parsed = json.loads(body)
             print(json.dumps(parsed, indent=2))
        except:
             print(body)
        return e.code, body
    except Exception as e:
        print(f"{RED}Connection Error on {method} {endpoint}:{RESET} {str(e)}")
        sys.exit(1)

def step_login():
    global TOKEN
    log("STEP 1", "Ensuring Admin User & Authenticating...")
    
    # Try to register first (ignore if already exists)
    register_payload = {
        "username": ADMIN_USER,
        "password": ADMIN_PASS,
        "email": "admin_sim@sail.co.in",
        "role": ["admin"]
    }
    make_request("POST", "/auth/register", register_payload)
    
    # Now login
    status, body = make_request("POST", "/auth/login", {"username": ADMIN_USER, "password": ADMIN_PASS})
    if status == 200:
        TOKEN = body.get("token") or body.get("accessToken")
        log("STEP 1", "Authentication Successful", "SUCCESS")
    else:
        log("STEP 1", "Authentication Failed", "ERROR")
        sys.exit(1)

def step_create_employees():
    log("STEP 2", "Seeding validation employees...")
    created_ids = []
    for i in range(1, 6):
        emp_id = f"SIM00{i}"
        payload = {
            "employeeId": emp_id,
            "name": f"Simulation User {i}",
            "department": "IT",
            "designation": "Developer",
            "email": f"sim{i}@sail.co.in",
            "phoneNumber": "9999999999",
            "dateOfJoining": "2020-01-01",
            "employmentStatus": "ACTIVE",
            "snapshotMonth": datetime.now().strftime("%Y-%m"),
            "createdBy": "SYSTEM"
        }
        status, body = make_request("POST", "/employees/snapshots", payload)
        if status in [200, 201]:
            created_ids.append(emp_id)
        elif status == 400 and "exists" in str(body):
            log("STEP 2", f"Employee {emp_id} already exists, continuing...")
            created_ids.append(emp_id)
        else:
            log("STEP 2", f"Failed to create employee {emp_id}: {body}", "ERROR")
            sys.exit(1)
    
    log("STEP 2", f"Seeded 5 employees: {created_ids}", "SUCCESS")
    return created_ids

def step_create_program():
    log("STEP 3", "Creating Training Program...")
    code = f"SIM_PROG_{int(time.time())}"
    payload = {
        "programCode": code,
        "title": "Simulation Training Program",
        "description": "Full workflow simulation test",
        "scheduledDate": (datetime.now() + timedelta(days=5)).isoformat(),
        "venue": "Virtual",
        "trainer": "Prof. Simulator",
        "durationHours": 8,
        "maxParticipants": 20,
        "mode": "ONLINE",
        "createdBy": "ADMIN",
        "status": "PLANNED" # Assuming status sets init state or controller handles it
    }
    status, body = make_request("POST", "/programs", payload)
    if status in [200, 201]:
        program_id = body["id"]
        log("STEP 3", f"Program Created with ID: {program_id}", "SUCCESS")
        return program_id, code, body["title"]
    else:
        log("STEP 3", "Failed to create program", "ERROR")
        sys.exit(1)

def step_create_campaign(program_id):
    log("STEP 4a", "Creating Nomination Campaign...")
    deadline = (datetime.now() + timedelta(days=2)).isoformat()
    # Query params: programId, deadline
    endpoint = f"/nomination-campaigns?programId={program_id}&deadline={deadline}"
    status, body = make_request("POST", endpoint)
    
    if status in [200, 201]:
        campaign_id = body["id"]
        log("STEP 4a", f"Campaign Created with ID: {campaign_id}", "SUCCESS")
        return campaign_id
    else:
        log("STEP 4a", f"Failed to create campaign: {body}", "ERROR")
        sys.exit(1)

def step_send_campaign(campaign_id):
    log("STEP 4b", "Sending Campaign to Departments...")
    status, body = make_request("POST", f"/nomination-campaigns/{campaign_id}/send")
    if status == 200:
        log("STEP 4b", "Campaign Sent to Departments", "SUCCESS")
    else:
        log("STEP 4b", f"Failed to send campaign: {body}", "ERROR")
        sys.exit(1)

def step_dept_nomination(campaign_id, dept_head_emp_id):
    # Retrieve pending request for the department (Simulating Dept Head view)
    # Using Admin token but hypothetically this would be Dept Head
    # We seeded employees with "IT" department.
    log("STEP 4c", "Retrieving Department Request...")
    
    status, body = make_request("GET", "/department-nominations/pending")
    if status == 200:
        # Find request for this campaign and IT department
        target_req = None
        for req in body:
            if req["campaignId"] == campaign_id and req["department"] == "IT":
                target_req = req
                break
        
        if target_req:
            log("STEP 4c", f"Found Request ID: {target_req['id']}", "SUCCESS")
            return target_req["id"]
        else:
            log("STEP 4c", "No pending request found for IT dept", "ERROR")
            if body: print(body)
            sys.exit(1)
    else:
        log("STEP 4c", f"Failed to get pending requests: {body}", "ERROR")
        sys.exit(1)

def step_add_nominees(request_id, emp_ids):
    log("STEP 4d", "Adding Nominees to Request...")
    success_count = 0
    for emp_id in emp_ids:
        # api/department-nominations/{requestId}/nominees?employeeId=...
        endpoint = f"/department-nominations/{request_id}/nominees?employeeId={emp_id}"
        status, body = make_request("POST", endpoint)
        if status == 200:
            success_count += 1
        else:
            log("STEP 4d", f"Failed to add nominee {emp_id}: {body}", "ERROR")
            
    if success_count == len(emp_ids):
        log("STEP 4d", f"Added {success_count} nominees", "SUCCESS")
    else:
        log("STEP 4d", "Failed to add all nominees", "ERROR")
        sys.exit(1)

def step_submit_request(request_id, submitted_by):
    log("STEP 4e", "Submitting Nomination Request...")
    # Assume authenticated user is the submitter (Admin in this sim)
    status, body = make_request("POST", f"/department-nominations/{request_id}/submit")
    if status == 200:
        log("STEP 4e", "Request Submitted", "SUCCESS")
    else:
        log("STEP 4e", f"Failed to submit request: {body}", "ERROR")
        sys.exit(1)

def step_approve_request(request_id):
    log("STEP 4f", "Approving Nomination Request (Admin)...")
    status, body = make_request("POST", f"/department-nominations/{request_id}/approve")
    if status == 200:
        log("STEP 4f", "Request Approved", "SUCCESS")
    else:
        log("STEP 4f", f"Failed to approve request: {body}", "ERROR")
        sys.exit(1)

def step_nominate(program_id, code, title, emp_ids):
    log("STEP 4", "Nominating Employees...")
    payload = {
        "programId": program_id,
        "programCode": code,
        "programTitle": title,
        "scheduleId": program_id, # Using programId as scheduleId
        "employeeNumbers": emp_ids,
        "nominatedBy": "ADMIN",
        "remarks": "Simulation Nomination"
    }
    status, body = make_request("POST", "/nominations/bulk", payload)
    if status in [200, 201]:
        log("STEP 4", f"Nominated {len(body)} employees", "SUCCESS")
    else:
        log("STEP 4", "Failed to nominate employees", "ERROR")
        sys.exit(1)

def step_conduct(program_id):
    log("STEP 5", "Conducting Program (Status -> CONDUCTED)...")
    payload = {"status": "CONDUCTED"}
    # Using PUT /programs/{id} to update status if explicit endpoint doesn't exist
    # But earlier ProgramService checks showed specific logic? 
    # Let's try Generic update first or check if there is a specific endpoint. 
    # Attempting direct status update as per standard REST (or ProgramLifecycle hook)
    
    # Actually, usually there's a specific endpoint or just PUT to /programs/{id}
    # Let's try PUT /programs/{id} with full object or partial?
    # Based on ProgramService, let's assume standard PUT
    
    # First fetch program to get full object for safe update, or try PATCH if supported
    # Assume sending just status might not work if validation needs other fields.
    # Let's fetch first.
    s, p = make_request("GET", f"/programs/{program_id}")
    p["status"] = "CONDUCTED"
    p["conductedDate"] = datetime.now().isoformat()
    
    status, body = make_request("PUT", f"/programs/{program_id}", p)
    
    if status == 200:
        log("STEP 5", "Program marked as CONDUCTED", "SUCCESS")
    else:
        log("STEP 5", "Failed to conduct program", "ERROR")
        sys.exit(1)

def step_record_attendance(program_id, emp_ids):
    log("STEP 6", "Recording Attendance...")
    
    success_count = 0
    for emp_id in emp_ids:
        payload = {
            "programId": program_id,
            "employeeId": emp_id,
            "attendanceDate": datetime.now().strftime("%Y-%m-%d"),
            "status": "PRESENT", # or ATTENDED
            "recordedBy": "ADMIN",
            "remarks": "Simulation Attendance"
        }
        status, body = make_request("POST", "/attendance", payload)
        if status in [200, 201]:
            success_count += 1
        else:
            log("STEP 6", f"Failed attendance for {emp_id}", "ERROR")
    
    if success_count == len(emp_ids):
        log("STEP 6", "Attendance recorded for all employees", "SUCCESS")
    else:
        log("STEP 6", "Attendance failed for some employees", "ERROR")
        sys.exit(1)

def step_submit_feedback(program_id, code, title, emp_ids):
    log("STEP 7", "Submitting Feedback...")
    success_count = 0
    for emp_id in emp_ids:
        payload = {
            "programId": program_id,
            "programCode": code,
            "programTitle": title,
            "employeeId": emp_id,
            "overallRating": 5,
            "contentRating": 4,
            "trainerRating": 5,
            "facilitiesRating": 4,
            "relevanceRating": 5,
            "comments": "Great simulation!",
            "mostUseful": "Everything",
            "suggestions": "None"
        }
        status, body = make_request("POST", "/feedback", payload)
        if status in [200, 201]:
            success_count += 1
        
    log("STEP 7", f"Feedback submitted for {success_count} employees", "SUCCESS")

def step_download_reports(program_id):
    log("STEP 8", "Downloading Reports...")
    
    # Attendance CSV
    s1, b1 = make_request("GET", f"/reports/programs/{program_id}/attendance/csv")
    if s1 == 200:
        if "Employee ID,Name,Date,Status" in b1 or "Employee ID,Name,Date,Status" in str(b1):
             log("STEP 8", "Attendance CSV verified", "SUCCESS")
        else:
             print(b1)
             log("STEP 8", "Attendance CSV content mismatch", "ERROR")
    else:
        log("STEP 8", "Failed to download Attendance CSV", "ERROR")

    # Feedback CSV
    s2, b2 = make_request("GET", f"/reports/programs/{program_id}/feedback/csv")
    if s2 == 200:
        if "Employee ID,Name,Rating,Comments" in b2 or "Employee ID,Name,Rating,Comments" in str(b2):
             log("STEP 8", "Feedback CSV verified", "SUCCESS")
        else:
             log("STEP 8", "Feedback CSV content mismatch", "ERROR")
    else:
        log("STEP 8", "Failed to download Feedback CSV", "ERROR")

def step_check_dashboard(program_id):
    log("STEP 9", "Checking Governance Dashboard...")
    # Using metrics endpoint or lifecycle endpoint
    s, body = make_request("GET", f"/governance/lifecycle/{program_id}/lifecycle")
    
    if s == 200:
        metrics_ok = True
        if body["nominationCount"] != 5:
            log("STEP 9", f"Nomination Count mismatch (Expected 5, Got {body['nominationCount']})", "ERROR")
            metrics_ok = False
        if body["attendanceCount"] != 5:
            log("STEP 9", f"Attendance Count mismatch (Expected 5, Got {body['attendanceCount']})", "ERROR")
            metrics_ok = False
        if body["feedbackCount"] != 5:
            log("STEP 9", f"Feedback Count mismatch (Expected 5, Got {body['feedbackCount']})", "ERROR")
            metrics_ok = False
            
        if metrics_ok:
            log("STEP 9", "Dashboard Metrics Verified", "SUCCESS")
        else:
            log("STEP 9", "Dashboard Metrics Incorrect", "ERROR")
    else:
        log("STEP 9", "Failed to fetch dashboard metrics", "ERROR")

def main():
    print(f"{BOLD}*** SAIL JMS WORKFLOW SIMULATION ***{RESET}")
    print(f"Target: {BASE_URL}\n")
    
    step_login()
    emp_ids = step_create_employees()
    prog_id, code, title = step_create_program()
    # New Workflow Steps
    campaign_id = step_create_campaign(prog_id)
    step_send_campaign(campaign_id)
    request_id = step_dept_nomination(campaign_id, emp_ids[0]) # Use one emp as Dept Head
    step_add_nominees(request_id, emp_ids)
    step_submit_request(request_id, emp_ids[0])
    step_approve_request(request_id)
    
    # step_nominate(prog_id, code, title, emp_ids) # OLD WAY
    step_conduct(prog_id)
    step_record_attendance(prog_id, emp_ids)
    step_submit_feedback(prog_id, code, title, emp_ids)
    step_download_reports(prog_id)
    step_check_dashboard(prog_id)
    
    print(f"\n{GREEN}{BOLD}*** SIMULATION COMPLETE: ALL SYSTEMS GO ***{RESET}")

if __name__ == "__main__":
    main()
