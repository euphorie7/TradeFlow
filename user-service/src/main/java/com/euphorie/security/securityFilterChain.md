
```mermaid
flowchart TD
    A["POST /auth/signin"]

    subgraph SC["SecurityFilterChain"]

        B["OAuth2AuthorizationRequestRedirectFilter"]
        B1{"URL = /oauth2/authorization/* ?"}

        C["OAuth2LoginAuthenticationFilter"]
        C1{"URL = /login/oauth2/code/* ?"}

        D["AnonymousAuthenticationFilter"]
        D1{"SecurityContext contient<br/>une Authentication ?"}
        D2["Création de AnonymousAuthenticationToken"]

        B --> B1
        B1 -- "Non : doFilter()" --> C
        C --> C1
        C1 -- "Non : doFilter()" --> D
        D --> D1
        D1 -- Non --> D2

        subgraph ETF["ExceptionTranslationFilter"]
            direction TB

            TITLE["ExceptionTranslationFilter<br/>doFilter(request, response, filterChain)"]

            subgraph BLOCKS[" "]
                direction LR

                subgraph TRY["Bloc try"]
                    T0["try {"]
                    T["filterChain.doFilter(request, response)"]
                    T1["}"]

                    T0 --> T --> T1
                end

                subgraph CATCH["Bloc catch"]
                    H0["catch (Exception ex) {"]
                    H["Recherche une AuthenticationException"]
                    H1["Identifie BadCredentialsException"]
                    H2["Vide le SecurityContext"]
                    H3["requestCache.saveRequest(request, response)"]
                    H4["authenticationEntryPoint.commence(<br/>request, response, authException)"]
                    H5["}"]

                    H0 --> H --> H1 --> H2 --> H3 --> H4 --> H5
                end

                TRY ~~~ CATCH

            end

            TITLE --> T0

        end

        D2 -- "doFilter()" --> TITLE

        F["AuthorizationFilter"]
        F1{"requestMatchers('/auth/signin')<br/>matches(request) ?"}
        F2["permitAll()<br/>Accès autorisé même si anonyme"]

        T -- "Appelle le filtre suivant<br/>Le bloc try reste actif" --> F
        F --> F1
        F1 -- Oui --> F2

    end

    A --> B

    subgraph MVC["Spring MVC"]
        G["DispatcherServlet"]
        G1["AuthController"]
        G2["AuthService.signIn()"]
        G3["passwordEncoder.matches() = false"]
        G4["throw new BadCredentialsException()"]

        G --> G1 --> G2 --> G3 --> G4
    end

    F2 -- "filterChain.doFilter()" --> G

    G4 -. "Remontée de l'exception<br/>Le try est interrompu<br/>Entrée dans le catch" .-> H0

    subgraph AEP["AuthenticationEntryPoint"]

        I["Interface AuthenticationEntryPoint<br/>Méthode commence()"]

        J["LoginUrlAuthenticationEntryPoint<br/>Implémentation sélectionnée suite à oauth2Login()"]

        I -- "Polymorphisme : exécution de commence()" --> J

    end

    H4 -- "Délègue le traitement" --> I

    J --> R["HTTP 302 Found<br/>Location: /oauth2/authorization/github"]

    style ETF fill:#dbeafe,stroke:#2563eb,stroke-width:3px,color:#1e40af
    style TITLE fill:#1e40af,stroke:#2563eb,color:#ffffff
    style BLOCKS fill:transparent,stroke:transparent

    style TRY fill:#dcfce7,stroke:#16a34a,stroke-width:2px
    style T0 fill:#166534,stroke:#166534,color:#ffffff
    style T fill:#dcfce7,stroke:#16a34a,color:#166534
    style T1 fill:#166534,stroke:#166534,color:#ffffff

    style CATCH fill:#fee2e2,stroke:#dc2626,stroke-width:2px
    style H0 fill:#991b1b,stroke:#dc2626,color:#ffffff
    style H5 fill:#991b1b,stroke:#dc2626,color:#ffffff

    style G4 fill:#fee2e2,stroke:#dc2626,color:#991b1b
    style AEP fill:#fef3c7,stroke:#d97706,color:#92400e
    style R fill:#fef3c7,stroke:#d97706,color:#92400e
```
