package com.hostel.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.util.List;

@Getter
@Setter
@Component
@ConfigurationProperties(prefix = "app")
public class AppProperties {

    private Jwt jwt = new Jwt();
    private Cors cors = new Cors();
    private Bootstrap bootstrap = new Bootstrap();

    @Getter
    @Setter
    public static class Jwt {
        private String secret;
        private long accessTokenExpirationMs = 900_000L;
        private long refreshTokenExpirationMs = 604_800_000L;
    }

    @Getter
    @Setter
    public static class Cors {
        private List<String> allowedOrigins = List.of("http://localhost:4400");
    }

    @Getter
    @Setter
    public static class Bootstrap {
        private SuperAdmin superadmin = new SuperAdmin();

        @Getter
        @Setter
        public static class SuperAdmin {
            private boolean enabled = true;
            private String username = "superadmin";
            private String email = "superadmin@hostelhub.local";
            private String password = "ChangeMe@123";
            private String fullName = "Platform Super Admin";
        }
    }
}
