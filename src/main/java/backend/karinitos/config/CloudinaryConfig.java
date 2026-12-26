package backend.karinitos.config;

import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class CloudinaryConfig {

    @Bean
    public Cloudinary cloudinary(
            @Value("${cloudinary.cloud-name}") String nombre,
            @Value("${cloudinary.api-key}") String clave,
            @Value("${cloudinary.api-secret}") String secreto) {

        return new Cloudinary(ObjectUtils.asMap(
                "cloud_name", nombre,
                "api_key", clave,
                "api_secret", secreto,
                "secure", true,
                "timeout", 30
        ));
    }
}