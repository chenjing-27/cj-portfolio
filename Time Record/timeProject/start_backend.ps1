# PowerShell script to start the backend Spring Boot application
Set-Location -Path "d:\软件工程\代码\timeProject"

# Set classpath to include all compiled classes and dependencies
$classpath = "target\classes"
foreach ($jar in Get-ChildItem -Path "target\dependency\*.jar") {
    $classpath += ";$($jar.FullName)"
}

# Start the Spring Boot application
Write-Host "Starting backend application..."
java -cp "$classpath" com.timeproject.TimeProjectApplication