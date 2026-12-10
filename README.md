# MusicCollab – Online Music Collaboration Platform

100% Java project: **JSP + Servlets (frontend/backend) · JDBC · MySQL (SQL)**

## Structure
```
sql/schema.sql                      database + users table
src/main/resources/db.properties    DB url / user / password
src/main/java/com/musiccollab/
    model/    User
    dao/      UserDAO               all SQL lives here (PreparedStatements)
    servlet/  Register, Login, Logout, Dashboard
    util/     DBConnection, PasswordUtil (PBKDF2), HtmlUtil
src/main/webapp/
    index.jsp, register.jsp, login.jsp
    WEB-INF/views/dashboard.jsp (only reachable via DashboardServlet after login)
```

## Run
1. Run `sql/schema.sql` in MySQL.
2. Set your MySQL user/password in `src/main/resources/db.properties`.
3. `mvn clean package`, deploy `target/MusicCollab.war` to **Tomcat 10.1+ / 11** (Jakarta EE).
4. Open `http://localhost:8080/MusicCollab/`.

## Flow
Home → Register → Login → Dashboard → Logout. Roles: `MUSICIAN` (default) and `ADMIN`.
