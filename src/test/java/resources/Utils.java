package resources;

import io.restassured.path.json.JsonPath;
import io.restassured.response.Response;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.util.Properties;

public class Utils {
    public static String getProperty(String key) throws IOException {
        FileInputStream fis = new FileInputStream(new File("C:\\Users\\manoh\\IdeaProjects\\RestAPITesting\\src\\test\\java\\resources\\config.properties"));
        Properties properties = new Properties();
        properties.load(fis);
        return properties.getProperty(key);
    }

    public static String getValueFromJson(String response, String key){
        JsonPath js = new JsonPath(response);
        return js.getString(key);
    }


}
