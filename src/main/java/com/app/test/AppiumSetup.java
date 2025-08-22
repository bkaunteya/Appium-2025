package com.app.test;

import java.io.File;
import java.net.MalformedURLException;
import java.time.Duration;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.appmanagement.ApplicationState;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import java.net.URL; // Add this import

public class AppiumSetup {
	
	protected AndroidDriver driver;
	private AppiumDriverLocalService service;
	String packageName = "com.snapchat.android";
	
	public void appSetup() {
		
		UiAutomator2Options option = new UiAutomator2Options();
		option.setPlatformName("Android");
		option.setDeviceName("my Android");
		option.setAutomationName("UiAutomator2");
		
		option.setAppPackage("com.snapchat.android");
		option.setAppActivity("com.snapchat.android.LandingPageActivity");
		
		//Timeout capability
		option.setCapability("uiautomator2ServerInstallTimeout", 60000);
		
		File appdir = new File(System.getProperty("user.dir"), "apps");
		File apppath = new File(appdir, "Snapchat.apk");
		option.setApp(apppath.getAbsolutePath());
		
		try {
			
			driver = new AndroidDriver(new URL("http://127.0.0.1:4723/"), option);
			System.out.println("AndroidDriver initialized successfully.");
			
			driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));
			
		} catch (Exception e) {
			
			System.err.println("Failed to initialize AndroidDriver: " + e.getMessage());
	         // Re-throw the exception to indicate setup failure
	         throw new RuntimeException("Appium setup failed", e);
		}
		
	}
	
	public void teardown() {
		if(driver!=null) {
			driver.quit();
			System.out.println("AndroidDriver session quit.");
		}
	}
	
	public void checkAppState() {
		
		ApplicationState appState = driver.queryAppState(packageName);
		if (appState == ApplicationState.RUNNING_IN_FOREGROUND) {
		    System.out.println(packageName + " is running in the foreground.");
		} else if (appState == ApplicationState.RUNNING_IN_BACKGROUND) {
		    System.out.println(packageName + " is running in the background.");
		} else if (appState == ApplicationState.NOT_RUNNING) {
		    System.out.println(packageName + " is not running.");
		} else if (appState == ApplicationState.NOT_INSTALLED) {
		    System.out.println(packageName + " is uninstalled.");
		} else {
		    System.out.println(packageName + " is in an unknown state: " + appState);
		}
	}
	
	public void isAppInstalled() {
		boolean isInstalled = driver.isAppInstalled(packageName);
		if(isInstalled) {
			System.out.println("App is installed");
		} else {
			System.out.println("app is not installed");
		}
	}
	
	public static void main(String[] args)  {
		
		AppiumSetup setup = new AppiumSetup();
		
		try {
		setup.appSetup();
		Thread.sleep(2);
		setup.checkAppState();
		setup.isAppInstalled();
		} catch (Exception e) {
	         System.err.println("An unexpected error occurred during test execution: " + e.getMessage());
	         e.printStackTrace();
	     } finally {
	    	 System.out.println("finally block");
	    	 //setup.teardown();
	     }
		
	}

}
