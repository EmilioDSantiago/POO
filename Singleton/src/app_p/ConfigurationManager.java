package app_p;

public class ConfigurationManager {

    private static ConfigurationManager instance;
    private String databaseUrl;
    private String appName;


    private ConfigurationManager(){

        this.databaseUrl = "https://.....";
        this.appName = "Biblioteca Iteso";

    }


    public static ConfigurationManager getInstance(){
        
        if(instance == NULL){
            instance = new ConfigurationManager();
        }

        return instance;

    }

    public String 
}
