# Railway System Troubleshooting Guide

## Quick Fix Steps

### Step 1: Start the Application
1. Open Command Prompt as Administrator
2. Navigate to the backend directory:
   ```
   cd "c:\Users\DELL\Desktop\Rail (2)\backend"
   ```
3. Run the application:
   ```
   mvn clean spring-boot:run
   ```
   OR double-click `run-app.bat`

### Step 2: Verify Application is Running
- Check if you see "Started RailwayApplication" in the console
- Open browser and go to: http://localhost:1134
- You should see the homepage

### Step 3: Test the APIs
1. Go to: http://localhost:1134/test.html
2. Login first at: http://localhost:1134/auth.html
   - Admin: admin@railway.com / admin123
   - User: user@railway.com / user123
3. Use the test page to verify all operations work

## Common Issues and Solutions

### Issue 1: "Connection Refused" Error
**Problem**: Server is not running
**Solution**: 
- Make sure you started the Spring Boot application
- Check if port 1134 is available
- Look for any error messages in the console

### Issue 2: "415 Unsupported Media Type"
**Problem**: Frontend not sending correct Content-Type headers
**Solution**: 
- Clear browser cache
- Make sure you're logged in
- Check that requests include "Content-Type: application/json"

### Issue 3: Data Not Persisting
**Problem**: Database connection issues
**Solution**: 
- Currently using H2 in-memory database (data resets on restart)
- To switch back to MySQL:
  1. Make sure MySQL is running
  2. Create database: `CREATE DATABASE railwayapc;`
  3. Update application.properties to use MySQL settings

### Issue 4: Maven Build Fails
**Problem**: Maven configuration or dependency issues
**Solution**:
```
mvn clean
mvn compile
mvn spring-boot:run
```

## Database Configuration

### Current (H2 - for testing)
```properties
spring.datasource.url=jdbc:h2:mem:testdb
spring.datasource.driverClassName=org.h2.Driver
spring.datasource.username=sa
spring.datasource.password=
```

### MySQL (production)
```properties
spring.datasource.url=jdbc:mysql://localhost:3306/railwayapc
spring.datasource.username=root
spring.datasource.password=Shubham@123
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
```

## Testing URLs
- Homepage: http://localhost:1134/
- Login: http://localhost:1134/auth.html
- Admin Dashboard: http://localhost:1134/admin.html
- Passengers: http://localhost:1134/passengers.html
- Bookings: http://localhost:1134/bookings.html
- Test Page: http://localhost:1134/test.html
- H2 Console: http://localhost:1134/h2-console

## API Endpoints
- GET /api/trains - List all trains
- POST /api/admin/trains - Add train (admin only)
- GET /api/passengers - List passengers
- POST /api/passengers - Add passenger
- GET /api/bookings - List bookings
- POST /api/bookings - Create booking

## Default Users
- Admin: admin@railway.com / admin123
- User: user@railway.com / user123
