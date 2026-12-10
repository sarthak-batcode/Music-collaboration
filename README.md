==========================================================
 MusicCollab - Online Music Collaboration Platform
 How to run the project (step by step)
==========================================================

WHAT YOU NEED INSTALLED
  1. Java 21 (JDK)
  2. Apache Tomcat 10.1 (or newer)
  3. MySQL Server (with MySQL Workbench is easiest)
  4. IntelliJ IDEA (you already use it) - optional, only for editing

----------------------------------------------------------
STEP 1 - Create the database
----------------------------------------------------------
  1. Open MySQL Workbench.
  2. Open the file  database.sql  (it is in the project folder).
  3. Click the lightning bolt to run the WHOLE file once.
     This creates the database, all 7 tables, default settings,
     and a ready-made admin account.

----------------------------------------------------------
STEP 2 - Check the database password
----------------------------------------------------------
  Open this file:
     src/main/java/com/musiccollab/util/DBConnection.java
  Make sure USER and PASSWORD match YOUR MySQL username and
  password (right now they are: root / root123).
  If you change them, rebuild the project (Step 3).

----------------------------------------------------------
STEP 3 - Build the project (only if you changed something)
----------------------------------------------------------
  In IntelliJ: open the Maven panel on the right and
  double-click:  Lifecycle > package
  The file  target/MusicCollab-1.0-SNAPSHOT.war  is created.

  (A ready-built WAR file is already included in the zip,
   so you can skip this step the first time.)

----------------------------------------------------------
STEP 4 - Deploy to Tomcat
----------------------------------------------------------
  1. Copy  MusicCollab-1.0-SNAPSHOT.war  into Tomcat's
     "webapps" folder.
  2. Rename it to  MusicCollab.war  (nicer URL).
  3. Start Tomcat (bin/startup.bat on Windows).

----------------------------------------------------------
STEP 5 - Open the website
----------------------------------------------------------
  Home page:    http://localhost:8080/MusicCollab/
  Register:     create your own musician account
  Login:        http://localhost:8080/MusicCollab/login.html

  ADMIN LOGIN (already created by database.sql):
     Email:    admin@musiccollab.com
     Password: admin123

----------------------------------------------------------
WHAT IS INSIDE (features)
----------------------------------------------------------
  ADMIN dashboard (/admin/dashboard)
    - User Management: create / edit / delete users, change roles
    - Content Moderation: approve or reject uploaded music files
    - System Settings: platform name, open/close registration,
      max upload size, auto-approve uploads
    - Activity Monitoring: live feed of everything users do

  MUSICIAN dashboard (/musician/dashboard)
    - Project Collaboration: create projects, set deadlines,
      add collaborators, change status (ACTIVE / ON_HOLD / COMPLETED)
    - Music File Management: upload audio files (mp3, wav, ogg,
      flac, m4a, mid), add/edit notes, download approved files
    - Music Portfolio: add / edit / delete your songs and albums
    - Notification Center: recent updates from your project teams

  MY SPACE (/musician/my-space)  - personal page for each user
    - Music I'm Working On: projects I own + tracks I uploaded (with approval status)
    - Music I Collaborated On: projects of other musicians where I am a collaborator
    - My Personal Info: see and edit name / email, change password
      (opened from the "My Space" link in the dashboard header)

  SECURITY
    - Passwords stored as SHA-256 hashes (never plain text)
    - All SQL uses PreparedStatement (safe from SQL injection)
    - AuthFilter: musicians cannot open admin pages, and nobody
      can open a dashboard without logging in

----------------------------------------------------------
PROJECT STRUCTURE (the important files)
----------------------------------------------------------
  database.sql                         <- run this once in MySQL
  src/main/java/com/musiccollab/
      util/DBConnection.java           <- database settings
      util/PasswordUtil.java           <- password hashing
      util/HtmlUtil.java               <- escapes text printed in pages
      model/                           <- User, Project, MusicFile,
                                          PortfolioItem, Activity
      dao/                             <- all database code
      filter/AuthFilter.java           <- login protection
      servlet/LoginServlet.java        <- /login
      servlet/LogoutServlet.java       <- /logout
      servlet/RegisterServlet.java     <- /register
      servlet/admin/                   <- admin features
      servlet/musician/                <- musician features
                                          (MySpaceServlet = personal page)
  src/main/webapp/
      index.html, login.html, register.html
      WEB-INF/views/admin-dashboard.jsp
      WEB-INF/views/musician-dashboard.jsp
      WEB-INF/views/my-space.jsp

## Live Demo

Visit MusicCollab here:

**[MusicCollab Live Website](https://musiccollab-pb16.onrender.com)**

## Deployment

The application is deployed on Render using Docker, Java 21, and Apache Tomcat 11.
