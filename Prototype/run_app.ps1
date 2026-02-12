# Launch Backend
Start-Process python -ArgumentList "backend/app.py" -WorkingDirectory "$PSScriptRoot" -WindowStyle Minimized

# Launch Frontend
Set-Location "$PSScriptRoot\frontend"
npm run dev
