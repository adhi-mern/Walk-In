======================================================
  WalkIn.IN  -  Walk-in Interview Discovery App
  Built with: Pure Java (zero external dependencies)
======================================================

WHAT YOU NEED
--------------
  Java JDK 17 or later (FREE download)
  Download from: https://adoptium.net
  Choose: Windows  |  x64  |  JDK 21  |  .msi

  That is ALL you need. No Maven, no Node.js, nothing else.


HOW TO RUN  (3 steps)
----------------------
  STEP 1:  Install Java from https://adoptium.net
           (Run the .msi, click Next -> Next -> Install)
           Restart your PC after installing.

  STEP 2:  Double-click  build.bat
           (Compiles the code, creates walkin-in.jar)
           Wait for "BUILD SUCCESSFUL" message.

  STEP 3:  Double-click  run.bat
           (Starts the server, opens browser automatically)
           Go to http://localhost:8080 if browser doesn't open.


DEMO CREDENTIALS
-----------------
  Regular User:
    Email    :  arjun@demo.com
    Password :  demo123

  Admin Panel:
    Email    :  admin@walkin.in
    Password :  Admin@2024
    Secret   :  WALKIN2024


FEATURES
---------
  User App (phone frame view):
    - My Alerts   : Walk-ins in your geofenced zones
    - Global Feed : All active listings with filters/search
    - Zone Map    : Visual radar map of your alert zones
    - Profile     : Saved jobs, stats, notification settings

  Admin Panel (full desktop view):
    - Dashboard   : Stats (jobs, users, RSVPs, zones)
    - Job Manager : Add / Edit / Delete / Verify listings
    - Users       : View all registered users


IF SOMETHING GOES WRONG
------------------------
  "java is not recognized"
    -> Java not installed. Go to https://adoptium.net

  "walkin-in.jar not found"
    -> Run build.bat before run.bat

  "Port 8080 in use"
    -> Another app is using port 8080
    -> Open Command Prompt and type:
       java -jar walkin-in.jar 9090
    -> Then go to http://localhost:9090

  build.bat closes immediately
    -> Right-click build.bat -> Run as Administrator

  Nothing happens when I double-click
    -> Right-click the .bat file -> Open -> still nothing?
    -> Open Command Prompt, go to the folder, type: build.bat

  Browser shows blank page
    -> Press Ctrl+Shift+R to hard-refresh the page


FILE STRUCTURE
---------------
  walkin-in/
  |-- build.bat                     <- Run this FIRST
  |-- run.bat                       <- Run this SECOND
  |-- build_and_run.bat             <- Does both in one click
  |-- README.txt                    <- This file
  |-- resources/
  |   |-- static/
  |       |-- index.html            <- Entire frontend app
  |-- src/
      |-- com/walkin/
          |-- Main.java             <- Starts the server
          |-- DataStore.java        <- All data + seed jobs
          |-- Json.java             <- JSON helper
          |-- HttpUtil.java         <- HTTP helpers
          |-- SessionManager.java   <- Login sessions
          |-- model/
          |   |-- Job.java          <- Job listing model
          |   |-- Zone.java         <- Geofence zone model
          |   |-- User.java         <- User model
          |-- handler/
              |-- AuthHandler.java  <- /api/auth/* endpoints
              |-- JobHandler.java   <- /api/jobs/* endpoints
              |-- AdminHandler.java <- /api/admin/* endpoints
              |-- StaticHandler.java<- Serves index.html


DATA SOURCES (for real walk-in data)
--------------------------------------
  Replace mock data in DataStore.java with API calls to:
  - Naukri.com     : naukri.com/walk-in-jobs-in-kochi
  - Indeed India   : in.indeed.com (search: walk in Kochi)
  - TimesJobs      : timesjobs.com/walk-in-jobs
  - Freshersworld  : freshersworld.com/walk-in-jobs
  - Shine.com      : shine.com
  - Facebook Groups: "Kerala Job Alerts", "Kochi Jobs"
  - Telegram       : Search "Kerala Jobs" channels
  - Newspapers     : Malayala Manorama, Mathrubhumi


======================================================
  For questions, check the README.md or open an issue.
======================================================
