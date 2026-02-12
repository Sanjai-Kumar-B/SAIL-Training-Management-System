import pandas as pd
import os

def create_templates():
    output_dir = 'excel_imports'
    if not os.path.exists(output_dir):
        os.makedirs(output_dir)

    # 1. Employee Template
    employee_data = {
        'EmployeeNumber': ['1001', '1002'],
        'FullName': ['John Doe', 'Jane Smith'],
        'Gender': ['Male', 'Female'],
        'Designation': ['Manager', 'Engineer'],
        'IsExecutive': [1, 0],
        'Category': ['General', 'SC'],
        'DateOfJoining': ['2020-01-15', '2021-05-20'],
        'Department': ['Production', 'Maintenance'],
        'Status': ['Active', 'Active'],
        'Staff': ['Works', 'Staff'],
        'Grade': ['E3', 'S1']
    }
    df_emp = pd.DataFrame(employee_data)
    df_emp.to_excel(os.path.join(output_dir, 'employee_template.xlsx'), index=False)
    print(f"Created employee_template.xlsx")

    # 2. Training Programme Template
    programme_data = {
        'ProgrammeTitle': ['Safety Training 2024', 'Leadership Skills'],
        'Code': ['Inhouse', 'Sponsor'],
        'Description': ['Mandatory safety update', 'Managerial development'],
        'DurationDays': [1, 3],
        'MainHead': ['Safety', 'Managerial'],
        'SubHead': ['Fire Safety', 'Soft Skills'],
        'Category': ['Technical', 'Managerial'],
        'TrainingDate': ['2024-06-01', '2024-07-15'],
        'EndDate': ['2024-06-01', '2024-07-17'],
        'Location': ['Main Hall', 'Conference Room'],
        'ModeOfTarget': ['Physical', 'Online'],
        'Subject': ['Physical Safety', 'Communication'],
        'ProgramType': ['OHSMS', 'General']
    }
    df_prog = pd.DataFrame(programme_data)
    df_prog.to_excel(os.path.join(output_dir, 'program_template.xlsx'), index=False)
    print(f"Created program_template.xlsx")

    # 3. Training Schedule Template
    schedule_data = {
        'ProgrammeTitle': ['Safety Training 2024'],
        'StartDate': ['2024-08-01'],
        'EndDate': ['2024-08-01'],
        'Location': ['Main Hall']
    }
    pd.DataFrame(schedule_data).to_excel(os.path.join(output_dir, 'schedule_template.xlsx'), index=False)
    print(f"Created schedule_template.xlsx")

    # 4. Participation Template
    participation_data = {
        'ProgrammeTitle': ['Safety Training 2024', 'Safety Training 2024'],
        'EmployeeNumber': ['1001', '1002']
    }
    pd.DataFrame(participation_data).to_excel(os.path.join(output_dir, 'participation_template.xlsx'), index=False)
    print(f"Created participation_template.xlsx")

if __name__ == '__main__':
    create_templates()
