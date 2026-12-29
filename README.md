End-to-End Email OTP, File Upload & Media Playback Automation

An automated end-to-end UI testing framework built with Java, Selenium WebDriver, TestNG, and Jakarta Mail (IMAP). This project demonstrates handling complex real-world QA workflows including dynamic 2FA/Email OTP authentication, multi-format file uploads (PDF & MP4), asynchronous workflow synchronization, HTML5 video playback validation, and rich HTML reporting.

Key Features

• Automated Email 2FA/OTP Retrieval: Connects via IMAPS using Jakarta Mail and Regex parsing (\d{6}) to dynamically fetch and enter 6-digit verification codes in real time.
• Cross-Platform File Uploads: Handles <input type="file"> uploads for both .pdf documents and .mp4 video files using relative paths (System.getProperty("user.dir"))—eliminating brittle OS dialog dependencies.
• Async Process Synchronization: Uses explicit WebDriverWait conditions to handle long-running document parsing and background media review workflows reliably.
• HTML5 Video Playback Validation: Controls and verifies <video> element playback state via Selenium JavascriptExecutor.
• ExtentReports Integration: Captures Base64 screenshots at every checkpoint and failure state inside test-output/ExtentReport.html.

Tech Stack

• Language: Java 17
• Web Automation: Selenium WebDriver 4
• Test Runner: TestNG
• Email / 2FA Handling: Jakarta Mail (javax.mail)
• Build Tool: Apache Maven
• Reporting: ExtentReports (Spark Reporter)

Project Structure

Show Code
Download diagram SVG

Setup & Execution

1. Clone the repository:bash
git clone https://github.com/mominrazi/-e2e-otp-media-upload-automation.git
Use code with caution.
2. Add sample test files inside src/test/resources/:
	• Brand_Guidelines.pdf
	• Sample_Test_Video.mp4
3. Configure environment variables in your IDE (Run Configurations -> Environment) or terminal:
	• APP_URL — Target application sign-in URL
	• TEST_EMAIL — Test account email address
	• GMAIL_APP_PASSWORD — App-specific IMAP password
	• WORKSPACE_NAME — Target workspace name
4. Run the TestNG suite:bash
mvn clean test
Use code with caution.

Author

Momin Razi — QA Automation Engineer
• GitHub: github.com/mominrazi
• LinkedIn: linkedin.com/in/momin-razi-703745286
