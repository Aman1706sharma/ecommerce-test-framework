package ecommerce.automation.resources;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;

public class ExtentReporters{

	
	public static ExtentReports getReportObject()
	{
		String path =System.getProperty("user.dir")+"//reports//index.html";
		ExtentSparkReporter reporter = new ExtentSparkReporter(path);
		reporter.config().setReportName("E-Commerce Automation Test Results");
		reporter.config().setDocumentTitle("E-Commerce Test Results");
		
		ExtentReports extent =new ExtentReports();
		extent.attachReporter(reporter);
		extent.setSystemInfo("Framework", "E-Commerce Test Automation");
		extent.setSystemInfo("Environment", "QA");
		return extent;
		
		
		
	}
}

