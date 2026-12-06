package projekat;

import com.sun.net.httpserver.HttpServer;
import org.glassfish.jersey.jdkhttp.JdkHttpServerFactory;
import org.glassfish.jersey.server.ResourceConfig;
import org.glassfish.jersey.jackson.JacksonFeature;
import projekat.rest.StudentREST;
import projekat.greske.GlobalExceptionMapper;
import projekat.konfiguracija.JacksonKonfiguracija;
import projekat.rest.IspitREST;
import projekat.rest.PrijavaIspitaREST;

import java.net.URI;

public class Main {

    // Pokrece HTTP server i konfigurise REST servis.
    public static void main(String[] args)
    {
        ResourceConfig konfiguracija = new ResourceConfig();

        konfiguracija.register(JacksonFeature.class);
        konfiguracija.register(StudentREST.class);
        konfiguracija.register(GlobalExceptionMapper.class);
        konfiguracija.register(JacksonKonfiguracija.class);
        konfiguracija.register(IspitREST.class);
        konfiguracija.register(PrijavaIspitaREST.class);

        URI adresa = URI.create("http://localhost:8080/api/");

        HttpServer server = JdkHttpServerFactory.createHttpServer(adresa, konfiguracija);

        System.out.println("Server je pokrenut na adresi: " + adresa);
    }
}