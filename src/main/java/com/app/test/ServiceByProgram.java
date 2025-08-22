package com.app.test;

import java.io.File;
import java.net.URL; // Still needed if you ever uncomment the direct URL usage, otherwise optional
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.appmanagement.ApplicationState;
import io.appium.java_client.service.local.AppiumDriverLocalService;
import io.appium.java_client.service.local.AppiumServiceBuilder;
import io.appium.java_client.service.local.flags.GeneralServerFlag; // Good to keep for potential future use

public class ServiceByProgram {

    protected AndroidDriver driver;
    private AppiumDriverLocalService service;
    String packageName = "com.snapchat.android";
    String ipaddress = "127.0.0.1";

    public void appSetup() {

        UiAutomator2Options option = new UiAutomator2Options();
        option.setPlatformName("Android");
        option.setDeviceName("my Android"); // Ensure this device is connected via ADB
        option.setAutomationName("UiAutomator2");

        option.setAppPackage(packageName); // Using the class variable
        option.setAppActivity("com.snapchat.android.LandingPageActivity"); // VERIFY THIS IS CORRECT!

        //Timeout capability
        option.setCapability("uiautomator2ServerInstallTimeout", 60000);

        File appdir = new File(System.getProperty("user.dir"), "apps");
        File apppath = new File(appdir, "Snapchat.apk");
        option.setApp(apppath.getAbsolutePath());

        try {
            // --- Appium Service Setup ---
        	
            AppiumServiceBuilder builder = new AppiumServiceBuilder();
            //builder.withAppiumJS(new File("C:\\Users\\bkkau\\AppData\\Roaming\\npm\\node_modules\\appium\\lib\\main.js"));
            builder.withIPAddress(ipaddress);
            builder.usingPort(4723);
            
            // Choose one log file location, the second one is better for organization
            builder.withLogFile(new File(System.getProperty("user.dir") + File.separator + "logs" + File.separator + "appium_server.log"));
            // builder.withArgument(GeneralServerFlag.RELAXED_SECURITY); // Uncomment if you face security errors later
            
            
            
            // --- Alternative to withNodeBinary(): Manipulate the PATH ---
            Map<String, String> environment = new HashMap<>(System.getenv());
            // Ensure the Node.js installation directory is at the beginning of the PATH
            // (Replace "C:\\Program Files\\nodejs" with your actual Node.js installation directory)
            String nodePath = "C:\\Program Files\\nodejs";
            if (!environment.containsKey("PATH") || environment.get("PATH").isEmpty()) {
                environment.put("PATH", nodePath);
            } else {
                environment.put("PATH", nodePath + File.pathSeparator + environment.get("PATH"));
            }
            builder.withEnvironment(environment);
            // --- End of Alternative ---
            
            
            // *** CRITICAL FIX: Assign the built service to the instance variable ***
            service = builder.build();

            // Start the Appium service
            service.start();
            System.out.println("Appium Server Started at: " + service.getUrl());

            // Give the Appium server a moment to fully initialize
            Thread.sleep(10000); // Keep 10 seconds, as discussed

            // Initialize AndroidDriver
            driver = new AndroidDriver(service.getUrl(), option);
            System.out.println("AndroidDriver initialized successfully.");

            driver.manage().timeouts().implicitlyWait(Duration.ofSeconds(10));

        } catch (Exception e) {
            System.err.println("Failed to initialize Appium or AndroidDriver: " + e.getMessage());
            e.printStackTrace();
            // Ensure service is stopped if anything fails during setup
            if (service != null && service.isRunning()) { // Check if service is not null AND running
                service.stop();
                System.out.println("Appium server stopped due to setup failure.");
            }
            // Re-throw the exception to indicate setup failure to the main method
            throw new RuntimeException("Appium setup failed", e);
        }
    }

    public void teardown() {
        if(driver!=null) {
            driver.quit();
            System.out.println("AndroidDriver session quit.");
        }
        if(service!=null && service.isRunning()) { // Added service.isRunning() check for robustness
            service.stop();
            System.out.println("Appium server stopped.");
        }
    }

    public void checkAppState() {
        if (driver == null) { // Safety check
            System.out.println("Driver not initialized. Cannot check app state.");
            return;
        }
        ApplicationState appState = driver.queryAppState(packageName); //in Appium Java client, ApplicationState is an enum.
        if (appState == ApplicationState.RUNNING_IN_FOREGROUND) {
            System.out.println(packageName + " is running in the foreground.");
        } else if (appState == ApplicationState.RUNNING_IN_BACKGROUND) {
            System.out.println(packageName + " is running in the background.");
        } else if (appState == ApplicationState.NOT_RUNNING) {
            System.out.println(packageName + " is not running.");
        } else if (appState == ApplicationState.NOT_INSTALLED) { // Corrected enum value
            System.out.println(packageName + " is not installed.");
        } else {
            System.out.println(packageName + " is in an unknown state: " + appState);
        }
    }

    public void isAppInstalled() {
        if (driver == null) { // Safety check
            System.out.println("Driver not initialized. Cannot check if app is installed.");
            return;
        }
        boolean installed = driver.isAppInstalled(packageName);
        if(installed) {
            System.out.println("App is installed");
        } else {
            System.out.println("App is not installed");
        }
    }

    public static void main(String[] args)  {

        ServiceByProgram setup = new ServiceByProgram();

        try {
            setup.appSetup(); // This method now handles all setup and driver initialization

            // No need for Thread.sleep here, appSetup ensures driver is ready
            setup.checkAppState();
            setup.isAppInstalled();

            System.out.println("Appium setup successful. Test execution complete.");

        } catch (Exception e) {
             System.err.println("An unexpected error occurred during test execution: " + e.getMessage());
             e.printStackTrace();
         } finally {
             System.out.println("finally block");
             setup.teardown();
         }
    }
}