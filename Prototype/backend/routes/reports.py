from flask import Blueprint, send_file, request, jsonify
from database import get_db_connection
from reportlab.lib import colors
from reportlab.lib.pagesizes import letter
from reportlab.platypus import SimpleDocTemplate, Table, TableStyle, Paragraph, Spacer, Image
from reportlab.lib.styles import getSampleStyleSheet, ParagraphStyle
import pandas as pd
from reportlab.pdfgen import canvas
import io
import os
import zipfile
from datetime import datetime

bp = Blueprint('reports', __name__, url_prefix='/api/reports')

def generate_pdf(buffer, title, data_list):
    c = canvas.Canvas(buffer, pagesize=letter)
    width, height = letter
    c.setFont("Helvetica-Bold", 16)
    c.drawString(100, height - 50, title)
    
    c.setFont("Helvetica", 10)
    y = height - 80
    for row in data_list:
        text = str(row)
        c.drawString(50, y, text)
        y -= 20
        if y < 50:
            c.showPage()
            y = height - 50
            c.setFont("Helvetica", 10)
    c.save()

@bp.route('/monthly', methods=['GET'])
def monthly_report():
    month = request.args.get('month') # 'YYYY-MM'
    if not month:
        return jsonify({"error": "Month parameter (YYYY-MM) required"}), 400

    conn = get_db_connection()
    query = '''
        SELECT e.FullName, e.Department, p.ProgrammeTitle, s.StartDate, s.EndDate
        FROM TrainingParticipation tp
        JOIN TrainingSchedules s ON tp.ScheduleID = s.ScheduleID
        JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
        JOIN Employees e ON tp.EmployeeID = e.EmployeeID
        WHERE strftime('%Y-%m', s.StartDate) = ?
    '''
    data = conn.execute(query, (month,)).fetchall()
    conn.close()

    # Simple PDF generation
    buffer = io.BytesIO()
    generate_pdf(buffer, f"Monthly Training Report - {month}", [dict(ix) for ix in data])
    buffer.seek(0)
    
    return send_file(buffer, as_attachment=True, download_name=f'report_{month}.pdf', mimetype='application/pdf')

@bp.route('/sc_st', methods=['GET'])
def sc_st_report():
    conn = get_db_connection()
    query = '''
        SELECT e.FullName, e.Category, p.ProgrammeTitle, s.StartDate
        FROM TrainingParticipation tp
        JOIN Employees e ON tp.EmployeeID = e.EmployeeID
        JOIN TrainingSchedules s ON tp.ScheduleID = s.ScheduleID
        JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
        WHERE e.Category IN ('SC', 'ST')
    '''
    data = conn.execute(query).fetchall()
    conn.close()

    if request.args.get('format') == 'json':
        return jsonify([dict(ix) for ix in data])

    buffer = io.BytesIO()
    generate_pdf(buffer, "SC/ST Participation Report", [dict(ix) for ix in data])
    buffer.seek(0)
    
    return send_file(buffer, as_attachment=True, download_name='sc_st_report.pdf', mimetype='application/pdf')

@bp.route('/annual', methods=['GET'])
def annual_report():
    conn = get_db_connection()
    # Simple dump of all trainings for now
    query = '''
        SELECT p.ProgrammeTitle, s.StartDate, s.EndDate, COUNT(tp.ParticipationID) as Participants
        FROM TrainingSchedules s
        JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
        LEFT JOIN TrainingParticipation tp ON s.ScheduleID = tp.ScheduleID
        GROUP BY s.ScheduleID
    '''
    data = conn.execute(query).fetchall()
    conn.close()

    if request.args.get('format') == 'json':
        return jsonify([dict(ix) for ix in data])

    buffer = io.BytesIO()
    generate_pdf(buffer, "Annual Training Report", [dict(ix) for ix in data])
    buffer.seek(0)
    return send_file(buffer, as_attachment=True, download_name='annual_report.pdf', mimetype='application/pdf')

@bp.route('/department', methods=['GET'])
def department_report():
    conn = get_db_connection()
    query = '''
        SELECT e.Department, COUNT(tp.ParticipationID) as TotalTrainings
        FROM TrainingParticipation tp
        JOIN Employees e ON tp.EmployeeID = e.EmployeeID
        GROUP BY e.Department
    '''
    data = conn.execute(query).fetchall()
    conn.close()

    if request.args.get('format') == 'json':
        return jsonify([dict(ix) for ix in data])

    buffer = io.BytesIO()
    generate_pdf(buffer, "Department-wise Training Analysis", [dict(ix) for ix in data])
    buffer.seek(0)
    return send_file(buffer, as_attachment=True, download_name='department_report.pdf', mimetype='application/pdf')

@bp.route('/feedback', methods=['GET'])
def feedback_report():
    # Placeholder
    data = [{'Message': 'Feedback module not yet implemented.'}]
    
    if request.args.get('format') == 'json':
        return jsonify(data)

    buffer = io.BytesIO()
    generate_pdf(buffer, "Feedback Summary", data)
    buffer.seek(0)
    return send_file(buffer, as_attachment=True, download_name='feedback_report.pdf', mimetype='application/pdf')
@bp.route('/all', methods=['GET'])
def download_all_reports():
    conn = get_db_connection()
    reports_dir = os.path.join(os.getcwd(), 'backend', 'reports')
    if not os.path.exists(reports_dir):
        os.makedirs(reports_dir)

    timestamp = datetime.now().strftime("%Y%m%d_%H%M%S")
    files_to_zip = []

    # 1. SC/ST Report
    query_sc_st = '''
        SELECT e.FullName, e.Category, p.ProgrammeTitle, s.StartDate
        FROM TrainingParticipation tp
        JOIN Employees e ON tp.EmployeeID = e.EmployeeID
        JOIN TrainingSchedules s ON tp.ScheduleID = s.ScheduleID
        JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
        WHERE e.Category IN ('SC', 'ST')
    '''
    data_sc_st = conn.execute(query_sc_st).fetchall()
    sc_st_path = os.path.join(reports_dir, f'sc_st_report_{timestamp}.pdf')
    with open(sc_st_path, 'wb') as f:
        generate_pdf(f, "SC/ST Participation Report", [dict(ix) for ix in data_sc_st])
    files_to_zip.append(sc_st_path)

    # 2. Annual Report
    query_annual = '''
        SELECT p.ProgrammeTitle, s.StartDate, s.EndDate, COUNT(tp.ParticipationID) as Participants
        FROM TrainingSchedules s
        JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
        LEFT JOIN TrainingParticipation tp ON s.ScheduleID = tp.ScheduleID
        GROUP BY s.ScheduleID
    '''
    data_annual = conn.execute(query_annual).fetchall()
    annual_path = os.path.join(reports_dir, f'annual_report_{timestamp}.pdf')
    with open(annual_path, 'wb') as f:
        generate_pdf(f, "Annual Training Report", [dict(ix) for ix in data_annual])
    files_to_zip.append(annual_path)

    # 3. Department Report
    query_dept = '''
        SELECT e.Department, COUNT(tp.ParticipationID) as TotalTrainings
        FROM TrainingParticipation tp
        JOIN Employees e ON tp.EmployeeID = e.EmployeeID
        GROUP BY e.Department
    '''
    data_dept = conn.execute(query_dept).fetchall()
    dept_path = os.path.join(reports_dir, f'department_report_{timestamp}.pdf')
    with open(dept_path, 'wb') as f:
        generate_pdf(f, "Department-wise Training Analysis", [dict(ix) for ix in data_dept])
    files_to_zip.append(dept_path)

    # 4. Feedback Report (Placeholder)
    feedback_path = os.path.join(reports_dir, f'feedback_report_{timestamp}.pdf')
    with open(feedback_path, 'wb') as f:
        generate_pdf(f, "Feedback Summary", [{'Message': 'Feedback module not yet implemented.'}])
    files_to_zip.append(feedback_path)

    conn.close()

    # Create ZIP
    zip_buffer = io.BytesIO()
    with zipfile.ZipFile(zip_buffer, 'w') as zf:
        for file_path in files_to_zip:
            zf.write(file_path, os.path.basename(file_path))
    
    zip_buffer.seek(0)
    return send_file(
        zip_buffer,
        as_attachment=True,
        download_name=f'all_reports_{timestamp}.zip',
        mimetype='application/zip'
    )

@bp.route('/employee/<int:employee_id>/pdf', methods=['GET'])
def employee_pdf_report(employee_id):
    conn = get_db_connection()
    try:
        # Fetch employee details
        employee = conn.execute('SELECT * FROM Employees WHERE EmployeeID = ?', (employee_id,)).fetchone()
        if not employee:
            return jsonify({"error": "Employee not found"}), 404
        
        employee = dict(employee)

        # Fetch training history
        query = '''
            SELECT p.ProgrammeTitle, s.StartDate, s.EndDate, p.DurationDays, p.ModeOfTarget
            FROM TrainingParticipation tp
            JOIN TrainingSchedules s ON tp.ScheduleID = s.ScheduleID
            JOIN TrainingProgrammes p ON s.ProgrammeID = p.ProgrammeID
            WHERE tp.EmployeeID = ?
            ORDER BY s.StartDate DESC
        '''
        history = conn.execute(query, (employee_id,)).fetchall()
        history = [dict(ix) for ix in history]

        buffer = io.BytesIO()
        doc = SimpleDocTemplate(buffer, pagesize=letter)
        styles = getSampleStyleSheet()
        elements = []

        # Custom Header with Branding
        logo_path = os.path.join(os.getcwd(), 'frontend', 'public', 'sail-logo.png')
        if os.path.exists(logo_path):
            img = Image(logo_path, width=50, height=50)
            img.hAlign = 'CENTER'
            elements.append(img)
            elements.append(Spacer(1, 6))

        header_style = ParagraphStyle(
            'MainHeader',
            parent=styles['Heading1'],
            fontSize=16,
            alignment=1, # Center
            spaceAfter=2
        )
        subhead_style = ParagraphStyle(
            'SubHeader',
            parent=styles['Normal'],
            fontSize=12,
            alignment=1, # Center
            spaceAfter=12
        )
        
        elements.append(Paragraph("Steel Authority of India limited", header_style))
        elements.append(Paragraph("Salem Steel Plant", subhead_style))
        elements.append(Spacer(1, 12))

        # Title
        elements.append(Paragraph(f"Employee Training Record - {employee['FullName']}", styles['Title']))
        elements.append(Spacer(1, 12))

        # Employee Details Table
        details_data = [
            ["Employee Number", employee['EmployeeNumber'], "Designation", employee['Designation']],
            ["Department", employee['Department'], "Grade", employee['Grade']],
            ["Date of Joining", employee.get('DateOfJoining', 'N/A'), "Status", employee['Status']],
            ["Category", employee['Category'], "Gender", employee['Gender']]
        ]
        
        t1 = Table(details_data, colWidths=[100, 150, 100, 150])
        t1.setStyle(TableStyle([
            ('BACKGROUND', (0, 0), (0, -1), colors.lightgrey),
            ('BACKGROUND', (2, 0), (2, -1), colors.lightgrey),
            ('INNERGRID', (0, 0), (-1, -1), 0.25, colors.black),
            ('BOX', (0, 0), (-1, -1), 0.25, colors.black),
            ('FONTSIZE', (0, 0), (-1, -1), 10),
        ]))
        elements.append(t1)
        elements.append(Spacer(1, 24))

        # Training History Table
        elements.append(Paragraph("Record of Training Participation", styles['Heading2']))
        elements.append(Spacer(1, 8))

        if history:
            history_data = [["S.No", "Programme Name", "Start Date", "End Date", "Duration", "Mode"]]
            for i, row in enumerate(history, 1):
                history_data.append([
                    str(i),
                    row['ProgrammeTitle'],
                    row['StartDate'],
                    row['EndDate'],
                    str(row['DurationDays']),
                    row['ModeOfTarget']
                ])
            
            t2 = Table(history_data, colWidths=[30, 200, 70, 70, 60, 70], repeatRows=1)
            t2.setStyle(TableStyle([
                ('BACKGROUND', (0, 0), (-1, 0), colors.cadetblue),
                ('TEXTCOLOR', (0, 0), (-1, 0), colors.whitesmoke),
                ('ALIGN', (0, 0), (-1, -1), 'CENTER'),
                ('FONTNAME', (0, 0), (-1, 0), 'Helvetica-Bold'),
                ('BOTTOMPADDING', (0, 0), (-1, 0), 12),
                ('BACKGROUND', (0, 1), (-1, -1), colors.beige),
                ('GRID', (0, 0), (-1, -1), 0.5, colors.grey),
                ('FONTSIZE', (0, 0), (-1, -1), 9),
            ]))
            elements.append(t2)
        else:
            elements.append(Paragraph("No training records found for this employee.", styles['Normal']))

        # Footer
        elements.append(Spacer(1, 48))
        footer_style = ParagraphStyle('Footer', parent=styles['Normal'], fontSize=8, textColor=colors.grey, alignment=1)
        elements.append(Paragraph(f"Generated from SAIL Training Portal on {datetime.now().strftime('%d-%b-%Y %H:%M:%S')}", footer_style))

        doc.build(elements)
        buffer.seek(0)
        
        return send_file(
            buffer, 
            as_attachment=True, 
            download_name=f"Employee_{employee['EmployeeNumber']}_Record.pdf", 
            mimetype='application/pdf'
        )

    except Exception as e:
        return jsonify({"error": str(e)}), 500
    finally:
        conn.close()
