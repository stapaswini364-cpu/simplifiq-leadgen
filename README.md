# SimplifiQ LeadGen System - AI Intern Assessment

### 🎯 Problem Solved
Automated the manual lead follow-up workflow. System captures lead info from a web form, enriches it using Google Gemini AI to generate a company-specific audit, and creates a personalized PDF report with zero human intervention.

### ✨ Key Features Implemented:
1. **Lead Intake Form**: Spring Boot + Thymeleaf form to capture Name, Email, Company
2. **Data Persistence**: Spring Data JPA with H2 In-Memory Database
3. **AI-Powered Enrichment**: Google Gemini 1.5 Flash API for real-time 5-point website audits
4. **PDF Report Generation**: iText7 for professional, personalized PDF reports
5. **End-to-End Automation**: Submit form → PDF downloads automatically
6. **Fault Tolerance**: Fallback text if AI API fails

### 🛠️ Tech Stack:
`Java 17` `Spring Boot 3.3.4` `Thymeleaf` `H2` `iText7` `Google Gemini API` `Maven`

### 🚀 How to Run:
1. Clone repo and add `gemini.api.key` in `application.properties`
2. Run `mvn spring-boot:run`
3. Go to `http://localhost:8080` → Submit form → PDF downloads

### ⚠️ Important Note - Email Module:
Email functionality implemented using `JavaMailSender`. Currently disabled due to Gmail's 6-hour security verification for new App Passwords. Code is production-ready. PDF download enabled for demo purposes.

### 👩‍💻 Author
Tapaswini Swain | SimplifiQ AI Intern Assessment