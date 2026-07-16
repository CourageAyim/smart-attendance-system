Rebuild plan for Smart Attendance System

1. Replace legacy ConfigService setup flow with institution registration and login.
2. Keep multi-tenant schema and institution-aware DAOs.
3. Build minimal landing page with login/register flows.
4. Create institution and admin onboarding flow via register.jsp + RegisterServlet.
5. Remove SetupServlet / system_config dependencies entirely.
6. Ensure dashboard, timetable, attendance and SMS are institution-scoped.
7. Update web.xml welcome file and remove old setup page references.
